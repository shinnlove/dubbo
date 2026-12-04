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
package org.apache.dubbo.config.integration.multiple.servicediscoveryregistry;

import org.apache.dubbo.registry.client.ServiceDiscoveryRegistry;
import org.apache.dubbo.registry.client.metadata.MetadataServiceDelegation;

/**
 * The instance to wrap {@link org.apache.dubbo.registry.client.ServiceDiscoveryRegistry}
 */
public class ServiceDiscoveryRegistryInfoWrapper {

    /** 由 {@link #setServiceDiscoveryRegistry} 更新，{@link #getServiceDiscoveryRegistry} 读取。 */
    private ServiceDiscoveryRegistry serviceDiscoveryRegistry;

    private MetadataServiceDelegation inMemoryWritableMetadataService;

    /** 由 {@link #setRegistered} 更新，{@link #isRegistered} 读取。 */
    private boolean registered;

    /** 由 {@link #setSubscribed} 更新，{@link #isSubscribed} 读取。 */
    private boolean subscribed;

    /** 由 {@link #setHost} 更新，{@link #getHost} 读取。 */
    private String host;

    /** 由 {@link #setPort} 更新，{@link #getPort} 读取。 */
    private int port;

    /**
     * 读取服务发现注册中心。
     *
     * @return 服务发现注册中心
     */
    public ServiceDiscoveryRegistry getServiceDiscoveryRegistry() {
        return serviceDiscoveryRegistry;
    }

    /**
     * 设置服务发现注册中心。
     *
     * @param serviceDiscoveryRegistry 服务发现注册中心
     */
    public void setServiceDiscoveryRegistry(ServiceDiscoveryRegistry serviceDiscoveryRegistry) {
        this.serviceDiscoveryRegistry = serviceDiscoveryRegistry;
    }

    /**
     * 读取已注册。
     *
     * @return 条件是否成立
     */
    public boolean isRegistered() {
        return registered;
    }

    /**
     * 设置已注册。
     *
     * @param registered 已注册
     */
    public void setRegistered(boolean registered) {
        this.registered = registered;
    }

    /**
     * 读取已订阅。
     *
     * @return 条件是否成立
     */
    public boolean isSubscribed() {
        return subscribed;
    }

    /**
     * 设置已订阅。
     *
     * @param subscribed 已订阅
     */
    public void setSubscribed(boolean subscribed) {
        this.subscribed = subscribed;
    }

    /**
     * 读取主机名。
     *
     * @return 主机名
     */
    public String getHost() {
        return host;
    }

    /**
     * 设置主机名。
     *
     * @param host 主机名
     */
    public void setHost(String host) {
        this.host = host;
    }

    /**
     * 读取端口。
     *
     * @return 端口
     */
    public int getPort() {
        return port;
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public void setPort(int port) {
        this.port = port;
    }
}
