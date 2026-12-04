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
package com.alibaba.dubbo.rpc.cluster;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.cluster.Router}。
 */
@Deprecated
public interface Router extends org.apache.dubbo.rpc.cluster.Router {

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.rpc.cluster.Router#getUrl
     */
    @Override
    com.alibaba.dubbo.common.URL getUrl();

    /**
     * 实现 {@code route} 时以候选调用器集合、URL为输入，返回 {@code List<com.alibaba.dubbo.rpc.Invoker<T>>} 类型的结果。
     *
     * @param invokers 候选调用器集合
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     */
    <T> List<com.alibaba.dubbo.rpc.Invoker<T>> route(
            List<com.alibaba.dubbo.rpc.Invoker<T>> invokers,
            com.alibaba.dubbo.common.URL url,
            com.alibaba.dubbo.rpc.Invocation invocation)
            throws com.alibaba.dubbo.rpc.RpcException;

    /**
     * 按本类型的自然顺序与另一对象比较。
     */
    int compareTo(Router o);

    // Add since 2.7.0
    /**
     * 相关处理委托给 {@code invokers.stream}。
     *
     * @param invokers 候选调用器集合
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.cluster.Router#route(java.util.List,org.apache.dubbo.common.URL,org.apache.dubbo.rpc.Invocation)
     */
    @Override
    default <T> List<Invoker<T>> route(List<Invoker<T>> invokers, URL url, Invocation invocation) throws RpcException {
        List<com.alibaba.dubbo.rpc.Invoker<T>> invs = invokers.stream()
                .map(invoker -> new com.alibaba.dubbo.rpc.Invoker.CompatibleInvoker<T>(invoker))
                .collect(Collectors.toList());

        List<com.alibaba.dubbo.rpc.Invoker<T>> res = this.route(
                invs,
                new com.alibaba.dubbo.common.DelegateURL(url),
                new com.alibaba.dubbo.rpc.Invocation.CompatibleInvocation(invocation));

        return res.stream()
                .map(inv -> inv.getOriginal())
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 判断运行时条件是否成立。该实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.rpc.cluster.Router#isRuntime
     */
    @Override
    default boolean isRuntime() {
        return true;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.rpc.cluster.Router#isForce
     */
    @Override
    default boolean isForce() {
        return false;
    }

    /**
     * 读取优先级。该实现固定返回 {@code 1}。
     *
     * @see org.apache.dubbo.rpc.cluster.Router#getPriority
     */
    @Override
    default int getPriority() {
        return 1;
    }

    /**
     * 按本类型的自然顺序与另一对象比较。{@code !(o instanceof Router)} 成立时返回 {@code 1}。
     *
     * @see org.apache.dubbo.rpc.cluster.Router#compareTo
     */
    @Override
    default int compareTo(org.apache.dubbo.rpc.cluster.Router o) {
        if (!(o instanceof Router)) {
            return 1;
        }

        return this.compareTo((Router) o);
    }
}
