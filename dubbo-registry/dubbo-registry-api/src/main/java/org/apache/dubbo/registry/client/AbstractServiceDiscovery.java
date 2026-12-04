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
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.metadata.report.MetadataReport;
import org.apache.dubbo.metadata.report.MetadataReportInstance;
import org.apache.dubbo.metadata.report.identifier.SubscriberMetadataIdentifier;
import org.apache.dubbo.metrics.event.MetricsEventBus;
import org.apache.dubbo.metrics.metadata.event.MetadataEvent;
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener;
import org.apache.dubbo.registry.client.metadata.MetadataUtils;
import org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils;
import org.apache.dubbo.registry.client.metadata.store.MetaCacheManager;
import org.apache.dubbo.registry.support.RegistryDiagnostics;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_METADATA_INFO_CACHE_EXPIRE;
import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_METADATA_INFO_CACHE_SIZE;
import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_METADATA_STORAGE_TYPE;
import static org.apache.dubbo.common.constants.CommonConstants.METADATA_INFO_CACHE_EXPIRE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.METADATA_INFO_CACHE_SIZE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REGISTRY_LOCAL_FILE_CACHE_ENABLED;
import static org.apache.dubbo.common.constants.CommonConstants.REMOTE_METADATA_STORAGE_TYPE;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_FAILED_LOAD_METADATA;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTRY_CLUSTER_KEY;
import static org.apache.dubbo.metadata.RevisionResolver.EMPTY_REVISION;
import static org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils.EXPORTED_SERVICES_REVISION_PROPERTY_NAME;
import static org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils.getExportedServicesRevision;
import static org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils.isValidInstance;
import static org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils.setMetadataStorageType;

/**
 * 分开维护“本应用导出了哪些接口”和“对外发布哪个应用实例”。
 * 带 URL 的 register 更新本地元数据，无参 register 处理 revision 并调用后端注册。
 *
 * Each service discovery is bond to one application.
 */
public abstract class AbstractServiceDiscovery implements ServiceDiscovery {
    /** 记录 AbstractServiceDiscovery 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AbstractServiceDiscovery.class);

    /** 由 {@link #destroy} 更新，{@link #isDestroy} 读取。 */
    private volatile boolean isDestroy;

    /** 服务名。 */
    protected final String serviceName;

    /** 服务实例。由 {@link #doUpdate} 更新，{@link #getLocalInstance} 读取。 */
    protected volatile ServiceInstance serviceInstance;

    /** 服务元数据。保存 {@code getLocalMetadata} 返回的值。 */
    protected volatile MetadataInfo metadataInfo;

    /** {@code metadataInfos}的索引，映射类型为 {@code ConcurrentHashMap<String, MetadataInfoStat>}。 */
    protected final ConcurrentHashMap<String, MetadataInfoStat> metadataInfos = new ConcurrentHashMap<>();

    /** 刷新缓存异步结果。 */
    protected volatile ScheduledFuture<?> refreshCacheFuture;

    /** 元数据报告器。 */
    protected MetadataReport metadataReport;

    /** 元数据存储类型。 */
    protected String metadataType;

    /** 由 {@code getRemoteMetadata} 查询的{@code MetaCacheManager}。 */
    protected final MetaCacheManager metaCacheManager;

    /** 注册中心URL。保存 {@link #getUrl} 返回的值。 */
    protected URL registryURL;

    /** 实例监听器集合。 */
    protected Set<ServiceInstancesChangedListener> instanceListeners = new ConcurrentHashSet<>();

    /** 应用作用域模型。 */
    protected ApplicationModel applicationModel;

    /**
     * 使用应用作用域模型、注册中心URL 创建 {@code AbstractServiceDiscovery}。
     *
     * @param applicationModel 应用作用域模型
     * @param registryURL 注册中心URL
     */
    public AbstractServiceDiscovery(ApplicationModel applicationModel, URL registryURL) {
        this(applicationModel, applicationModel.getApplicationName(), registryURL);
        MetadataReportInstance metadataReportInstance =
                applicationModel.getBeanFactory().getBean(MetadataReportInstance.class);
        this.metadataType = metadataReportInstance.getMetadataType();
        this.metadataReport = metadataReportInstance.getMetadataReport(registryURL.getParameter(REGISTRY_CLUSTER_KEY));
    }

