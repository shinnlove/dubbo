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
import org.apache.dubbo.config.nested.AggregationConfig;
import org.apache.dubbo.metrics.MetricsConstants;
import org.apache.dubbo.metrics.aggregate.TimeWindowAggregator;
import org.apache.dubbo.metrics.aggregate.TimeWindowCounter;
import org.apache.dubbo.metrics.aggregate.TimeWindowQuantile;
import org.apache.dubbo.metrics.event.MetricsEvent;
import org.apache.dubbo.metrics.event.RequestEvent;
import org.apache.dubbo.metrics.model.MethodMetric;
import org.apache.dubbo.metrics.model.MetricsSupport;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.model.key.MetricsKeyWrapper;
import org.apache.dubbo.metrics.model.key.MetricsLevel;
import org.apache.dubbo.metrics.model.key.MetricsPlaceValue;
import org.apache.dubbo.metrics.model.sample.GaugeMetricSample;
import org.apache.dubbo.metrics.model.sample.MetricSample;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER_SIDE;
import static org.apache.dubbo.common.constants.CommonConstants.PROVIDER_SIDE;
import static org.apache.dubbo.metrics.DefaultConstants.INIT_AGG_METHOD_KEYS;
import static org.apache.dubbo.metrics.DefaultConstants.METRIC_THROWABLE;
import static org.apache.dubbo.metrics.model.MetricsCategory.QPS;
import static org.apache.dubbo.metrics.model.MetricsCategory.REQUESTS;
import static org.apache.dubbo.metrics.model.MetricsCategory.RT;

/**
 * 在 Dubbo SPI 配置中以 {@code aggregateMetricsCollector} 登记到 {@link org.apache.dubbo.metrics.collector.MetricsCollector}。
 * 所在模块负责运行指标采集。
 *
 * Aggregation metrics collector implementation of {@link MetricsCollector}.
 * This collector only enabled when metrics aggregation config is enabled.
 */
public class AggregateMetricsCollector implements MetricsCollector<RequestEvent> {
    private int bucketNum = DEFAULT_BUCKET_NUM;
    private int timeWindowSeconds = DEFAULT_TIME_WINDOW_SECONDS;
    private int qpsTimeWindowMillSeconds = DEFAULT_QPS_TIME_WINDOW_MILL_SECONDS;

    /** {@code methodTypeCounter}的索引，映射类型为 {@code ConcurrentHashMap<MetricsKeyWrapper, ConcurrentHashMap<MethodMetric, TimeWindowCounter>>}。 */
    private final ConcurrentHashMap<MetricsKeyWrapper, ConcurrentHashMap<MethodMetric, TimeWindowCounter>>
            methodTypeCounter = new ConcurrentHashMap<>();

    /** {@code rt}的索引，映射类型为 {@code ConcurrentMap<MethodMetric, TimeWindowQuantile>}。 */
    private final ConcurrentMap<MethodMetric, TimeWindowQuantile> rt = new ConcurrentHashMap<>();

    /** {@code qps}的索引，映射类型为 {@code ConcurrentHashMap<MethodMetric, TimeWindowCounter>}。 */
    private final ConcurrentHashMap<MethodMetric, TimeWindowCounter> qps = new ConcurrentHashMap<>();

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    private static final Integer DEFAULT_COMPRESSION = 100;
    private static final Integer DEFAULT_BUCKET_NUM = 10;
    private static final Integer DEFAULT_TIME_WINDOW_SECONDS = 120;
    private static final Integer DEFAULT_QPS_TIME_WINDOW_MILL_SECONDS = 3000;
    private Boolean collectEnabled = null;
    private boolean enableQps;
    private boolean enableRtPxx;
    private boolean enableRt;

    /** 启用开关请求。 */
    private boolean enableRequest;

    /** 由 {@link #onEvent} 更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean samplesChanged = new AtomicBoolean(true);

    /** {@code rtAgr}的索引，映射类型为 {@code ConcurrentMap<MethodMetric, TimeWindowAggregator>}。 */
    private final ConcurrentMap<MethodMetric, TimeWindowAggregator> rtAgr = new ConcurrentHashMap<>();

