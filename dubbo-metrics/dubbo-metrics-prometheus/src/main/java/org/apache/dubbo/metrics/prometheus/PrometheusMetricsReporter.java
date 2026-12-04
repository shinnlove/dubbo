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
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metrics.report.AbstractMetricsReporter;
import org.apache.dubbo.metrics.utils.MetricsSupportUtil;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import io.micrometer.core.instrument.MeterRegistry;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_METRICS_COLLECTOR_EXCEPTION;
import static org.apache.dubbo.common.constants.MetricsConstants.PROMETHEUS_DEFAULT_JOB_NAME;
import static org.apache.dubbo.common.constants.MetricsConstants.PROMETHEUS_DEFAULT_PUSH_INTERVAL;
import static org.apache.dubbo.common.constants.MetricsConstants.PROMETHEUS_PUSHGATEWAY_BASE_URL_KEY;
import static org.apache.dubbo.common.constants.MetricsConstants.PROMETHEUS_PUSHGATEWAY_ENABLED_KEY;
import static org.apache.dubbo.common.constants.MetricsConstants.PROMETHEUS_PUSHGATEWAY_JOB_KEY;
import static org.apache.dubbo.common.constants.MetricsConstants.PROMETHEUS_PUSHGATEWAY_PASSWORD_KEY;
import static org.apache.dubbo.common.constants.MetricsConstants.PROMETHEUS_PUSHGATEWAY_PUSH_INTERVAL_KEY;
import static org.apache.dubbo.common.constants.MetricsConstants.PROMETHEUS_PUSHGATEWAY_USERNAME_KEY;

/**
 * 运行指标采集中的报告器。
 * 承接 {@link org.apache.dubbo.metrics.report.AbstractMetricsReporter} 的约定。
 *
 * Metrics reporter for prometheus.
 */
public class PrometheusMetricsReporter extends AbstractMetricsReporter {

    /** 记录 PrometheusMetricsReporter 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(PrometheusMetricsReporter.class);

    /** 适配器。由 {@link #createAdapter} 更新，{@link #createAdapter} 读取。 */
    private final PrometheusClientAdapter adapter;

    /** 保存 {@link #getPushJobExecutor} 返回的值。 */
    private ScheduledExecutorService pushJobExecutor = null;

    /**
     * 使用URL、应用作用域模型 创建 {@code PrometheusMetricsReporter}。
     *
     * @param url 本次操作使用的 URL
     * @param applicationModel 应用作用域模型
     */
    public PrometheusMetricsReporter(URL url, ApplicationModel applicationModel) {
        super(url, applicationModel);
        this.adapter = createAdapter();
    }

    /**
     * 内部调用 {@link #schedulePushJob}。
     *
     * @see org.apache.dubbo.metrics.report.AbstractMetricsReporter#doInit
     */
    @Override
    public void doInit() {
        addMeterRegistry(adapter.getMeterRegistry());
        schedulePushJob();
    }

    /**
     * 读取响应。结果取自 {@code adapter.scrape()}。
     *
     * @see org.apache.dubbo.metrics.report.MetricsReporter#getResponse
     */
    @Override
    public String getResponse() {
        return adapter.scrape();
    }

    /**
     * 相关处理委托给 {@code adapter.setBasicAuth}。
     */
    private void schedulePushJob() {
        boolean pushEnabled = url.getParameter(PROMETHEUS_PUSHGATEWAY_ENABLED_KEY, false);
        if (pushEnabled) {
            String baseUrl = url.getParameter(PROMETHEUS_PUSHGATEWAY_BASE_URL_KEY);
            String job = url.getParameter(PROMETHEUS_PUSHGATEWAY_JOB_KEY, PROMETHEUS_DEFAULT_JOB_NAME);
            int pushInterval =
                    url.getParameter(PROMETHEUS_PUSHGATEWAY_PUSH_INTERVAL_KEY, PROMETHEUS_DEFAULT_PUSH_INTERVAL);
            String username = url.getParameter(PROMETHEUS_PUSHGATEWAY_USERNAME_KEY);
            String password = url.getParameter(PROMETHEUS_PUSHGATEWAY_PASSWORD_KEY);

            NamedThreadFactory threadFactory = new NamedThreadFactory("prometheus-push-job", true);
            pushJobExecutor = Executors.newScheduledThreadPool(1, threadFactory);

            Object pushGateway = adapter.createPushGateway(baseUrl);
            if (!StringUtils.isBlank(username)) {
                adapter.setBasicAuth(pushGateway, username, password);
            }

            pushJobExecutor.scheduleWithFixedDelay(
                    () -> push(pushGateway, job), pushInterval, pushInterval, TimeUnit.SECONDS);
        }
    }

