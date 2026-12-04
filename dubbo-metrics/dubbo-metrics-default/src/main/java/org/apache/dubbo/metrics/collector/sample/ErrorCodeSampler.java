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

import org.apache.dubbo.metrics.collector.DefaultMetricsCollector;
import org.apache.dubbo.metrics.model.ErrorCodeMetric;
import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.model.sample.CounterMetricSample;
import org.apache.dubbo.metrics.model.sample.MetricSample;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 运行指标采集中的{@code ErrorCodeSampler}。
 * 承接 {@link org.apache.dubbo.metrics.collector.sample.MetricsNameCountSampler} 的约定。
 *
 * This sampler is used to count the number of occurrences of each error code.
 */
public class ErrorCodeSampler extends MetricsNameCountSampler<String, String, ErrorCodeMetric> {

    /** 注册。 */
    private final ErrorCodeMetricsListenRegister register;

    /**
     * 错误代码指标的索引，映射类型为 {@code Map<String, ErrorCodeMetric>}。
     *
     * Map<ErrorCode,Metric>
     */
    private final Map<String, ErrorCodeMetric> errorCodeMetrics;

    /**
     * 使用采集器 创建 {@code ErrorCodeSampler}。
     *
     * @param collector 采集器
     */
    public ErrorCodeSampler(DefaultMetricsCollector collector) {
        super(collector, MetricsCategory.ERROR_CODE, MetricsKey.ERROR_CODE_COUNT);
        this.register = new ErrorCodeMetricsListenRegister(this);
        this.errorCodeMetrics = new ConcurrentHashMap<>();
    }

    /**
     * 相关处理委托给 {@code metricsKey.getNameByType}。
     *
     * @param metric 指标
     * @param count 数量
     * @param metricsKey 指标键
     * @see org.apache.dubbo.metrics.collector.sample.MetricsNameCountSampler#provideMetricsSample
     */
    @Override
    protected MetricSample provideMetricsSample(
            ErrorCodeMetric metric, AtomicLong count, MetricsKey metricsKey, MetricsCategory metricsCategory) {
        return new CounterMetricSample<>(
                metricsKey.getNameByType(metric.getErrorCode()),
                metricsKey.getDescription(),
                metric.getTags(),
                metricsCategory,
                count);
    }

    /**
     * 相关处理委托给 {@code sampleConfigure.configureMetrics}。
     *
     * @see org.apache.dubbo.metrics.collector.sample.SimpleMetricsCountSampler#countConfigure
     */
    @Override
    protected void countConfigure(MetricsCountSampleConfigurer<String, String, ErrorCodeMetric> sampleConfigure) {
        sampleConfigure.configureMetrics(configure -> {
            String errorCode = configure.getSource();
            ErrorCodeMetric metric = errorCodeMetrics.get(errorCode);

            if (metric == null) {
                metric = new ErrorCodeMetric(collector.getApplicationModel().getApplicationName(), errorCode);
                errorCodeMetrics.put(errorCode, metric);
            }
            return metric;
        });
    }
}
