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
package org.apache.dubbo.metrics.collector.stat;

import org.apache.dubbo.metrics.event.MetricsEvent;
import org.apache.dubbo.metrics.model.MethodMetric;
import org.apache.dubbo.rpc.Invocation;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 运行指标采集的接口。调用方可通过 {@code get} 使用这一契约。
 */
public interface MetricsStatHandler {
    /**
     * 实现 {@code get} 时返回 {@code Map<MethodMetric, AtomicLong>} 类型的结果。
     */
    Map<MethodMetric, AtomicLong> get();

    /**
     * 实现 {@code increase} 时以应用名称、本次调用描述为输入，返回 {@code MetricsEvent} 类型的结果。
     *
     * @param applicationName 应用名称
     * @param invocation 本次调用描述
     */
    MetricsEvent increase(String applicationName, Invocation invocation);

    /**
     * 实现 {@code decrease} 时以应用名称、本次调用描述为输入，返回 {@code MetricsEvent} 类型的结果。
     *
     * @param applicationName 应用名称
     * @param invocation 本次调用描述
     */
    MetricsEvent decrease(String applicationName, Invocation invocation);

    /**
     * 添加应用。
     *
     * @param applicationName 应用名称
     */
    MetricsEvent addApplication(String applicationName);
}
