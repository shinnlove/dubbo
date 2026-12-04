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

import org.apache.dubbo.common.context.ModuleExt;
import org.apache.dubbo.common.extension.DisableInject;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.config.AbstractConfig;
import org.apache.dubbo.config.AbstractInterfaceConfig;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ConfigCenterConfig;
import org.apache.dubbo.config.ConsumerConfig;
import org.apache.dubbo.config.MetadataReportConfig;
import org.apache.dubbo.config.MetricsConfig;
import org.apache.dubbo.config.ModuleConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.ProtocolConfig;
import org.apache.dubbo.config.ProviderConfig;
import org.apache.dubbo.config.ReferenceConfigBase;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.ServiceConfigBase;
import org.apache.dubbo.config.SslConfig;
import org.apache.dubbo.config.TracingConfig;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Optional.ofNullable;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_UNEXPECTED_EXCEPTION;
import static org.apache.dubbo.config.AbstractConfig.getTagName;

/**
 * 在 Dubbo SPI 配置中以 {@code moduleConfig} 登记到 {@link org.apache.dubbo.common.context.ModuleExt}。
 * 所在模块负责Dubbo 配置。
 *
 * Manage configs of module
 */
public class ModuleConfigManager extends AbstractConfigManager implements ModuleExt {

    /** 记录 ModuleConfigManager 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(ModuleConfigManager.class);

    /** 字符串常量，取值为 {@code "moduleConfig"}。 */
    public static final String NAME = "moduleConfig";

    /** 服务配置缓存的索引，映射类型为 {@code Map<String, AbstractInterfaceConfig>}。 */
    private final Map<String, AbstractInterfaceConfig> serviceConfigCache = new ConcurrentHashMap<>();

    /** 应用配置管理器。保存 {@link #getApplicationConfigManager} 返回的值。 */
    private final ConfigManager applicationConfigManager;

    /**
     * 使用模块作用域模型 创建 {@code ModuleConfigManager}。
     *
     * @param moduleModel 模块作用域模型
     */
    public ModuleConfigManager(ModuleModel moduleModel) {
        super(
                moduleModel,
                Arrays.asList(
                        ModuleConfig.class,
                        ServiceConfigBase.class,
                        ReferenceConfigBase.class,
                        ProviderConfig.class,
                        ConsumerConfig.class));
        applicationConfigManager = moduleModel.getApplicationModel().getApplicationConfigManager();
    }

    // ModuleConfig correlative methods

    /**
     * 设置模块。具体调用 {@code addConfig(module)}。
     *
     * @param module 模块
     */
    @DisableInject
    public void setModule(ModuleConfig module) {
        addConfig(module);
    }

    /**
     * 读取模块。
     * 结果取自 {@code ofNullable(getSingleConfig(getTagName(ModuleConfig.class)))}。
     *
     * @return 模块
     */
    public Optional<ModuleConfig> getModule() {
        return ofNullable(getSingleConfig(getTagName(ModuleConfig.class)));
    }

    // ServiceConfig correlative methods

    /**
     * 添加服务。具体调用 {@code addConfig(serviceConfig)}。
     *
     * @param serviceConfig 服务发布配置
     */
    public void addService(ServiceConfigBase<?> serviceConfig) {
        addConfig(serviceConfig);
    }

    /**
     * 添加服务集合。具体调用 {@code serviceConfigs.forEach(this::addService)}。
     *
     * @param serviceConfigs 服务配置集合
     */
    public void addServices(Iterable<ServiceConfigBase<?>> serviceConfigs) {
        serviceConfigs.forEach(this::addService);
    }

    /**
     * 读取服务集合。结果取自 {@code getConfigs(getTagName(ServiceConfigBase.class))}。
     *
     * @return 服务集合
     */
    public Collection<ServiceConfigBase> getServices() {
        return getConfigs(getTagName(ServiceConfigBase.class));
    }

    /**
     * 读取服务。结果取自 {@code getConfig(ServiceConfigBase.class, id).orElse(null)}。
     *
     * @param id 标识
     * @return 服务
     */
    public <T> ServiceConfigBase<T> getService(String id) {
        return getConfig(ServiceConfigBase.class, id).orElse(null);
    }

    // ReferenceConfig correlative methods

