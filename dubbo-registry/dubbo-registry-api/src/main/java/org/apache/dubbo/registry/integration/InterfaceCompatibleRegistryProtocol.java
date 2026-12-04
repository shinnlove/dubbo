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
package org.apache.dubbo.registry.integration;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.URLBuilder;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.client.ServiceDiscoveryRegistryDirectory;
import org.apache.dubbo.registry.client.migration.MigrationInvoker;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.cluster.Cluster;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;

import static org.apache.dubbo.common.constants.RegistryConstants.REGISTRY_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTRY_PROTOCOL;
import static org.apache.dubbo.registry.Constants.DEFAULT_REGISTRY;

/**
 * 处理 registry 协议的兼容入口，可建立接口级和应用级发现目录。
 * 和 service-discovery-registry 对应的 {@link org.apache.dubbo.registry.integration.RegistryProtocol} 一起看，可区分两种地址来源。
 *
 * RegistryProtocol
 */
public class InterfaceCompatibleRegistryProtocol extends RegistryProtocol {

    /**
     * 读取注册中心URL。相关处理委托给 {@code registryUrl.setProtocol}。
     *
     * @param originInvoker 持有原始发布配置的调用器
     * @return 注册中心URL
     * @see org.apache.dubbo.registry.integration.RegistryProtocol#getRegistryUrl(org.apache.dubbo.rpc.Invoker)
     */
    @Override
    protected URL getRegistryUrl(Invoker<?> originInvoker) {
        URL registryUrl = originInvoker.getUrl();
        if (REGISTRY_PROTOCOL.equals(registryUrl.getProtocol())) {
            String protocol = registryUrl.getParameter(REGISTRY_KEY, DEFAULT_REGISTRY);
            registryUrl = registryUrl.setProtocol(protocol).removeParameter(REGISTRY_KEY);
        }
        return registryUrl;
    }

    /**
     * 读取注册中心URL。相关处理委托给 {@code URLBuilder.from}。
     *
     * @param url 本次操作使用的 URL
     * @return 注册中心URL
     * @see org.apache.dubbo.registry.integration.RegistryProtocol#getRegistryUrl(org.apache.dubbo.common.URL)
     */
    @Override
    protected URL getRegistryUrl(URL url) {
        return URLBuilder.from(url)
                .setProtocol(url.getParameter(REGISTRY_KEY, DEFAULT_REGISTRY))
                .removeParameter(REGISTRY_KEY)
                .build();
    }

    /**
     * 读取调用器。
     *
     * @param <T> 业务接口类型
     * @param cluster 集群
     * @param registry 注册中心
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @return 用于执行目标调用的 Invoker
     * @see org.apache.dubbo.registry.integration.RegistryProtocol#getInvoker
     */
    @Override
    public <T> ClusterInvoker<T> getInvoker(Cluster cluster, Registry registry, Class<T> type, URL url) {
        DynamicDirectory<T> directory = new RegistryDirectory<>(type, url);
        return doCreateInvoker(directory, cluster, registry, type);
    }

    /**
     * 读取服务发现调用器。相关处理委托给 {@code super.getRegistryUrl}。
     *
     * @param <T> 业务接口类型
     * @param cluster 集群
     * @param registry 注册中心
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @return 服务发现调用器
     * @see org.apache.dubbo.registry.integration.RegistryProtocol#getServiceDiscoveryInvoker
     */
    @Override
    public <T> ClusterInvoker<T> getServiceDiscoveryInvoker(
            Cluster cluster, Registry registry, Class<T> type, URL url) {
        registry = getRegistry(super.getRegistryUrl(url));
        DynamicDirectory<T> directory = new ServiceDiscoveryRegistryDirectory<>(type, url);
        return doCreateInvoker(directory, cluster, registry, type);
    }

    /**
     * 新建并返回 {@code MigrationInvoker}。
     *
     * @param <T> 业务接口类型
     * @param registryProtocol 注册中心协议
     * @param cluster 集群
     * @param registry 注册中心
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @param consumerUrl 消费者URL
     * @see org.apache.dubbo.registry.integration.RegistryProtocol#getMigrationInvoker
     */
    @Override
    protected <T> ClusterInvoker<T> getMigrationInvoker(
            RegistryProtocol registryProtocol,
            Cluster cluster,
            Registry registry,
            Class<T> type,
            URL url,
            URL consumerUrl) {
        //        ClusterInvoker<T> invoker = getInvoker(cluster, registry, type, url);
        return new MigrationInvoker<>(registryProtocol, cluster, registry, type, url, consumerUrl);
    }
}
