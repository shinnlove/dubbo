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

import org.apache.dubbo.config.ConfigCenterConfig;

import java.util.Map;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractBuilder} 的约定。
 *
 * This is a builder for build {@link ConfigCenterConfig}.
 *
 * @since 2.7
 */
public class ConfigCenterBuilder extends AbstractBuilder<ConfigCenterConfig, ConfigCenterBuilder> {

    /** 协议。由 {@link #protocol} 更新的状态。 */
    private String protocol;

    /** 地址。由 {@link #address} 更新的状态。 */
    private String address;

    /** 集群。由 {@link #cluster} 更新的状态。 */
    private String cluster;

    /** 命名空间。由 {@link #namespace} 更新的状态。 */
    private String namespace = "dubbo";

    /** 分组。由 {@link #group} 更新的状态。 */
    private String group = "dubbo";

    /** 由 {@link #username} 更新的状态。 */
    private String username;

    /** 由 {@link #password} 更新的状态。 */
    private String password;

    /** 超时时间。由 {@link #timeout} 更新的状态。 */
    private Long timeout = 3000L;

    /** 由 {@link #highestPriority} 更新的状态。 */
    private Boolean highestPriority = true;

    /** 由 {@link #check} 更新的状态。 */
    private Boolean check = true;

    /** 配置文件。由 {@link #configFile} 更新的状态。 */
    private String configFile = "dubbo.properties";

    /** 应用配置文件。由 {@link #appConfigFile} 更新的状态。 */
    private String appConfigFile;

    /** 参数集合的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> parameters;

    /**
     * 新建并返回 {@code ConfigCenterBuilder}。
     */
    public static ConfigCenterBuilder newBuilder() {
        return new ConfigCenterBuilder();
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public ConfigCenterBuilder protocol(String protocol) {
        this.protocol = protocol;
        return getThis();
    }

    /**
     * 设置地址。
     *
     * @param address 地址
     */
    public ConfigCenterBuilder address(String address) {
        this.address = address;
        return getThis();
    }

    /**
     * 设置集群。
     *
     * @param cluster 集群
     */
    public ConfigCenterBuilder cluster(String cluster) {
        this.cluster = cluster;
        return getThis();
    }

    /**
     * 设置命名空间。
     *
     * @param namespace 命名空间
     */
    public ConfigCenterBuilder namespace(String namespace) {
        this.namespace = namespace;
        return getThis();
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public ConfigCenterBuilder group(String group) {
        this.group = group;
        return getThis();
    }

    /**
     * 将 {@code username} 保存到字段 {@code username}。
     */
    public ConfigCenterBuilder username(String username) {
        this.username = username;
        return getThis();
    }

    /**
     * 将 {@code password} 保存到字段 {@code password}。
     */
    public ConfigCenterBuilder password(String password) {
        this.password = password;
        return getThis();
    }

    /**
     * 设置超时时间。
     *
     * @param timeout 超时时间
     */
    public ConfigCenterBuilder timeout(Long timeout) {
        this.timeout = timeout;
        return getThis();
    }

    /**
     * 将 {@code highestPriority} 保存到字段 {@code highestPriority}。
     */
    public ConfigCenterBuilder highestPriority(Boolean highestPriority) {
        this.highestPriority = highestPriority;
        return getThis();
    }

    /**
     * 将 {@code check} 保存到字段 {@code check}。
     */
    public ConfigCenterBuilder check(Boolean check) {
        this.check = check;
        return getThis();
    }

    /**
     * 设置配置文件。
     *
     * @param configFile 配置文件
     */
    public ConfigCenterBuilder configFile(String configFile) {
        this.configFile = configFile;
        return getThis();
    }

    /**
     * 设置应用配置文件。
     *
     * @param appConfigFile 应用配置文件
     */
    public ConfigCenterBuilder appConfigFile(String appConfigFile) {
        this.appConfigFile = appConfigFile;
        return getThis();
    }

    /**
     * 将 {@code appendParameters(this.parameters, appendParameters)} 保存到字段 {@code parameters}。
     */
    public ConfigCenterBuilder appendParameters(Map<String, String> appendParameters) {
        this.parameters = appendParameters(this.parameters, appendParameters);
        return getThis();
    }

    /**
     * 将 {@code appendParameter(this.parameters, key, value)} 保存到字段 {@code parameters}。
     *
     * @param key 键
     * @param value 值
     */
    public ConfigCenterBuilder appendParameter(String key, String value) {
        this.parameters = appendParameter(this.parameters, key, value);
        return getThis();
    }

    /**
     * 相关处理委托给 {@code configCenter.setProtocol}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public ConfigCenterConfig build() {
        ConfigCenterConfig configCenter = new ConfigCenterConfig();
        super.build(configCenter);

        configCenter.setProtocol(protocol);
        configCenter.setAddress(address);
        configCenter.setCluster(cluster);
        configCenter.setNamespace(namespace);
        configCenter.setGroup(group);
        configCenter.setUsername(username);
        configCenter.setPassword(password);
        configCenter.setTimeout(timeout);
        configCenter.setHighestPriority(highestPriority);
        configCenter.setCheck(check);
        configCenter.setConfigFile(configFile);
        configCenter.setAppConfigFile(appConfigFile);
        configCenter.setParameters(parameters);

        return configCenter;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected ConfigCenterBuilder getThis() {
        return this;
    }
}
