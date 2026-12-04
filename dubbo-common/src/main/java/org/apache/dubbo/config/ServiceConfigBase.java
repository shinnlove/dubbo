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
import org.apache.dubbo.common.constants.RegisterTypeEnum;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.annotation.Service;
import org.apache.dubbo.config.context.ConfigMode;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ServiceMetadata;
import org.apache.dubbo.rpc.service.GenericService;
import org.apache.dubbo.rpc.support.ProtocolUtils;

import java.beans.Transient;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.apache.dubbo.common.constants.CommonConstants.COMMA_SPLIT_PATTERN;
import static org.apache.dubbo.common.constants.CommonConstants.DUBBO;

/**
 * Dubbo 配置中的 {@code ServiceConfigBase}。
 * 承接 {@link org.apache.dubbo.config.AbstractServiceConfig} 的约定。
 * 主要处理入口为 {@code convertProviderIdToProvider}。
 *
 * Base configuration for service.
 *
 * @export
 */
@SuppressWarnings({"rawtypes", "deprecation"})
public abstract class ServiceConfigBase<T> extends AbstractServiceConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 3033787999037024738L;

    /**
     * 服务接口类型。由 {@link #setInterface} 更新，{@link #getInterfaceClass} 读取。
     *
     * The interface class of the exported service.
     */
    protected Class<?> interfaceClass;

    /**
     * 业务实现的引用。由 {@link #setRef} 更新，{@link #getRef} 读取。
     *
     * The reference to the interface implementation.
     */
    protected transient T ref;

    /**
     * 路径。由 {@link #setPath} 更新，{@link #getPath} 读取。
     *
     * The service name, which is used to uniquely identify the service.
     */
    protected String path;

    /**
     * 提供者。由 {@link #setProvider} 更新，{@link #getProvider} 读取。
     *
     * The provider configuration for this service.
     */
    protected ProviderConfig provider;

    /**
     * 由 {@link #setProviderIds} 更新，{@link #getProviderIds} 读取。
     *
     * A comma-separated list of provider IDs.
     */
    protected String providerIds;

    /**
     * 泛化调用标记。保存 {@link #getGeneric} 返回的值。
     *
     * Indicates whether the service is a GenericService.
     * If set, this means that the service is a generic service that can handle multiple types.
     */
    protected volatile String generic;

    /**
     * 初始化 {@code ServiceConfigBase}。
     * 相关处理委托给 {@code serviceMetadata.addAttribute}。
     */
    public ServiceConfigBase() {
        serviceMetadata = new ServiceMetadata();
        serviceMetadata.addAttribute("ORIGIN_CONFIG", this);
    }

    /**
     * 使用模块作用域模型 创建 {@code ServiceConfigBase}。
     *
     * @param moduleModel 模块作用域模型
     */
    public ServiceConfigBase(ModuleModel moduleModel) {
        super(moduleModel);
        serviceMetadata = new ServiceMetadata();
        serviceMetadata.addAttribute("ORIGIN_CONFIG", this);
    }

    /**
     * 使用服务 创建 {@code ServiceConfigBase}。
     *
     * @param service 服务
     */
    public ServiceConfigBase(Service service) {
        serviceMetadata = new ServiceMetadata();
        serviceMetadata.addAttribute("ORIGIN_CONFIG", this);
        appendAnnotation(Service.class, service);
        setMethods(MethodConfig.constructMethodConfig(service.methods()));
    }

    /**
     * 使用模块作用域模型、服务 创建 {@code ServiceConfigBase}。
     *
     * @param moduleModel 模块作用域模型
     * @param service 服务
     */
    public ServiceConfigBase(ModuleModel moduleModel, Service service) {
        super(moduleModel);
        serviceMetadata = new ServiceMetadata();
        serviceMetadata.addAttribute("ORIGIN_CONFIG", this);
        appendAnnotation(Service.class, service);
        setMethods(MethodConfig.constructMethodConfig(service.methods()));
    }

    /**
     * 设置协议集合。其中检查接口的步骤交给 {@link #checkInterface}。
     *
     * @param protocols 协议集合
     * @see org.apache.dubbo.config.AbstractServiceConfig#setProtocols
     */
    @Override
    public void setProtocols(List<? extends ProtocolConfig> protocols) {
        super.setProtocols(protocols);
        checkInterface();
    }

    /**
     * 相关处理委托给 {@code this.provider.setScopeModel}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#postProcessAfterScopeModelChanged
     */
    @Override
    protected void postProcessAfterScopeModelChanged(ScopeModel oldScopeModel, ScopeModel newScopeModel) {
        super.postProcessAfterScopeModelChanged(oldScopeModel, newScopeModel);
        if (this.provider != null && this.provider.getScopeModel() != getScopeModel()) {
            this.provider.setScopeModel(getScopeModel());
        }
    }

    /**
     * 判断是否应导出。其中读取导出的步骤交给 {@link #getExport}。
     *
     * @return 条件是否成立
     */
    public boolean shouldExport() {
        Boolean export = getExport();
        // default value is true
        return export == null || export;
    }

    /**
     * 读取导出。
     * 判定条件为 {@code (export == null && provider != null) ? provider.getExport() : export}。
     *
     * @see org.apache.dubbo.config.AbstractServiceConfig#getExport
     */
    @Override
    public Boolean getExport() {
        return (export == null && provider != null) ? provider.getExport() : export;
    }

    /**
     * 判断是否应延迟。其中读取延迟的步骤交给 {@link #getDelay}。
     *
     * @return 条件是否成立
     */
    public boolean shouldDelay() {
        Integer delay = getDelay();
        return delay != null && delay > 0;
    }

    /**
     * 读取延迟。相关处理委托给 {@code provider.getDelay}。
     *
     * @see org.apache.dubbo.config.AbstractServiceConfig#getDelay
     */
    @Override
    public Integer getDelay() {
        return (delay == null && provider != null) ? provider.getDelay() : delay;
    }

    /**
     * 检查业务实现的引用。业务实现的引用为空时抛出 {@code IllegalStateException}。
     */
    protected void checkRef() {
        // reference should not be null, and is the implementation of the given interface
        if (ref == null) {
            throw new IllegalStateException("ref not allow null!");
        }
        if (!interfaceClass.isInstance(ref)) {
            throw new IllegalStateException("The class "
                    + getClassDesc(ref.getClass()) + " unimplemented interface "
                    + getClassDesc(interfaceClass) + "!");
        }
    }

    /**
     * 相关处理委托给 {@code clazz.getClassLoader}。
     *
     * @param clazz Java类型
     */
    private String getClassDesc(Class clazz) {
        ClassLoader classLoader = clazz.getClassLoader();
        return clazz.getName() + "[classloader=" + classLoader.getClass().getName() + "@" + classLoader.hashCode()
                + "]";
    }

    /**
     * 读取上下文路径。相关处理委托给 {@code protocolConfig.getContextpath}。
     *
     * @param protocolConfig 协议配置
     * @return 上下文路径
     */
    public Optional<String> getContextPath(ProtocolConfig protocolConfig) {
        String contextPath = protocolConfig.getContextpath();
        if (StringUtils.isEmpty(contextPath) && provider != null) {
            contextPath = provider.getContextpath();
        }
        return Optional.ofNullable(contextPath);
    }

    /**
     * 读取服务类。结果取自 {@code ref.getClass()}。
     *
     * @param ref 业务实现的引用
     * @return 服务类
     */
    protected Class getServiceClass(T ref) {
        return ref.getClass();
    }

    /**
     * 内部调用 {@link #convertProviderIdToProvider}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#preProcessRefresh
     */
    @Override
    protected void preProcessRefresh() {
        super.preProcessRefresh();
        convertProviderIdToProvider();
        if (provider == null) {
            provider = getModuleConfigManager()
                    .getDefaultProvider()
                    .orElseThrow(() -> new IllegalStateException("Default provider is not initialized"));
        }
        // try set properties from `dubbo.service` if not set in current config
        refreshWithPrefixes(super.getPrefixes(), ConfigMode.OVERRIDE_IF_ABSENT);
    }

    /**
     * 结果取自 {@code getMetaData(null)}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#getMetaData()
     */
    @Override
    @Transient
    public Map<String, String> getMetaData() {
        return getMetaData(null);
    }

    /**
     * {@code isRefreshed() && provider == null} 成立时抛出 {@code IllegalStateException}。
     * 其中读取提供者的步骤交给 {@link #getProvider}。
     *
     * @param prefix 前缀
     * @see org.apache.dubbo.config.AbstractConfig#getMetaData(String)
     */
    @Override
    public Map<String, String> getMetaData(String prefix) {
        Map<String, String> metaData = new HashMap<>();
        ProviderConfig provider = this.getProvider();
        // provider should be initialized at preProcessRefresh()
        if (isRefreshed() && provider == null) {
            throw new IllegalStateException("Provider is not initialized");
        }
        // use provider attributes as default value
        appendAttributes(metaData, provider, prefix);
        // Finally, put the service's attributes, overriding previous attributes
        appendAttributes(metaData, this, prefix);
        return metaData;
    }

    /**
     * 检查协议。内部调用 {@link #notHasSelfProtocolProperty}。
     */
    protected void checkProtocol() {
        if (provider != null && notHasSelfProtocolProperty()) {
            setProtocols(provider.getProtocols());
            setProtocolIds(provider.getProtocolIds());
        }
        convertProtocolIdsToProtocols();
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code CollectionUtils.isEmpty(protocols) && StringUtils.isEmpty(protocolIds)}。
     *
     * @return 条件是否成立
     */
    private boolean notHasSelfProtocolProperty() {
        return CollectionUtils.isEmpty(protocols) && StringUtils.isEmpty(protocolIds);
    }

    /**
     * 内部调用 {@link #notHasSelfProtocolProperty}。
     */
    protected void completeCompoundConfigs() {
        completeCompoundConfigs(provider);
        if (provider != null) {
            if (notHasSelfProtocolProperty()) {
                setProtocols(provider.getProtocols());
                setProtocolIds(provider.getProtocolIds());
            }
            if (configCenter == null) {
                setConfigCenter(provider.getConfigCenter());
            }
        }
    }

    protected void convertProviderIdToProvider() {
        if (provider == null && StringUtils.hasText(providerIds)) {
            provider = getModuleConfigManager()
                    .getProvider(providerIds)
                    .orElseThrow(() -> new IllegalStateException("Provider config not found: " + providerIds));
        }
    }

    /**
     * 其中设置协议集合的步骤交给 {@link #setProtocols}。
     */
    protected void convertProtocolIdsToProtocols() {
        if (StringUtils.isEmpty(protocolIds)) {
            if (CollectionUtils.isEmpty(protocols)) {
                List<ProtocolConfig> protocolConfigs = getConfigManager().getDefaultProtocols();
                if (CollectionUtils.isEmpty(protocolConfigs)) {
                    throw new IllegalStateException("The default protocol has not been initialized.");
                }
                setProtocols(protocolConfigs);
            }
        } else {
            String[] idsArray = COMMA_SPLIT_PATTERN.split(protocolIds);
            Set<String> idsSet = new LinkedHashSet<>(Arrays.asList(idsArray));
            List<ProtocolConfig> tmpProtocols = new ArrayList<>();
            for (String id : idsSet) {
                Optional<ProtocolConfig> globalProtocol = getConfigManager().getProtocol(id);
                if (globalProtocol.isPresent()) {
                    tmpProtocols.add(globalProtocol.get());
                } else {
                    throw new IllegalStateException("Protocol not found: " + id);
                }
            }
            setProtocols(tmpProtocols);
        }
    }

    /**
     * 读取服务接口类型。服务接口类型有值时返回 {@code interfaceClass}。
     *
     * @return 服务接口类型
     */
    public Class<?> getInterfaceClass() {
        if (interfaceClass != null) {
            return interfaceClass;
        }
        if (ref instanceof GenericService) {
            return GenericService.class;
        }
        try {
            if (StringUtils.isNotEmpty(interfaceName)) {
                interfaceClass = Class.forName(
                        interfaceName, true, Thread.currentThread().getContextClassLoader());
            }
        } catch (ClassNotFoundException t) {
            throw new IllegalStateException(t.getMessage(), t);
        }
        return interfaceClass;
    }

    /**
     * 设置服务接口类型。具体调用 {@code setInterface(interfaceClass)}。
     *
     * @see #setInterface(Class)
     * @deprecated
     * @param interfaceClass 服务接口类型
     */
    public void setInterfaceClass(Class<?> interfaceClass) {
        setInterface(interfaceClass);
    }

    /**
     * 设置接口。其中检查接口的步骤交给 {@link #checkInterface}。
     *
     * @param interfaceClass 服务接口类型
     */
    public void setInterface(Class<?> interfaceClass) {
        this.interfaceClass = interfaceClass;
        checkInterface();
        setInterface(interfaceClass == null ? null : interfaceClass.getName());
        if (getInterfaceClassLoader() == null) {
            setInterfaceClassLoader(interfaceClass == null ? null : interfaceClass.getClassLoader());
        }
    }

    /**
     * 检查接口。
     * {@code interfaceClass == null || interfaceClass.isInterface()} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#checkInterface
     */
    @Override
    public void checkInterface() {
        if (interfaceClass == null || interfaceClass.isInterface()) {
            return;
        }
        List<ProtocolConfig> protocols = getProtocols();
        if (CollectionUtils.isEmpty(protocols)) {
            return;
        }
        for (ProtocolConfig protocol : protocols) {
            String name = protocol.getName();
            if (CommonConstants.TRIPLE.equals(name) && Boolean.TRUE.equals(protocol.isNoInterfaceSupport())) {
                return;
            }
            if (Constants.REST_PROTOCOL.equals(name)) {
                return;
            }
        }
        throw new IllegalStateException("The interface class " + interfaceClass + " is not a interface!");
    }

    /**
     * 读取业务实现的引用。
     *
     * @return 业务实现的引用
     */
    @Transient
    public T getRef() {
        return ref;
    }

    /**
     * 设置业务实现的引用。
     *
     * @param ref 业务实现的引用
     */
    public void setRef(T ref) {
        this.ref = ref;
    }

    /**
     * 读取路径。
     *
     * @return 路径
     */
    @Parameter(excluded = true)
    public String getPath() {
        return path;
    }

    /**
     * 设置路径。
     *
     * @param path 路径
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * 读取提供者。
     *
     * @return 提供者
     */
    public ProviderConfig getProvider() {
        return provider;
    }

    /**
     * 设置提供者。
     *
     * @param provider 提供者
     */
    public void setProvider(ProviderConfig provider) {
        getModuleConfigManager().addProvider(provider);
        this.provider = provider;
    }

    /**
     * 返回字段 {@code providerIds}。
     */
    @Parameter(excluded = true)
    public String getProviderIds() {
        return providerIds;
    }

    /**
     * 将 {@code providerIds} 保存到字段 {@code providerIds}。
     */
    public void setProviderIds(String providerIds) {
        this.providerIds = providerIds;
    }

    /**
     * 读取泛化调用标记。
     *
     * @return 泛化调用标记
     */
    public String getGeneric() {
        return generic;
    }

    /**
     * 设置泛化调用标记。{@code StringUtils.isEmpty(generic)} 成立时直接结束处理。
     *
     * @param generic 泛化调用标记
     */
    public void setGeneric(String generic) {
        if (StringUtils.isEmpty(generic)) {
            return;
        }
        if (ProtocolUtils.isValidGenericValue(generic)) {
            this.generic = generic;
        } else {
            throw new IllegalArgumentException("Unsupported generic type " + generic);
        }
    }

    /**
     * 读取服务元数据。
     *
     * @return 服务元数据
     */
    @Transient
    public ServiceMetadata getServiceMetadata() {
        return serviceMetadata;
    }

    /**
     * 通过 {@code prefixes} 追加条目。
     *
     * @see org.apache.dubbo.config.AbstractConfig#getPrefixes
     */
    @Override
    @Transient
    @Parameter(excluded = true, attribute = false)
    public List<String> getPrefixes() {
        List<String> prefixes = new ArrayList<>();
        // dubbo.service.{interface-name}
        prefixes.add(DUBBO + ".service." + interfaceName);
        return prefixes;
    }

    /**
     * 读取唯一服务名称。其中读取分组的步骤交给 {@link #getGroup}。
     *
     * @return 唯一服务名称
     */
    @Parameter(excluded = true, attribute = false)
    public String getUniqueServiceName() {
        return interfaceName != null ? URL.buildKey(interfaceName, getGroup(), getVersion()) : null;
    }

    /**
     * 读取分组。相关处理委托给 {@code provider.getGroup}。
     *
     * @see org.apache.dubbo.config.AbstractServiceConfig#getGroup
     */
    @Override
    public String getGroup() {
        return StringUtils.isEmpty(this.group) ? (provider != null ? provider.getGroup() : this.group) : this.group;
    }

    /**
     * 读取版本。相关处理委托给 {@code provider.getVersion}。
     *
     * @see org.apache.dubbo.config.AbstractServiceConfig#getVersion
     */
    @Override
    public String getVersion() {
        return StringUtils.isEmpty(this.version)
                ? (provider != null ? provider.getVersion() : this.version)
                : this.version;
    }

    /**
     * 相关处理委托给 {@code provider.getRegistries}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#computeValidRegistryIds
     */
    @Override
    protected void computeValidRegistryIds() {
        if (provider != null && notHasSelfRegistryProperty()) {
            setRegistries(provider.getRegistries());
            setRegistryIds(provider.getRegistryIds());
        }
        super.computeValidRegistryIds();
    }

    /**
     * 判断是否应导出异步。相关处理委托给 {@code provider.getExportAsync}。
     *
     * @return 布尔结果
     */
    public Boolean shouldExportAsync() {
        Boolean shouldExportAsync = getExportAsync();
        if (shouldExportAsync == null) {
            shouldExportAsync = provider != null && provider.getExportAsync() != null && provider.getExportAsync();
        }

        return shouldExportAsync;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code export(RegisterTypeEnum.AUTO_REGISTER)}。
     *
     * export service and auto start application instance
     */
    public final void export() {
        export(RegisterTypeEnum.AUTO_REGISTER);
    }

    public abstract void unexport();

    /**
     * 判断导出条件是否成立。
     *
     * @return 条件是否成立
     */
    public abstract boolean isExported();

    /**
     * 实现 {@code isUnexported} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    public abstract boolean isUnexported();

    /**
     * 实现 {@code export} 时以注册时机为输入。
     *
     * Export service to network
     *
     * @param registerType register type of current export action.
     */
    public abstract void export(RegisterTypeEnum registerType);

    /**
     * 将处理委托给下层对象。具体调用 {@code register(false)}。
     *
     * Register delay published service to registry.
     */
    public final void register() {
        register(false);
    }

    /**
     * 实现 {@code register} 时以是否由模块部署器发起注册为输入。
     *
     * Register delay published service to registry.
     *
     * @param byDeployer register by deployer or not.
     */
    public abstract void register(boolean byDeployer);
}
