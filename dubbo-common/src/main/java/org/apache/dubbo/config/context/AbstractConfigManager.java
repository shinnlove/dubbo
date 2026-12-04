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

import org.apache.dubbo.common.config.CompositeConfiguration;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.config.Environment;
import org.apache.dubbo.common.config.PropertiesConfiguration;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.context.LifecycleAdapter;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.common.utils.ReflectUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.AbstractConfig;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ConfigKeys;
import org.apache.dubbo.config.MetadataReportConfig;
import org.apache.dubbo.config.MetricsConfig;
import org.apache.dubbo.config.ModuleConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.ReferenceConfigBase;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.ServiceConfigBase;
import org.apache.dubbo.config.SslConfig;
import org.apache.dubbo.config.TracingConfig;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static java.lang.Boolean.TRUE;
import static java.util.Collections.emptyMap;
import static java.util.Optional.ofNullable;
import static org.apache.dubbo.common.constants.CommonConstants.DUBBO;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_PROPERTY_TYPE_MISMATCH;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_UNEXPECTED_EXCEPTION;
import static org.apache.dubbo.config.AbstractConfig.getTagName;

/**
 * Dubbo 配置中的管理器。
 * 承接 {@link org.apache.dubbo.common.context.LifecycleAdapter} 的约定。
 */
public abstract class AbstractConfigManager extends LifecycleAdapter {

    /** 字符串常量，取值为 {@code "getName"}。 */
    private static final String CONFIG_NAME_READ_METHOD = "getName";

    /** 记录 AbstractConfigManager 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(AbstractConfigManager.class);

    /** 唯一配置类型集合。 */
    private static final Set<Class<? extends AbstractConfig>> uniqueConfigTypes = new ConcurrentHashSet<>();

    /** 配置集合缓存的索引，映射类型为 {@code ConcurrentHashMap<String, Map<String, AbstractConfig>>}。 */
    final ConcurrentHashMap<String, Map<String, AbstractConfig>> configsCache = new ConcurrentHashMap<>();

    /** {@code configIdIndexes}的索引，映射类型为 {@code ConcurrentHashMap<String, AtomicInteger>}。 */
    private final ConcurrentHashMap<String, AtomicInteger> configIdIndexes = new ConcurrentHashMap<>();

    /** 由 {@link #findDuplicatedConfig} 添加元素的集合抽象配置。 */
    protected Set<AbstractConfig> duplicatedConfigs = new ConcurrentHashSet<>();

    /** 当前作用域模型。 */
    protected final ScopeModel scopeModel;

    /** 应用作用域模型。 */
    protected final ApplicationModel applicationModel;

    /** 支持的配置类型集合。 */
    private final Collection<Class<? extends AbstractConfig>> supportedConfigTypes;

    /** 配置环境。 */
    private final Environment environment;

    /** 配置校验器。保存 {@link #getConfigValidator} 返回的值。 */
    private ConfigValidator configValidator;

    /** 初始化标志。 */
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    /** 配置模式。 */
    protected ConfigMode configMode = ConfigMode.STRICT;

    protected boolean ignoreDuplicatedInterface = false;

    static {
        // init unique config types
        // unique config in application
        uniqueConfigTypes.add(ApplicationConfig.class);
        uniqueConfigTypes.add(MonitorConfig.class);
        uniqueConfigTypes.add(MetricsConfig.class);
        uniqueConfigTypes.add(TracingConfig.class);
        uniqueConfigTypes.add(SslConfig.class);

        // unique config in each module
        uniqueConfigTypes.add(ModuleConfig.class);
    }

    /**
     * 构造时保存当前作用域模型、支持的配置类型集合。
     *
     * @param scopeModel 当前作用域模型
     * @param supportedConfigTypes 支持的配置类型集合
     */
    public AbstractConfigManager(
            ScopeModel scopeModel, Collection<Class<? extends AbstractConfig>> supportedConfigTypes) {
        this.scopeModel = scopeModel;
        this.applicationModel = ScopeModelUtil.getApplicationModel(scopeModel);
        this.supportedConfigTypes = supportedConfigTypes;
        environment = scopeModel.modelEnvironment();
    }

