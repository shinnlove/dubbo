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

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModel;

import java.beans.Transient;
import java.util.ArrayList;
import java.util.List;

/**
 * Dubbo 配置中的 {@code ModuleConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractConfig} 的约定。
 *
 * Configuration for the module.
 *
 * @export
 */
public class ModuleConfig extends AbstractConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 5508512956753757169L;

    /**
     * 名称。由 {@link #setName} 更新，{@link #getName} 读取。
     *
     * The module name
     */
    private String name;

    /**
     * 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。
     *
     * The module version
     */
    private String version;

    /**
     * 由 {@link #setOwner} 更新，{@link #getOwner} 读取。
     *
     * The module owner
     */
    private String owner;

    /**
     * 由 {@link #setOrganization} 更新，{@link #getOrganization} 读取。
     *
     * The module's organization
     */
    private String organization;

    /**
     * 由 {@link #setRegistry} 更新，{@link #getRegistries} 读取。
     *
     * Registry centers
     */
    private List<RegistryConfig> registries;

    /**
     * 监控器。由 {@code setMonitor} 更新，{@link #getMonitor} 读取。
     *
     * Monitor center
     */
    private MonitorConfig monitor;

    /**
     * 由 {@link #setBackground} 更新，{@link #getBackground} 读取。
     *
     * Whether to start the module in the background.
     * If started in the background, it does not await finish on Spring ContextRefreshedEvent.
     *
     * @see org.apache.dubbo.config.spring.context.DubboDeployApplicationListener
     */
    private Boolean background;

    /**
     * 由 {@link #setReferAsync} 更新，{@link #getReferAsync} 读取。
     *
     * Whether the reference is referred asynchronously.
     */
    private Boolean referAsync;

    /**
     * 由 {@link #setReferThreadNum} 更新，{@link #getReferThreadNum} 读取。
     *
     * The thread number for asynchronous reference pool size.
     */
    private Integer referThreadNum;

    /**
     * 导出异步。由 {@link #setExportAsync} 更新，{@link #getExportAsync} 读取。
     *
     * Whether the service is exported asynchronously.
     */
    private Boolean exportAsync;

    /**
     * 导出线程数量。由 {@link #setExportThreadNum} 更新，{@link #getExportThreadNum} 读取。
     *
     * The thread number for asynchronous export pool size.
     */
    private Integer exportThreadNum;

    /**
     * 由 {@link #setCheckReferenceTimeout} 更新，{@link #getCheckReferenceTimeout} 读取。
     *
     * The timeout to check references.
     */
    private Long checkReferenceTimeout;

    /**
     * 初始化 {@code ModuleConfig}。
     */
    public ModuleConfig() {
        super();
    }

    /**
     * 将 {@code moduleModel} 传给父类构造器。
     *
     * @param moduleModel 模块作用域模型
     */
    public ModuleConfig(ModuleModel moduleModel) {
        super(moduleModel);
    }

    /**
     * 使用名称 创建 {@code ModuleConfig}。
     *
     * @param name 名称
     */
    public ModuleConfig(String name) {
        this();
        setName(name);
    }

    /**
     * 使用模块作用域模型、名称 创建 {@code ModuleConfig}。
     *
     * @param moduleModel 模块作用域模型
     * @param name 名称
     */
    public ModuleConfig(ModuleModel moduleModel, String name) {
        this(moduleModel);
        setName(name);
    }

    /**
     * 检查默认。相关处理委托给 {@code super.checkDefault}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#checkDefault
     */
    @Override
    protected void checkDefault() {
        super.checkDefault();
        // default is false
        if (background == null) {
            background = false;
        }
    }

    /**
     * 检查当前作用域模型。
     * {@code !(scopeModel instanceof ModuleModel)} 成立时抛出 {@code IllegalArgumentException}。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.config.AbstractConfig#checkScopeModel
     */
    @Override
    protected void checkScopeModel(ScopeModel scopeModel) {
        if (!(scopeModel instanceof ModuleModel)) {
            throw new IllegalArgumentException(
                    "Invalid scope model, expect to be a ModuleModel but got: " + scopeModel);
        }
    }

    /**
     * 读取当前作用域模型。相关处理委托给 {@code super.getScopeModel}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#getScopeModel
     */
    @Override
    @Transient
    public ModuleModel getScopeModel() {
        return (ModuleModel) super.getScopeModel();
    }

    /**
     * 读取默认模型。结果取自 {@code ApplicationModel.defaultModel().getDefaultModule()}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#getDefaultModel
     */
    @Override
    @Transient
    protected ScopeModel getDefaultModel() {
        return ApplicationModel.defaultModel().getDefaultModule();
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    @Parameter(key = "module")
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取版本。
     *
     * @return 版本
     */
    @Parameter(key = "module.version")
    public String getVersion() {
        return version;
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * 返回字段 {@code owner}。
     */
    @Parameter(key = "module.owner")
    public String getOwner() {
        return owner;
    }

    /**
     * 将 {@code owner} 保存到字段 {@code owner}。
     */
    public void setOwner(String owner) {
        this.owner = owner;
    }

    /**
     * 返回字段 {@code organization}。
     */
    @Parameter(key = "module.organization")
    public String getOrganization() {
        return organization;
    }

    /**
     * 将 {@code organization} 保存到字段 {@code organization}。
     */
    public void setOrganization(String organization) {
        this.organization = organization;
    }

    /**
     * 读取注册中心。
     * 结果取自 {@code CollectionUtils.isEmpty(registries) ? null : registries.get(0)}。
     *
     * @return 注册中心
     */
    public RegistryConfig getRegistry() {
        return CollectionUtils.isEmpty(registries) ? null : registries.get(0);
    }

    /**
     * 设置注册中心。通过 {@code registries} 追加条目。
     *
     * @param registry 注册中心
     */
    public void setRegistry(RegistryConfig registry) {
        List<RegistryConfig> registries = new ArrayList<>(1);
        registries.add(registry);
        this.registries = registries;
    }

    /**
     * 返回字段 {@code registries}。
     */
    public List<RegistryConfig> getRegistries() {
        return registries;
    }

    /**
     * 将 {@code (List<RegistryConfig>) registries} 保存到字段 {@code registries}。
     */
    @SuppressWarnings({"unchecked"})
    public void setRegistries(List<? extends RegistryConfig> registries) {
        this.registries = (List<RegistryConfig>) registries;
    }

    /**
     * 读取监控器。
     *
     * @return 监控器
     */
    public MonitorConfig getMonitor() {
        return monitor;
    }

    /**
     * 设置监控器。
     *
     * @param monitor 监控器
     */
    public void setMonitor(MonitorConfig monitor) {
        this.monitor = monitor;
    }

    /**
     * 将 {@code new MonitorConfig(monitor)} 保存到字段 {@code monitor}。
     *
     * @param monitor 监控器
     */
    public void setMonitor(String monitor) {
        this.monitor = new MonitorConfig(monitor);
    }

    /**
     * 返回字段 {@code background}。
     *
     * @return 布尔结果
     */
    public Boolean getBackground() {
        return background;
    }

    /**
     * 将 {@code background} 保存到字段 {@code background}。
     *
     * Whether start module in background.
     * If start in background, do not await finish on Spring ContextRefreshedEvent.
     *
     * @see org.apache.dubbo.config.spring.context.DubboDeployApplicationListener
     */
    public void setBackground(Boolean background) {
        this.background = background;
    }

    /**
     * 返回字段 {@code referThreadNum}。
     */
    public Integer getReferThreadNum() {
        return referThreadNum;
    }

    /**
     * 将 {@code referThreadNum} 保存到字段 {@code referThreadNum}。
     */
    public void setReferThreadNum(Integer referThreadNum) {
        this.referThreadNum = referThreadNum;
    }

    /**
     * 读取导出线程数量。
     *
     * @return 导出线程数量
     */
    public Integer getExportThreadNum() {
        return exportThreadNum;
    }

    /**
     * 设置导出线程数量。
     *
     * @param exportThreadNum 导出线程数量
     */
    public void setExportThreadNum(Integer exportThreadNum) {
        this.exportThreadNum = exportThreadNum;
    }

    /**
     * 返回字段 {@code referAsync}。
     *
     * @return 布尔结果
     */
    public Boolean getReferAsync() {
        return referAsync;
    }

    /**
     * 将 {@code referAsync} 保存到字段 {@code referAsync}。
     */
    public void setReferAsync(Boolean referAsync) {
        this.referAsync = referAsync;
    }

    /**
     * 读取导出异步。
     *
     * @return 导出异步
     */
    public Boolean getExportAsync() {
        return exportAsync;
    }

    /**
     * 设置导出异步。
     *
     * @param exportAsync 导出异步
     */
    public void setExportAsync(Boolean exportAsync) {
        this.exportAsync = exportAsync;
    }

    /**
     * 返回字段 {@code checkReferenceTimeout}。
     */
    public Long getCheckReferenceTimeout() {
        return checkReferenceTimeout;
    }

    /**
     * 将 {@code checkReferenceTimeout} 保存到字段 {@code checkReferenceTimeout}。
     */
    public void setCheckReferenceTimeout(Long checkReferenceTimeout) {
        this.checkReferenceTimeout = checkReferenceTimeout;
    }
}
