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
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.UrlUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_VALUE;
import static org.apache.dubbo.common.constants.CommonConstants.CONFIG_CONFIGFILE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.CONFIG_ENABLE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PATH_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.RemotingConstants.BACKUP_KEY;
import static org.apache.dubbo.common.utils.PojoUtils.updatePropertyIfAbsent;
import static org.apache.dubbo.config.Constants.CONFIG_APP_CONFIGFILE_KEY;
import static org.apache.dubbo.config.Constants.ZOOKEEPER_PROTOCOL;

/**
 * Dubbo 配置中的 {@code ConfigCenterConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractConfig} 的约定。
 *
 * Configuration for the config center.
 */
public class ConfigCenterConfig extends AbstractConfig {

    /** 初始化标志。 */
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    /**
     * 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。
     *
     * The protocol used for accessing the config center.
     */
    private String protocol;

    /**
     * 地址。由 {@link #setAddress} 更新，{@link #getAddress} 读取。
     *
     * The address (URL or hostname) of the config center server.
     */
    private String address;

    /**
     * 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。
     *
     * The port number for the config center server.
     */
    private Integer port;

    /**
     * 集群。由 {@link #setCluster} 更新，{@link #getCluster} 读取。
     *
     * The config center cluster, its actual meaning may vary depending on the specific config center product.
     */
    private String cluster;

    /**
     * 命名空间。由 {@link #setNamespace} 更新，{@link #getNamespace} 读取。
     *
     * The namespace of the config center, generally used for multi-tenancy.
     * Its actual meaning depends on the specific config center you use. Default value is CommonConstants.DUBBO.
     */
    private String namespace;

    /**
     * 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。
     *
     * The group of the config center, often used to identify an isolated space for a batch of config items.
     * Its actual meaning depends on the specific config center you use. Default value is CommonConstants.DUBBO.
     */
    private String group;

    /**
     * 由 {@link #setUsername} 更新，{@link #getUsername} 读取。
     *
     * Username for authentication with the config center.
     */
    private String username;

    /**
     * 由 {@link #setPassword} 更新，{@link #getPassword} 读取。
     *
     * Password for authentication with the config center.
     */
    private String password;

    /**
     * 超时时间。由 {@link #setTimeout} 更新，{@link #getTimeout} 读取。
     *
     * The timeout for accessing the config center. Default value is 30000L.
     */
    private Long timeout;

    /**
     * 由 {@link #setHighestPriority} 更新，{@link #isHighestPriority} 读取。
     *
     * If the config center should have the highest priority and override all other configurations.
     * Deprecated and no longer used. Default value is true.
     */
    private Boolean highestPriority;

    /**
     * 由 {@link #setCheck} 更新，{@link #isCheck} 读取。
     *
     * Behavior when the initial connection attempt to the config center fails.
     * 'true' means interrupt the whole process once a failure occurs. Default value is true.
     */
    private Boolean check;

    /**
     * 配置文件。由 {@link #setConfigFile} 更新，{@link #getConfigFile} 读取。
     *
     * Key mapping for properties files. Most of the time, you do not need to change this parameter.
     * Default value is CommonConstants.DEFAULT_DUBBO_PROPERTIES.
     */
    private String configFile;

    /**
     * 应用配置文件。由 {@link #setAppConfigFile} 更新，{@link #getAppConfigFile} 读取。
     *
     * The properties file under 'configFile' is global shared, while '.properties' under this one is limited only to this application.
     */
    private String appConfigFile;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * Additional parameters specific to your config center product can be added here.
     * For example, with XML:
     * <dubbo:config-center>
     * <dubbo:parameter key="{your key}" value="{your value}" />
     * </dubbo:config-center>
     */
    private Map<String, String> parameters;

    /**
     * 外部配置的索引，映射类型为 {@code Map<String, String>}。
     *
     * External configuration for the config center.
     */
    private Map<String, String> externalConfiguration;

    /**
     * 应用外部配置的索引，映射类型为 {@code Map<String, String>}。
     *
     * Application-specific external configuration for the config center.
     */
    private Map<String, String> appExternalConfiguration;

