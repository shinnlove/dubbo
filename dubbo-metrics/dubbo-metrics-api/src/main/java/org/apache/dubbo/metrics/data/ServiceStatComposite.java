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
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.ServiceKeyMetric;
import org.apache.dubbo.metrics.model.key.MetricsKeyWrapper;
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
 * 运行指标采集中的 {@code ServiceStatComposite}。
 * 承接 {@link org.apache.dubbo.metrics.report.AbstractMetricsExport} 的约定。
 * 主要处理入口为 {@code export}。
 *
 * Service-level data container, for the initialized MetricsKey,
 * different from the null value of the Map type (the key is not displayed when there is no data),
 * the key is displayed and the initial data is 0 value of the AtomicLong type
 */
public class ServiceStatComposite extends AbstractMetricsExport {

    /** 由 {@link #initWrapper} 更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean samplesChanged = new AtomicBoolean(true);

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public ServiceStatComposite(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /** {@code serviceWrapperNumStats}的索引，映射类型为 {@code ConcurrentHashMap<MetricsKeyWrapper, ConcurrentHashMap<ServiceKeyMetric, AtomicLong>>}。 */
    private final ConcurrentHashMap<MetricsKeyWrapper, ConcurrentHashMap<ServiceKeyMetric, AtomicLong>>
            serviceWrapperNumStats = new ConcurrentHashMap<>();

    /**
     * 初始化包装器。{@code CollectionUtils.isEmpty(metricsKeyWrappers)} 成立时直接结束处理。
     */
    public void initWrapper(List<MetricsKeyWrapper> metricsKeyWrappers) {
        if (CollectionUtils.isEmpty(metricsKeyWrappers)) {
            return;
        }
        metricsKeyWrappers.forEach(appKey -> {
            serviceWrapperNumStats.put(appKey, new ConcurrentHashMap<>());
        });
        samplesChanged.set(true);
    }

    /**
     * 递增服务键。
     * 具体调用 {@code incrementExtraServiceKey(wrapper, serviceKey, null, size)}。
     *
     * @param wrapper 包装器
     * @param serviceKey 服务键
     * @param size 大小
     */
    public void incrementServiceKey(MetricsKeyWrapper wrapper, String serviceKey, int size) {
        incrementExtraServiceKey(wrapper, serviceKey, null, size);
    }

    /**
     * {@code !serviceWrapperNumStats.containsKey(wrapper)} 成立时直接结束处理。
     * 相关处理委托给 {@code serviceKeyMetric.setExtraInfo}。
     *
     * @param wrapper 包装器
     * @param serviceKey 服务键
     * @param size 大小
     */
    public void incrementExtraServiceKey(
            MetricsKeyWrapper wrapper, String serviceKey, Map<String, String> extra, int size) {
        if (!serviceWrapperNumStats.containsKey(wrapper)) {
            return;
        }
        ServiceKeyMetric serviceKeyMetric = new ServiceKeyMetric(getApplicationModel(), serviceKey);
        if (extra != null) {
            serviceKeyMetric.setExtraInfo(extra);
        }
        ConcurrentHashMap<ServiceKeyMetric, AtomicLong> map = serviceWrapperNumStats.get(wrapper);
        AtomicLong metrics = map.get(serviceKeyMetric);
        if (metrics == null) {
            metrics = ConcurrentHashMapUtils.computeIfAbsent(map, serviceKeyMetric, k -> new AtomicLong(0L));
            samplesChanged.set(true);
        }
        metrics.getAndAdd(size);
        //        MetricsSupport.fillZero(serviceWrapperNumStats);
    }

    /**
     * 设置服务键。具体调用 {@code setExtraServiceKey(wrapper, serviceKey, num, null)}。
     *
     * @param wrapper 包装器
     * @param serviceKey 服务键
     * @param num 数量
     */
    public void setServiceKey(MetricsKeyWrapper wrapper, String serviceKey, int num) {
        setExtraServiceKey(wrapper, serviceKey, num, null);
    }

    /**
     * {@code !serviceWrapperNumStats.containsKey(wrapper)} 成立时直接结束处理。
     * 相关处理委托给 {@code serviceKeyMetric.setExtraInfo}。
     *
     * @param wrapper 包装器
     * @param serviceKey 服务键
     * @param num 数量
     */
    public void setExtraServiceKey(MetricsKeyWrapper wrapper, String serviceKey, int num, Map<String, String> extra) {
        if (!serviceWrapperNumStats.containsKey(wrapper)) {
            return;
        }
        ServiceKeyMetric serviceKeyMetric = new ServiceKeyMetric(getApplicationModel(), serviceKey);
        if (extra != null) {
            serviceKeyMetric.setExtraInfo(extra);
        }
        ConcurrentHashMap<ServiceKeyMetric, AtomicLong> stats = serviceWrapperNumStats.get(wrapper);
        AtomicLong metrics = stats.get(serviceKeyMetric);
        if (metrics == null) {
            metrics = ConcurrentHashMapUtils.computeIfAbsent(stats, serviceKeyMetric, k -> new AtomicLong(0L));
            samplesChanged.set(true);
        }
        metrics.set(num);
    }

    /**
     * 通过 {@code list} 追加条目。
     *
     * @see org.apache.dubbo.metrics.report.MetricsExport#export
     */
    @Override
    public List<MetricSample> export(MetricsCategory category) {
        List<MetricSample> list = new ArrayList<>();
        for (MetricsKeyWrapper wrapper : serviceWrapperNumStats.keySet()) {
            Map<ServiceKeyMetric, AtomicLong> stringAtomicLongMap = serviceWrapperNumStats.get(wrapper);
            for (ServiceKeyMetric serviceKeyMetric : stringAtomicLongMap.keySet()) {
                list.add(new GaugeMetricSample<>(
                        wrapper, serviceKeyMetric.getTags(), category, stringAtomicLongMap, value -> value.get(
                                        serviceKeyMetric)
                                .get()));
            }
        }
        return list;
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