    /**
     * 沿用本类的构造流程，以 {@code ApplicationModel.defaultModel(), serviceName, registryURL} 作为委托参数。
     *
     * @param serviceName 服务名
     * @param registryURL 注册中心URL
     */
    public AbstractServiceDiscovery(String serviceName, URL registryURL) {
        this(ApplicationModel.defaultModel(), serviceName, registryURL);
    }

    /**
     * 构造时保存应用作用域模型、服务名、注册中心URL。
     *
     * @param applicationModel 应用作用域模型
     * @param serviceName 服务名
     * @param registryURL 注册中心URL
     */
    private AbstractServiceDiscovery(ApplicationModel applicationModel, String serviceName, URL registryURL) {
        this.applicationModel = applicationModel;
        this.serviceName = serviceName;
        this.registryURL = registryURL;
        this.metadataInfo = new MetadataInfo(serviceName);
        boolean localCacheEnabled = registryURL.getParameter(REGISTRY_LOCAL_FILE_CACHE_ENABLED, true);
        this.metaCacheManager = new MetaCacheManager(
                localCacheEnabled,
                getCacheNameSuffix(),
                applicationModel
                        .getFrameworkModel()
                        .getBeanFactory()
                        .getBean(FrameworkExecutorRepository.class)
                        .getCacheRefreshingScheduledExecutor());
        int metadataInfoCacheExpireTime =
                registryURL.getParameter(METADATA_INFO_CACHE_EXPIRE_KEY, DEFAULT_METADATA_INFO_CACHE_EXPIRE);
        int metadataInfoCacheSize =
                registryURL.getParameter(METADATA_INFO_CACHE_SIZE_KEY, DEFAULT_METADATA_INFO_CACHE_SIZE);
        startRefreshCache(metadataInfoCacheExpireTime / 2, metadataInfoCacheSize, metadataInfoCacheExpireTime);
    }

    /**
     * 其中启动刷新缓存的步骤交给 {@link #startRefreshCache}。
     *
     * @param metadataInfoCacheSize 元数据信息缓存大小
     */
    private void removeExpiredMetadataInfo(int metadataInfoCacheSize, int metadataInfoCacheExpireTime) {
        Long nextTime = null;
        // Cache cleanup is only required when the cache size exceeds the cache limit.
        if (metadataInfos.size() > metadataInfoCacheSize) {
            List<MetadataInfoStat> values = new ArrayList<>(metadataInfos.values());
            // Place the earliest data at the front
            values.sort(Comparator.comparingLong(MetadataInfoStat::getUpdateTime));
            for (MetadataInfoStat v : values) {
                long time = System.currentTimeMillis() - v.getUpdateTime();
                if (time > metadataInfoCacheExpireTime) {
                    metadataInfos.remove(v.metadataInfo.getRevision(), v);
                } else {
                    // Calculate how long it will take for the next task to start
                    nextTime = metadataInfoCacheExpireTime - time;
                    break;
                }
            }
        }
        // If there is no metadata to clean up this time, the next task will start within half of the cache expiration
        // time.
        startRefreshCache(
                nextTime == null ? metadataInfoCacheExpireTime / 2 : nextTime,
                metadataInfoCacheSize,
                metadataInfoCacheExpireTime);
    }

    /**
     * 启动刷新缓存。
     *
     * @param nextTime 下一项时间
     * @param metadataInfoCacheSize 元数据信息缓存大小
     */
    private void startRefreshCache(long nextTime, int metadataInfoCacheSize, int metadataInfoCacheExpireTime) {
        this.refreshCacheFuture = applicationModel
                .getFrameworkModel()
                .getBeanFactory()
                .getBean(FrameworkExecutorRepository.class)
                .getSharedScheduledExecutor()
                .schedule(
                        () -> removeExpiredMetadataInfo(metadataInfoCacheSize, metadataInfoCacheExpireTime),
                        nextTime,
                        TimeUnit.MILLISECONDS);
    }

