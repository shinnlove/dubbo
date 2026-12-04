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
package org.apache.dubbo.common.config;

import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.common.context.ModuleExt;
import org.apache.dubbo.common.extension.DisableInject;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.config.AbstractConfig;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 在 Dubbo SPI 配置中以 {@code moduleEnvironment} 登记到 {@link org.apache.dubbo.common.context.ModuleExt}。
 * 所在模块负责Dubbo 配置。
 */
public class ModuleEnvironment extends Environment implements ModuleExt {

    // delegate

    /** 记录 ModuleEnvironment 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(ModuleEnvironment.class);

    /** 字符串常量，取值为 {@code "moduleEnvironment"}。 */
    public static final String NAME = "moduleEnvironment";

    /** 初始化标志。 */
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    /** 模块作用域模型。 */
    private final ModuleModel moduleModel;

    /** 应用委托对象。 */
    private final Environment applicationDelegate;

    /** 由 {@link #destroy} 更新的状态。 */
    private OrderedPropertiesConfiguration orderedPropertiesConfiguration;

    /** 保存 {@link #getDynamicGlobalConfiguration} 返回的值。 */
    private CompositeConfiguration dynamicGlobalConfiguration;

    /** 动态配置。由 {@link #setDynamicConfiguration} 更新的状态。 */
    private DynamicConfiguration dynamicConfiguration;

    /**
     * 构造时保存模块作用域模型。
     *
     * @param moduleModel 模块作用域模型
     */
    public ModuleEnvironment(ModuleModel moduleModel) {
        super(moduleModel);
        this.moduleModel = moduleModel;
        this.applicationDelegate = moduleModel.getApplicationModel().modelEnvironment();
    }

    /**
     * 相关处理委托给 {@code initialized.compareAndSet}。
     *
     * @see org.apache.dubbo.common.config.Environment#initialize
     */
    @Override
    public void initialize() throws IllegalStateException {
        if (initialized.compareAndSet(false, true)) {
            this.orderedPropertiesConfiguration = new OrderedPropertiesConfiguration(moduleModel);
        }
    }

    /**
     * 相关处理委托给 {@code compositeConfiguration.addConfiguration}。
     *
     * @param config 配置
     * @param prefix 前缀
     * @see org.apache.dubbo.common.config.Environment#getPrefixedConfiguration
     */
    @Override
    public Configuration getPrefixedConfiguration(AbstractConfig config, String prefix) {
        CompositeConfiguration compositeConfiguration = new CompositeConfiguration();
        compositeConfiguration.addConfiguration(applicationDelegate.getPrefixedConfiguration(config, prefix));
        compositeConfiguration.addConfiguration(orderedPropertiesConfiguration);

        return new PrefixedConfiguration(compositeConfiguration, prefix);
    }

    /**
     * 读取配置。相关处理委托给 {@code configuration.addConfiguration}。
     *
     * @see org.apache.dubbo.common.config.Environment#getConfiguration
     */
    @Override
    public CompositeConfiguration getConfiguration() {
        if (globalConfiguration == null) {
            CompositeConfiguration configuration = new CompositeConfiguration();
            configuration.addConfiguration(applicationDelegate.getConfiguration());
            configuration.addConfiguration(orderedPropertiesConfiguration);
            globalConfiguration = configuration;
        }
        return globalConfiguration;
    }

    /**
     * 通过 {@code maps} 追加条目。
     *
     * @param config 配置
     * @param prefix 前缀
     * @see org.apache.dubbo.common.config.Environment#getConfigurationMaps(org.apache.dubbo.config.AbstractConfig,String)
     */
    @Override
    public List<Map<String, String>> getConfigurationMaps(AbstractConfig config, String prefix) {
        List<Map<String, String>> maps = applicationDelegate.getConfigurationMaps(config, prefix);
        maps.add(orderedPropertiesConfiguration.getProperties());
        return maps;
    }

