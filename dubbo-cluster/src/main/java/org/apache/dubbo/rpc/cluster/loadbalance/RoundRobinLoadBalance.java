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
package org.apache.dubbo.rpc.cluster.loadbalance;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.support.RpcUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 在 Dubbo SPI 配置中以 {@code roundrobin} 登记到 {@link org.apache.dubbo.rpc.cluster.LoadBalance}。
 * 所在模块负责提供者节点选择。
 *
 * Round robin load balance.
 */
public class RoundRobinLoadBalance extends AbstractLoadBalance {
    /** 字符串常量，取值为 {@code "roundrobin"}。 */
    public static final String NAME = "roundrobin";

    private static final int RECYCLE_PERIOD = 60000;

    /** 方法权重映射表的索引，映射类型为 {@code ConcurrentMap<String, ConcurrentMap<String, WeightedRoundRobin>>}。 */
    private final ConcurrentMap<String, ConcurrentMap<String, WeightedRoundRobin>> methodWeightMap =
            new ConcurrentHashMap<>();

    /**
     * 保存提供者节点选择所需的权重、当前、{@code lastUpdate}。
     */
    protected static class WeightedRoundRobin {
        /** 权重。由 {@link #setWeight} 更新，{@link #getWeight} 读取。 */
        private int weight;

        /** 当前。 */
        private final AtomicLong current = new AtomicLong(0);

        /** 由 {@link #setLastUpdate} 更新，{@link #getLastUpdate} 读取。 */
        private long lastUpdate;

        /**
         * 读取权重。
         *
         * @return 权重
         */
        public int getWeight() {
            return weight;
        }

        /**
         * 设置权重。
         *
         * @param weight 权重
         */
        public void setWeight(int weight) {
            this.weight = weight;
            current.set(0);
        }

        /**
         * 结果取自 {@code current.addAndGet(weight)}。
         */
        public long increaseCurrent() {
            return current.addAndGet(weight);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code current.addAndGet(-1 * total)}。
         *
         * @param total 总数
         */
        public void sel(int total) {
            current.addAndGet(-1 * total);
        }

        /**
         * 返回字段 {@code lastUpdate}。
         */
        public long getLastUpdate() {
            return lastUpdate;
        }

        /**
         * 将 {@code lastUpdate} 保存到字段 {@code lastUpdate}。
         */
        public void setLastUpdate(long lastUpdate) {
            this.lastUpdate = lastUpdate;
        }
    }

    /**
     * 映射表有值时返回 {@code map.keySet()}。相关处理委托给 {@code RpcUtils.getMethodName}。
     *
     * get invoker addr list cached for specified invocation
     * <p>
     * <b>for unit test only</b>
     *
     * @param invokers
     * @param invocation
     * @return
     */
    protected <T> Collection<String> getInvokerAddrList(List<Invoker<T>> invokers, Invocation invocation) {
        String key = invokers.get(0).getUrl().getServiceKey() + "." + RpcUtils.getMethodName(invocation);
        Map<String, WeightedRoundRobin> map = methodWeightMap.get(key);
        if (map != null) {
            return map.keySet();
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code weightedRoundRobin.setWeight}。
     *
     * @param invokers 候选调用器集合
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.cluster.loadbalance.AbstractLoadBalance#doSelect
     */
    @Override
    protected <T> Invoker<T> doSelect(List<Invoker<T>> invokers, URL url, Invocation invocation) {
        String key = invokers.get(0).getUrl().getServiceKey() + "." + RpcUtils.getMethodName(invocation);
        ConcurrentMap<String, WeightedRoundRobin> map =
                ConcurrentHashMapUtils.computeIfAbsent(methodWeightMap, key, k -> new ConcurrentHashMap<>());
        int totalWeight = 0;
        long maxCurrent = Long.MIN_VALUE;
        long now = System.currentTimeMillis();
        Invoker<T> selectedInvoker = null;
        WeightedRoundRobin selectedWRR = null;
        for (Invoker<T> invoker : invokers) {
            String identifyString = invoker.getUrl().toIdentityString();
            int weight = getWeight(invoker, invocation);
            WeightedRoundRobin weightedRoundRobin = ConcurrentHashMapUtils.computeIfAbsent(map, identifyString, k -> {
                WeightedRoundRobin wrr = new WeightedRoundRobin();
                wrr.setWeight(weight);
                return wrr;
            });

            if (weight != weightedRoundRobin.getWeight()) {
                // weight changed
                weightedRoundRobin.setWeight(weight);
            }
            long cur = weightedRoundRobin.increaseCurrent();
            weightedRoundRobin.setLastUpdate(now);
            if (cur > maxCurrent) {
                maxCurrent = cur;
                selectedInvoker = invoker;
                selectedWRR = weightedRoundRobin;
            }
            totalWeight += weight;
        }
        if (invokers.size() != map.size()) {
            map.entrySet().removeIf(item -> now - item.getValue().getLastUpdate() > RECYCLE_PERIOD);
        }
        if (selectedInvoker != null) {
            selectedWRR.sel(totalWeight);
            return selectedInvoker;
        }
        // should not happen here
        return invokers.get(0);
    }
}
