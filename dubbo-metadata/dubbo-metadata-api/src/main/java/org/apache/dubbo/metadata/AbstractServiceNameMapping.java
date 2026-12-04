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
package org.apache.dubbo.metadata;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import static java.util.Collections.emptySet;
import static java.util.Collections.unmodifiableSet;
import static java.util.stream.Collectors.toSet;
import static java.util.stream.Stream.of;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_FAILED_LOAD_MAPPING_CACHE;
import static org.apache.dubbo.common.constants.RegistryConstants.SUBSCRIBED_SERVICE_NAMES_KEY;
import static org.apache.dubbo.common.utils.CollectionUtils.toTreeSet;
import static org.apache.dubbo.common.utils.StringUtils.isBlank;

/**
 * 服务元数据中的 {@code AbstractServiceNameMapping}。
 * 承接 {@link org.apache.dubbo.metadata.ServiceNameMapping} 的约定。
 * 主要处理入口为 {@code parseServices}。
 */
public abstract class AbstractServiceNameMapping implements ServiceNameMapping {
    /** 记录 AbstractServiceNameMapping 的运行日志。 */
    protected final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /** 应用作用域模型。由 {@link #setApplicationModel} 更新的状态。 */
    protected ApplicationModel applicationModel;

    /** 映射缓存管理器。 */
    private final MappingCacheManager mappingCacheManager;

    /** 映射监听器集合的索引，映射类型为 {@code ConcurrentHashMap<String, Set<MappingListener>>}。 */
    private final ConcurrentHashMap<String, Set<MappingListener>> mappingListeners = new ConcurrentHashMap<>();
    // mapping lock is shared among registries of the same application.
    /** {@code mappingLocks}的索引，映射类型为 {@code ConcurrentMap<String, ReentrantLock>}。 */
    private final ConcurrentMap<String, ReentrantLock> mappingLocks = new ConcurrentHashMap<>();

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public AbstractServiceNameMapping(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        boolean enableFileCache = true;
        Optional<ApplicationConfig> application =
                applicationModel.getApplicationConfigManager().getApplication();
        if (application.isPresent()) {
            enableFileCache = Boolean.TRUE.equals(application.get().getEnableFileCache()) ? true : false;
        }
        this.mappingCacheManager = new MappingCacheManager(
                enableFileCache,
                applicationModel.tryGetApplicationName(),
                applicationModel
                        .getFrameworkModel()
                        .getBeanFactory()
                        .getBean(FrameworkExecutorRepository.class)
                        .getCacheRefreshingScheduledExecutor());
    }

    // just for test
    /**
     * 设置应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public void setApplicationModel(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 实现 {@code get} 时以URL为输入，返回 {@code Set<String>} 类型的结果。
     *
     * Get the service names from the specified Dubbo service interface, group, version and protocol
     *
     * @return
     * @param url 本次操作使用的 URL
     */
    public abstract Set<String> get(URL url);

    /**
     * 实现 {@code getAndListen} 时以URL、映射监听器为输入，返回 {@code Set<String>} 类型的结果。
     *
     * Get the service names from the specified Dubbo service interface, group, version and protocol
     *
     * @return
     * @param url 本次操作使用的 URL
     * @param mappingListener 映射监听器
     */
    public abstract Set<String> getAndListen(URL url, MappingListener mappingListener);

    /**
     * 移除监听器。
     *
     * @param url 本次操作使用的 URL
     * @param mappingListener 映射监听器
     */
    protected abstract void removeListener(URL url, MappingListener mappingListener);