    /**
     * 添加服务引用。具体调用 {@code addConfig(referenceConfig)}。
     *
     * @param referenceConfig 消费者引用配置
     */
    public void addReference(ReferenceConfigBase<?> referenceConfig) {
        addConfig(referenceConfig);
    }

    /**
     * 添加引用集合。具体调用 {@code referenceConfigs.forEach(this::addReference)}。
     *
     * @param referenceConfigs 服务引用配置集合
     */
    public void addReferences(Iterable<ReferenceConfigBase<?>> referenceConfigs) {
        referenceConfigs.forEach(this::addReference);
    }

    /**
     * 读取引用集合。结果取自 {@code getConfigs(getTagName(ReferenceConfigBase.class))}。
     *
     * @return 引用集合
     */
    public Collection<ReferenceConfigBase<?>> getReferences() {
        return getConfigs(getTagName(ReferenceConfigBase.class));
    }

    /**
     * 读取服务引用。结果取自 {@code getConfig(ReferenceConfigBase.class, id).orElse(null)}。
     *
     * @param id 标识
     * @return 服务引用
     */
    public <T> ReferenceConfigBase<T> getReference(String id) {
        return getConfig(ReferenceConfigBase.class, id).orElse(null);
    }

    /**
     * 添加提供者。具体调用 {@code addConfig(providerConfig)}。
     *
     * @param providerConfig 提供者配置
     */
    public void addProvider(ProviderConfig providerConfig) {
        addConfig(providerConfig);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code providerConfigs.forEach(this::addProvider)}。
     *
     * @param providerConfigs 提供者配置集合
     */
    public void addProviders(Iterable<ProviderConfig> providerConfigs) {
        providerConfigs.forEach(this::addProvider);
    }

    /**
     * 读取提供者。结果取自 {@code getConfig(ProviderConfig.class, id)}。
     *
     * @param id 标识
     * @return 提供者
     */
    public Optional<ProviderConfig> getProvider(String id) {
        return getConfig(ProviderConfig.class, id);
    }

    /**
     * 读取默认提供者。
     * {@code CollectionUtils.isNotEmpty(providerConfigs)} 成立时返回 {@code Optional.of(providerConfigs.get(0))}。
     *
     * Only allows one default ProviderConfig
     *
     * @return 默认提供者
     */
    public Optional<ProviderConfig> getDefaultProvider() {
        List<ProviderConfig> providerConfigs = getDefaultConfigs(getConfigsMap(getTagName(ProviderConfig.class)));
        if (CollectionUtils.isNotEmpty(providerConfigs)) {
            return Optional.of(providerConfigs.get(0));
        }
        return Optional.empty();
    }

    /**
     * 结果取自 {@code getConfigs(getTagName(ProviderConfig.class))}。
     */
    public Collection<ProviderConfig> getProviders() {
        return getConfigs(getTagName(ProviderConfig.class));
    }

    // ConsumerConfig correlative methods

    /**
     * 添加消费者。具体调用 {@code addConfig(consumerConfig)}。
     *
     * @param consumerConfig 消费者配置
     */
    public void addConsumer(ConsumerConfig consumerConfig) {
        addConfig(consumerConfig);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code consumerConfigs.forEach(this::addConsumer)}。
     *
     * @param consumerConfigs 消费者配置集合
     */
    public void addConsumers(Iterable<ConsumerConfig> consumerConfigs) {
        consumerConfigs.forEach(this::addConsumer);
    }

    /**
     * 读取消费者。结果取自 {@code getConfig(ConsumerConfig.class, id)}。
     *
     * @param id 标识
     * @return 消费者
     */
    public Optional<ConsumerConfig> getConsumer(String id) {
        return getConfig(ConsumerConfig.class, id);
    }

    /**
     * 读取默认消费者。
     * {@code CollectionUtils.isNotEmpty(consumerConfigs)} 成立时返回 {@code Optional.of(consumerConfigs.get(0))}。
     *
     * Only allows one default ConsumerConfig
     *
     * @return 默认消费者
     */
    public Optional<ConsumerConfig> getDefaultConsumer() {
        List<ConsumerConfig> consumerConfigs = getDefaultConfigs(getConfigsMap(getTagName(ConsumerConfig.class)));
        if (CollectionUtils.isNotEmpty(consumerConfigs)) {
            return Optional.of(consumerConfigs.get(0));
        }
        return Optional.empty();
    }

