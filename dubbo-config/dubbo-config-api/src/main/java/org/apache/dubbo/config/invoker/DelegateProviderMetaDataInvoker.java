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
package org.apache.dubbo.config.invoker;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.config.ServiceConfig;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;

/**
 * Dubbo 配置中的 {@code DelegateProviderMetaDataInvoker}。
 * 承接 {@link org.apache.dubbo.rpc.Invoker} 的约定。主要处理入口为 {@code invoke}。
 *
 * An invoker wrapper that wrap the invoker and all the metadata (ServiceConfig)
 */
public class DelegateProviderMetaDataInvoker<T> implements Invoker {
    /** 调用器。 */
    protected final Invoker<T> invoker;

    /** 元数据。保存 {@link #getMetadata} 返回的值。 */
    private final ServiceConfig<?> metadata;

    /**
     * 构造时保存调用器、元数据。
     *
     * @param invoker 调用器
     * @param metadata 元数据
     */
    public DelegateProviderMetaDataInvoker(Invoker<T> invoker, ServiceConfig<?> metadata) {
        this.invoker = invoker;
        this.metadata = metadata;
    }

    /**
     * 读取接口。结果取自 {@code invoker.getInterface()}。
     *
     * @see org.apache.dubbo.rpc.Invoker#getInterface
     */
    @Override
    public Class<T> getInterface() {
        return invoker.getInterface();
    }

    /**
     * 读取URL。结果取自 {@code invoker.getUrl()}。
     *
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    public URL getUrl() {
        return invoker.getUrl();
    }

    /**
     * 判断可用状态条件是否成立。判定条件为 {@code invoker.isAvailable()}。
     *
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return invoker.isAvailable();
    }

    /**
     * 结果取自 {@code invoker.invoke(invocation)}。
     *
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.Invoker#invoke
     */
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        return invoker.invoke(invocation);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code invoker.destroy()}。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @Override
    public void destroy() {
        invoker.destroy();
    }

    /**
     * 读取元数据。
     *
     * @return 元数据
     */
    public ServiceConfig<?> getMetadata() {
        return metadata;
    }
}
