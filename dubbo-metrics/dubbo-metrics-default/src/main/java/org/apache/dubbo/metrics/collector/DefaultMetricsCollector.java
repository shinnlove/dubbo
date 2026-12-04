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

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.metrics.DefaultConstants;
import org.apache.dubbo.metrics.MetricsConstants;
import org.apache.dubbo.metrics.collector.sample.ErrorCodeSampler;
import org.apache.dubbo.metrics.collector.sample.MetricsCountSampleConfigurer;
import org.apache.dubbo.metrics.collector.sample.MetricsSampler;
import org.apache.dubbo.metrics.collector.sample.SimpleMetricsCountSampler;
import org.apache.dubbo.metrics.collector.sample.ThreadPoolMetricsSampler;
import org.apache.dubbo.metrics.data.BaseStatComposite;
import org.apache.dubbo.metrics.data.MethodStatComposite;
import org.apache.dubbo.metrics.data.RtStatComposite;
import org.apache.dubbo.metrics.event.DefaultSubDispatcher;
import org.apache.dubbo.metrics.event.MetricsEvent;
import org.apache.dubbo.metrics.event.MetricsInitEvent;
import org.apache.dubbo.metrics.event.RequestEvent;
import org.apache.dubbo.metrics.event.TimeCounterEvent;
import org.apache.dubbo.metrics.model.ApplicationMetric;
import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.MetricsSupport;
import org.apache.dubbo.metrics.model.key.MetricsLevel;
import org.apache.dubbo.metrics.model.key.MetricsPlaceValue;
import org.apache.dubbo.metrics.model.sample.CounterMetricSample;
import org.apache.dubbo.metrics.model.sample.MetricSample;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.metrics.DefaultConstants.INIT_DEFAULT_METHOD_KEYS;
import static org.apache.dubbo.metrics.model.MetricsCategory.APPLICATION;
import static org.apache.dubbo.metrics.model.key.MetricsKey.APPLICATION_METRIC_INFO;
import static org.apache.dubbo.metrics.model.key.MetricsKey.METRIC_REQUESTS_SERVICE_UNAVAILABLE_FAILED;

/**
 * 在 Dubbo SPI 配置中以 {@code default-collector} 登记到 {@link org.apache.dubbo.metrics.collector.MetricsCollector}。
 * 所在模块负责运行指标采集。
 *
 * Default implementation of {@link MetricsCollector}
 */
@Activate
public class DefaultMetricsCollector extends CombMetricsCollector<RequestEvent> {

    /** 由 {@link #setCollectEnabled} 更新，{@link #isCollectEnabled} 读取。 */
    private boolean collectEnabled = false;

    /** 由 {@link #setThreadpoolCollectEnabled} 更新，{@link #isThreadpoolCollectEnabled} 读取。 */
    private volatile boolean threadpoolCollectEnabled = false;

    /** 指标初始化启用标志。由 {@link #setMetricsInitEnabled} 更新，{@link #isMetricsInitEnabled} 读取。 */
    private volatile boolean metricsInitEnabled = true;

    /** 在 {@link #registryDefaultSample} 中通过 {@code registryDefaultSampleThreadPoolExecutor} 访问的 {@code ThreadPoolMetricsSampler}。 */
    private final ThreadPoolMetricsSampler threadPoolSampler = new ThreadPoolMetricsSampler(this);

    private final ErrorCodeSampler errorCodeSampler;

    /** 应用名称。由 {@link #setApplicationName} 更新，{@link #getApplicationName} 读取。 */
    private String applicationName;

    /** 应用作用域模型。保存 {@link #getApplicationModel} 返回的值。 */
    private final ApplicationModel applicationModel;

    /** 由 构造函数 添加元素的{@code List<MetricsSampler>}。 */
    private final List<MetricsSampler> samplers = new ArrayList<>();

    /** 在 {@link #onEvent} 中通过 {@code addAll} 访问的 {@code List}。 */
    private final List<MetricsCollector> collectors = new ArrayList<>();

