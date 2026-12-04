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
 * Dubbo 配置中的 {@code AggregationConfig}。承接 {@code Serializable} 的约定。
 *
 * Configuration for the metric aggregation.
 */
public class AggregationConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 4878693820314125085L;

    /**
     * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
     *
     * Enable aggregation or not.
     */
    private Boolean enabled;

    /**
     * 由 {@link #setEnableQps} 更新，{@link #getEnableQps} 读取。
     *
     * Enable QPS (Queries Per Second) aggregation or not.
     */
    private Boolean enableQps;

    /**
     * 由 {@link #setEnableRtPxx} 更新，{@link #getEnableRtPxx} 读取。
     *
     * Enable Response Time Percentile (Pxx) aggregation or not.
     */
    private Boolean enableRtPxx;

    /**
     * 由 {@link #setEnableRt} 更新，{@link #getEnableRt} 读取。
     *
     * Enable Response Time aggregation or not.
     */
    private Boolean enableRt;

    /**
     * 启用开关请求。由 {@link #setEnableRequest} 更新，{@link #getEnableRequest} 读取。
     *
     * Enable Request aggregation or not.
     */
    private Boolean enableRequest;

    /**
     * 由 {@link #setBucketNum} 更新，{@link #getBucketNum} 读取。
     *
     * The number of buckets for time window quantile.
     */
    private Integer bucketNum;

    /**
     * 由 {@link #setTimeWindowSeconds} 更新，{@link #getTimeWindowSeconds} 读取。
     *
     * The time window in seconds for time window quantile.
     */
    private Integer timeWindowSeconds;

    /**
     * 由 {@link #setQpsTimeWindowMillSeconds} 更新，{@link #getQpsTimeWindowMillSeconds} 读取。
     *
     * The time window in milliseconds for QPS (Queries Per Second) aggregation.
     */
    private Integer qpsTimeWindowMillSeconds;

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
     * 返回字段 {@code bucketNum}。
     */
    public Integer getBucketNum() {
        return bucketNum;
    }

    /**
     * 将 {@code bucketNum} 保存到字段 {@code bucketNum}。
     */
    public void setBucketNum(Integer bucketNum) {
        this.bucketNum = bucketNum;
    }

    /**
     * 返回字段 {@code timeWindowSeconds}。
     */
    public Integer getTimeWindowSeconds() {
        return timeWindowSeconds;
    }

    /**
     * 将 {@code timeWindowSeconds} 保存到字段 {@code timeWindowSeconds}。
     */
    public void setTimeWindowSeconds(Integer timeWindowSeconds) {
        this.timeWindowSeconds = timeWindowSeconds;
    }

    /**
     * 返回字段 {@code enableQps}。
     *
     * @return 布尔结果
     */
    public Boolean getEnableQps() {
        return enableQps;
    }

    /**
     * 将 {@code enableQps} 保存到字段 {@code enableQps}。
     */
    public void setEnableQps(Boolean enableQps) {
        this.enableQps = enableQps;
    }

    /**
     * 返回字段 {@code enableRtPxx}。
     *
     * @return 布尔结果
     */
    public Boolean getEnableRtPxx() {
        return enableRtPxx;
    }

    /**
     * 将 {@code enableRtPxx} 保存到字段 {@code enableRtPxx}。
     */
    public void setEnableRtPxx(Boolean enableRtPxx) {
        this.enableRtPxx = enableRtPxx;
    }

    /**
     * 返回字段 {@code enableRt}。
     *
     * @return 布尔结果
     */
    public Boolean getEnableRt() {
        return enableRt;
    }

    /**
     * 将 {@code enableRt} 保存到字段 {@code enableRt}。
     */
    public void setEnableRt(Boolean enableRt) {
        this.enableRt = enableRt;
    }

    /**
     * 读取启用开关请求。
     *
     * @return 启用开关请求
     */
    public Boolean getEnableRequest() {
        return enableRequest;
    }

    /**
     * 设置启用开关请求。
     *
     * @param enableRequest 启用开关请求
     */
    public void setEnableRequest(Boolean enableRequest) {
        this.enableRequest = enableRequest;
    }

    /**
     * 返回字段 {@code qpsTimeWindowMillSeconds}。
     */
    public Integer getQpsTimeWindowMillSeconds() {
        return qpsTimeWindowMillSeconds;
    }

    /**
     * 将 {@code qpsTimeWindowMillSeconds} 保存到字段 {@code qpsTimeWindowMillSeconds}。
     */
    public void setQpsTimeWindowMillSeconds(Integer qpsTimeWindowMillSeconds) {
        this.qpsTimeWindowMillSeconds = qpsTimeWindowMillSeconds;
    }
}
