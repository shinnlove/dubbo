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
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Dubbo 配置中的 {@code ExporterConfig}。承接 {@code Serializable} 的约定。
 *
 * Configuration for the exporter.
 */
public class ExporterConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -559392305178067845L;

    /**
     * 由 {@link #setZipkinConfig} 更新，{@link #getZipkinConfig} 读取。
     *
     * Configuration for the Zipkin.
     */
    @Nested
    private ZipkinConfig zipkinConfig;

    /**
     * 由 {@link #setOtlpConfig} 更新，{@link #getOtlpConfig} 读取。
     *
     * Configuration for the OTLP.
     */
    @Nested
    private OtlpConfig otlpConfig;

    /**
     * 返回字段 {@code zipkinConfig}。
     */
    public ZipkinConfig getZipkinConfig() {
        return zipkinConfig;
    }

    /**
     * 将 {@code zipkinConfig} 保存到字段 {@code zipkinConfig}。
     */
    public void setZipkinConfig(ZipkinConfig zipkinConfig) {
        this.zipkinConfig = zipkinConfig;
    }

    /**
     * 返回字段 {@code otlpConfig}。
     */
    public OtlpConfig getOtlpConfig() {
        return otlpConfig;
    }

    /**
     * 将 {@code otlpConfig} 保存到字段 {@code otlpConfig}。
     */
    public void setOtlpConfig(OtlpConfig otlpConfig) {
        this.otlpConfig = otlpConfig;
    }

    /**
     * Dubbo 配置中的 {@code ZipkinConfig}。承接 {@code Serializable} 的约定。
     */
    public static class ZipkinConfig implements Serializable {

        /**
         * 端点。由 {@link #setEndpoint} 更新，{@link #getEndpoint} 读取。
         *
         * URL to the Zipkin API.
         */
        private String endpoint;

        /**
         * 由 {@link #setConnectTimeout} 更新，{@link #getConnectTimeout} 读取。
         *
         * Connection timeout for requests to Zipkin. (seconds)
         */
        private Duration connectTimeout = Duration.ofSeconds(1);

        /**
         * 读超时时间。由 {@link #setReadTimeout} 更新，{@link #getReadTimeout} 读取。
         *
         * Read timeout for requests to Zipkin. (seconds)
         */
        private Duration readTimeout = Duration.ofSeconds(10);

        public ZipkinConfig() {}

        /**
         * 构造时保存端点。
         *
         * @param endpoint 端点
         */
        public ZipkinConfig(String endpoint) {
            this.endpoint = endpoint;
        }

        /**
         * 构造时保存端点、{@code connectTimeout}、读超时时间。
         *
         * @param endpoint 端点
         * @param readTimeout 读超时时间
         */
        public ZipkinConfig(String endpoint, Duration connectTimeout, Duration readTimeout) {
            this.endpoint = endpoint;
            this.connectTimeout = connectTimeout;
            this.readTimeout = readTimeout;
        }

        /**
         * 读取端点。
         *
         * @return 端点
         */
        public String getEndpoint() {
            return endpoint;
        }

        /**
         * 设置端点。
         *
         * @param endpoint 端点
         */
        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        /**
         * 返回字段 {@code connectTimeout}。
         */
        public Duration getConnectTimeout() {
            return connectTimeout;
        }

        /**
         * 将 {@code connectTimeout} 保存到字段 {@code connectTimeout}。
         */
        public void setConnectTimeout(Duration connectTimeout) {
            this.connectTimeout = connectTimeout;
        }

        /**
         * 读取读超时时间。
         *
         * @return 读超时时间
         */
        public Duration getReadTimeout() {
            return readTimeout;
        }

        /**
         * 设置读超时时间。
         *
         * @param readTimeout 读超时时间
         */
        public void setReadTimeout(Duration readTimeout) {
            this.readTimeout = readTimeout;
        }
    }

    /**
     * Dubbo 配置中的 {@code OtlpConfig}。承接 {@code Serializable} 的约定。
     */
    public static class OtlpConfig implements Serializable {

        /**
         * 端点。由 {@link #setEndpoint} 更新，{@link #getEndpoint} 读取。
         *
         * URL to the Otlp API.
         */
        private String endpoint;

        /**
         * 超时时间。由 {@link #setTimeout} 更新，{@link #getTimeout} 读取。
         *
         * The maximum time to wait for the collector to process an exported batch of spans. (seconds)
         */
        private Duration timeout = Duration.ofSeconds(10);

        /**
         * 由 {@link #setCompressionMethod} 更新，{@link #getCompressionMethod} 读取。
         *
         * The method used to compress payloads. If unset, compression is disabled. Currently
         * supported compression methods include "gzip" and "none".
         */
        private String compressionMethod = "none";

        /** 首部集合的索引，映射类型为 {@code Map<String, String>}。 */
        private Map<String, String> headers = new HashMap<>();

        public OtlpConfig() {}

        /**
         * 构造时保存端点。
         *
         * @param endpoint 端点
         */
        public OtlpConfig(String endpoint) {
            this.endpoint = endpoint;
        }

        /**
         * 构造时保存端点、超时时间。
         *
         * @param endpoint 端点
         * @param timeout 超时时间
         */
        public OtlpConfig(String endpoint, Duration timeout) {
            this.endpoint = endpoint;
            this.timeout = timeout;
        }

        /**
         * 构造时保存端点、超时时间、{@code compressionMethod}。
         *
         * @param endpoint 端点
         * @param timeout 超时时间
         */
        public OtlpConfig(String endpoint, Duration timeout, String compressionMethod) {
            this.endpoint = endpoint;
            this.timeout = timeout;
            this.compressionMethod = compressionMethod;
        }

        /**
         * 读取端点。
         *
         * @return 端点
         */
        public String getEndpoint() {
            return endpoint;
        }

        /**
         * 设置端点。
         *
         * @param endpoint 端点
         */
        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        /**
         * 读取超时时间。
         *
         * @return 超时时间
         */
        public Duration getTimeout() {
            return timeout;
        }

        /**
         * 设置超时时间。
         *
         * @param timeout 超时时间
         */
        public void setTimeout(Duration timeout) {
            this.timeout = timeout;
        }

        /**
         * 返回字段 {@code compressionMethod}。
         */
        public String getCompressionMethod() {
            return compressionMethod;
        }

        /**
         * 将 {@code compressionMethod} 保存到字段 {@code compressionMethod}。
         */
        public void setCompressionMethod(String compressionMethod) {
            this.compressionMethod = compressionMethod;
        }

        /**
         * 读取首部集合。
         *
         * @return 首部集合
         */
        public Map<String, String> getHeaders() {
            return headers;
        }

        /**
         * 设置首部集合。
         *
         * @param headers 首部集合
         */
        public void setHeaders(Map<String, String> headers) {
            this.headers = headers;
        }
    }
}