    /**
     * 其中解析服务集合的步骤交给 {@link #parseServices}。
     *
     * @param registryURL 注册中心URL
     * @param subscribedURL 订阅URL
     * @param listener 监听器
     * @see org.apache.dubbo.metadata.ServiceNameMapping#getAndListen
     */
    @Override
    public Set<String> getAndListen(URL registryURL, URL subscribedURL, MappingListener listener) {
        String key = ServiceNameMapping.buildMappingKey(subscribedURL);
        // use previously cached services.
        Set<String> mappingServices = mappingCacheManager.get(key);

        // Asynchronously register listener in case previous cache does not exist or cache expired.
        if (CollectionUtils.isEmpty(mappingServices)) {
            try {
                logger.info("[METADATA_REGISTER] Local cache mapping is empty");
                mappingServices = (new AsyncMappingTask(listener, subscribedURL, false)).call();
            } catch (Exception e) {
                // ignore
            }
            if (CollectionUtils.isEmpty(mappingServices)) {
                String registryServices = registryURL.getParameter(SUBSCRIBED_SERVICE_NAMES_KEY);
                if (StringUtils.isNotEmpty(registryServices)) {
                    logger.info(subscribedURL.getServiceInterface() + " mapping to " + registryServices
                            + " instructed by registry subscribed-services.");
                    mappingServices = parseServices(registryServices);
                }
            }
            if (CollectionUtils.isNotEmpty(mappingServices)) {
                this.putCachedMapping(ServiceNameMapping.buildMappingKey(subscribedURL), mappingServices);
            }
        } else {
            ExecutorService executorService = applicationModel
                    .getFrameworkModel()
                    .getBeanFactory()
                    .getBean(FrameworkExecutorRepository.class)
                    .getMappingRefreshingExecutor();
            executorService.submit(new AsyncMappingTask(listener, subscribedURL, true));
        }

        return mappingServices;
    }

    /**
     * 其中移除监听器的步骤交给 {@link #removeListener}。
     *
     * @param subscribeURL 订阅URL
     * @param listener 监听器
     * @see org.apache.dubbo.metadata.ServiceNameMapping#stopListen
     */
    @Override
    public MappingListener stopListen(URL subscribeURL, MappingListener listener) {
        synchronized (mappingListeners) {
            if (listener != null) {
                String mappingKey = ServiceNameMapping.buildMappingKey(subscribeURL);
                Set<MappingListener> listeners = mappingListeners.get(mappingKey);
                // todo, remove listener from remote metadata center
                if (CollectionUtils.isNotEmpty(listeners)) {
                    listeners.remove(listener);
                    listener.stop();
                    removeListener(subscribeURL, listener);
                }
                if (CollectionUtils.isEmpty(listeners)) {
                    mappingListeners.remove(mappingKey);
                    removeCachedMapping(mappingKey);
                    removeMappingLock(mappingKey);
                }
            }
            return listener;
        }
    }

    /**
     * 解析服务集合。相关处理委托给 {@code literalServices.split}。
     */
    static Set<String> parseServices(String literalServices) {
        return isBlank(literalServices)
                ? emptySet()
                : unmodifiableSet(new TreeSet<>(of(literalServices.split(","))
                        .map(String::trim)
                        .filter(StringUtils::isNotEmpty)
                        .collect(toSet())));
    }

    /**
     * 写入缓存的映射。具体调用 {@code mappingCacheManager.put(serviceKey, toTreeSet(apps))}。
     *
     * @param serviceKey 服务键
     * @see org.apache.dubbo.metadata.ServiceNameMapping#putCachedMapping
     */
    @Override
    public void putCachedMapping(String serviceKey, Set<String> apps) {
        mappingCacheManager.put(serviceKey, toTreeSet(apps));
    }

