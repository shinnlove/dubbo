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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.MetricsConfig;
import org.apache.dubbo.config.nested.AggregationConfig;
import org.apache.dubbo.config.nested.HistogramConfig;
import org.apache.dubbo.config.nested.PrometheusConfig;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractBuilder} 的约定。
 *
 * This is a builder for build {@link MetricsConfig}.
 */
public class MetricsBuilder extends AbstractBuilder<MetricsConfig, MetricsBuilder> {

    /** 协议。由 {@link #protocol} 更新的状态。 */
    private String protocol;

    /**
     * 由 {@link #enableJvm} 更新的状态。
     *
     * Enable jvm metrics when collecting.
     */
    private Boolean enableJvm;

    /**
     * 由 {@link #enableThreadPool} 更新的状态。
     *
     * Enable threadpool metrics when collecting.
     */
    private Boolean enableThreadpool;

    /**
     * 启用开关注册中心。由 {@link #enableRegistry} 更新的状态。
     *
     * Enable registry metrics.
     */
    private Boolean enableRegistry;

    /**
     * 启用开关元数据。由 {@link #enableMetadata} 更新的状态。
     *
     * Enable metadata metrics.
     */
    private Boolean enableMetadata;

    /**
     * 导出指标服务。由 {@link #exportMetricsService} 更新的状态。
     *
     * Export metrics service.
     */
    private Boolean exportMetricsService;

    /**
     * 启用开关指标初始化。由 {@link #enableMetricsInit} 更新的状态。
     *
     * Enable metrics init.
     */
    private Boolean enableMetricsInit;

    /**
     * 启用开关采集器同步。由 {@link #enableCollectorSync} 更新的状态。
     *
     * Enable collector sync.
     */
    private Boolean enableCollectorSync;

    /**
     * 由 {@link #collectorSyncPeriod} 更新的状态。
     *
     * Collector sync period.
     */
    private Integer collectorSyncPeriod;

    /**
     * 由 {@link #prometheus} 更新的状态。
     *
     * The prometheus metrics config
     */
    private PrometheusConfig prometheus;

    /**
     * 由 {@link #aggregation} 更新的状态。
     *
     * The metrics aggregation config
     */
    private AggregationConfig aggregation;

    /** 由 {@link #histogram} 更新的状态。 */
    private HistogramConfig histogram;

    /** 导出服务协议。由 {@link #exportServiceProtocol} 更新的状态。 */
    private String exportServiceProtocol;

    /** 导出服务端口。由 {@link #exportServicePort} 更新的状态。 */
    private Integer exportServicePort;

    /**
     * 由 {@link #useGlobalRegistry} 更新的状态。
     *
     * Decide whether to use the global registry of the micrometer.
     */
    private Boolean useGlobalRegistry;

    /**
     * 由 {@link #enableRpc} 更新的状态。
     *
     * Enable rpc metrics.
     */
    private Boolean enableRpc;

    /**
     * 由 {@link #rpcLevel} 更新的状态。
     *
     * The level of the metrics, the value can be "SERVICE", "METHOD", default is method.
     */
    private String rpcLevel;

