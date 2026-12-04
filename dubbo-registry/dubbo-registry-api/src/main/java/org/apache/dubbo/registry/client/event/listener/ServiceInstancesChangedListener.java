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
package org.apache.dubbo.registry.client.event.listener;

import org.apache.dubbo.common.ProtocolServiceKey;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.URLBuilder;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.diagnostics.DiagnosticRecorder;
import org.apache.dubbo.common.diagnostics.RegistryPushTrace;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.metadata.MetadataInfo.ServiceInfo;
import org.apache.dubbo.metrics.event.MetricsEventBus;
import org.apache.dubbo.metrics.registry.event.RegistryEvent;
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.client.DefaultServiceInstance;
import org.apache.dubbo.registry.client.ServiceDiscovery;
import org.apache.dubbo.registry.client.ServiceInstance;
import org.apache.dubbo.registry.client.event.RetryServiceInstancesChangedEvent;
import org.apache.dubbo.registry.client.event.ServiceInstancesChangedEvent;
import org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils;
import org.apache.dubbo.registry.client.metadata.ServiceInstanceNotificationCustomizer;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.CommonConstants.PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_FAILED_REFRESH_ADDRESS;
import static org.apache.dubbo.common.constants.RegistryConstants.DEFAULT_ENABLE_EMPTY_PROTECTION;
import static org.apache.dubbo.common.constants.RegistryConstants.EMPTY_PROTOCOL;
import static org.apache.dubbo.common.constants.RegistryConstants.ENABLE_EMPTY_PROTECTION_KEY;
import static org.apache.dubbo.metadata.RevisionResolver.EMPTY_REVISION;
import static org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils.getExportedServicesRevision;

/**
 * 把应用实例变化翻译成某个接口可以使用的 URL 集合。按元数据 revision 合并实例，解析接口与协议端点，最后通知对应目录。
 *
 * TODO, refactor to move revision-metadata mapping to ServiceDiscovery. Instances should have already been mapped with metadata when reached here.
 * <p>
 * The operations of ServiceInstancesChangedListener should be synchronized.
 */
public class ServiceInstancesChangedListener {

    /** 记录 ServiceInstancesChangedListener 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ServiceInstancesChangedListener.class);

    /** 应用服务名集合。保存 {@link #getServiceNames} 返回的值。 */
    protected final Set<String> serviceNames;

    /** 服务发现组件。 */
    protected final ServiceDiscovery serviceDiscovery;

    /** 监听器集合的索引，映射类型为 {@code ConcurrentHashMap<String, Set<NotifyListenerWithKey>>}。 */
    protected ConcurrentHashMap<String, Set<NotifyListenerWithKey>> listeners;

    /** 销毁标志。 */
    protected AtomicBoolean destroyed = new AtomicBoolean(false);

    /** 按提供者应用保存最近的实例快照，一次事件通常只替换其中一个应用。 */
    protected Map<String, List<ServiceInstance>> allInstances;

    /** 从已解析的元数据按服务路径整理出的协议键及地址，供通知对应目录。 */
    protected Map<String, List<ProtocolServiceKeyWithUrls>> serviceUrls;

    /** 末项刷新时间。由 {@link #refreshInstance} 更新的状态。 */
    private volatile long lastRefreshTime;

    /** 控制针对缺失元数据的重试任务并发，避免重复安排相同的恢复工作。 */
    private final Semaphore retryPermission;

    /** 重试异步结果。 */
    private volatile ScheduledFuture<?> retryFuture;

    /** 在 {@link #submitRetryTask} 中通过 {@code schedule} 访问的 {@code ScheduledExecutorService}。 */
    private final ScheduledExecutorService scheduler;

    private volatile boolean hasEmptyMetadata;
    private final Set<ServiceInstanceNotificationCustomizer> serviceInstanceNotificationCustomizers;

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    private final String diagnosticId = DiagnosticRecorder.newId("instances");
    private long diagnosticReceivedVersion;

    /** 由 {@link #doOnEvent} 更新的状态。 */
    private long diagnosticAppliedVersion;