    /** 初始化标志。 */
    private final AtomicBoolean initialized = new AtomicBoolean();

    /** 由 构造函数 更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean samplesChanged = new AtomicBoolean();

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public DefaultMetricsCollector(ApplicationModel applicationModel) {
        super(new BaseStatComposite(applicationModel) {
            @Override
            protected void init(MethodStatComposite methodStatComposite) {
                super.init(methodStatComposite);
                methodStatComposite.initWrapper(DefaultConstants.METHOD_LEVEL_KEYS);
            }

            @Override
            protected void init(RtStatComposite rtStatComposite) {
                super.init(rtStatComposite);
                rtStatComposite.init(
                        MetricsPlaceValue.of(CommonConstants.PROVIDER, MetricsLevel.METHOD),
                        MetricsPlaceValue.of(CommonConstants.CONSUMER, MetricsLevel.METHOD));
            }
        });
        super.setEventMulticaster(new DefaultSubDispatcher(this));
        this.samplers.add(applicationSampler);
        this.samplers.add(threadPoolSampler);
        this.samplesChanged.set(true);
        this.errorCodeSampler = new ErrorCodeSampler(this);
        this.applicationModel = applicationModel;
    }

    /**
     * 通过 {@code samplers} 追加条目。
     */
    public void addSampler(MetricsSampler sampler) {
        samplers.add(sampler);
        samplesChanged.set(true);
    }

    /**
     * 设置应用名称。
     *
     * @param applicationName 应用名称
     */
    public void setApplicationName(String applicationName) {
        this.applicationName = applicationName;
    }

    /**
     * 读取应用名称。
     *
     * @return 应用名称
     */
    public String getApplicationName() {
        return this.applicationName;
    }

    /**
     * 读取应用作用域模型。
     *
     * @return 应用作用域模型
     */
    public ApplicationModel getApplicationModel() {
        return this.applicationModel;
    }

    /**
     * 将 {@code collectEnabled} 保存到字段 {@code collectEnabled}。
     */
    public void setCollectEnabled(Boolean collectEnabled) {
        this.collectEnabled = collectEnabled;
    }

    /**
     * 返回字段 {@code collectEnabled}。
     *
     * @see org.apache.dubbo.metrics.collector.MetricsCollector#isCollectEnabled
     */
    @Override
    public boolean isCollectEnabled() {
        return collectEnabled;
    }

    /**
     * 返回字段 {@code threadpoolCollectEnabled}。
     *
     * @return 条件是否成立
     */
    public boolean isThreadpoolCollectEnabled() {
        return threadpoolCollectEnabled;
    }

    /**
     * 将 {@code threadpoolCollectEnabled} 保存到字段 {@code threadpoolCollectEnabled}。
     */
    public void setThreadpoolCollectEnabled(boolean threadpoolCollectEnabled) {
        this.threadpoolCollectEnabled = threadpoolCollectEnabled;
    }

    /**
     * 读取指标初始化启用标志。
     *
     * @return 条件是否成立
     */
    public boolean isMetricsInitEnabled() {
        return metricsInitEnabled;
    }

    /**
     * 设置指标初始化启用标志。
     *
     * @param metricsInitEnabled 指标初始化启用标志
     */
    public void setMetricsInitEnabled(boolean metricsInitEnabled) {
        this.metricsInitEnabled = metricsInitEnabled;
    }

    /**
     * 收集应用。其中设置应用名称的步骤交给 {@link #setApplicationName}。
     */
    public void collectApplication() {
        this.setApplicationName(applicationModel.getApplicationName());
        applicationSampler.inc(applicationName, MetricsEvent.Type.APPLICATION_INFO);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.threadPoolSampler.registryDefaultSampleThreadPoolExecutor()}。
     */
    public void registryDefaultSample() {
        this.threadPoolSampler.registryDefaultSampleThreadPoolExecutor();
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

        for (MetricsSampler sampler : samplers) {
            List<MetricSample> sample = sampler.sample();
            list.addAll(sample);
        }
        list.addAll(super.export(MetricsCategory.REQUESTS));
        return list;
    }

