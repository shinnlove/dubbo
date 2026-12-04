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
package org.apache.dubbo.metrics.collector;

import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.config.MetricsConfig;
import org.apache.dubbo.config.context.ConfigManager;
import org.apache.dubbo.config.nested.HistogramConfig;
import org.apache.dubbo.metrics.MetricsConstants;
import org.apache.dubbo.metrics.MetricsGlobalRegistry;
import org.apache.dubbo.metrics.event.RequestEvent;
import org.apache.dubbo.metrics.listener.AbstractMetricsListener;
import org.apache.dubbo.metrics.model.MethodMetric;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.model.sample.MetricSample;
import org.apache.dubbo.metrics.register.HistogramMetricRegister;
import org.apache.dubbo.metrics.sample.HistogramMetricSample;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import io.micrometer.core.instrument.Timer;

import static org.apache.dubbo.metrics.model.MetricsCategory.RT;

/**
 * 在 Dubbo SPI 配置中以 {@code histogramMetricsCollector} 登记到 {@link org.apache.dubbo.metrics.collector.MetricsCollector}。
 * 所在模块负责运行指标采集。
 */
public class HistogramMetricsCollector extends AbstractMetricsListener<RequestEvent>
        implements MetricsCollector<RequestEvent> {

    /** {@code rt}的索引，映射类型为 {@code ConcurrentHashMap<MethodMetric, Timer>}。 */
    private final ConcurrentHashMap<MethodMetric, Timer> rt = new ConcurrentHashMap<>();

    /** 指标注册。 */
    private HistogramMetricRegister metricRegister;

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    private static final Integer[] DEFAULT_BUCKETS_MS = new Integer[] {100, 300, 500, 1000, 3000, 5000, 10000};

    /** 服务级别。 */
    private boolean serviceLevel;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public HistogramMetricsCollector(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;

        ConfigManager configManager = applicationModel.getApplicationConfigManager();
        MetricsConfig config = configManager.getMetrics().orElse(null);
        if (config == null
                || config.getHistogram() == null
                || config.getHistogram().getEnabled() == null
                || Boolean.TRUE.equals(config.getHistogram().getEnabled())) {
            registerListener();

            HistogramConfig histogram;
            if (config == null || config.getHistogram() == null) {
                histogram = new HistogramConfig();
            } else {
                histogram = config.getHistogram();
            }

            if (!Boolean.TRUE.equals(histogram.getEnabledPercentiles()) && histogram.getBucketsMs() == null) {
                histogram.setBucketsMs(DEFAULT_BUCKETS_MS);
            }

            metricRegister = new HistogramMetricRegister(
                    MetricsGlobalRegistry.getCompositeRegistry(applicationModel), histogram);
            this.serviceLevel = MethodMetric.isServiceLevel(applicationModel);
        }
    }

    /**
     * 注册监听器。
     */
    private void registerListener() {
        applicationModel
                .getBeanFactory()
                .getBean(DefaultMetricsCollector.class)
                .getEventMulticaster()
                .addListener(this);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsListener#onEvent
     */
    @Override
    public void onEvent(RequestEvent event) {}

    /**
     * 将处理委托给下层对象。具体调用 {@code onRTEvent(event)}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsLifeListener#onEventFinish
     */
    @Override
    public void onEventFinish(RequestEvent event) {
        onRTEvent(event);
    }

    /**
     * 处理事件错误。具体调用 {@code onRTEvent(event)}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsLifeListener#onEventError
     */
    @Override
    public void onEventError(RequestEvent event) {
        onRTEvent(event);
    }

    /**
     * 相关处理委托给 {@code event.getAttachmentValue}。
     *
     * @param event 事件
     */
    private void onRTEvent(RequestEvent event) {
        if (metricRegister != null) {
            MethodMetric metric = new MethodMetric(
                    applicationModel, event.getAttachmentValue(MetricsConstants.INVOCATION), serviceLevel);
            long responseTime = event.getTimePair().calc();

            HistogramMetricSample sample = new HistogramMetricSample(
                    MetricsKey.METRIC_RT_HISTOGRAM.getNameByType(metric.getSide()),
                    MetricsKey.METRIC_RT_HISTOGRAM.getDescription(),
                    metric.getTags(),
                    RT);

            Timer timer = ConcurrentHashMapUtils.computeIfAbsent(rt, metric, k -> metricRegister.register(sample));
            timer.record(responseTime, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 新建并返回 {@code ArrayList}。
     *
     * @see org.apache.dubbo.metrics.collector.MetricsCollector#collect
     */
    @Override
    public List<MetricSample> collect() {
        return new ArrayList<>();
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.metrics.collector.MetricsCollector#calSamplesChanged
     */
    @Override
    public boolean calSamplesChanged() {
        // Histogram is directly register micrometer
        return false;
    }
}