    /** 由 {@link #doOnEvent} 更新的状态。 */
    private RegistryPushTrace lastAppliedPush;

    /**
     * 构造时保存应用服务名集合、服务发现组件。
     *
     * @param serviceNames 应用服务名集合
     * @param serviceDiscovery 服务发现组件
     */
    public ServiceInstancesChangedListener(Set<String> serviceNames, ServiceDiscovery serviceDiscovery) {
        this.serviceNames = serviceNames;
        this.serviceDiscovery = serviceDiscovery;
        this.listeners = new ConcurrentHashMap<>();
        this.allInstances = new HashMap<>();
        this.serviceUrls = new HashMap<>();
        retryPermission = new Semaphore(1);
        ApplicationModel applicationModel = ScopeModelUtil.getApplicationModel(
                serviceDiscovery == null || serviceDiscovery.getUrl() == null
                        ? null
                        : serviceDiscovery.getUrl().getScopeModel());
        this.scheduler = applicationModel
                .getBeanFactory()
                .getBean(FrameworkExecutorRepository.class)
                .getMetadataRetryExecutor();
        this.serviceInstanceNotificationCustomizers = applicationModel
                .getExtensionLoader(ServiceInstanceNotificationCustomizer.class)
                .getSupportedExtensionInstances();
        this.applicationModel = applicationModel;
    }

    /**
     * 处理事件。
     * {@code destroyed.get() || !accept(event) || isRetryAndExpired(event)} 成立时直接结束处理。
     *
     * On {@link ServiceInstancesChangedEvent the service instances change event}
     *
     * @param event {@link ServiceInstancesChangedEvent}
     */
    public void onEvent(ServiceInstancesChangedEvent event) {
        if (destroyed.get() || !accept(event) || isRetryAndExpired(event)) {
            return;
        }
        doOnEvent(event);
    }