    /** 服务级别。 */
    private boolean serviceLevel;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public AggregateMetricsCollector(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        ConfigManager configManager = applicationModel.getApplicationConfigManager();
        if (isCollectEnabled()) {
            // only registered when aggregation is enabled.
            Optional<MetricsConfig> optional = configManager.getMetrics();
            if (optional.isPresent()) {
                registerListener();
                AggregationConfig aggregation = optional.get().getAggregation();
                this.bucketNum = Optional.ofNullable(aggregation.getBucketNum()).orElse(DEFAULT_BUCKET_NUM);
                this.timeWindowSeconds =
                        Optional.ofNullable(aggregation.getTimeWindowSeconds()).orElse(DEFAULT_TIME_WINDOW_SECONDS);
                this.qpsTimeWindowMillSeconds = Optional.ofNullable(aggregation.getQpsTimeWindowMillSeconds())
                        .orElse(DEFAULT_QPS_TIME_WINDOW_MILL_SECONDS);
                this.enableQps = Optional.ofNullable(aggregation.getEnableQps()).orElse(true);
                this.enableRtPxx =
                        Optional.ofNullable(aggregation.getEnableRtPxx()).orElse(true);
                this.enableRt = Optional.ofNullable(aggregation.getEnableRt()).orElse(true);
                this.enableRequest =
                        Optional.ofNullable(aggregation.getEnableRequest()).orElse(true);
            }
            this.serviceLevel = MethodMetric.isServiceLevel(applicationModel);
        }
    }

    public void setCollectEnabled(Boolean collectEnabled) {
        if (collectEnabled != null) {
            this.collectEnabled = collectEnabled;
        }
    }

    /**
     * 相关处理委托给 {@code applicationModel.getApplicationConfigManager}。
     *
     * @see org.apache.dubbo.metrics.collector.MetricsCollector#isCollectEnabled
     */
    @Override
    public boolean isCollectEnabled() {
        if (collectEnabled == null) {
            ConfigManager configManager = applicationModel.getApplicationConfigManager();
            configManager
                    .getMetrics()
                    .ifPresent(metricsConfig ->
                            setCollectEnabled(metricsConfig.getAggregation().getEnabled()));
        }
        return Optional.ofNullable(collectEnabled).orElse(false);
    }

    /**
     * 判断支持工具条件是否成立。判定条件为 {@code event instanceof RequestEvent}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsListener#isSupport
     */
    @Override
    public boolean isSupport(MetricsEvent event) {
        return event instanceof RequestEvent;
    }

    /**
     * 处理事件。内部调用 {@link #calcWindowCounter}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsListener#onEvent
     */
    @Override
    public void onEvent(RequestEvent event) {
        if (enableQps) {
            MethodMetric metric = calcWindowCounter(event, MetricsKey.METRIC_REQUESTS);
            TimeWindowCounter qpsCounter = qps.get(metric);
            if (qpsCounter == null) {
                qpsCounter = ConcurrentHashMapUtils.computeIfAbsent(
                        qps,
                        metric,
                        methodMetric -> new TimeWindowCounter(
                                bucketNum, TimeUnit.MILLISECONDS.toSeconds(qpsTimeWindowMillSeconds)));
                samplesChanged.set(true);
            }
            qpsCounter.increment();
        }
    }

    /**
     * 内部调用 {@link #calcWindowCounter}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsLifeListener#onEventFinish
     */
    @Override
    public void onEventFinish(RequestEvent event) {
        MetricsKey targetKey = MetricsKey.METRIC_REQUESTS_SUCCEED;
        Object throwableObj = event.getAttachmentValue(METRIC_THROWABLE);
        if (throwableObj != null) {
            targetKey = MetricsSupport.getAggMetricsKey((Throwable) throwableObj);
        }
        calcWindowCounter(event, targetKey);
        onRTEvent(event);
    }

    /**
     * 处理事件错误。内部调用 {@link #calcWindowCounter}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsLifeListener#onEventError
     */
    @Override
    public void onEventError(RequestEvent event) {
        if (enableRequest) {
            MetricsKey targetKey = MetricsKey.METRIC_REQUESTS_FAILED;
            Object throwableObj = event.getAttachmentValue(METRIC_THROWABLE);
            if (throwableObj != null) {
                targetKey = MetricsSupport.getAggMetricsKey((Throwable) throwableObj);
            }
            calcWindowCounter(event, targetKey);
        }
        if (enableRt || enableRtPxx) {
            onRTEvent(event);
        }
    }

