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
package org.apache.dubbo.tracing;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcContextAttachment;
import org.apache.dubbo.tracing.context.DubboClientContext;

import java.util.List;

import io.micrometer.common.KeyValues;

import static org.apache.dubbo.tracing.DubboObservationDocumentation.LowCardinalityKeyNames.NET_PEER_NAME;
import static org.apache.dubbo.tracing.DubboObservationDocumentation.LowCardinalityKeyNames.NET_PEER_PORT;

/**
 * 分布式追踪中的 {@code DefaultDubboClientObservationConvention}。
 * 承接 {@link org.apache.dubbo.tracing.AbstractDefaultDubboObservationConvention} 的约定。
 *
 * Default implementation of the {@link DubboClientObservationConvention}.
 */
public class DefaultDubboClientObservationConvention extends AbstractDefaultDubboObservationConvention
        implements DubboClientObservationConvention {
    /**
     * Singleton instance of {@link DefaultDubboClientObservationConvention}.
     */
    private static final DubboClientObservationConvention INSTANCE = new DefaultDubboClientObservationConvention();

    /**
     * 读取实例。
     *
     * @return 实例
     */
    public static DubboClientObservationConvention getInstance() {
        return INSTANCE;
    }

    /**
     * 读取名称。该实现固定返回 {@code "rpc.client.duration"}。
     *
     * @return 名称
     */
    @Override
    public String getName() {
        return "rpc.client.duration";
    }

    /**
     * 内部调用 {@code withRemoteHostPort}。
     *
     * @param context 上下文
     * @see org.apache.dubbo.tracing.AbstractDefaultDubboObservationConvention#getLowCardinalityKeyValues
     */
    @Override
    public KeyValues getLowCardinalityKeyValues(DubboClientContext context) {
        KeyValues keyValues = super.getLowCardinalityKeyValues(context.getInvocation());
        return withRemoteHostPort(keyValues, context);
    }

    /**
     * {@code invokedInvokers.isEmpty()} 成立时返回 {@code keyValues}。
     * 内部调用 {@link #remoteHost}。
     *
     * @param keyValues 键多个值
     * @param context 上下文
     */
    private KeyValues withRemoteHostPort(KeyValues keyValues, DubboClientContext context) {
        List<Invoker<?>> invokedInvokers = context.getInvocation().getInvokedInvokers();
        if (invokedInvokers.isEmpty()) {
            return keyValues;
        }
        // We'll attach tags only from the first invoker
        Invoker<?> invoker = invokedInvokers.get(0);
        URL url = invoker.getUrl();
        RpcContextAttachment rpcContextAttachment = RpcContext.getClientAttachment();
        String remoteHost = remoteHost(rpcContextAttachment, url);
        int remotePort = remotePort(rpcContextAttachment, url);
        return withRemoteHostPort(keyValues, remoteHost, remotePort);
    }

    /**
     * 相关处理委托给 {@code url.getHost}。
     *
     * @param url 本次操作使用的 URL
     */
    private String remoteHost(RpcContextAttachment rpcContextAttachment, URL url) {
        String remoteHost = url != null ? url.getHost() : null;
        return remoteHost != null ? remoteHost : rpcContextAttachment.getRemoteHost();
    }

    /**
     * 对端端口有值时返回 {@code remotePort}。相关处理委托给 {@code url.getPort}。
     *
     * @param url 本次操作使用的 URL
     */
    private int remotePort(RpcContextAttachment rpcContextAttachment, URL url) {
        Integer remotePort = url != null ? url.getPort() : null;
        if (remotePort != null) {
            return remotePort;
        }
        return rpcContextAttachment.getRemotePort() != 0
                ? rpcContextAttachment.getRemotePort()
                : rpcContextAttachment.getLocalPort();
    }

    /**
     * {@code remotePort == 0} 成立时返回 {@code keyValues}。
     *
     * @param keyValues 键多个值
     * @param remoteHostName 远端主机名名称
     * @param remotePort 对端端口
     */
    private KeyValues withRemoteHostPort(KeyValues keyValues, String remoteHostName, int remotePort) {
        keyValues = appendNonNull(keyValues, NET_PEER_NAME, remoteHostName);
        if (remotePort == 0) {
            return keyValues;
        }
        return appendNonNull(keyValues, NET_PEER_PORT, String.valueOf(remotePort));
    }

    /**
     * 结果取自 {@code super.getContextualName(context.getInvocation())}。
     *
     * @param context 上下文
     * @see org.apache.dubbo.tracing.AbstractDefaultDubboObservationConvention#getContextualName
     */
    @Override
    public String getContextualName(DubboClientContext context) {
        return super.getContextualName(context.getInvocation());
    }
}