    /**
     * 相关处理委托给 {@code pushJobExecutor.shutdownNow}。
     *
     * @see org.apache.dubbo.metrics.report.AbstractMetricsReporter#doDestroy
     */
    @Override
    public void doDestroy() {

        if (pushJobExecutor != null) {
            pushJobExecutor.shutdownNow();
        }
    }

    /**
     * 返回字段 {@code pushJobExecutor}。
     *
     * ut only
     */
    @Deprecated
    public ScheduledExecutorService getPushJobExecutor() {
        return pushJobExecutor;
    }

    /**
     * 相关处理委托给 {@code adapter.pushAdd}。
     */
    protected void push(Object pushGateway, String job) {
        try {
            resetIfSamplesChanged();
            adapter.pushAdd(pushGateway, job);
        } catch (IOException e) {
            logger.error(
                    COMMON_METRICS_COLLECTOR_EXCEPTION,
                    "",
                    "",
                    "Error occurred when pushing metrics to prometheus: ",
                    e);
        }
    }

    /**
     * 结果取自 {@code adapter.getMeterRegistry()}。
     *
     * ut only
     */
    @Deprecated
    public MeterRegistry getPrometheusRegistry() {
        return adapter.getMeterRegistry();
    }

    /**
     * 创建适配器。内部调用 {@link #tryCreateNewPrometheusClientAdapter}。
     */
    private PrometheusClientAdapter createAdapter() {
        PrometheusClientAdapter adapter = tryCreateNewPrometheusClientAdapter();
        if (adapter != null) {
            logger.info("Using new Prometheus client implementation.");
            return adapter;
        }
        adapter = tryCreateLegacyPrometheusClientAdapter();
        if (adapter != null) {
            logger.info("Using legacy Prometheus client implementation.");
            return adapter;
        }
        throw new IllegalStateException("No supported Prometheus client implementation found.");
    }

