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
package org.apache.dubbo.rpc.protocol;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.ProtocolServer;
import org.apache.dubbo.rpc.RpcException;

import java.util.List;

import static org.apache.dubbo.rpc.model.ScopeModelUtil.getFrameworkModel;

/**
 * 在 Dubbo SPI 配置中以 {@code serializationwrapper} 登记到 {@link org.apache.dubbo.rpc.Protocol}。
 * 所在模块负责RPC 协议适配。
 */
@Activate
public class ProtocolSerializationWrapper implements Protocol {
    /** 协议。 */
    private final Protocol protocol;

    /**
     * 构造时保存协议。
     *
     * @param protocol 协议
     */
    public ProtocolSerializationWrapper(Protocol protocol) {
        this.protocol = protocol;
    }

    /**
     * 读取默认端口。结果取自 {@code protocol.getDefaultPort()}。
     *
     * @see org.apache.dubbo.rpc.Protocol#getDefaultPort
     */
    @Override
    public int getDefaultPort() {
        return protocol.getDefaultPort();
    }

    /**
     * 相关处理委托给 {@code invoker.getUrl}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.Protocol#export
     */
    @Override
    public <T> Exporter<T> export(Invoker<T> invoker) throws RpcException {
        getFrameworkModel(invoker.getUrl().getScopeModel())
                .getBeanFactory()
                .getBean(PermittedSerializationKeeper.class)
                .registerService(invoker.getUrl());
        return protocol.export(invoker);
    }

    /**
     * 结果取自 {@code protocol.refer(type, url)}。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.Protocol#refer
     */
    @Override
    public <T> Invoker<T> refer(Class<T> type, URL url) throws RpcException {
        return protocol.refer(type, url);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code protocol.destroy()}。
     *
     * @see org.apache.dubbo.rpc.Protocol#destroy
     */
    @Override
    public void destroy() {
        protocol.destroy();
    }

    /**
     * 结果取自 {@code protocol.getServers()}。
     *
     * @see org.apache.dubbo.rpc.Protocol#getServers
     */
    @Override
    public List<ProtocolServer> getServers() {
        return protocol.getServers();
    }
}