    /**
     * {@code !initialized.compareAndSet(false, true)} 成立时直接结束处理。
     * 通过 {@code map} 记录键值映射。
     *
     * @see org.apache.dubbo.common.context.LifecycleAdapter#initialize
     */
    @Override
    public void initialize() throws IllegalStateException {
        if (!initialized.compareAndSet(false, true)) {
            return;
        }
        CompositeConfiguration configuration = scopeModel.modelEnvironment().getConfiguration();

        // dubbo.config.mode
        String configModeStr = (String) configuration.getProperty(ConfigKeys.DUBBO_CONFIG_MODE);
        try {
            if (StringUtils.hasText(configModeStr)) {
                this.configMode = ConfigMode.valueOf(configModeStr.toUpperCase());
            }
        } catch (Exception e) {
            String msg = "Illegal '" + ConfigKeys.DUBBO_CONFIG_MODE + "' config value [" + configModeStr
                    + "], available values " + Arrays.toString(ConfigMode.values());
            logger.error(COMMON_PROPERTY_TYPE_MISMATCH, "", "", msg, e);
            throw new IllegalArgumentException(msg, e);
        }

        // dubbo.config.ignore-duplicated-interface
        String ignoreDuplicatedInterfaceStr =
                (String) configuration.getProperty(ConfigKeys.DUBBO_CONFIG_IGNORE_DUPLICATED_INTERFACE);
        if (ignoreDuplicatedInterfaceStr != null) {
            this.ignoreDuplicatedInterface = Boolean.parseBoolean(ignoreDuplicatedInterfaceStr);
        }

        // print
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(ConfigKeys.DUBBO_CONFIG_MODE, configMode);
        map.put(ConfigKeys.DUBBO_CONFIG_IGNORE_DUPLICATED_INTERFACE, this.ignoreDuplicatedInterface);
        logger.info("Config settings: " + map);
    }

    /**
     * 添加配置。配置为空时返回 {@code null}。
     *
     * Add the dubbo {@link AbstractConfig config}
     *
     * @param config the dubbo {@link AbstractConfig config}
     */
    public final <T extends AbstractConfig> T addConfig(AbstractConfig config) {
        if (config == null) {
            return null;
        }
        // ignore MethodConfig
        if (!isSupportConfigType(config.getClass())) {
            throw new IllegalArgumentException("Unsupported config type: " + config);
        }

        if (config.getScopeModel() != scopeModel) {
            config.setScopeModel(scopeModel);
        }

        Class<? extends AbstractConfig> targetConfigType = getTargetConfigType(config.getClass());

        Map<String, AbstractConfig> configsMap = ConcurrentHashMapUtils.computeIfAbsent(
                configsCache, getTagName(targetConfigType), type -> new ConcurrentHashMap<>());

        // fast check duplicated equivalent config before write lock
        if (!(config instanceof ReferenceConfigBase || config instanceof ServiceConfigBase)) {
            for (AbstractConfig value : configsMap.values()) {
                if (value.equals(config)) {
                    return (T) value;
                }
            }
        }

        // lock by config type
        synchronized (configsMap) {
            return (T) addIfAbsent(config, configsMap, targetConfigType);
        }
    }

    /**
     * 判断支持工具配置类型条件是否成立。判定条件为 {@code getTargetConfigType(type) != null}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    protected boolean isSupportConfigType(Class<? extends AbstractConfig> type) {
        return getTargetConfigType(type) != null;
    }

    /**
     * 读取目标配置类型。相关处理委托给 {@code supportedConfigType.isAssignableFrom}。
     *
     * @param type 类型
     * @return 目标配置类型
     */
    protected Class<? extends AbstractConfig> getTargetConfigType(Class<? extends AbstractConfig> type) {
        for (Class<? extends AbstractConfig> supportedConfigType : supportedConfigTypes) {
            if (supportedConfigType.isAssignableFrom(type)) {
                return supportedConfigType;
            }
        }
        return null;
    }