    /**
     * 结果取自 {@code getConfigs(getTagName(ConsumerConfig.class))}。
     */
    public Collection<ConsumerConfig> getConsumers() {
        return getConfigs(getTagName(ConsumerConfig.class));
    }

    /**
     * 其中读取模块的步骤交给 {@link #getModule}。
     *
     * @see org.apache.dubbo.config.context.AbstractConfigManager#refreshAll
     */
    @Override
    public void refreshAll() {
        // refresh all configs here
        getModule().ifPresent(ModuleConfig::refresh);
        getProviders().forEach(ProviderConfig::refresh);
        getConsumers().forEach(ConsumerConfig::refresh);

        getReferences().forEach(ReferenceConfigBase::refresh);
        getServices().forEach(ServiceConfigBase::refresh);
    }

    /**
     * 执行期间清空 {@code super}。
     *
     * @see org.apache.dubbo.config.context.AbstractConfigManager#clear
     */
    @Override
    public void clear() {
        super.clear();
        this.serviceConfigCache.clear();
    }

    /**
     * 内部调用 {@link #findDuplicatedInterfaceConfig}。
     *
     * @param configsMap 配置集合映射表
     * @param config 配置
     * @see org.apache.dubbo.config.context.AbstractConfigManager#findDuplicatedConfig
     */
    @Override
    protected <C extends AbstractConfig> Optional<C> findDuplicatedConfig(Map<String, C> configsMap, C config) {
        // check duplicated configs
        // special check service and reference config by unique service name, speed up the processing of large number of
        // instances
        if (config instanceof ReferenceConfigBase || config instanceof ServiceConfigBase) {
            C existedConfig = (C) findDuplicatedInterfaceConfig((AbstractInterfaceConfig) config);
            if (existedConfig != null) {
                return Optional.of(existedConfig);
            }
        } else {
            return super.findDuplicatedConfig(configsMap, config);
        }
        return Optional.empty();
    }

    /**
     * 其中移除接口配置的步骤交给 {@link #removeInterfaceConfig}。
     *
     * @param config 配置
     * @param configsMap 配置集合映射表
     * @see org.apache.dubbo.config.context.AbstractConfigManager#removeIfAbsent
     */
    @Override
    protected <C extends AbstractConfig> boolean removeIfAbsent(C config, Map<String, C> configsMap) {
        if (super.removeIfAbsent(config, configsMap)) {
            if (config instanceof ReferenceConfigBase || config instanceof ServiceConfigBase) {
                removeInterfaceConfig((AbstractInterfaceConfig) config);
            }
            return true;
        }
        return false;
    }

    /**
     * {@code config instanceof ReferenceConfigBase} 成立时返回 {@code null}。
     * 通过 {@code configCache} 保留先前已登记的值。
     *
     * check duplicated ReferenceConfig/ServiceConfig
     *
     * @param config
     */
    private AbstractInterfaceConfig findDuplicatedInterfaceConfig(AbstractInterfaceConfig config) {
        String uniqueServiceName;
        Map<String, AbstractInterfaceConfig> configCache;
        if (config instanceof ReferenceConfigBase) {
            return null;
        } else if (config instanceof ServiceConfigBase) {
            ServiceConfigBase serviceConfig = (ServiceConfigBase) config;
            uniqueServiceName = serviceConfig.getUniqueServiceName();
            configCache = serviceConfigCache;
        } else {
            throw new IllegalArgumentException(
                    "Illegal type of parameter 'config' : " + config.getClass().getName());
        }

        AbstractInterfaceConfig prevConfig = configCache.putIfAbsent(uniqueServiceName, config);
        if (prevConfig != null) {
            if (prevConfig == config) {
                return prevConfig;
            }

            if (prevConfig.equals(config)) {
                // Is there any problem with ignoring duplicate and equivalent but different ReferenceConfig instances?
                if (logger.isWarnEnabled() && duplicatedConfigs.add(config)) {
                    logger.warn(COMMON_UNEXPECTED_EXCEPTION, "", "", "Ignore duplicated and equal config: " + config);
                }
                return prevConfig;
            }

            String configType = config.getClass().getSimpleName();
            String msg = "Found multiple " + configType + "s with unique service name [" + uniqueServiceName
                    + "], previous: " + prevConfig + ", later: " + config + ". " + "There can only be one instance of "
                    + configType + " with the same triple (group, interface, version). "
                    + "If multiple instances are required for the same interface, please use a different group or version.";

            if (logger.isWarnEnabled() && duplicatedConfigs.add(config)) {
                logger.warn(COMMON_UNEXPECTED_EXCEPTION, "", "", msg);
            }
            if (!this.ignoreDuplicatedInterface) {
                throw new IllegalStateException(msg);
            }
        }
        return prevConfig;
    }

