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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.store.DataStore;
import org.apache.dubbo.common.store.DataStoreUpdateListener;
import org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository;
import org.apache.dubbo.common.threadpool.support.AbortPolicyWithReport;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.metrics.collector.DefaultMetricsCollector;
import org.apache.dubbo.metrics.model.ThreadPoolMetric;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.model.sample.GaugeMetricSample;
import org.apache.dubbo.metrics.model.sample.MetricSample;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER_SHARED_EXECUTOR_SERVICE_COMPONENT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.EXECUTOR_SERVICE_COMPONENT_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_METRICS_COLLECTOR_EXCEPTION;
import static org.apache.dubbo.config.Constants.CLIENT_THREAD_POOL_PREFIX;
import static org.apache.dubbo.config.Constants.SERVER_THREAD_POOL_NAME;
import static org.apache.dubbo.config.Constants.SERVER_THREAD_POOL_PREFIX;
import static org.apache.dubbo.metrics.model.MetricsCategory.THREAD_POOL;

/**
 * 运行指标采集中的{@code ThreadPoolMetricsSampler}。
 * 承接 {@link org.apache.dubbo.metrics.collector.sample.MetricsSampler} 的约定。
 */
public class ThreadPoolMetricsSampler implements MetricsSampler, DataStoreUpdateListener {

    /** 记录 ThreadPoolMetricsSampler 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(ThreadPoolMetricsSampler.class);

    /** 采集器。 */
    private final DefaultMetricsCollector collector;

    /** 框架执行器仓库。 */
    private FrameworkExecutorRepository frameworkExecutorRepository;

    /** 由 {@link #addRpcExecutors} 查询的{@code DataStore}。 */
    private DataStore dataStore;

    /** 采样样本线程池执行器的索引，映射类型为 {@code Map<String, ThreadPoolExecutor>}。 */
    private final Map<String, ThreadPoolExecutor> sampleThreadPoolExecutor = new ConcurrentHashMap<>();

    /** 线程池指标映射表的索引，映射类型为 {@code ConcurrentHashMap<String, ThreadPoolMetric>}。 */
    private final ConcurrentHashMap<String, ThreadPoolMetric> threadPoolMetricMap = new ConcurrentHashMap<>();

    /** 由 {@link #calSamplesChanged} 原子更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean samplesChanged = new AtomicBoolean(true);

    /**
     * 构造时保存采集器。
     *
     * @param collector 采集器
     */
    public ThreadPoolMetricsSampler(DefaultMetricsCollector collector) {
        this.collector = collector;
    }

    /**
     * 内部调用 {@link #addExecutors}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.store.DataStoreUpdateListener#onUpdate
     */
    @Override
    public void onUpdate(String componentName, String key, Object value) {
        if (EXECUTOR_SERVICE_COMPONENT_KEY.equals(componentName)) {
            if (value instanceof ThreadPoolExecutor) {
                addExecutors(SERVER_THREAD_POOL_PREFIX + key, (ThreadPoolExecutor) value);
            }
        } else if (CONSUMER_SHARED_EXECUTOR_SERVICE_COMPONENT_KEY.equals(componentName)) {
            if (value instanceof ThreadPoolExecutor) {
                addExecutors(CLIENT_THREAD_POOL_PREFIX + key, (ThreadPoolExecutor) value);
            }
        }
    }

    /**
     * 相关处理委托给 {@code Optional.ofNullable}。
     *
     * @param name 名称
     * @param executorService 线程池
     */
    public void addExecutors(String name, ExecutorService executorService) {
        Optional.ofNullable(executorService)
                .filter(Objects::nonNull)
                .filter(e -> e instanceof ThreadPoolExecutor)
                .map(e -> (ThreadPoolExecutor) e)
                .ifPresent(threadPoolExecutor -> {
                    if (sampleThreadPoolExecutor.put(name, threadPoolExecutor) == null) {
                        samplesChanged.set(true);
                    }
                });
    }

    /**
     * 相关处理委托给 {@code sampleThreadPoolExecutor.forEach}。
     *
     * @see org.apache.dubbo.metrics.collector.sample.MetricsSampler#sample
     */
    @Override
    public List<MetricSample> sample() {
        List<MetricSample> metricSamples = new ArrayList<>();

        sampleThreadPoolExecutor.forEach((name, executor) -> {
            metricSamples.addAll(createMetricsSample(name, executor));
        });

        return metricSamples;
    }