    /**
     * {@code config == null || configsMap == null} 成立时返回 {@code config}。
     * 内部调用 {@link #findDuplicatedConfig}。
     *
     * Add config
     *
     * @param config
     * @param configsMap
     * @return the existing equivalent config or the new adding config
     * @throws IllegalStateException
     * @param targetConfigType 目标配置类型
     */
    private <C extends AbstractConfig> C addIfAbsent(
            C config, Map<String, C> configsMap, Class<? extends AbstractConfig> targetConfigType)
            throws IllegalStateException {

        if (config == null || configsMap == null) {
            return config;
        }

        // find by value
        Optional<C> prevConfig = findDuplicatedConfig(configsMap, config);
        if (prevConfig.isPresent()) {
            return prevConfig.get();
        }

        String key = config.getId();
        if (key == null) {
            do {
                // generate key if id is not set
                key = generateConfigId(config);
            } while (configsMap.containsKey(key));
        }

        C existedConfig = configsMap.get(key);
        if (existedConfig != null && !isEquals(existedConfig, config)) {
            String type = targetConfigType.getSimpleName();
            logger.warn(
                    COMMON_UNEXPECTED_EXCEPTION,
                    "",
                    "",
                    String.format(
                            "Duplicate %s found, there already has one default %s or more than two %ss have the same id, "
                                    + "you can try to give each %s a different id, override previous config with later config. id: %s, prev: %s, later: %s",
                            type, type, type, type, key, existedConfig, config));
        }

        // override existed config if any
        configsMap.put(key, config);
        return config;
    }

    /**
     * {@code config.getId() != null} 成立时返回 {@code configsMap.remove(config.getId(), config)}。
     * 通过 {@code configsMap} 移除相应条目。
     *
     * @param config 配置
     * @param configsMap 配置集合映射表
     * @return 条件是否成立
     */
    protected <C extends AbstractConfig> boolean removeIfAbsent(C config, Map<String, C> configsMap) {
        if (config.getId() != null) {
            return configsMap.remove(config.getId(), config);
        }
        return configsMap.values().removeIf(c -> config == c);
    }

    /**
     * 判断唯一配置条件是否成立。
     * {@code uniqueConfigTypes.contains(config.getClass())} 成立时返回 {@code true}。
     *
     * @param config 配置
     * @return 条件是否成立
     */
    protected boolean isUniqueConfig(AbstractConfig config) {
        if (uniqueConfigTypes.contains(config.getClass())) {
            return true;
        }
        for (Class<? extends AbstractConfig> uniqueConfigType : uniqueConfigTypes) {
            if (uniqueConfigType.isAssignableFrom(config.getClass())) {
                return true;
            }
        }
        return false;
    }

    /**
     * {@code size < 1} 成立时返回 {@code null}。
     * 其中读取配置集合映射表的步骤交给 {@code getConfigsMap}。
     *
     * @param configType 配置类型
     */
    protected <C extends AbstractConfig> C getSingleConfig(String configType) throws IllegalStateException {
        Map<String, AbstractConfig> configsMap = getConfigsMap(configType);
        int size = configsMap.size();
        if (size < 1) {
            //                throw new IllegalStateException("No such " + configType.getName() + " is found");
            return null;
        } else if (size > 1) {
            throw new IllegalStateException("Expected single instance of " + configType + ", but found " + size
                    + " instances, please remove redundant configs. instances: " + configsMap.values());
        }
        return (C) configsMap.values().iterator().next();
    }

    /**
     * 内部调用 {@link #findConfigByValue}。
     *
     * @param configsMap 配置集合映射表
     * @param config 配置
     */
    protected <C extends AbstractConfig> Optional<C> findDuplicatedConfig(Map<String, C> configsMap, C config) {

        // find by value
        Optional<C> prevConfig = findConfigByValue(configsMap.values(), config);
        if (prevConfig.isPresent()) {
            if (prevConfig.get() == config) {
                // the new one is same as existing one
                return prevConfig;
            }

            // ignore duplicated equivalent config
            if (logger.isInfoEnabled() && duplicatedConfigs.add(config)) {
                logger.info("Ignore duplicated config: " + config);
            }
            return prevConfig;
        }

        // check unique config
        return checkUniqueConfig(configsMap, config);
    }

    /**
     * 读取配置集合映射表。结果取自 {@code getConfigsMap(getTagName(cls))}。
     *
     * @return 配置集合映射表
     */
    public <C extends AbstractConfig> Map<String, C> getConfigsMap(Class<C> cls) {
        return getConfigsMap(getTagName(cls));
    }

