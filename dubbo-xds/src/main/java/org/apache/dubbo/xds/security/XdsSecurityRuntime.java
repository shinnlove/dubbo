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
package org.apache.dubbo.xds.security;

import org.apache.dubbo.xds.bootstrap.Bootstrapper;
import org.apache.dubbo.xds.bootstrap.Bootstrapper.BootstrapInfo;
import org.apache.dubbo.xds.bootstrap.Bootstrapper.CertificateProviderInfo;
import org.apache.dubbo.xds.client.XdsClient;
import org.apache.dubbo.xds.client.XdsResourceType;
import org.apache.dubbo.xds.traffic.XdsFaultFilters;
import org.apache.dubbo.xds.traffic.XdsLoadStats;
import org.apache.dubbo.xds.traffic.XdsRouteTable;
import org.apache.dubbo.xds.traffic.XdsTimeouts;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import io.grpc.xds.shaded.io.envoyproxy.envoy.extensions.filters.network.http_connection_manager.v3.HttpConnectionManager;

/**
 * 保存xDS 配置与流量管理所需的{@code loadStats}、启动、{@code providers}。
 *
 * Agent-owned certificate providers and policy validators are shared with the ADS runtime.
 */
public final class XdsSecurityRuntime implements AutoCloseable {
    /** 保存 {@link #getLoadStats} 返回的值。 */
    private final XdsLoadStats loadStats;

    /** 启动。保存 {@link #getBootstrap} 返回的值。 */
    private final BootstrapInfo bootstrap;

    /** {@code providers}的索引，映射类型为 {@code Map<String, CertificateSlot>}。 */
    private final Map<String, CertificateSlot> providers = new ConcurrentHashMap<>();

    /** 监听器集合。 */
    private final CopyOnWriteArrayList<Runnable> listeners = new CopyOnWriteArrayList<>();

    /** 由 {@link #getEpoch} 查询的{@code AtomicLong}。 */
    private final AtomicLong epoch = new AtomicLong();

    /** 关闭标志。 */
    private final AtomicBoolean closed = new AtomicBoolean();

