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

/**
 * Dubbo 配置中的 {@code PrometheusConfig}。承接 {@code Serializable} 的约定。
 *
 * Configuration for the prometheus.
 */
public class PrometheusConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 2238807632335823129L;

    /**
     * 导出句柄。由 {@link #setExporter} 更新，{@link #getExporter} 读取。
     *
     * Prometheus exporter configuration
     */
    @Nested
    private Exporter exporter;

    /**
     * 由 {@link #setPushgateway} 更新，{@link #getPushgateway} 读取。
     *
     * Prometheus push gateway configuration
     */
    @Nested
    private Pushgateway pushgateway;

    /**
     * 读取导出句柄。
     *
     * @return 导出句柄
     */
    public Exporter getExporter() {
        return exporter;
    }

    /**
     * 设置导出句柄。
     *
     * @param exporter 导出句柄
     */
    public void setExporter(Exporter exporter) {
        this.exporter = exporter;
    }

    /**
     * 返回字段 {@code pushgateway}。
     */
    public Pushgateway getPushgateway() {
        return pushgateway;
    }

    /**
     * 将 {@code pushgateway} 保存到字段 {@code pushgateway}。
     */
    public void setPushgateway(Pushgateway pushgateway) {
        this.pushgateway = pushgateway;
    }

    /**
     * Dubbo 配置中的 {@code Exporter}。承接 {@code Serializable} 的约定。
     */
    public static class Exporter implements Serializable {

        /**
         * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
         *
         * Enable prometheus exporter
         */
        private Boolean enabled;

        /**
         * 启用开关HTTP服务发现。
         * 由 {@link #setEnableHttpServiceDiscovery} 更新，{@link #getEnableHttpServiceDiscovery} 读取。
         *
         * Enable http service discovery for prometheus
         */
        private Boolean enableHttpServiceDiscovery;

        /**
         * HTTP服务发现URL。
         * 由 {@link #setHttpServiceDiscoveryUrl} 更新，{@link #getHttpServiceDiscoveryUrl} 读取。
         *
         * Http service discovery url
         */
        private String httpServiceDiscoveryUrl;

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
         * 读取启用开关HTTP服务发现。
         *
         * @return 启用开关HTTP服务发现
         */
        public Boolean getEnableHttpServiceDiscovery() {
            return enableHttpServiceDiscovery;
        }

        /**
         * 设置启用开关HTTP服务发现。
         *
         * @param enableHttpServiceDiscovery 启用开关HTTP服务发现
         */
        public void setEnableHttpServiceDiscovery(Boolean enableHttpServiceDiscovery) {
            this.enableHttpServiceDiscovery = enableHttpServiceDiscovery;
        }

        /**
         * 读取HTTP服务发现URL。
         *
         * @return HTTP服务发现URL
         */
        public String getHttpServiceDiscoveryUrl() {
            return httpServiceDiscoveryUrl;
        }

        /**
         * 设置HTTP服务发现URL。
         *
         * @param httpServiceDiscoveryUrl HTTP服务发现URL
         */
        public void setHttpServiceDiscoveryUrl(String httpServiceDiscoveryUrl) {
            this.httpServiceDiscoveryUrl = httpServiceDiscoveryUrl;
        }
    }

    /**
     * Dubbo 配置中的 {@code Pushgateway}。承接 {@code Serializable} 的约定。
     */
    public static class Pushgateway implements Serializable {

        /**
         * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
         *
         * Enable publishing via a Prometheus Pushgateway
         */
        private Boolean enabled;

        /**
         * 基础URL。由 {@link #setBaseUrl} 更新，{@link #getBaseUrl} 读取。
         *
         * Base URL for the Pushgateway
         */
        private String baseUrl;

        /**
         * 由 {@link #setUsername} 更新，{@link #getUsername} 读取。
         *
         * Login user of the Prometheus Pushgateway
         */
        private String username;

        /**
         * 由 {@link #setPassword} 更新，{@link #getPassword} 读取。
         *
         * Login password of the Prometheus Pushgateway
         */
        private String password;

        /**
         * 由 {@link #setPushInterval} 更新，{@link #getPushInterval} 读取。
         *
         * Frequency with which to push metrics
         */
        private Integer pushInterval;

        /**
         * 由 {@link #setJob} 更新，{@link #getJob} 读取。
         *
         * Job identifier for this application instance
         */
        private String job;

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
         * 读取基础URL。
         *
         * @return 基础URL
         */
        public String getBaseUrl() {
            return baseUrl;
        }

        /**
         * 设置基础URL。
         *
         * @param baseUrl 基础URL
         */
        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        /**
         * 返回字段 {@code username}。
         */
        public String getUsername() {
            return username;
        }

        /**
         * 将 {@code username} 保存到字段 {@code username}。
         */
        public void setUsername(String username) {
            this.username = username;
        }

        /**
         * 返回字段 {@code password}。
         */
        public String getPassword() {
            return password;
        }

        /**
         * 将 {@code password} 保存到字段 {@code password}。
         */
        public void setPassword(String password) {
            this.password = password;
        }

        /**
         * 返回字段 {@code pushInterval}。
         */
        public Integer getPushInterval() {
            return pushInterval;
        }

        /**
         * 将 {@code pushInterval} 保存到字段 {@code pushInterval}。
         */
        public void setPushInterval(Integer pushInterval) {
            this.pushInterval = pushInterval;
        }

        /**
         * 返回字段 {@code job}。
         */
        public String getJob() {
            return job;
        }

        /**
         * 将 {@code job} 保存到字段 {@code job}。
         */
        public void setJob(String job) {
            this.job = job;
        }
    }
}
