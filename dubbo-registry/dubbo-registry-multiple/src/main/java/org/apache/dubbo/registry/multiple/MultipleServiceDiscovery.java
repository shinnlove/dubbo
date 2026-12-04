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
package org.apache.dubbo.registry.multiple;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.client.ServiceDiscovery;
import org.apache.dubbo.registry.client.ServiceDiscoveryFactory;
import org.apache.dubbo.registry.client.ServiceInstance;
import org.apache.dubbo.registry.client.event.ServiceInstancesChangedEvent;
import org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;

/**
 * 服务注册与发现中的 {@code MultipleServiceDiscovery}。
 * 承接 {@link org.apache.dubbo.registry.client.ServiceDiscovery} 的约定。
 * 主要处理入口为 {@code createListener}。
 */
public class MultipleServiceDiscovery implements ServiceDiscovery {
    /** 参数键，取值为 {@code "child."}。 */
    public static final String REGISTRY_PREFIX_KEY = "child.";

    /** 字符串常量，取值为 {@code "registry-type"}。 */
    private static final String REGISTRY_TYPE = "registry-type";

    /** 字符串常量，取值为 {@code "service"}。 */
    private static final String SERVICE = "service";

    /** {@code serviceDiscoveries}的索引，映射类型为 {@code Map<String, ServiceDiscovery>}。 */
    private final Map<String, ServiceDiscovery> serviceDiscoveries = new ConcurrentHashMap<>();

    /** 注册中心URL。保存 {@link #getUrl} 返回的值。 */
    private URL registryURL;

    /** 应用名称。 */
    private String applicationName;

    /** 由 {@link #destroy} 更新，{@link #isDestroy} 读取。 */
    private volatile boolean isDestroy;

    /**
     * 构造时保存注册中心URL。
     *
     * @param registryURL 注册中心URL
     */
    public MultipleServiceDiscovery(URL registryURL) {
        this.registryURL = registryURL;
        this.applicationName = registryURL.getApplication();

        Map<String, String> parameters = registryURL.getParameters();
        for (String key : parameters.keySet()) {
            if (key.startsWith(REGISTRY_PREFIX_KEY)) {
                URL url = URL.valueOf(registryURL.getParameter(key))
                        .addParameter(CommonConstants.APPLICATION_KEY, applicationName)
                        .addParameter(REGISTRY_TYPE, SERVICE);
                ServiceDiscovery serviceDiscovery =
                        ServiceDiscoveryFactory.getExtension(url).getServiceDiscovery(url);
                serviceDiscoveries.put(key, serviceDiscovery);
            }
        }
    }

    /**
     * 读取注册中心URL。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getUrl
     */
    @Override
    public URL getUrl() {
        return registryURL;
    }

    /**
     * 将 {@code true} 保存到字段 {@code isDestroy}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#destroy
     */
    @Override
    public void destroy() throws Exception {
        this.isDestroy = true;
        for (ServiceDiscovery serviceDiscovery : serviceDiscoveries.values()) {
            serviceDiscovery.destroy();
        }
    }

