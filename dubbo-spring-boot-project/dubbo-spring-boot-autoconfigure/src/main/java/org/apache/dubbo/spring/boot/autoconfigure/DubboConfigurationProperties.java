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
package org.apache.dubbo.spring.boot.autoconfigure;

import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ConfigCenterConfig;
import org.apache.dubbo.config.ConfigKeys;
import org.apache.dubbo.config.ConsumerConfig;
import org.apache.dubbo.config.MetadataReportConfig;
import org.apache.dubbo.config.MetricsConfig;
import org.apache.dubbo.config.ModuleConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.ProtocolConfig;
import org.apache.dubbo.config.ProviderConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.SslConfig;
import org.apache.dubbo.config.TracingConfig;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

import static org.apache.dubbo.spring.boot.util.DubboUtils.DUBBO_PREFIX;

/**
 * 保存Spring Boot 集成所需的应用、模块、注册中心。
 *
 * Dubbo {@link ConfigurationProperties Config Properties} only used to generate JSON metadata (non-public class)
 *
 * @see ConfigKeys
 * @since 2.7.1
 */
@ConfigurationProperties(DUBBO_PREFIX)
public class DubboConfigurationProperties {

    /**
     * 应用。由 {@link #setApplication} 更新，{@link #getApplication} 读取。
     *
     * Configuration properties for the application.
     */
    @NestedConfigurationProperty
    private ApplicationConfig application = new ApplicationConfig();

    /**
     * 模块。由 {@link #setModule} 更新，{@link #getModule} 读取。
     *
     * Configuration properties for the module.
     */
    @NestedConfigurationProperty
    private ModuleConfig module = new ModuleConfig();

    /**
     * 注册中心。由 {@link #setRegistry} 更新，{@link #getRegistry} 读取。
     *
     * Configuration properties for the registry.
     */
    @NestedConfigurationProperty
    private RegistryConfig registry = new RegistryConfig();

    /**
     * 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。
     *
     * Configuration properties for the protocol.
     */
    @NestedConfigurationProperty
    private ProtocolConfig protocol = new ProtocolConfig();

    /**
     * 监控器。由 {@link #setMonitor} 更新，{@link #getMonitor} 读取。
     *
     * Configuration properties for the monitor.
     */
    @NestedConfigurationProperty
    private MonitorConfig monitor = new MonitorConfig();

    /**
     * 提供者。由 {@link #setProvider} 更新，{@link #getProvider} 读取。
     *
     * Configuration properties for the provider.
     */
    @NestedConfigurationProperty
    private ProviderConfig provider = new ProviderConfig();

    /**
     * 消费者。由 {@link #setConsumer} 更新，{@link #getConsumer} 读取。
     *
     * Configuration properties for the consumer.
     */
    @NestedConfigurationProperty
    private ConsumerConfig consumer = new ConsumerConfig();

    /**
     * 配置中心。由 {@link #setConfigCenter} 更新，{@link #getConfigCenter} 读取。
     *
     * Configuration properties for the config center.
     */
    @NestedConfigurationProperty
    private ConfigCenterConfig configCenter = new ConfigCenterConfig();

    /**
     * 元数据报告器。由 {@link #setMetadataReport} 更新，{@link #getMetadataReport} 读取。
     *
     * Configuration properties for the metadata report.
     */
    @NestedConfigurationProperty
    private MetadataReportConfig metadataReport = new MetadataReportConfig();

    /**
     * 指标。由 {@link #setMetrics} 更新，{@link #getMetrics} 读取。
     *
     * Configuration properties for metrics.
     */
    @NestedConfigurationProperty
    private MetricsConfig metrics = new MetricsConfig();

    /**
     * 由 {@link #setTracing} 更新，{@link #getTracing} 读取。
     *
     * Configuration properties for tracing.
     */
    @NestedConfigurationProperty
    private TracingConfig tracing = new TracingConfig();

    /**
     * SSL。由 {@link #setSsl} 更新，{@link #getSsl} 读取。
     *
     * Configuration properties for ssl.
     */
    @NestedConfigurationProperty
    private SslConfig ssl = new SslConfig();

    // Multiple Config Bindings

    /**
     * {@code modules}的索引，映射类型为 {@code Map<String, ModuleConfig>}。
     *
     * Multiple configurations for Module.
     */
    private Map<String, ModuleConfig> modules = new LinkedHashMap<>();

    /**
     * {@code registries}的索引，映射类型为 {@code Map<String, RegistryConfig>}。
     *
     * Multiple configurations for Registry.
     */
    private Map<String, RegistryConfig> registries = new LinkedHashMap<>();

