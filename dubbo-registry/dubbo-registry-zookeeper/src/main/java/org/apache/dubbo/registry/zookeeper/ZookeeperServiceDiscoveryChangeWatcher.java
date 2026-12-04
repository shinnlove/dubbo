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

import org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.registry.RegistryNotifier;
import org.apache.dubbo.registry.client.ServiceDiscovery;
import org.apache.dubbo.registry.client.ServiceInstance;
import org.apache.dubbo.registry.client.event.ServiceInstancesChangedEvent;
import org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener;
import org.apache.dubbo.rpc.model.ScopeModelUtil;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.api.CuratorWatcher;
import org.apache.curator.framework.state.ConnectionState;
import org.apache.curator.x.discovery.ServiceCache;
import org.apache.curator.x.discovery.details.ServiceCacheListener;
import org.apache.zookeeper.Watcher;

/**
 * ZooKeeper 注册与订阅中的 {@code ZookeeperServiceDiscoveryChangeWatcher}。
 * 承接 {@code ServiceCacheListener} 的约定。
 *
 * Zookeeper {@link ServiceDiscovery} Change {@link CuratorWatcher watcher} only interests in
 * {@link Watcher.Event.EventType#NodeChildrenChanged} and {@link Watcher.Event.EventType#NodeDataChanged} event types,
 * which will multicast a {@link ServiceInstancesChangedEvent} when the service node has been changed.
 *
 * @since 2.7.5
 */
public class ZookeeperServiceDiscoveryChangeWatcher implements ServiceCacheListener {
    /** 监听器集合。保存 {@link #getListeners} 返回的值。 */
    private final Set<ServiceInstancesChangedListener> listeners = new ConcurrentHashSet<>();

    /** 缓存实例。保存 {@link #getCacheInstance} 返回的值。 */
    private final ServiceCache<ZookeeperInstance> cacheInstance;

    /** ZooKeeper服务发现。 */
    private final ZookeeperServiceDiscovery zookeeperServiceDiscovery;

    /** 在 {@link #cacheChanged} 中通过 {@code notify} 访问的 {@code RegistryNotifier}。 */
    private final RegistryNotifier notifier;

    /** 服务名。 */
    private final String serviceName;

    /** 在 {@link #cacheChanged} 中通过 {@code await} 访问的 {@code CountDownLatch}。 */
    private final CountDownLatch latch;

    /**
     * 构造时保存ZooKeeper服务发现、缓存实例、服务名。
     *
     * @param zookeeperServiceDiscovery ZooKeeper服务发现
     * @param cacheInstance 缓存实例
     * @param serviceName 服务名
     */
    public ZookeeperServiceDiscoveryChangeWatcher(
            ZookeeperServiceDiscovery zookeeperServiceDiscovery,
            ServiceCache<ZookeeperInstance> cacheInstance,
            String serviceName,
            CountDownLatch latch) {
        this.zookeeperServiceDiscovery = zookeeperServiceDiscovery;
        this.cacheInstance = cacheInstance;
        this.serviceName = serviceName;
        this.notifier =
                new RegistryNotifier(
                        zookeeperServiceDiscovery.getUrl(),
                        zookeeperServiceDiscovery.getDelay(),
                        ScopeModelUtil.getFrameworkModel(
                                        zookeeperServiceDiscovery.getUrl().getScopeModel())
                                .getBeanFactory()
                                .getBean(FrameworkExecutorRepository.class)
                                .getServiceDiscoveryAddressNotificationExecutor()) {
                    @Override
                    protected void doNotify(Object rawAddresses) {
                        listeners.forEach(listener -> listener.onEvent((ServiceInstancesChangedEvent) rawAddresses));
                    }
                };
        this.latch = latch;
    }

    /**
     * 相关处理委托给 {@code notifier.notify}。
     */
    @Override
    public void cacheChanged() {
        try {
            latch.await();
        } catch (InterruptedException ignore) {
            Thread.currentThread().interrupt();
        }

        List<ServiceInstance> instanceList = zookeeperServiceDiscovery.getInstances(serviceName);
        notifier.notify(new ServiceInstancesChangedEvent(serviceName, instanceList));
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param curatorFramework Curator框架
     * @param connectionState 连接状态
     */
    @Override
    public void stateChanged(CuratorFramework curatorFramework, ConnectionState connectionState) {
        // ignore: taken care by curator ServiceDiscovery
    }

    /**
     * 读取缓存实例。
     *
     * @return 缓存实例
     */
    public ServiceCache<ZookeeperInstance> getCacheInstance() {
        return cacheInstance;
    }

    /**
     * 读取监听器集合。
     *
     * @return 监听器集合
     */
    public Set<ServiceInstancesChangedListener> getListeners() {
        return listeners;
    }

    /**
     * 添加监听器。具体调用 {@code listeners.add(listener)}。
     *
     * @param listener 监听器
     */
    public void addListener(ServiceInstancesChangedListener listener) {
        listeners.add(listener);
    }
}