    /**
     * 移除接口配置。{@code config instanceof ReferenceConfigBase} 成立时直接结束处理。
     *
     * @param config 配置
     */
    private void removeInterfaceConfig(AbstractInterfaceConfig config) {
        String uniqueServiceName;
        Map<String, AbstractInterfaceConfig> configCache;
        if (config instanceof ReferenceConfigBase) {
            return;
        } else if (config instanceof ServiceConfigBase) {
            ServiceConfigBase serviceConfig = (ServiceConfigBase) config;
            uniqueServiceName = serviceConfig.getUniqueServiceName();
            configCache = serviceConfigCache;
        } else {
            throw new IllegalArgumentException(
                    "Illegal type of parameter 'config' : " + config.getClass().getName());
        }
        configCache.remove(uniqueServiceName, config);
    }

    /**
     * 加载配置集合。
     *
     * @see org.apache.dubbo.config.context.AbstractConfigManager#loadConfigs
     */
    @Override
    public void loadConfigs() {
        // load dubbo.providers.xxx
        loadConfigsOfTypeFromProps(ProviderConfig.class);

        // load dubbo.consumers.xxx
        loadConfigsOfTypeFromProps(ConsumerConfig.class);

        // load dubbo.modules.xxx
        loadConfigsOfTypeFromProps(ModuleConfig.class);

        // check configs
        checkDefaultAndValidateConfigs(ProviderConfig.class);
        checkDefaultAndValidateConfigs(ConsumerConfig.class);
        checkDefaultAndValidateConfigs(ModuleConfig.class);
    }

    //
    // Delegate read application configs
    //

    /**
     * 读取应用配置管理器。
     *
     * @return 应用配置管理器
     */
    public ConfigManager getApplicationConfigManager() {
        return applicationConfigManager;
    }

    /**
     * 读取配置集合映射表。
     * {@code isSupportConfigType(cls)} 成立时返回 {@code super.getConfigsMap(cls)}。
     *
     * @see org.apache.dubbo.config.context.AbstractConfigManager#getConfigsMap(Class)
     */
    @Override
    public <C extends AbstractConfig> Map<String, C> getConfigsMap(Class<C> cls) {
        if (isSupportConfigType(cls)) {
            return super.getConfigsMap(cls);
        } else {
            // redirect to application ConfigManager
            return applicationConfigManager.getConfigsMap(cls);
        }
    }

    /**
     * 读取配置集合。
     * {@code isSupportConfigType(configType)} 成立时返回 {@code super.getConfigs(configType)}。
     *
     * @param configType 配置类型
     * @see org.apache.dubbo.config.context.AbstractConfigManager#getConfigs(Class)
     */
    @Override
    public <C extends AbstractConfig> Collection<C> getConfigs(Class<C> configType) {
        if (isSupportConfigType(configType)) {
            return super.getConfigs(configType);
        } else {
            return applicationConfigManager.getConfigs(configType);
        }
    }

    /**
     * 读取配置。
     * {@code isSupportConfigType(cls)} 成立时返回 {@code super.getConfig(cls, idOrName)}。
     *
     * @see org.apache.dubbo.config.context.AbstractConfigManager#getConfig
     */
    @Override
    public <T extends AbstractConfig> Optional<T> getConfig(Class<T> cls, String idOrName) {
        if (isSupportConfigType(cls)) {
            return super.getConfig(cls, idOrName);
        } else {
            return applicationConfigManager.getConfig(cls, idOrName);
        }
    }

    /**
     * 读取默认配置集合。
     * {@code isSupportConfigType(cls)} 成立时返回 {@code super.getDefaultConfigs(cls)}。
     *
     * @see org.apache.dubbo.config.context.AbstractConfigManager#getDefaultConfigs(Class)
     */
    @Override
    public <C extends AbstractConfig> List<C> getDefaultConfigs(Class<C> cls) {
        if (isSupportConfigType(cls)) {
            return super.getDefaultConfigs(cls);
        } else {
            return applicationConfigManager.getDefaultConfigs(cls);
        }
    }