    /**
     * 其中读取配置的步骤交给 {@link #getConfiguration}。
     *
     * @see org.apache.dubbo.common.config.Environment#getDynamicGlobalConfiguration
     */
    @Override
    public Configuration getDynamicGlobalConfiguration() {
        if (dynamicConfiguration == null) {
            CompositeConfiguration configuration = new CompositeConfiguration();
            configuration.addConfiguration(applicationDelegate.getDynamicGlobalConfiguration());
            configuration.addConfiguration(orderedPropertiesConfiguration);
            return configuration;
        }

        if (dynamicGlobalConfiguration == null) {
            dynamicGlobalConfiguration = new CompositeConfiguration();
            dynamicGlobalConfiguration.addConfiguration(dynamicConfiguration);
            dynamicGlobalConfiguration.addConfiguration(getConfiguration());
        }
        return dynamicGlobalConfiguration;
    }

    /**
     * 读取动态配置。动态配置为空时返回 {@code applicationDelegate.getDynamicConfiguration()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getDynamicConfiguration
     */
    @Override
    public Optional<DynamicConfiguration> getDynamicConfiguration() {
        if (dynamicConfiguration == null) {
            return applicationDelegate.getDynamicConfiguration();
        }
        return Optional.ofNullable(dynamicConfiguration);
    }

    /**
     * 设置动态配置。
     *
     * @param dynamicConfiguration 动态配置
     * @see org.apache.dubbo.common.config.Environment#setDynamicConfiguration
     */
    @Override
    @DisableInject
    public void setDynamicConfiguration(DynamicConfiguration dynamicConfiguration) {
        this.dynamicConfiguration = dynamicConfiguration;
    }

    /**
     * 将 {@code null} 保存到字段 {@code orderedPropertiesConfiguration}。
     *
     * @see org.apache.dubbo.common.config.Environment#destroy
     */
    @Override
    public void destroy() throws IllegalStateException {
        super.destroy();
        this.orderedPropertiesConfiguration = null;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code applicationDelegate.setLocalMigrationRule(localMigrationRule)}。
     *
     * @see org.apache.dubbo.common.config.Environment#setLocalMigrationRule
     */
    @Override
    @DisableInject
    public void setLocalMigrationRule(String localMigrationRule) {
        applicationDelegate.setLocalMigrationRule(localMigrationRule);
    }

    /**
     * 设置外部配置映射表。
     * 具体调用 {@code applicationDelegate.setExternalConfigMap(externalConfiguration)}。
     *
     * @param externalConfiguration 外部配置
     * @see org.apache.dubbo.common.config.Environment#setExternalConfigMap
     */
    @Override
    @DisableInject
    public void setExternalConfigMap(Map<String, String> externalConfiguration) {
        applicationDelegate.setExternalConfigMap(externalConfiguration);
    }

    /**
     * 设置应用外部配置映射表。
     * 具体调用 {@code applicationDelegate.setAppExternalConfigMap(appExternalConfiguration)}。
     *
     * @param appExternalConfiguration 应用外部配置
     * @see org.apache.dubbo.common.config.Environment#setAppExternalConfigMap
     */
    @Override
    @DisableInject
    public void setAppExternalConfigMap(Map<String, String> appExternalConfiguration) {
        applicationDelegate.setAppExternalConfigMap(appExternalConfiguration);
    }

    /**
     * 设置应用配置映射表。
     * 具体调用 {@code applicationDelegate.setAppConfigMap(appConfiguration)}。
     *
     * @param appConfiguration 应用配置
     * @see org.apache.dubbo.common.config.Environment#setAppConfigMap
     */
    @Override
    @DisableInject
    public void setAppConfigMap(Map<String, String> appConfiguration) {
        applicationDelegate.setAppConfigMap(appConfiguration);
    }

    /**
     * 读取外部配置映射表。结果取自 {@code applicationDelegate.getExternalConfigMap()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getExternalConfigMap
     */
    @Override
    public Map<String, String> getExternalConfigMap() {
        return applicationDelegate.getExternalConfigMap();
    }

