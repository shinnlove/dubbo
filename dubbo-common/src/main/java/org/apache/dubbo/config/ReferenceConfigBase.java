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
import org.apache.dubbo.common.compact.Dubbo2CompactUtils;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.RegexProperties;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.config.annotation.Reference;
import org.apache.dubbo.config.context.ConfigMode;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ServiceMetadata;
import org.apache.dubbo.rpc.service.GenericService;
import org.apache.dubbo.rpc.support.ProtocolUtils;

import java.beans.Transient;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.apache.dubbo.common.constants.CommonConstants.DUBBO;
import static org.apache.dubbo.common.constants.CommonConstants.SystemProperty.USER_HOME;
import static org.apache.dubbo.common.constants.CommonConstants.UNLOAD_CLUSTER_RELATED;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_UNEXPECTED_EXCEPTION;

/**
 * Dubbo 配置中的 {@code ReferenceConfigBase}。
 * 承接 {@link org.apache.dubbo.config.AbstractReferenceConfig} 的约定。
 * 主要处理入口为 {@code resolveFile}。
 *
 * Base configuration for the service reference.
 *
 * @export
 */
public abstract class ReferenceConfigBase<T> extends AbstractReferenceConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -5864351140409987595L;

    /** 字符串常量，取值为 {@code "ORIGIN_CONFIG"}。 */
    private static final String ORIGIN_CONFIG = "ORIGIN_CONFIG";

    /**
     * 服务接口类型。由 {@link #setInterface} 更新，{@link #getInterfaceClass} 读取。
     *
     * The interface class of the reference service.
     */
    protected Class<?> interfaceClass;

    /**
     * URL。由 {@link #setUrl} 更新，{@link #getUrl} 读取。
     *
     * The URL for peer-to-peer invocation.
     */
    protected String url;

    /**
     * 消费者。由 {@link #setConsumer} 更新，{@link #getConsumer} 读取。
     *
     * The default consumer configuration.
     */
    protected ConsumerConfig consumer;

    /**
     * 由 {@link #setUnloadClusterRelated} 更新，{@link #getUnloadClusterRelated} 读取。
     *
     * In mesh mode, this flag uninstalls the directory, router, and load balancing configurations related to the cluster in the currently invoked invoker.
     * It delegates retry, load balancing, timeout, and other traffic management capabilities to Sidecar.
     */
    protected Boolean unloadClusterRelated;

    /**
     * 初始化 {@code ReferenceConfigBase}。
     * 相关处理委托给 {@code serviceMetadata.addAttribute}。
     */
    public ReferenceConfigBase() {
        serviceMetadata = new ServiceMetadata();
        serviceMetadata.addAttribute(ORIGIN_CONFIG, this);
    }

    /**
     * 使用模块作用域模型 创建 {@code ReferenceConfigBase}。
     *
     * @param moduleModel 模块作用域模型
     */
    public ReferenceConfigBase(ModuleModel moduleModel) {
        super(moduleModel);
        serviceMetadata = new ServiceMetadata();
        serviceMetadata.addAttribute(ORIGIN_CONFIG, this);
    }

    /**
     * 使用服务引用 创建 {@code ReferenceConfigBase}。
     *
     * @param reference 服务引用
     */
    public ReferenceConfigBase(Reference reference) {
        serviceMetadata = new ServiceMetadata();
        serviceMetadata.addAttribute(ORIGIN_CONFIG, this);
        appendAnnotation(Reference.class, reference);
        setMethods(MethodConfig.constructMethodConfig(reference.methods()));
    }

    /**
     * 使用模块作用域模型、服务引用 创建 {@code ReferenceConfigBase}。
     *
     * @param moduleModel 模块作用域模型
     * @param reference 服务引用
     */
    public ReferenceConfigBase(ModuleModel moduleModel, Reference reference) {
        super(moduleModel);
        serviceMetadata = new ServiceMetadata();
        serviceMetadata.addAttribute(ORIGIN_CONFIG, this);
        appendAnnotation(Reference.class, reference);
        setMethods(MethodConfig.constructMethodConfig(reference.methods()));
    }

    /**
     * 其中读取消费者的步骤交给 {@link #getConsumer}。
     *
     * @return 条件是否成立
     */
    public boolean shouldCheck() {
        checkDefault();
        Boolean shouldCheck = isCheck();
        if (shouldCheck == null && getConsumer() != null) {
            shouldCheck = getConsumer().isCheck();
        }
        if (shouldCheck == null) {
            // default true
            shouldCheck = true;
        }
        return shouldCheck;
    }

    /**
     * 判断是否应初始化。{@code shouldInit}为空时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    public boolean shouldInit() {
        checkDefault();
        Boolean shouldInit = isInit();
        if (shouldInit == null && getConsumer() != null) {
            shouldInit = getConsumer().isInit();
        }
        if (shouldInit == null) {
            // default is true
            return true;
        }
        return shouldInit;
    }

    /**
     * 相关处理委托给 {@code super.preProcessRefresh}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#preProcessRefresh
     */
    @Override
    protected void preProcessRefresh() {
        super.preProcessRefresh();
        if (consumer == null) {
            consumer = getModuleConfigManager()
                    .getDefaultConsumer()
                    .orElseThrow(() -> new IllegalStateException("Default consumer is not initialized"));
        }
        // try set properties from `dubbo.reference` if not set in current config
        refreshWithPrefixes(super.getPrefixes(), ConfigMode.OVERRIDE_IF_ABSENT);
    }

    /**
     * 通过 {@code prefixes} 追加条目。
     *
     * @see org.apache.dubbo.config.AbstractConfig#getPrefixes
     */
    @Override
    @Parameter(excluded = true, attribute = false)
    public List<String> getPrefixes() {
        List<String> prefixes = new ArrayList<>();
        // dubbo.reference.{interface-name}
        prefixes.add(DUBBO + ".reference." + interfaceName);
        return prefixes;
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
     * {@code isRefreshed() && consumer == null} 成立时抛出 {@code IllegalStateException}。
     * 其中读取消费者的步骤交给 {@link #getConsumer}。
     *
     * @param prefix 前缀
     * @see org.apache.dubbo.config.AbstractConfig#getMetaData(String)
     */
    @Override
    public Map<String, String> getMetaData(String prefix) {
        Map<String, String> metaData = new HashMap<>();
        ConsumerConfig consumer = this.getConsumer();
        // consumer should be initialized at preProcessRefresh()
        if (isRefreshed() && consumer == null) {
            throw new IllegalStateException("Consumer is not initialized");
        }
        // use consumer attributes as default value
        appendAttributes(metaData, consumer, prefix);
        appendAttributes(metaData, this, prefix);
        return metaData;
    }

    /**
     * 读取服务接口类。相关处理委托给 {@code Class.forName}。
     *
     * Get service interface class of this reference.
     * The actual service type of remote provider.
     *
     * @return
     */
    public Class<?> getServiceInterfaceClass() {
        Class<?> actualInterface = interfaceClass;
        if (interfaceClass == GenericService.class) {
            try {
                if (getInterfaceClassLoader() != null) {
                    actualInterface = Class.forName(interfaceName, false, getInterfaceClassLoader());
                } else {
                    actualInterface = Class.forName(interfaceName);
                }
            } catch (ClassNotFoundException e) {
                return null;
            }
        }
        return actualInterface;
    }

    /**
     * 读取服务接口类型。服务接口类型有值时返回 {@code interfaceClass}。
     *
     * Get proxy interface class of this reference.
     * The proxy interface class is used to create proxy instance.
     *
     * @return
     */
    public Class<?> getInterfaceClass() {
        if (interfaceClass != null) {
            return interfaceClass;
        }

        String generic = getGeneric();
        if (StringUtils.isBlank(generic) && getConsumer() != null) {
            generic = getConsumer().getGeneric();
        }
        if (getInterfaceClassLoader() != null) {
            interfaceClass = determineInterfaceClass(generic, interfaceName, getInterfaceClassLoader());
        } else {
            interfaceClass = determineInterfaceClass(generic, interfaceName);
        }
        return interfaceClass;
    }

    /**
     * 结果取自 {@code determineInterfaceClass(generic, interfaceName, ClassUtils.getClassLoader())}。
     *
     * Determine the interface of the proxy class
     *
     * @param generic
     * @param interfaceName
     * @return
     */
    public static Class<?> determineInterfaceClass(String generic, String interfaceName) {
        return determineInterfaceClass(generic, interfaceName, ClassUtils.getClassLoader());
    }

    /**
     * 相关处理委托给 {@code ProtocolUtils.isGeneric}。
     *
     * @param generic 泛化调用标记
     * @param interfaceName 接口全名
     * @param classLoader 类加载器
     * @return 对应的 Java 类型
     */
    public static Class<?> determineInterfaceClass(String generic, String interfaceName, ClassLoader classLoader) {
        if (ProtocolUtils.isGeneric(generic)) {
            return Dubbo2CompactUtils.isEnabled() && Dubbo2CompactUtils.isGenericServiceClassLoaded()
                    ? Dubbo2CompactUtils.getGenericServiceClass()
                    : GenericService.class;
        }
        try {
            if (StringUtils.isNotEmpty(interfaceName)) {
                return Class.forName(interfaceName, true, classLoader);
            }
        } catch (ClassNotFoundException t) {
            throw new IllegalStateException(t.getMessage(), t);
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code this.consumer.setScopeModel}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#postProcessAfterScopeModelChanged
     */
    @Override
    protected void postProcessAfterScopeModelChanged(ScopeModel oldScopeModel, ScopeModel newScopeModel) {
        super.postProcessAfterScopeModelChanged(oldScopeModel, newScopeModel);
        if (this.consumer != null && this.consumer.getScopeModel() != getScopeModel()) {
            this.consumer.setScopeModel(getScopeModel());
        }
    }

    /**
     * 设置接口。
     * {@code interfaceClass != null && !interfaceClass.isInterface()} 成立时抛出 {@code IllegalStateException}。
     *
     * @param interfaceClass 服务接口类型
     */
    public void setInterface(Class<?> interfaceClass) {
        if (interfaceClass != null && !interfaceClass.isInterface()) {
            throw new IllegalStateException("The interface class " + interfaceClass + " is not a interface!");
        }
        setInterface(interfaceClass == null ? null : interfaceClass.getName());
        this.interfaceClass = interfaceClass;
        if (getInterfaceClassLoader() == null) {
            setInterfaceClassLoader(interfaceClass == null ? null : interfaceClass.getClassLoader());
        } else {
            if (interfaceClass != null) {
                try {
                    if (!interfaceClass.equals(
                            Class.forName(interfaceClass.getName(), false, getInterfaceClassLoader()))) {
                        // interfaceClass is not visible from origin classloader, override the classloader from
                        // interfaceClass into referenceConfig
                        setInterfaceClassLoader(interfaceClass.getClassLoader());
                    }
                } catch (ClassNotFoundException e) {
                    // class not found from origin classloader, override the classloader from interfaceClass into
                    // referenceConfig
                    setInterfaceClassLoader(interfaceClass.getClassLoader());
                }
            }
        }
    }

    /**
     * 读取URL。
     *
     * @return URL
     */
    @Parameter(excluded = true)
    public String getUrl() {
        return url;
    }

    /**
     * 设置URL。
     *
     * @param url 本次操作使用的 URL
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * 读取消费者。
     *
     * @return 消费者
     */
    public ConsumerConfig getConsumer() {
        return consumer;
    }

    /**
     * 设置消费者。
     *
     * @param consumer 消费者
     */
    public void setConsumer(ConsumerConfig consumer) {
        this.consumer = consumer;
    }

    /**
     * 返回字段 {@code unloadClusterRelated}。
     *
     * @return 布尔结果
     */
    @Parameter(key = UNLOAD_CLUSTER_RELATED)
    public Boolean getUnloadClusterRelated() {
        return unloadClusterRelated;
    }

    /**
     * 将 {@code unloadClusterRelated} 保存到字段 {@code unloadClusterRelated}。
     */
    public void setUnloadClusterRelated(Boolean unloadClusterRelated) {
        this.unloadClusterRelated = unloadClusterRelated;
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
     * 解析文件。相关处理委托给 {@code SystemPropertyConfigUtils.getSystemProperty}。
     */
    protected void resolveFile() {
        String resolve = System.getProperty(interfaceName);
        String resolveFile = null;
        if (StringUtils.isEmpty(resolve)) {
            resolveFile = SystemPropertyConfigUtils.getSystemProperty(CommonConstants.DubboProperty.DUBBO_RESOLVE_FILE);
            if (StringUtils.isEmpty(resolveFile)) {
                File userResolveFile = new File(
                        new File(SystemPropertyConfigUtils.getSystemProperty(USER_HOME)), "dubbo-resolve.properties");
                if (userResolveFile.exists()) {
                    resolveFile = userResolveFile.getAbsolutePath();
                }
            }
            if (resolveFile != null && resolveFile.length() > 0) {
                Properties properties = new RegexProperties();
                try (FileInputStream fis = new FileInputStream(resolveFile)) {
                    properties.load(fis);
                } catch (IOException e) {
                    throw new IllegalStateException("Failed to load " + resolveFile + ", cause: " + e.getMessage(), e);
                }

                resolve = properties.getProperty(interfaceName);
            }
        }
        if (StringUtils.isNotEmpty(resolve)) {
            url = resolve;
            if (logger.isWarnEnabled()) {
                if (resolveFile != null) {
                    logger.warn(
                            COMMON_UNEXPECTED_EXCEPTION,
                            "",
                            "",
                            "Using default dubbo resolve file " + resolveFile + " replace " + interfaceName + ""
                                    + resolve + " to p2p invoke remote service.");
                } else {
                    logger.warn(
                            COMMON_UNEXPECTED_EXCEPTION,
                            "",
                            "",
                            "Using -D" + interfaceName + "=" + resolve + " to p2p invoke remote service.");
                }
            }
        }
    }

    /**
     * 相关处理委托给 {@code consumer.getRegistries}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#computeValidRegistryIds
     */
    @Override
    protected void computeValidRegistryIds() {
        if (consumer != null && notHasSelfRegistryProperty()) {
            setRegistries(consumer.getRegistries());
            setRegistryIds(consumer.getRegistryIds());
        }
        super.computeValidRegistryIds();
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
     * 读取版本。相关处理委托给 {@code consumer.getVersion}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#getVersion()
     */
    @Override
    public String getVersion() {
        return StringUtils.isEmpty(this.version)
                ? (consumer != null ? consumer.getVersion() : this.version)
                : this.version;
    }

    /**
     * 读取分组。相关处理委托给 {@code consumer.getGroup}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#getGroup()
     */
    @Override
    public String getGroup() {
        return StringUtils.isEmpty(this.group) ? (consumer != null ? consumer.getGroup() : this.group) : this.group;
    }

    /**
     * 相关处理委托给 {@code consumer.getReferAsync}。
     *
     * @return 布尔结果
     */
    public Boolean shouldReferAsync() {
        Boolean shouldReferAsync = getReferAsync();
        if (shouldReferAsync == null) {
            shouldReferAsync = consumer != null && consumer.getReferAsync() != null && consumer.getReferAsync();
        }

        return shouldReferAsync;
    }

    /**
     * 实现 {@code get} 时以{@code check}为输入，返回 {@code T} 类型的结果。
     */
    @Transient
    public abstract T get(boolean check);

    /**
     * 实现 {@code checkOrDestroy} 时以超时时间为输入。
     *
     * @param timeout 超时时间
     */
    @Transient
    public abstract void checkOrDestroy(long timeout);

    /**
     * 结果取自 {@code get(true)}。
     */
    @Transient
    public final T get() {
        return get(true);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code getModuleConfigManager().removeConfig(this)}。
     */
    public void destroy() {
        getModuleConfigManager().removeConfig(this);
    }
}
