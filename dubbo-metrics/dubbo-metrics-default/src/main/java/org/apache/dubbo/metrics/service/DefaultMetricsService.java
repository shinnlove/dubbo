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
package org.apache.dubbo.metrics.service;

import org.apache.dubbo.metrics.collector.MetricsCollector;
import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.sample.GaugeMetricSample;
import org.apache.dubbo.metrics.model.sample.MetricSample;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 在 Dubbo SPI 配置中以 {@code default} 登记到 {@link org.apache.dubbo.metrics.service.MetricsService}。
 * 所在模块负责运行指标采集。
 *
 * Default implementation of {@link MetricsService}
 */
public class DefaultMetricsService implements MetricsService {

    /** 在 构造函数 中通过 {@code addAll} 访问的 {@code List}。 */
    @SuppressWarnings("rawtypes")
    protected final List<MetricsCollector> collectors = new ArrayList<>();

    /**
     * 使用应用作用域模型 创建 {@code DefaultMetricsService}。
     *
     * @param applicationModel 应用作用域模型
     */
    public DefaultMetricsService(ApplicationModel applicationModel) {
        collectors.addAll(applicationModel.getBeanFactory().getBeansOfType(MetricsCollector.class));
    }

    /**
     * 结果取自 {@code getMetricsByCategories(null, categories)}。
     *
     * @see org.apache.dubbo.metrics.service.MetricsService#getMetricsByCategories(java.util.List)
     */
    @Override
    public Map<MetricsCategory, List<MetricsEntity>> getMetricsByCategories(List<MetricsCategory> categories) {
        return getMetricsByCategories(null, categories);
    }

    /**
     * 结果取自 {@code getMetricsByCategories(serviceUniqueName, null, null, categories)}。
     *
     * @param serviceUniqueName 服务唯一名称
     * @see org.apache.dubbo.metrics.service.MetricsService#getMetricsByCategories(String,java.util.List)
     */
    @Override
    public Map<MetricsCategory, List<MetricsEntity>> getMetricsByCategories(
            String serviceUniqueName, List<MetricsCategory> categories) {
        return getMetricsByCategories(serviceUniqueName, null, null, categories);
    }

    /**
     * 内部调用 {@link #sampleToEntity}。
     *
     * @param serviceUniqueName 服务唯一名称
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     * @see org.apache.dubbo.metrics.service.MetricsService#getMetricsByCategories(String,String,Class[],java.util.List)
     */
    @Override
    public Map<MetricsCategory, List<MetricsEntity>> getMetricsByCategories(
            String serviceUniqueName, String methodName, Class<?>[] parameterTypes, List<MetricsCategory> categories) {
        Map<MetricsCategory, List<MetricsEntity>> result = new HashMap<>();
        for (MetricsCollector<?> collector : collectors) {
            List<MetricSample> samples = collector.collect();
            for (MetricSample sample : samples) {
                if (categories.contains(sample.getCategory())) {
                    List<MetricsEntity> entities = result.computeIfAbsent(sample.getCategory(), k -> new ArrayList<>());
                    entities.add(sampleToEntity(sample));
                }
            }
        }

        return result;
    }

    /**
     * 相关处理委托给 {@code entity.setName}。
     *
     * @param sample 采样样本
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private MetricsEntity sampleToEntity(MetricSample sample) {
        MetricsEntity entity = new MetricsEntity();

        entity.setName(sample.getName());
        entity.setTags(sample.getTags());
        entity.setCategory(sample.getCategory());
        switch (sample.getType()) {
            case GAUGE:
                GaugeMetricSample gaugeSample = (GaugeMetricSample) sample;
                entity.setValue(gaugeSample.getApply().applyAsDouble(gaugeSample.getValue()));
                break;
            case COUNTER:
            case LONG_TASK_TIMER:
            case TIMER:
            case DISTRIBUTION_SUMMARY:
            default:
                break;
        }

        return entity;
    }
}
