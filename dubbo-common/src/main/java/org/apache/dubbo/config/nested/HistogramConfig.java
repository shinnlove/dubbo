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
package org.apache.dubbo.config.nested;

import java.io.Serializable;

/**
 * Dubbo 配置中的 {@code HistogramConfig}。承接 {@code Serializable} 的约定。
 *
 * Configuration for the histogram.
 */
public class HistogramConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 8152538916051803031L;

    /**
     * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
     *
     * Whether histograms are enabled or not. Default is not enabled (false).
     */
    private Boolean enabled;

    /**
     * 由 {@link #setBucketsMs} 更新，{@link #getBucketsMs} 读取。
     *
     * Buckets in milliseconds for the histograms. Defines the histogram bucket boundaries.
     */
    private Integer[] bucketsMs;

    /**
     * 由 {@link #setMinExpectedMs} 更新，{@link #getMinExpectedMs} 读取。
     *
     * Minimum expected value in milliseconds for the histograms. Values lower than this will be considered outliers.
     */
    private Integer minExpectedMs;

    /**
     * 由 {@link #setMaxExpectedMs} 更新，{@link #getMaxExpectedMs} 读取。
     *
     * Maximum expected value in milliseconds for the histograms. Values higher than this will be considered outliers.
     */
    private Integer maxExpectedMs;

    /**
     * 由 {@link #setEnabledPercentiles} 更新，{@link #getEnabledPercentiles} 读取。
     *
     * Whether enabledPercentiles are enabled or not. Default is not enabled (false).
     */
    private Boolean enabledPercentiles;

    /**
     * 由 {@link #setPercentiles} 更新，{@link #getPercentiles} 读取。
     *
     * Array of percentiles to be calculated for the histograms. Each percentile is a double value.
     */
    private double[] percentiles;

    /**
     * 由 {@link #setDistributionStatisticExpiryMin} 更新，{@link #getDistributionStatisticExpiryMin} 读取。
     *
     * Expiry time in minutes for distribution statistics. After this time, the statistics are expired.
     */
    private Integer distributionStatisticExpiryMin;

    /**
     * 读取启用标志。
     *
     * @return 启用标志
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启用标志。
     *
     * @param enabled 启用标志
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回字段 {@code bucketsMs}。
     */
    public Integer[] getBucketsMs() {
        return bucketsMs;
    }

    /**
     * 将 {@code bucketsMs} 保存到字段 {@code bucketsMs}。
     */
    public void setBucketsMs(Integer[] bucketsMs) {
        this.bucketsMs = bucketsMs;
    }

    /**
     * 返回字段 {@code minExpectedMs}。
     */
    public Integer getMinExpectedMs() {
        return minExpectedMs;
    }

    /**
     * 将 {@code minExpectedMs} 保存到字段 {@code minExpectedMs}。
     */
    public void setMinExpectedMs(Integer minExpectedMs) {
        this.minExpectedMs = minExpectedMs;
    }

    /**
     * 返回字段 {@code maxExpectedMs}。
     */
    public Integer getMaxExpectedMs() {
        return maxExpectedMs;
    }

    /**
     * 将 {@code maxExpectedMs} 保存到字段 {@code maxExpectedMs}。
     */
    public void setMaxExpectedMs(Integer maxExpectedMs) {
        this.maxExpectedMs = maxExpectedMs;
    }

    /**
     * 返回字段 {@code enabledPercentiles}。
     *
     * @return 布尔结果
     */
    public Boolean getEnabledPercentiles() {
        return enabledPercentiles;
    }

    /**
     * 将 {@code enabledPercentiles} 保存到字段 {@code enabledPercentiles}。
     */
    public void setEnabledPercentiles(Boolean enabledPercentiles) {
        this.enabledPercentiles = enabledPercentiles;
    }

    /**
     * 返回字段 {@code percentiles}。
     */
    public double[] getPercentiles() {
        return percentiles;
    }

    /**
     * 将 {@code percentiles} 保存到字段 {@code percentiles}。
     */
    public void setPercentiles(double[] percentiles) {
        this.percentiles = percentiles;
    }

    /**
     * 返回字段 {@code distributionStatisticExpiryMin}。
     */
    public Integer getDistributionStatisticExpiryMin() {
        return distributionStatisticExpiryMin;
    }

    /**
     * 将 {@code distributionStatisticExpiryMin} 保存到字段 {@code distributionStatisticExpiryMin}。
     */
    public void setDistributionStatisticExpiryMin(Integer distributionStatisticExpiryMin) {
        this.distributionStatisticExpiryMin = distributionStatisticExpiryMin;
    }
}