    /**
     * 返回字段 {@code isDestroy}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#isDestroy
     */
    @Override
    public boolean isDestroy() {
        return isDestroy;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.register())}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#register
     */
    @Override
    public void register() throws RuntimeException {
        serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.register());
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.update())}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#update
     */
    @Override
    public void update() throws RuntimeException {
        serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.update());
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.unregister())}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#unregister
     */
    @Override
    public void unregister() throws RuntimeException {
        serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.unregister());
    }

    /**
     * 添加服务实例集合变化监听器。
     * 相关处理委托给 {@code serviceDiscovery.addServiceInstancesChangedListener}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#addServiceInstancesChangedListener
     */
    @Override
    public void addServiceInstancesChangedListener(ServiceInstancesChangedListener listener)
            throws NullPointerException, IllegalArgumentException {
        MultiServiceInstancesChangedListener multiListener = (MultiServiceInstancesChangedListener) listener;

        for (String registryKey : serviceDiscoveries.keySet()) {
            ServiceDiscovery serviceDiscovery = serviceDiscoveries.get(registryKey);
            SingleServiceInstancesChangedListener singleListener = multiListener.getAndComputeIfAbsent(
                    registryKey,
                    k -> new SingleServiceInstancesChangedListener(
                            listener.getServiceNames(), serviceDiscovery, multiListener));
            serviceDiscovery.addServiceInstancesChangedListener(singleListener);
        }
    }

    /**
     * 新建并返回 {@code MultiServiceInstancesChangedListener}。
     *
     * @param serviceNames 应用服务名集合
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#createListener
     */
    @Override
    public ServiceInstancesChangedListener createListener(Set<String> serviceNames) {
        return new MultiServiceInstancesChangedListener(serviceNames, this);
    }

    /**
     * 读取实例集合。相关处理委托给 {@code serviceInstanceList.addAll}。
     *
     * @param serviceName 服务名
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getInstances
     */
    @Override
    public List<ServiceInstance> getInstances(String serviceName) {
        List<ServiceInstance> serviceInstanceList = new ArrayList<>();
        for (ServiceDiscovery serviceDiscovery : serviceDiscoveries.values()) {
            serviceInstanceList.addAll(serviceDiscovery.getInstances(serviceName));
        }
        return serviceInstanceList;
    }

    /**
     * 读取服务集合。相关处理委托给 {@code services.addAll}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getServices
     */
    @Override
    public Set<String> getServices() {
        Set<String> services = new HashSet<>();
        for (ServiceDiscovery serviceDiscovery : serviceDiscoveries.values()) {
            services.addAll(serviceDiscovery.getServices());
        }
        return services;
    }

    /**
     * 读取本地实例。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getLocalInstance
     */
    @Override
    public ServiceInstance getLocalInstance() {
        return null;
    }

    /**
     * 读取本地元数据。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getLocalMetadata()
     */
    @Override
    public MetadataInfo getLocalMetadata() {
        throw new UnsupportedOperationException(
                "Multiple registry implementation does not support getMetadata() method.");
    }

    /**
     * 读取本地元数据。相关处理委托给 {@code serviceDiscoveries.values}。
     *
     * @param revision 元数据版本标识
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getLocalMetadata(String)
     */
    @Override
    public MetadataInfo getLocalMetadata(String revision) {
        MetadataInfo metadataInfo = MetadataInfo.EMPTY;
        for (ServiceDiscovery serviceDiscovery : serviceDiscoveries.values()) {
            MetadataInfo remoteMetadata = serviceDiscovery.getLocalMetadata(revision);
            if (!Objects.equals(MetadataInfo.EMPTY, remoteMetadata)) {
                metadataInfo = remoteMetadata;
                break;
            }
        }
        return metadataInfo;
    }

    /**
     * 读取远端元数据。
     *
     * @param revision 元数据版本标识
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getRemoteMetadata(String)
     */
    @Override
    public MetadataInfo getRemoteMetadata(String revision) {
        throw new UnsupportedOperationException(
                "Multiple registry implementation does not support getMetadata() method.");
    }

    /**
     * 读取远端元数据。相关处理委托给 {@code serviceDiscoveries.values}。
     *
     * @param revision 元数据版本标识
     * @param instances 实例集合
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getRemoteMetadata(String,java.util.List)
     */
    @Override
    public MetadataInfo getRemoteMetadata(String revision, List<ServiceInstance> instances) {
        MetadataInfo metadataInfo = MetadataInfo.EMPTY;
        for (ServiceDiscovery serviceDiscovery : serviceDiscoveries.values()) {
            MetadataInfo remoteMetadata = serviceDiscovery.getRemoteMetadata(revision, instances);
            if (!Objects.equals(MetadataInfo.EMPTY, remoteMetadata)) {
                metadataInfo = remoteMetadata;
                break;
            }
        }
        return metadataInfo;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.register(url))}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.RegistryService#register
     */
    @Override
    public void register(URL url) {
        serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.register(url));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.unregister(url))}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.RegistryService#unregister
     */
    @Override
    public void unregister(URL url) {
        serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.unregister(url));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.subscribe(url, listener))}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.RegistryService#subscribe
     */
    @Override
    public void subscribe(URL url, NotifyListener listener) {
        serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.subscribe(url, listener));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.unsubscribe(url, listener))}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.RegistryService#unsubscribe
     */
    @Override
    public void unsubscribe(URL url, NotifyListener listener) {
        serviceDiscoveries.values().forEach(serviceDiscovery -> serviceDiscovery.unsubscribe(url, listener));
    }

    @Override
    public List<URL> lookup(URL url) {
        throw new UnsupportedOperationException("Multiple registry implementation does not support lookup() method.");
    }

    /**
     * 服务注册与发现中的监听器。
     * 承接 {@link org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener} 的约定。
     */
    protected static class MultiServiceInstancesChangedListener extends ServiceInstancesChangedListener {
        /** {@code singleListenerMap}的索引，映射类型为 {@code ConcurrentMap<String, SingleServiceInstancesChangedListener>}。 */
        private final ConcurrentMap<String, SingleServiceInstancesChangedListener> singleListenerMap;

        /**
         * 使用应用服务名集合、服务发现组件 创建 {@code MultiServiceInstancesChangedListener}。
         *
         * @param serviceNames 应用服务名集合
         * @param serviceDiscovery 服务发现组件
         */
        public MultiServiceInstancesChangedListener(Set<String> serviceNames, ServiceDiscovery serviceDiscovery) {
            super(serviceNames, serviceDiscovery);
            this.singleListenerMap = new ConcurrentHashMap<>();
        }

        /**
         * 处理事件。通过 {@code serviceInstances} 追加条目。
         *
         * @param event 事件
         * @see org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener#onEvent
         */
        @Override
        public void onEvent(ServiceInstancesChangedEvent event) {
            List<ServiceInstance> serviceInstances = new ArrayList<>();
            for (SingleServiceInstancesChangedListener singleListener : singleListenerMap.values()) {
                if (null != singleListener.event && null != singleListener.event.getServiceInstances()) {
                    for (ServiceInstance serviceInstance : singleListener.event.getServiceInstances()) {
                        if (!serviceInstances.contains(serviceInstance)) {
                            serviceInstances.add(serviceInstance);
                        }
                    }
                }
            }

            super.onEvent(new ServiceInstancesChangedEvent(event.getServiceName(), serviceInstances));
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code singleListenerMap.put(registryKey, singleListener)}。
         *
         * @param registryKey 注册中心键
         */
        public void putSingleListener(String registryKey, SingleServiceInstancesChangedListener singleListener) {
            singleListenerMap.put(registryKey, singleListener);
        }

        /**
         * 结果取自 {@code ConcurrentHashMapUtils.computeIfAbsent(singleListenerMap, registryKey, func)}。
         *
         * @param registryKey 注册中心键
         */
        public SingleServiceInstancesChangedListener getAndComputeIfAbsent(
                String registryKey, Function<String, SingleServiceInstancesChangedListener> func) {
            return ConcurrentHashMapUtils.computeIfAbsent(singleListenerMap, registryKey, func);
        }
    }

    /**
     * 服务注册与发现中的监听器。
     * 承接 {@link org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener} 的约定。
     */
    protected static class SingleServiceInstancesChangedListener extends ServiceInstancesChangedListener {
        /** 在 {@link #onEvent} 中通过 {@code onEvent} 访问的 {@code MultiServiceInstancesChangedListener}。 */
        private final MultiServiceInstancesChangedListener multiListener;

        /** 事件。由 {@link #onEvent} 更新的状态。 */
        volatile ServiceInstancesChangedEvent event;

        /**
         * 构造时保存{@code multiListener}。
         *
         * @param serviceNames 应用服务名集合
         * @param serviceDiscovery 服务发现组件
         */
        public SingleServiceInstancesChangedListener(
                Set<String> serviceNames,
                ServiceDiscovery serviceDiscovery,
                MultiServiceInstancesChangedListener multiListener) {
            super(serviceNames, serviceDiscovery);
            this.multiListener = multiListener;
        }

        /**
         * 设置事件。
         *
         * @param event 事件
         * @see org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener#onEvent
         */
        @Override
        public void onEvent(ServiceInstancesChangedEvent event) {
            this.event = event;
            if (multiListener != null) {
                multiListener.onEvent(event);
            }
        }
    }
}
