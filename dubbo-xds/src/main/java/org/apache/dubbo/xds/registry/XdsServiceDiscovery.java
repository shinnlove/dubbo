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
package org.apache.dubbo.xds.registry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.client.AbstractServiceDiscovery;
import org.apache.dubbo.registry.client.ServiceInstance;
import org.apache.dubbo.registry.client.event.ServiceInstancesChangedEvent;
import org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.xds.bootstrap.Bootstrapper;
import org.apache.dubbo.xds.bootstrap.Bootstrapper.BootstrapInfo;
import org.apache.dubbo.xds.client.XdsResourceGraph;
import org.apache.dubbo.xds.client.XdsResourceGraph.Snapshot;
import org.apache.dubbo.xds.client.XdsRuntimePool;
import org.apache.dubbo.xds.security.CertificateFiles;
import org.apache.dubbo.xds.traffic.XdsLoadStats;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

import com.google.protobuf.Value;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.cluster.v3.Cluster;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.core.v3.HealthStatus;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.endpoint.v3.ClusterLoadAssignment;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.endpoint.v3.LbEndpoint;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.endpoint.v3.LocalityLbEndpoints;

import static org.apache.dubbo.common.constants.CommonConstants.REGISTRY_LOCAL_FILE_CACHE_ENABLED;
import static org.apache.dubbo.common.constants.RegistryConstants.PROVIDED_BY;
import static org.apache.dubbo.common.constants.RegistryConstants.PROVIDER_PORT;

/**
 * 服务注册与发现中的 {@code XdsServiceDiscovery}。
 * 承接 {@link org.apache.dubbo.registry.client.AbstractServiceDiscovery} 的约定。
 * 主要处理入口为 {@code loadBootstrap}。
 *
 * Workload addresses come from xDS; each instance supplies its own revision-free metadata.
 */
public final class XdsServiceDiscovery extends AbstractServiceDiscovery {
    /** 启动。 */
    private final BootstrapInfo bootstrap;

    /** 运行时。 */
    private final XdsRuntimePool.Lease runtime;

    /** 由 {@link #doDestroy} 关闭的{@code AutoCloseable}。 */
    private final AutoCloseable certificateWatch;

    /** 状态。 */
    private final ScheduledExecutorService state;

    /** 在 {@link #fetch} 中通过 {@code submit} 访问的 {@code ThreadPoolExecutor}。 */
    private final ThreadPoolExecutor workers;

    private final MetadataFetcher metadataFetcher;

    /** {@code bindings}的索引，映射类型为 {@code Map<String, Binding>}。 */
    private final Map<String, Binding> bindings = new ConcurrentHashMap<>();

    private final long ttlMillis;

    /** 刷新毫秒。 */
    private final long refreshMillis;

    /** 最大值端点集合。 */
    private final int maxEndpoints;

    /** 由 {@link #getDiscardedMetadataResults} 查询的{@code AtomicLong}。 */
    private final AtomicLong discardedMetadataResults = new AtomicLong();