    /**
     * 相关处理委托给 {@code samplesChanged.set}。
     *
     * @param event 事件
     */
    private void onRTEvent(RequestEvent event) {
        MethodMetric metric =
                new MethodMetric(applicationModel, event.getAttachmentValue(MetricsConstants.INVOCATION), serviceLevel);
        long responseTime = event.getTimePair().calc();
        if (enableRt) {
            TimeWindowQuantile quantile = rt.get(metric);
            if (quantile == null) {
                quantile = ConcurrentHashMapUtils.computeIfAbsent(
                        rt, metric, k -> new TimeWindowQuantile(DEFAULT_COMPRESSION, bucketNum, timeWindowSeconds));
                samplesChanged.set(true);
            }
            quantile.add(responseTime);
        }

        if (enableRtPxx) {
            TimeWindowAggregator timeWindowAggregator = rtAgr.get(metric);
            if (timeWindowAggregator == null) {
                timeWindowAggregator = ConcurrentHashMapUtils.computeIfAbsent(
                        rtAgr, metric, methodMetric -> new TimeWindowAggregator(bucketNum, timeWindowSeconds));
                samplesChanged.set(true);
            }
            timeWindowAggregator.add(responseTime);
        }
    }

    /**
     * 相关处理委托给 {@code samplesChanged.set}。
     *
     * @param event 事件
     * @param targetKey 目标键
     */
    private MethodMetric calcWindowCounter(RequestEvent event, MetricsKey targetKey) {
        MetricsPlaceValue placeType =
                MetricsPlaceValue.of(event.getAttachmentValue(MetricsConstants.INVOCATION_SIDE), MetricsLevel.SERVICE);
        MetricsKeyWrapper metricsKeyWrapper = new MetricsKeyWrapper(targetKey, placeType);
        MethodMetric metric =
                new MethodMetric(applicationModel, event.getAttachmentValue(MetricsConstants.INVOCATION), serviceLevel);

        ConcurrentMap<MethodMetric, TimeWindowCounter> counter = ConcurrentHashMapUtils.computeIfAbsent(
                methodTypeCounter, metricsKeyWrapper, k -> new ConcurrentHashMap<>());

        TimeWindowCounter windowCounter = counter.get(metric);
        if (windowCounter == null) {
            windowCounter = ConcurrentHashMapUtils.computeIfAbsent(
                    counter, metric, methodMetric -> new TimeWindowCounter(bucketNum, timeWindowSeconds));
            samplesChanged.set(true);
        }
        windowCounter.increment();
        return metric;
    }

    /**
     * {@code !isCollectEnabled()} 成立时返回 {@code list}。
     * 内部调用 {@link #isCollectEnabled}。
     *
     * @see org.apache.dubbo.metrics.collector.MetricsCollector#collect
     */
    @Override
    public List<MetricSample> collect() {
        List<MetricSample> list = new ArrayList<>();
        if (!isCollectEnabled()) {
            return list;
        }
        collectRequests(list);
        collectQPS(list);
        collectRT(list);

        return list;
    }

    /**
     * 内部调用 {@link #collectBySide}。
     *
     * @param list 列表
     */
    private void collectRequests(List<MetricSample> list) {
        collectBySide(list, PROVIDER_SIDE);
        collectBySide(list, CONSUMER_SIDE);
    }

