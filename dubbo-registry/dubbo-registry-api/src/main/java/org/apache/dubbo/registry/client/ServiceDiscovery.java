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
package org.apache.dubbo.registry.client;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.lang.Prioritized;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.registry.RegistryService;
import org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener;

import java.util.List;
import java.util.Set;

import static org.apache.dubbo.common.constants.CommonConstants.REGISTRY_DELAY_NOTIFICATION_KEY;

/**
 * 应用级服务发现的接口。实现者通过 {@code createListener} 参与处理。
 *
 * Defines the common operations of Service Discovery, extended and loaded by ServiceDiscoveryFactory
 */
public interface ServiceDiscovery extends RegistryService, Prioritized {

    void register() throws RuntimeException;

    void update() throws RuntimeException;

    void unregister() throws RuntimeException;

    /**
     * 读取服务集合。
     *
     * Gets all service names
     *
     * @return non-null read-only {@link Set}
     */
    Set<String> getServices();

    /**
     * 读取实例集合。
     *
     * @param serviceName 服务名
     * @return 实例集合
     */
    List<ServiceInstance> getInstances(String serviceName) throws NullPointerException;

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param listener 监听器
     */
    default void addServiceInstancesChangedListener(ServiceInstancesChangedListener listener)
            throws NullPointerException, IllegalArgumentException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * unsubscribe to instance change event.
     *
     * @param listener
     * @throws IllegalArgumentException
     */
    default void removeServiceInstancesChangedListener(ServiceInstancesChangedListener listener)
            throws IllegalArgumentException {}

    /**
     * 新建并返回 {@code ServiceInstancesChangedListener}。
     *
     * @param serviceNames 应用服务名集合
     */
    default ServiceInstancesChangedListener createListener(Set<String> serviceNames) {
        return new ServiceInstancesChangedListener(serviceNames, this);
    }

    /**
     * 读取本地实例。
     *
     * @return 本地实例
     */
    ServiceInstance getLocalInstance();

    /**
     * 读取本地元数据。
     *
     * @return 本地元数据
     */
    MetadataInfo getLocalMetadata();

    /**
     * 读取本地元数据。结果取自 {@code getLocalMetadata()}。
     *
     * @param revision 元数据版本标识
     * @return 本地元数据
     */
    default MetadataInfo getLocalMetadata(String revision) {
        return getLocalMetadata();
    }

    /**
     * 读取远端元数据。
     *
     * @param revision 元数据版本标识
     * @return 远端元数据
     */
    MetadataInfo getRemoteMetadata(String revision);

    /**
     * 读取远端元数据。
     *
     * @param revision 元数据版本标识
     * @param instances 实例集合
     * @return 远端元数据
     */
    MetadataInfo getRemoteMetadata(String revision, List<ServiceInstance> instances);

    /**
     * Destroy the {@link ServiceDiscovery}
     *
     * @throws Exception If met with error
     */
    void destroy() throws Exception;

    /**
     * 实现 {@code isDestroy} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isDestroy();

    /**
     * 读取URL。该实现固定返回 {@code null}。
     *
     * @return URL
     */
    default URL getUrl() {
        return null;
    }

    /**
     * 读取延迟。
     * 结果取自 {@code getUrl().getParameter(REGISTRY_DELAY_NOTIFICATION_KEY, 5000)}。
     *
     * @return 延迟
     */
    default long getDelay() {
        return getUrl().getParameter(REGISTRY_DELAY_NOTIFICATION_KEY, 5000);
    }

    /**
     * 判断可用状态条件是否成立。
     * 判定条件为 {@code !isDestroy() && CollectionUtils.isNotEmpty(getServices())}。
     *
     * Get services is the default way for service discovery to be available
     *
     * @return 条件是否成立
     */
    default boolean isAvailable() {
        return !isDestroy() && CollectionUtils.isNotEmpty(getServices());
    }

    /**
     * 转换为字符串。
     *
     * A human-readable description of the implementation
     *
     * @return The description.
     */
    @Override
    String toString();
}
