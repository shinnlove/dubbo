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
package org.apache.dubbo.config.context;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.context.ApplicationExt;
import org.apache.dubbo.common.extension.DisableInject;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.AbstractConfig;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ConfigCenterConfig;
import org.apache.dubbo.config.ConfigKeys;
import org.apache.dubbo.config.MetadataReportConfig;
import org.apache.dubbo.config.MetricsConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.ProtocolConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.SslConfig;
import org.apache.dubbo.config.TracingConfig;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.Optional.ofNullable;
import static org.apache.dubbo.config.AbstractConfig.getTagName;

/**
 * 在 Dubbo SPI 配置中以 {@code config} 登记到 {@link org.apache.dubbo.common.context.ApplicationExt}。
 * 所在模块负责Dubbo 配置。
 *
 * A lock-free config manager (through ConcurrentHashMap), for fast read operation.
 * The Write operation lock with sub configs map of config type, for safely check and add new config.
 */
public class ConfigManager extends AbstractConfigManager implements ApplicationExt {

    /** 记录 ConfigManager 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(ConfigManager.class);

    /** 字符串常量，取值为 {@code "config"}。 */
    public static final String NAME = "config";

    /** 字符串常量，取值为 {@code "dubboConfigManager"}。 */
    public static final String BEAN_NAME = "dubboConfigManager";

    public static final String DUBBO_CONFIG_MODE = ConfigKeys.DUBBO_CONFIG_MODE;

    /**
     * 使用应用作用域模型 创建 {@code ConfigManager}。
     *
     * @param applicationModel 应用作用域模型
     */
    public ConfigManager(ApplicationModel applicationModel) {
        super(
                applicationModel,
                Arrays.asList(
                        ApplicationConfig.class,
                        MonitorConfig.class,
                        MetricsConfig.class,
                        SslConfig.class,
                        ProtocolConfig.class,
                        RegistryConfig.class,
                        ConfigCenterConfig.class,
                        MetadataReportConfig.class,
                        TracingConfig.class));
    }

    /**
     * 结果取自 {@code getProtocolOrDefault(url.getOrDefaultApplicationModel(), url.getProtocol())}。
     *
     * @param url 本次操作使用的 URL
     */
    public static ProtocolConfig getProtocolOrDefault(URL url) {
        return getProtocolOrDefault(url.getOrDefaultApplicationModel(), url.getProtocol());
    }

    /**
     * 结果取自 {@code getProtocolOrDefault(ApplicationModel.defaultModel(), idOrName)}。
     */
    public static ProtocolConfig getProtocolOrDefault(String idOrName) {
        return getProtocolOrDefault(ApplicationModel.defaultModel(), idOrName);
    }

    /**
     * 结果取自 {@code applicationModel.getApplicationConfigManager().getOrAddProtocol(idOrName)}。
     *
     * @param applicationModel 应用作用域模型
     */
    private static ProtocolConfig getProtocolOrDefault(ApplicationModel applicationModel, String idOrName) {
        return applicationModel.getApplicationConfigManager().getOrAddProtocol(idOrName);
    }

    // ApplicationConfig correlative methods

    /**
     * 设置应用。具体调用 {@code addConfig(application)}。
     *
     * Set application config
     *
     * @param application 应用
     */
    @DisableInject
    public void setApplication(ApplicationConfig application) {
        addConfig(application);
    }

    /**
     * 读取应用。
     * 结果取自 {@code ofNullable(getSingleConfig(getTagName(ApplicationConfig.class)))}。
     *
     * @return 应用
     */
    public Optional<ApplicationConfig> getApplication() {
        return ofNullable(getSingleConfig(getTagName(ApplicationConfig.class)));
    }

    /**
     * 其中读取应用的步骤交给 {@link #getApplication}。
     */
    public ApplicationConfig getApplicationOrElseThrow() {
        return getApplication().orElseThrow(() -> new IllegalStateException("There's no ApplicationConfig specified."));
    }

    // MonitorConfig correlative methods

    /**
     * 设置监控器。具体调用 {@code addConfig(monitor)}。
     *
     * @param monitor 监控器
     */
    @DisableInject
    public void setMonitor(MonitorConfig monitor) {
        addConfig(monitor);
    }

