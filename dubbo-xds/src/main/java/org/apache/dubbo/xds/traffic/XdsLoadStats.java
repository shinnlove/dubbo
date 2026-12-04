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
package org.apache.dubbo.xds.traffic;

import org.apache.dubbo.xds.bootstrap.Bootstrapper.ServerInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import io.grpc.xds.shaded.io.envoyproxy.envoy.config.cluster.v3.Cluster;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.core.v3.Locality;

/**
 * 保存xDS 配置与流量管理所需的{@code counters}、当前、关闭标志。相关操作从 {@code started} 进入。
 *
 * Cumulative client diagnostics owned by one shared ADS runtime, independent of admission counters.
 */
public final class XdsLoadStats implements AutoCloseable {
    private static final int RETIRED_HISTORY = 128;

    /** {@code counters}的索引，映射类型为 {@code Map<Key, Counter>}。 */
    private final Map<Key, Counter> counters = new LinkedHashMap<>();

    /** 当前的索引，映射类型为 {@code Map<String, Key>}。 */
    private final Map<String, Key> current = new LinkedHashMap<>();

    /** 关闭标志。由 {@link #close} 更新的状态。 */
    private boolean closed;

    /** 保存 {@link #getReports} 返回的值。 */
    private final XdsLoadReports reports = new XdsLoadReports();

    /**
     * 返回字段 {@code reports}。
     */
    public XdsLoadReports getReports() {
        return reports;
    }

    /**
     * {@code closed} 成立时直接结束处理。相关处理委托给 {@code XdsLoadReports.validate}。
     *
     * @param cluster 集群
     */
    public synchronized void accepted(Cluster cluster, ServerInfo origin) {
        if (closed) return;
        XdsLoadReports.validate(cluster);
        accepted(cluster);
        reports.accepted(cluster, origin);
    }

    /**
     * {@code closed} 成立时直接结束处理。内部调用 {@link #counter}。
     *
     * Called only for accepted subscribed CDS resources; NACK does not change accounting identity.
     *
     * @param cluster 集群
     */
    public synchronized void accepted(Cluster cluster) {
        if (closed) return;
        Key key = new Key(cluster);
        Key old = current.put(cluster.getName(), key);
        if (old != null && !old.equals(key)) counters.get(old).subscribed = false;
        counter(key).subscribed = true;
        prune();
    }

    /**
     * 内部调用 {@link #prune}。
     *
     * @param cluster 集群
     */
    public synchronized void retired(String cluster) {
        reports.retired(cluster);
        Key key = current.remove(cluster);
        Counter value = key == null ? null : counters.get(key);
        if (value != null) value.subscribed = false;
        prune();
    }

    /**
     * 结果取自 {@code started(cluster, Locality.getDefaultInstance())}。
     *
     * @param cluster 集群
     */
    public synchronized Attempt started(Cluster cluster) {
        return started(cluster, Locality.getDefaultInstance());
    }

    /**
     * {@code closed} 成立时返回 {@code new Attempt(null, null)}。
     * 内部调用 {@link #counter}。
     *
     * @param cluster 集群
     */
    public synchronized Attempt started(Cluster cluster, Locality locality) {
        if (closed) return new Attempt(null, null);
        Counter value = counter(new Key(cluster));
        value.issued++;
        value.inProgress++;
        return new Attempt(value, reports.started(cluster, locality));
    }

    /**
     * {@code closed} 成立时直接结束处理。内部调用 {@link #counter}。
     *
     * @param cluster 集群
     */
    public synchronized void circuitDropped(Cluster cluster) {
        if (closed) return;
        counter(new Key(cluster)).circuitDrops++;
        reports.dropped(cluster, "");
        prune();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code edsDropped(cluster, "")}。
     *
     * @param cluster 集群
     */
    public synchronized void edsDropped(Cluster cluster) {
        edsDropped(cluster, "");
    }

    /**
     * {@code closed} 成立时直接结束处理。内部调用 {@link #counter}。
     *
     * @param cluster 集群
     */
    public synchronized void edsDropped(Cluster cluster, String category) {
        if (closed) return;
        counter(new Key(cluster)).edsDrops++;
        reports.dropped(cluster, category);
        prune();
    }

    /**
     * 相关处理委托给 {@code counters.forEach}。
     *
     * Immutable snapshots contain counts and resource names only, never RPC payloads or credentials.
     */
    public synchronized List<Snapshot> snapshot() {
        List<Snapshot> result = new ArrayList<>();
        counters.forEach((key, value) -> result.add(new Snapshot(key, value)));
        return Collections.unmodifiableList(result);
    }

    /**
     * 结果取自 {@code counters.computeIfAbsent(key, unused -> new Counter())}。
     *
     * @param key 键
     */
    private Counter counter(Key key) {
        return counters.computeIfAbsent(key, unused -> new Counter());
    }

