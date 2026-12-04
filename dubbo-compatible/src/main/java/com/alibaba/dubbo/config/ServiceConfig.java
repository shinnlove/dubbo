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
package com.alibaba.dubbo.config;

import org.apache.dubbo.config.annotation.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.config.ServiceConfig}。
 */
@Deprecated
public class ServiceConfig<T> extends org.apache.dubbo.config.ServiceConfig<T> {

    public ServiceConfig() {}

    /**
     * 将 {@code service} 传给父类构造器。
     *
     * @param service 服务
     */
    public ServiceConfig(Service service) {
        super(service);
    }

    /**
     * 设置提供者。具体调用 {@code super.setProvider(provider)}。
     *
     * @param provider 提供者
     */
    public void setProvider(com.alibaba.dubbo.config.ProviderConfig provider) {
        super.setProvider(provider);
    }

    /**
     * 设置应用。具体调用 {@code super.setApplication(application)}。
     *
     * @param application 应用
     */
    public void setApplication(com.alibaba.dubbo.config.ApplicationConfig application) {
        super.setApplication(application);
    }

    /**
     * 设置模块。具体调用 {@code super.setModule(module)}。
     *
     * @param module 模块
     */
    public void setModule(com.alibaba.dubbo.config.ModuleConfig module) {
        super.setModule(module);
    }

    /**
     * 设置注册中心。具体调用 {@code super.setRegistry(registry)}。
     *
     * @param registry 注册中心
     */
    public void setRegistry(com.alibaba.dubbo.config.RegistryConfig registry) {
        super.setRegistry(registry);
    }

    /**
     * 添加方法。具体调用 {@code super.addMethod(methodConfig)}。
     *
     * @param methodConfig 方法配置
     */
    public void addMethod(com.alibaba.dubbo.config.MethodConfig methodConfig) {
        super.addMethod(methodConfig);
    }

    /**
     * 读取监控器。监控器配置为空时返回 {@code null}。
     *
     * @return 监控器
     */
    public com.alibaba.dubbo.config.MonitorConfig getMonitor() {
        org.apache.dubbo.config.MonitorConfig monitorConfig = super.getMonitor();
        if (monitorConfig == null) {
            return null;
        }
        if (monitorConfig instanceof com.alibaba.dubbo.config.MonitorConfig) {
            return (com.alibaba.dubbo.config.MonitorConfig) monitorConfig;
        }
        throw new IllegalArgumentException("Monitor has not been set with type com.alibaba.dubbo.config.MonitorConfig. "
                + "Found " + monitorConfig.getClass().getName() + " instead.");
    }

    /**
     * 设置监控器。具体调用 {@code super.setMonitor(monitor)}。
     *
     * @param monitor 监控器
     */
    public void setMonitor(com.alibaba.dubbo.config.MonitorConfig monitor) {
        super.setMonitor(monitor);
    }

    /**
     * 设置协议。具体调用 {@code super.setProtocol(protocol)}。
     *
     * @param protocol 协议
     */
    public void setProtocol(com.alibaba.dubbo.config.ProtocolConfig protocol) {
        super.setProtocol(protocol);
    }

    /**
     * 设置降级模拟。
     *
     * @param mock 降级模拟
     */
    public void setMock(Boolean mock) {
        if (mock == null) {
            setMock((String) null);
        } else {
            setMock(String.valueOf(mock));
        }
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code setProtocols(convertProviderToProtocol(providers))}。
     */
    public void setProviders(List<ProviderConfig> providers) {
        setProtocols(convertProviderToProtocol(providers));
    }

    /**
     * {@code providers == null || providers.isEmpty()} 成立时返回 {@code null}。
     * 通过 {@code protocols} 追加条目。
     */
    private static List<ProtocolConfig> convertProviderToProtocol(List<ProviderConfig> providers) {
        if (providers == null || providers.isEmpty()) {
            return null;
        }
        List<ProtocolConfig> protocols = new ArrayList<>(providers.size());
        for (ProviderConfig provider : providers) {
            protocols.add(convertProviderToProtocol(provider));
        }
        return protocols;
    }

    /**
     * 相关处理委托给 {@code protocol.setName}。
     *
     * @param provider 提供者
     */
    private static ProtocolConfig convertProviderToProtocol(ProviderConfig provider) {
        ProtocolConfig protocol = new ProtocolConfig();
        protocol.setName(provider.getProtocol().getName());
        protocol.setServer(provider.getServer());
        protocol.setClient(provider.getClient());
        protocol.setCodec(provider.getCodec());
        protocol.setHost(provider.getHost());
        protocol.setPort(provider.getPort());
        protocol.setPath(provider.getPath());
        protocol.setPayload(provider.getPayload());
        protocol.setThreads(provider.getThreads());
        protocol.setParameters(provider.getParameters());
        return protocol;
    }

    /**
     * 相关处理委托给 {@code provider.setProtocol}。
     *
     * @param protocol 协议
     */
    private static ProviderConfig convertProtocolToProvider(ProtocolConfig protocol) {
        ProviderConfig provider = new ProviderConfig();
        provider.setProtocol(protocol);
        provider.setServer(protocol.getServer());
        provider.setClient(protocol.getClient());
        provider.setCodec(protocol.getCodec());
        provider.setHost(protocol.getHost());
        provider.setPort(protocol.getPort());
        provider.setPath(protocol.getPath());
        provider.setPayload(protocol.getPayload());
        provider.setThreads(protocol.getThreads());
        provider.setParameters(protocol.getParameters());
        return provider;
    }
}
