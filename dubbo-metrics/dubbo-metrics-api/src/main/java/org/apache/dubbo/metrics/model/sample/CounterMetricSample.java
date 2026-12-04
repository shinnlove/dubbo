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

import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.key.MetricsKeyWrapper;

import java.util.Map;

/**
 * 运行指标采集中的 {@code CounterMetricSample}。
 * 承接 {@link org.apache.dubbo.metrics.model.sample.MetricSample} 的约定。
 */
public class CounterMetricSample<T extends Number> extends MetricSample {

    /** 值。保存 {@link #getValue} 返回的值。 */
    private final T value;

    /**
     * 构造时保存值。
     *
     * @param name 名称
     * @param description 描述
     * @param tags 标签集合
     * @param value 值
     */
    public CounterMetricSample(
            String name, String description, Map<String, String> tags, MetricsCategory category, T value) {
        super(name, description, tags, Type.COUNTER, category);
        this.value = value;
    }

    /**
     * 沿用本类的构造流程，以 {@code metricsKeyWrapper.targetKey(), metricsKeyWrapper.targetDesc(), tags, category, value} 作为委托参数。
     *
     * @param metricsKeyWrapper 指标键包装器
     * @param tags 标签集合
     * @param value 值
     */
    public CounterMetricSample(
            MetricsKeyWrapper metricsKeyWrapper, Map<String, String> tags, MetricsCategory category, T value) {
        this(metricsKeyWrapper.targetKey(), metricsKeyWrapper.targetDesc(), tags, category, value);
    }

    /**
     * 读取值。
     *
     * @return 值
     */
    public T getValue() {
        return value;
    }
}
