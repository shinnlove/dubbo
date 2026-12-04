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
package org.apache.dubbo.rpc.stub;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.ProxyFactory;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.ServerService;

/**
 * 在 Dubbo SPI 配置中以 {@code nativestub} 登记到 {@link org.apache.dubbo.rpc.ProxyFactory}。
 * 所在模块负责RPC 调用。
 *
 * Stub proxy factory is used to generate non-reflection invoker and proxy. It relies on Dubbo3
 * Triple compiler.
 */
public class StubProxyFactory implements ProxyFactory {

    /**
     * 读取代理对象。
     * 结果取自 {@code StubSuppliers.createStub(invoker.getUrl().getServiceInterface(), invoker)}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.ProxyFactory#getProxy(org.apache.dubbo.rpc.Invoker)
     */
    @Override
    public <T> T getProxy(Invoker<T> invoker) throws RpcException {
        return StubSuppliers.createStub(invoker.getUrl().getServiceInterface(), invoker);
    }

    /**
     * 读取代理对象。结果取自 {@code getProxy(invoker)}。
     *
     * @param invoker 调用器
     * @param generic 泛化调用标记
     * @see org.apache.dubbo.rpc.ProxyFactory#getProxy(org.apache.dubbo.rpc.Invoker,boolean)
     */
    @Override
    public <T> T getProxy(Invoker<T> invoker, boolean generic) throws RpcException {
        return getProxy(invoker);
    }

    /**
     * 读取调用器。
     *
     * @param proxy 代理对象
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.ProxyFactory#getInvoker
     */
    @Override
    @SuppressWarnings("all")
    public <T> Invoker<T> getInvoker(T proxy, Class<T> type, URL url) throws RpcException {
        return ((ServerService) proxy).getInvoker(url);
    }
}
