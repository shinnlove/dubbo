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

import org.apache.dubbo.config.support.Nested;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Dubbo 配置中的 {@code BaggageConfig}。承接 {@code Serializable} 的约定。
 *
 * Configuration for the baggage.
 */
public class BaggageConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -4750259290735346439L;

    /**
     * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
     *
     * Whether baggage is enabled or not.
     */
    private Boolean enabled = true;

    /**
     * 由 {@link #setCorrelation} 更新，{@link #getCorrelation} 读取。
     *
     * Correlation configuration.
     */
    @Nested
    private Correlation correlation = new Correlation();

    /**
     * 远端字段集合。由 {@link #setRemoteFields} 更新，{@link #getRemoteFields} 读取。
     *
     * List of fields that are referenced the same in-process as it is on the wire.
     * For example, the field "x-vcap-request-id" would be set as-is including the
     * prefix.
     */
    private List<String> remoteFields = new ArrayList<>();

    public BaggageConfig() {}

    /**
     * 构造时保存启用标志。
     *
     * @param enabled 启用标志
     */
    public BaggageConfig(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 构造时保存启用标志、{@code correlation}、远端字段集合。
     *
     * @param enabled 启用标志
     * @param remoteFields 远端字段集合
     */
    public BaggageConfig(Boolean enabled, Correlation correlation, List<String> remoteFields) {
        this.enabled = enabled;
        this.correlation = correlation;
        this.remoteFields = remoteFields;
    }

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
     * 返回字段 {@code correlation}。
     */
    public Correlation getCorrelation() {
        return correlation;
    }

    /**
     * 将 {@code correlation} 保存到字段 {@code correlation}。
     */
    public void setCorrelation(Correlation correlation) {
        this.correlation = correlation;
    }

    /**
     * 读取远端字段集合。
     *
     * @return 远端字段集合
     */
    public List<String> getRemoteFields() {
        return remoteFields;
    }

    /**
     * 设置远端字段集合。
     *
     * @param remoteFields 远端字段集合
     */
    public void setRemoteFields(List<String> remoteFields) {
        this.remoteFields = remoteFields;
    }

    /**
     * Dubbo 配置中的 {@code Correlation}。承接 {@code Serializable} 的约定。
     */
    public static class Correlation implements Serializable {

        /**
         * 启用标志。由 {@link #setEnabled} 更新，{@link #isEnabled} 读取。
         *
         * Whether to enable correlation of the baggage context with logging contexts.
         */
        private boolean enabled = true;

        /**
         * 字段集合。由 {@link #setFields} 更新，{@link #getFields} 读取。
         *
         * List of fields that should be correlated with the logging context. That
         * means that these fields would end up as key-value pairs in e.g. MDC.
         */
        private List<String> fields = new ArrayList<>();

        public Correlation() {}

        /**
         * 构造时保存启用标志。
         *
         * @param enabled 启用标志
         */
        public Correlation(boolean enabled) {
            this.enabled = enabled;
        }

        /**
         * 构造时保存启用标志、字段集合。
         *
         * @param enabled 启用标志
         * @param fields 字段集合
         */
        public Correlation(boolean enabled, List<String> fields) {
            this.enabled = enabled;
            this.fields = fields;
        }

        /**
         * 读取启用标志。
         *
         * @return 条件是否成立
         */
        public boolean isEnabled() {
            return this.enabled;
        }

        /**
         * 设置启用标志。
         *
         * @param enabled 启用标志
         */
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        /**
         * 读取字段集合。
         *
         * @return 字段集合
         */
        public List<String> getFields() {
            return this.fields;
        }

        /**
         * 设置字段集合。
         *
         * @param fields 字段集合
         */
        public void setFields(List<String> fields) {
            this.fields = fields;
        }
    }
}