    /**
     * 通过 {@code iterator} 移除相应条目。
     */
    private void prune() {
        int idle = 0;
        for (Counter value : counters.values()) if (!value.subscribed && value.inProgress == 0) idle++;
        Iterator<Counter> iterator = counters.values().iterator();
        while (idle > RETIRED_HISTORY && iterator.hasNext()) {
            Counter value = iterator.next();
            if (!value.subscribed && value.inProgress == 0) {
                iterator.remove();
                idle--;
            }
        }
    }

    /**
     * 执行期间关闭 {@code reports}。
     */
    @Override
    public synchronized void close() {
        closed = true;
        reports.close();
        counters.clear();
        current.clear();
    }

    /**
     * 保存xDS 配置与流量管理所需的{@code counter}、{@code reporting}、{@code finished}。
     *
     * An actual transport attempt, including each retry, terminates exactly once.
     */
    public final class Attempt {
        private final Counter counter;

        /** 在 {@link #finished} 中通过 {@code finished} 访问的 {@code XdsLoadReports.Attempt}。 */
        private final XdsLoadReports.Attempt reporting;

        /** 由 {@link #finished} 原子更新的{@code AtomicBoolean}。 */
        private final AtomicBoolean finished = new AtomicBoolean();

        /**
         * 构造时保存{@code counter}、{@code reporting}。
         */
        private Attempt(Counter counter, XdsLoadReports.Attempt reporting) {
            this.counter = counter;
            this.reporting = reporting;
        }

        /**
         * 相关处理委托给 {@code finished.compareAndSet}。
         *
         * @param error 错误
         */
        public void finished(Throwable error) {
            if (counter != null && finished.compareAndSet(false, true)) {
                synchronized (XdsLoadStats.this) {
                    reporting.finished(error);
                    counter.inProgress--;
                    if (error == null) counter.successful++;
                    else counter.errors++;
                    prune();
                }
            }
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的已订阅、{@code issued}、{@code inProgress}。
     */
    private static final class Counter {
        /** 已订阅。 */
        boolean subscribed;

        long issued;
        long inProgress;
        long successful;
        long errors;
        long circuitDrops;
        long edsDrops;
    }

    /**
     * 保存xDS 配置与流量管理所需的集群、服务。
     */
    private static final class Key {
        /** 集群。 */
        final String cluster;

        /** 服务。 */
        final String service;

        /**
         * 使用集群 创建 {@code Key}。
         *
         * @param cluster 集群
         */
        Key(Cluster cluster) {
            this.cluster = cluster.getName();
            service = cluster.getEdsClusterConfig().getServiceName();
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @param other 比较对象
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Key)) return false;
            Key value = (Key) other;
            return cluster.equals(value.cluster) && service.equals(value.service);
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(cluster, service)}。
         */
        @Override
        public int hashCode() {
            return Objects.hash(cluster, service);
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的集群、服务、已订阅。
     */
    public static final class Snapshot {
        /** 集群。保存 {@link #getCluster} 返回的值。 */
        private final String cluster;

        /** 服务。保存 {@link #getService} 返回的值。 */
        private final String service;

        /** 已订阅。保存 {@link #isSubscribed} 返回的值。 */
        private final boolean subscribed;

        /** 保存 {@link #getIssued} 返回的值。 */
        private final long issued;

        /** 保存 {@link #getInProgress} 返回的值。 */
        private final long inProgress;

        /** 保存 {@link #getSuccessful} 返回的值。 */
        private final long successful;

        /** 保存 {@link #getErrors} 返回的值。 */
        private final long errors;

        /** 保存 {@link #getCircuitDrops} 返回的值。 */
        private final long circuitDrops;

        /** 保存 {@link #getEdsDrops} 返回的值。 */
        private final long edsDrops;

        /**
         * 使用键、值 创建 {@code Snapshot}。
         *
         * @param key 键
         * @param value 值
         */
        private Snapshot(Key key, Counter value) {
            cluster = key.cluster;
            service = key.service;
            subscribed = value.subscribed;
            issued = value.issued;
            inProgress = value.inProgress;
            successful = value.successful;
            errors = value.errors;
            circuitDrops = value.circuitDrops;
            edsDrops = value.edsDrops;
        }

        /**
         * 读取集群。
         *
         * @return 集群
         */
        public String getCluster() {
            return cluster;
        }

        /**
         * 读取服务。
         *
         * @return 服务
         */
        public String getService() {
            return service;
        }

        /**
         * 读取已订阅。
         *
         * @return 条件是否成立
         */
        public boolean isSubscribed() {
            return subscribed;
        }

        /**
         * 返回字段 {@code issued}。
         */
        public long getIssued() {
            return issued;
        }

        /**
         * 返回字段 {@code inProgress}。
         */
        public long getInProgress() {
            return inProgress;
        }

        /**
         * 返回字段 {@code successful}。
         */
        public long getSuccessful() {
            return successful;
        }

        /**
         * 返回字段 {@code errors}。
         */
        public long getErrors() {
            return errors;
        }

        /**
         * 返回字段 {@code circuitDrops}。
         */
        public long getCircuitDrops() {
            return circuitDrops;
        }

        /**
         * 返回字段 {@code edsDrops}。
         */
        public long getEdsDrops() {
            return edsDrops;
        }
    }
}
