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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 保存调用过程诊断所需的{@code sequence}、时间戳、{@code monotonicTime}。
 *
 * An immutable, bounded description of a runtime state or event. Never retains framework objects.
 */
public final class DiagnosticRecord {
    /** 保存 {@link #getSequence} 返回的值。 */
    private final long sequence;

    /** 时间戳。 */
    private final long timestamp;

    /** 保存 {@link #getMonotonicTime} 返回的值。 */
    private final long monotonicTime;

    /** 对象标识。保存 {@link #getObjectId} 返回的值。 */
    private final String objectId;

    /** 在 构造函数 中通过 {@code length} 访问的 {@code String}。 */
    private final String category;

    /** 在 构造函数 中通过 {@code length} 访问的 {@code String}。 */
    private final String stage;

    /** 在 构造函数 中通过 {@code length} 访问的 {@code String}。 */
    private final String outcome;

    /** 在 构造函数 中通过 {@code length} 访问的 {@code String}。 */
    private final String reason;

    /** {@code details}的索引，映射类型为 {@code Map<String, String>}。 */
    private final Map<String, String> details;

    /** 保存 {@link #getEstimatedBytes} 返回的值。 */
    private final int estimatedBytes;

    /**
     * 构造时保存{@code sequence}、时间戳、{@code monotonicTime}。
     */
    DiagnosticRecord(
            long sequence,
            long timestamp,
            long monotonicTime,
            String objectId,
            String category,
            String stage,
            String outcome,
            String reason,
            Map<String, String> details) {
        this.sequence = sequence;
        this.timestamp = timestamp;
        this.monotonicTime = monotonicTime;
        this.objectId = objectId;
        this.category = category;
        this.stage = stage;
        this.outcome = outcome;
        this.reason = reason;
        this.details = Collections.unmodifiableMap(new LinkedHashMap<>(details));
        int bytes =
                256 + 2 * (objectId.length() + category.length() + stage.length() + outcome.length() + reason.length());
        for (Map.Entry<String, String> entry : details.entrySet()) {
            bytes += 96 + 2 * (entry.getKey().length() + entry.getValue().length());
        }
        estimatedBytes = bytes;
    }

    /**
     * 返回字段 {@code sequence}。
     */
    public long getSequence() {
        return sequence;
    }

    /**
     * 返回字段 {@code monotonicTime}。
     */
    long getMonotonicTime() {
        return monotonicTime;
    }

    /**
     * 返回字段 {@code estimatedBytes}。
     */
    int getEstimatedBytes() {
        return estimatedBytes;
    }

    /**
     * 读取对象标识。
     *
     * @return 对象标识
     */
    public String getObjectId() {
        return objectId;
    }

    /**
     * 返回字段 {@code details}。
     */
    public Map<String, String> getDetails() {
        return details;
    }

    /**
     * 通过 {@code result} 记录键值映射。
     */
    public Map<String, Object> asMap() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("sequence", sequence);
        result.put("timestamp", timestamp);
        result.put("objectId", objectId);
        result.put("category", category);
        result.put("stage", stage);
        result.put("outcome", outcome);
        result.put("reason", reason);
        result.put("details", details);
        return Collections.unmodifiableMap(result);
    }
}