    /**
     * 读取监控器。
     * 结果取自 {@code ofNullable(getSingleConfig(getTagName(MonitorConfig.class)))}。
     *
     * @return 监控器
     */
    public Optional<MonitorConfig> getMonitor() {
        return ofNullable(getSingleConfig(getTagName(MonitorConfig.class)));
    }

    /**
     * 设置指标。具体调用 {@code addConfig(metrics)}。
     *
     * @param metrics 指标
     */
    @DisableInject
    public void setMetrics(MetricsConfig metrics) {
        addConfig(metrics);
    }

    /**
     * 读取指标。
     * 结果取自 {@code ofNullable(getSingleConfig(getTagName(MetricsConfig.class)))}。
     *
     * @return 指标
     */
    public Optional<MetricsConfig> getMetrics() {
        return ofNullable(getSingleConfig(getTagName(MetricsConfig.class)));
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code addConfig(tracing)}。
     */
    @DisableInject
    public void setTracing(TracingConfig tracing) {
        addConfig(tracing);
    }

    /**
     * 结果取自 {@code ofNullable(getSingleConfig(getTagName(TracingConfig.class)))}。
     */
    public Optional<TracingConfig> getTracing() {
        return ofNullable(getSingleConfig(getTagName(TracingConfig.class)));
    }

    /**
     * 设置SSL。具体调用 {@code addConfig(sslConfig)}。
     *
     * @param sslConfig SSL配置
     */
    @DisableInject
    public void setSsl(SslConfig sslConfig) {
        addConfig(sslConfig);
    }

    /**
     * 读取SSL。
     * 结果取自 {@code ofNullable(getSingleConfig(getTagName(SslConfig.class)))}。
     *
     * @return SSL
     */
    public Optional<SslConfig> getSsl() {
        return ofNullable(getSingleConfig(getTagName(SslConfig.class)));
    }

    // ConfigCenterConfig correlative methods

    /**
     * 添加配置中心。具体调用 {@code addConfig(configCenter)}。
     *
     * @param configCenter 配置中心
     */
    public void addConfigCenter(ConfigCenterConfig configCenter) {
        addConfig(configCenter);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code configCenters.forEach(this::addConfigCenter)}。
     */
    public void addConfigCenters(Iterable<ConfigCenterConfig> configCenters) {
        configCenters.forEach(this::addConfigCenter);
    }

    /**
     * 其中读取默认配置集合的步骤交给 {@link #getDefaultConfigs}。
     */
    public Optional<Collection<ConfigCenterConfig>> getDefaultConfigCenter() {
        Collection<ConfigCenterConfig> defaults =
                getDefaultConfigs(getConfigsMap(getTagName(ConfigCenterConfig.class)));
        if (CollectionUtils.isEmpty(defaults)) {
            defaults = getConfigCenters();
        }
        return ofNullable(defaults);
    }

    /**
     * 读取配置中心。结果取自 {@code getConfig(ConfigCenterConfig.class, id)}。
     *
     * @param id 标识
     * @return 配置中心
     */
    public Optional<ConfigCenterConfig> getConfigCenter(String id) {
        return getConfig(ConfigCenterConfig.class, id);
    }

    /**
     * 结果取自 {@code getConfigs(getTagName(ConfigCenterConfig.class))}。
     */
    public Collection<ConfigCenterConfig> getConfigCenters() {
        return getConfigs(getTagName(ConfigCenterConfig.class));
    }

    // MetadataReportConfig correlative methods

    /**
     * 添加元数据报告器。具体调用 {@code addConfig(metadataReportConfig)}。
     */
    public void addMetadataReport(MetadataReportConfig metadataReportConfig) {
        addConfig(metadataReportConfig);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code metadataReportConfigs.forEach(this::addMetadataReport)}。
     */
    public void addMetadataReports(Iterable<MetadataReportConfig> metadataReportConfigs) {
        metadataReportConfigs.forEach(this::addMetadataReport);
    }

    /**
     * 读取元数据配置集合。结果取自 {@code getConfigs(getTagName(MetadataReportConfig.class))}。
     *
     * @return 元数据配置集合
     */
    public Collection<MetadataReportConfig> getMetadataConfigs() {
        return getConfigs(getTagName(MetadataReportConfig.class));
    }

