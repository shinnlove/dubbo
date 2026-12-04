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
package org.apache.dubbo.rpc.cluster.directory;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.diagnostics.DiagnosticMetric;
import org.apache.dubbo.common.diagnostics.DiagnosticRecorder;
import org.apache.dubbo.common.diagnostics.RegistryPushTrace;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 保存调用目录所需的{@code recorder}、标识、服务。相关操作从 {@code converted} 进入。
 *
 * Separate receive and apply evidence; a rejected update must not replace the applied state.
 */
public final class DirectoryDiagnostics {
    /** 在 {@code received} 中通过 {@code count} 访问的 {@code DiagnosticRecorder}。 */
    private final DiagnosticRecorder recorder;

    /** 标识。保存 {@link #getId} 返回的值。 */
    private final String id = DiagnosticRecorder.newId("directory");

    /** 服务。 */
    private final String service;

    /** 注册中心。 */
    private final String registry;

    /** 由 {@link #getReceivedVersion} 查询的{@code AtomicLong}。 */
    private final AtomicLong receivedVersion = new AtomicLong();

    /** 由 {@link #applied} 更新，{@link #getAppliedVersion} 读取。 */
    private volatile long appliedVersion;

    /** 由 {@code received} 更新的状态。 */
    private volatile boolean applyEligible = true;

    /** {@code receivedSummary}的索引，映射类型为 {@code Map<String, ?>}。 */
    private volatile Map<String, ?> receivedSummary = Collections.emptyMap();

    /** {@code appliedSummary}的索引，映射类型为 {@code Map<String, ?>}。 */
    private volatile Map<String, ?> appliedSummary = Collections.emptyMap();

    /** 由 {@code received} 更新的状态。 */
    private volatile int receivedCount;

    /** 发现类型。由 {@code received} 更新的状态。 */
    private volatile String discoveryType = "";

    /**
     * 使用注册中心、消费者 创建 {@code DirectoryDiagnostics}。
     *
     * @param registry 注册中心
     * @param consumer 消费者
     */
    public DirectoryDiagnostics(URL registry, URL consumer) {
        recorder = DiagnosticRecorder.get(registry.getOrDefaultApplicationModel());
        service = consumer.getServiceKey();
        this.registry = registry.getProtocol() + "://" + registry.getAddress();
    }

    /**
     * 读取标识。
     *
     * @return 标识
     */
    public String getId() {
        return id;
    }

    /**
     * 结果取自 {@code receivedVersion.get()}。
     */
    public long getReceivedVersion() {
        return receivedVersion.get();
    }

    /**
     * 返回字段 {@code appliedVersion}。
     */
    public long getAppliedVersion() {
        return appliedVersion;
    }

    /**
     * 返回路径中使用 {@code applyEligible ? receivedVersion.get() : appliedVersion} 作为结果。
     */
    public long getCandidateVersion() {
        return applyEligible ? receivedVersion.get() : appliedVersion;
    }

    /**
     * 内部调用 {@link #append}。
     *
     * @param addresses 地址集合
     * @param type 类型
     */
    public long received(List<URL> addresses, String type) {
        Map<String, Object> summary = new LinkedHashMap<>();
        StringBuilder sample = new StringBuilder();
        StringBuilder applications = new StringBuilder();
        StringBuilder revisions = new StringBuilder();
        for (int index = 0; index < Math.min(16, addresses.size()); index++) {
            URL address = addresses.get(index);
            append(sample, address.getProtocol() + "://" + address.getAddress());
            append(applications, address.getRemoteApplication());
            append(revisions, address.getParameter("dubbo.metadata.revision"));
        }
        summary.put("addressSample", sample.toString());
        summary.put("providerApplicationSample", applications.toString());
        summary.put("revisionSample", revisions.toString());
        summary.put("addressSampleTruncated", addresses.size() > 16);
        summary.put(
                "explicitEmpty",
                addresses.size() == 1 && "empty".equals(addresses.get(0).getProtocol()));
        RegistryPushTrace.attach(summary);
        return received(addresses.size(), type, summary);
    }

    /**
     * {@code value == null || value.isEmpty() || target.length() >= 1024} 成立时直接结束处理。
     * 相关处理委托给 {@code target.length}。
     *
     * @param target 目标
     * @param value 值
     */
    private static void append(StringBuilder target, String value) {
        if (value == null || value.isEmpty() || target.length() >= 1024) {
            return;
        }
        if (target.length() > 0) {
            target.append(',');
        }
        target.append(value, 0, Math.min(value.length(), 1024 - target.length()));
    }

