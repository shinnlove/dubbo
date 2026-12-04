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

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.config.ProviderConfig}。
 */
@Deprecated
public class ProviderConfig extends org.apache.dubbo.config.ProviderConfig {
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
     * 设置协议。
     * 具体调用 {@code setProtocol(new com.alibaba.dubbo.config.ProtocolConfig(protocol))}。
     *
     * @param protocol 协议
     * @see org.apache.dubbo.config.ProviderConfig#setProtocol
     */
    @Override
    public void setProtocol(String protocol) {
        setProtocol(new com.alibaba.dubbo.config.ProtocolConfig(protocol));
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
}