    /**
     * 按本地元数据创建或取得实例，检查 revision。需要发布时先报告元数据，再调用 doRegister 写入注册后端。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#register
     */
    @Override
    public synchronized void register() throws RuntimeException {
        if (isDestroy) {
            return;
        }
        if (this.serviceInstance == null) {
            ServiceInstance serviceInstance = createServiceInstance(this.metadataInfo);
            if (!isValidInstance(serviceInstance)) {
                return;
            }
            this.serviceInstance = serviceInstance;
        }
        boolean revisionUpdated = calOrUpdateInstanceRevision(this.serviceInstance);
        if (revisionUpdated) {
            try {
                // 先使 revision 对应的接口信息可获取，再对外发布引用该 revision 的实例。
                reportMetadata(this.metadataInfo);
                doRegister(this.serviceInstance);
                instanceDiagnostic(
                        "instance.register",
                        "success",
                        "",
                        RpcDiagnostics.fields(
                                "remoteAccepted", true, "revision", getExportedServicesRevision(this.serviceInstance)));
            } catch (Exception e) {
                instanceDiagnostic(
                        "instance.register",
                        "failure",
                        "REGISTRY_UNAVAILABLE",
                        RpcDiagnostics.fields("exceptionType", e.getClass().getName(), "remoteAccepted", false));
                this.serviceInstance = null;
                throw e;
            }
        }
    }

    /**
     * 从旧实例复制出新的候选实例，revision 有变化时才更新注册后端。后端更新成功后再替换本地记录。
     *
     * Update assumes that DefaultServiceInstance and its attributes will never get updated once created.
     * Checking hasExportedServices() before registration guarantees that at least one service is ready for creating the
     * instance.
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#update
     */
    @Override
    public synchronized void update() throws RuntimeException {
        if (isDestroy) {
            return;
        }

        if (this.serviceInstance == null) {
            register();
        }

        if (!isValidInstance(this.serviceInstance)) {
            return;
        }
        ServiceInstance oldServiceInstance = this.serviceInstance;
        DefaultServiceInstance newServiceInstance =
                new DefaultServiceInstance((DefaultServiceInstance) oldServiceInstance);
        boolean revisionUpdated = calOrUpdateInstanceRevision(newServiceInstance);
        if (revisionUpdated) {
            logger.info(String.format(
                    "Metadata of instance changed, updating instance with revision %s.",
                    newServiceInstance.getServiceMetadata().getRevision()));
            try {
                doUpdate(oldServiceInstance, newServiceInstance);
                instanceDiagnostic(
                        "instance.update",
                        "success",
                        "",
                        RpcDiagnostics.fields(
                                "revision", getExportedServicesRevision(newServiceInstance), "remoteAccepted", true));
                this.serviceInstance = newServiceInstance;
            } catch (RuntimeException | Error error) {
                instanceDiagnostic(
                        "instance.update",
                        "failure",
                        "REGISTRY_UNAVAILABLE",
                        RpcDiagnostics.fields("exceptionType", error.getClass().getName(), "remoteAccepted", false));
                throw error;
            }
        }
    }

    /**
     * {@code isDestroy} 成立时直接结束处理。内部调用 {@link #doUnregister}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#unregister
     */
    @Override
    public synchronized void unregister() throws RuntimeException {
        if (isDestroy) {
            return;
        }
        // fixme, this metadata info might still being shared by other instances
        //        unReportMetadata(this.metadataInfo);
        if (!isValidInstance(this.serviceInstance)) {
            return;
        }
        doUnregister(this.serviceInstance);
    }

