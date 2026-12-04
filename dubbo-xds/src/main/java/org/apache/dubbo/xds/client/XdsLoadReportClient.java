/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.dubbo.xds.client;

import org.apache.dubbo.xds.bootstrap.Bootstrapper.BootstrapInfo;
import org.apache.dubbo.xds.bootstrap.Bootstrapper.ServerInfo;
import org.apache.dubbo.xds.traffic.XdsLoadReports;
import org.apache.dubbo.xds.traffic.XdsLoadReports.Batch;
import org.apache.dubbo.xds.transport.XdsTransport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import com.google.protobuf.util.Durations;
import io.grpc.Status;
import io.grpc.stub.ClientCallStreamObserver;
import io.grpc.stub.ClientResponseObserver;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.core.v3.Node;
import io.grpc.xds.shaded.io.envoyproxy.envoy.service.load_stats.v3.LoadReportingServiceGrpc;
import io.grpc.xds.shaded.io.envoyproxy.envoy.service.load_stats.v3.LoadStatsRequest;
import io.grpc.xds.shaded.io.envoyproxy.envoy.service.load_stats.v3.LoadStatsResponse;

/**
 * 保存xDS 配置与流量管理所需的启动、节点、{@code reports}。
 *
 * Opt-in SELF LRS streams share ADS's protocol executor, but failures never restart ADS.
 */
final class XdsLoadReportClient implements AutoCloseable {
    /** 启动。 */
    private final BootstrapInfo bootstrap;

    /** 节点。 */
    private final Node node;

    /** 在 {@link #refresh} 中通过 {@code servers} 访问的 {@code XdsLoadReports}。 */
    private final XdsLoadReports reports;

    /** 执行器。 */
    private final ScheduledExecutorService executor;

    /** {@code reporters}的索引，映射类型为 {@code Map<ServerInfo, Reporter>}。 */
    private final Map<ServerInfo, Reporter> reporters = new LinkedHashMap<>();

    /** {@code states}的索引，映射类型为 {@code Map<String, String>}。 */
    private volatile Map<String, String> states = Collections.emptyMap();

    /** 关闭标志。由 {@link #close} 更新的状态。 */
    private volatile boolean closed;

    /**
     * 构造时保存启动、{@code reports}、执行器。
     *
     * @param bootstrap 启动
     * @param executor 执行器
     */
    XdsLoadReportClient(BootstrapInfo bootstrap, XdsLoadReports reports, ScheduledExecutorService executor) {
        this.bootstrap = bootstrap;
        this.reports = reports;
        this.executor = executor;
        Node.Builder node = bootstrap.getNode().toBuilder();
        if (!node.getClientFeaturesList().contains("envoy.lrs.supports_send_all_clusters"))
            node.addClientFeatures("envoy.lrs.supports_send_all_clusters");
        this.node = node.build();
    }

    /**
     * 返回字段 {@code states}。
     */
    Map<String, String> getStates() {
        return states;
    }

    /**
     * {@code closed} 成立时直接结束处理。内部调用 {@link #publish}。
     */
    void refresh() {
        if (closed) return;
        Set<ServerInfo> required = reports.servers();
        for (ServerInfo key : new ArrayList<>(reporters.keySet())) {
            if (!required.contains(key)) reporters.remove(key).stop(true);
        }
        required.forEach(server -> {
            if (!reporters.containsKey(server)) {
                Reporter reporter = new Reporter(server);
                reporters.put(server, reporter);
                reporter.start();
            }
        });
        publish();
    }

    /**
     * 相关处理委托给 {@code executor.execute}。
     *
     * @param task 任务
     */
    private void enqueue(Runnable task) {
        if (!closed) {
            try {
                executor.execute(() -> {
                    if (!closed) task.run();
                });
            } catch (RejectedExecutionException ignored) {
                /* Runtime is shutting down. */
            }
        }
    }

    private void publish() {
        Map<String, String> snapshot = new LinkedHashMap<>();
        reporters
                .values()
                .forEach(reporter ->
                        snapshot.put("server-" + bootstrap.getServers().indexOf(reporter.server), reporter.state));
        states = Collections.unmodifiableMap(snapshot);
    }

    /**
     * 执行期间清空 {@code reporters}。
     */
    @Override
    public void close() {
        closed = true;
        reporters.values().forEach(Reporter::close);
        reporters.clear();
        states = Collections.emptyMap();
    }

    /**
     * xDS 配置与流量管理中的报告器。处理入口为 {@code start}。
     */
    private final class Reporter implements AutoCloseable {
        /** 服务端。 */
        final ServerInfo server;

        /** 传输。由 {@link #stop} 更新的状态。 */
        XdsTransport transport;

        /** 流。由 {@link #failed} 更新的状态。 */
        ClientCallStreamObserver<LoadStatsRequest> stream;

        /** 定时器。由 {@link #send} 更新的状态。 */
        ScheduledFuture<?> timer;

        long generation;

        /** 间隔。 */
        long interval;

        /** 由 {@link #response} 更新的状态。 */
        int failures;

        /** 已停止。由 {@link #stop} 更新的状态。 */
        boolean stopped;

        /** 由 {@link #response} 更新的状态。 */
        boolean all;

        /** 由 {@link #response} 更新的状态。 */
        Set<String> clusters = Collections.emptySet();