    /**
     * 过滤已失效的事件，按 revision 成组读取元数据。全部元数据不可用时安排重试。部分可用时可先更新有效地址，再补取缺失信息。
     *
     * @param event
     */
    private synchronized void doOnEvent(ServiceInstancesChangedEvent event) {
        if (destroyed.get() || !accept(event) || isRetryAndExpired(event)) {
            return;
        }

        diagnosticReceivedVersion++;
        evidence(
                "instances.received",
                "pending",
                "",
                RpcDiagnostics.fields(
                        "providerApplication",
                        event.getServiceName(),
                        "instances",
                        event.getServiceInstances() == null
                                ? 0
                                : event.getServiceInstances().size(),
                        "retry",
                        event instanceof RetryServiceInstancesChangedEvent));
        // 先替换事件涉及的应用实例，再从所有已知实例重建服务地址。
        refreshInstance(event);

        if (logger.isDebugEnabled()) {
            logger.debug(event.getServiceInstances().toString());
        }

        Map<String, List<ServiceInstance>> revisionToInstances = new HashMap<>();
        Map<ServiceInfo, Set<String>> localServiceToRevisions = new HashMap<>();

        // grouping all instances of this app(service name) by revision
        for (Map.Entry<String, List<ServiceInstance>> entry : allInstances.entrySet()) {
            List<ServiceInstance> instances = entry.getValue();
            for (ServiceInstance instance : instances) {
                String revision = getExportedServicesRevision(instance);
                if (revision == null || EMPTY_REVISION.equals(revision)) {
                    if (logger.isDebugEnabled()) {
                        logger.debug("Find instance without valid service metadata: " + instance.getAddress());
                    }
                    continue;
                }
                List<ServiceInstance> subInstances =
                        revisionToInstances.computeIfAbsent(revision, r -> new LinkedList<>());
                subInstances.add(instance);
            }
        }

        // get MetadataInfo with revision
        for (Map.Entry<String, List<ServiceInstance>> entry : revisionToInstances.entrySet()) {
            String revision = entry.getKey();
            List<ServiceInstance> subInstances = entry.getValue();

            MetadataInfo metadata = subInstances.stream()
                    .map(ServiceInstance::getServiceMetadata)
                    .filter(Objects::nonNull)
                    .filter(m -> revision.equals(m.getRevision()))
                    .findFirst()
                    .orElseGet(() -> fetchMetadata(revision, subInstances));

            parseMetadata(revision, metadata, localServiceToRevisions);
            // update metadata into each instance, in case new instance created.
            for (ServiceInstance tmpInstance : subInstances) {
                MetadataInfo originMetadata = tmpInstance.getServiceMetadata();
                if (originMetadata == null || !Objects.equals(originMetadata.getRevision(), metadata.getRevision())) {
                    tmpInstance.setServiceMetadata(metadata);
                }
            }
        }

        int emptyNum = hasEmptyMetadata(revisionToInstances);
        if (emptyNum != 0) {
            hasEmptyMetadata = true;

            // return if all metadata is empty, this notification will not take effect.
            // 所有 revision 的元数据均不可用时保留上一轮地址，安排重试。
            if (emptyNum == revisionToInstances.size()) {
                // 1-17 - Address refresh failed.
                logger.error(
                        REGISTRY_FAILED_REFRESH_ADDRESS,
                        "metadata Server failure",
                        "",
                        "Address refresh failed because of Metadata Server failure, wait for retry or new address refresh event.");

                evidence(
                        "metadata.rejected",
                        "rejected",
                        "ALL_METADATA_UNAVAILABLE",
                        RpcDiagnostics.fields("failedRevisions", emptyNum, "revisions", revisionToInstances.size()));
                submitRetryTask(event);
                return;
            }
        } else {
            hasEmptyMetadata = false;
        }

        Map<String, Map<Integer, Map<Set<String>, Object>>> protocolRevisionsToUrls = new HashMap<>();
        Map<String, List<ProtocolServiceKeyWithUrls>> newServiceUrls = new HashMap<>();
        for (Map.Entry<ServiceInfo, Set<String>> entry : localServiceToRevisions.entrySet()) {
            ServiceInfo serviceInfo = entry.getKey();
            Set<String> revisions = entry.getValue();

            Map<Integer, Map<Set<String>, Object>> portToRevisions =
                    protocolRevisionsToUrls.computeIfAbsent(serviceInfo.getProtocol(), k -> new HashMap<>());
            Map<Set<String>, Object> revisionsToUrls =
                    portToRevisions.computeIfAbsent(serviceInfo.getPort(), k -> new HashMap<>());
            Object urls = revisionsToUrls.computeIfAbsent(
                    revisions,
                    k -> getServiceUrlsCache(
                            revisionToInstances, revisions, serviceInfo.getProtocol(), serviceInfo.getPort()));

            List<ProtocolServiceKeyWithUrls> list =
                    newServiceUrls.computeIfAbsent(serviceInfo.getPath(), k -> new LinkedList<>());
            list.add(new ProtocolServiceKeyWithUrls(serviceInfo.getProtocolServiceKey(), (List<URL>) urls));
        }

        // 新映射已组装完成，先切换视图，再通知各接口目录。
        this.serviceUrls = newServiceUrls;
        lastAppliedPush = RegistryPushTrace.current();
        this.notifyAddressChanged();
        diagnosticAppliedVersion = diagnosticReceivedVersion;
        evidence(
                "instances.applied",
                "success",
                hasEmptyMetadata ? "PARTIAL_METADATA_UNAVAILABLE" : "",
                RpcDiagnostics.fields(
                        "services",
                        newServiceUrls.size(),
                        "failedRevisions",
                        emptyNum,
                        "revisions",
                        revisionToInstances.size()));

        if (hasEmptyMetadata) {
            submitRetryTask(event);
        }
    }

