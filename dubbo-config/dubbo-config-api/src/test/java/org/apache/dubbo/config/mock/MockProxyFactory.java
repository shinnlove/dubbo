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
package org.apache.dubbo.config.mock;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.ProxyFactory;
import org.apache.dubbo.rpc.RpcException;

/**
 * 测试使用的 {@code MockProxyFactory}，以 {@link org.apache.dubbo.rpc.ProxyFactory} 作为协作契约。
 */
public class MockProxyFactory implements ProxyFactory {
    /**
     * 读取代理对象。该实现固定返回 {@code null}。
     *
     * @param invoker 调用器
     * @return 供消费者按业务接口调用的代理对象
     */
    @Override
    public <T> T getProxy(Invoker<T> invoker) throws RpcException {
        return null;
    }

    /**
     * 读取代理对象。该实现固定返回 {@code null}。
     *
     * @param invoker 调用器
     * @param generic 泛化调用标记
     * @return 供消费者按业务接口调用的代理对象
     */
    @Override
    public <T> T getProxy(Invoker<T> invoker, boolean generic) throws RpcException {
        return null;
    }

    /**
     * 读取调用器。该实现固定返回 {@code null}。
     *
     * @param proxy 代理对象
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @return 用于执行目标调用的 Invoker
     */
    @Override
    public <T> Invoker<T> getInvoker(T proxy, Class<T> type, URL url) throws RpcException {
        return null;
    }
}
