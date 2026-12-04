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

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.RegistryConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.apache.dubbo.config.Constants.PRODUCTION_ENVIRONMENT;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractBuilder} 的约定。
 *
 * This is a builder for build {@link ApplicationConfig}.
 * @since 2.7
 */
public class ApplicationBuilder extends AbstractBuilder<ApplicationConfig, ApplicationBuilder> {
    /** 名称。由 {@link #name} 更新的状态。 */
    private String name;

    /** 元数据。由 {@link #metadata} 更新的状态。 */
    private String metadata;

    /** 版本。由 {@link #version} 更新的状态。 */
    private String version;

    /** 由 {@link #owner} 更新的状态。 */
    private String owner;

    /** 由 {@link #organization} 更新的状态。 */
    private String organization;

    /** 由 {@link #architecture} 更新的状态。 */
    private String architecture;

    /** 配置环境。由 {@link #environment} 更新的状态。 */
    private String environment = PRODUCTION_ENVIRONMENT;

    /** 由 {@link #compiler} 更新的状态。 */
    private String compiler;

    /** 日志记录器。由 {@link #logger} 更新的状态。 */
    private String logger;

    /** 由 {@link #addRegistry} 添加元素的列表注册中心配置。 */
    private List<RegistryConfig> registries;

    /** 由 {@link #registryIds} 更新的状态。 */
    private String registryIds;

    /** 监控器。由 {@code monitor} 更新的状态。 */
    private MonitorConfig monitor;

    /** 由 {@link #isDefault} 更新的状态。 */
    private Boolean isDefault;

    /** 由 {@link #dumpDirectory} 更新的状态。 */
    private String dumpDirectory;

    /** 由 {@link #qosEnable} 更新的状态。 */
    private Boolean qosEnable;

    /** 由 {@link #qosPort} 更新的状态。 */
    private Integer qosPort;

    /** 由 {@link #qosAcceptForeignIp} 更新的状态。 */
    private Boolean qosAcceptForeignIp;

    /** 参数集合的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> parameters;

    /** 由 {@link #shutwait} 更新的状态。 */
    private String shutwait;

    /** 元数据服务端口。由 {@link #metadataServicePort} 更新的状态。 */
    private Integer metadataServicePort;

    /** 由 {@link #livenessProbe} 更新的状态。 */
    private String livenessProbe;

    /** 由 {@link #readinessProbe} 更新的状态。 */
    private String readinessProbe;

    /** 由 {@link #startupProbe} 更新的状态。 */
    private String startupProbe;

