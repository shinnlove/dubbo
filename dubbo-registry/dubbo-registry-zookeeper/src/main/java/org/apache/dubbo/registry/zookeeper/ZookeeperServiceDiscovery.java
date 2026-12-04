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
package org.apache.dubbo.registry.zookeeper;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.function.ThrowableConsumer;
import org.apache.dubbo.common.function.ThrowableFunction;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.registry.client.AbstractServiceDiscovery;
import org.apache.dubbo.registry.client.ServiceDiscovery;
import org.apache.dubbo.registry.client.ServiceInstance;
import org.apache.dubbo.registry.client.event.ServiceInstancesChangedEvent;
import org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.api.CuratorWatcher;
import org.apache.curator.x.discovery.ServiceCache;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_ZOOKEEPER_EXCEPTION;
import static org.apache.dubbo.common.function.ThrowableFunction.execute;
import static org.apache.dubbo.metadata.RevisionResolver.EMPTY_REVISION;
import static org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils.EXPORTED_SERVICES_REVISION_PROPERTY_NAME;
import static org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils.getExportedServicesRevision;
import static org.apache.dubbo.registry.zookeeper.util.CuratorFrameworkUtils.build;
import static org.apache.dubbo.registry.zookeeper.util.CuratorFrameworkUtils.buildCuratorFramework;
import static org.apache.dubbo.registry.zookeeper.util.CuratorFrameworkUtils.buildServiceDiscovery;
import static org.apache.dubbo.registry.zookeeper.util.CuratorFrameworkUtils.getRootPath;
import static org.apache.dubbo.rpc.RpcException.REGISTRY_EXCEPTION;

/**
 * 应用级 ZooKeeper 适配器。将 Dubbo 实例转换成 Curator 使用的实例结构，按应用名登记与监听。
 *
 * Zookeeper {@link ServiceDiscovery} implementation based on
 * <a href="https://curator.apache.org/curator-x-discovery/index.html">Apache Curator X Discovery</a>
 * <p>
 * TODO, replace curator CuratorFramework with dubbo ZookeeperClient
 */
public class ZookeeperServiceDiscovery extends AbstractServiceDiscovery {

    /** 记录 ZookeeperServiceDiscovery 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    public static final String DEFAULT_GROUP = "/services";

    /** Curator框架。 */
    private final CuratorFramework curatorFramework;

    /** 根节点路径。 */
    private final String rootPath;

    /** 服务发现组件。 */
    private final org.apache.curator.x.discovery.ServiceDiscovery<ZookeeperInstance> serviceDiscovery;

    /**
     * {@code watcherCaches}的索引，映射类型为 {@code ConcurrentHashMap<String, ZookeeperServiceDiscoveryChangeWatcher>}。
     *
     * The Key is watched Zookeeper path, the value is an instance of {@link CuratorWatcher}
     */
    private final ConcurrentHashMap<String, ZookeeperServiceDiscoveryChangeWatcher> watcherCaches =
            new ConcurrentHashMap<>();

    /**
     * 使用应用作用域模型、注册中心URL 创建 {@code ZookeeperServiceDiscovery}。
     *
     * @param applicationModel 应用作用域模型
     * @param registryURL 注册中心URL
     */
    public ZookeeperServiceDiscovery(ApplicationModel applicationModel, URL registryURL) {
        super(applicationModel, registryURL);
        try {
            this.curatorFramework = buildCuratorFramework(registryURL, this);
            this.rootPath = getRootPath(registryURL);
            this.serviceDiscovery = buildServiceDiscovery(curatorFramework, rootPath);
            this.serviceDiscovery.start();
        } catch (Exception e) {
            throw new IllegalStateException("Create zookeeper service discovery failed.", e);
        }
    }

    /**
     * 执行期间关闭 {@code serviceDiscovery}。
     *
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doDestroy
     */
    @Override
    public void doDestroy() throws Exception {
        serviceDiscovery.close();
        curatorFramework.close();
        watcherCaches.clear();
    }

