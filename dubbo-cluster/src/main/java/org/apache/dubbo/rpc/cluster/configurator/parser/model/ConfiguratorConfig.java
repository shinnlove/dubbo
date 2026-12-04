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
package org.apache.dubbo.rpc.cluster.configurator.parser.model;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 保存消费端集群调用所需的配置版本、作用域、键。相关操作从 {@code parseFromMap} 进入。
 */
public class ConfiguratorConfig {
    /** 字符串常量，取值为 {@code "MATCH_CONDITION"}。 */
    public static final String MATCH_CONDITION = "MATCH_CONDITION";

    /** 字符串常量，取值为 {@code "service"}。 */
    public static final String SCOPE_SERVICE = "service";

    /** 字符串常量，取值为 {@code "application"}。 */
    public static final String SCOPE_APPLICATION = "application";

    /** 参数键，取值为 {@code "configVersion"}。 */
    public static final String CONFIG_VERSION_KEY = "configVersion";

    /** 参数键，取值为 {@code "scope"}。 */
    public static final String SCOPE_KEY = "scope";

    /** 参数键，取值为 {@code "key"}。 */
    public static final String CONFIG_KEY = "key";

    /** 参数键，取值为 {@code "enabled"}。 */
    public static final String ENABLED_KEY = "enabled";

    /** 参数键，取值为 {@code "configs"}。 */
    public static final String CONFIGS_KEY = "configs";

    /** 配置版本。由 {@link #setConfigVersion} 更新，{@link #getConfigVersion} 读取。 */
    private String configVersion;

    /** 作用域。由 {@link #setScope} 更新，{@link #getScope} 读取。 */
    private String scope;

    /** 键。由 {@link #setKey} 更新，{@link #getKey} 读取。 */
    private String key;

    /** 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。 */
    private Boolean enabled = true;

    /** 配置集合。由 {@link #setConfigs} 更新，{@link #getConfigs} 读取。 */
    private List<ConfigItem> configs;

    /**
     * 相关处理委托给 {@code configuratorConfig.setConfigVersion}。
     *
     * @param map 映射表
     */
    @SuppressWarnings("unchecked")
    public static ConfiguratorConfig parseFromMap(Map<String, Object> map) {
        ConfiguratorConfig configuratorConfig = new ConfiguratorConfig();
        configuratorConfig.setConfigVersion((String) map.get(CONFIG_VERSION_KEY));
        configuratorConfig.setScope((String) map.get(SCOPE_KEY));
        configuratorConfig.setKey((String) map.get(CONFIG_KEY));

        Object enabled = map.get(ENABLED_KEY);
        if (enabled != null) {
            configuratorConfig.setEnabled(Boolean.parseBoolean(enabled.toString()));
        }

        Object configs = map.get(CONFIGS_KEY);
        if (configs != null && List.class.isAssignableFrom(configs.getClass())) {
            configuratorConfig.setConfigs(((List<Map<String, Object>>) configs)
                    .stream().map(ConfigItem::parseFromMap).collect(Collectors.toList()));
        }

        return configuratorConfig;
    }

    /**
     * 读取配置版本。
     *
     * @return 配置版本
     */
    public String getConfigVersion() {
        return configVersion;
    }

    /**
     * 设置配置版本。
     *
     * @param configVersion 配置版本
     */
    public void setConfigVersion(String configVersion) {
        this.configVersion = configVersion;
    }

    /**
     * 读取作用域。
     *
     * @return 作用域
     */
    public String getScope() {
        return scope;
    }

    /**
     * 设置作用域。
     *
     * @param scope 作用域
     */
    public void setScope(String scope) {
        this.scope = scope;
    }

    /**
     * 读取键。
     *
     * @return 键
     */
    public String getKey() {
        return key;
    }

    /**
     * 设置键。
     *
     * @param key 键
     */
    public void setKey(String key) {
        this.key = key;
    }

    /**
     * 读取启用标志。
     *
     * @return 启用标志
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启用标志。
     *
     * @param enabled 启用标志
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 读取配置集合。
     *
     * @return 配置集合
     */
    public List<ConfigItem> getConfigs() {
        return configs;
    }

    /**
     * 设置配置集合。
     *
     * @param configs 配置集合
     */
    public void setConfigs(List<ConfigItem> configs) {
        this.configs = configs;
    }
}
