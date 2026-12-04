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

import org.apache.dubbo.config.MonitorConfig;

import java.util.Map;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractBuilder} 的约定。
 *
 * This is a builder for build {@link MonitorConfig}.
 *
 * @since 2.7
 */
public class MonitorBuilder extends AbstractBuilder<MonitorConfig, MonitorBuilder> {
    /**
     * 协议。由 {@link #protocol} 更新的状态。
     *
     * The protocol of the monitor, if the value is registry, it will search the monitor address from the registry center,
     * otherwise, it will directly connect to the monitor center
     */
    private String protocol;

    /**
     * 地址。由 {@link #address} 更新的状态。
     *
     * The monitor address
     */
    private String address;

    /**
     * 由 {@link #username} 更新的状态。
     *
     * The monitor user name
     */
    private String username;

    /**
     * 由 {@link #password} 更新的状态。
     *
     * The password
     */
    private String password;

    /** 分组。由 {@link #group} 更新的状态。 */
    private String group;

    /** 版本。由 {@link #version} 更新的状态。 */
    private String version;

    /** 间隔。由 {@link #interval} 更新的状态。 */
    private String interval;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * customized parameters
     */
    private Map<String, String> parameters;

    /**
     * 由 {@link #isDefault} 更新的状态。
     *
     * If it's default
     */
    private Boolean isDefault;

    /**
     * 新建并返回 {@code MonitorBuilder}。
     */
    public static MonitorBuilder newBuilder() {
        return new MonitorBuilder();
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public MonitorBuilder protocol(String protocol) {
        this.protocol = protocol;
        return getThis();
    }

    /**
     * 设置地址。
     *
     * @param address 地址
     */
    public MonitorBuilder address(String address) {
        this.address = address;
        return getThis();
    }

    /**
     * 将 {@code username} 保存到字段 {@code username}。
     */
    public MonitorBuilder username(String username) {
        this.username = username;
        return getThis();
    }

    /**
     * 将 {@code password} 保存到字段 {@code password}。
     */
    public MonitorBuilder password(String password) {
        this.password = password;
        return getThis();
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public MonitorBuilder group(String group) {
        this.group = group;
        return getThis();
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public MonitorBuilder version(String version) {
        this.version = version;
        return getThis();
    }

    /**
     * 设置间隔。
     *
     * @param interval 间隔
     */
    public MonitorBuilder interval(String interval) {
        this.interval = interval;
        return getThis();
    }

    /**
     * 将 {@code isDefault} 保存到字段 {@code isDefault}。
     */
    public MonitorBuilder isDefault(Boolean isDefault) {
        this.isDefault = isDefault;
        return getThis();
    }

    /**
     * 将 {@code appendParameter(parameters, key, value)} 保存到字段 {@code parameters}。
     *
     * @param key 键
     * @param value 值
     */
    public MonitorBuilder appendParameter(String key, String value) {
        this.parameters = appendParameter(parameters, key, value);
        return getThis();
    }

    /**
     * 将 {@code appendParameters(parameters, appendParameters)} 保存到字段 {@code parameters}。
     */
    public MonitorBuilder appendParameters(Map<String, String> appendParameters) {
        this.parameters = appendParameters(parameters, appendParameters);
        return getThis();
    }

    /**
     * 相关处理委托给 {@code monitorConfig.setProtocol}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public MonitorConfig build() {
        MonitorConfig monitorConfig = new MonitorConfig();
        super.build(monitorConfig);

        monitorConfig.setProtocol(protocol);
        monitorConfig.setAddress(address);
        monitorConfig.setUsername(username);
        monitorConfig.setPassword(password);
        monitorConfig.setGroup(group);
        monitorConfig.setVersion(version);
        monitorConfig.setInterval(interval);
        monitorConfig.setParameters(parameters);
        monitorConfig.setDefault(isDefault);

        return monitorConfig;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected MonitorBuilder getThis() {
        return this;
    }
}
