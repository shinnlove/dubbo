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
package org.apache.dubbo.metrics.prometheus;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.metrics.report.AbstractMetricsReporterFactory;
import org.apache.dubbo.metrics.report.MetricsReporter;
import org.apache.dubbo.rpc.model.ApplicationModel;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;

/**
 * 在 Dubbo SPI 配置中以 {@code prometheus} 登记到 {@link org.apache.dubbo.metrics.report.MetricsReporterFactory}。
 * 所在模块负责运行指标采集。
 *
 * MetricsReporterFactory to create PrometheusMetricsReporter.
 */
public class PrometheusMetricsReporterFactory extends AbstractMetricsReporterFactory {

    /** 记录 PrometheusMetricsReporterFactory 的运行日志。 */
    private final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(PrometheusMetricsReporterFactory.class);

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public PrometheusMetricsReporterFactory(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 创建指标报告器。内部调用 {@link #dependenciesNotFound}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.metrics.report.MetricsReporterFactory#createMetricsReporter
     */
    @Override
    public MetricsReporter createMetricsReporter(URL url) {
        try {
            return new PrometheusMetricsReporter(url, getApplicationModel());
        } catch (NoClassDefFoundError ncde) {
            String msg = ncde.getMessage();
            if (dependenciesNotFound(msg)) {
                logger.error(
                        INTERNAL_ERROR,
                        "",
                        "",
                        "Failed to load class \"org.apache.dubbo.metrics.prometheus.PrometheusMetricsReporter\".",
                        ncde);
                logger.error(
                        INTERNAL_ERROR,
                        "",
                        "",
                        "Defaulting to no-operation (NOP) metricsReporter implementation",
                        ncde);
                logger.error(
                        INTERNAL_ERROR,
                        "",
                        "",
                        "Introduce the micrometer-core package to use the ability of metrics",
                        ncde);
                return new NopPrometheusMetricsReporter();
            } else {
                logger.error(INTERNAL_ERROR, "", "", "Failed to instantiate PrometheusMetricsReporter", ncde);
                throw ncde;
            }
        } catch (IllegalStateException ise) {
            logger.error(INTERNAL_ERROR, "", "", "Failed to initialize PrometheusMetricsReporter", ise);
            return new NopPrometheusMetricsReporter();
        }
    }

    /**
     * 消息为空时返回 {@code false}。相关处理委托给 {@code msg.contains}。
     *
     * @param msg 消息
     * @return 条件是否成立
     */
    private static boolean dependenciesNotFound(String msg) {
        if (msg == null) {
            return false;
        }
        if (msg.contains("io/micrometer/core/instrument/composite/CompositeMeterRegistry")) {
            return true;
        }
        if (msg.contains("io.micrometer.core.instrument.composite.CompositeMeterRegistry")) {
            return true;
        }
        return msg.contains("io/micrometer/prometheus/")
                || msg.contains("io.micrometer.prometheus.")
                || msg.contains("io/micrometer/prometheusmetrics/")
                || msg.contains("io.micrometer.prometheusmetrics.")
                || msg.contains("io/prometheus/client/exporter/")
                || msg.contains("io.prometheus.client.exporter.")
                || msg.contains("io/prometheus/metrics/exporter/pushgateway/")
                || msg.contains("io.prometheus.metrics.exporter.pushgateway.");
    }
}