    /**
     * 协议集合的索引，映射类型为 {@code Map<String, ProtocolConfig>}。
     *
     * Multiple configurations for Protocol.
     */
    private Map<String, ProtocolConfig> protocols = new LinkedHashMap<>();

    /**
     * {@code monitors}的索引，映射类型为 {@code Map<String, MonitorConfig>}。
     *
     * Multiple configurations for Monitor.
     */
    private Map<String, MonitorConfig> monitors = new LinkedHashMap<>();

    /**
     * {@code providers}的索引，映射类型为 {@code Map<String, ProviderConfig>}。
     *
     * Multiple configurations for Provider.
     */
    private Map<String, ProviderConfig> providers = new LinkedHashMap<>();

    /**
     * {@code consumers}的索引，映射类型为 {@code Map<String, ConsumerConfig>}。
     *
     * Multiple configurations for Consumer.
     */
    private Map<String, ConsumerConfig> consumers = new LinkedHashMap<>();

    /**
     * {@code configCenters}的索引，映射类型为 {@code Map<String, ConfigCenterConfig>}。
     *
     * Multiple configurations for ConfigCenterBean.
     */
    private Map<String, ConfigCenterConfig> configCenters = new LinkedHashMap<>();

    /**
     * {@code metadataReports}的索引，映射类型为 {@code Map<String, MetadataReportConfig>}。
     *
     * Multiple configurations for MetadataReportConfig.
     */
    private Map<String, MetadataReportConfig> metadataReports = new LinkedHashMap<>();

    /**
     * {@code metricses}的索引，映射类型为 {@code Map<String, MetricsConfig>}。
     *
     * Multiple configurations for MetricsConfig.
     */
    private Map<String, MetricsConfig> metricses = new LinkedHashMap<>();

    /**
     * {@code tracings}的索引，映射类型为 {@code Map<String, TracingConfig>}。
     *
     * Multiple configurations for TracingConfig.
     */
    private Map<String, TracingConfig> tracings = new LinkedHashMap<>();

    /**
     * 读取应用。
     *
     * @return 应用
     */
    public ApplicationConfig getApplication() {
        return application;
    }

    /**
     * 设置应用。
     *
     * @param application 应用
     */
    public void setApplication(ApplicationConfig application) {
        this.application = application;
    }

    /**
     * 读取模块。
     *
     * @return 模块
     */
    public ModuleConfig getModule() {
        return module;
    }

    /**
     * 设置模块。
     *
     * @param module 模块
     */
    public void setModule(ModuleConfig module) {
        this.module = module;
    }

    /**
     * 读取注册中心。
     *
     * @return 注册中心
     */
    public RegistryConfig getRegistry() {
        return registry;
    }

    /**
     * 设置注册中心。
     *
     * @param registry 注册中心
     */
    public void setRegistry(RegistryConfig registry) {
        this.registry = registry;
    }