    /**
     * 读取服务实例。
     *
     * @return 本地实例
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getLocalInstance
     */
    @Override
    public final ServiceInstance getLocalInstance() {
        return this.serviceInstance;
    }

    /**
     * 读取服务元数据。
     *
     * @return 本地元数据
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getLocalMetadata()
     */
    @Override
    public MetadataInfo getLocalMetadata() {
        return this.metadataInfo;
    }

    /**
     * 读取本地元数据。
     * {@code metadataInfoStat}有值时返回 {@code metadataInfoStat.getMetadataInfo()}。
     *
     * @param revision 元数据版本标识
     * @return 本地元数据
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getLocalMetadata(String)
     */
    @Override
    public MetadataInfo getLocalMetadata(String revision) {
        MetadataInfoStat metadataInfoStat = metadataInfos.get(revision);
        if (metadataInfoStat != null) {
            return metadataInfoStat.getMetadataInfo();
        } else {
            return null;
        }
    }

    /**
     * 读取远端元数据。通过 {@code metaCacheManager} 记录键值映射。
     *
     * @param revision 元数据版本标识
     * @param instances 实例集合
     * @return 远端元数据
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getRemoteMetadata(String,java.util.List)
     */
    @Override
    public MetadataInfo getRemoteMetadata(String revision, List<ServiceInstance> instances) {
        MetadataInfo metadata = metaCacheManager.get(revision);

        if (metadata != null && metadata != MetadataInfo.EMPTY) {
            metadata.init();
            // metadata loaded from cache
            if (logger.isDebugEnabled()) {
                logger.debug("MetadataInfo for revision=" + revision + ", " + metadata);
            }
            return metadata;
        }

        synchronized (metaCacheManager) {
            // try to load metadata from remote.
            int triedTimes = 0;
            while (triedTimes < 3) {

                metadata = MetricsEventBus.post(
                        MetadataEvent.toSubscribeEvent(applicationModel),
                        () -> MetadataUtils.getRemoteMetadata(revision, instances, metadataReport),
                        result -> result != MetadataInfo.EMPTY);

                if (metadata != MetadataInfo.EMPTY) { // succeeded
                    metadata.init();
                    break;
                } else { // failed
                    if (triedTimes > 0) {
                        if (logger.isDebugEnabled()) {
                            logger.debug("Retry the " + triedTimes + " times to get metadata for revision=" + revision);
                        }
                    }
                    triedTimes++;
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                    }
                }
            }

            if (metadata == MetadataInfo.EMPTY) {
                logger.error(
                        REGISTRY_FAILED_LOAD_METADATA,
                        "",
                        "",
                        "Failed to get metadata for revision after 3 retries, revision=" + revision);
            } else {
                metaCacheManager.put(revision, metadata);
            }
        }
        return metadata;
    }

    /**
     * 读取远端元数据。结果取自 {@code metaCacheManager.get(revision)}。
     *
     * @param revision 元数据版本标识
     * @return 远端元数据
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getRemoteMetadata(String)
     */
    @Override
    public MetadataInfo getRemoteMetadata(String revision) {
        return metaCacheManager.get(revision);
    }

    /**
     * 内部调用 {@link #doDestroy}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#destroy
     */
    @Override
    public final void destroy() throws Exception {
        isDestroy = true;
        metaCacheManager.destroy();
        refreshCacheFuture.cancel(true);
        doDestroy();
    }

    /**
     * 返回字段 {@code isDestroy}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#isDestroy
     */
    @Override
    public final boolean isDestroy() {
        return isDestroy;
    }

    /**
     * 将一个已发布接口的 URL 加入本地 MetadataInfo，供后续计算实例携带的元数据 revision。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.RegistryService#register
     */
    @Override
    public void register(URL url) {
        metadataInfo.addService(url);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code metadataInfo.removeService(url)}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.RegistryService#unregister
     */
    @Override
    public void unregister(URL url) {
        metadataInfo.removeService(url);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code metadataInfo.addSubscribedURL(url)}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.RegistryService#subscribe
     */
    @Override
    public void subscribe(URL url, NotifyListener listener) {
        metadataInfo.addSubscribedURL(url);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code metadataInfo.removeSubscribedURL(url)}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.RegistryService#unsubscribe
     */
    @Override
    public void unsubscribe(URL url, NotifyListener listener) {
        metadataInfo.removeSubscribedURL(url);
    }

    @Override
    public List<URL> lookup(URL url) {
        throw new UnsupportedOperationException(
                "Service discovery implementation does not support lookup of url list.");
    }

    /**
     * 内部调用 {@link #doUnregister}。
     *
     * Update Service Instance. Unregister and then register by default.
     * Can be override if registry support update instance directly.
     * <br/>
     * NOTICE: Remind to update {@link AbstractServiceDiscovery#serviceInstance}'s reference if updated
     * and report metadata by {@link AbstractServiceDiscovery#reportMetadata(MetadataInfo)}
     *
     * @param oldServiceInstance origin service instance
     * @param newServiceInstance new service instance
     */
    protected void doUpdate(ServiceInstance oldServiceInstance, ServiceInstance newServiceInstance) {
        this.doUnregister(oldServiceInstance);

        this.serviceInstance = newServiceInstance;

        if (!EMPTY_REVISION.equals(getExportedServicesRevision(newServiceInstance))) {
            reportMetadata(newServiceInstance.getServiceMetadata());
            this.doRegister(newServiceInstance);
        }
    }

    /**
     * 读取注册中心URL。
     *
     * @return URL
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getUrl
     */
    @Override
    public URL getUrl() {
        return registryURL;
    }

    /**
     * 实现 {@code doRegister} 时以服务实例为输入。
     *
     * @param serviceInstance 服务实例
     */
    protected abstract void doRegister(ServiceInstance serviceInstance) throws RuntimeException;

    /**
     * 实现 {@code doUnregister} 时以服务实例为输入。
     *
     * @param serviceInstance 服务实例
     */
    protected abstract void doUnregister(ServiceInstance serviceInstance);

    protected abstract void doDestroy() throws Exception;

    /**
     * 创建服务实例。相关处理委托给 {@code instance.setServiceMetadata}。
     *
     * @param metadataInfo 服务元数据
     * @return 应用服务实例
     */
    protected ServiceInstance createServiceInstance(MetadataInfo metadataInfo) {
        DefaultServiceInstance instance = new DefaultServiceInstance(serviceName, applicationModel);
        instance.setServiceMetadata(metadataInfo);
        setMetadataStorageType(instance, metadataType);
        ServiceInstanceMetadataUtils.customizeInstance(instance, applicationModel);
        return instance;
    }

    /**
     * 相关处理委托给 {@code instance.getServiceMetadata}。
     *
     * @param instance 实例
     * @return 条件是否成立
     */
    protected boolean calOrUpdateInstanceRevision(ServiceInstance instance) {
        String existingInstanceRevision = getExportedServicesRevision(instance);
        MetadataInfo metadataInfo = instance.getServiceMetadata();
        String newRevision = metadataInfo.calAndGetRevision();
        if (!newRevision.equals(existingInstanceRevision)) {
            instance.getMetadata().put(EXPORTED_SERVICES_REVISION_PROPERTY_NAME, metadataInfo.getRevision());
            return true;
        }
        return false;
    }

    /**
     * 服务元数据为空时直接结束处理。通过 {@code metadataInfos} 记录键值映射。
     *
     * @param metadataInfo 服务元数据
     */
    protected void reportMetadata(MetadataInfo metadataInfo) {
        if (metadataInfo == null) {
            return;
        }
        if (metadataReport != null) {
            SubscriberMetadataIdentifier identifier =
                    new SubscriberMetadataIdentifier(serviceName, metadataInfo.getRevision());
            if ((DEFAULT_METADATA_STORAGE_TYPE.equals(metadataType) && metadataReport.shouldReportMetadata())
                    || REMOTE_METADATA_STORAGE_TYPE.equals(metadataType)) {
                MetricsEventBus.post(MetadataEvent.toPushEvent(applicationModel), () -> {
                    try {
                        metadataReport.publishAppMetadata(identifier, metadataInfo);
                        instanceDiagnostic(
                                "metadata.publish",
                                "success",
                                "",
                                RpcDiagnostics.fields(
                                        "revision", metadataInfo.getRevision(), "scope", "remote-metadata"));
                    } catch (RuntimeException | Error error) {
                        instanceDiagnostic(
                                "metadata.publish",
                                "failure",
                                "METADATA_UNAVAILABLE",
                                RpcDiagnostics.fields(
                                        "revision",
                                        metadataInfo.getRevision(),
                                        "exceptionType",
                                        error.getClass().getName()));
                        throw error;
                    }
                    return null;
                });
            }
        }
        MetadataInfo clonedMetadataInfo = metadataInfo.clone();
        metadataInfos.put(metadataInfo.getRevision(), new MetadataInfoStat(clonedMetadataInfo));
    }

    /**
     * 相关处理委托给 {@code registryURL.setScopeModel}。
     */
    private void instanceDiagnostic(String operation, String outcome, String reason, Map<String, ?> details) {
        RegistryDiagnostics.record(
                registryURL,
                registryURL.setScopeModel(applicationModel).setPath(serviceName),
                operation,
                outcome,
                reason,
                details);
    }

    /**
     * 相关处理委托给 {@code metadataInfo.getRevision}。
     *
     * @param metadataInfo 服务元数据
     */
    protected void unReportMetadata(MetadataInfo metadataInfo) {
        if (metadataReport != null) {
            SubscriberMetadataIdentifier identifier =
                    new SubscriberMetadataIdentifier(serviceName, metadataInfo.getRevision());
            if ((DEFAULT_METADATA_STORAGE_TYPE.equals(metadataType) && metadataReport.shouldReportMetadata())
                    || REMOTE_METADATA_STORAGE_TYPE.equals(metadataType)) {
                metadataReport.unPublishAppMetadata(identifier, metadataInfo);
            }
        }
    }

    /**
     * 读取缓存名称后缀。相关处理委托给 {@code name.indexOf}。
     *
     * @return 缓存名称后缀
     */
    private String getCacheNameSuffix() {
        String name = this.getClass().getSimpleName();
        int i = name.indexOf(ServiceDiscovery.class.getSimpleName());
        if (i != -1) {
            name = name.substring(0, i);
        }
        StringBuilder stringBuilder = new StringBuilder(128);
        Optional<ApplicationConfig> application =
                applicationModel.getApplicationConfigManager().getApplication();
        if (application.isPresent()) {
            stringBuilder.append(application.get().getName());
            stringBuilder.append(".");
        }
        stringBuilder.append(name.toLowerCase());
        URL url = this.getUrl();
        if (url != null) {
            stringBuilder.append(".");
            stringBuilder.append(url.getBackupAddress());
        }
        return stringBuilder.toString();
    }

    /**
     * 保存应用级服务发现所需的服务元数据、{@code updateTime}。
     */
    private static class MetadataInfoStat {
        /** 服务元数据。保存 {@link #getMetadataInfo} 返回的值。 */
        private final MetadataInfo metadataInfo;

        /** 保存 {@link #getUpdateTime} 返回的值。 */
        private final long updateTime = System.currentTimeMillis();

        /**
         * 构造时保存服务元数据。
         *
         * @param metadataInfo 服务元数据
         */
        public MetadataInfoStat(MetadataInfo metadataInfo) {
            this.metadataInfo = metadataInfo;
        }

        /**
         * 读取服务元数据。
         *
         * @return 服务元数据
         */
        public MetadataInfo getMetadataInfo() {
            return metadataInfo;
        }

        /**
         * 返回字段 {@code updateTime}。
         */
        public long getUpdateTime() {
            return updateTime;
        }
    }
}