    /**
     * 相关处理委托给 {@code NewPrometheusClientAdapter.isAvailable}。
     */
    private PrometheusClientAdapter tryCreateNewPrometheusClientAdapter() {
        try {
            if (NewPrometheusClientAdapter.isAvailable()) {
                return new NewPrometheusClientAdapter();
            }
        } catch (NoClassDefFoundError ignored) {
            // The new Prometheus stack is only partially present. Treat it as unavailable
            // so that we can fall back to the legacy implementation or to NOP reporting.
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code LegacyPrometheusClientAdapter.isAvailable}。
     */
    private PrometheusClientAdapter tryCreateLegacyPrometheusClientAdapter() {
        try {
            if (LegacyPrometheusClientAdapter.isAvailable()) {
                return new LegacyPrometheusClientAdapter();
            }
        } catch (NoClassDefFoundError ignored) {
            // The legacy Prometheus stack is only partially present. Treat it as unavailable
            // so that factory-level fallback can downgrade to a NOP reporter.
        }
        return null;
    }

    /**
     * 运行指标采集的接口。实现者通过 {@code createPushGateway} 参与处理。
     */
    private interface PrometheusClientAdapter {

        /**
         * 实现 {@code getMeterRegistry} 时返回 {@code MeterRegistry} 类型的结果。
         */
        MeterRegistry getMeterRegistry();

        /**
         * 实现 {@code scrape} 时返回 {@code String} 类型的结果。
         */
        String scrape();

        /**
         * 实现 {@code createPushGateway} 时以基础URL为输入，返回 {@code Object} 类型的结果。
         *
         * @param baseUrl 基础URL
         */
        Object createPushGateway(String baseUrl);

        /**
         * 实现 {@code setBasicAuth} 时以{@code pushGateway}、{@code username}为输入。
         */
        void setBasicAuth(Object pushGateway, String username, String password);

        /**
         * 实现 {@code pushAdd} 时以{@code pushGateway}、{@code job}为输入。
         */
        void pushAdd(Object pushGateway, String job) throws IOException;
    }

    /**
     * 运行指标采集中的适配器。
     * 承接 {@link org.apache.dubbo.metrics.prometheus.PrometheusMetricsReporter.PrometheusClientAdapter} 的约定。
     */
    private static class LegacyPrometheusClientAdapter implements PrometheusClientAdapter {

        /** 注册中心。保存 {@link #getMeterRegistry} 返回的值。 */
        private final io.micrometer.prometheus.PrometheusMeterRegistry registry =
                new io.micrometer.prometheus.PrometheusMeterRegistry(io.micrometer.prometheus.PrometheusConfig.DEFAULT);

        /**
         * 判断可用状态条件是否成立。判定条件为 {@code MetricsSupportUtil.isSupportLegacyPrometheus()}。
         *
         * @return 条件是否成立
         */
        static boolean isAvailable() {
            return MetricsSupportUtil.isSupportLegacyPrometheus();
        }

        /**
         * 读取注册中心。
         *
         * @see org.apache.dubbo.metrics.prometheus.PrometheusMetricsReporter.PrometheusClientAdapter#getMeterRegistry
         */
        @Override
        public MeterRegistry getMeterRegistry() {
            return registry;
        }

        /**
         * 结果取自 {@code registry.scrape()}。
         *
         * @see org.apache.dubbo.metrics.prometheus.PrometheusMetricsReporter.PrometheusClientAdapter#scrape
         */
        @Override
        public String scrape() {
            return registry.scrape();
        }

        /**
         * 新建并返回 {@code io.prometheus.client.exporter.PushGateway}。
         *
         * @param baseUrl 基础URL
         * @see org.apache.dubbo.metrics.prometheus.PrometheusMetricsReporter.PrometheusClientAdapter#createPushGateway
         */
        @Override
        public Object createPushGateway(String baseUrl) {
            return new io.prometheus.client.exporter.PushGateway(baseUrl);
        }

        @Override
        public void setBasicAuth(Object pushGateway, String username, String password) {
            ((io.prometheus.client.exporter.PushGateway) pushGateway)
                    .setConnectionFactory(
                            new io.prometheus.client.exporter.BasicAuthHttpConnectionFactory(username, password));
        }

        /**
         * 相关处理委托给 {@code registry.getPrometheusRegistry}。
         *
         * @see org.apache.dubbo.metrics.prometheus.PrometheusMetricsReporter.PrometheusClientAdapter#pushAdd
         */
        @Override
        public void pushAdd(Object pushGateway, String job) throws IOException {
            ((io.prometheus.client.exporter.PushGateway) pushGateway).pushAdd(registry.getPrometheusRegistry(), job);
        }
    }

    /**
     * 运行指标采集中的适配器。
     * 承接 {@link org.apache.dubbo.metrics.prometheus.PrometheusMetricsReporter.PrometheusClientAdapter} 的约定。
     */
    private static class NewPrometheusClientAdapter implements PrometheusClientAdapter {

        /** 注册中心。保存 {@link #getMeterRegistry} 返回的值。 */
        private final io.micrometer.prometheusmetrics.PrometheusMeterRegistry registry =
                new io.micrometer.prometheusmetrics.PrometheusMeterRegistry(
                        io.micrometer.prometheusmetrics.PrometheusConfig.DEFAULT);

        /**
         * 判断可用状态条件是否成立。判定条件为 {@code MetricsSupportUtil.isSupportNewPrometheus()}。
         *
         * @return 条件是否成立
         */
        static boolean isAvailable() {
            return MetricsSupportUtil.isSupportNewPrometheus();
        }

        /**
         * 读取注册中心。
         *
         * @see org.apache.dubbo.metrics.prometheus.PrometheusMetricsReporter.PrometheusClientAdapter#getMeterRegistry
         */
        @Override
        public MeterRegistry getMeterRegistry() {
            return registry;
        }

        /**
         * 结果取自 {@code registry.scrape()}。
         *
         * @see org.apache.dubbo.metrics.prometheus.PrometheusMetricsReporter.PrometheusClientAdapter#scrape
         */
        @Override
        public String scrape() {
            return registry.scrape();
        }

        /**
         * 相关处理委托给 {@code io.prometheus.metrics.exporter.pushgateway.PushGateway.builder}。
         *
         * @param baseUrl 基础URL
         * @see org.apache.dubbo.metrics.prometheus.PrometheusMetricsReporter.PrometheusClientAdapter#createPushGateway
         */
        @Override
        public Object createPushGateway(String baseUrl) {
            return io.prometheus.metrics.exporter.pushgateway.PushGateway.builder()
                    .registry(registry.getPrometheusRegistry())
                    .address(baseUrl);
        }

        @Override
        public void setBasicAuth(Object pushGateway, String username, String password) {
            ((io.prometheus.metrics.exporter.pushgateway.PushGateway.Builder) pushGateway)
                    .basicAuth(username, password);
        }

        @Override
        public void pushAdd(Object pushGateway, String job) throws IOException {
            ((io.prometheus.metrics.exporter.pushgateway.PushGateway.Builder) pushGateway)
                    .job(job)
                    .build()
                    .pushAdd();
        }
    }
}
