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
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Dubbo 配置中的 {@code OtlpMetricConfig}。承接 {@code Serializable} 的约定。
 */
public class OtlpMetricConfig implements Serializable {

    /**
     * 端点。由 {@link #setUrl} 更新，{@link #getEndpoint} 读取。
     *
     * URI of the OLTP server.
     */
    private String endpoint;

    /**
     * 资源属性集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * Monitored resource's attributes.
     */
    private Map<String, String> resourceAttributes;

    /**
     * 首部集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * Headers for the exported metrics.
     */
    private Map<String, String> headers;

    /**
     * 由 {@link #setBaseTimeUnit} 更新，{@link #getBaseTimeUnit} 读取。
     *
     * Time unit for exported metrics.
     */
    private TimeUnit baseTimeUnit = TimeUnit.MILLISECONDS;

    /**
     * 由 {@link #setStep} 更新，{@link #getStep} 读取。
     *
     * Intervals for pushing metrics
     */
    private Duration step;

    /**
     * 读取端点。
     *
     * @return 端点
     */
    public String getEndpoint() {
        return this.endpoint;
    }

    /**
     * 设置端点。
     *
     * @param endpoint 端点
     */
    public void setUrl(String endpoint) {
        this.endpoint = endpoint;
    }

    /**
     * 读取资源属性集合。
     *
     * @return 资源属性集合
     */
    public Map<String, String> getResourceAttributes() {
        return this.resourceAttributes;
    }

    /**
     * 设置资源属性集合。
     *
     * @param resourceAttributes 资源属性集合
     */
    public void setResourceAttributes(Map<String, String> resourceAttributes) {
        this.resourceAttributes = resourceAttributes;
    }

    /**
     * 读取首部集合。
     *
     * @return 首部集合
     */
    public Map<String, String> getHeaders() {
        return this.headers;
    }

    /**
     * 设置首部集合。
     *
     * @param headers 首部集合
     */
    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    /**
     * 返回字段 {@code baseTimeUnit}。
     */
    public TimeUnit getBaseTimeUnit() {
        return this.baseTimeUnit;
    }

    /**
     * 将 {@code baseTimeUnit} 保存到字段 {@code baseTimeUnit}。
     */
    public void setBaseTimeUnit(TimeUnit baseTimeUnit) {
        this.baseTimeUnit = baseTimeUnit;
    }

    /**
     * 返回字段 {@code step}。
     */
    public Duration getStep() {
        return this.step;
    }

    /**
     * 将 {@code step} 保存到字段 {@code step}。
     */
    public void setStep(Duration step) {
        this.step = step;
    }
}
