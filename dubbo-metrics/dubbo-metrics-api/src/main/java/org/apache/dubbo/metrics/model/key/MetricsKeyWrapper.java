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
package org.apache.dubbo.metrics.model.key;

import org.apache.dubbo.metrics.model.sample.MetricSample;

import java.util.Objects;

import io.micrometer.common.lang.Nullable;

/**
 * 运行指标采集中的包装器。内部持有 {@code metricsKey}。
 *
 * Let {@link MetricsKey MetricsKey}  output dynamic, custom string content
 */
public class MetricsKeyWrapper {

    /**
     * 指标键。保存 {@link #getMetricsKey} 返回的值。
     *
     * Metrics key when exporting
     */
    private final MetricsKey metricsKey;

    /**
     * 保存 {@link #getPlaceType} 返回的值。
     *
     * The value corresponding to the MetricsKey placeholder (if exist)
     */
    private final MetricsPlaceValue placeType;

    /**
     * 采样样本类型。由 {@link #setSampleType} 更新，{@link #getSampleType} 读取。
     *
     * Exported sample type
     */
    private MetricSample.Type sampleType = MetricSample.Type.COUNTER;

    /**
     * 构造时保存指标键、{@code placeType}。
     *
     * When the MetricsPlaceType is null, it is equivalent to a single MetricsKey.
     * Use the decorator mode to share a container with MetricsKey
     *
     * @param metricsKey 指标键
     */
    public MetricsKeyWrapper(MetricsKey metricsKey, @Nullable MetricsPlaceValue placeType) {
        this.metricsKey = metricsKey;
        this.placeType = placeType;
    }

    /**
     * 设置采样样本类型。返回当前对象以便连续配置。
     *
     * @param sampleType 采样样本类型
     */
    public MetricsKeyWrapper setSampleType(MetricSample.Type sampleType) {
        this.sampleType = sampleType;
        return this;
    }

    /**
     * 读取采样样本类型。
     *
     * @return 采样样本类型
     */
    public MetricSample.Type getSampleType() {
        return sampleType;
    }

    /**
     * 返回字段 {@code placeType}。
     */
    public MetricsPlaceValue getPlaceType() {
        return placeType;
    }

    /**
     * 读取类型。结果取自 {@code getPlaceType().getType()}。
     *
     * @return 类型
     */
    public String getType() {
        return getPlaceType().getType();
    }

    /**
     * 读取指标键。
     *
     * @return 指标键
     */
    public MetricsKey getMetricsKey() {
        return metricsKey;
    }

    /**
     * 判断键条件是否成立。
     * 判定条件为 {@code metricsKey == getMetricsKey() && registryOpType.equals(getType())}。
     *
     * @param metricsKey 指标键
     * @return 条件是否成立
     */
    public boolean isKey(MetricsKey metricsKey, String registryOpType) {
        return metricsKey == getMetricsKey() && registryOpType.equals(getType());
    }

    /**
     * 读取级别。结果取自 {@code getPlaceType().getMetricsLevel()}。
     *
     * @return 级别
     */
    public MetricsLevel getLevel() {
        return getPlaceType().getMetricsLevel();
    }

    /**
     * {@code placeType}为空时返回 {@code metricsKey.getName()}。
     * 其中读取类型的步骤交给 {@link #getType}。
     */
    public String targetKey() {
        if (placeType == null) {
            return metricsKey.getName();
        }
        try {
            return String.format(metricsKey.getName(), getType());
        } catch (Exception ignore) {
            return metricsKey.getName();
        }
    }

    /**
     * {@code placeType}为空时返回 {@code metricsKey.getDescription()}。
     * 其中读取类型的步骤交给 {@link #getType}。
     */
    public String targetDesc() {
        if (placeType == null) {
            return metricsKey.getDescription();
        }
        try {
            return String.format(metricsKey.getDescription(), getType());
        } catch (Exception ignore) {
            return metricsKey.getDescription();
        }
    }

    /**
     * 新建并返回 {@code MetricsKeyWrapper}。
     *
     * @param metricsKey 指标键
     */
    public static MetricsKeyWrapper wrapper(MetricsKey metricsKey) {
        return new MetricsKeyWrapper(metricsKey, null);
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        MetricsKeyWrapper wrapper = (MetricsKeyWrapper) o;

        if (metricsKey != wrapper.metricsKey) return false;
        return Objects.equals(placeType, wrapper.placeType);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        int result = metricsKey != null ? metricsKey.hashCode() : 0;
        result = 31 * result + (placeType != null ? placeType.hashCode() : 0);
        return result;
    }
}
