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
package org.apache.dubbo.rpc.diagnostics;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.diagnostics.DiagnosticMetric;
import org.apache.dubbo.common.diagnostics.DiagnosticRecorder;
import org.apache.dubbo.common.diagnostics.DiagnosticSpan;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

/**
 * RPC 调用中的 {@code RpcDiagnostics}。可从 {@code start} 查看具体处理。
 *
 * Local call/attempt evidence. Stores identifiers and scalar summaries, never arguments or results.
 */
public final class RpcDiagnostics {
    /** 字符串常量，取值为 {@code "dubbo-diagnostic-call-id"}。 */
    public static final String CALL_ID = "dubbo-diagnostic-call-id";

    /** 字符串常量，取值为 {@code "dubbo-diagnostic-attempt-id"}。 */
    public static final String ATTEMPT_ID = "dubbo-diagnostic-attempt-id";

    private static final String LOCAL_CODEC_ID = RpcDiagnostics.class.getName() + ".codec-id";
    private static final String LOCAL_CALL = RpcDiagnostics.class.getName() + ".call";
    private static final String LOCAL_ATTEMPT = RpcDiagnostics.class.getName() + ".attempt";

    private RpcDiagnostics() {}

    /**
     * {@code url == null || invocation == null} 成立时返回 {@code null}。
     * 内部调用 {@link #call}。
     *
     * Returns only a newly owned call; nested clusters reuse the existing call.
     *
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     */
    public static Call start(URL url, Invocation invocation, String side) {
        if (url == null || invocation == null) {
            return null;
        }
        Call previous = call(invocation);
        if (previous != null && previous.side.equals(side) && !previous.finished.get()) {
            return null;
        }
        return start(DiagnosticRecorder.get(url.getOrDefaultApplicationModel()), url.getServiceKey(), invocation, side);
    }