    /**
     * 读取应用。结果取自 {@code applicationConfigManager.getApplication()}。
     *
     * @return 应用
     */
    public Optional<ApplicationConfig> getApplication() {
        return applicationConfigManager.getApplication();
    }

    /**
     * 读取监控器。结果取自 {@code applicationConfigManager.getMonitor()}。
     *
     * @return 监控器
     */
    public Optional<MonitorConfig> getMonitor() {
        return applicationConfigManager.getMonitor();
    }

    /**
     * 读取指标。结果取自 {@code applicationConfigManager.getMetrics()}。
     *
     * @return 指标
     */
    public Optional<MetricsConfig> getMetrics() {
        return applicationConfigManager.getMetrics();
    }

    /**
     * 结果取自 {@code applicationConfigManager.getTracing()}。
     */
    public Optional<TracingConfig> getTracing() {
        return applicationConfigManager.getTracing();
    }

    /**
     * 读取SSL。结果取自 {@code applicationConfigManager.getSsl()}。
     *
     * @return SSL
     */
    public Optional<SslConfig> getSsl() {
        return applicationConfigManager.getSsl();
    }

    /**
     * 结果取自 {@code applicationConfigManager.getDefaultConfigCenter()}。
     */
    public Optional<Collection<ConfigCenterConfig>> getDefaultConfigCenter() {
        return applicationConfigManager.getDefaultConfigCenter();
    }

    /**
     * 读取配置中心。结果取自 {@code applicationConfigManager.getConfigCenter(id)}。
     *
     * @param id 标识
     * @return 配置中心
     */
    public Optional<ConfigCenterConfig> getConfigCenter(String id) {
        return applicationConfigManager.getConfigCenter(id);
    }

    /**
     * 结果取自 {@code applicationConfigManager.getConfigCenters()}。
     */
    public Collection<ConfigCenterConfig> getConfigCenters() {
        return applicationConfigManager.getConfigCenters();
    }

    /**
     * 读取元数据配置集合。结果取自 {@code applicationConfigManager.getMetadataConfigs()}。
     *
     * @return 元数据配置集合
     */
    public Collection<MetadataReportConfig> getMetadataConfigs() {
        return applicationConfigManager.getMetadataConfigs();
    }

    /**
     * 读取默认元数据配置集合。
     * 结果取自 {@code applicationConfigManager.getDefaultMetadataConfigs()}。
     *
     * @return 默认元数据配置集合
     */
    public Collection<MetadataReportConfig> getDefaultMetadataConfigs() {
        return applicationConfigManager.getDefaultMetadataConfigs();
    }

    /**
     * 读取协议。结果取自 {@code applicationConfigManager.getProtocol(idOrName)}。
     *
     * @return 协议
     */
    public Optional<ProtocolConfig> getProtocol(String idOrName) {
        return applicationConfigManager.getProtocol(idOrName);
    }

    /**
     * 读取默认协议集合。结果取自 {@code applicationConfigManager.getDefaultProtocols()}。
     *
     * @return 默认协议集合
     */
    public List<ProtocolConfig> getDefaultProtocols() {
        return applicationConfigManager.getDefaultProtocols();
    }

    /**
     * 读取协议集合。结果取自 {@code applicationConfigManager.getProtocols()}。
     *
     * @return 协议集合
     */
    public Collection<ProtocolConfig> getProtocols() {
        return applicationConfigManager.getProtocols();
    }

    /**
     * 读取注册中心。结果取自 {@code applicationConfigManager.getRegistry(id)}。
     *
     * @param id 标识
     * @return 注册中心
     */
    public Optional<RegistryConfig> getRegistry(String id) {
        return applicationConfigManager.getRegistry(id);
    }

    /**
     * 结果取自 {@code applicationConfigManager.getDefaultRegistries()}。
     */
    public List<RegistryConfig> getDefaultRegistries() {
        return applicationConfigManager.getDefaultRegistries();
    }

    /**
     * 结果取自 {@code applicationConfigManager.getRegistries()}。
     */
    public Collection<RegistryConfig> getRegistries() {
        return applicationConfigManager.getRegistries();
    }
}