    /**
     * 新建并返回 {@code MetricsBuilder}。
     */
    public static MetricsBuilder newBuilder() {
        return new MetricsBuilder();
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public MetricsBuilder protocol(String protocol) {
        this.protocol = protocol;
        return getThis();
    }

    /**
     * 将 {@code enableJvm} 保存到字段 {@code enableJvm}。
     */
    public MetricsBuilder enableJvm(Boolean enableJvm) {
        this.enableJvm = enableJvm;
        return getThis();
    }

    /**
     * 将 {@code enableThreadPool} 保存到字段 {@code enableThreadpool}。
     *
     * @param enableThreadPool 启用开关线程池
     */
    public MetricsBuilder enableThreadPool(Boolean enableThreadPool) {
        this.enableThreadpool = enableThreadPool;
        return getThis();
    }

    /**
     * 设置启用开关注册中心。
     *
     * @param enableRegistry 启用开关注册中心
     */
    public MetricsBuilder enableRegistry(Boolean enableRegistry) {
        this.enableRegistry = enableRegistry;
        return getThis();
    }

    /**
     * 设置启用开关元数据。
     *
     * @param enableMetadata 启用开关元数据
     */
    public MetricsBuilder enableMetadata(Boolean enableMetadata) {
        this.enableMetadata = enableMetadata;
        return getThis();
    }

    /**
     * 设置导出指标服务。
     *
     * @param exportMetricsService 导出指标服务
     */
    public MetricsBuilder exportMetricsService(Boolean exportMetricsService) {
        this.exportMetricsService = exportMetricsService;
        return getThis();
    }

    /**
     * 设置启用开关指标初始化。
     *
     * @param enableMetricsInit 启用开关指标初始化
     */
    public MetricsBuilder enableMetricsInit(Boolean enableMetricsInit) {
        this.enableMetricsInit = enableMetricsInit;
        return getThis();
    }

    /**
     * 设置启用开关采集器同步。
     *
     * @param enableCollectorSync 启用开关采集器同步
     */
    public MetricsBuilder enableCollectorSync(Boolean enableCollectorSync) {
        this.enableCollectorSync = enableCollectorSync;
        return getThis();
    }

    /**
     * 将 {@code collectorSyncPeriod} 保存到字段 {@code collectorSyncPeriod}。
     */
    public MetricsBuilder collectorSyncPeriod(Integer collectorSyncPeriod) {
        this.collectorSyncPeriod = collectorSyncPeriod;
        return getThis();
    }

    /**
     * 将 {@code prometheus} 保存到字段 {@code prometheus}。
     */
    public MetricsBuilder prometheus(PrometheusConfig prometheus) {
        this.prometheus = prometheus;
        return getThis();
    }

    /**
     * 将 {@code aggregation} 保存到字段 {@code aggregation}。
     */
    public MetricsBuilder aggregation(AggregationConfig aggregation) {
        this.aggregation = aggregation;
        return getThis();
    }

    /**
     * 将 {@code histogram} 保存到字段 {@code histogram}。
     */
    public MetricsBuilder histogram(HistogramConfig histogram) {
        this.histogram = histogram;
        return getThis();
    }

    /**
     * 设置导出服务协议。
     *
     * @param exportServiceProtocol 导出服务协议
     */
    public MetricsBuilder exportServiceProtocol(String exportServiceProtocol) {
        this.exportServiceProtocol = exportServiceProtocol;
        return getThis();
    }

    /**
     * 设置导出服务端口。
     *
     * @param exportServicePort 导出服务端口
     */
    public MetricsBuilder exportServicePort(Integer exportServicePort) {
        this.exportServicePort = exportServicePort;
        return getThis();
    }

    /**
     * 将 {@code useGlobalRegistry} 保存到字段 {@code useGlobalRegistry}。
     */
    public MetricsBuilder useGlobalRegistry(Boolean useGlobalRegistry) {
        this.useGlobalRegistry = useGlobalRegistry;
        return getThis();
    }

    /**
     * 将 {@code enableRpc} 保存到字段 {@code enableRpc}。
     */
    public MetricsBuilder enableRpc(Boolean enableRpc) {
        this.enableRpc = enableRpc;
        return getThis();
    }

    /**
     * 将 {@code rpcLevel} 保存到字段 {@code rpcLevel}。
     */
    public MetricsBuilder rpcLevel(String rpcLevel) {
        this.rpcLevel = rpcLevel;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code metrics.setProtocol}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public MetricsConfig build() {
        MetricsConfig metrics = new MetricsConfig();
        super.build(metrics);

        metrics.setProtocol(protocol);
        metrics.setEnableJvm(enableJvm);
        metrics.setEnableThreadpool(enableThreadpool);
        metrics.setEnableRegistry(enableRegistry);
        metrics.setEnableMetadata(enableMetadata);
        metrics.setExportMetricsService(exportMetricsService);
        metrics.setEnableMetricsInit(enableMetricsInit);
        metrics.setEnableCollectorSync(enableCollectorSync);
        metrics.setCollectorSyncPeriod(collectorSyncPeriod);
        metrics.setPrometheus(prometheus);
        metrics.setAggregation(aggregation);
        metrics.setHistogram(histogram);
        metrics.setExportServiceProtocol(exportServiceProtocol);
        metrics.setExportServicePort(exportServicePort);
        metrics.setUseGlobalRegistry(useGlobalRegistry);
        metrics.setEnableRpc(enableRpc);
        metrics.setRpcLevel(rpcLevel);
        return metrics;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected MetricsBuilder getThis() {
        return this;
    }
}