    /**
     * 本次调用描述为空时返回 {@code null}。内部调用 {@link #call}。
     *
     * @param service 服务
     * @param invocation 本次调用描述
     */
    public static Call start(DiagnosticRecorder recorder, String service, Invocation invocation, String side) {
        if (invocation == null) {
            return null;
        }
        Call previous = call(invocation);
        if (previous != null && previous.side.equals(side) && !previous.finished.get()) {
            return null;
        }
        if (!recorder.isEnabled()) {
            return null;
        }
        Object codecId = invocation.getAttributes().remove(LOCAL_CODEC_ID);
        Call call = new Call(
                codecId instanceof String ? safeId((String) codecId) : "",
                recorder,
                service,
                invocation.getMethodName(),
                side,
                safeId(invocation.getAttachment(CALL_ID)),
                safeId(invocation.getAttachment(ATTEMPT_ID)));
        invocation.put(LOCAL_CALL, call);
        Object trace = invocation.get("dubbo.diagnostic.trace-id");
        Object span = invocation.get("dubbo.diagnostic.span-id");
        if (trace instanceof String && span instanceof String) {
            correlate(invocation, (String) trace, (String) span);
        }
        if (side.equals("provider")) {
            Object queued = invocation.get(DiagnosticSpan.QUEUE_NANOS);
            Object received = invocation.get(DiagnosticSpan.RECEIVED_NANOS);
            if (queued instanceof Long) {
                call.stage("provider.queue", "success", "", fields("queueMillis", TimeUnit.NANOSECONDS.toMillis((Long)
                        queued)));
            } else if (received instanceof Long) {
                call.stage(
                        "provider.queue",
                        "success",
                        "",
                        fields(
                                "dispatchToInvocationMillis",
                                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - (Long) received),
                                "includesDecode",
                                true));
            }
        }
        if (side.equals("consumer")) {
            invocation.setAttachment(CALL_ID, call.id);
        }
        return call;
    }

    /**
     * 准备提供者。{@code !recorder.isEnabled()} 成立时返回 {@code null}。
     *
     * Detached identity for codecs and header filters before a provider invocation starts.
     *
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     */
    public static DiagnosticSpan prepareProvider(URL url, Invocation invocation) {
        DiagnosticRecorder recorder = DiagnosticRecorder.get(url.getOrDefaultApplicationModel());
        if (!recorder.isEnabled()) {
            return null;
        }
        String id = DiagnosticRecorder.newId("call");
        String service = bounded(url.getServiceKey());
        String method = bounded(invocation.getMethodName());
        String parentCall = safeId(invocation.getAttachment(CALL_ID));
        String parentAttempt = safeId(invocation.getAttachment(ATTEMPT_ID));
        invocation.put(LOCAL_CODEC_ID, id);
        return new DiagnosticSpan() {
            @Override
            public String getId() {
                return id;
            }

            @Override
            public void stage(String phase, String outcome, String reason, Map<String, ?> details) {
                if (outcome.equals("failure") || recorder.isDetailed(service, method)) {
                    Map<String, Object> evidence = fields(
                            "diagnosticId",
                            id,
                            "service",
                            service,
                            "method",
                            method,
                            "side",
                            "provider",
                            "parentCallId",
                            parentCall,
                            "parentAttemptId",
                            parentAttempt);
                    evidence.putAll(details);
                    recorder.record(id, "rpc", phase, outcome, reason, evidence);
                }
            }
        };
    }

    public static void streamOpened(DiagnosticSpan span) {
        Call call = span instanceof Attempt ? ((Attempt) span).call : span instanceof Call ? (Call) span : null;
        if (call != null) {
            call.deferredCompletion = true;
        }
    }

    /**
     * 通过 {@code call} 完成等待结果。
     *
     * @param span 跨度
     * @param error 错误
     */
    public static void streamCompleted(DiagnosticSpan span, Throwable error) {
        Call call = span instanceof Attempt ? ((Attempt) span).call : span instanceof Call ? (Call) span : null;
        if (call != null) {
            call.deferredCompletion = false;
            if (span instanceof Attempt) {
                ((Attempt) span).complete(error);
            }
            call.complete(error);
        }
    }

    /**
     * 返回路径中使用 {@code value instanceof Call ? (Call) value : null} 作为结果。
     *
     * @param invocation 本次调用描述
     */
    public static Call call(Invocation invocation) {
        Object value = invocation == null ? null : invocation.get(LOCAL_CALL);
        return value instanceof Call ? (Call) value : null;
    }

    /**
     * 内部调用 {@link #call}。
     *
     * @param invocation 本次调用描述
     * @param traceId 跟踪标识
     * @param spanId 跨度标识
     */
    public static void correlate(Invocation invocation, String traceId, String spanId) {
        if (traceId == null
                || !traceId.matches("[a-fA-F0-9]{16,32}")
                || spanId == null
                || !spanId.matches("[a-fA-F0-9]{16}")) {
            return;
        }
        invocation.put("dubbo.diagnostic.trace-id", traceId);
        invocation.put("dubbo.diagnostic.span-id", spanId);
        Call call = call(invocation);
        if (call != null) {
            call.traceId = traceId;
            call.spanId = spanId;
        }
    }

    /**
     * 相关处理委托给 {@code safe.accept}。
     *
     * @param result 结果
     */
    public static void whenComplete(Result result, BiConsumer<Result, Throwable> observer) {
        BiConsumer<Result, Throwable> safe = (response, error) -> {
            try {
                observer.accept(response, error);
            } catch (RuntimeException | LinkageError ignored) {
                /* Preserve the original RPC result. */
            }
        };
        if (result == null || result instanceof AppResponse) {
            safe.accept(result, null);
        } else {
            try {
                result.whenCompleteWithContext(safe);
            } catch (RuntimeException | LinkageError ignored) {
                /* Custom Result callback registration must not alter the result. */
            }
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code invocation.put(LOCAL_CALL, previous)}。
     *
     * @param invocation 本次调用描述
     * @param previous 上一个
     */
    public static void restore(Invocation invocation, Call previous) {
        invocation.put(LOCAL_CALL, previous);
    }

    /**
     * {@code call(invocation) == null} 成立时返回 {@code invocation}。
     * 内部调用 {@link #call}。
     *
     * Concurrent attempts share call identity but own mutable attachments and attributes.
     *
     * @param invocation 本次调用描述
     */
    public static Invocation copyForAttempt(Invocation invocation) {
        if (call(invocation) == null) {
            return invocation;
        }
        Map<Object, Object> attributes;
        synchronized (invocation.getAttributes()) {
            attributes = Collections.synchronizedMap(new LinkedHashMap<>(invocation.getAttributes()));
        }
        return new RpcInvocation(
                invocation.getTargetServiceUniqueName(),
                invocation.getServiceModel(),
                invocation.getMethodName(),
                invocation.getServiceName(),
                invocation.getProtocolServiceKey(),
                invocation.getParameterTypes(),
                invocation.getArguments(),
                invocation.copyObjectAttachments(),
                invocation.getInvoker(),
                attributes,
                invocation instanceof RpcInvocation ? ((RpcInvocation) invocation).getInvokeMode() : null);
    }

    /**
     * 内部调用 {@link #call}。
     *
     * @param invocation 本次调用描述
     */
    public static DiagnosticSpan span(Invocation invocation) {
        Call call = call(invocation);
        if (call != null && call.side.equals("provider")) {
            return call;
        }
        DiagnosticSpan attempt = attempt(invocation);
        return attempt == null ? call : attempt;
    }

    /**
     * 返回路径中使用 {@code value instanceof DiagnosticSpan ? (DiagnosticSpan) value : null} 作为结果。
     *
     * @param invocation 本次调用描述
     */
    public static DiagnosticSpan attempt(Invocation invocation) {
        Object value = invocation == null ? null : invocation.get(LOCAL_ATTEMPT);
        return value instanceof DiagnosticSpan ? (DiagnosticSpan) value : null;
    }

    /**
     * {@code url == null || invocation == null} 成立时返回 {@code null}。
     * 内部调用 {@link #call}。
     *
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     */
    public static Attempt beginAttempt(URL url, Invocation invocation) {
        if (url == null || invocation == null) {
            return null;
        }
        Call call = call(invocation);
        if (call == null) {
            return null;
        }
        Attempt attempt = new Attempt(call, call.attempts.incrementAndGet(), url.getAddress());
        invocation.put(LOCAL_ATTEMPT, attempt);
        invocation.setAttachment(ATTEMPT_ID, attempt.id);
        attempt.stage("attempt.start", "pending", "", fields("peer", attempt.peer, "attempt", attempt.index));
        return attempt;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code DiagnosticSpan.observe(span(invocation), stage, outcome, reason, details)}。
     *
     * @param invocation 本次调用描述
     */
    public static void stage(
            Invocation invocation, String stage, String outcome, String reason, Map<String, ?> details) {
        DiagnosticSpan.observe(span(invocation), stage, outcome, reason, details);
    }

    /**
     * 内部调用 {@link #call}。
     */
    public static void route(
            Invocation invocation, String router, int input, int output, boolean force, boolean runtime) {
        Call call = call(invocation);
        if (call != null) {
            call.route(router, input, output, force, runtime);
        }
    }

    /**
     * 内部调用 {@link #fields}。
     */
    public static void codec(
            URL url, Invocation invocation, long requestId, String phase, Throwable error, int serializationId) {
        String service = invocation == null ? "" : invocation.getTargetServiceUniqueName();
        if (service == null || service.isEmpty()) {
            service = invocation == null ? "" : invocation.getAttachment("path", "");
        }
        if (service == null || service.isEmpty()) {
            service = url.getServiceKey();
        }
        if (service == null) {
            service = "";
        }
        DiagnosticSpan span = invocation == null ? null : invocation.getDiagnosticSpan();
        Map<String, Object> details = fields(
                "requestId",
                requestId,
                "serializationId",
                serializationId,
                "service",
                service,
                "method",
                invocation == null ? "" : invocation.getMethodName(),
                "exceptionType",
                error == null ? "" : error.getClass().getName(),
                "peer",
                url.getAddress());
        if (span != null) {
            DiagnosticSpan.observe(
                    span, phase, error == null ? "success" : "failure", error == null ? "" : "SERIALIZATION", details);
        } else {
            DiagnosticRecorder recorder = DiagnosticRecorder.get(url.getOrDefaultApplicationModel());
            if (error != null || recorder.isDetailed(service, invocation == null ? "" : invocation.getMethodName())) {
                details.put("parentCallId", invocation == null ? "" : safeId(invocation.getAttachment(CALL_ID)));
                recorder.record(
                        "codec-" + requestId,
                        "rpc",
                        phase,
                        error == null ? "success" : "failure",
                        error == null ? "" : "SERIALIZATION",
                        details);
            }
        }
    }

    /**
     * {@code values.length == 0} 成立时返回 {@code Collections.emptyMap()}。
     * 通过 {@code result} 记录键值映射。
     *
     * @param values 多个值
     */
    public static Map<String, Object> fields(Object... values) {
        if (values.length == 0) {
            return Collections.emptyMap();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        for (int index = 0; index + 1 < values.length; index += 2) {
            result.put((String) values[index], values[index + 1]);
        }
        return result;
    }

    /**
     * 错误为空时返回 {@code ""}。内部调用 {@link #unwrap}。
     *
     * @param throwable 异常对象
     */
    public static String reason(Throwable throwable) {
        Throwable error = unwrap(throwable);
        if (error == null) {
            return "";
        }
        if (error instanceof CancellationException) {
            return "CANCELLED";
        }
        if (error instanceof TimeoutException) {
            return "TIMEOUT";
        }
        if (error instanceof RpcException) {
            RpcException rpc = (RpcException) error;
            if (rpc.isTimeout() || rpc.getCode() == RpcException.TIMEOUT_TERMINATE) {
                return "TIMEOUT";
            }
            if (rpc.isSerialization()) {
                return "SERIALIZATION";
            }
            if (rpc.isNetwork()) {
                return "NETWORK";
            }
            if (rpc.isBiz()) {
                return "BUSINESS";
            }
            if (rpc.getCode() == RpcException.NO_INVOKER_AVAILABLE_AFTER_FILTER) {
                return "NO_ADDRESS";
            }
            if (rpc.getCode() == RpcException.FORBIDDEN_EXCEPTION) {
                return "FORBIDDEN";
            }
        }
        String name = error.getClass().getSimpleName();
        if (name.equals("TimeoutException")) {
            return "TIMEOUT";
        }
        if (name.equals("SerializationException")) {
            return "SERIALIZATION";
        }
        if (name.equals("RejectedExecutionException")) {
            return "EXECUTOR_REJECTED";
        }
        return "RPC_ERROR";
    }

    /**
     * 相关处理委托给 {@code error.getCause}。
     *
     * @param error 错误
     */
    private static Throwable unwrap(Throwable error) {
        for (int index = 0;
                index < 8
                        && (error instanceof CompletionException || error instanceof ExecutionException)
                        && error.getCause() != null;
                index++) {
            error = error.getCause();
        }
        return error;
    }

    /**
     * 值为空时返回 {@code ""}。相关处理委托给 {@code value.length}。
     *
     * @param value 值
     */
    private static String bounded(String value) {
        if (value == null) {
            return "";
        }
        return value.length() <= 1024 ? value : value.substring(0, 1024);
    }

    /**
     * 相关处理委托给 {@code value.matches}。
     *
     * @param value 值
     */
    private static String safeId(String value) {
        return value != null && value.matches("[a-zA-Z0-9_.:-]{1,96}") ? value : "";
    }

    /**
     * RPC 调用中的 {@code Call}。
     * 承接 {@link org.apache.dubbo.common.diagnostics.DiagnosticSpan} 的约定。
     * 主要处理入口为 {@code route}。
     */
    public static final class Call implements DiagnosticSpan {
        /** 在 {@link #detailed} 中通过 {@code isDetailed} 访问的 {@code DiagnosticRecorder}。 */
        private final DiagnosticRecorder recorder;

        /** 标识。保存 {@link #getId} 返回的值。 */
        private final String id;

        /** 服务。 */
        private final String service;

        /** 方法。 */
        private final String method;

        /** 在 {@link #complete} 中通过 {@code equals} 访问的 {@code String}。 */
        private final String side;

        private final String parentCall;
        private final String parentAttempt;

        /** 已启动。 */
        private final long started = System.nanoTime();

        /** 由 {@link #complete} 查询的{@code AtomicInteger}。 */
        private final AtomicInteger attempts = new AtomicInteger();

        /** 由 {@link #complete} 原子更新的{@code AtomicBoolean}。 */
        private final AtomicBoolean finished = new AtomicBoolean();

        /** 由 {@link #stage} 更新的状态。 */
        private volatile String lastStage = "call.start";

        /** 由 {@link #directory} 更新的状态。 */
        private volatile String firstZero = "";

        /** 调用目录标识。由 {@link #directory} 更新的状态。 */
        private volatile String directoryId = "";

        /** 地址版本。由 {@link #directory} 更新的状态。 */
        private volatile long addressVersion;

        private volatile boolean failedAttempt;
        private volatile boolean deferredCompletion;
        private volatile String lastPeer = "";
        private volatile String lastAttemptId = "";

        /** 请求标识。 */
        private volatile Object requestId;

        /** 超时毫秒数。 */
        private volatile Object timeoutMillis;

        /** 跟踪标识。 */
        private volatile String traceId = "";

        /** 跨度标识。 */
        private volatile String spanId = "";

        /** 发现模式。 */
        private volatile String discoveryMode = "";

        /** 在 {@link #complete} 中通过 {@code isEmpty} 访问的 {@code String}。 */
        private volatile String failureReason = "";

        private volatile String failureStage = "";

        /**
         * 构造时保存{@code recorder}、{@code side}、{@code parentCall}。
         */
        private Call(
                String preparedId,
                DiagnosticRecorder recorder,
                String service,
                String method,
                String side,
                String parentCall,
                String parentAttempt) {
            this.id = preparedId.isEmpty() ? DiagnosticRecorder.newId("call") : preparedId;
            this.recorder = recorder;
            this.service = bounded(service);
            this.method = bounded(method);
            this.side = side;
            this.parentCall = parentCall;
            this.parentAttempt = parentAttempt;
            stage("call.start", "pending", "", fields());
        }

        /**
         * 读取标识。
         *
         * @see org.apache.dubbo.common.diagnostics.DiagnosticSpan#getId
         */
        @Override
        public String getId() {
            return id;
        }

        /**
         * 检查当前状态。判定条件为 {@code recorder.isDetailed(service, method)}。
         *
         * @return 条件是否成立
         */
        private boolean detailed() {
            return recorder.isDetailed(service, method);
        }

        private Map<String, Object> identity() {
            return fields(
                    "diagnosticId",
                    id,
                    "service",
                    service,
                    "method",
                    method,
                    "side",
                    side,
                    "parentCallId",
                    parentCall,
                    "parentAttemptId",
                    parentAttempt,
                    "traceId",
                    traceId,
                    "spanId",
                    spanId);
        }

        /**
         * 内部调用 {@link #observeFailure}。
         *
         * @see org.apache.dubbo.common.diagnostics.DiagnosticSpan#stage
         */
        @Override
        public void stage(String stage, String outcome, String reason, Map<String, ?> details) {
            lastStage = stage;
            Object mode = details.get("discoveryMode");
            if (mode instanceof String) {
                discoveryMode = bounded((String) mode);
            }
            observeFailure(stage, outcome, reason);
            if (detailed() || outcome.equals("failure")) {
                Map<String, Object> evidence = identity();
                evidence.putAll(details);
                recorder.record(id, "rpc", stage, outcome, reason, evidence);
            }
        }

        private void observeFailure(String stage, String outcome, String reason) {
            if (outcome.equals("failure") && !reason.isEmpty() && !reason.equals("RPC_ERROR")) {
                failureReason = reason;
                failureStage = stage;
            }
        }

        /**
         * 内部调用 {@link #stage}。
         *
         * @param id 标识
         * @param version 版本
         * @param total 总数
         * @param available 可用状态
         */
        public void directory(String id, long version, int total, int available) {
            directoryId = id;
            addressVersion = version;
            firstZero = total == 0 ? "directory" : available == 0 ? "connectivity" : "";
            stage(
                    "directory.list",
                    available == 0 ? "failure" : "success",
                    available == 0 ? "NO_ADDRESS" : "",
                    fields("directoryId", id, "addressVersion", version, "total", total, "available", available));
        }

        /**
         * 内部调用 {@link #stage}。
         *
         * @param router 路由器
         * @param input 输入
         * @param output 输出
         * @param runtime 运行时
         */
        private void route(String router, int input, int output, boolean force, boolean runtime) {
            if (input != 0 && output == 0 && firstZero.isEmpty()) {
                firstZero = router;
            }
            stage(
                    "route",
                    output == 0 ? "failure" : "success",
                    output == 0 ? "ROUTED_TO_ZERO" : "",
                    fields("router", router, "input", input, "output", output, "force", force, "runtime", runtime));
        }

        public String routeSummary() {
            return "diagnosticId=" + id + ", firstZero=" + firstZero + ", directoryId=" + directoryId
                    + ", addressVersion=" + addressVersion;
        }

        /**
         * {@code deferredCompletion && error == null} 成立时直接结束处理。
         * 内部调用 {@link #detailed}。
         *
         * @param error 错误
         */
        public void complete(Throwable error) {
            if (deferredCompletion && error == null) {
                return;
            }
            if (!finished.compareAndSet(false, true)) {
                return;
            }
            recorder.count(
                    side.equals("provider")
                            ? error == null
                                    ? DiagnosticMetric.PROVIDER_CALL_SUCCESS
                                    : DiagnosticMetric.PROVIDER_CALL_FAILURE
                            : error == null
                                    ? DiagnosticMetric.CONSUMER_CALL_SUCCESS
                                    : DiagnosticMetric.CONSUMER_CALL_FAILURE);
            String completionReason = reason(error);
            if (completionReason.equals("RPC_ERROR") && !failureReason.isEmpty()) {
                completionReason = failureReason;
            }
            switch (completionReason) {
                case "TIMEOUT":
                    recorder.count(DiagnosticMetric.CALL_TIMEOUT);
                    break;
                case "NO_ADDRESS":
                    recorder.count(DiagnosticMetric.CALL_NO_ADDRESS);
                    break;
                case "SERIALIZATION":
                    recorder.count(DiagnosticMetric.CALL_SERIALIZATION);
                    break;
                case "NETWORK":
                    recorder.count(DiagnosticMetric.CALL_NETWORK);
                    break;
                case "CANCELLED":
                    recorder.count(DiagnosticMetric.CALL_CANCELLED);
                    break;
                default:
                    break;
            }
            long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
            if (error != null || failedAttempt || detailed()) {
                Map<String, Object> evidence = identity();
                evidence.putAll(fields(
                        "attempts",
                        attempts.get(),
                        "durationMillis",
                        elapsed,
                        "lastStage",
                        lastStage,
                        "failureStage",
                        failureStage,
                        "firstZero",
                        firstZero,
                        "directoryId",
                        directoryId,
                        "addressVersion",
                        addressVersion,
                        "discoveryMode",
                        discoveryMode,
                        "peer",
                        lastPeer,
                        "attemptId",
                        lastAttemptId,
                        "requestId",
                        requestId,
                        "timeoutMillis",
                        timeoutMillis,
                        "exceptionType",
                        error == null ? "" : unwrap(error).getClass().getName(),
                        "recoveredAfterRetry",
                        error == null && failedAttempt,
                        "completionScope",
                        side.equals("provider") ? "invocation" : "response"));
                recorder.record(
                        id, "rpc", "call.complete", error == null ? "success" : "failure", completionReason, evidence);
                if ("TIMEOUT".equals(completionReason) && "consumer".equals(side)) {
                    recorder.archiveTimeout(id, service);
                }
            }
        }
    }

    /**
     * RPC 调用中的 {@code Attempt}。
     * 承接 {@link org.apache.dubbo.common.diagnostics.DiagnosticSpan} 的约定。
     *
     * One physical invocation, independent of the logical call and other retry attempts.
     */
    public static final class Attempt implements DiagnosticSpan {
        /** 在 {@link #stage} 中通过 {@code observeFailure} 访问的 {@code Call}。 */
        private final Call call;

        /** 标识。保存 {@link #getId} 返回的值。 */
        private final String id = DiagnosticRecorder.newId("attempt");

        /** 下标。 */
        private final int index;

        private final String peer;

        /** 已启动。 */
        private final long started = System.nanoTime();

        /** 由 {@link #complete} 原子更新的{@code AtomicBoolean}。 */
        private final AtomicBoolean finished = new AtomicBoolean();

        /** 由 {@link #stage} 更新的状态。 */
        private volatile String lastStage = "attempt.start";

        /**
         * 构造时保存{@code call}、下标、{@code peer}。
         *
         * @param index 下标
         */
        private Attempt(Call call, int index, String peer) {
            this.call = call;
            this.index = index;
            this.peer = peer;
            call.failureReason = "";
            call.failureStage = "";
            call.lastPeer = peer;
            call.lastAttemptId = id;
        }

        /**
         * 读取标识。
         *
         * @see org.apache.dubbo.common.diagnostics.DiagnosticSpan#getId
         */
        @Override
        public String getId() {
            return id;
        }

        /**
         * 相关处理委托给 {@code evidence.putAll}。
         *
         * @see org.apache.dubbo.common.diagnostics.DiagnosticSpan#stage
         */
        @Override
        public void stage(String stage, String outcome, String reason, Map<String, ?> details) {
            lastStage = stage;
            call.lastStage = stage;
            call.observeFailure(stage, outcome, reason);
            Object request = details.get("requestId");
            if (request instanceof Long) {
                call.requestId = request;
            }
            Object timeout = details.get("timeoutMillis");
            if (timeout instanceof Integer) {
                call.timeoutMillis = timeout;
            }
            if (call.detailed() || outcome.equals("failure")) {
                Map<String, Object> evidence = call.identity();
                evidence.putAll(fields("callId", call.id, "attemptId", id, "attempt", index, "peer", peer));
                evidence.putAll(details);
                call.recorder.record(id, "rpc", stage, outcome, reason, evidence);
            }
        }

        /**
         * {@code call.deferredCompletion && error == null} 成立时直接结束处理。
         * 内部调用 {@link #stage}。
         *
         * @param error 错误
         */
        public void complete(Throwable error) {
            if (call.deferredCompletion && error == null) {
                return;
            }
            if (!finished.compareAndSet(false, true)) {
                return;
            }
            if (error != null) {
                call.failedAttempt = true;
                call.recorder.count(DiagnosticMetric.ATTEMPT_FAILURE);
            }
            stage(
                    "attempt.complete",
                    error == null ? "success" : "failure",
                    reason(error),
                    fields(
                            "durationMillis",
                            TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started),
                            "lastStage",
                            lastStage,
                            "exceptionType",
                            error == null ? "" : unwrap(error).getClass().getName()));
        }
    }
}
