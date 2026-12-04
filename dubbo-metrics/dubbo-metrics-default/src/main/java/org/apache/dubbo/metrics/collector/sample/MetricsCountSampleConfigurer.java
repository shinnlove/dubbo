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
package org.apache.dubbo.metrics.collector.sample;

import org.apache.dubbo.metrics.model.Metric;

import java.util.function.Function;

/**
 * 保存运行指标采集所需的来源、指标名称、指标。
 */
public class MetricsCountSampleConfigurer<S, K, M extends Metric> {

    /** 来源。由 {@link #setSource} 更新，{@link #getSource} 读取。 */
    public S source;

    /** 指标名称。由 {@link #setMetricsName} 更新的状态。 */
    public K metricName;

    /** 指标。由 {@link #configureMetrics} 更新，{@link #getMetric} 读取。 */
    public M metric;

    /**
     * 设置来源。
     *
     * @param source 来源
     */
    public void setSource(S source) {
        this.source = source;
    }

    /**
     * 设置指标名称。返回当前对象以便连续配置。
     *
     * @param metricName 指标名称
     */
    public MetricsCountSampleConfigurer<S, K, M> setMetricsName(K metricName) {
        this.metricName = metricName;
        return this;
    }

    /**
     * 将 {@code builder.apply(this)} 保存到字段 {@code metric}。返回当前对象以便连续配置。
     *
     * @param builder 构建器
     */
    public MetricsCountSampleConfigurer<S, K, M> configureMetrics(
            Function<MetricsCountSampleConfigurer<S, K, M>, M> builder) {
        this.metric = builder.apply(this);
        return this;
    }

    /**
     * 读取来源。
     *
     * @return 来源
     */
    public S getSource() {
        return source;
    }

    /**
     * 读取指标。
     *
     * @return 指标
     */
    public M getMetric() {
        return metric;
    }
}
