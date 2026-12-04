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

import org.apache.dubbo.config.ModuleConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.RegistryConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractBuilder} 的约定。
 *
 * This is a builder for build {@link ModuleConfig}.
 *
 * @since 2.7
 */
public class ModuleBuilder extends AbstractBuilder<ModuleConfig, ModuleBuilder> {
    /**
     * 名称。由 {@link #name} 更新的状态。
     *
     * Module name
     */
    private String name;

    /**
     * 版本。由 {@link #version} 更新的状态。
     *
     * Module version
     */
    private String version;

    /**
     * 由 {@link #owner} 更新的状态。
     *
     * Module owner
     */
    private String owner;

    /**
     * 由 {@link #organization} 更新的状态。
     *
     * Module's organization
     */
    private String organization;

    /**
     * 由 {@link #addRegistry} 添加元素的列表注册中心配置。
     *
     * Registry centers
     */
    private List<RegistryConfig> registries;

    /**
     * 监控器。由 {@link #monitor} 更新的状态。
     *
     * Monitor center
     */
    private MonitorConfig monitor;

    /**
     * 由 {@link #isDefault} 更新的状态。
     *
     * If it's default
     */
    private Boolean isDefault;

    /**
     * 新建并返回 {@code ModuleBuilder}。
     */
    public static ModuleBuilder newBuilder() {
        return new ModuleBuilder();
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public ModuleBuilder name(String name) {
        this.name = name;
        return getThis();
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public ModuleBuilder version(String version) {
        this.version = version;
        return getThis();
    }

    /**
     * 将 {@code owner} 保存到字段 {@code owner}。
     */
    public ModuleBuilder owner(String owner) {
        this.owner = owner;
        return getThis();
    }

    /**
     * 将 {@code organization} 保存到字段 {@code organization}。
     */
    public ModuleBuilder organization(String organization) {
        this.organization = organization;
        return getThis();
    }

    /**
     * 内部调用 {@link #getThis}。
     */
    public ModuleBuilder addRegistries(List<? extends RegistryConfig> registries) {
        if (this.registries == null) {
            this.registries = new ArrayList<>();
        }
        this.registries.addAll(registries);
        return getThis();
    }

    /**
     * 添加注册中心。内部调用 {@link #getThis}。
     *
     * @param registry 注册中心
     */
    public ModuleBuilder addRegistry(RegistryConfig registry) {
        if (this.registries == null) {
            this.registries = new ArrayList<>();
        }
        this.registries.add(registry);
        return getThis();
    }

    /**
     * 设置监控器。
     *
     * @param monitor 监控器
     */
    public ModuleBuilder monitor(MonitorConfig monitor) {
        this.monitor = monitor;
        return getThis();
    }

    /**
     * 将 {@code isDefault} 保存到字段 {@code isDefault}。
     */
    public ModuleBuilder isDefault(Boolean isDefault) {
        this.isDefault = isDefault;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code moduleConfig.setDefault}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public ModuleConfig build() {
        ModuleConfig moduleConfig = new ModuleConfig();
        super.build(moduleConfig);

        moduleConfig.setDefault(isDefault);
        moduleConfig.setMonitor(monitor);
        moduleConfig.setName(name);
        moduleConfig.setOrganization(organization);
        moduleConfig.setOwner(owner);
        moduleConfig.setRegistries(registries);
        moduleConfig.setVersion(version);

        return moduleConfig;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected ModuleBuilder getThis() {
        return this;
    }
}
