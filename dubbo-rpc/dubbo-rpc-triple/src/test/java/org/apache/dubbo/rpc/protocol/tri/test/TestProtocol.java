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
package org.apache.dubbo.rpc.protocol.tri.test;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.AbstractExporter;
import org.apache.dubbo.rpc.protocol.AbstractProtocol;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.DefaultRequestMappingRegistry;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingRegistry;

/**
 * 测试使用的 {@code TestProtocol}，以 {@link org.apache.dubbo.rpc.protocol.AbstractProtocol} 作为协作契约。
 */
public class TestProtocol extends AbstractProtocol {

    public static final String NAME = "test";
    public static final String HOST = "127.0.0.1";

    /** 保存 {@link #getDefaultPort} 返回的值。 */
    public static final int PORT = 8081;

    /** 测试使用的映射注册中心。 */
    private final RequestMappingRegistry mappingRegistry;

    /**
     * 使用框架作用域模型 创建 {@code TestProtocol}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public TestProtocol(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
        mappingRegistry = frameworkModel.getBeanFactory().getOrRegisterBean(DefaultRequestMappingRegistry.class);
    }

    /**
     * 读取端口。
     *
     * @return 默认端口
     */
    @Override
    public int getDefaultPort() {
        return PORT;
    }

    /**
     * 通过 {@code invokers} 追加条目。
     *
     * @param invoker 调用器
     * @return 对应协议端点的导出句柄
     */
    @Override
    public <T> Exporter<T> export(Invoker<T> invoker) throws RpcException {
        AbstractExporter<T> exporter = new AbstractExporter<T>(invoker) {
            @Override
            public void afterUnExport() {
                mappingRegistry.unregister(invoker);
            }
        };

        invokers.add(invoker);
        mappingRegistry.register(invoker);
        return exporter;
    }

    @Override
    protected <T> Invoker<T> protocolBindingRefer(Class<T> type, URL url) throws RpcException {
        throw new UnsupportedOperationException();
    }
}