    /**
     * 其中读取映射锁的步骤交给 {@link #getMappingLock}。
     *
     * @param serviceKey 服务键
     */
    protected void putCachedMappingIfAbsent(String serviceKey, Set<String> apps) {
        Lock lock = getMappingLock(serviceKey);
        try {
            lock.lock();
            if (CollectionUtils.isEmpty(mappingCacheManager.get(serviceKey))) {
                mappingCacheManager.put(serviceKey, toTreeSet(apps));
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * 读取映射。{@code mappingByUrl}有值时返回 {@code mappingByUrl}。
     *
     * @param consumerURL 消费者URL
     * @see org.apache.dubbo.metadata.ServiceNameMapping#getMapping
     */
    @Override
    public Set<String> getMapping(URL consumerURL) {
        Set<String> mappingByUrl = ServiceNameMapping.getMappingByUrl(consumerURL);
        if (mappingByUrl != null) {
            return mappingByUrl;
        }
        return mappingCacheManager.get(ServiceNameMapping.buildMappingKey(consumerURL));
    }

    /**
     * 读取远端映射。结果取自 {@code get(consumerURL)}。
     *
     * @param consumerURL 消费者URL
     * @see org.apache.dubbo.metadata.ServiceNameMapping#getRemoteMapping
     */
    @Override
    public Set<String> getRemoteMapping(URL consumerURL) {
        return get(consumerURL);
    }

    /**
     * 移除缓存的映射。结果取自 {@code mappingCacheManager.remove(serviceKey)}。
     *
     * @param serviceKey 服务键
     * @see org.apache.dubbo.metadata.ServiceNameMapping#removeCachedMapping
     */
    @Override
    public Set<String> removeCachedMapping(String serviceKey) {
        return mappingCacheManager.remove(serviceKey);
    }

    /**
     * 读取映射锁。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param key 键
     * @return 映射锁
     */
    public Lock getMappingLock(String key) {
        return ConcurrentHashMapUtils.computeIfAbsent(mappingLocks, key, _k -> new ReentrantLock());
    }

    /**
     * 移除映射锁。通过 {@code mappingLocks} 移除相应条目。
     *
     * @param key 键
     */
    protected void removeMappingLock(String key) {
        Lock lock = mappingLocks.get(key);
        if (lock != null) {
            try {
                lock.lock();
                mappingLocks.remove(key);
            } finally {
                lock.unlock();
            }
        }
    }

    /**
     * 执行期间释放 {@code mappingCacheManager}。
     *
     * @see org.apache.dubbo.rpc.service.Destroyable#$destroy
     */
    @Override
    public void $destroy() {
        mappingCacheManager.destroy();
        mappingListeners.clear();
        mappingLocks.clear();
    }

    /**
     * 服务元数据中的任务。承接 {@code Callable} 的约定。
     */
    private class AsyncMappingTask implements Callable<Set<String>> {
        /** 监听器。 */
        private final MappingListener listener;

        /** 订阅URL。 */
        private final URL subscribedURL;

        private final boolean notifyAtFirstTime;

        /**
         * 构造时保存监听器、订阅URL、{@code notifyAtFirstTime}。
         *
         * @param listener 监听器
         * @param subscribedURL 订阅URL
         */
        public AsyncMappingTask(MappingListener listener, URL subscribedURL, boolean notifyAtFirstTime) {
            this.listener = listener;
            this.subscribedURL = subscribedURL;
            this.notifyAtFirstTime = notifyAtFirstTime;
        }

        /**
         * 通过 {@code listeners} 追加条目。
         */
        @Override
        public Set<String> call() throws Exception {
            synchronized (mappingListeners) {
                Set<String> mappedServices = emptySet();
                try {
                    String mappingKey = ServiceNameMapping.buildMappingKey(subscribedURL);
                    if (listener != null) {
                        mappedServices = toTreeSet(getAndListen(subscribedURL, listener));
                        Set<MappingListener> listeners = ConcurrentHashMapUtils.computeIfAbsent(
                                mappingListeners, mappingKey, _k -> new HashSet<>());
                        listeners.add(listener);
                        if (CollectionUtils.isNotEmpty(mappedServices)) {
                            if (notifyAtFirstTime) {
                                // guarantee at-least-once notification no matter what kind of underlying meta server is
                                // used.
                                // listener notification will also cause updating of mapping cache.
                                listener.onEvent(new MappingChangedEvent(mappingKey, mappedServices));
                            }
                        }
                    } else {
                        mappedServices = get(subscribedURL);
                        if (CollectionUtils.isNotEmpty(mappedServices)) {
                            AbstractServiceNameMapping.this.putCachedMapping(mappingKey, mappedServices);
                        }
                    }
                } catch (Exception e) {
                    logger.error(
                            COMMON_FAILED_LOAD_MAPPING_CACHE,
                            "",
                            "",
                            "Failed getting mapping info from remote center. ",
                            e);
                }
                return mappedServices;
            }
        }
    }
}