    /**
     * 结果取自 {@code received(count, type, Collections.emptyMap())}。
     *
     * @param count 数量
     * @param type 类型
     */
    public long received(int count, String type) {
        return received(count, type, Collections.emptyMap());
    }

    /**
     * 内部调用 {@link #identity}。
     *
     * @param count 数量
     * @param type 类型
     */
    private long received(int count, String type, Map<String, ?> summary) {
        recorder.count(DiagnosticMetric.DISCOVERY_RECEIVED);
        long version = receivedVersion.incrementAndGet();
        applyEligible = true;
        receivedCount = count;
        discoveryType = type;
        receivedSummary = Collections.unmodifiableMap(new LinkedHashMap<>(summary));
        Map<String, Object> details = identity();
        details.putAll(RpcDiagnostics.fields("receivedVersion", version, "addressCount", count, "discoveryType", type));
        details.putAll(summary);
        recorder.updateState(id + ":received", "discovery", "received", "pending", "", details);
        recorder.record(id, "discovery", "received", "pending", "", details);
        return version;
    }

    /**
     * 内部调用 {@link #identity}。
     *
     * @param count 数量
     */
    public void rejected(String reason, int count) {
        boolean alreadyApplied = appliedVersion > 0 && appliedVersion == receivedVersion.get();
        if (!alreadyApplied) {
            recorder.count(DiagnosticMetric.DISCOVERY_REJECTED);
        }
        applyEligible = false;
        Map<String, Object> details = identity();
        details.putAll(RpcDiagnostics.fields(
                "receivedVersion", receivedVersion.get(), "appliedVersion", appliedVersion, "addressCount", count));
        details.putAll(receivedSummary);
        recorder.updateState(
                id + ":received",
                "discovery",
                "received",
                alreadyApplied ? "accepted-with-warning" : "rejected",
                reason,
                details);
        recorder.record(id, "discovery", "apply", alreadyApplied ? "warning" : "rejected", reason, details);
    }

    /**
     * 内部调用 {@link #identity}。
     *
     * @param addresses 地址集合
     * @param invokers 候选调用器集合
     * @param started 已启动
     */
    public void converted(int addresses, int invokers, long started) {
        RegistryPushTrace trace = RegistryPushTrace.current();
        if (trace != null) {
            Map<String, Object> details = identity();
            details.putAll(RpcDiagnostics.fields(
                    "addresses", addresses,
                    "invokers", invokers,
                    "durationMicros", TimeUnit.NANOSECONDS.toMicros(System.nanoTime() - started)));
            trace.record(
                    "invoker.convert",
                    invokers == 0 ? "rejected" : "success",
                    invokers == 0 ? "NO_INVOKER_CREATED" : "",
                    details);
        }
    }

    /**
     * 内部调用 {@link #identity}。
     */
    public void applied(long version, int all, int valid, int disabled, int reconnect, String reason) {
        if (applyEligible && version > appliedVersion) {
            recorder.count(DiagnosticMetric.DISCOVERY_APPLIED);
        }
        if (applyEligible && version > appliedVersion) {
            appliedSummary = receivedSummary;
        }
        appliedVersion = version;
        if (version == receivedVersion.get() && applyEligible) {
            Map<String, Object> details = identity();
            details.putAll(RpcDiagnostics.fields(
                    "receivedVersion", version, "addressCount", receivedCount, "discoveryType", discoveryType));
            details.putAll(receivedSummary);
            recorder.updateState(id + ":received", "discovery", "received", "accepted", "", details);
        }
        counts(all, valid, disabled, reconnect, reason);
    }

    /**
     * 内部调用 {@link #identity}。
     *
     * @param valid 有效
     * @param disabled 已禁用
     * @param reconnect 重连
     */
    public void counts(int all, int valid, int disabled, int reconnect, String reason) {
        Map<String, Object> details = identity();
        details.putAll(RpcDiagnostics.fields(
                "receivedVersion",
                receivedVersion.get(),
                "appliedVersion",
                appliedVersion,
                "all",
                all,
                "valid",
                valid,
                "disabled",
                disabled,
                "reconnect",
                reconnect));
        details.putAll(appliedSummary);
        recorder.updateState(id + ":applied", "discovery", "applied", "success", reason, details);
        recorder.record(id, "discovery", "directory.change", "success", reason, details);
    }

    private Map<String, Object> identity() {
        return RpcDiagnostics.fields("diagnosticId", id, "directoryId", id, "service", service, "registry", registry);
    }

    /**
     * 内部调用 {@link #identity}。
     */
    public void destroy() {
        recorder.record(id, "discovery", "destroy", "success", "", identity());
        recorder.removeState(id + ":received");
        recorder.removeState(id + ":applied");
    }
}
