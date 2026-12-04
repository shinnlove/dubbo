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
package org.apache.dubbo.metrics.otlp;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.MetricsConstants;
import org.apache.dubbo.config.MetricsConfig;
import org.apache.dubbo.config.nested.OtlpMetricConfig;
import org.apache.dubbo.metrics.report.AbstractMetricsReporter;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import io.micrometer.core.instrument.Clock;
import io.micrometer.registry.otlp.AggregationTemporality;
import io.micrometer.registry.otlp.OtlpConfig;
import io.micrometer.registry.otlp.OtlpMeterRegistry;

/**
 * 运行指标采集中的报告器。
 * 承接 {@link org.apache.dubbo.metrics.report.AbstractMetricsReporter} 的约定。
 *
 * Metrics reporter for Otlp.
 */
public class OtlpMetricsReporter extends AbstractMetricsReporter {

    /** 由 {@link #doDestroy} 关闭的{@code OtlpMeterRegistry}。 */
    private final OtlpMeterRegistry otlpMeterRegistry;

    /**
     * 使用URL、应用作用域模型 创建 {@code OtlpMetricsReporter}。
     *
     * @param url 本次操作使用的 URL
     * @param applicationModel 应用作用域模型
     */
    public OtlpMetricsReporter(final URL url, ApplicationModel applicationModel) {
        super(url, applicationModel);
        Optional<MetricsConfig> configOptional =
                applicationModel.getApplicationConfigManager().getMetrics();
        // If no specific metrics type is configured and there is no Prometheus dependency in the dependencies.
        MetricsConfig metricsConfig = configOptional.orElse(new MetricsConfig(applicationModel));
        OtlpMetricConfig otlpMetricConfig = metricsConfig.getOtlp();
        // check protocol whether is otlp
        if (otlpMetricConfig == null || !MetricsConstants.PROTOCOL_OTLP.equals(metricsConfig.getProtocol())) {
            throw new IllegalStateException(
                    "Otlp metrics reporter config is required oltp protocol but real does not match.");
        }

        OtlpConfig config = new OtlpWrapperConfig(otlpMetricConfig, applicationModel);
        this.otlpMeterRegistry = new OtlpMeterRegistry(config, Clock.SYSTEM);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code addMeterRegistry(this.otlpMeterRegistry)}。
     *
     * @see org.apache.dubbo.metrics.report.AbstractMetricsReporter#doInit
     */
    @Override
    public void doInit() {
        addMeterRegistry(this.otlpMeterRegistry);
    }

    /**
     * 读取响应。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.metrics.report.MetricsReporter#getResponse
     */
    @Override
    public String getResponse() {
        return null;
    }

    /**
     * 执行期间关闭 {@code this.otlpMeterRegistry}。
     *
     * @see org.apache.dubbo.metrics.report.AbstractMetricsReporter#doDestroy
     */
    @Override
    public void doDestroy() {
        if (this.otlpMeterRegistry != null) {
            this.otlpMeterRegistry.close();
        }
    }

    /**
     * 运行指标采集中的 {@code OtlpWrapperConfig}。承接 {@code OtlpConfig} 的约定。
     */
    public static class OtlpWrapperConfig implements OtlpConfig {

        /** 在 {@link #url} 中通过 {@code getEndpoint} 访问的 {@code OtlpMetricConfig}。 */
        private final OtlpMetricConfig otlpMetricConfig;

        /** 应用作用域模型。 */
        private final ApplicationModel applicationModel;

        /**
         * 构造时保存{@code otlpMetricConfig}、应用作用域模型。
         *
         * @param applicationModel 应用作用域模型
         */
        public OtlpWrapperConfig(OtlpMetricConfig otlpMetricConfig, ApplicationModel applicationModel) {
            this.otlpMetricConfig = otlpMetricConfig;
            this.applicationModel = applicationModel;
        }

        /**
         * 结果取自 {@code OtlpConfig.DEFAULT.get(key)}。
         *
         * @param key 键
         */
        @Override
        public String get(String key) {
            // just use default value
            return OtlpConfig.DEFAULT.get(key);
        }

        /**
         * {@code this.otlpMetricConfig.getEndpoint() == null} 成立时返回 {@code OtlpConfig.super.url()}。
         * 相关处理委托给 {@code this.otlpMetricConfig.getEndpoint}。
         */
        @Override
        public String url() {
            if (this.otlpMetricConfig.getEndpoint() == null) {
                return OtlpConfig.super.url();
            }
            return this.otlpMetricConfig.getEndpoint();
        }

        /**
         * {@code this.otlpMetricConfig.getStep() == null} 成立时返回 {@code OtlpConfig.super.step()}。
         * 相关处理委托给 {@code this.otlpMetricConfig.getStep}。
         */
        @Override
        public Duration step() {
            if (this.otlpMetricConfig.getStep() == null) {
                return OtlpConfig.super.step();
            }
            return this.otlpMetricConfig.getStep();
        }

        /**
         * 相关处理委托给 {@code this.otlpMetricConfig.getResourceAttributes}。
         */
        @Override
        public Map<String, String> resourceAttributes() {
            Map<String, String> resourceAttributes = this.otlpMetricConfig.getResourceAttributes();
            if (resourceAttributes == null) {
                resourceAttributes = OtlpConfig.super.resourceAttributes();
            }
            // set service.name
            resourceAttributes.computeIfAbsent("service.name", (key) -> getApplicationName());
            return resourceAttributes;
        }

        /**
         * 结果取自 {@code OtlpConfig.super.aggregationTemporality()}。
         */
        @Override
        public AggregationTemporality aggregationTemporality() {
            return OtlpConfig.super.aggregationTemporality();
        }

        /**
         * 相关处理委托给 {@code this.otlpMetricConfig.getHeaders}。
         */
        @Override
        public Map<String, String> headers() {
            Map<String, String> headers = this.otlpMetricConfig.getHeaders();
            if (headers == null) {
                headers = OtlpConfig.super.headers();
            }
            return headers;
        }

        /**
         * 结果取自 {@code this.otlpMetricConfig.getBaseTimeUnit()}。
         */
        @Override
        public TimeUnit baseTimeUnit() {
            return this.otlpMetricConfig.getBaseTimeUnit();
        }

        /**
         * 读取应用名称。结果取自 {@code this.applicationModel.getApplicationName()}。
         *
         * @return 应用名称
         */
        private String getApplicationName() {
            return this.applicationModel.getApplicationName();
        }
    }
}