    /**
     * 其中收集方法的步骤交给 {@link #collectMethod}。
     *
     * @param list 列表
     */
    private void collectBySide(List<MetricSample> list, String side) {
        collectMethod(list, side, MetricsKey.METRIC_REQUESTS_TOTAL_AGG);
        collectMethod(list, side, MetricsKey.METRIC_REQUESTS_SUCCEED_AGG);
        collectMethod(list, side, MetricsKey.METRIC_REQUESTS_FAILED_AGG);
        collectMethod(list, side, MetricsKey.METRIC_REQUEST_BUSINESS_FAILED_AGG);
        collectMethod(list, side, MetricsKey.METRIC_REQUESTS_TIMEOUT_AGG);
        collectMethod(list, side, MetricsKey.METRIC_REQUESTS_LIMIT_AGG);
        collectMethod(list, side, MetricsKey.METRIC_REQUESTS_TOTAL_FAILED_AGG);
        collectMethod(list, side, MetricsKey.METRIC_REQUESTS_NETWORK_FAILED_AGG);
        collectMethod(list, side, MetricsKey.METRIC_REQUESTS_CODEC_FAILED_AGG);
        collectMethod(list, side, MetricsKey.METRIC_REQUESTS_TOTAL_SERVICE_UNAVAILABLE_FAILED_AGG);
    }

    /**
     * 收集方法。相关处理委托给 {@code windowCounter.forEach}。
     *
     * @param list 列表
     * @param metricsKey 指标键
     */
    private void collectMethod(List<MetricSample> list, String side, MetricsKey metricsKey) {
        MetricsKeyWrapper metricsKeyWrapper =
                new MetricsKeyWrapper(metricsKey, MetricsPlaceValue.of(side, MetricsLevel.SERVICE));
        ConcurrentHashMap<MethodMetric, TimeWindowCounter> windowCounter = methodTypeCounter.get(metricsKeyWrapper);
        if (windowCounter != null) {
            windowCounter.forEach((k, v) -> list.add(new GaugeMetricSample<>(
                    metricsKey.getNameByType(k.getSide()),
                    metricsKey.getDescription(),
                    k.getTags(),
                    REQUESTS,
                    v,
                    TimeWindowCounter::get)));
        }
    }

    /**
     * 相关处理委托给 {@code qps.forEach}。
     *
     * @param list 列表
     */
    private void collectQPS(List<MetricSample> list) {
        qps.forEach((k, v) -> list.add(new GaugeMetricSample<>(
                MetricsKey.METRIC_QPS.getNameByType(k.getSide()),
                MetricsKey.METRIC_QPS.getDescription(),
                k.getTags(),
                QPS,
                v,
                value -> {
                    double total = value.get();
                    long millSeconds = value.bucketLivedMillSeconds();
                    return total / millSeconds * 1000;
                })));
    }