    /**
     * 读取协议。
     *
     * @return 协议
     */
    public ProtocolConfig getProtocol() {
        return protocol;
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public void setProtocol(ProtocolConfig protocol) {
        this.protocol = protocol;
    }

    /**
     * 读取监控器。
     *
     * @return 监控器
     */
    public MonitorConfig getMonitor() {
        return monitor;
    }

    /**
     * 设置监控器。
     *
     * @param monitor 监控器
     */
    public void setMonitor(MonitorConfig monitor) {
        this.monitor = monitor;
    }

    /**
     * 读取提供者。
     *
     * @return 提供者
     */
    public ProviderConfig getProvider() {
        return provider;
    }

    /**
     * 设置提供者。
     *
     * @param provider 提供者
     */
    public void setProvider(ProviderConfig provider) {
        this.provider = provider;
    }

    /**
     * 读取消费者。
     *
     * @return 消费者
     */
    public ConsumerConfig getConsumer() {
        return consumer;
    }

    /**
     * 设置消费者。
     *
     * @param consumer 消费者
     */
    public void setConsumer(ConsumerConfig consumer) {
        this.consumer = consumer;
    }

    /**
     * 读取配置中心。
     *
     * @return 配置中心
     */
    public ConfigCenterConfig getConfigCenter() {
        return configCenter;
    }

    /**
     * 设置配置中心。
     *
     * @param configCenter 配置中心
     */
    public void setConfigCenter(ConfigCenterConfig configCenter) {
        this.configCenter = configCenter;
    }

    /**
     * 读取元数据报告器。
     *
     * @return 元数据报告器
     */
    public MetadataReportConfig getMetadataReport() {
        return metadataReport;
    }

    /**
     * 设置元数据报告器。
     *
     * @param metadataReport 元数据报告器
     */
    public void setMetadataReport(MetadataReportConfig metadataReport) {
        this.metadataReport = metadataReport;
    }

    /**
     * 读取指标。
     *
     * @return 指标
     */
    public MetricsConfig getMetrics() {
        return metrics;
    }

    /**
     * 设置指标。
     *
     * @param metrics 指标
     */
    public void setMetrics(MetricsConfig metrics) {
        this.metrics = metrics;
    }

    /**
     * 返回字段 {@code tracing}。
     */
    public TracingConfig getTracing() {
        return tracing;
    }

    /**
     * 将 {@code tracing} 保存到字段 {@code tracing}。
     */
    public void setTracing(TracingConfig tracing) {
        this.tracing = tracing;
    }

    /**
     * 读取SSL。
     *
     * @return SSL
     */
    public SslConfig getSsl() {
        return ssl;
    }

    /**
     * 设置SSL。
     *
     * @param ssl SSL
     */
    public void setSsl(SslConfig ssl) {
        this.ssl = ssl;
    }

    /**
     * 返回字段 {@code modules}。
     */
    public Map<String, ModuleConfig> getModules() {
        return modules;
    }

    /**
     * 将 {@code modules} 保存到字段 {@code modules}。
     */
    public void setModules(Map<String, ModuleConfig> modules) {
        this.modules = modules;
    }

    /**
     * 返回字段 {@code registries}。
     */
    public Map<String, RegistryConfig> getRegistries() {
        return registries;
    }

    /**
     * 将 {@code registries} 保存到字段 {@code registries}。
     */
    public void setRegistries(Map<String, RegistryConfig> registries) {
        this.registries = registries;
    }

    /**
     * 读取协议集合。
     *
     * @return 协议集合
     */
    public Map<String, ProtocolConfig> getProtocols() {
        return protocols;
    }

    /**
     * 设置协议集合。
     *
     * @param protocols 协议集合
     */
    public void setProtocols(Map<String, ProtocolConfig> protocols) {
        this.protocols = protocols;
    }

    /**
     * 返回字段 {@code monitors}。
     */
    public Map<String, MonitorConfig> getMonitors() {
        return monitors;
    }

    /**
     * 将 {@code monitors} 保存到字段 {@code monitors}。
     */
    public void setMonitors(Map<String, MonitorConfig> monitors) {
        this.monitors = monitors;
    }

    /**
     * 返回字段 {@code providers}。
     */
    public Map<String, ProviderConfig> getProviders() {
        return providers;
    }

    /**
     * 将 {@code providers} 保存到字段 {@code providers}。
     */
    public void setProviders(Map<String, ProviderConfig> providers) {
        this.providers = providers;
    }

    /**
     * 返回字段 {@code consumers}。
     */
    public Map<String, ConsumerConfig> getConsumers() {
        return consumers;
    }

    /**
     * 将 {@code consumers} 保存到字段 {@code consumers}。
     */
    public void setConsumers(Map<String, ConsumerConfig> consumers) {
        this.consumers = consumers;
    }

    /**
     * 返回字段 {@code configCenters}。
     */
    public Map<String, ConfigCenterConfig> getConfigCenters() {
        return configCenters;
    }

    /**
     * 将 {@code configCenters} 保存到字段 {@code configCenters}。
     */
    public void setConfigCenters(Map<String, ConfigCenterConfig> configCenters) {
        this.configCenters = configCenters;
    }

    /**
     * 返回字段 {@code metadataReports}。
     */
    public Map<String, MetadataReportConfig> getMetadataReports() {
        return metadataReports;
    }

    /**
     * 将 {@code metadataReports} 保存到字段 {@code metadataReports}。
     */
    public void setMetadataReports(Map<String, MetadataReportConfig> metadataReports) {
        this.metadataReports = metadataReports;
    }

    /**
     * 返回字段 {@code metricses}。
     */
    public Map<String, MetricsConfig> getMetricses() {
        return metricses;
    }

    /**
     * 将 {@code metricses} 保存到字段 {@code metricses}。
     */
    public void setMetricses(Map<String, MetricsConfig> metricses) {
        this.metricses = metricses;
    }

    /**
     * 返回字段 {@code tracings}。
     */
    public Map<String, TracingConfig> getTracings() {
        return tracings;
    }

    /**
     * 将 {@code tracings} 保存到字段 {@code tracings}。
     */
    public void setTracings(Map<String, TracingConfig> tracings) {
        this.tracings = tracings;
    }
}
