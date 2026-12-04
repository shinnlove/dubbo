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
package org.apache.dubbo.config;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.UrlUtils;
import org.apache.dubbo.config.nested.AggregationConfig;
import org.apache.dubbo.config.nested.HistogramConfig;
import org.apache.dubbo.config.nested.OtlpMetricConfig;
import org.apache.dubbo.config.nested.PrometheusConfig;
import org.apache.dubbo.config.support.Nested;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.HashMap;
import java.util.Map;

/**
 * Dubbo 配置中的 {@code MetricsConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractConfig} 的约定。
 *
 * Configuration for the metrics.
 */
public class MetricsConfig extends AbstractConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -9089919311611546383L;

    /**
     * 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。
     *
     * Protocol used for metrics.
     */
    private String protocol;

    /**
     * 由 {@link #setEnableJvm} 更新，{@link #getEnableJvm} 读取。
     *
     * Whether to enable JVM metrics collection.
     */
    private Boolean enableJvm;

    /**
     * 由 {@link #setEnableThreadpool} 更新，{@link #getEnableThreadpool} 读取。
     *
     * Whether to enable thread pool metrics collection.
     */
    private Boolean enableThreadpool;

    /**
     * 启用开关注册中心。由 {@link #setEnableRegistry} 更新，{@link #getEnableRegistry} 读取。
     *
     * Whether to enable registry metrics collection.
     */
    private Boolean enableRegistry;

    /**
     * 启用开关元数据。由 {@link #setEnableMetadata} 更新，{@link #getEnableMetadata} 读取。
     *
     * Whether to enable metadata metrics collection.
     */
    private Boolean enableMetadata;

    /**
     * 导出指标服务。
     * 由 {@link #setExportMetricsService} 更新，{@link #getExportMetricsService} 读取。
     *
     * Whether to export metrics service.
     */
    private Boolean exportMetricsService;

    /**
     * 启用开关Netty。由 {@link #setEnableNetty} 更新，{@link #getEnableNetty} 读取。
     *
     * Whether to enable Netty metrics collection.
     */
    private Boolean enableNetty;

    /**
     * 启用开关指标初始化。
     * 由 {@link #setEnableMetricsInit} 更新，{@link #getEnableMetricsInit} 读取。
     *
     * Whether to enable metrics initialization.
     */
    private Boolean enableMetricsInit;

    /**
     * 启用开关采集器同步。
     * 由 {@link #setEnableCollectorSync} 更新，{@link #getEnableCollectorSync} 读取。
     *
     * Whether to enable collector synchronization.
     */
    private Boolean enableCollectorSync;

    /**
     * 由 {@link #setCollectorSyncPeriod} 更新，{@link #getCollectorSyncPeriod} 读取。
     *
     * Collector synchronization period.
     */
    private Integer collectorSyncPeriod;

    /**
     * 由 {@link #setPrometheus} 更新，{@link #getPrometheus} 读取。
     *
     * Configuration for Prometheus metrics collection.
     */
    @Nested
    private PrometheusConfig prometheus;

    /**
     * 由 {@link #setAggregation} 更新，{@link #getAggregation} 读取。
     *
     * Configuration for metrics aggregation.
     */
    @Nested
    private AggregationConfig aggregation;

    /**
     * 由 {@link #setHistogram} 更新，{@link #getHistogram} 读取。
     *
     * Configuration for metrics histogram.
     */
    @Nested
    private HistogramConfig histogram;

    /**
     * 导出服务协议。
     * 由 {@link #setExportServiceProtocol} 更新，{@link #getExportServiceProtocol} 读取。
     *
     * Protocol used for metrics collection and export.
     */
    private String exportServiceProtocol;

    /**
     * 导出服务端口。
     * 由 {@link #setExportServicePort} 更新，{@link #getExportServicePort} 读取。
     *
     * Port used for exporting metrics services.
     */
    private Integer exportServicePort;

    /**
     * 由 {@link #setUseGlobalRegistry} 更新，{@link #getUseGlobalRegistry} 读取。
     *
     * Decide whether to use the global registry of Micrometer.
     */
    private Boolean useGlobalRegistry;

    /**
     * 由 {@link #setEnableRpc} 更新，{@link #getEnableRpc} 读取。
     *
     * Whether to enable RPC (Remote Procedure Call) metrics collection.
     */
    private Boolean enableRpc;

    /**
     * 由 {@link #setRpcLevel} 更新，{@link #getRpcLevel} 读取。
     *
     * The level of metrics collection, which can be "SERVICE" or "METHOD". The default is "METHOD".
     */
    private String rpcLevel;

    /**
     * 由 {@link #setOtlp} 更新，{@link #getOtlp} 读取。
     *
     * Configuration for the metrics exporter.
     */
    @Nested
    private OtlpMetricConfig otlp;

    public MetricsConfig() {}

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public MetricsConfig(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 转换为URL。相关处理委托给 {@code url.setScopeModel}。
     *
     * @return 本次操作得到的 URL
     */
    public URL toUrl() {
        Map<String, String> map = new HashMap<>();
        appendParameters(map, this);

        // ignore address parameter, use specified url in each metrics server config
        // the address "localhost" here is meaningless
        URL url = UrlUtils.parseURL("localhost", map);
        url = url.setScopeModel(getScopeModel());
        return url;
    }

    /**
     * 读取协议。
     *
     * @return 协议
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    /**
     * 返回字段 {@code enableJvm}。
     *
     * @return 布尔结果
     */
    public Boolean getEnableJvm() {
        return enableJvm;
    }

    /**
     * 返回字段 {@code rpcLevel}。
     */
    public String getRpcLevel() {
        return rpcLevel;
    }

    /**
     * 将 {@code rpcLevel} 保存到字段 {@code rpcLevel}。
     */
    public void setRpcLevel(String rpcLevel) {
        this.rpcLevel = rpcLevel;
    }

    /**
     * 将 {@code enableJvm} 保存到字段 {@code enableJvm}。
     */
    public void setEnableJvm(Boolean enableJvm) {
        this.enableJvm = enableJvm;
    }

    /**
     * 读取启用开关注册中心。
     *
     * @return 启用开关注册中心
     */
    public Boolean getEnableRegistry() {
        return enableRegistry;
    }

    /**
     * 设置启用开关注册中心。
     *
     * @param enableRegistry 启用开关注册中心
     */
    public void setEnableRegistry(Boolean enableRegistry) {
        this.enableRegistry = enableRegistry;
    }

    /**
     * 返回字段 {@code prometheus}。
     */
    public PrometheusConfig getPrometheus() {
        return prometheus;
    }

    /**
     * 将 {@code prometheus} 保存到字段 {@code prometheus}。
     */
    public void setPrometheus(PrometheusConfig prometheus) {
        this.prometheus = prometheus;
    }

    /**
     * 返回字段 {@code aggregation}。
     */
    public AggregationConfig getAggregation() {
        return aggregation;
    }

    /**
     * 将 {@code aggregation} 保存到字段 {@code aggregation}。
     */
    public void setAggregation(AggregationConfig aggregation) {
        this.aggregation = aggregation;
    }

    /**
     * 返回字段 {@code histogram}。
     */
    public HistogramConfig getHistogram() {
        return histogram;
    }

    /**
     * 将 {@code histogram} 保存到字段 {@code histogram}。
     */
    public void setHistogram(HistogramConfig histogram) {
        this.histogram = histogram;
    }

    /**
     * 读取导出服务协议。
     *
     * @return 导出服务协议
     */
    public String getExportServiceProtocol() {
        return exportServiceProtocol;
    }

    /**
     * 设置导出服务协议。
     *
     * @param exportServiceProtocol 导出服务协议
     */
    public void setExportServiceProtocol(String exportServiceProtocol) {
        this.exportServiceProtocol = exportServiceProtocol;
    }

    /**
     * 读取导出服务端口。
     *
     * @return 导出服务端口
     */
    public Integer getExportServicePort() {
        return exportServicePort;
    }

    /**
     * 设置导出服务端口。
     *
     * @param exportServicePort 导出服务端口
     */
    public void setExportServicePort(Integer exportServicePort) {
        this.exportServicePort = exportServicePort;
    }

    /**
     * 读取启用开关元数据。
     *
     * @return 启用开关元数据
     */
    public Boolean getEnableMetadata() {
        return enableMetadata;
    }

    /**
     * 设置启用开关元数据。
     *
     * @param enableMetadata 启用开关元数据
     */
    public void setEnableMetadata(Boolean enableMetadata) {
        this.enableMetadata = enableMetadata;
    }

    /**
     * 读取导出指标服务。
     *
     * @return 导出指标服务
     */
    public Boolean getExportMetricsService() {
        return exportMetricsService;
    }

    /**
     * 设置导出指标服务。
     *
     * @param exportMetricsService 导出指标服务
     */
    public void setExportMetricsService(Boolean exportMetricsService) {
        this.exportMetricsService = exportMetricsService;
    }

    /**
     * 返回字段 {@code enableThreadpool}。
     *
     * @return 布尔结果
     */
    public Boolean getEnableThreadpool() {
        return enableThreadpool;
    }

    /**
     * 将 {@code enableThreadpool} 保存到字段 {@code enableThreadpool}。
     */
    public void setEnableThreadpool(Boolean enableThreadpool) {
        this.enableThreadpool = enableThreadpool;
    }

    /**
     * 读取启用开关指标初始化。
     *
     * @return 启用开关指标初始化
     */
    public Boolean getEnableMetricsInit() {
        return enableMetricsInit;
    }

    /**
     * 设置启用开关指标初始化。
     *
     * @param enableMetricsInit 启用开关指标初始化
     */
    public void setEnableMetricsInit(Boolean enableMetricsInit) {
        this.enableMetricsInit = enableMetricsInit;
    }

    /**
     * 读取启用开关采集器同步。
     *
     * @return 启用开关采集器同步
     */
    public Boolean getEnableCollectorSync() {
        return enableCollectorSync;
    }

    /**
     * 设置启用开关采集器同步。
     *
     * @param enableCollectorSync 启用开关采集器同步
     */
    public void setEnableCollectorSync(Boolean enableCollectorSync) {
        this.enableCollectorSync = enableCollectorSync;
    }

    /**
     * 返回字段 {@code collectorSyncPeriod}。
     */
    public Integer getCollectorSyncPeriod() {
        return collectorSyncPeriod;
    }

    /**
     * 将 {@code collectorSyncPeriod} 保存到字段 {@code collectorSyncPeriod}。
     */
    public void setCollectorSyncPeriod(Integer collectorSyncPeriod) {
        this.collectorSyncPeriod = collectorSyncPeriod;
    }

    /**
     * 返回字段 {@code useGlobalRegistry}。
     *
     * @return 布尔结果
     */
    public Boolean getUseGlobalRegistry() {
        return useGlobalRegistry;
    }

    /**
     * 将 {@code useGlobalRegistry} 保存到字段 {@code useGlobalRegistry}。
     */
    public void setUseGlobalRegistry(Boolean useGlobalRegistry) {
        this.useGlobalRegistry = useGlobalRegistry;
    }

    /**
     * 返回字段 {@code enableRpc}。
     *
     * @return 布尔结果
     */
    public Boolean getEnableRpc() {
        return enableRpc;
    }

    /**
     * 将 {@code enableRpc} 保存到字段 {@code enableRpc}。
     */
    public void setEnableRpc(Boolean enableRpc) {
        this.enableRpc = enableRpc;
    }

    /**
     * 读取启用开关Netty。
     *
     * @return 启用开关Netty
     */
    public Boolean getEnableNetty() {
        return enableNetty;
    }

    /**
     * 设置启用开关Netty。
     *
     * @param enableNetty 启用开关Netty
     */
    public void setEnableNetty(Boolean enableNetty) {
        this.enableNetty = enableNetty;
    }

    /**
     * 返回字段 {@code otlp}。
     */
    public OtlpMetricConfig getOtlp() {
        return otlp;
    }

    /**
     * 将 {@code otlp} 保存到字段 {@code otlp}。
     */
    public void setOtlp(OtlpMetricConfig otlp) {
        this.otlp = otlp;
    }
}