    /**
     * 内部调用 {@link #evidence}。
     *
     * @param revision 元数据版本标识
     * @param instances 实例集合
     * @return 服务元数据
     */
    private MetadataInfo fetchMetadata(String revision, List<ServiceInstance> instances) {
        long started = System.nanoTime();
        try {
            MetadataInfo metadata = serviceDiscovery.getRemoteMetadata(revision, instances);
            evidence(
                    "metadata.fetch",
                    metadata == null || metadata == MetadataInfo.EMPTY ? "failure" : "success",
                    metadata == null || metadata == MetadataInfo.EMPTY ? "METADATA_UNAVAILABLE" : "",
                    RpcDiagnostics.fields(
                            "revision",
                            revision,
                            "instances",
                            instances.size(),
                            "durationMillis",
                            TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started)));
            return metadata;
        } catch (RuntimeException | Error error) {
            evidence(
                    "metadata.fetch",
                    "failure",
                    "METADATA_FETCH_FAILED",
                    RpcDiagnostics.fields(
                            "revision",
                            revision,
                            "exceptionType",
                            error.getClass().getName()));
            throw error;
        }
    }

    /**
     * {@code !recorder.isEnabled()} 成立时直接结束处理。相关处理委托给 {@code details.putAll}。
     *
     * @param fields 字段集合
     */
    private void evidence(String stage, String outcome, String reason, Map<String, Object> fields) {
        DiagnosticRecorder recorder = DiagnosticRecorder.get(applicationModel);
        if (!recorder.isEnabled()) {
            return;
        }
        Map<String, Object> details = RpcDiagnostics.fields(
                "diagnosticId",
                diagnosticId,
                "receivedVersion",
                diagnosticReceivedVersion,
                "appliedVersion",
                diagnosticAppliedVersion);
        details.putAll(fields);
        RegistryPushTrace.attach(details);
        recorder.record(diagnosticId, "discovery", stage, outcome, reason, details);
        if (stage.equals("instances.applied")) {
            recorder.updateState(diagnosticId + ":applied", "discovery", stage, outcome, reason, details);
        } else if (stage.equals("instances.received") || stage.equals("metadata.rejected")) {
            recorder.updateState(diagnosticId + ":received", "discovery", stage, outcome, reason, details);
        }
    }

    /**
     * 内部调用 {@link #evidence}。
     *
     * @param event 事件
     */
    private void submitRetryTask(ServiceInstancesChangedEvent event) {
        // retry every 10 seconds
        if (retryPermission.tryAcquire()) {
            if (retryFuture != null && !retryFuture.isDone()) {
                // cancel last retryFuture because only one retryFuture will be canceled at destroy().
                retryFuture.cancel(true);
            }
            try {
                evidence(
                        "metadata.retry",
                        "pending",
                        "METADATA_RETRY_SCHEDULED",
                        RpcDiagnostics.fields("delayMillis", 10000, "providerApplication", event.getServiceName()));
                retryFuture = scheduler.schedule(
                        new AddressRefreshRetryTask(retryPermission, event.getServiceName()),
                        10_000L,
                        TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                logger.error(
                        INTERNAL_ERROR, "unknown error in registry module", "", "Error submitting async retry task.");
            }
            logger.warn(INTERNAL_ERROR, "unknown error in registry module", "", "Address refresh try task submitted");
        }
    }

    /**
     * {@code destroyed.get()} 成立时直接结束处理。其中读取地址集合的步骤交给 {@link #getAddresses}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    public synchronized void addListenerAndNotify(URL url, NotifyListener listener) {
        if (destroyed.get()) {
            return;
        }

        Set<NotifyListenerWithKey> notifyListeners = ConcurrentHashMapUtils.computeIfAbsent(
                this.listeners, url.getServiceKey(), _k -> new ConcurrentHashSet<>());
        String protocol = listener.getConsumerUrl().getParameter(PROTOCOL_KEY, url.getProtocol());
        ProtocolServiceKey protocolServiceKey = new ProtocolServiceKey(
                url.getServiceInterface(),
                url.getVersion(),
                url.getGroup(),
                !CommonConstants.CONSUMER.equals(protocol) ? protocol : null);
        NotifyListenerWithKey listenerWithKey = new NotifyListenerWithKey(protocolServiceKey, listener);
        notifyListeners.add(listenerWithKey);

        // Aggregate address and notify on subscription.
        List<URL> urls = getAddresses(protocolServiceKey, listener.getConsumerUrl());

        if (CollectionUtils.isNotEmpty(urls)) {
            logger.info(String.format(
                    "Notify serviceKey: %s, listener: %s with %s urls on subscription",
                    protocolServiceKey, listener, urls.size()));
            RegistryPushTrace.run(lastAppliedPush, () -> listener.notify(urls));
        }
    }

    /**
     * 移除监听器。{@code destroyed.get()} 成立时直接结束处理。
     *
     * @param serviceKey 服务键
     * @param notifyListener 地址通知监听器
     */
    public synchronized void removeListener(String serviceKey, NotifyListener notifyListener) {
        if (destroyed.get()) {
            return;
        }

        // synchronized method, no need to use DCL
        Set<NotifyListenerWithKey> notifyListeners = this.listeners.get(serviceKey);
        if (notifyListeners != null) {
            notifyListeners.removeIf(listener -> listener.getNotifyListener().equals(notifyListener));

            // ServiceKey has no listener, remove set
            if (notifyListeners.isEmpty()) {
                this.listeners.remove(serviceKey);
            }
        }
    }

    /**
     * 检查当前对象是否包含监听器集合。判定条件为 {@code CollectionUtils.isNotEmptyMap(listeners)}。
     *
     * @return 条件是否成立
     */
    public boolean hasListeners() {
        return CollectionUtils.isNotEmptyMap(listeners);
    }

    /**
     * 读取应用服务名集合。
     *
     * Get the correlative service name
     *
     * @return the correlative service name
     */
    public final Set<String> getServiceNames() {
        return serviceNames;
    }

    /**
     * 返回字段 {@code allInstances}。
     */
    public Map<String, List<ServiceInstance>> getAllInstances() {
        return allInstances;
    }

    /**
     * 检查当前状态。判定条件为 {@code serviceNames.contains(event.getServiceName())}。
     *
     * @param event {@link ServiceInstancesChangedEvent event}
     * @return If service name matches, return <code>true</code>, or <code>false</code>
     */
    private boolean accept(ServiceInstancesChangedEvent event) {
        return serviceNames.contains(event.getServiceName());
    }

    /**
     * 相关处理委托给 {@code retryEvent.getFailureRecordTime}。
     *
     * @param event 事件
     * @return 条件是否成立
     */
    protected boolean isRetryAndExpired(ServiceInstancesChangedEvent event) {
        if (event instanceof RetryServiceInstancesChangedEvent) {
            RetryServiceInstancesChangedEvent retryEvent = (RetryServiceInstancesChangedEvent) event;
            logger.warn(
                    INTERNAL_ERROR,
                    "unknown error in registry module",
                    "",
                    "Received address refresh retry event, " + retryEvent.getFailureRecordTime());
            if (retryEvent.getFailureRecordTime() < lastRefreshTime && !hasEmptyMetadata) {
                logger.warn(
                        INTERNAL_ERROR,
                        "unknown error in registry module",
                        "",
                        "Ignore retry event, event time: " + retryEvent.getFailureRecordTime() + ", last refresh time: "
                                + lastRefreshTime);
                return true;
            }
            logger.warn(INTERNAL_ERROR, "unknown error in registry module", "", "Retrying address notification...");
        }
        return false;
    }

    /**
     * 刷新实例。{@code event instanceof RetryServiceInstancesChangedEvent} 成立时直接结束处理。
     *
     * @param event 事件
     */
    private void refreshInstance(ServiceInstancesChangedEvent event) {
        if (event instanceof RetryServiceInstancesChangedEvent) {
            return;
        }
        String appName = event.getServiceName();
        List<ServiceInstance> appInstances = event.getServiceInstances();
        logger.info("Received instance notification, serviceName: " + appName + ", instances: " + appInstances.size());
        for (ServiceInstanceNotificationCustomizer serviceInstanceNotificationCustomizer :
                serviceInstanceNotificationCustomizers) {
            serviceInstanceNotificationCustomizer.customize(appInstances);
        }
        allInstances.put(appName, appInstances);
        lastRefreshTime = System.currentTimeMillis();
    }

    /**
     * 检查当前对象是否包含空值元数据。{@code revisionToInstances}为空时返回 {@code 0}。
     *
     * Calculate the number of revisions that failed to find metadata info.
     *
     * @param revisionToInstances instance list classified by revisions
     * @return the number of revisions that failed at fetching MetadataInfo
     */
    protected int hasEmptyMetadata(Map<String, List<ServiceInstance>> revisionToInstances) {
        if (revisionToInstances == null) {
            return 0;
        }

        StringBuilder builder = new StringBuilder();
        int emptyMetadataNum = 0;
        for (Map.Entry<String, List<ServiceInstance>> entry : revisionToInstances.entrySet()) {
            DefaultServiceInstance serviceInstance =
                    (DefaultServiceInstance) entry.getValue().get(0);
            if (serviceInstance == null || serviceInstance.getServiceMetadata() == MetadataInfo.EMPTY) {
                emptyMetadataNum++;
            }

            builder.append(entry.getKey());
            builder.append(' ');
        }

        if (emptyMetadataNum > 0) {
            builder.insert(
                    0,
                    emptyMetadataNum + "/" + revisionToInstances.size()
                            + " revisions failed to get metadata from remote: ");
            logger.error(INTERNAL_ERROR, "unknown error in registry module", "", builder.toString());
        } else {
            builder.insert(0, revisionToInstances.size() + " unique working revisions: ");
            logger.info(builder.toString());
        }
        return emptyMetadataNum;
    }

    /**
     * 解析元数据。通过 {@code set} 追加条目。
     *
     * @param revision 元数据版本标识
     * @param metadata 元数据
     */
    protected Map<ServiceInfo, Set<String>> parseMetadata(
            String revision, MetadataInfo metadata, Map<ServiceInfo, Set<String>> localServiceToRevisions) {
        Map<String, ServiceInfo> serviceInfos = metadata.getServices();
        for (Map.Entry<String, ServiceInfo> entry : serviceInfos.entrySet()) {
            Set<String> set = localServiceToRevisions.computeIfAbsent(entry.getValue(), _k -> new TreeSet<>());
            set.add(revision);
        }

        return localServiceToRevisions;
    }

    /**
     * 读取服务URL集合缓存。通过 {@code urls} 追加条目。
     *
     * @param protocol 协议
     * @param port 端口
     * @return 服务URL集合缓存
     */
    protected Object getServiceUrlsCache(
            Map<String, List<ServiceInstance>> revisionToInstances, Set<String> revisions, String protocol, int port) {
        List<URL> urls = new ArrayList<>();
        for (String r : revisions) {
            for (ServiceInstance i : revisionToInstances.get(r)) {
                if (port > 0) {
                    if (i.getPort() == port) {
                        urls.add(i.toURL(protocol).setScopeModel(i.getApplicationModel()));
                    } else {
                        urls.add(((DefaultServiceInstance) i)
                                .copyFrom(port)
                                .toURL(protocol)
                                .setScopeModel(i.getApplicationModel()));
                    }
                    continue;
                }
                // different protocols may have ports specified in meta
                if (ServiceInstanceMetadataUtils.hasEndpoints(i)) {
                    DefaultServiceInstance.Endpoint endpoint = ServiceInstanceMetadataUtils.getEndpoint(i, protocol);
                    if (endpoint != null && endpoint.getPort() != i.getPort()) {
                        urls.add(((DefaultServiceInstance) i).copyFrom(endpoint).toURL(endpoint.getProtocol()));
                        continue;
                    }
                }
                urls.add(i.toURL(protocol).setScopeModel(i.getApplicationModel()));
            }
        }
        return urls;
    }

    /**
     * 读取地址集合。相关处理委托给 {@code urls.addAll}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param consumerURL 消费者URL
     * @return 地址集合
     */
    protected List<URL> getAddresses(ProtocolServiceKey protocolServiceKey, URL consumerURL) {
        List<ProtocolServiceKeyWithUrls> protocolServiceKeyWithUrlsList =
                serviceUrls.get(protocolServiceKey.getInterfaceName());
        List<URL> urls = new ArrayList<>();
        if (protocolServiceKeyWithUrlsList != null) {
            for (ProtocolServiceKeyWithUrls protocolServiceKeyWithUrls : protocolServiceKeyWithUrlsList) {
                if (ProtocolServiceKey.Matcher.isMatch(
                        protocolServiceKey, protocolServiceKeyWithUrls.getProtocolServiceKey())) {
                    urls.addAll(protocolServiceKeyWithUrls.getUrls());
                }
            }
        }
        if (serviceUrls.containsKey(CommonConstants.ANY_VALUE)) {
            for (ProtocolServiceKeyWithUrls protocolServiceKeyWithUrls : serviceUrls.get(CommonConstants.ANY_VALUE)) {
                urls.addAll(protocolServiceKeyWithUrls.getUrls());
            }
        }
        return urls;
    }

    /**
     * 把新生成的地址集合送给已登记的接口监听器，使目录能更新 Invoker。
     *
     * race condition is protected by onEvent/doOnEvent
     */
    protected void notifyAddressChanged() {

        MetricsEventBus.post(RegistryEvent.toNotifyEvent(applicationModel), () -> {
            Map<String, Integer> lastNumMap = new HashMap<>();
            // 1 different services
            listeners.forEach((serviceKey, listenerSet) -> {
                // 2 multiple subscription listener of the same service
                for (NotifyListenerWithKey listenerWithKey : listenerSet) {
                    NotifyListener notifyListener = listenerWithKey.getNotifyListener();

                    List<URL> urls = toUrlsWithEmpty(
                            getAddresses(listenerWithKey.getProtocolServiceKey(), notifyListener.getConsumerUrl()));
                    logger.info(
                            "Notify service " + listenerWithKey.getProtocolServiceKey() + " with urls " + urls.size());
                    notifyListener.notify(urls);
                    lastNumMap.put(serviceKey, urls.size());
                }
            });
            return lastNumMap;
        });
    }

    /**
     * 通过 {@code urls} 追加条目。
     *
     * @param urls URL集合
     */
    protected List<URL> toUrlsWithEmpty(List<URL> urls) {
        boolean emptyProtectionEnabled =
                serviceDiscovery.getUrl().getParameter(ENABLE_EMPTY_PROTECTION_KEY, DEFAULT_ENABLE_EMPTY_PROTECTION);
        if (!emptyProtectionEnabled && urls == null) {
            urls = new ArrayList<>();
        } else if (emptyProtectionEnabled && urls == null) {
            urls = Collections.emptyList();
        }

        if (CollectionUtils.isEmpty(urls) && !emptyProtectionEnabled) {
            // notice that the service of this.url may not be the same as notify listener.
            URL empty = URLBuilder.from(serviceDiscovery.getUrl())
                    .setProtocol(EMPTY_PROTOCOL)
                    .build();
            urls.add(empty);
        }
        return urls;
    }

    /**
     * 其中读取应用服务名集合的步骤交给 {@link #getServiceNames}。
     *
     * Since this listener is shared among interfaces, destroy this listener only when all interface listener are unsubscribed
     */
    public void destroy() {
        if (destroyed.compareAndSet(false, true)) {
            logger.info("Destroying instance listener of  " + this.getServiceNames());
            serviceDiscovery.removeServiceInstancesChangedListener(this);
            synchronized (this) {
                DiagnosticRecorder recorder = DiagnosticRecorder.get(applicationModel);
                recorder.removeState(diagnosticId + ":received");
                recorder.removeState(diagnosticId + ":applied");
                allInstances.clear();
                serviceUrls.clear();
                listeners.clear();
                if (retryFuture != null && !retryFuture.isDone()) {
                    retryFuture.cancel(true);
                }
            }
        }
    }

    /**
     * 判断销毁条件是否成立。判定条件为 {@code destroyed.get()}。
     *
     * @return 条件是否成立
     */
    public boolean isDestroyed() {
        return destroyed.get();
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServiceInstancesChangedListener)) {
            return false;
        }
        ServiceInstancesChangedListener that = (ServiceInstancesChangedListener) o;
        return Objects.equals(getServiceNames(), that.getServiceNames()) && Objects.equals(listeners, that.listeners);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(getClass(), getServiceNames())}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), getServiceNames());
    }

    /**
     * 应用级服务发现中的任务。内部持有 {@code retryEvent}。
     */
    protected class AddressRefreshRetryTask implements Runnable {
        /** 重试事件。 */
        private final RetryServiceInstancesChangedEvent retryEvent;

        /** 在 {@link #run} 中通过 {@code release} 访问的 {@code Semaphore}。 */
        private final Semaphore retryPermission;

        /** 跟踪。 */
        private final RegistryPushTrace trace;

        /**
         * 构造时保存{@code retryPermission}。
         *
         * @param serviceName 服务名
         */
        public AddressRefreshRetryTask(Semaphore semaphore, String serviceName) {
            this.retryEvent = new RetryServiceInstancesChangedEvent(serviceName);
            this.retryPermission = semaphore;
            this.trace = RegistryPushTrace.current();
        }

        /**
         * 相关处理委托给 {@code retryPermission.release}。
         */
        @Override
        public void run() {
            retryPermission.release();
            RegistryPushTrace.run(trace, () -> ServiceInstancesChangedListener.this.onEvent(retryEvent));
        }
    }

    /**
     * 保存应用级服务发现所需的带协议的服务键、地址通知监听器。
     */
    public static class NotifyListenerWithKey {
        /** 带协议的服务键。保存 {@link #getProtocolServiceKey} 返回的值。 */
        private final ProtocolServiceKey protocolServiceKey;

        /** 地址通知监听器。保存 {@link #getNotifyListener} 返回的值。 */
        private final NotifyListener notifyListener;

        /**
         * 构造时保存带协议的服务键、地址通知监听器。
         *
         * @param protocolServiceKey 带协议的服务键
         * @param notifyListener 地址通知监听器
         */
        public NotifyListenerWithKey(ProtocolServiceKey protocolServiceKey, NotifyListener notifyListener) {
            this.protocolServiceKey = protocolServiceKey;
            this.notifyListener = notifyListener;
        }

        /**
         * 读取带协议的服务键。
         *
         * @return 带协议的服务键
         */
        public ProtocolServiceKey getProtocolServiceKey() {
            return protocolServiceKey;
        }

        /**
         * 读取地址通知监听器。
         *
         * @return 地址通知监听器
         */
        public NotifyListener getNotifyListener() {
            return notifyListener;
        }

        /**
         * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            NotifyListenerWithKey that = (NotifyListenerWithKey) o;
            return Objects.equals(protocolServiceKey, that.protocolServiceKey)
                    && Objects.equals(notifyListener, that.notifyListener);
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。
         * 结果取自 {@code Objects.hash(protocolServiceKey, notifyListener)}。
         */
        @Override
        public int hashCode() {
            return Objects.hash(protocolServiceKey, notifyListener);
        }
    }

    /**
     * 保存应用级服务发现所需的带协议的服务键、URL集合。
     */
    public static class ProtocolServiceKeyWithUrls {
        /** 带协议的服务键。保存 {@link #getProtocolServiceKey} 返回的值。 */
        private final ProtocolServiceKey protocolServiceKey;

        /** URL集合。保存 {@link #getUrls} 返回的值。 */
        private final List<URL> urls;

        /**
         * 构造时保存带协议的服务键、URL集合。
         *
         * @param protocolServiceKey 带协议的服务键
         * @param urls URL集合
         */
        public ProtocolServiceKeyWithUrls(ProtocolServiceKey protocolServiceKey, List<URL> urls) {
            this.protocolServiceKey = protocolServiceKey;
            this.urls = urls;
        }

        /**
         * 读取带协议的服务键。
         *
         * @return 带协议的服务键
         */
        public ProtocolServiceKey getProtocolServiceKey() {
            return protocolServiceKey;
        }

        /**
         * 读取URL集合。
         *
         * @return URL集合
         */
        public List<URL> getUrls() {
            return urls;
        }
    }
}