    /**
     * 读取配置集合映射表。相关处理委托给 {@code configsCache.getOrDefault}。
     *
     * @param configType 配置类型
     * @return 配置集合映射表
     */
    protected <C extends AbstractConfig> Map<String, C> getConfigsMap(String configType) {
        return (Map<String, C>) configsCache.getOrDefault(configType, emptyMap());
    }

    /**
     * 读取配置集合。其中读取配置集合映射表的步骤交给 {@code getConfigsMap}。
     *
     * @param configType 配置类型
     * @return 配置集合
     */
    protected <C extends AbstractConfig> Collection<C> getConfigs(String configType) {
        return (Collection<C>) getConfigsMap(configType).values();
    }

    /**
     * 读取配置集合。其中读取配置集合映射表的步骤交给 {@code getConfigsMap}。
     *
     * @param configType 配置类型
     * @return 配置集合
     */
    public <C extends AbstractConfig> Collection<C> getConfigs(Class<C> configType) {
        return (Collection<C>) getConfigsMap(getTagName(configType)).values();
    }

    /**
     * 其中读取配置集合映射表的步骤交给 {@code getConfigsMap}。
     *
     * Get config by id
     *
     * @param configType
     * @param id
     * @return
     */
    protected <C extends AbstractConfig> C getConfigById(String configType, String id) {
        return (C) getConfigsMap(configType).get(id);
    }

    /**
     * 读取配置。内部调用 {@link #getConfigById}。
     *
     * Get config instance by id or by name
     *
     * @param cls      Config type
     * @param idOrName the id or name of the config
     * @return
     */
    public <T extends AbstractConfig> Optional<T> getConfig(Class<T> cls, String idOrName) {
        T config = getConfigById(getTagName(cls), idOrName);
        if (config == null) {
            config = getConfigByName(cls, idOrName);
        }
        return ofNullable(config);
    }

    /**
     * {@code configsMap.isEmpty()} 成立时返回 {@code null}。
     * 其中读取配置集合映射表的步骤交给 {@code getConfigsMap}。
     *
     * Get config by name if existed
     *
     * @param cls
     * @param name
     * @return
     */
    protected <C extends AbstractConfig> C getConfigByName(Class<? extends C> cls, String name) {
        Map<String, ? extends C> configsMap = getConfigsMap(cls);
        if (configsMap.isEmpty()) {
            return null;
        }
        // try to find config by name
        if (ReflectUtils.hasMethod(cls, CONFIG_NAME_READ_METHOD)) {
            List<C> list = configsMap.values().stream()
                    .filter(cfg -> name.equals(getConfigName(cfg)))
                    .collect(Collectors.toList());
            if (list.size() > 1) {
                throw new IllegalStateException("Found more than one config by name: " + name + ", instances: " + list
                        + ". Please remove redundant configs or get config by id.");
            } else if (list.size() == 1) {
                return list.get(0);
            }
        }
        return null;
    }

