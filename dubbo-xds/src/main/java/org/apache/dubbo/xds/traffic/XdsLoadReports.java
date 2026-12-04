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

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import com.google.protobuf.util.Durations;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.cluster.v3.Cluster;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.core.v3.Locality;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.endpoint.v3.ClusterStats;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.endpoint.v3.UpstreamLocalityStats;

/**
 * 保存xDS 配置与流量管理所需的{@code counters}、当前、{@code releasedResources}。
 * 相关操作从 {@code started} 进入。
 *
 * Locality interval counters are separate from cumulative diagnostics and isolated by CDS origin.
 */
public final class XdsLoadReports implements AutoCloseable {
    /** {@code counters}的索引，映射类型为 {@code Map<Key, Counter>}。 */
    private final Map<Key, Counter> counters = new LinkedHashMap<>();

    /** 当前的索引，映射类型为 {@code Map<String, Counter>}。 */
    private final Map<String, Counter> current = new LinkedHashMap<>();

    /** 在 {@link #releaseContexts} 中通过 {@code poll} 访问的 {@code ReferenceQueue}。 */
    private final ReferenceQueue<Cluster> releasedResources = new ReferenceQueue<>();

    /** {@code contexts}的索引，映射类型为 {@code Map<ResourceIdentity, Counter>}。 */
    private final Map<ResourceIdentity, Counter> contexts = new HashMap<>();

    /** 变更监听器。由 {@link #setChangeListener} 更新的状态。 */
    private Runnable changeListener = () -> {};

    /** 关闭标志。由 {@link #close} 更新的状态。 */
    private boolean closed;

    /**
     * {@code cluster.hasLrsServer() && !cluster.getLrsServer().hasSelf()} 成立时抛出 {@code UnsupportedLrsServerException}。
     * 相关处理委托给 {@code cluster.hasLrsServer}。
     *
     * @param cluster 集群
     */
    public static void validate(Cluster cluster) {
        if (cluster.hasLrsServer() && !cluster.getLrsServer().hasSelf()) {
            throw new UnsupportedLrsServerException();
        }
    }

    /**
     * xDS 配置与流量管理中传递的异常类型。
     */
    public static final class UnsupportedLrsServerException extends IllegalArgumentException {
        /** Java 序列化使用的类版本标识。 */
        private static final long serialVersionUID = 1L;

        /**
         * 将 {@code "Native xDS LRS requires SELF"} 传给父类构造器。
         */
        private UnsupportedLrsServerException() {
            super("Native xDS LRS requires SELF");
        }
    }

    /**
     * 将 {@code listener} 保存到字段 {@code changeListener}。
     *
     * @param listener 监听器
     */
    public synchronized void setChangeListener(Runnable listener) {
        changeListener = listener;
    }

    /**
     * {@code closed} 成立时直接结束处理。内部调用 {@link #validate}。
     *
     * @param cluster 集群
     */
    public synchronized void accepted(Cluster cluster, ServerInfo origin) {
        if (closed) return;
        validate(cluster);
        Counter old = current.remove(cluster.getName());
        if (old != null) old.subscribed = false;
        if (cluster.hasLrsServer()) {
            Key key = new Key(origin, cluster);
            Counter value = counters.computeIfAbsent(key, unused -> new Counter(key, origin));
            value.subscribed = true;
            current.put(cluster.getName(), value);
            contexts.put(new ResourceIdentity(cluster, releasedResources), value);
        }
        prune();
        changeListener.run();
    }

    /**
     * 内部调用 {@link #prune}。
     *
     * @param cluster 集群
     */
    public synchronized void retired(String cluster) {
        Counter value = current.remove(cluster);
        if (value != null) value.subscribed = false;
        prune();
        changeListener.run();
    }

    /**
     * 上下文为空时返回 {@code null}。内部调用 {@link #releaseContexts}。
     *
     * @param cluster 集群
     */
    private Counter current(Cluster cluster) {
        releaseContexts();
        Counter context = contexts.get(new ResourceIdentity(cluster, null));
        if (context == null) return null;
        Counter value = counters.get(context.key);
        if (value == null) {
            counters.put(context.key, context);
            changeListener.run();
            value = context;
        }
        return value;
    }

    /**
     * 内部调用 {@link #current}。
     *
     * @param cluster 集群
     */
    public synchronized Attempt started(Cluster cluster, Locality locality) {
        Counter value = closed ? null : current(cluster);
        LocalityCounter load =
                value == null ? null : value.localities.computeIfAbsent(locality, unused -> new LocalityCounter());
        if (load != null) {
            value.inProgress++;
            load.inProgress++;
            load.issued++;
        }
        return new Attempt(value, load);
    }

    /**
     * 内部调用 {@link #current}。
     *
     * Empty category is an uncategorized admission drop, never an invented EDS category.
     *
     * @param cluster 集群
     */
    public synchronized void dropped(Cluster cluster, String category) {
        Counter value = closed ? null : current(cluster);
        if (value != null) {
            value.dropped++;
            if (!category.isEmpty()) value.categories.merge(category, 1L, Long::sum);
        }
    }