        /** 状态。由 {@link #start} 更新的状态。 */
        String state = "CONNECTING";

        /**
         * 构造时保存服务端。
         *
         * @param server 服务端
         */
        Reporter(ServerInfo server) {
            this.server = server;
        }

        /**
         * {@code stopped || closed} 成立时直接结束处理。内部调用 {@link #failed}。
         */
        void start() {
            if (stopped || closed) return;
            state = "CONNECTING";
            long expected = ++generation;
            try {
                if (transport == null) transport = XdsTransport.connect(server);
                LoadReportingServiceGrpc.newStub(transport.getChannel())
                        .streamLoadStats(new ClientResponseObserver<LoadStatsRequest, LoadStatsResponse>() {
                            @Override
                            public void beforeStart(ClientCallStreamObserver<LoadStatsRequest> request) {
                                stream = request;
                            }

                            @Override
                            public void onNext(LoadStatsResponse response) {
                                enqueue(() -> {
                                    if (active(expected)) response(response, expected);
                                });
                            }

                            @Override
                            public void onError(Throwable error) {
                                enqueue(() -> failed(expected, Status.fromThrowable(error)));
                            }

                            @Override
                            public void onCompleted() {
                                enqueue(() -> failed(expected, Status.UNAVAILABLE));
                            }
                        });
                stream.onNext(LoadStatsRequest.newBuilder().setNode(node).build());
                publish();
            } catch (RuntimeException | LinkageError error) {
                failed(expected, Status.fromThrowable(error));
            }
        }

        /**
         * 检查当前状态。
         * 判定条件为 {@code !closed && !stopped && generation == expected && stream != null}。
         *
         * @param expected 期望值
         * @return 条件是否成立
         */
        boolean active(long expected) {
            return !closed && !stopped && generation == expected && stream != null;
        }

        /**
         * 内部调用 {@link #failed}。
         *
         * @param response 响应
         * @param expected 期望值
         */
        void response(LoadStatsResponse response, long expected) {
            try {
                if (!response.hasLoadReportingInterval() || !Durations.isValid(response.getLoadReportingInterval()))
                    throw new IllegalArgumentException();
                interval = Durations.toNanos(response.getLoadReportingInterval());
                if (interval < 0) throw new IllegalArgumentException();
            } catch (RuntimeException invalid) {
                failed(expected, Status.INVALID_ARGUMENT);
                return;
            }
            clusters = new LinkedHashSet<>(response.getClustersList());
            all = response.getSendAllClusters();
            failures = 0;
            state = interval == 0 ? "PAUSED" : "READY";
            schedule(expected);
            publish();
        }

        /**
         * 内部调用 {@link #active}。
         *
         * @param expected 期望值
         */
        void schedule(long expected) {
            if (timer != null) timer.cancel(false);
            timer = interval > 0 && active(expected)
                    ? executor.schedule(() -> send(expected), interval, TimeUnit.NANOSECONDS)
                    : null;
        }

        /**
         * {@code !active(expected)} 成立时直接结束处理。内部调用 {@link #active}。
         *
         * @param expected 期望值
         */
        void send(long expected) {
            timer = null;
            if (!active(expected)) return;
            if (!stream.isReady()) {
                schedule(expected);
                return;
            }
            Batch batch = reports.prepare(server, clusters, all);
            try {
                stream.onNext(LoadStatsRequest.newBuilder()
                        .setNode(node)
                        .addAllClusterStats(batch.getStats())
                        .build());
                batch.commit();
                refresh();
                schedule(expected);
            } catch (RuntimeException error) {
                failed(expected, Status.fromThrowable(error));
            }
        }

        /**
         * {@code stopped || closed || generation != expected} 成立时直接结束处理。
         * 相关处理委托给 {@code timer.cancel}。
         *
         * @param expected 期望值
         * @param status 状态
         */
        void failed(long expected, Status status) {
            if (stopped || closed || generation != expected) return;
            ++generation;
            if (timer != null) timer.cancel(false);
            ClientCallStreamObserver<LoadStatsRequest> old = stream;
            stream = null;
            if (old != null) old.cancel("LRS stream ended", null);
            state = "BACKOFF:" + status.getCode().name();
            publish();
            failures = Math.min(failures + 1, 10);
            long delay = Math.min(30_000L, 200L << Math.min(failures - 1, 7));
            long jitter = ThreadLocalRandom.current().nextLong(Math.max(1, delay / 5));
            timer = executor.schedule(
                    () -> {
                        timer = null;
                        start();
                    },
                    delay + jitter,
                    TimeUnit.MILLISECONDS);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code stop(false)}。
         */
        @Override
        public void close() {
            stop(false);
        }

        /**
         * 相关处理委托给 {@code timer.cancel}。
         */
        void stop(boolean graceful) {
            stopped = true;
            ++generation;
            if (timer != null) timer.cancel(false);
            if (stream != null) {
                if (graceful) {
                    try {
                        // onNext only queues a write. Canceling immediately after the final
                        // batch discards it when the retired server has not read it yet.
                        stream.onCompleted();
                    } catch (RuntimeException error) {
                        graceful = false;
                    }
                }
                if (!graceful) stream.cancel("LRS reporting released", null);
            }
            stream = null;
            if (transport != null) {
                if (graceful) transport.closeGracefully();
                else transport.close();
            }
            transport = null;
        }
    }
}