    /**
     * 读取默认元数据配置集合。
     * {@code CollectionUtils.isEmpty(defaults)} 成立时返回 {@code getMetadataConfigs()}。
     *
     * @return 默认元数据配置集合
     */
    public Collection<MetadataReportConfig> getDefaultMetadataConfigs() {
        Collection<MetadataReportConfig> defaults =
                getDefaultConfigs(getConfigsMap(getTagName(MetadataReportConfig.class)));
        if (CollectionUtils.isEmpty(defaults)) {
            return getMetadataConfigs();
        }
        return defaults;
    }

    // ProtocolConfig correlative methods

    /**
     * 添加协议。具体调用 {@code addConfig(protocolConfig)}。
     *
     * @param protocolConfig 协议配置
     */
    public void addProtocol(ProtocolConfig protocolConfig) {
        addConfig(protocolConfig);
    }

    /**
     * 添加协议集合。相关处理委托给 {@code protocolConfigs.forEach}。
     *
     * @param protocolConfigs 协议配置集合
     */
    public void addProtocols(Iterable<ProtocolConfig> protocolConfigs) {
        if (protocolConfigs != null) {
            protocolConfigs.forEach(this::addProtocol);
        }
    }

    /**
     * 读取协议。结果取自 {@code getConfig(ProtocolConfig.class, idOrName)}。
     *
     * @return 协议
     */
    public Optional<ProtocolConfig> getProtocol(String idOrName) {
        return getConfig(ProtocolConfig.class, idOrName);
    }

    /**
     * {@code protocol.isPresent()} 成立时返回 {@code protocol.get()}。
     * 其中读取协议的步骤交给 {@link #getProtocol}。
     */
    public ProtocolConfig getOrAddProtocol(String idOrName) {
        Optional<ProtocolConfig> protocol = getProtocol(idOrName);
        if (protocol.isPresent()) {
            return protocol.get();
        }

        // Avoiding default protocol configuration overriding custom protocol configuration
        // due to `getOrAddProtocol` being called when they are not loaded
        idOrName = idOrName + ".default";
        protocol = getProtocol(idOrName);
        if (protocol.isPresent()) {
            return protocol.get();
        }

        ProtocolConfig protocolConfig = addConfig(new ProtocolConfig(idOrName));

        // addProtocol triggers refresh when other protocols exist in the ConfigManager.
        // so refresh is only done when ProtocolConfig is not refreshed.
        if (!protocolConfig.isRefreshed()) {
            protocolConfig.refresh();
        }
        return protocolConfig;
    }

    /**
     * 读取默认协议集合。结果取自 {@code getDefaultConfigs(ProtocolConfig.class)}。
     *
     * @return 默认协议集合
     */
    public List<ProtocolConfig> getDefaultProtocols() {
        return getDefaultConfigs(ProtocolConfig.class);
    }

    /**
     * 读取默认配置集合。结果取自 {@code getDefaultConfigs(getConfigsMap(getTagName(cls)))}。
     *
     * @see org.apache.dubbo.config.context.AbstractConfigManager#getDefaultConfigs(Class)
     */
    @Override
    @SuppressWarnings("RedundantMethodOverride")
    public <C extends AbstractConfig> List<C> getDefaultConfigs(Class<C> cls) {
        return getDefaultConfigs(getConfigsMap(getTagName(cls)));
    }

    /**
     * 读取协议集合。结果取自 {@code getConfigs(getTagName(ProtocolConfig.class))}。
     *
     * @return 协议集合
     */
    public Collection<ProtocolConfig> getProtocols() {
        return getConfigs(getTagName(ProtocolConfig.class));
    }

    // RegistryConfig correlative methods

    /**
     * 添加注册中心。具体调用 {@code addConfig(registryConfig)}。
     *
     * @param registryConfig 注册中心配置
     */
    public void addRegistry(RegistryConfig registryConfig) {
        addConfig(registryConfig);
    }

    /**
     * 相关处理委托给 {@code registryConfigs.forEach}。
     *
     * @param registryConfigs 注册中心配置集合
     */
    public void addRegistries(Iterable<RegistryConfig> registryConfigs) {
        if (registryConfigs != null) {
            registryConfigs.forEach(this::addRegistry);
        }
    }

    /**
     * 读取注册中心。结果取自 {@code getConfig(RegistryConfig.class, id)}。
     *
     * @param id 标识
     * @return 注册中心
     */
    public Optional<RegistryConfig> getRegistry(String id) {
        return getConfig(RegistryConfig.class, id);
    }