    /**
     * 相关处理委托给 {@code counters.values}。
     */
    public synchronized Set<ServerInfo> servers() {
        Set<ServerInfo> result = new LinkedHashSet<>();
        counters.values().forEach(value -> result.add(value.origin));
        return Collections.unmodifiableSet(result);
    }

    /**
     * 通过 {@code windows} 追加条目。
     *
     * Prepare without resetting: a synchronous send failure must leave the window pending.
     *
     * @param server 服务端
     */
    public synchronized Batch prepare(ServerInfo server, Set<String> requested, boolean all) {
        List<Window> windows = new ArrayList<>();
        List<ClusterStats> stats = new ArrayList<>();
        long now = System.nanoTime();
        for (Counter value : counters.values()) {
            if (!value.key.server.equals(server) || (!all && !requested.contains(value.key.cluster))) continue;
            Window window = new Window(value, now);
            windows.add(window);
            ClusterStats.Builder report = ClusterStats.newBuilder()
                    .setClusterName(value.key.cluster)
                    .setClusterServiceName(value.key.service)
                    .setTotalDroppedRequests(value.dropped - value.reportedDropped)
                    .setLoadReportInterval(Durations.fromNanos(Math.max(0, now - value.since)));
            value.categories.forEach((category, count) -> {
                long delta = count - value.reportedCategories.getOrDefault(category, 0L);
                if (delta > 0)
                    report.addDroppedRequests(ClusterStats.DroppedRequests.newBuilder()
                            .setCategory(category)
                            .setDroppedCount(delta));
            });
            value.localities.forEach(
                    (locality, count) -> report.addUpstreamLocalityStats(UpstreamLocalityStats.newBuilder()
                            .setLocality(locality)
                            .setTotalIssuedRequests(count.issued - count.reportedIssued)
                            .setTotalSuccessfulRequests(count.successful - count.reportedSuccessful)
                            .setTotalErrorRequests(count.errors - count.reportedErrors)
                            .setTotalRequestsInProgress(count.inProgress)));
            stats.add(report.build());
        }
        return new Batch(Collections.unmodifiableList(stats), windows);
    }

    /**
     * 通过 {@code contexts} 移除相应条目。
     */
    private void releaseContexts() {
        ResourceIdentity identity;
        while ((identity = (ResourceIdentity) releasedResources.poll()) != null) contexts.remove(identity);
    }

    /**
     * 内部调用 {@link #releaseContexts}。
     */
    private void prune() {
        releaseContexts();
        counters.values().removeIf(value -> !value.subscribed && value.drained());
    }

    /**
     * 执行期间清空 {@code current}。
     */
    @Override
    public synchronized void close() {
        closed = true;
        changeListener = () -> {};
        current.clear();
        contexts.clear();
        counters.clear();
    }

    /**
     * 保存xDS 配置与流量管理所需的{@code counter}、{@code locality}、{@code finished}。
     */
    public final class Attempt {
        private final Counter counter;
        private final LocalityCounter locality;

        /** 由 {@link #finished} 原子更新的{@code AtomicBoolean}。 */
        private final AtomicBoolean finished = new AtomicBoolean();

        /**
         * 构造时保存{@code counter}、{@code locality}。
         */
        private Attempt(Counter counter, LocalityCounter locality) {
            this.counter = counter;
            this.locality = locality;
        }