    /**
     * 读取配置名称。相关处理委托给 {@code ReflectUtils.getProperty}。
     *
     * @param config 配置
     * @return 配置名称
     */
    private <C extends AbstractConfig> String getConfigName(C config) {
        try {
            return ReflectUtils.getProperty(config, CONFIG_NAME_READ_METHOD);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * {@code prevConfig.isPresent()} 成立时返回 {@code prevConfig}。
     * 相关处理委托给 {@code values.stream}。
     *
     * @param values 多个值
     * @param config 配置
     */
    protected <C extends AbstractConfig> Optional<C> findConfigByValue(Collection<C> values, C config) {
        // 1. find same config instance (speed up raw api usage)
        Optional<C> prevConfig = values.stream().filter(val -> val == config).findFirst();
        if (prevConfig.isPresent()) {
            return prevConfig;
        }

        // 2. find equal config
        prevConfig = values.stream().filter(val -> isEquals(val, config)).findFirst();
        return prevConfig;
    }

    /**
     * {@code oldOne == newOne} 成立时返回 {@code true}。
     * 相关处理委托给 {@code oldOne.refresh}。
     *
     * @return 条件是否成立
     */
    protected boolean isEquals(AbstractConfig oldOne, AbstractConfig newOne) {
        if (oldOne == newOne) {
            return true;
        }
        if (oldOne == null || newOne == null) {
            return false;
        }
        if (oldOne.getClass() != newOne.getClass()) {
            return false;
        }
        // make both are refreshed or none is refreshed
        if (oldOne.isRefreshed() || newOne.isRefreshed()) {
            if (!oldOne.isRefreshed()) {
                oldOne.refresh();
            }
            if (!newOne.isRefreshed()) {
                newOne.refresh();
            }
        }
        return oldOne.equals(newOne);
    }

    /**
     * 生成配置标识。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param config 配置
     */
    protected <C extends AbstractConfig> String generateConfigId(C config) {
        String tagName = getTagName(config.getClass());
        int idx = ConcurrentHashMapUtils.computeIfAbsent(configIdIndexes, tagName, clazz -> new AtomicInteger(0))
                .incrementAndGet();
        return tagName + "#" + idx;
    }

    /**
     * 读取默认配置集合。结果取自 {@code getDefaultConfigs(getConfigsMap(getTagName(cls)))}。
     *
     * @return 默认配置集合
     */
    public <C extends AbstractConfig> List<C> getDefaultConfigs(Class<C> cls) {
        return getDefaultConfigs(getConfigsMap(getTagName(cls)));
    }

    /**
     * 判断默认配置条件是否成立。判定条件为 {@code config.isDefault()}。
     *
     * @param config 配置
     * @return 布尔结果
     */
    static <C extends AbstractConfig> Boolean isDefaultConfig(C config) {
        return config.isDefault();
    }

    /**
     * 读取默认配置集合。{@code !list.isEmpty()} 成立时返回 {@code list}。
     *
     * @param configsMap 配置集合映射表
     * @return 默认配置集合
     */
    static <C extends AbstractConfig> List<C> getDefaultConfigs(Map<String, C> configsMap) {
        // find isDefault() == true
        List<C> list = configsMap.values().stream()
                .filter(c -> TRUE.equals(AbstractConfigManager.isDefaultConfig(c)))
                .collect(Collectors.toList());
        if (!list.isEmpty()) {
            return list;
        }

        // find isDefault() == null
        list = configsMap.values().stream()
                .filter(c -> AbstractConfigManager.isDefaultConfig(c) == null)
                .collect(Collectors.toList());
        return list;

        // exclude isDefault() == false
    }

    /**
     * 检查唯一配置。其中判断唯一配置条件是否成立的步骤交给 {@link #isUniqueConfig}。
     *
     * @param configsMap 配置集合映射表
     * @param config 配置
     */
    protected <C extends AbstractConfig> Optional<C> checkUniqueConfig(Map<String, C> configsMap, C config) {
        if (configsMap.size() > 0 && isUniqueConfig(config)) {
            C oldOne = configsMap.values().iterator().next();
            String configName = oldOne.getClass().getSimpleName();
            String msgPrefix = "Duplicate Configs found for " + configName + ", only one unique " + configName
                    + " is allowed for one application. previous: " + oldOne + ", later: " + config
                    + ". According to config mode [" + configMode + "], ";
            switch (configMode) {
                case STRICT: {
                    if (!isEquals(oldOne, config)) {
                        throw new IllegalStateException(
                                msgPrefix + "please remove redundant configs and keep only one.");
                    }
                    break;
                }
                case IGNORE: {
                    // ignore later config
                    if (logger.isWarnEnabled() && duplicatedConfigs.add(config)) {
                        logger.warn(
                                COMMON_UNEXPECTED_EXCEPTION,
                                "",
                                "",
                                msgPrefix + "keep previous config and ignore later config");
                    }
                    return Optional.of(oldOne);
                }
                case OVERRIDE: {
                    // clear previous config, add new config
                    configsMap.clear();
                    if (logger.isWarnEnabled() && duplicatedConfigs.add(config)) {
                        logger.warn(
                                COMMON_UNEXPECTED_EXCEPTION,
                                "",
                                "",
                                msgPrefix + "override previous config with later config");
                    }
                    break;
                }
                case OVERRIDE_ALL: {
                    // override old one's properties with the new one
                    oldOne.overrideWithConfig(config, true);
                    if (logger.isWarnEnabled() && duplicatedConfigs.add(config)) {
                        logger.warn(
                                COMMON_UNEXPECTED_EXCEPTION,
                                "",
                                "",
                                msgPrefix + "override previous config with later config");
                    }
                    return Optional.of(oldOne);
                }
                case OVERRIDE_IF_ABSENT: {
                    // override old one's properties with the new one
                    oldOne.overrideWithConfig(config, false);
                    if (logger.isWarnEnabled() && duplicatedConfigs.add(config)) {
                        logger.warn(
                                COMMON_UNEXPECTED_EXCEPTION,
                                "",
                                "",
                                msgPrefix + "override previous config with later config");
                    }
                    return Optional.of(oldOne);
                }
            }
        }
        return Optional.empty();
    }

    /**
     * 加载配置集合。
     */
    public abstract void loadConfigs();

    /**
     * 内部调用 {@link #getConfigIdsFromProps}。
     */
    public <T extends AbstractConfig> List<T> loadConfigsOfTypeFromProps(Class<T> cls) {
        List<T> tmpConfigs = new ArrayList<>();
        PropertiesConfiguration properties = environment.getPropertiesConfiguration();

        // load multiple configs with id
        Set<String> configIds = this.getConfigIdsFromProps(cls);
        configIds.forEach(id -> {
            if (!this.getConfig(cls, id).isPresent()) {
                T config;
                try {
                    config = createConfig(cls, scopeModel);
                    config.setId(id);
                } catch (Exception e) {
                    throw new IllegalStateException(
                            "create config instance failed, id: " + id + ", type:" + cls.getSimpleName());
                }

                String key = null;
                boolean addDefaultNameConfig = false;
                try {
                    // add default name config (same as id), e.g. dubbo.protocols.rest.port=1234
                    key = DUBBO + "." + AbstractConfig.getPluralTagName(cls) + "." + id + ".name";
                    if (properties.getProperty(key) == null) {
                        properties.setProperty(key, id);
                        addDefaultNameConfig = true;
                    }

                    config.refresh();
                    this.addConfig(config);
                    tmpConfigs.add(config);
                } catch (Exception e) {
                    logger.error(
                            COMMON_PROPERTY_TYPE_MISMATCH,
                            "",
                            "",
                            "load config failed, id: " + id + ", type:" + cls.getSimpleName(),
                            e);
                    throw new IllegalStateException("load config failed, id: " + id + ", type:" + cls.getSimpleName());
                } finally {
                    if (addDefaultNameConfig && key != null) {
                        properties.remove(key);
                    }
                }
            }
        });

        // If none config of the type, try load single config
        if (this.getConfigs(cls).isEmpty()) {
            // load single config
            List<Map<String, String>> configurationMaps = environment.getConfigurationMaps();
            if (ConfigurationUtils.hasSubProperties(configurationMaps, AbstractConfig.getTypePrefix(cls))) {
                T config;
                try {
                    config = createConfig(cls, scopeModel);
                    config.refresh();
                } catch (Exception e) {
                    throw new IllegalStateException(
                            "create default config instance failed, type:" + cls.getSimpleName(), e);
                }

                this.addConfig(config);
                tmpConfigs.add(config);
            }
        }

        return tmpConfigs;
    }

    /**
     * 创建配置。相关处理委托给 {@code config.setScopeModel}。
     *
     * @param scopeModel 当前作用域模型
     */
    private <T extends AbstractConfig> T createConfig(Class<T> cls, ScopeModel scopeModel)
            throws ReflectiveOperationException {
        T config = cls.getDeclaredConstructor().newInstance();
        config.setScopeModel(scopeModel);
        return config;
    }

    /**
     * 相关处理委托给 {@code AbstractConfig.getPluralTagName}。
     *
     * Search props and extract config ids of specify type.
     * <pre>
     * # properties
     * dubbo.registries.registry1.address=xxx
     * dubbo.registries.registry2.port=xxx
     *
     * # extract
     * Set configIds = getConfigIds(RegistryConfig.class)
     *
     * # result
     * configIds: ["registry1", "registry2"]
     * </pre>
     *
     * @param clazz config type
     * @return ids of specify config type
     */
    private Set<String> getConfigIdsFromProps(Class<? extends AbstractConfig> clazz) {
        String prefix = CommonConstants.DUBBO + "." + AbstractConfig.getPluralTagName(clazz) + ".";
        return ConfigurationUtils.getSubIds(environment.getConfigurationMaps(), prefix);
    }

    /**
     * {@code isRequired(configType) && configs.isEmpty()} 成立时抛出 {@code IllegalStateException}。
     * 内部调用 {@link #shouldAddDefaultConfig}。
     *
     * @param configType 配置类型
     */
    protected <T extends AbstractConfig> void checkDefaultAndValidateConfigs(Class<T> configType) {
        try {
            if (shouldAddDefaultConfig(configType)) {
                T config = createConfig(configType, scopeModel);
                config.refresh();
                if (!isNeedValidation(config) || config.isValid()) {
                    this.addConfig(config);
                } else {
                    logger.info("Ignore invalid config: " + config);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Add default config failed: " + configType.getSimpleName(), e);
        }

        // validate configs
        Collection<T> configs = this.getConfigs(configType);
        if (getConfigValidator() != null) {
            for (T config : configs) {
                getConfigValidator().validate(config);
            }
        }

        // check required default
        if (isRequired(configType) && configs.isEmpty()) {
            throw new IllegalStateException("Default config not found for " + configType.getSimpleName());
        }
    }

    /**
     * 检查当前状态。判定条件为 {@code !(config instanceof MetadataReportConfig)}。
     *
     * The component configuration that does not affect the main process does not need to be verified.
     *
     * @param config
     * @param <T>
     * @return
     */
    protected <T extends AbstractConfig> boolean isNeedValidation(T config) {
        return !(config instanceof MetadataReportConfig);
    }

    /**
     * 读取配置校验器。相关处理委托给 {@code applicationModel.getBeanFactory}。
     *
     * @return 配置校验器
     */
    private ConfigValidator getConfigValidator() {
        if (configValidator == null) {
            configValidator = applicationModel.getBeanFactory().getBean(ConfigValidator.class);
        }
        return configValidator;
    }

    /**
     * 判断必填条件是否成立。
     *
     * The configuration that does not affect the main process is not necessary.
     *
     * @param clazz
     * @param <T>
     * @return
     */
    protected <T extends AbstractConfig> boolean isRequired(Class<T> clazz) {
        return clazz != RegistryConfig.class
                && clazz != MetadataReportConfig.class
                && clazz != MonitorConfig.class
                && clazz != MetricsConfig.class
                && clazz != TracingConfig.class;
    }

    /**
     * {@code !isRequired(clazz)} 成立时返回 {@code false}。
     * 其中判断必填条件是否成立的步骤交给 {@link #isRequired}。
     *
     * @param clazz Java类型
     * @return 条件是否成立
     */
    private <T extends AbstractConfig> boolean shouldAddDefaultConfig(Class<T> clazz) {
        // Configurations that are not required will not be automatically added to the default configuration
        if (!isRequired(clazz)) {
            return false;
        }
        return this.getDefaultConfigs(clazz).isEmpty();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    public void refreshAll() {}

    /**
     * 移除配置。配置为空时返回 {@code false}。
     *
     * In some scenario,  we may need to add and remove ServiceConfig or ReferenceConfig dynamically.
     *
     * @param config the config instance to remove.
     * @return
     */
    public boolean removeConfig(AbstractConfig config) {
        if (config == null) {
            return false;
        }

        Map<String, AbstractConfig> configs = configsCache.get(getTagName(config.getClass()));
        if (CollectionUtils.isNotEmptyMap(configs)) {
            // lock by config type
            synchronized (configs) {
                return removeIfAbsent(config, configs);
            }
        }
        return false;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code clear()}。
     *
     * @see org.apache.dubbo.common.context.LifecycleAdapter#destroy
     */
    @Override
    public void destroy() throws IllegalStateException {
        clear();
    }

    /**
     * 执行期间清空 {@code this.configsCache}。
     */
    public void clear() {
        this.configsCache.clear();
        this.configIdIndexes.clear();
        this.duplicatedConfigs.clear();
    }

    /**
     * 判断初始化条件是否成立。判定条件为 {@code initialized.get()}。
     *
     * @return 条件是否成立
     */
    public boolean isInitialized() {
        return initialized.get();
    }
}
