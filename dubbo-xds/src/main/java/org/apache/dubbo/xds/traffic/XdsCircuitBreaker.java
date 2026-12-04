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

import org.apache.dubbo.rpc.StatusRpcException;
import org.apache.dubbo.rpc.TriRpcStatus;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import io.grpc.xds.shaded.io.envoyproxy.envoy.config.cluster.v3.CircuitBreakers;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.cluster.v3.Cluster;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.core.v3.RoutingPriority;

/**
 * xDS 配置与流量管理中的 {@code XdsCircuitBreaker}。可从 {@code limit} 查看具体处理。
 *
 * A32 call counters are shared across references and applications in the same workload.
 */
public final class XdsCircuitBreaker {
    private static final ConcurrentHashMap<Key, Counter> COUNTERS = new ConcurrentHashMap<>();

    private XdsCircuitBreaker() {}

    /**
     * 相关处理委托给 {@code cluster.getCircuitBreakers}。
     *
     * @param cluster 集群
     */
    public static long limit(Cluster cluster) {
        for (CircuitBreakers.Thresholds threshold : cluster.getCircuitBreakers().getThresholdsList()) {
            if (threshold.getPriority() == RoutingPriority.DEFAULT) {
                return threshold.hasMaxRequests()
                        ? Integer.toUnsignedLong(threshold.getMaxRequests().getValue())
                        : 1024;
            }
        }
        return 1024;
    }

    /**
     * {@code admitted[0] == null} 成立时抛出 {@code DropException}。
     * 内部调用 {@link #limit}。
     *
     * @param cluster 集群
     */
    public static Permit acquire(String workload, Cluster cluster) {
        Key key = new Key(workload, cluster);
        Permit[] admitted = new Permit[1];
        long maximum = limit(cluster);
        COUNTERS.compute(key, (ignored, existing) -> {
            Counter counter = existing == null ? new Counter() : existing;
            if (counter.active < maximum) {
                counter.active++;
                admitted[0] = new Permit(key, counter);
            } else {
                counter.dropped++;
            }
            return counter.active == 0 ? null : counter;
        });
        if (admitted[0] == null) {
            throw new DropException(cluster.getName());
        }
        return admitted[0];
    }

    /**
     * 返回路径中使用 {@code counter == null ? 0 : counter.active} 作为结果。
     *
     * @param cluster 集群
     */
    public static long active(String workload, Cluster cluster) {
        Counter counter = COUNTERS.get(new Key(workload, cluster));
        return counter == null ? 0 : counter.active;
    }

    /**
     * 返回路径中使用 {@code counter == null ? 0 : counter.dropped} 作为结果。
     *
     * @param cluster 集群
     */
    public static long dropped(String workload, Cluster cluster) {
        Counter counter = COUNTERS.get(new Key(workload, cluster));
        return counter == null ? 0 : counter.dropped;
    }

    /**
     * 结果取自 {@code COUNTERS.size()}。
     */
    static int activeCounterCount() {
        return COUNTERS.size();
    }

    /**
     * 保存xDS 配置与流量管理所需的活跃状态、{@code dropped}。
     */
    private static final class Counter {
        /** 活跃状态。 */
        volatile long active;

        volatile long dropped;
    }

    /**
     * 保存xDS 配置与流量管理所需的{@code workload}、集群、{@code eds}。
     */
    private static final class Key {
        /** 在 {@link #equals} 中通过 {@code equals} 访问的 {@code String}。 */
        final String workload;

        /** 集群。 */
        final String cluster;

        /** 在 {@link #equals} 中通过 {@code equals} 访问的 {@code String}。 */
        final String eds;

        /**
         * 使用{@code workload}、集群 创建 {@code Key}。
         *
         * @param cluster 集群
         */
        Key(String workload, Cluster cluster) {
            this.workload = Objects.requireNonNull(workload);
            this.cluster = cluster.getName();
            eds = cluster.getEdsClusterConfig().getServiceName();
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
            return workload.equals(value.workload) && cluster.equals(value.cluster) && eds.equals(value.eds);
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(workload, cluster, eds)}。
         */
        @Override
        public int hashCode() {
            return Objects.hash(workload, cluster, eds);
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的键、{@code counter}、{@code released}。
     */
    public static final class Permit implements AutoCloseable {
        /** 键。 */
        private final Key key;

        private final Counter counter;

        /** 由 {@link #close} 原子更新的{@code AtomicBoolean}。 */
        private final AtomicBoolean released = new AtomicBoolean();

        /**
         * 构造时保存键、{@code counter}。
         *
         * @param key 键
         */
        Permit(Key key, Counter counter) {
            this.key = key;
            this.counter = counter;
        }

        /**
         * 相关处理委托给 {@code released.compareAndSet}。
         */
        @Override
        public void close() {
            if (released.compareAndSet(false, true)) {
                COUNTERS.computeIfPresent(key, (ignored, current) -> {
                    if (current == counter) current.active--;
                    return current.active == 0 ? null : current;
                });
            }
        }
    }

    /**
     * xDS 配置与流量管理中传递的异常类型。
     * 承接 {@link org.apache.dubbo.rpc.StatusRpcException} 的约定。
     *
     * This is a local drop, not an upstream UNAVAILABLE response eligible for retry.
     */
    public static final class DropException extends StatusRpcException {
        /**
         * 新建并返回 {@code DropException}。
         */
        public static DropException eds() {
            return new DropException(
                    TriRpcStatus.UNAVAILABLE.withDescription("xDS EDS drop policy rejected the request"));
        }

        /**
         * 将 {@code status} 传给父类构造器。
         *
         * @param status 状态
         */
        private DropException(TriRpcStatus status) {
            super(status);
        }

        /**
         * 将 {@code TriRpcStatus.UNAVAILABLE.withDescription("xDS max_requests limit reached for " + cluster)} 传给父类构造器。
         *
         * @param cluster 集群
         */
        private DropException(String cluster) {
            super(TriRpcStatus.UNAVAILABLE.withDescription("xDS max_requests limit reached for " + cluster));
        }
    }
}
