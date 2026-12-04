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

import java.util.Map;

/**
 * 调用过程诊断的接口。调用方可通过 {@code getId} 使用这一契约。
 *
 * A request's local diagnostic observer. Never serialized or passed to application code.
 */
public interface DiagnosticSpan {
    /** 字符串常量，取值为 {@code "dubbo.diagnostic.received-nanos"}。 */
    String RECEIVED_NANOS = "dubbo.diagnostic.received-nanos";

    /** 字符串常量，取值为 {@code "dubbo.diagnostic.queue-nanos"}。 */
    String QUEUE_NANOS = "dubbo.diagnostic.queue-nanos";

    /**
     * 读取标识。
     *
     * @return 标识
     */
    String getId();

    /**
     * 实现 {@code stage} 时以{@code stage}、{@code outcome}为输入。
     */
    void stage(String stage, String outcome, String reason, Map<String, ?> details);

    /**
     * 相关处理委托给 {@code span.stage}。
     *
     * @param span 跨度
     */
    static void observe(DiagnosticSpan span, String stage, String outcome, String reason, Map<String, ?> details) {
        if (span != null) {
            try {
                span.stage(stage, outcome, reason, details);
            } catch (RuntimeException | LinkageError ignored) {
                /* Evidence must never change transport completion. */
            }
        }
    }
}
