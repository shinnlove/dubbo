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
package com.alibaba.dubbo.rpc;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.ProxyFactory}。
 */
@Deprecated
public interface ProxyFactory extends org.apache.dubbo.rpc.ProxyFactory {

    /**
     * 读取代理对象。
     *
     * @param invoker 调用器
     * @return 供消费者按业务接口调用的代理对象
     */
    <T> T getProxy(com.alibaba.dubbo.rpc.Invoker<T> invoker) throws com.alibaba.dubbo.rpc.RpcException;

    /**
     * 读取代理对象。
     *
     * @param invoker 调用器
     * @param generic 泛化调用标记
     * @return 供消费者按业务接口调用的代理对象
     */
    <T> T getProxy(com.alibaba.dubbo.rpc.Invoker<T> invoker, boolean generic) throws com.alibaba.dubbo.rpc.RpcException;

    /**
     * 读取调用器。
     *
     * @param proxy 代理对象
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @return 用于执行目标调用的 Invoker
     */
    <T> com.alibaba.dubbo.rpc.Invoker<T> getInvoker(T proxy, Class<T> type, com.alibaba.dubbo.common.URL url)
            throws com.alibaba.dubbo.rpc.RpcException;

    /**
     * 读取代理对象。
     * 结果取自 {@code getProxy(new com.alibaba.dubbo.rpc.Invoker.CompatibleInvoker<>(invoker))}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.ProxyFactory#getProxy(org.apache.dubbo.rpc.Invoker)
     */
    @Override
    default <T> T getProxy(Invoker<T> invoker) throws RpcException {
        return getProxy(new com.alibaba.dubbo.rpc.Invoker.CompatibleInvoker<>(invoker));
    }

    /**
     * 读取代理对象。
     *
     * @param invoker 调用器
     * @param generic 泛化调用标记
     * @see org.apache.dubbo.rpc.ProxyFactory#getProxy(org.apache.dubbo.rpc.Invoker,boolean)
     */
    @Override
    default <T> T getProxy(Invoker<T> invoker, boolean generic) throws RpcException {
        return getProxy(new com.alibaba.dubbo.rpc.Invoker.CompatibleInvoker<>(invoker), generic);
    }

    /**
     * 读取调用器。
     * 结果取自 {@code getInvoker(proxy, type, new com.alibaba.dubbo.common.DelegateURL(url))}。
     *
     * @param proxy 代理对象
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.ProxyFactory#getInvoker
     */
    @Override
    default <T> Invoker<T> getInvoker(T proxy, Class<T> type, URL url) throws RpcException {
        return getInvoker(proxy, type, new com.alibaba.dubbo.common.DelegateURL(url));
    }
}