    /**
     * 新建并返回 {@code ApplicationBuilder}。
     */
    public static ApplicationBuilder newBuilder() {
        return new ApplicationBuilder();
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public ApplicationBuilder name(String name) {
        this.name = name;
        return getThis();
    }

    /**
     * 设置元数据。
     *
     * @param metadata 元数据
     */
    public ApplicationBuilder metadata(String metadata) {
        this.metadata = metadata;
        return getThis();
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public ApplicationBuilder version(String version) {
        this.version = version;
        return getThis();
    }

    /**
     * 将 {@code owner} 保存到字段 {@code owner}。
     */
    public ApplicationBuilder owner(String owner) {
        this.owner = owner;
        return getThis();
    }

    /**
     * 将 {@code organization} 保存到字段 {@code organization}。
     */
    public ApplicationBuilder organization(String organization) {
        this.organization = organization;
        return getThis();
    }

    /**
     * 将 {@code architecture} 保存到字段 {@code architecture}。
     */
    public ApplicationBuilder architecture(String architecture) {
        this.architecture = architecture;
        return getThis();
    }

    /**
     * 设置配置环境。
     *
     * @param environment 配置环境
     */
    public ApplicationBuilder environment(String environment) {
        this.environment = environment;
        return getThis();
    }

    /**
     * 将 {@code compiler} 保存到字段 {@code compiler}。
     */
    public ApplicationBuilder compiler(String compiler) {
        this.compiler = compiler;
        return getThis();
    }

    /**
     * 设置日志记录器。
     *
     * @param logger 日志记录器
     */
    public ApplicationBuilder logger(String logger) {
        this.logger = logger;
        return getThis();
    }

    /**
     * 添加注册中心。内部调用 {@link #getThis}。
     *
     * @param registry 注册中心
     */
    public ApplicationBuilder addRegistry(RegistryConfig registry) {
        if (this.registries == null) {
            this.registries = new ArrayList<>();
        }
        this.registries.add(registry);
        return getThis();
    }

    /**
     * 内部调用 {@link #getThis}。
     */
    public ApplicationBuilder addRegistries(List<? extends RegistryConfig> registries) {
        if (this.registries == null) {
            this.registries = new ArrayList<>();
        }
        this.registries.addAll(registries);
        return getThis();
    }

    /**
     * 将 {@code registryIds} 保存到字段 {@code registryIds}。
     */
    public ApplicationBuilder registryIds(String registryIds) {
        this.registryIds = registryIds;
        return getThis();
    }

    /**
     * 设置监控器。
     *
     * @param monitor 监控器
     */
    public ApplicationBuilder monitor(MonitorConfig monitor) {
        this.monitor = monitor;
        return getThis();
    }

    /**
     * 将 {@code new MonitorConfig(monitor)} 保存到字段 {@code monitor}。
     *
     * @param monitor 监控器
     */
    public ApplicationBuilder monitor(String monitor) {
        this.monitor = new MonitorConfig(monitor);
        return getThis();
    }

    /**
     * 将 {@code isDefault} 保存到字段 {@code isDefault}。
     */
    public ApplicationBuilder isDefault(Boolean isDefault) {
        this.isDefault = isDefault;
        return getThis();
    }

    /**
     * 将 {@code dumpDirectory} 保存到字段 {@code dumpDirectory}。
     */
    public ApplicationBuilder dumpDirectory(String dumpDirectory) {
        this.dumpDirectory = dumpDirectory;
        return getThis();
    }

    /**
     * 将 {@code qosEnable} 保存到字段 {@code qosEnable}。
     */
    public ApplicationBuilder qosEnable(Boolean qosEnable) {
        this.qosEnable = qosEnable;
        return getThis();
    }

    /**
     * 将 {@code qosPort} 保存到字段 {@code qosPort}。
     */
    public ApplicationBuilder qosPort(Integer qosPort) {
        this.qosPort = qosPort;
        return getThis();
    }

    /**
     * 将 {@code qosAcceptForeignIp} 保存到字段 {@code qosAcceptForeignIp}。
     */
    public ApplicationBuilder qosAcceptForeignIp(Boolean qosAcceptForeignIp) {
        this.qosAcceptForeignIp = qosAcceptForeignIp;
        return getThis();
    }

    /**
     * 将 {@code shutwait} 保存到字段 {@code shutwait}。
     */
    public ApplicationBuilder shutwait(String shutwait) {
        this.shutwait = shutwait;
        return getThis();
    }

    /**
     * 将 {@code appendParameter(parameters, key, value)} 保存到字段 {@code parameters}。
     *
     * @param key 键
     * @param value 值
     */
    public ApplicationBuilder appendParameter(String key, String value) {
        this.parameters = appendParameter(parameters, key, value);
        return getThis();
    }

    /**
     * 将 {@code appendParameters(parameters, appendParameters)} 保存到字段 {@code parameters}。
     */
    public ApplicationBuilder appendParameters(Map<String, String> appendParameters) {
        this.parameters = appendParameters(parameters, appendParameters);
        return getThis();
    }

    /**
     * 设置元数据服务端口。
     *
     * @param metadataServicePort 元数据服务端口
     */
    public ApplicationBuilder metadataServicePort(Integer metadataServicePort) {
        this.metadataServicePort = metadataServicePort;
        return getThis();
    }

    /**
     * 将 {@code livenessProbe} 保存到字段 {@code livenessProbe}。
     */
    public ApplicationBuilder livenessProbe(String livenessProbe) {
        this.livenessProbe = livenessProbe;
        return getThis();
    }

    /**
     * 将 {@code readinessProbe} 保存到字段 {@code readinessProbe}。
     */
    public ApplicationBuilder readinessProbe(String readinessProbe) {
        this.readinessProbe = readinessProbe;
        return getThis();
    }

    /**
     * 将 {@code startupProbe} 保存到字段 {@code startupProbe}。
     */
    public ApplicationBuilder startupProbe(String startupProbe) {
        this.startupProbe = startupProbe;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code config.setName}。
     */
    public ApplicationConfig build() {
        ApplicationConfig config = new ApplicationConfig();
        super.build(config);

        config.setName(name);
        config.setMetadataType(metadata);
        config.setVersion(this.version);
        config.setOwner(this.owner);
        config.setOrganization(this.organization);
        config.setArchitecture(this.architecture);
        config.setEnvironment(this.environment);
        config.setCompiler(this.compiler);
        config.setLogger(this.logger);
        config.setRegistries(this.registries);
        config.setRegistryIds(this.registryIds);
        config.setMonitor(this.monitor);
        config.setDefault(this.isDefault);
        config.setDumpDirectory(this.dumpDirectory);
        config.setQosEnable(this.qosEnable);
        config.setQosPort(this.qosPort);
        config.setQosAcceptForeignIp(this.qosAcceptForeignIp);
        config.setMetadataServicePort(this.metadataServicePort);
        config.setLivenessProbe(this.livenessProbe);
        config.setReadinessProbe(this.readinessProbe);
        config.setStartupProbe(this.startupProbe);
        config.setParameters(this.parameters);
        if (!StringUtils.isEmpty(shutwait)) {
            config.setShutwait(shutwait);
        }
        return config;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected ApplicationBuilder getThis() {
        return this;
    }
}
