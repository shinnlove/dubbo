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
package org.apache.dubbo.registry.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.client.ServiceDiscovery;
import org.apache.dubbo.registry.client.ServiceDiscoveryRegistry;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_FAILED_FETCH_INSTANCE;

/**
 * 服务注册与发现中的管理器。内部持有 {@code applicationModel}。
 *
 * Application Level, used to collect Registries
 */
public class RegistryManager {
    /** 记录 RegistryManager 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER = LoggerFactory.getErrorTypeAwareLogger(RegistryManager.class);

    /** 应用作用域模型。 */
    private ApplicationModel applicationModel;

    /**
     * {@code registries}的索引，映射类型为 {@code Map<String, Registry>}。
     *
     * Registry Collection Map<RegistryAddress, Registry>
     */
    private final Map<String, Registry> registries = new ConcurrentHashMap<>();

    /**
     * 锁。保存 {@link #getRegistryLock} 返回的值。
     *
     * The lock for the acquisition process of the registry
     */
    protected final ReentrantLock lock = new ReentrantLock();

    /** 销毁标志。 */
    private final AtomicBoolean destroyed = new AtomicBoolean(false);

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public RegistryManager(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 结果取自 {@code Collections.unmodifiableCollection(new LinkedList<>(registries.values()))}。
     *
     * Get all registries
     *
     * @return all registries
     */
    public Collection<Registry> getRegistries() {
        return Collections.unmodifiableCollection(new LinkedList<>(registries.values()));
    }

    /**
     * 读取注册中心。结果取自 {@code registries.get(key)}。
     *
     * @param key 键
     * @return 注册中心
     */
    public Registry getRegistry(String key) {
        return registries.get(key);
    }

    /**
     * 写入注册中心。具体调用 {@code registries.put(key, registry)}。
     *
     * @param key 键
     * @param registry 注册中心
     */
    public void putRegistry(String key, Registry registry) {
        registries.put(key, registry);
    }

    /**
     * 内部调用 {@link #getRegistries}。
     */
    public List<ServiceDiscovery> getServiceDiscoveries() {
        return getRegistries().stream()
                .filter(registry -> registry instanceof ServiceDiscoveryRegistry)
                .map(registry -> (ServiceDiscoveryRegistry) registry)
                .map(ServiceDiscoveryRegistry::getServiceDiscovery)
                .collect(Collectors.toList());
    }

    /**
     * {@code !destroyed.compareAndSet(false, true)} 成立时直接结束处理。
     * 内部调用 {@link #getRegistries}。
     *
     * Close all created registries
     */
    public void destroyAll() {
        if (!destroyed.compareAndSet(false, true)) {
            return;
        }

        if (LOGGER.isInfoEnabled()) {
            LOGGER.info("Close all registries " + getRegistries());
        }
        // Lock up the registry shutdown process
        lock.lock();
        try {
            for (Registry registry : getRegistries()) {
                try {
                    registry.destroy();
                } catch (Throwable e) {
                    LOGGER.warn(INTERNAL_ERROR, "unknown error in registry module", "", e.getMessage(), e);
                }
            }
            registries.clear();
        } finally {
            // Release the lock
            lock.unlock();
        }
    }

    /**
     * 相关处理委托给 {@code destroyed.set}。
     *
     * Reset state of AbstractRegistryFactory
     */
    public void reset() {
        destroyed.set(false);
        registries.clear();
    }

    protected Registry getDefaultNopRegistryIfDestroyed() {
        if (destroyed.get()) {
            // 1-12 Failed to fetch (server) instance since the registry instances have been destroyed.
            LOGGER.warn(
                    REGISTRY_FAILED_FETCH_INSTANCE,
                    "misuse of the methods",
                    "",
                    "All registry instances have been destroyed, failed to fetch any instance. "
                            + "Usually, this means no need to try to do unnecessary redundant resource clearance, all registries has been taken care of.");

            return DEFAULT_NOP_REGISTRY;
        }
        return null;
    }

    /**
     * 读取锁。
     *
     * @return 注册中心锁
     */
    protected Lock getRegistryLock() {
        return lock;
    }

    /**
     * 移除销毁标志注册中心。相关处理委托给 {@code lock.lock}。
     */
    public void removeDestroyedRegistry(Registry toRm) {
        lock.lock();
        try {
            registries.entrySet().removeIf(entry -> entry.getValue().equals(toRm));
        } finally {
            lock.unlock();
        }
    }

    // for unit test
    /**
     * 将处理委托给下层对象。具体调用 {@code registries.clear()}。
     */
    public void clearRegistryNotDestroy() {
        registries.clear();
    }

    /**
     * 读取实例。
     * 结果取自 {@code applicationModel.getBeanFactory().getBean(RegistryManager.class)}。
     *
     * @param applicationModel 应用作用域模型
     * @return 实例
     */
    public static RegistryManager getInstance(ApplicationModel applicationModel) {
        return applicationModel.getBeanFactory().getBean(RegistryManager.class);
    }

    private static final Registry DEFAULT_NOP_REGISTRY = new Registry() {
        @Override
        public URL getUrl() {
            return null;
        }

        @Override
        public boolean isAvailable() {
            return false;
        }

        @Override
        public void destroy() {}

        @Override
        public void register(URL url) {}

        @Override
        public void unregister(URL url) {}

        @Override
        public void subscribe(URL url, NotifyListener listener) {}

        @Override
        public void unsubscribe(URL url, NotifyListener listener) {}

        @Override
        public List<URL> lookup(URL url) {
            return null;
        }
    };
}