        /**
         * 相关处理委托给 {@code finished.compareAndSet}。
         *
         * @param error 错误
         */
        public void finished(Throwable error) {
            if (counter != null && finished.compareAndSet(false, true)) {
                synchronized (XdsLoadReports.this) {
                    counter.inProgress--;
                    locality.inProgress--;
                    if (error == null) locality.successful++;
                    else locality.errors++;
                }
            }
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的{@code stats}、{@code windows}、{@code committed}。
     */
    public final class Batch {
        /** 保存 {@link #getStats} 返回的值。 */
        private final List<ClusterStats> stats;

        private final List<Window> windows;

        /** 由 {@link #commit} 原子更新的{@code AtomicBoolean}。 */
        private final AtomicBoolean committed = new AtomicBoolean();

        /**
         * 构造时保存{@code stats}、{@code windows}。
         */
        private Batch(List<ClusterStats> stats, List<Window> windows) {
            this.stats = stats;
            this.windows = windows;
        }

        /**
         * 返回字段 {@code stats}。
         */
        public List<ClusterStats> getStats() {
            return stats;
        }

        /**
         * {@code !committed.compareAndSet(false, true)} 成立时直接结束处理。
         * 相关处理委托给 {@code value.reportedCategories.putAll}。
         */
        public void commit() {
            if (!committed.compareAndSet(false, true)) return;
            synchronized (XdsLoadReports.this) {
                if (closed) return;
                for (Window window : windows) {
                    Counter value = window.counter;
                    if (value.version != window.version) continue;
                    value.version++;
                    value.since = window.end;
                    value.reportedDropped = window.dropped;
                    value.reportedCategories.putAll(window.categories);
                    Iterator<Map.Entry<String, Long>> categories =
                            value.categories.entrySet().iterator();
                    while (categories.hasNext()) {
                        Map.Entry<String, Long> entry = categories.next();
                        if (entry.getValue().equals(value.reportedCategories.get(entry.getKey()))) {
                            value.reportedCategories.remove(entry.getKey());
                            categories.remove();
                        }
                    }
                    window.localities.forEach((locality, checkpoint) -> {
                        LocalityCounter count = value.localities.get(locality);
                        count.reportedIssued = checkpoint[0];
                        count.reportedSuccessful = checkpoint[1];
                        count.reportedErrors = checkpoint[2];
                    });
                    value.localities.values().removeIf(count -> count.inProgress == 0 && count.drained());
                }
                prune();
                changeListener.run();
            }
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的{@code counter}、版本、{@code end}。
     */
    private static final class Window {
        final Counter counter;

        /** 版本。 */
        final long version;

        final long end;
        final long dropped;

        /** {@code categories}的索引，映射类型为 {@code Map<String, Long>}。 */
        final Map<String, Long> categories;

        /** {@code localities}的索引，映射类型为 {@code Map<Locality, long[]>}。 */
        final Map<Locality, long[]> localities = new LinkedHashMap<>();

        /**
         * 构造时保存{@code counter}、{@code end}。
         */
        Window(Counter counter, long end) {
            this.counter = counter;
            this.end = end;
            version = counter.version;
            dropped = counter.dropped;
            categories = new LinkedHashMap<>(counter.categories);
            counter.localities.forEach((locality, count) ->
                    localities.put(locality, new long[] {count.issued, count.successful, count.errors}));
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的键、{@code origin}、{@code localities}。
     */
    private static final class Counter {
        /** 键。 */
        final Key key;

        final ServerInfo origin;

        /** {@code localities}的索引，映射类型为 {@code Map<Locality, LocalityCounter>}。 */
        final Map<Locality, LocalityCounter> localities = new LinkedHashMap<>();

        /** {@code categories}的索引，映射类型为 {@code Map<String, Long>}。 */
        final Map<String, Long> categories = new LinkedHashMap<>();

        /** {@code reportedCategories}的索引，映射类型为 {@code Map<String, Long>}。 */
        final Map<String, Long> reportedCategories = new LinkedHashMap<>();

        /** 已订阅。 */
        boolean subscribed;

        long inProgress;
        long dropped;
        long reportedDropped;
        long since = System.nanoTime();

        /** 版本。 */
        long version;

        /**
         * 构造时保存键、{@code origin}。
         *
         * @param key 键
         */
        Counter(Key key, ServerInfo origin) {
            this.key = key;
            this.origin = origin;
        }

        /**
         * 相关处理委托给 {@code localities.values}。
         *
         * @return 条件是否成立
         */
        boolean drained() {
            return inProgress == 0
                    && dropped == reportedDropped
                    && localities.values().stream().allMatch(LocalityCounter::drained);
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的{@code issued}、{@code successful}、{@code errors}。
     */
    private static final class LocalityCounter {
        long issued;
        long successful;
        long errors;
        long inProgress;
        long reportedIssued;
        long reportedSuccessful;
        long reportedErrors;

        boolean drained() {
            return issued == reportedIssued && successful == reportedSuccessful && errors == reportedErrors;
        }
    }

    /**
     * xDS 配置与流量管理中的 {@code ResourceIdentity}。承接 {@code WeakReference} 的约定。
     *
     * Graph snapshots may lag a CDS callback; preserve the origin of their exact immutable resource.
     */
    private static final class ResourceIdentity extends WeakReference<Cluster> {
        /** 保存 {@link #hashCode} 返回的值。 */
        private final int hash;

        /**
         * 使用集群、队列 创建 {@code ResourceIdentity}。
         *
         * @param cluster 集群
         * @param queue 队列
         */
        ResourceIdentity(Cluster cluster, ReferenceQueue<Cluster> queue) {
            super(cluster, queue);
            hash = System.identityHashCode(cluster);
        }

        /**
         * 返回字段 {@code hash}。
         */
        @Override
        public int hashCode() {
            return hash;
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @param other 比较对象
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object other) {
            return this == other
                    || (other instanceof ResourceIdentity
                            && get() != null
                            && get() == ((ResourceIdentity) other).get());
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的服务端、集群、服务。
     */
    private static final class Key {
        /** 服务端。 */
        final ServerInfo server;

        /** 集群。 */
        final String cluster;

        /** 服务。 */
        final String service;

        /**
         * 构造时保存服务端。
         *
         * @param server 服务端
         * @param cluster 集群
         */
        Key(ServerInfo server, Cluster cluster) {
            this.server = server;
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
            return server.equals(value.server) && cluster.equals(value.cluster) && service.equals(value.service);
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(server, cluster, service)}。
         */
        @Override
        public int hashCode() {
            return Objects.hash(server, cluster, service);
        }
    }
}