    /**
     * 相关处理委托给 {@code rt.forEach}。
     *
     * @param list 列表
     */
    private void collectRT(List<MetricSample> list) {
        rt.forEach((k, v) -> {
            list.add(new GaugeMetricSample<>(
                    MetricsKey.METRIC_RT_P99.getNameByType(k.getSide()),
                    MetricsKey.METRIC_RT_P99.getDescription(),
                    k.getTags(),
                    RT,
                    v,
                    value -> value.quantile(0.99)));
            list.add(new GaugeMetricSample<>(
                    MetricsKey.METRIC_RT_P95.getNameByType(k.getSide()),
                    MetricsKey.METRIC_RT_P95.getDescription(),
                    k.getTags(),
                    RT,
                    v,
                    value -> value.quantile(0.95)));
            list.add(new GaugeMetricSample<>(
                    MetricsKey.METRIC_RT_P90.getNameByType(k.getSide()),
                    MetricsKey.METRIC_RT_P90.getDescription(),
                    k.getTags(),
                    RT,
                    v,
                    value -> value.quantile(0.90)));
            list.add(new GaugeMetricSample<>(
                    MetricsKey.METRIC_RT_P50.getNameByType(k.getSide()),
                    MetricsKey.METRIC_RT_P50.getDescription(),
                    k.getTags(),
                    RT,
                    v,
                    value -> value.quantile(0.50)));
        });

        rtAgr.forEach((k, v) -> {
            list.add(new GaugeMetricSample<>(
                    MetricsKey.METRIC_RT_MIN_AGG.getNameByType(k.getSide()),
                    MetricsKey.METRIC_RT_MIN_AGG.getDescription(),
                    k.getTags(),
                    RT,
                    v,
                    value -> v.get().getMin()));

            list.add(new GaugeMetricSample<>(
                    MetricsKey.METRIC_RT_MAX_AGG.getNameByType(k.getSide()),
                    MetricsKey.METRIC_RT_MAX_AGG.getDescription(),
                    k.getTags(),
                    RT,
                    v,
                    value -> v.get().getMax()));

            list.add(new GaugeMetricSample<>(
                    MetricsKey.METRIC_RT_AVG_AGG.getNameByType(k.getSide()),
                    MetricsKey.METRIC_RT_AVG_AGG.getDescription(),
                    k.getTags(),
                    RT,
                    v,
                    value -> v.get().getAvg()));
        });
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
     * 初始化指标。其中初始化方法指标的步骤交给 {@link #initMethodMetric}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.collector.MetricsCollector#initMetrics
     */
    @Override
    public void initMetrics(MetricsEvent event) {
        MethodMetric metric =
                new MethodMetric(applicationModel, event.getAttachmentValue(MetricsConstants.INVOCATION), serviceLevel);
        if (enableQps) {
            initMethodMetric(event);
            initQpsMetric(metric);
        }
        if (enableRt) {
            initRtMetric(metric);
        }
        if (enableRtPxx) {
            initRtAgrMetric(metric);
        }
    }

    /**
     * 初始化方法指标。
     * 具体调用 {@code INIT_AGG_METHOD_KEYS.stream().forEach(key -> initWindowCounter(event, key))}。
     *
     * @param event 事件
     */
    public void initMethodMetric(MetricsEvent event) {
        INIT_AGG_METHOD_KEYS.stream().forEach(key -> initWindowCounter(event, key));
    }

    /**
     * 相关处理委托给 {@code samplesChanged.set}。
     *
     * @param metric 指标
     */
    public void initQpsMetric(MethodMetric metric) {
        ConcurrentHashMapUtils.computeIfAbsent(
                qps, metric, methodMetric -> new TimeWindowCounter(bucketNum, timeWindowSeconds));
        samplesChanged.set(true);
    }

    /**
     * 相关处理委托给 {@code samplesChanged.set}。
     *
     * @param metric 指标
     */
    public void initRtMetric(MethodMetric metric) {
        ConcurrentHashMapUtils.computeIfAbsent(
                rt, metric, k -> new TimeWindowQuantile(DEFAULT_COMPRESSION, bucketNum, timeWindowSeconds));
        samplesChanged.set(true);
    }

    /**
     * 相关处理委托给 {@code samplesChanged.set}。
     *
     * @param metric 指标
     */
    public void initRtAgrMetric(MethodMetric metric) {
        ConcurrentHashMapUtils.computeIfAbsent(
                rtAgr, metric, k -> new TimeWindowAggregator(bucketNum, timeWindowSeconds));
        samplesChanged.set(true);
    }

    /**
     * 相关处理委托给 {@code samplesChanged.set}。
     *
     * @param event 事件
     * @param targetKey 目标键
     */
    public void initWindowCounter(MetricsEvent event, MetricsKey targetKey) {

        MetricsKeyWrapper metricsKeyWrapper = new MetricsKeyWrapper(
                targetKey,
                MetricsPlaceValue.of(event.getAttachmentValue(MetricsConstants.INVOCATION_SIDE), MetricsLevel.SERVICE));

        MethodMetric metric =
                new MethodMetric(applicationModel, event.getAttachmentValue(MetricsConstants.INVOCATION), serviceLevel);

        ConcurrentMap<MethodMetric, TimeWindowCounter> counter = ConcurrentHashMapUtils.computeIfAbsent(
                methodTypeCounter, metricsKeyWrapper, k -> new ConcurrentHashMap<>());

        ConcurrentHashMapUtils.computeIfAbsent(
                counter, metric, methodMetric -> new TimeWindowCounter(bucketNum, timeWindowSeconds));
        samplesChanged.set(true);
    }

    /**
     * 检查当前状态。判定条件为 {@code samplesChanged.compareAndSet(true, false)}。
     *
     * @see org.apache.dubbo.metrics.collector.MetricsCollector#calSamplesChanged
     */
    @Override
    public boolean calSamplesChanged() {
        // CAS to get and reset the flag in an atomic operation
        return samplesChanged.compareAndSet(true, false);
    }
}