    /**
     * 相关处理委托给 {@code serviceDiscovery.registerService}。
     *
     * @param serviceInstance 服务实例
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doRegister
     */
    @Override
    public void doRegister(ServiceInstance serviceInstance) {
        try {
            serviceDiscovery.registerService(build(serviceInstance));
        } catch (Exception e) {
            throw new RpcException(REGISTRY_EXCEPTION, "Failed register instance " + serviceInstance.toString(), e);
        }
    }

    /**
     * 内部调用 {@link #doInServiceRegistry}。
     *
     * @param serviceInstance 服务实例
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doUnregister
     */
    @Override
    public void doUnregister(ServiceInstance serviceInstance) throws RuntimeException {
        if (serviceInstance != null) {
            doInServiceRegistry(serviceDiscovery -> serviceDiscovery.unregisterService(build(serviceInstance)));
        }
    }

    /**
     * 相关处理委托给 {@code serviceDiscovery.updateService}。
     *
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doUpdate
     */
    @Override
    protected void doUpdate(ServiceInstance oldServiceInstance, ServiceInstance newServiceInstance)
            throws RuntimeException {
        if (EMPTY_REVISION.equals(getExportedServicesRevision(newServiceInstance))
                || EMPTY_REVISION.equals(
                        oldServiceInstance.getMetadata().get(EXPORTED_SERVICES_REVISION_PROPERTY_NAME))) {
            super.doUpdate(oldServiceInstance, newServiceInstance);
            return;
        }

        org.apache.curator.x.discovery.ServiceInstance<ZookeeperInstance> oldInstance = build(oldServiceInstance);
        org.apache.curator.x.discovery.ServiceInstance<ZookeeperInstance> newInstance = build(newServiceInstance);
        if (!Objects.equals(newInstance.getName(), oldInstance.getName())
                || !Objects.equals(newInstance.getId(), oldInstance.getId())) {
            // Ignore if id changed. Should unregister first.
            super.doUpdate(oldServiceInstance, newServiceInstance);
            return;
        }

        try {
            this.serviceInstance = newServiceInstance;
            reportMetadata(newServiceInstance.getServiceMetadata());
            serviceDiscovery.updateService(newInstance);
        } catch (Exception e) {
            throw new RpcException(REGISTRY_EXCEPTION, "Failed register instance " + newServiceInstance.toString(), e);
        }
    }

    /**
     * 读取服务集合。
     * 结果取自 {@code doInServiceDiscovery(s -> new LinkedHashSet<>(s.queryForNames()))}。
     *
     * @return 服务集合
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getServices
     */
    @Override
    public Set<String> getServices() {
        return doInServiceDiscovery(s -> new LinkedHashSet<>(s.queryForNames()));
    }

    /**
     * 读取实例集合。
     * 结果取自 {@code doInServiceDiscovery(s -> build(registryURL, s.queryForInstances(serviceName)))}。
     *
     * @param serviceName 服务名
     * @return 实例集合
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getInstances
     */
    @Override
    public List<ServiceInstance> getInstances(String serviceName) throws NullPointerException {
        return doInServiceDiscovery(s -> build(registryURL, s.queryForInstances(serviceName)));
    }

    /**
     * 添加服务实例集合变化监听器。{@code !instanceListeners.add(listener)} 成立时直接结束处理。
     *
     * @param listener 监听器
     * @throws IllegalArgumentException 输入不符合方法约定
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#addServiceInstancesChangedListener
     */
    @Override
    public void addServiceInstancesChangedListener(ServiceInstancesChangedListener listener)
            throws NullPointerException, IllegalArgumentException {
        // check if listener has already been added through another interface/service
        if (!instanceListeners.add(listener)) {
            return;
        }
        listener.getServiceNames().forEach(serviceName -> registerServiceWatcher(serviceName, listener));
    }

