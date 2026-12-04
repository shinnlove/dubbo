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

import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.metrics.collector.DefaultMetricsCollector;
import org.apache.dubbo.metrics.model.Metric;
import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.model.sample.MetricSample;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 运行指标采集中的{@code MetricsNameCountSampler}。
 * 承接 {@link org.apache.dubbo.metrics.collector.sample.SimpleMetricsCountSampler} 的约定。
 */
public abstract class MetricsNameCountSampler<S, K, M extends Metric> extends SimpleMetricsCountSampler<S, K, M> {

    /** 采集器。 */
    protected final DefaultMetricsCollector collector;

    /** 由 {@link #addMetricName} 更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean samplesChanged = new AtomicBoolean(true);

    /** 指标名称集合。 */
    protected final Set<K> metricNames = new ConcurrentHashSet<>();

    protected final MetricsCategory metricsCategory;

    /** 指标键。 */
    protected final MetricsKey metricsKey;

    /**
     * 构造时保存{@code metricsCategory}、指标键、采集器。
     *
     * @param collector 采集器
     * @param metricsKey 指标键
     */
    public MetricsNameCountSampler(
            DefaultMetricsCollector collector, MetricsCategory metricsCategory, MetricsKey metricsKey) {
        this.metricsCategory = metricsCategory;
        this.metricsKey = metricsKey;
        this.collector = collector;
        this.collector.addSampler(this);
    }

    /**
     * 添加指标名称。通过 {@code this.metricNames} 追加条目。
     *
     * @param name 名称
     */
    public void addMetricName(K name) {
        this.metricNames.add(name);
        this.samplesChanged.set(true);
    }

    /**
     * 相关处理委托给 {@code metricNames.forEach}。
     *
     * @see org.apache.dubbo.metrics.collector.sample.MetricsSampler#sample
     */
    @Override
    public List<MetricSample> sample() {
        List<MetricSample> metricSamples = new ArrayList<>();
        metricNames.forEach(name -> collect(metricSamples, name));
        return metricSamples;
    }

    private void collect(List<MetricSample> samples, K metricName) {
        getCount(metricName)
                .filter(e -> !e.isEmpty())
                .ifPresent(map ->
                        map.forEach((k, v) -> samples.add(provideMetricsSample(k, v, metricsKey, metricsCategory))));
    }

    /**
     * 实现 {@code provideMetricsSample} 时以指标、数量为输入，返回 {@code MetricSample} 类型的结果。
     *
     * @param metric 指标
     * @param count 数量
     * @param metricsKey 指标键
     */
    protected abstract MetricSample provideMetricsSample(
            M metric, AtomicLong count, MetricsKey metricsKey, MetricsCategory metricsCategory);

    /**
     * 检查当前状态。判定条件为 {@code samplesChanged.compareAndSet(true, false)}。
     *
     * @see org.apache.dubbo.metrics.collector.sample.MetricsSampler#calSamplesChanged
     */
    @Override
    public boolean calSamplesChanged() {
        // CAS to get and reset the flag in an atomic operation
        return samplesChanged.compareAndSet(true, false);
    }
}
