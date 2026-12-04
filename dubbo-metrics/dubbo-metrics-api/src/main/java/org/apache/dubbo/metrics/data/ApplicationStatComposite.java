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
package org.apache.dubbo.metrics.data;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.MetricsSupport;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.model.sample.GaugeMetricSample;
import org.apache.dubbo.metrics.model.sample.MetricSample;
import org.apache.dubbo.metrics.report.AbstractMetricsExport;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 运行指标采集中的 {@code ApplicationStatComposite}。
 * 承接 {@link org.apache.dubbo.metrics.report.AbstractMetricsExport} 的约定。
 * 主要处理入口为 {@code export}。
 *
 * Application-level data container, for the initialized MetricsKey,
 * different from the null value of the Map type (the key is not displayed when there is no data),
 * the key is displayed and the initial data is 0 value of the AtomicLong type
 */
public class ApplicationStatComposite extends AbstractMetricsExport {

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public ApplicationStatComposite(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /** {@code applicationNumStats}的索引，映射类型为 {@code Map<MetricsKey, AtomicLong>}。 */
    private final Map<MetricsKey, AtomicLong> applicationNumStats = new ConcurrentHashMap<>();

    /** 由 {@link #init} 更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean samplesChanged = new AtomicBoolean(true);

    /**
     * {@code CollectionUtils.isEmpty(appKeys)} 成立时直接结束处理。
     * 相关处理委托给 {@code samplesChanged.set}。
     *
     * @param appKeys 应用键集合
     */
    public void init(List<MetricsKey> appKeys) {
        if (CollectionUtils.isEmpty(appKeys)) {
            return;
        }
        appKeys.forEach(appKey -> {
            applicationNumStats.put(appKey, new AtomicLong(0L));
        });
        samplesChanged.set(true);
    }

    /**
     * 递增大小。{@code !applicationNumStats.containsKey(metricsKey)} 成立时直接结束处理。
     *
     * @param metricsKey 指标键
     * @param size 大小
     */
    public void incrementSize(MetricsKey metricsKey, int size) {
        if (!applicationNumStats.containsKey(metricsKey)) {
            return;
        }
        applicationNumStats.get(metricsKey).getAndAdd(size);
    }

    /**
     * 设置应用键。{@code !applicationNumStats.containsKey(metricsKey)} 成立时直接结束处理。
     *
     * @param metricsKey 指标键
     * @param num 数量
     */
    public void setAppKey(MetricsKey metricsKey, Long num) {
        if (!applicationNumStats.containsKey(metricsKey)) {
            return;
        }
        applicationNumStats.get(metricsKey).set(num);
    }

    /**
     * 内部调用 {@link #convertToSample}。
     */
    public List<MetricSample> export(MetricsCategory category) {
        List<MetricSample> list = new ArrayList<>();
        for (MetricsKey type : applicationNumStats.keySet()) {
            list.add(convertToSample(type, category, applicationNumStats.get(type)));
        }
        return list;
    }

    /**
     * 新建并返回 {@code GaugeMetricSample}。
     *
     * @param type 类型
     * @param targetNumber 目标数值
     */
    @SuppressWarnings({"rawtypes"})
    private GaugeMetricSample convertToSample(MetricsKey type, MetricsCategory category, AtomicLong targetNumber) {
        return new GaugeMetricSample<>(
                type, MetricsSupport.applicationTags(getApplicationModel()), category, targetNumber, AtomicLong::get);
    }

    /**
     * 返回字段 {@code applicationNumStats}。
     */
    public Map<MetricsKey, AtomicLong> getApplicationNumStats() {
        return applicationNumStats;
    }

    /**
     * 检查当前状态。判定条件为 {@code samplesChanged.compareAndSet(true, false)}。
     *
     * @see org.apache.dubbo.metrics.report.MetricsExport#calSamplesChanged
     */
    @Override
    public boolean calSamplesChanged() {
        // CAS to get and reset the flag in an atomic operation
        return samplesChanged.compareAndSet(true, false);
    }
}