    /**
     * 沿用本类的构造流程，以 {@code applicationModel, registryURL, null} 作为委托参数。
     *
     * @param applicationModel 应用作用域模型
     * @param registryURL 注册中心URL
     */
    public XdsServiceDiscovery(ApplicationModel applicationModel, URL registryURL) {
        this(applicationModel, registryURL, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code applicationModel, registryURL, metadataFetcher, loadBootstrap(registryURL)} 作为委托参数。
     *
     * @param applicationModel 应用作用域模型
     * @param registryURL 注册中心URL
     */
    XdsServiceDiscovery(ApplicationModel applicationModel, URL registryURL, MetadataFetcher metadataFetcher) {
        this(applicationModel, registryURL, metadataFetcher, loadBootstrap(registryURL));
    }

    /**
     * 构造时保存启动。
     *
     * @param applicationModel 应用作用域模型
     * @param registryURL 注册中心URL
     * @param bootstrap 启动
     */
    private XdsServiceDiscovery(
            ApplicationModel applicationModel,
            URL registryURL,
            MetadataFetcher metadataFetcher,
            BootstrapInfo bootstrap) {
        super(applicationModel, checkedRegistryURL(registryURL));
        this.bootstrap = bootstrap;
        ttlMillis = registryURL.getParameter("xds.metadata.ttl", 60_000L);
        refreshMillis = registryURL.getParameter("xds.metadata.refresh", 30_000L);
        maxEndpoints = registryURL.getParameter("xds.metadata.max-endpoints", 2048);
        int concurrency = registryURL.getParameter("xds.metadata.concurrency", 4);
        try {
            runtime = XdsRuntimePool.acquire(bootstrap);
        } catch (RuntimeException error) {
            refreshCacheFuture.cancel(true);
            metaCacheManager.destroy();
            throw error;
        }
        state = Executors.newSingleThreadScheduledExecutor(task -> daemon(task, "dubbo-xds-discovery"));
        workers = new ThreadPoolExecutor(
                concurrency,
                concurrency,
                0,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(256),
                task -> daemon(task, "dubbo-xds-metadata"));
        this.metadataFetcher =
                metadataFetcher == null ? new PointToPointMetadataFetcher(applicationModel) : metadataFetcher;
        state.scheduleWithFixedDelay(this::refresh, 500, 500, TimeUnit.MILLISECONDS);
        certificateWatch = runtime.getSecurity()
                .watchCertificates(() -> execute(() -> {
                    for (Binding binding : bindings.values()) {
                        if (binding.snapshot != null) {
                            update(binding, binding.snapshot);
                        }
                    }
                }));
    }

    /**
     * 相关处理委托给 {@code url.addParameter}。
     *
     * @param url 本次操作使用的 URL
     * @return 本次操作得到的 URL
     */
    private static URL checkedRegistryURL(URL url) {
        long ttl = url.getParameter("xds.metadata.ttl", 60_000L);
        long refresh = url.getParameter("xds.metadata.refresh", 30_000L);
        int max = url.getParameter("xds.metadata.max-endpoints", 2048);
        int concurrency = url.getParameter("xds.metadata.concurrency", 4);
        if (ttl < 1 || refresh < 1 || refresh > ttl || max < 1 || concurrency < 1 || concurrency > 64) {
            throw new IllegalArgumentException("Invalid xDS metadata cache or concurrency configuration");
        }
        return url.addParameter(REGISTRY_LOCAL_FILE_CACHE_ENABLED, "false");
    }

    /**
     * 加载启动。内部调用 {@link #checkedRegistryURL}。
     *
     * @param registryURL 注册中心URL
     */
    private static BootstrapInfo loadBootstrap(URL registryURL) {
        checkedRegistryURL(registryURL);
        try {
            String file = registryURL.getParameter("xds.bootstrap.file");
            String config = registryURL.getParameter("xds.bootstrap.config");
            long wait = registryURL.getParameter("xds.bootstrap.wait", 30_000L);
            if ((file == null || file.trim().isEmpty())
                    && (config == null || config.trim().isEmpty())) {
                return Bootstrapper.loadDefault(wait);
            }
            return Bootstrapper.load(System.getenv(), file, config, wait);
        } catch (IOException error) {
            throw new IllegalStateException("Unable to load xDS bootstrap", error);
        }
    }

    /**
     * 相关处理委托给 {@code thread.setDaemon}。
     *
     * @param task 任务
     * @param name 名称
     */
    private static Thread daemon(Runnable task, String name) {
        Thread thread = new Thread(task, name);
        thread.setDaemon(true);
        return thread;
    }

    /**
     * {@code services == null || services.trim().isEmpty()} 成立时抛出 {@code IllegalArgumentException}。
     * 通过 {@code targets} 追加条目。
     *
     * @param reference 服务引用
     * @return 本次操作得到的 URL
     */
    URL referenceTargets(URL reference) {
        String services = reference.getParameter(PROVIDED_BY);
        if (services == null || services.trim().isEmpty()) {
            throw new IllegalArgumentException("xDS references require explicit provided-by Kubernetes Services");
        }
        String namespace = MetadataEntryOptions.parameter(
                reference,
                registryURL,
                "provider-namespace",
                bootstrap
                        .getNode()
                        .getMetadata()
                        .getFieldsOrDefault("NAMESPACE", Value.getDefaultInstance())
                        .getStringValue());
        String domain = MetadataEntryOptions.parameter(reference, registryURL, "xds.cluster-domain", "cluster.local");
        String protocol = reference.getParameter("protocol", "tri");
        int port = reference.getParameter(PROVIDER_PORT, registryURL.getParameter(PROVIDER_PORT, 0));
        Set<String> targets = new LinkedHashSet<>();
        for (String service : services.split(",")) {
            DiscoveryTarget target = service.contains("://")
                    ? DiscoveryTarget.parse(service.trim())
                    : DiscoveryTarget.kubernetes(service.trim(), namespace, domain, port, protocol);
            if (!protocol.equals(target.getProtocol())) {
                throw new IllegalArgumentException("Explicit xDS target protocol must match the reference protocol");
            }
            targets.add(target.toString());
        }
        return reference.addParameter(PROVIDED_BY, String.join(",", targets)).addParameter("protocol", protocol);
    }

    /**
     * 绑定服务引用。结果取自 {@code bindReference(reference, null)}。
     *
     * @param reference 服务引用
     * @return 本次操作得到的 URL
     */
    URL bindReference(URL reference) {
        return bindReference(reference, null);
    }

    /**
     * 绑定服务引用。内部调用 {@link #referenceTargets}。
     *
     * @param reference 服务引用
     * @return 本次操作得到的 URL
     */
    synchronized URL bindReference(URL reference, NotifyListener owner) {
        URL transformed = referenceTargets(reference);
        MetadataEntryConfig config = new MetadataEntryConfig(reference, registryURL);
        Map<String, DiscoveryTarget> targets = new LinkedHashMap<>();
        for (String key : transformed.getParameter(PROVIDED_BY).split(",")) {
            DiscoveryTarget target = DiscoveryTarget.parse(key);
            new MetadataEntryOptions(config, target);
            Binding existing = bindings.get(key);
            if (existing != null && !existing.config.equals(config)) {
                throw new IllegalArgumentException(
                        "References sharing an xDS target must use the same metadata configuration");
            }
            targets.put(key, target);
        }
        targets.forEach((key, target) -> {
            Binding binding = bindings.computeIfAbsent(key, ignored -> new Binding(target, config));
            if (owner != null) binding.owners.add(owner);
            execute(() -> start(binding));
        });
        return transformed;
    }

    /**
     * 内部调用 {@link #execute}。
     */
    void releaseReference(URL targets, NotifyListener owner) {
        for (String key : targets.getParameter(PROVIDED_BY).split(",")) {
            Binding binding = bindings.get(key);
            if (binding != null) {
                binding.owners.remove(owner);
            }
        }
        execute(this::removeUnusedBindings);
    }

    /**
     * 内部调用 {@link #close}。
     */
    private void removeUnusedBindings() {
        for (Map.Entry<String, Binding> item : bindings.entrySet()) {
            String key = item.getKey();
            boolean used = instanceListeners.stream()
                    .anyMatch(other -> other.getServiceNames().contains(key));
            if (!used && item.getValue().owners.isEmpty()) {
                close(bindings.remove(key));
            }
        }
    }

    /**
     * 相关处理委托给 {@code runtime.getClient}。
     */
    private void start(Binding binding) {
        if (binding.graph != null || bindings.get(binding.target.toString()) != binding || isDestroy()) {
            return;
        }
        binding.graph = new XdsResourceGraph(
                runtime.getClient(),
                bootstrap,
                binding.target,
                snapshot -> execute(() -> update(binding, snapshot)),
                error -> binding.lastError = error.getClass().getSimpleName());
    }

    /**
     * {@code existing}有值时返回 {@code existing}。
     * 通过 {@code binding.metadataContexts} 记录键值映射。
     *
     * @param target 目标
     */
    private MetadataContext metadataContext(Binding binding, DiscoveryTarget target) {
        MetadataContext existing = binding.metadataContexts.get(target);
        if (existing != null) return existing;
        MetadataContext context = new MetadataContext();
        binding.metadataContexts.put(target, context);
        context.graph = XdsResourceGraph.forMetadata(
                runtime.getClient(),
                bootstrap,
                target,
                snapshot -> execute(() -> {
                    if (bindings.get(binding.target.toString()) != binding
                            || binding.metadataContexts.get(target) != context
                            || isDestroy()) return;
                    context.snapshot = snapshot;
                    if (binding.snapshot != null) update(binding, binding.snapshot);
                }),
                error -> binding.lastError = "MetadataGraph" + error.getClass().getSimpleName());
        return context;
    }

    /**
     * {@code !cluster.startsWith("outbound|")} 成立时返回 {@code source}。
     * 相关处理委托给 {@code cluster.startsWith}。
     *
     * @param source 来源
     * @param cluster 集群
     */
    private static DiscoveryTarget destination(DiscoveryTarget source, String cluster) {
        if (!cluster.startsWith("outbound|")) return source;
        String[] parts = cluster.split("\\|", -1);
        if (parts.length != 4) throw new IllegalArgumentException("Invalid Istio outbound cluster identity");
        return new DiscoveryTarget(parts[3], Integer.parseInt(parts[1]), source.getProtocol());
    }

    /**
     * {@code bindings.get(binding.target.toString()) != binding || isDestroy()} 成立时直接结束处理。
     * 内部调用 {@link #addresses}。
     */
    private void update(Binding binding, Snapshot snapshot) {
        if (bindings.get(binding.target.toString()) != binding || isDestroy()) {
            return;
        }
        binding.snapshot = snapshot;
        Map<String, XdsEndpoint> desired = addresses(snapshot, () -> binding.snapshot);
        Map<String, XdsEndpoint> metadata = new LinkedHashMap<>();
        Map<String, MetadataEntryOptions> options = new LinkedHashMap<>();
        Set<DiscoveryTarget> requiredMetadata = new LinkedHashSet<>();
        Map<DiscoveryTarget, Map<String, List<XdsEndpoint>>> metadataByHost = new LinkedHashMap<>();
        for (Cluster cluster : snapshot.getClusters().values()) {
            DiscoveryTarget destination = destination(binding.target, cluster.getName());
            MetadataEntryOptions entry = new MetadataEntryOptions(binding.config, destination);
            if (!destination.equals(binding.target) || !entry.target.equals(binding.target)) {
                requiredMetadata.add(entry.target);
                MetadataContext context = metadataContext(binding, entry.target);
                Map<String, List<XdsEndpoint>> byHost = new LinkedHashMap<>();
                if (context.snapshot != null && context.snapshot.isReady()) {
                    addresses(context.snapshot, () -> context.snapshot)
                            .values()
                            .forEach(
                                    endpoint -> byHost.computeIfAbsent(endpoint.getHost(), ignored -> new ArrayList<>())
                                            .add(endpoint));
                }
                metadataByHost.put(entry.target, byHost);
            }
        }
        for (DiscoveryTarget target : new ArrayList<>(binding.metadataContexts.keySet())) {
            if (!requiredMetadata.contains(target))
                binding.metadataContexts.remove(target).graph.close();
        }
        desired.forEach((identity, endpoint) -> {
            DiscoveryTarget destination =
                    destination(binding.target, endpoint.getCluster().getName());
            MetadataEntryOptions entry = new MetadataEntryOptions(binding.config, destination);
            options.put(identity, entry);
            if (destination.equals(binding.target) && entry.target.equals(binding.target)) {
                metadata.put(identity, endpoint);
            } else {
                List<XdsEndpoint> candidates =
                        metadataByHost.get(entry.target).getOrDefault(endpoint.getHost(), Collections.emptyList());
                if (candidates.size() == 1) metadata.put(identity, candidates.get(0));
                else
                    binding.lastError =
                            candidates.isEmpty() ? "MetadataEndpointUnavailable" : "MetadataEndpointAmbiguous";
            }
        });
        for (String identity : new ArrayList<>(binding.entries.keySet())) {
            Entry old = binding.entries.get(identity);
            if (!desired.containsKey(identity)
                    || !old.endpoint.hasSameMetadataContext(desired.get(identity))
                    || (old.metadataEndpoint == null
                            ? metadata.get(identity) != null
                            : !old.metadataEndpoint.hasSameMetadataContext(metadata.get(identity)))) {
                if (old.task != null) {
                    old.task.cancel(true);
                }
                binding.entries.remove(identity);
            }
        }
        for (Map.Entry<String, XdsEndpoint> item : desired.entrySet()) {
            Entry entry = binding.entries.get(item.getKey());
            if (entry == null && binding.entries.size() < maxEndpoints) {
                entry = new Entry(item.getValue(), metadata.get(item.getKey()), options.get(item.getKey()));
                binding.entries.put(item.getKey(), entry);
                fetch(binding, entry);
            } else if (entry != null) {
                entry.endpoint = item.getValue();
                entry.metadataEndpoint = metadata.get(item.getKey());
            } else {
                binding.lastError = "MetadataEndpointLimit";
            }
        }
        publish(binding);
    }

    /**
     * 通过 {@code desired} 记录键值映射。
     *
     * @param current 当前
     */
    private Map<String, XdsEndpoint> addresses(Snapshot snapshot, Supplier<Snapshot> current) {
        Map<String, XdsEndpoint> desired = new LinkedHashMap<>();
        for (Cluster cluster : snapshot.getClusters().values()) {
            String eds = cluster.getEdsClusterConfig().getServiceName();
            ClusterLoadAssignment assignment = snapshot.getEndpoints().get(eds.isEmpty() ? cluster.getName() : eds);
            if (assignment == null) {
                continue;
            }
            for (LocalityLbEndpoints locality : assignment.getEndpointsList()) {
                if (locality.hasLoadBalancingWeight()
                        && locality.getLoadBalancingWeight().getValue() == 0) {
                    continue;
                }
                for (LbEndpoint endpoint : locality.getLbEndpointsList()) {
                    if ((endpoint.getHealthStatus() != HealthStatus.UNKNOWN
                                    && endpoint.getHealthStatus() != HealthStatus.HEALTHY)
                            || (!("tri".equals(snapshot.getTarget().getProtocol())
                                            && cluster.getLbPolicy() == Cluster.LbPolicy.LEAST_REQUEST)
                                    && endpoint.hasLoadBalancingWeight()
                                    && endpoint.getLoadBalancingWeight().getValue() == 0)) {
                        continue;
                    }
                    XdsEndpoint address =
                            new XdsEndpoint(snapshot, cluster, locality, endpoint, runtime.getSecurity(), current);
                    desired.put(address.identity(), address);
                }
            }
        }
        return desired;
    }

    /**
     * {@code entry.task != null || entry.metadataEndpoint == null || isDestroy()} 成立时直接结束处理。
     * 相关处理委托给 {@code workers.submit}。
     *
     * @param entry 条目
     */
    private void fetch(Binding binding, Entry entry) {
        if (entry.task != null || entry.metadataEndpoint == null || isDestroy()) {
            return;
        }
        XdsEndpoint endpoint = entry.endpoint;
        XdsEndpoint metadataEndpoint = entry.metadataEndpoint;
        try {
            entry.task = workers.submit(() -> {
                MetadataInfo metadata = null;
                Throwable failure = null;
                try {
                    metadata = metadataFetcher.fetch(endpoint, metadataEndpoint, entry.options);
                } catch (Exception error) {
                    failure = error;
                }
                MetadataInfo value = metadata;
                Throwable error = failure;
                execute(() -> complete(binding, entry, value, error));
            });
        } catch (RejectedExecutionException rejected) {
            entry.nextAttempt = System.currentTimeMillis() + 1000;
            binding.lastError = "MetadataQueueFull";
        }
    }

    /**
     * 内部调用 {@link #failureCauses}。
     *
     * @param entry 条目
     * @param metadata 元数据
     * @param failure 失败
     */
    private void complete(Binding binding, Entry entry, MetadataInfo metadata, Throwable failure) {
        if (isDestroy()
                || bindings.get(binding.target.toString()) != binding
                || binding.entries.get(entry.endpoint.identity()) != entry) {
            discardedMetadataResults.incrementAndGet();
            return;
        }
        entry.task = null;
        long now = System.currentTimeMillis();
        if (failure == null && metadata != null) {
            binding.metadataSuccesses++;
            entry.lastFailure = null;
            entry.failureCauses = Collections.emptyList();
            entry.metadata = metadata;
            entry.expires = now + ttlMillis;
            entry.nextAttempt = now + refreshMillis;
            entry.failures = 0;
            if (binding.entries.values().stream().allMatch(item -> item.metadataEndpoint != null)) {
                binding.lastError = null;
            }
        } else {
            binding.metadataFailures++;
            entry.lastFailure = failure == null
                    ? "EMPTY_METADATA"
                    : TriRpcStatus.getStatus(failure).code.name();
            entry.failureCauses = failureCauses(failure);
            entry.failures = Math.min(entry.failures + 1, 5);
            entry.nextAttempt = now + Math.min(30_000, 1000L << (entry.failures - 1));
            binding.lastError =
                    failure == null ? "EmptyMetadata" : failure.getClass().getSimpleName();
        }
        publish(binding);
    }

    /**
     * {@code isDestroy()} 成立时直接结束处理。内部调用 {@link #fetch}。
     */
    private void refresh() {
        if (isDestroy()) {
            return;
        }
        long now = System.currentTimeMillis();
        for (Binding binding : bindings.values()) {
            boolean expired = false;
            for (Entry entry : binding.entries.values()) {
                if (entry.metadata != null && now >= entry.expires) {
                    entry.metadata = null;
                    expired = true;
                }
                if (now >= entry.nextAttempt) {
                    fetch(binding, entry);
                }
            }
            if (expired) {
                publish(binding);
            }
        }
    }

    /**
     * 通过 {@code instances} 追加条目。
     */
    private void publish(Binding binding) {
        List<ServiceInstance> instances = new ArrayList<>();
        for (Entry entry : binding.entries.values()) {
            if (entry.metadata != null && entry.expires > System.currentTimeMillis()) {
                instances.add(new XdsServiceInstance(entry.endpoint, entry.metadata, applicationModel));
            }
        }
        binding.instances = Collections.unmodifiableList(instances);
        ServiceInstancesChangedEvent event = new ServiceInstancesChangedEvent(binding.target.toString(), instances);
        for (ServiceInstancesChangedListener listener : instanceListeners) {
            if (listener.getServiceNames().contains(binding.target.toString())) {
                try {
                    listener.onEvent(event);
                } catch (RuntimeException error) {
                    binding.lastError = "InstanceListenerFailure";
                }
            }
        }
    }

    /**
     * 相关处理委托给 {@code state.execute}。
     *
     * @param task 任务
     */
    private void execute(Runnable task) {
        if (!isDestroy()) {
            try {
                state.execute(task);
            } catch (RejectedExecutionException shutdown) {
                if (!isDestroy()) {
                    throw shutdown;
                }
            }
        }
    }

    /**
     * 读取服务集合。
     * 结果取自 {@code Collections.unmodifiableSet(new LinkedHashSet<>(bindings.keySet()))}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getServices
     */
    @Override
    public Set<String> getServices() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(bindings.keySet()));
    }

    /**
     * 相关处理委托给 {@code runtime.getClient}。
     *
     * LRS states use bootstrap server indexes and never expose channel credentials or addresses.
     */
    public Map<String, String> inspectLoadReporting() {
        return isDestroy() ? Collections.emptyMap() : runtime.getClient().getLoadReportingStates();
    }

    /**
     * 相关处理委托给 {@code runtime.getSecurity}。
     *
     * Shared certificate state excludes bootstrap configuration and never initiates file loading.
     */
    public Map<String, CertificateFiles.Status> inspectCertificateProviders() {
        return isDestroy() ? Collections.emptyMap() : runtime.getSecurity().inspectCertificateProviders();
    }

    /**
     * 相关处理委托给 {@code runtime.getClient}。
     *
     * Shared workload totals include business and metadata attempts across all references and registries.
     */
    public List<XdsLoadStats.Snapshot> inspectLoadStats() {
        return isDestroy()
                ? Collections.emptyList()
                : runtime.getClient().getLoadStats().snapshot();
    }

    /**
     * {@code isDestroy()} 成立时返回 {@code CompletableFuture.completedFuture(Collections.emptyMap())}。
     * 相关处理委托给 {@code CompletableFuture.completedFuture}。
     *
     * A serialized diagnostic snapshot; it excludes bootstrap contents, credentials and metadata payloads.
     *
     * @return 表示后续完成结果的 Future
     */
    public CompletableFuture<Map<String, TargetStatus>> inspectTargets() {
        if (isDestroy()) {
            return CompletableFuture.completedFuture(Collections.emptyMap());
        }
        CompletableFuture<Map<String, TargetStatus>> result = new CompletableFuture<>();
        try {
            state.execute(() -> {
                Map<String, TargetStatus> statuses = new LinkedHashMap<>();
                bindings.forEach((name, binding) -> statuses.put(
                        name,
                        new TargetStatus(
                                binding.entries.size(),
                                binding.instances.size(),
                                binding.snapshot != null
                                        && binding.snapshot.isReady()
                                        && binding.metadataContexts.values().stream()
                                                .allMatch(context ->
                                                        context.snapshot != null && context.snapshot.isReady()),
                                binding.lastError,
                                binding.metadataSuccesses,
                                binding.metadataFailures,
                                metadataFailures(binding),
                                metadataFailureCauses(binding))));
                result.complete(Collections.unmodifiableMap(statuses));
            });
        } catch (RejectedExecutionException closed) {
            result.complete(Collections.emptyMap());
        }
        return result;
    }

    /**
     * 结果取自 {@code discardedMetadataResults.get()}。
     */
    public long getDiscardedMetadataResults() {
        return discardedMetadataResults.get();
    }

    /**
     * 读取实例集合。
     *
     * @param serviceName 服务名
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getInstances
     */
    @Override
    public List<ServiceInstance> getInstances(String serviceName) {
        Binding binding = bindings.get(serviceName);
        return binding == null ? Collections.emptyList() : binding.instances;
    }

    /**
     * 新建并返回 {@code XdsServiceInstancesChangedListener}。
     *
     * @param serviceNames 应用服务名集合
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#createListener
     */
    @Override
    public ServiceInstancesChangedListener createListener(Set<String> serviceNames) {
        return new XdsServiceInstancesChangedListener(serviceNames, this);
    }

    /**
     * 添加服务实例集合变化监听器。具体调用 {@code instanceListeners.add(listener)}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#addServiceInstancesChangedListener
     */
    @Override
    public void addServiceInstancesChangedListener(ServiceInstancesChangedListener listener) {
        instanceListeners.add(listener);
    }

    /**
     * 移除服务实例集合变化监听器。内部调用 {@link #execute}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#removeServiceInstancesChangedListener
     */
    @Override
    public void removeServiceInstancesChangedListener(ServiceInstancesChangedListener listener) {
        instanceListeners.remove(listener);
        execute(this::removeUnusedBindings);
    }

    /**
     * 读取延迟。该实现固定返回 {@code 0}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getDelay
     */
    @Override
    public long getDelay() {
        return 0;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param instance 实例
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doRegister
     */
    @Override
    protected void doRegister(ServiceInstance instance) {
        /* Kubernetes owns remote workload registration. */
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param instance 实例
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doUnregister
     */
    @Override
    protected void doUnregister(ServiceInstance instance) {
        /* Preserve the local metadata lifecycle in the superclass. */
    }

    /**
     * {@code binding}为空时直接结束处理。执行期间关闭 {@code binding.graph}。
     */
    private static void close(Binding binding) {
        if (binding == null) {
            return;
        }
        binding.snapshot = null;
        if (binding.graph != null) {
            binding.graph.close();
        }
        binding.metadataContexts.values().forEach(context -> context.graph.close());
        binding.metadataContexts.clear();
        binding.entries.values().forEach(entry -> {
            if (entry.task != null) {
                entry.task.cancel(true);
            }
        });
        binding.entries.clear();
    }

    /**
     * 执行期间关闭 {@code certificateWatch}。
     *
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doDestroy
     */
    @Override
    protected void doDestroy() throws Exception {
        certificateWatch.close();
        state.shutdownNow();
        try {
            state.awaitTermination(5, TimeUnit.SECONDS);
        } finally {
            bindings.values().forEach(XdsServiceDiscovery::close);
            bindings.clear();
            instanceListeners.clear();
            workers.shutdownNow();
            runtime.close();
        }
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#toString
     */
    @Override
    public String toString() {
        return "Istio xDS ServiceDiscovery[targets=" + bindings.size() + "]";
    }

    /**
     * 相关处理委托给 {@code binding.entries.forEach}。
     */
    private static Map<String, String> metadataFailures(Binding binding) {
        Map<String, String> failures = new LinkedHashMap<>();
        binding.entries.forEach((identity, entry) -> {
            if (entry.lastFailure != null) failures.put(identity, entry.lastFailure);
        });
        return Collections.unmodifiableMap(failures);
    }

    /**
     * 相关处理委托给 {@code binding.entries.forEach}。
     */
    private static Map<String, List<String>> metadataFailureCauses(Binding binding) {
        Map<String, List<String>> causes = new LinkedHashMap<>();
        binding.entries.forEach((identity, entry) -> {
            if (!entry.failureCauses.isEmpty()) causes.put(identity, entry.failureCauses);
        });
        return Collections.unmodifiableMap(causes);
    }

    /**
     * 通过 {@code seen} 追加条目。
     *
     * Type names only: messages and stack traces may contain credentials or metadata payloads.
     *
     * @param failure 失败
     */
    static List<String> failureCauses(Throwable failure) {
        List<String> causes = new ArrayList<>();
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        while (failure != null && causes.size() < 8 && seen.add(failure)) {
            causes.add(failure.getClass().getName());
            failure = failure.getCause();
        }
        return Collections.unmodifiableList(causes);
    }

    /**
     * 保存服务注册与发现所需的目标、配置、{@code metadataContexts}。
     */
    private static final class Binding {
        /** 目标。 */
        final DiscoveryTarget target;

        /** 配置。 */
        final MetadataEntryConfig config;

        /** {@code metadataContexts}的索引，映射类型为 {@code Map<DiscoveryTarget, MetadataContext>}。 */
        final Map<DiscoveryTarget, MetadataContext> metadataContexts = new LinkedHashMap<>();

        /** {@code entries}的索引，映射类型为 {@code Map<String, Entry>}。 */
        final Map<String, Entry> entries = new LinkedHashMap<>();

        final Set<NotifyListener> owners = ConcurrentHashMap.newKeySet();
        XdsResourceGraph graph;
        volatile Snapshot snapshot;

        /** 末项错误。 */
        volatile String lastError;

        long metadataSuccesses;
        long metadataFailures;

        /** 实例集合。 */
        volatile List<ServiceInstance> instances = Collections.emptyList();

        /**
         * 构造时保存目标、配置。
         *
         * @param target 目标
         * @param config 配置
         */
        Binding(DiscoveryTarget target, MetadataEntryConfig config) {
            this.target = target;
            this.config = config;
        }
    }

    /**
     * 保存服务注册与发现所需的{@code graph}、{@code snapshot}。
     */
    private static final class MetadataContext {
        XdsResourceGraph graph;
        volatile Snapshot snapshot;
    }

    /**
     * 保存服务注册与发现所需的选项、端点、元数据端点。
     */
    private static final class Entry {
        /** 选项。 */
        final MetadataEntryOptions options;

        /** 端点。 */
        XdsEndpoint endpoint;

        /** 元数据端点。 */
        XdsEndpoint metadataEndpoint;

        /** 元数据。 */
        MetadataInfo metadata;

        /** 任务。 */
        Future<?> task;

        long expires;
        long nextAttempt;
        int failures;

        /** 末项失败。 */
        String lastFailure;

        List<String> failureCauses = Collections.emptyList();

        /**
         * 构造时保存端点、元数据端点、选项。
         *
         * @param endpoint 端点
         * @param metadataEndpoint 元数据端点
         * @param options 选项
         */
        Entry(XdsEndpoint endpoint, XdsEndpoint metadataEndpoint, MetadataEntryOptions options) {
            this.endpoint = endpoint;
            this.metadataEndpoint = metadataEndpoint;
            this.options = options;
        }
    }

    /**
     * 保存服务注册与发现所需的{@code discoveredEndpoints}、可用状态实例集合、{@code graphReady}。
     */
    public static final class TargetStatus {
        /** 保存 {@link #getDiscoveredEndpoints} 返回的值。 */
        private final int discoveredEndpoints;

        /** 可用状态实例集合。保存 {@link #getAvailableInstances} 返回的值。 */
        private final int availableInstances;

        /** 保存 {@link #isGraphReady} 返回的值。 */
        private final boolean graphReady;

        /** 末项错误。保存 {@link #getLastError} 返回的值。 */
        private final String lastError;

        /** 保存 {@link #getMetadataSuccesses} 返回的值。 */
        private final long metadataSuccesses;

        /** 保存 {@link #getMetadataFailures} 返回的值。 */
        private final long metadataFailures;

        /** {@code metadataFailureStatuses}的索引，映射类型为 {@code Map<String, String>}。 */
        private final Map<String, String> metadataFailureStatuses;

        /** {@code metadataFailureCauses}的索引，映射类型为 {@code Map<String, List<String>>}。 */
        private final Map<String, List<String>> metadataFailureCauses;

        /**
         * 构造时保存{@code discoveredEndpoints}、可用状态实例集合、{@code graphReady}。
         */
        TargetStatus(
                int discoveredEndpoints,
                int availableInstances,
                boolean graphReady,
                String lastError,
                long metadataSuccesses,
                long metadataFailures,
                Map<String, String> metadataFailureStatuses,
                Map<String, List<String>> metadataFailureCauses) {
            this.discoveredEndpoints = discoveredEndpoints;
            this.availableInstances = availableInstances;
            this.graphReady = graphReady;
            this.lastError = lastError;
            this.metadataSuccesses = metadataSuccesses;
            this.metadataFailures = metadataFailures;
            this.metadataFailureStatuses = metadataFailureStatuses;
            this.metadataFailureCauses = metadataFailureCauses;
        }

        /**
         * 返回字段 {@code metadataSuccesses}。
         */
        public long getMetadataSuccesses() {
            return metadataSuccesses;
        }

        /**
         * 返回字段 {@code metadataFailures}。
         */
        public long getMetadataFailures() {
            return metadataFailures;
        }

        /**
         * 返回字段 {@code metadataFailureStatuses}。
         */
        public Map<String, String> getMetadataFailureStatuses() {
            return metadataFailureStatuses;
        }

        /**
         * 返回字段 {@code metadataFailureCauses}。
         */
        public Map<String, List<String>> getMetadataFailureCauses() {
            return metadataFailureCauses;
        }

        /**
         * 返回字段 {@code discoveredEndpoints}。
         */
        public int getDiscoveredEndpoints() {
            return discoveredEndpoints;
        }

        /**
         * 读取可用状态实例集合。
         *
         * @return 可用状态实例集合
         */
        public int getAvailableInstances() {
            return availableInstances;
        }

        /**
         * 返回字段 {@code graphReady}。
         *
         * @return 条件是否成立
         */
        public boolean isGraphReady() {
            return graphReady;
        }

        /**
         * 读取末项错误。
         *
         * @return 末项错误
         */
        public String getLastError() {
            return lastError;
        }
    }
}