    /**
     * 读取应用外部配置映射表。结果取自 {@code applicationDelegate.getAppExternalConfigMap()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getAppExternalConfigMap
     */
    @Override
    public Map<String, String> getAppExternalConfigMap() {
        return applicationDelegate.getAppExternalConfigMap();
    }

    /**
     * 读取应用配置映射表。结果取自 {@code applicationDelegate.getAppConfigMap()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getAppConfigMap
     */
    @Override
    public Map<String, String> getAppConfigMap() {
        return applicationDelegate.getAppConfigMap();
    }

    /**
     * 更新外部配置映射表。
     * 具体调用 {@code applicationDelegate.updateExternalConfigMap(externalMap)}。
     *
     * @param externalMap 外部映射表
     * @see org.apache.dubbo.common.config.Environment#updateExternalConfigMap
     */
    @Override
    public void updateExternalConfigMap(Map<String, String> externalMap) {
        applicationDelegate.updateExternalConfigMap(externalMap);
    }

    /**
     * 更新应用外部配置映射表。
     * 具体调用 {@code applicationDelegate.updateAppExternalConfigMap(externalMap)}。
     *
     * @param externalMap 外部映射表
     * @see org.apache.dubbo.common.config.Environment#updateAppExternalConfigMap
     */
    @Override
    public void updateAppExternalConfigMap(Map<String, String> externalMap) {
        applicationDelegate.updateAppExternalConfigMap(externalMap);
    }

    /**
     * 更新应用配置映射表。具体调用 {@code applicationDelegate.updateAppConfigMap(map)}。
     *
     * @param map 映射表
     * @see org.apache.dubbo.common.config.Environment#updateAppConfigMap
     */
    @Override
    public void updateAppConfigMap(Map<String, String> map) {
        applicationDelegate.updateAppConfigMap(map);
    }

    /**
     * 读取属性集合配置。结果取自 {@code applicationDelegate.getPropertiesConfiguration()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getPropertiesConfiguration
     */
    @Override
    public PropertiesConfiguration getPropertiesConfiguration() {
        return applicationDelegate.getPropertiesConfiguration();
    }

    /**
     * 读取系统配置。结果取自 {@code applicationDelegate.getSystemConfiguration()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getSystemConfiguration
     */
    @Override
    public SystemConfiguration getSystemConfiguration() {
        return applicationDelegate.getSystemConfiguration();
    }

    /**
     * 读取配置环境配置。结果取自 {@code applicationDelegate.getEnvironmentConfiguration()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getEnvironmentConfiguration
     */
    @Override
    public EnvironmentConfiguration getEnvironmentConfiguration() {
        return applicationDelegate.getEnvironmentConfiguration();
    }

    /**
     * 读取外部配置。结果取自 {@code applicationDelegate.getExternalConfiguration()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getExternalConfiguration
     */
    @Override
    public InmemoryConfiguration getExternalConfiguration() {
        return applicationDelegate.getExternalConfiguration();
    }

    /**
     * 读取应用外部配置。结果取自 {@code applicationDelegate.getAppExternalConfiguration()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getAppExternalConfiguration
     */
    @Override
    public InmemoryConfiguration getAppExternalConfiguration() {
        return applicationDelegate.getAppExternalConfiguration();
    }

    /**
     * 读取应用配置。结果取自 {@code applicationDelegate.getAppConfiguration()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getAppConfiguration
     */
    @Override
    public InmemoryConfiguration getAppConfiguration() {
        return applicationDelegate.getAppConfiguration();
    }

    /**
     * 结果取自 {@code applicationDelegate.getLocalMigrationRule()}。
     *
     * @see org.apache.dubbo.common.config.Environment#getLocalMigrationRule
     */
    @Override
    public String getLocalMigrationRule() {
        return applicationDelegate.getLocalMigrationRule();
    }

    /**
     * 相关处理委托给 {@code orderedPropertiesConfiguration.refresh}。
     *
     * @see org.apache.dubbo.common.config.Environment#refreshClassLoaders
     */
    @Override
    public synchronized void refreshClassLoaders() {
        orderedPropertiesConfiguration.refresh();
        applicationDelegate.refreshClassLoaders();
    }
}
