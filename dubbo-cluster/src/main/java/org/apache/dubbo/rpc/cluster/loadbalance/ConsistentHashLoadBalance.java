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
import org.apache.dubbo.common.io.Bytes;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.support.RpcUtils;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.apache.dubbo.common.constants.CommonConstants.COMMA_SPLIT_PATTERN;

/**
 * 在 Dubbo SPI 配置中以 {@code consistenthash} 登记到 {@link org.apache.dubbo.rpc.cluster.LoadBalance}。
 * 所在模块负责提供者节点选择。
 */
public class ConsistentHashLoadBalance extends AbstractLoadBalance {
    /** 字符串常量，取值为 {@code "consistenthash"}。 */
    public static final String NAME = "consistenthash";

    /**
     * 字符串常量，取值为 {@code "hash.nodes"}。
     *
     * Hash nodes name
     */
    public static final String HASH_NODES = "hash.nodes";

    /**
     * 字符串常量，取值为 {@code "hash.arguments"}。
     *
     * Hash arguments name
     */
    public static final String HASH_ARGUMENTS = "hash.arguments";

    /** {@code selectors}的索引，映射类型为 {@code ConcurrentMap<String, ConsistentHashSelector<?>>}。 */
    private final ConcurrentMap<String, ConsistentHashSelector<?>> selectors = new ConcurrentHashMap<>();

    /**
     * 相关处理委托给 {@code oldSelector0.select}。
     *
     * @param invokers 候选调用器集合
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.cluster.loadbalance.AbstractLoadBalance#doSelect
     */
    @SuppressWarnings("unchecked")
    @Override
    protected <T> Invoker<T> doSelect(List<Invoker<T>> invokers, URL url, Invocation invocation) {
        String methodName = RpcUtils.getMethodName(invocation);
        String key = invokers.get(0).getUrl().getServiceKey() + "." + methodName;
        int invokersHashCode = invokers.hashCode();
        // If the detection is successful, return in advance. it may be different from selector, but it doesn't matter
        ConsistentHashSelector<T> oldSelector0;
        if ((oldSelector0 = (ConsistentHashSelector<T>) selectors.get(key)) != null
                && oldSelector0.identityHashCode == invokersHashCode) {
            return oldSelector0.select(invocation);
        }

        // using the hashcode of invoker list to create consistent selector by atomic computation.
        ConsistentHashSelector<T> selector = (ConsistentHashSelector<T>) selectors.compute(
                key,
                (k, oldSelector) -> (oldSelector == null || oldSelector.identityHashCode != invokersHashCode)
                        ? new ConsistentHashSelector<>(invokers, methodName, invokersHashCode)
                        : oldSelector);
        return selector.select(invocation);
    }

    /**
     * 保存提供者节点选择所需的{@code virtualInvokers}、{@code replicaNumber}、{@code identityHashCode}。
     */
    private static final class ConsistentHashSelector<T> {

        /** 由 构造函数 写入的{@code TreeMap<Long, Invoker<T>>}。 */
        private final TreeMap<Long, Invoker<T>> virtualInvokers;

        private final int replicaNumber;

        private final int identityHashCode;

        /** 实参下标。 */
        private final int[] argumentIndex;

        /**
         * 构造时保存{@code identityHashCode}。
         *
         * @param invokers 候选调用器集合
         * @param methodName 方法名
         */
        ConsistentHashSelector(List<Invoker<T>> invokers, String methodName, int identityHashCode) {
            this.virtualInvokers = new TreeMap<>();
            this.identityHashCode = identityHashCode;
            URL url = invokers.get(0).getUrl();
            this.replicaNumber = url.getMethodParameter(methodName, HASH_NODES, 160);
            String[] index = COMMA_SPLIT_PATTERN.split(url.getMethodParameter(methodName, HASH_ARGUMENTS, "0"));
            argumentIndex = new int[index.length];
            for (int i = 0; i < index.length; i++) {
                argumentIndex[i] = Integer.parseInt(index[i]);
            }
            for (Invoker<T> invoker : invokers) {
                String address = invoker.getUrl().getAddress();
                for (int i = 0; i < replicaNumber / 4; i++) {
                    byte[] digest = Bytes.getMD5(address + i);
                    for (int h = 0; h < 4; h++) {
                        long m = hash(digest, h);
                        virtualInvokers.put(m, invoker);
                    }
                }
            }
        }

        /**
         * 其中转换为键的步骤交给 {@link #toKey}。
         *
         * @param invocation 本次调用描述
         * @return 供上层发起调用的 Invoker
         */
        public Invoker<T> select(Invocation invocation) {
            String key = toKey(RpcUtils.getArguments(invocation));

            byte[] digest = Bytes.getMD5(key);
            return selectForKey(hash(digest, 0));
        }

        /**
         * 转换为键。相关处理委托给 {@code buf.append}。
         *
         * @param args 实参数组
         */
        private String toKey(Object[] args) {
            StringBuilder buf = new StringBuilder();
            for (int i : argumentIndex) {
                if (i >= 0 && args != null && i < args.length) {
                    buf.append(args[i]);
                }
            }
            return buf.toString();
        }

        /**
         * 相关处理委托给 {@code virtualInvokers.ceilingEntry}。
         *
         * @return 供上层发起调用的 Invoker
         */
        private Invoker<T> selectForKey(long hash) {
            Map.Entry<Long, Invoker<T>> entry = virtualInvokers.ceilingEntry(hash);
            if (entry == null) {
                entry = virtualInvokers.firstEntry();
            }
            return entry.getValue();
        }

        private long hash(byte[] digest, int number) {
            return (((long) (digest[3 + number * 4] & 0xFF) << 24)
                            | ((long) (digest[2 + number * 4] & 0xFF) << 16)
                            | ((long) (digest[1 + number * 4] & 0xFF) << 8)
                            | (digest[number * 4] & 0xFF))
                    & 0xFFFFFFFFL;
        }
    }
}