    /**
     * 创建指标采样样本。通过 {@code list} 追加条目。
     *
     * @param name 名称
     * @param executor 执行器
     */
    private List<MetricSample> createMetricsSample(String name, ThreadPoolExecutor executor) {
        List<MetricSample> list = new ArrayList<>();
        ThreadPoolMetric threadPoolMetric = ConcurrentHashMapUtils.computeIfAbsent(
                threadPoolMetricMap, name, v -> new ThreadPoolMetric(collector.getApplicationName(), name, executor));
        list.add(new GaugeMetricSample<>(
                MetricsKey.THREAD_POOL_CORE_SIZE,
                threadPoolMetric.getTags(),
                THREAD_POOL,
                threadPoolMetric,
                ThreadPoolMetric::getCorePoolSize));
        list.add(new GaugeMetricSample<>(
                MetricsKey.THREAD_POOL_LARGEST_SIZE,
                threadPoolMetric.getTags(),
                THREAD_POOL,
                threadPoolMetric,
                ThreadPoolMetric::getLargestPoolSize));
        list.add(new GaugeMetricSample<>(
                MetricsKey.THREAD_POOL_MAX_SIZE,
                threadPoolMetric.getTags(),
                THREAD_POOL,
                threadPoolMetric,
                ThreadPoolMetric::getMaximumPoolSize));
        list.add(new GaugeMetricSample<>(
                MetricsKey.THREAD_POOL_ACTIVE_SIZE,
                threadPoolMetric.getTags(),
                THREAD_POOL,
                threadPoolMetric,
                ThreadPoolMetric::getActiveCount));
        list.add(new GaugeMetricSample<>(
                MetricsKey.THREAD_POOL_THREAD_COUNT,
                threadPoolMetric.getTags(),
                THREAD_POOL,
                threadPoolMetric,
                ThreadPoolMetric::getPoolSize));
        list.add(new GaugeMetricSample<>(
                MetricsKey.THREAD_POOL_QUEUE_SIZE,
                threadPoolMetric.getTags(),
                THREAD_POOL,
                threadPoolMetric,
                ThreadPoolMetric::getQueueSize));
        return list;
    }

    /**
     * 应用作用域模型为空时直接结束处理。内部调用 {@link #addRpcExecutors}。
     */
    public void registryDefaultSampleThreadPoolExecutor() {
        ApplicationModel applicationModel = collector.getApplicationModel();
        if (applicationModel == null) {
            return;
        }
        addRpcExecutors();
        addFrameworkExecutors();
        addExecutorRejectMetrics();
    }

    /**
     * 相关处理委托给 {@code this.sampleThreadPoolExecutor.entrySet}。
     */
    private void addExecutorRejectMetrics() {
        ThreadRejectMetricsCountSampler threadRejectMetricsCountSampler =
                new ThreadRejectMetricsCountSampler(collector);
        this.sampleThreadPoolExecutor.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(SERVER_THREAD_POOL_NAME))
                .forEach(entry -> {
                    if (entry.getValue().getRejectedExecutionHandler() instanceof AbortPolicyWithReport) {
                        MetricThreadPoolExhaustedListener metricThreadPoolExhaustedListener =
                                new MetricThreadPoolExhaustedListener(entry.getKey(), threadRejectMetricsCountSampler);
                        ((AbortPolicyWithReport) entry.getValue().getRejectedExecutionHandler())
                                .addThreadPoolExhaustedEventListener(metricThreadPoolExhaustedListener);
                    }
                });
    }

    /**
     * 内部调用 {@link #addExecutors}。
     */
    private void addRpcExecutors() {
        if (this.dataStore == null) {
            this.dataStore = collector
                    .getApplicationModel()
                    .getExtensionLoader(DataStore.class)
                    .getDefaultExtension();
        }

        if (dataStore != null) {
            dataStore.addListener(this);

            Map<String, Object> executors = dataStore.get(EXECUTOR_SERVICE_COMPONENT_KEY);
            for (Map.Entry<String, Object> entry : executors.entrySet()) {
                ExecutorService executor = (ExecutorService) entry.getValue();
                if (executor instanceof ThreadPoolExecutor) {
                    this.addExecutors(SERVER_THREAD_POOL_PREFIX + entry.getKey(), executor);
                }
            }
            executors = dataStore.get(CONSUMER_SHARED_EXECUTOR_SERVICE_COMPONENT_KEY);
            for (Map.Entry<String, Object> entry : executors.entrySet()) {
                ExecutorService executor = (ExecutorService) entry.getValue();
                if (executor instanceof ThreadPoolExecutor) {
                    this.addExecutors(CLIENT_THREAD_POOL_PREFIX + entry.getKey(), executor);
                }
            }
        }
    }

    /**
     * 框架执行器仓库为空时直接结束处理。内部调用 {@link #addExecutors}。
     */
    private void addFrameworkExecutors() {
        try {
            if (this.frameworkExecutorRepository == null) {
                this.frameworkExecutorRepository =
                        collector.getApplicationModel().getBeanFactory().getBean(FrameworkExecutorRepository.class);
            }
        } catch (Exception ex) {
            logger.warn(
                    COMMON_METRICS_COLLECTOR_EXCEPTION,
                    "",
                    "",
                    "ThreadPoolMetricsSampler! frameworkExecutorRepository non-init");
        }
        if (this.frameworkExecutorRepository == null) {
            return;
        }
        this.addExecutors("poolRouterExecutor", frameworkExecutorRepository.getPoolRouterExecutor());
        this.addExecutors("metadataRetryExecutor", frameworkExecutorRepository.getMetadataRetryExecutor());
        this.addExecutors("internalServiceExecutor", frameworkExecutorRepository.getInternalServiceExecutor());
        this.addExecutors(
                "connectivityScheduledExecutor", frameworkExecutorRepository.getConnectivityScheduledExecutor());
        this.addExecutors(
                "cacheRefreshingScheduledExecutor", frameworkExecutorRepository.getCacheRefreshingScheduledExecutor());
        this.addExecutors("sharedExecutor", frameworkExecutorRepository.getSharedExecutor());
        this.addExecutors("sharedScheduledExecutor", frameworkExecutorRepository.getSharedScheduledExecutor());
        this.addExecutors("mappingRefreshingExecutor", frameworkExecutorRepository.getMappingRefreshingExecutor());
    }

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