    /**
     * 结果取自 {@code getDefaultConfigs(getConfigsMap(getTagName(RegistryConfig.class)))}。
     */
    public List<RegistryConfig> getDefaultRegistries() {
        return getDefaultConfigs(getConfigsMap(getTagName(RegistryConfig.class)));
    }

    /**
     * 结果取自 {@code getConfigs(getTagName(RegistryConfig.class))}。
     */
    public Collection<RegistryConfig> getRegistries() {
        return getConfigs(getTagName(RegistryConfig.class));
    }

    /**
     * 其中读取应用的步骤交给 {@link #getApplication}。
     *
     * @see org.apache.dubbo.config.context.AbstractConfigManager#refreshAll
     */
    @Override
    public void refreshAll() {
        // refresh all configs here
        getApplication().ifPresent(ApplicationConfig::refresh);
        getMonitor().ifPresent(MonitorConfig::refresh);
        getMetrics().ifPresent(MetricsConfig::refresh);
        getTracing().ifPresent(TracingConfig::refresh);
        getSsl().ifPresent(SslConfig::refresh);

        getProtocols().forEach(ProtocolConfig::refresh);
        getRegistries().forEach(RegistryConfig::refresh);
        getConfigCenters().forEach(ConfigCenterConfig::refresh);
        getMetadataConfigs().forEach(MetadataReportConfig::refresh);
    }

    /**
     * 加载配置集合。内部调用 {@link #refreshAll}。
     *
     * @see org.apache.dubbo.config.context.AbstractConfigManager#loadConfigs
     */
    @Override
    public void loadConfigs() {
        // application config has load before starting config center
        // load dubbo.applications.xxx
        loadConfigsOfTypeFromProps(ApplicationConfig.class);

        // load dubbo.monitors.xxx
        loadConfigsOfTypeFromProps(MonitorConfig.class);

        // load dubbo.metrics.xxx
        loadConfigsOfTypeFromProps(MetricsConfig.class);

        // load dubbo.tracing.xxx
        loadConfigsOfTypeFromProps(TracingConfig.class);

        // load multiple config types:
        // load dubbo.protocols.xxx
        loadConfigsOfTypeFromProps(ProtocolConfig.class);

        // load dubbo.registries.xxx
        loadConfigsOfTypeFromProps(RegistryConfig.class);

        // load dubbo.metadata-report.xxx
        loadConfigsOfTypeFromProps(MetadataReportConfig.class);

        // config centers has been loaded before starting config center
        // loadConfigsOfTypeFromProps(ConfigCenterConfig.class);

        refreshAll();

        checkConfigs();

        // set model name
        if (StringUtils.isBlank(applicationModel.getModelName())) {
            applicationModel.setModelName(applicationModel.getApplicationName());
        }
    }

    /**
     * 检查配置集合。其中读取协议集合的步骤交给 {@link #getProtocols}。
     */
    private void checkConfigs() {
        // check config types (ignore metadata-center)
        List<Class<? extends AbstractConfig>> multipleConfigTypes = Arrays.asList(
                ApplicationConfig.class,
                ProtocolConfig.class,
                RegistryConfig.class,
                MonitorConfig.class,
                MetricsConfig.class,
                TracingConfig.class,
                SslConfig.class);

        for (Class<? extends AbstractConfig> configType : multipleConfigTypes) {
            checkDefaultAndValidateConfigs(configType);
        }

        // check port conflicts
        Map<Integer, ProtocolConfig> protocolPortMap = new LinkedHashMap<>();
        for (ProtocolConfig protocol : getProtocols()) {
            Integer port = protocol.getPort();
            if (port == null || port == -1) {
                continue;
            }
            ProtocolConfig prevProtocol = protocolPortMap.get(port);
            if (prevProtocol != null) {
                throw new IllegalStateException("Duplicated port used by protocol configs, port: " + port
                        + ", configs: " + Arrays.asList(prevProtocol, protocol));
            }
            protocolPortMap.put(port, protocol);
        }

        // Log the current configurations.
        logger.info("The current configurations or effective configurations are as follows:");
        for (Class<? extends AbstractConfig> configType : multipleConfigTypes) {
            getConfigs(configType).forEach((config) -> logger.info(config.toString()));
        }
    }

    /**
     * 读取配置模式。
     *
     * @return 配置模式
     */
    public ConfigMode getConfigMode() {
        return configMode;
    }
}
