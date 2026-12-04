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
package org.apache.dubbo.metrics.model.sample;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.model.key.MetricsKeyWrapper;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.ToDoubleFunction;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_METRICS_COLLECTOR_EXCEPTION;

/**
 * 运行指标采集中的 {@code GaugeMetricSample}。
 * 承接 {@link org.apache.dubbo.metrics.model.sample.MetricSample} 的约定。
 *
 * GaugeMetricSample.
 */
public class GaugeMetricSample<T> extends MetricSample {
    /** 记录 GaugeMetricSample 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(GaugeMetricSample.class);

    private final AtomicBoolean warned = new AtomicBoolean(false);

    /** 值。保存 {@link #getValue} 返回的值。 */
    private final T value;

    /** 保存 {@link #getApply} 返回的值。 */
    private final ToDoubleFunction<T> apply;

    /**
     * 沿用本类的构造流程，以 {@code metricsKey.getName(), metricsKey.getDescription(), tags, category, null, value, apply} 作为委托参数。
     *
     * @param metricsKey 指标键
     * @param tags 标签集合
     * @param value 值
     */
    public GaugeMetricSample(
            MetricsKey metricsKey,
            Map<String, String> tags,
            MetricsCategory category,
            T value,
            ToDoubleFunction<T> apply) {
        this(metricsKey.getName(), metricsKey.getDescription(), tags, category, null, value, apply);
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @param metricsKeyWrapper 指标键包装器
     * @param tags 标签集合
     * @param value 值
     */
    public GaugeMetricSample(
            MetricsKeyWrapper metricsKeyWrapper,
            Map<String, String> tags,
            MetricsCategory category,
            T value,
            ToDoubleFunction<T> apply) {
        this(metricsKeyWrapper.targetKey(), metricsKeyWrapper.targetDesc(), tags, category, null, value, apply);
    }

    /**
     * 沿用本类的构造流程，以 {@code name, description, tags, category, null, value, apply} 作为委托参数。
     */
    public GaugeMetricSample(
            String name,
            String description,
            Map<String, String> tags,
            MetricsCategory category,
            T value,
            ToDoubleFunction<T> apply) {
        this(name, description, tags, category, null, value, apply);
    }

    /**
     * 使用名称、描述、标签集合 创建 {@code GaugeMetricSample}。
     */
    public GaugeMetricSample(
            String name,
            String description,
            Map<String, String> tags,
            MetricsCategory category,
            String baseUnit,
            T value,
            ToDoubleFunction<T> apply) {
        super(name, description, tags, Type.GAUGE, category, baseUnit);
        this.value = Objects.requireNonNull(value, "The GaugeMetricSample value cannot be null");
        Objects.requireNonNull(apply, "The GaugeMetricSample apply cannot be null");
        this.apply = (e) -> {
            try {
                return apply.applyAsDouble(e);
            } catch (Throwable t) {
                if (warned.compareAndSet(false, true)) {
                    logger.error(
                            COMMON_METRICS_COLLECTOR_EXCEPTION,
                            "",
                            "",
                            "Unexpected error occurred when applying the GaugeMetricSample",
                            t);
                }
                return 0;
            }
        };
    }

    /**
     * 读取值。
     *
     * @return 值
     */
    public T getValue() {
        return this.value;
    }

    /**
     * 返回字段 {@code apply}。
     */
    public ToDoubleFunction<T> getApply() {
        return this.apply;
    }

    /**
     * 内部调用 {@link #getApply}。
     */
    public long applyAsLong() {
        return (long) getApply().applyAsDouble(getValue());
    }

    /**
     * 结果取自 {@code getApply().applyAsDouble(getValue())}。
     */
    public double applyAsDouble() {
        return getApply().applyAsDouble(getValue());
    }
}
