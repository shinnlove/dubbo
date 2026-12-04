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
package org.apache.dubbo.metrics.report;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.beans.factory.ScopeBeanFactory;
import org.apache.dubbo.common.lang.ShutdownHookCallbacks;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.metrics.MetricsGlobalRegistry;
import org.apache.dubbo.metrics.collector.AggregateMetricsCollector;
import org.apache.dubbo.metrics.collector.HistogramMetricsCollector;
import org.apache.dubbo.metrics.collector.MetricsCollector;
import org.apache.dubbo.metrics.model.sample.CounterMetricSample;
import org.apache.dubbo.metrics.model.sample.GaugeMetricSample;
import org.apache.dubbo.metrics.model.sample.MetricSample;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import io.micrometer.core.instrument.FunctionCounter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.binder.MeterBinder;
import io.micrometer.core.instrument.binder.jvm.ClassLoaderMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmThreadMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import io.micrometer.core.instrument.binder.system.UptimeMetrics;
import io.micrometer.core.instrument.composite.CompositeMeterRegistry;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_METRICS_COLLECTOR_EXCEPTION;
import static org.apache.dubbo.common.constants.MetricsConstants.COLLECTOR_SYNC_PERIOD_KEY;
import static org.apache.dubbo.common.constants.MetricsConstants.ENABLE_COLLECTOR_SYNC_KEY;
import static org.apache.dubbo.common.constants.MetricsConstants.ENABLE_JVM_METRICS_KEY;

/**
 * 运行指标采集中的报告器。
 * 承接 {@link org.apache.dubbo.metrics.report.MetricsReporter} 的约定。
 *
 * AbstractMetricsReporter.
 */
public abstract class AbstractMetricsReporter implements MetricsReporter {

    /** 记录 AbstractMetricsReporter 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AbstractMetricsReporter.class);

    /** 初始化标志。 */
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    protected final URL url;

    /** 在 {@link #initCollectors} 中通过 {@code addAll} 访问的 {@code List}。 */
    @SuppressWarnings("rawtypes")
    protected final List<MetricsCollector> collectors = new ArrayList<>();
    // Avoid instances being gc due to weak references
    /** 实例持有者。 */
    protected final List<MeterBinder> instanceHolder = new ArrayList<>();

    /** 由 {@link #addMeterRegistry} 添加元素的{@code CompositeMeterRegistry}。 */
    protected final CompositeMeterRegistry compositeRegistry;

    /** 应用作用域模型。保存 {@link #getApplicationModel} 返回的值。 */
    private final ApplicationModel applicationModel;

    /** 在 {@link #scheduleMetricsCollectorSyncJob} 中通过 {@code scheduleWithFixedDelay} 访问的 {@code ScheduledExecutorService}。 */
    private ScheduledExecutorService collectorSyncJobExecutor = null;

    private static final int DEFAULT_SCHEDULE_INITIAL_DELAY = 5;
    private static final int DEFAULT_SCHEDULE_PERIOD = 60;

    /**
     * 构造时保存URL、应用作用域模型。
     *
     * @param url 本次操作使用的 URL
     * @param applicationModel 应用作用域模型
     */
    protected AbstractMetricsReporter(URL url, ApplicationModel applicationModel) {
        this.url = url;
        this.applicationModel = applicationModel;
        this.compositeRegistry = MetricsGlobalRegistry.getCompositeRegistry(applicationModel);
    }