    /**
     * 移除服务实例集合变化监听器。{@code !instanceListeners.remove(listener)} 成立时直接结束处理。
     *
     * @param listener 监听器
     * @throws IllegalArgumentException 输入不符合方法约定
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#removeServiceInstancesChangedListener
     */
    @Override
    public void removeServiceInstancesChangedListener(ServiceInstancesChangedListener listener)
            throws IllegalArgumentException {
        if (!instanceListeners.remove(listener)) {
            return;
        }
        listener.getServiceNames().forEach(serviceName -> {
            ZookeeperServiceDiscoveryChangeWatcher watcher = watcherCaches.get(serviceName);
            if (watcher != null) {
                watcher.getListeners().remove(listener);
                if (watcher.getListeners().isEmpty()) {
                    watcherCaches.remove(serviceName);
                    try {
                        watcher.getCacheInstance().close();
                    } catch (IOException e) {
                        logger.error(
                                REGISTRY_ZOOKEEPER_EXCEPTION,
                                "curator stop watch failed",
                                "",
                                "Curator Stop service discovery watch failed. Service Name: " + serviceName);
                    }
                }
            }
        });
    }

    /**
     * 判断可用状态条件是否成立。
     * 判定条件为 {@code !isDestroy() && isConnected() && CollectionUtils.isNotEmpty(getServices())}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#isAvailable
     */
    @Override
    public boolean isAvailable() {
        // Fix the issue of timeout for all calls to the isAvailable method after the zookeeper is disconnected
        return !isDestroy() && isConnected() && CollectionUtils.isNotEmpty(getServices());
    }

    /**
     * 判断已连接条件是否成立。
     * {@code curatorFramework == null || curatorFramework.getZookeeperClient() == null} 成立时返回 {@code false}。
     *
     * @return 条件是否成立
     */
    private boolean isConnected() {
        if (curatorFramework == null || curatorFramework.getZookeeperClient() == null) {
            return false;
        }
        return curatorFramework.getZookeeperClient().isConnected();
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code ThrowableConsumer.execute(serviceDiscovery, s -> consumer.accept(s))}。
     *
     * @param consumer 消费者
     */
    private void doInServiceRegistry(ThrowableConsumer<org.apache.curator.x.discovery.ServiceDiscovery> consumer) {
        ThrowableConsumer.execute(serviceDiscovery, s -> consumer.accept(s));
    }

    /**
     * 结果取自 {@code execute(serviceDiscovery, function)}。
     *
     * @param <R> 此方法使用的类型参数
     */
    private <R> R doInServiceDiscovery(ThrowableFunction<org.apache.curator.x.discovery.ServiceDiscovery, R> function) {
        return execute(serviceDiscovery, function);
    }

    /**
     * 其中读取实例集合的步骤交给 {@link #getInstances}。
     *
     * @param serviceName 服务名
     * @param listener 监听器
     */
    protected void registerServiceWatcher(String serviceName, ServiceInstancesChangedListener listener) {
        CountDownLatch latch = new CountDownLatch(1);

        ZookeeperServiceDiscoveryChangeWatcher watcher =
                ConcurrentHashMapUtils.computeIfAbsent(watcherCaches, serviceName, name -> {
                    ServiceCache<ZookeeperInstance> serviceCache =
                            serviceDiscovery.serviceCacheBuilder().name(name).build();
                    ZookeeperServiceDiscoveryChangeWatcher newer =
                            new ZookeeperServiceDiscoveryChangeWatcher(this, serviceCache, name, latch);
                    serviceCache.addListener(newer);

                    try {
                        serviceCache.start();
                    } catch (Exception e) {
                        throw new RpcException(REGISTRY_EXCEPTION, "Failed subscribe service: " + name, e);
                    }

                    return newer;
                });

        watcher.addListener(listener);
        listener.onEvent(new ServiceInstancesChangedEvent(serviceName, this.getInstances(serviceName)));
        latch.countDown();
    }
}
