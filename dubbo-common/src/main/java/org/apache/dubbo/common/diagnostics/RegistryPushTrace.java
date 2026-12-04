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
package org.apache.dubbo.common.diagnostics;

import org.apache.dubbo.common.URL;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 保存调用过程诊断所需的{@code recorder}、标识、来源。相关操作从 {@code start} 进入。
 *
 * Correlates the stages of one registry callback across its asynchronous dispatch boundaries.
 */
public final class RegistryPushTrace {
    private static final ThreadLocal<RegistryPushTrace> CURRENT = new ThreadLocal<>();

    /** 在 {@link #start} 中通过 {@code isEnabled} 访问的 {@code DiagnosticRecorder}。 */
    private final DiagnosticRecorder recorder;

    /** 标识。 */
    private final String id = DiagnosticRecorder.newId("push");

    /** 来源。 */
    private final String source;

    /** 已启动。 */
    private final long started = System.nanoTime();

    /**
     * 构造时保存{@code recorder}、来源。
     *
     * @param source 来源
     */
    private RegistryPushTrace(DiagnosticRecorder recorder, String source) {
        this.recorder = recorder;
        this.source = source;
    }

    /**
     * {@code !recorder.isEnabled()} 成立时返回 {@code null}。
     * 通过 {@code details} 记录键值映射。
     *
     * @param consumer 消费者
     * @param source 来源
     * @param count 数量
     */
    public static RegistryPushTrace start(URL consumer, String source, int count) {
        DiagnosticRecorder recorder = DiagnosticRecorder.get(consumer.getOrDefaultApplicationModel());
        if (!recorder.isEnabled()) {
            return null;
        }
        RegistryPushTrace trace = new RegistryPushTrace(recorder, source);
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("source", source);
        details.put("addressCount", count);
        trace.record("nacos.received", "pending", "", details);
        return trace;
    }

    /**
     * 结果取自 {@code CURRENT.get()}。
     */
    public static RegistryPushTrace current() {
        return CURRENT.get();
    }

    /**
     * 通过 {@code CURRENT} 移除相应条目。
     *
     * @param trace 跟踪
     */
    public static void run(RegistryPushTrace trace, Runnable operation) {
        RegistryPushTrace previous = CURRENT.get();
        if (trace == previous) {
            operation.run();
            return;
        }
        if (trace == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(trace);
        }
        try {
            operation.run();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    /**
     * 内部调用 {@link #current}。
     */
    public static void attach(Map<String, Object> details) {
        RegistryPushTrace trace = current();
        if (trace != null) {
            trace.addFields(details);
        }
    }

    /**
     * 其中添加字段集合的步骤交给 {@link #addFields}。
     *
     * @param fields 字段集合
     */
    public void record(String stage, String outcome, String reason, Map<String, ?> fields) {
        Map<String, Object> details = new LinkedHashMap<>(fields);
        addFields(details);
        recorder.record(id, "discovery", stage, outcome, reason, details);
    }

    /**
     * 添加字段集合。通过 {@code details} 记录键值映射。
     */
    private void addFields(Map<String, Object> details) {
        details.put("pushId", id);
        details.put("pushSource", source);
        details.put("pushElapsedMicros", TimeUnit.NANOSECONDS.toMicros(System.nanoTime() - started));
    }
}