    /** 监控器。 */
    private final ScheduledExecutorService monitor = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "dubbo-xds-certificates");
        thread.setDaemon(true);
        return thread;
    });

    /**
     * 构造时保存启动。
     *
     * @param bootstrap 启动
     * @param client 客户端
     */
    public XdsSecurityRuntime(BootstrapInfo bootstrap, XdsClient client) {
        this.bootstrap = bootstrap;
        loadStats = client.getLoadStats();
        client.addValidator(XdsResourceType.CDS, cluster -> {
            TlsPolicy.client(cluster, bootstrap);
        });
        client.addValidator(XdsResourceType.RDS, XdsRouteTable::new);
        client.addValidator(XdsResourceType.LDS, listener -> {
            if (!listener.hasApiListener()) {
                InboundPolicy.parse(listener, bootstrap);
            } else {
                try {
                    HttpConnectionManager hcm =
                            listener.getApiListener().getApiListener().unpack(HttpConnectionManager.class);
                    XdsTimeouts.listener(hcm);
                    new XdsFaultFilters(hcm);
                    if (hcm.hasRouteConfig()) {
                        new XdsRouteTable(hcm.getRouteConfig());
                    }
                } catch (IOException error) {
                    throw new IllegalArgumentException("Invalid outbound route listener", error);
                }
            }
        });
        // File access is lazy: subscribing to xDS alone does not read private keys.
        monitor.scheduleWithFixedDelay(this::poll, 100, 100, TimeUnit.MILLISECONDS);
    }

    /**
     * 返回字段 {@code loadStats}。
     */
    public XdsLoadStats getLoadStats() {
        return loadStats;
    }

    /**
     * 读取启动。
     *
     * @return 启动
     */
    public BootstrapInfo getBootstrap() {
        return bootstrap;
    }

    /**
     * 结果取自 {@code epoch.get()}。
     */
    public long getEpoch() {
        return epoch.get();
    }

    /**
     * {@code closed.get()} 成立时返回 {@code Collections.emptyMap()}。
     * 相关处理委托给 {@code bootstrap.getCertificateProviders}。
     *
     * Configured provider states without initializing providers or reading agent-owned files.
     */
    public Map<String, CertificateFiles.Status> inspectCertificateProviders() {
        if (closed.get()) return Collections.emptyMap();
        Map<String, CertificateFiles.Status> statuses = new LinkedHashMap<>();
        bootstrap.getCertificateProviders().forEach((name, ignored) -> {
            CertificateSlot slot = providers.get(name);
            statuses.put(name, slot == null ? CertificateFiles.Status.notLoaded() : slot.files.inspect());
        });
        return Collections.unmodifiableMap(statuses);
    }

    /**
     * {@code closed.get()} 成立时抛出 {@code IllegalStateException}。
     * 通过 {@code listeners} 追加条目。
     *
     * @param listener 监听器
     */
    public AutoCloseable watchCertificates(Runnable listener) {
        if (closed.get()) {
            throw new IllegalStateException("Security runtime is closed");
        }
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    /**
     * {@code closed.get()} 成立时抛出 {@code IllegalStateException}。
     * 内部调用 {@link #provider}。
     */
    public NativeCertificate certificate(TlsPolicy policy) {
        if (closed.get()) {
            throw new IllegalStateException("Security runtime is closed");
        }
        if (!policy.isTls()) {
            return NativeCertificate.plaintext();
        }
        CertificateSlot identity = provider(policy.getIdentityProvider());
        CertificateSlot roots = provider(policy.getRootProvider());
        CertificateFiles.Material identityMaterial = identity.files.current();
        return new NativeCertificate(
                policy, identityMaterial, roots == identity ? identityMaterial : roots.files.current());
    }

    /**
     * 相关处理委托给 {@code providers.computeIfAbsent}。
     *
     * @param name 名称
     */
    private CertificateSlot provider(String name) {
        return providers.computeIfAbsent(name, key -> {
            CertificateProviderInfo info = bootstrap.getCertificateProviders().get(key);
            if (info == null) {
                throw new IllegalArgumentException("Unknown certificate provider");
            }
            CertificateFiles files = new CertificateFiles(info);
            files.refresh();
            long interval = info.getConfig().containsFields("refresh_interval")
                    ? Bootstrapper.parseDuration(info.getConfig()
                                    .getFieldsOrThrow("refresh_interval")
                                    .getStringValue())
                            .toMillis()
                    : 600_000L;
            return new CertificateSlot(files, Math.max(100L, interval));
        });
    }

    /**
     * {@code closed.get()} 成立时直接结束处理。相关处理委托给 {@code slot.files.refresh}。
     */
    private void poll() {
        if (closed.get()) {
            return;
        }
        long now = System.nanoTime();
        boolean changed = false;
        for (CertificateSlot slot : providers.values()) {
            if (now >= slot.nextPoll) {
                changed |= slot.files.refresh();
                slot.nextPoll = now + TimeUnit.MILLISECONDS.toNanos(slot.nextInterval());
            }
        }
        if (changed) {
            epoch.incrementAndGet();
            for (Runnable listener : listeners) {
                try {
                    listener.run();
                } catch (RuntimeException ignored) {
                    /* One owner cannot stop rotation for other owners. */
                }
            }
        }
    }

    /**
     * 执行期间清空 {@code listeners}。
     */
    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            monitor.shutdownNow();
            listeners.clear();
            providers.clear();
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的{@code files}、间隔毫秒、{@code nextPoll}。
     */
    private static final class CertificateSlot {
        /** 在 {@link #nextInterval} 中通过 {@code getLastError} 访问的 {@code CertificateFiles}。 */
        final CertificateFiles files;

        /** 间隔毫秒。 */
        final long intervalMillis;

        volatile long nextPoll;

        /**
         * 构造时保存{@code files}、间隔毫秒。
         *
         * @param intervalMillis 间隔毫秒
         */
        CertificateSlot(CertificateFiles files, long intervalMillis) {
            this.files = files;
            this.intervalMillis = intervalMillis;
            nextPoll = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(nextInterval());
        }

        /**
         * 结果取自 {@code files.getLastError() == null ? intervalMillis : Math.min(intervalMillis, 1000L)}。
         */
        long nextInterval() {
            // An agent may not have written its first files yet, or may be between two file updates.
            return files.getLastError() == null ? intervalMillis : Math.min(intervalMillis, 1000L);
        }
    }
}