    public ConfigCenterConfig() {}

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public ConfigCenterConfig(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 检查默认。相关处理委托给 {@code super.checkDefault}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#checkDefault
     */
    @Override
    protected void checkDefault() {
        super.checkDefault();

        if (namespace == null) {
            namespace = CommonConstants.DUBBO;
        }
        if (group == null) {
            group = CommonConstants.DUBBO;
        }
        if (timeout == null) {
            timeout = 30000L;
        }
        if (check == null) {
            check = true;
        }
        if (configFile == null) {
            configFile = CommonConstants.DEFAULT_DUBBO_PROPERTIES;
        }
    }

    /**
     * 转换为URL。通过 {@code map} 记录键值映射。
     *
     * @return 本次操作得到的 URL
     */
    public URL toUrl() {
        Map<String, String> map = new HashMap<>();
        appendParameters(map, this);
        if (StringUtils.isEmpty(address)) {
            address = ANYHOST_VALUE;
        }
        map.put(PATH_KEY, ConfigCenterConfig.class.getName());
        // use 'zookeeper' as the default config center.
        if (StringUtils.isEmpty(map.get(PROTOCOL_KEY))) {
            map.put(PROTOCOL_KEY, ZOOKEEPER_PROTOCOL);
        }
        return UrlUtils.parseURL(address, map).setScopeModel(getScopeModel());
    }

    /**
     * 检查当前状态。判定条件为 {@code initialized.compareAndSet(false, update)}。
     *
     * @return 条件是否成立
     */
    public boolean checkOrUpdateInitialized(boolean update) {
        return initialized.compareAndSet(false, update);
    }

    /**
     * 设置初始化标志。具体调用 {@code initialized.set(val)}。
     */
    public void setInitialized(boolean val) {
        initialized.set(val);
    }

    /**
     * 读取外部配置。
     *
     * @return 外部配置
     */
    public Map<String, String> getExternalConfiguration() {
        return externalConfiguration;
    }

    /**
     * 读取应用外部配置。
     *
     * @return 应用外部配置
     */
    public Map<String, String> getAppExternalConfiguration() {
        return appExternalConfiguration;
    }

    /**
     * 设置外部配置。
     *
     * @param externalConfiguration 外部配置
     */
    public void setExternalConfig(Map<String, String> externalConfiguration) {
        this.externalConfiguration = externalConfiguration;
    }

    /**
     * 设置应用外部配置。
     *
     * @param appExternalConfiguration 应用外部配置
     */
    public void setAppExternalConfig(Map<String, String> appExternalConfiguration) {
        this.appExternalConfiguration = appExternalConfiguration;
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
     * 读取地址。
     *
     * @return 地址
     */
    @Parameter(excluded = true)
    public String getAddress() {
        return address;
    }

    /**
     * 设置地址。
     *
     * @param address 地址
     */
    public void setAddress(String address) {
        this.address = address;
        if (address != null) {
            try {
                URL url = URL.valueOf(address);
                updatePropertyIfAbsent(this::getUsername, this::setUsername, url.getUsername());
                updatePropertyIfAbsent(this::getPassword, this::setPassword, url.getPassword());
                updatePropertyIfAbsent(this::getProtocol, this::setProtocol, url.getProtocol());
                updatePropertyIfAbsent(this::getPort, this::setPort, url.getPort());

                Map<String, String> params = url.getParameters();
                if (CollectionUtils.isNotEmptyMap(params)) {
                    params.remove(BACKUP_KEY);
                }
                updateParameters(params);
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * 读取端口。
     *
     * @return 端口
     */
    public Integer getPort() {
        return port;
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public void setPort(Integer port) {
        this.port = port;
    }

    /**
     * 读取集群。
     *
     * @return 集群
     */
    public String getCluster() {
        return cluster;
    }

    /**
     * 设置集群。
     *
     * @param cluster 集群
     */
    public void setCluster(String cluster) {
        this.cluster = cluster;
    }

    /**
     * 读取命名空间。
     *
     * @return 命名空间
     */
    public String getNamespace() {
        return namespace;
    }

    /**
     * 设置命名空间。
     *
     * @param namespace 命名空间
     */
    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    /**
     * 读取分组。
     *
     * @return 分组
     */
    public String getGroup() {
        return group;
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public void setGroup(String group) {
        this.group = group;
    }

    /**
     * 返回字段 {@code check}。
     *
     * @return 布尔结果
     */
    public Boolean isCheck() {
        return check;
    }

    /**
     * 将 {@code check} 保存到字段 {@code check}。
     */
    public void setCheck(Boolean check) {
        this.check = check;
    }

    /**
     * 返回字段 {@code highestPriority}。
     *
     * @return 布尔结果
     */
    @Deprecated
    @Parameter(key = CONFIG_ENABLE_KEY)
    public Boolean isHighestPriority() {
        return highestPriority;
    }

    /**
     * 将 {@code highestPriority} 保存到字段 {@code highestPriority}。
     */
    @Deprecated
    public void setHighestPriority(Boolean highestPriority) {
        this.highestPriority = highestPriority;
    }

    /**
     * 返回字段 {@code username}。
     */
    public String getUsername() {
        return username;
    }

    /**
     * 将 {@code username} 保存到字段 {@code username}。
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 返回字段 {@code password}。
     */
    public String getPassword() {
        return password;
    }

    /**
     * 将 {@code password} 保存到字段 {@code password}。
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 读取超时时间。
     *
     * @return 超时时间
     */
    public Long getTimeout() {
        return timeout;
    }

    /**
     * 设置超时时间。
     *
     * @param timeout 超时时间
     */
    public void setTimeout(Long timeout) {
        this.timeout = timeout;
    }

    /**
     * 读取配置文件。
     *
     * @return 配置文件
     */
    @Parameter(key = CONFIG_CONFIGFILE_KEY)
    public String getConfigFile() {
        return configFile;
    }

    /**
     * 设置配置文件。
     *
     * @param configFile 配置文件
     */
    public void setConfigFile(String configFile) {
        this.configFile = configFile;
    }

    /**
     * 读取应用配置文件。
     *
     * @return 应用配置文件
     */
    @Parameter(excluded = true, key = CONFIG_APP_CONFIGFILE_KEY)
    public String getAppConfigFile() {
        return appConfigFile;
    }

    /**
     * 设置应用配置文件。
     *
     * @param appConfigFile 应用配置文件
     */
    public void setAppConfigFile(String appConfigFile) {
        this.appConfigFile = appConfigFile;
    }

    /**
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /**
     * 设置参数集合。
     *
     * @param parameters 参数集合
     */
    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
    }

    /**
     * 判断有效条件是否成立。{@code StringUtils.isEmpty(address)} 成立时返回 {@code false}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#isValid
     */
    @Override
    @Parameter(excluded = true, attribute = false)
    public boolean isValid() {
        if (StringUtils.isEmpty(address)) {
            return false;
        }

        return address.contains("://") || StringUtils.isNotEmpty(protocol);
    }

    /**
     * 更新参数集合。{@code CollectionUtils.isEmptyMap(parameters)} 成立时直接结束处理。
     *
     * @param parameters 参数集合
     */
    public void updateParameters(Map<String, String> parameters) {
        if (CollectionUtils.isEmptyMap(parameters)) {
            return;
        }
        if (this.parameters == null) {
            this.parameters = parameters;
        } else {
            this.parameters.putAll(parameters);
        }
    }
}
