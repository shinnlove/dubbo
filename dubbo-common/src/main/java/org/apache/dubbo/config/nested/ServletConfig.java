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
 * Dubbo 配置中的 {@code ServletConfig}。承接 {@code Serializable} 的约定。
 */
public class ServletConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1091478303358670173L;

    /**
     * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
     *
     * Whether to enable servlet support, requests are transport through the servlet container
     * <p>The default value is false.
     */
    private Boolean enabled;

    /**
     * 由 {@link #setMaxConcurrentStreams} 更新，{@link #getMaxConcurrentStreams} 读取。
     *
     * Maximum concurrent streams.
     * <p>For HTTP/2
     * <p>Note that the default value for tomcat is 20. Highly recommended to change it to {@link Integer#MAX_VALUE}
     * <p>If set to zero or a negative number, the actual value will be set to {@link Integer#MAX_VALUE}.
     */
    private Integer maxConcurrentStreams;

    /**
     * The URL patterns that the servlet filter will be registered for.
     * <p>The default value is '/*'.
     */
    /** 由 {@link #setFilterUrlPatterns} 更新，{@link #getFilterUrlPatterns} 读取。 */
    private String[] filterUrlPatterns;

    /**
     * 过滤器顺序。由 {@link #setFilterOrder} 更新，{@link #getFilterOrder} 读取。
     *
     * The order of the servlet filter.
     * <p>The default value is -1000000.
     */
    private Integer filterOrder;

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
     * 返回字段 {@code maxConcurrentStreams}。
     */
    public Integer getMaxConcurrentStreams() {
        return maxConcurrentStreams;
    }

    /**
     * 将 {@code maxConcurrentStreams} 保存到字段 {@code maxConcurrentStreams}。
     */
    public void setMaxConcurrentStreams(Integer maxConcurrentStreams) {
        this.maxConcurrentStreams = maxConcurrentStreams;
    }

    /**
     * 返回字段 {@code filterUrlPatterns}。
     */
    public String[] getFilterUrlPatterns() {
        return filterUrlPatterns;
    }

    /**
     * 将 {@code filterUrlPatterns} 保存到字段 {@code filterUrlPatterns}。
     */
    public void setFilterUrlPatterns(String[] filterUrlPatterns) {
        this.filterUrlPatterns = filterUrlPatterns;
    }

    /**
     * 读取过滤器顺序。
     *
     * @return 过滤器顺序
     */
    public Integer getFilterOrder() {
        return filterOrder;
    }

    /**
     * 设置过滤器顺序。
     *
     * @param filterOrder 过滤器顺序
     */
    public void setFilterOrder(Integer filterOrder) {
        this.filterOrder = filterOrder;
    }
}