    /**
     * 内部调用 {@link #addJvmMetrics}。
     *
     * @see org.apache.dubbo.metrics.report.MetricsReporter#init
     */
    @Override
    public void init() {
        if (initialized.compareAndSet(false, true)) {
            addJvmMetrics();
            initCollectors();
            scheduleMetricsCollectorSyncJob();

            doInit();

            registerDubboShutdownHook();
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code compositeRegistry.add(registry)}。
     *
     * @param registry 注册中心
     */
    protected void addMeterRegistry(MeterRegistry registry) {
        compositeRegistry.add(registry);
    }

    /**
     * 读取应用作用域模型。
     *
     * @return 应用作用域模型
     */
    protected ApplicationModel getApplicationModel() {
        return applicationModel;
    }

    /**
     * 内部调用 {@link #bindTo}。
     */
    private void addJvmMetrics() {
        boolean enableJvmMetrics = url.getParameter(ENABLE_JVM_METRICS_KEY, false);
        if (enableJvmMetrics) {
            new ClassLoaderMetrics().bindTo(compositeRegistry);
            new JvmMemoryMetrics().bindTo(compositeRegistry);

            @SuppressWarnings("java:S2095")
            // Do not change JvmGcMetrics to try-with-resources as the JvmGcMetrics will not be available after
            // (auto-)closing.
            // See https://github.com/micrometer-metrics/micrometer/issues/1492
            JvmGcMetrics jvmGcMetrics = new JvmGcMetrics();
            jvmGcMetrics.bindTo(compositeRegistry);
            Runtime.getRuntime().addShutdownHook(new Thread(jvmGcMetrics::close));

            bindTo(new ProcessorMetrics());
            new JvmThreadMetrics().bindTo(compositeRegistry);
            bindTo(new UptimeMetrics());
        }
    }

    /**
     * 通过 {@code instanceHolder} 追加条目。
     */
    private void bindTo(MeterBinder binder) {
        binder.bindTo(compositeRegistry);
        instanceHolder.add(binder);
    }

    /**
     * 相关处理委托给 {@code collectors.addAll}。
     */
    @SuppressWarnings("rawtypes")
    private void initCollectors() {
        ScopeBeanFactory beanFactory = applicationModel.getBeanFactory();
        beanFactory.getOrRegisterBean(AggregateMetricsCollector.class);
        beanFactory.getOrRegisterBean(HistogramMetricsCollector.class);
        List<MetricsCollector> otherCollectors = beanFactory.getBeansOfType(MetricsCollector.class);
        collectors.addAll(otherCollectors);
    }

    /**
     * 相关处理委托给 {@code collectorSyncJobExecutor.scheduleWithFixedDelay}。
     */
    private void scheduleMetricsCollectorSyncJob() {
        boolean enableCollectorSync = url.getParameter(ENABLE_COLLECTOR_SYNC_KEY, true);
        if (enableCollectorSync) {
            int collectSyncPeriod = url.getParameter(COLLECTOR_SYNC_PERIOD_KEY, DEFAULT_SCHEDULE_PERIOD);

            NamedThreadFactory threadFactory = new NamedThreadFactory("metrics-collector-sync-job", true);
            collectorSyncJobExecutor = Executors.newScheduledThreadPool(1, threadFactory);
            collectorSyncJobExecutor.scheduleWithFixedDelay(
                    this::resetIfSamplesChanged, DEFAULT_SCHEDULE_INITIAL_DELAY, collectSyncPeriod, TimeUnit.SECONDS);
        }
    }

    /**
     * 相关处理委托给 {@code collectors.forEach}。
     */
    @SuppressWarnings({"unchecked"})
    public void resetIfSamplesChanged() {
        collectors.forEach(collector -> {
            if (!collector.calSamplesChanged()) {
                // Metrics has not been changed since last time, no need to reload
                return;
            }
            // Collect all the samples and register them to the micrometer registry
            List<MetricSample> samples = collector.collect();
            for (MetricSample sample : samples) {
                try {
                    registerSample(sample);
                } catch (Exception e) {
                    logger.error(
                            COMMON_METRICS_COLLECTOR_EXCEPTION,
                            "",
                            "",
                            "error occurred when synchronize metrics collector.",
                            e);
                }
            }
        });
    }

    /**
     * 注册采样样本。内部调用 {@link #registerGaugeSample}。
     *
     * @param sample 采样样本
     */
    @SuppressWarnings({"rawtypes"})
    private void registerSample(MetricSample sample) {
        switch (sample.getType()) {
            case GAUGE:
                registerGaugeSample((GaugeMetricSample) sample);
                break;
            case COUNTER:
                registerCounterSample((CounterMetricSample) sample);
            case TIMER:
            case LONG_TASK_TIMER:
            case DISTRIBUTION_SUMMARY:
                // TODO
                break;
            default:
                break;
        }
    }

    /**
     * 其中读取标签集合的步骤交给 {@link #getTags}。
     *
     * @param sample 采样样本
     */
    @SuppressWarnings({"rawtypes"})
    private void registerCounterSample(CounterMetricSample sample) {
        FunctionCounter.builder(sample.getName(), sample.getValue(), Number::doubleValue)
                .description(sample.getDescription())
                .tags(getTags(sample))
                .register(compositeRegistry);
    }

    /**
     * 其中读取标签集合的步骤交给 {@link #getTags}。
     *
     * @param sample 采样样本
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void registerGaugeSample(GaugeMetricSample sample) {
        Gauge.builder(sample.getName(), sample.getValue(), sample.getApply())
                .description(sample.getDescription())
                .tags(getTags(sample))
                .register(compositeRegistry);
    }

    /**
     * 读取标签集合。相关处理委托给 {@code gaugeSample.getTags}。
     *
     * @return 标签集合
     */
    private static List<Tag> getTags(MetricSample gaugeSample) {
        List<Tag> tags = new ArrayList<>();
        gaugeSample.getTags().forEach((k, v) -> {
            if (v == null) {
                v = "";
            }

            tags.add(Tag.of(k, v));
        });
        return tags;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code applicationModel.getBeanFactory().getBean(ShutdownHookCallbacks.class).addCallback(this::destroy)}。
     */
    private void registerDubboShutdownHook() {
        applicationModel.getBeanFactory().getBean(ShutdownHookCallbacks.class).addCallback(this::destroy);
    }

    /**
     * 内部调用 {@link #doDestroy}。
     */
    public void destroy() {
        if (collectorSyncJobExecutor != null) {
            collectorSyncJobExecutor.shutdownNow();
        }
        doDestroy();
    }

    protected abstract void doInit();

    protected abstract void doDestroy();
}