    /**
     * 判断支持工具条件是否成立。
     * 判定条件为 {@code event instanceof RequestEvent || event instanceof MetricsInitEvent}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.AbstractMetricsListener#isSupport
     */
    @Override
    public boolean isSupport(MetricsEvent event) {
        return event instanceof RequestEvent || event instanceof MetricsInitEvent;
    }

    /**
     * 处理事件。相关处理委托给 {@code collectors.addAll}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.collector.CombMetricsCollector#onEvent
     */
    @Override
    public void onEvent(TimeCounterEvent event) {
        if (event instanceof MetricsInitEvent) {
            if (!metricsInitEnabled) {
                return;
            }
            if (initialized.compareAndSet(false, true)) {
                collectors.addAll(applicationModel.getBeanFactory().getBeansOfType(MetricsCollector.class));
            }
            collectors.stream().forEach(collector -> collector.initMetrics(event));
            return;
        }
        super.onEvent(event);
    }

    /**
     * 初始化指标。相关处理委托给 {@code event.getAttachmentValue}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.collector.MetricsCollector#initMetrics
     */
    @Override
    public void initMetrics(MetricsEvent event) {
        MetricsPlaceValue dynamicPlaceType =
                MetricsPlaceValue.of(event.getAttachmentValue(MetricsConstants.INVOCATION_SIDE), MetricsLevel.METHOD);
        INIT_DEFAULT_METHOD_KEYS.stream()
                .forEach(key -> MetricsSupport.init(key, dynamicPlaceType, (MethodMetricsCollector) this, event));
        MetricsSupport.init(
                METRIC_REQUESTS_SERVICE_UNAVAILABLE_FAILED,
                MetricsPlaceValue.of(CommonConstants.CONSUMER, MetricsLevel.METHOD),
                (MethodMetricsCollector) this,
                event);
    }

    /** 在 {@link #collectApplication} 中通过 {@code inc} 访问的 {@code SimpleMetricsCountSampler}。 */
    public SimpleMetricsCountSampler<String, MetricsEvent.Type, ApplicationMetric> applicationSampler =
            new SimpleMetricsCountSampler<String, MetricsEvent.Type, ApplicationMetric>() {
                @Override
                public List<MetricSample> sample() {
                    List<MetricSample> samples = new ArrayList<>();
                    this.getCount(MetricsEvent.Type.APPLICATION_INFO)
                            .filter(e -> !e.isEmpty())
                            .ifPresent(map -> map.forEach((k, v) -> samples.add(new CounterMetricSample<>(
                                    APPLICATION_METRIC_INFO.getName(),
                                    APPLICATION_METRIC_INFO.getDescription(),
                                    k.getTags(),
                                    APPLICATION,
                                    v))));
                    return samples;
                }

                @Override
                protected void countConfigure(
                        MetricsCountSampleConfigurer<String, MetricsEvent.Type, ApplicationMetric> sampleConfigure) {
                    sampleConfigure.configureMetrics(configure -> new ApplicationMetric(applicationModel));
                }

                @Override
                public boolean calSamplesChanged() {
                    return false;
                }
            };

    /**
     * 相关处理委托给 {@code samplesChanged.compareAndSet}。
     *
     * @see org.apache.dubbo.metrics.collector.MetricsCollector#calSamplesChanged
     */
    @Override
    public boolean calSamplesChanged() {
        // CAS to get and reset the flag in an atomic operation
        boolean changed = samplesChanged.compareAndSet(true, false);
        // Should ensure that all the sampler's samplesChanged have been compareAndSet, and cannot flip the `or` logic
        changed = stats.calSamplesChanged() || changed;
        for (MetricsSampler sampler : samplers) {
            changed = sampler.calSamplesChanged() || changed;
        }
        return changed;
    }
}
