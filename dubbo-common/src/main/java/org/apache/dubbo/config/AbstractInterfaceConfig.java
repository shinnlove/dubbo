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
import org.apache.dubbo.common.Version;
import org.apache.dubbo.common.aot.NativeDetector;
import org.apache.dubbo.common.compiler.support.AdaptiveCompiler;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.config.Environment;
import org.apache.dubbo.common.config.InmemoryConfiguration;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConfigUtils;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.common.utils.ReflectUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;
import org.apache.dubbo.rpc.model.ServiceMetadata;

import java.beans.Transient;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.CommonConstants.COMMA_SPLIT_PATTERN;
import static org.apache.dubbo.common.constants.CommonConstants.DUBBO_VERSION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.INVOKER_LISTENER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PID_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REFERENCE_FILTER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.RELEASE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TAG_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TIMESTAMP_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_NO_METHOD_FOUND;
import static org.apache.dubbo.config.Constants.DEFAULT_NATIVE_PROXY;

/**
 * Dubbo 配置中的 {@code AbstractInterfaceConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractMethodConfig} 的约定。
 * 主要处理入口为 {@code processExtraRefresh}。
 *
 * Abstract configuration for the interface.
 *
 * @export
 */
public abstract class AbstractInterfaceConfig extends AbstractMethodConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -1559314110797223229L;

    /**
     * 接口全名。由 {@link #setInterface} 更新，{@link #getInterface} 读取。
     *
     * Interface name of the exported service.
     */
    protected String interfaceName;

    /**
     * 接口类加载器。
     * 由 {@link #setInterfaceClassLoader} 更新，{@link #getInterfaceClassLoader} 读取。
     *
     * ClassLoader associated with the interface.
     */
    protected transient ClassLoader interfaceClassLoader;

    /**
     * 版本。由 {@link #setVersion} 更新，{@code getVersion} 读取。
     *
     * Version of the remote service referenced by the consumer/provider.
     */
    protected String version;

    /**
     * 分组。由 {@link #setGroup} 更新，{@code getGroup} 读取。
     *
     * Group of the remote service referenced by the consumer/provider.
     */
    protected String group;

    /**
     * 服务元数据。
     *
     * Service metadata configuration.
     */
    protected ServiceMetadata serviceMetadata;

    /**
     * 本地。由 {@code setLocal} 更新，{@link #getLocal} 读取。
     *
     * Local implementation class name for the service interface.
     */
    protected String local;

    /**
     * 由 {@code setStub} 更新，{@link #getStub} 读取。
     *
     * Local stub class name for the service interface.
     */
    protected String stub;

    /**
     * 监控器。由 {@code setMonitor} 更新，{@link #getMonitor} 读取。
     *
     * Service monitoring configuration.
     */
    protected MonitorConfig monitor;

    /**
     * 代理对象。保存 {@link #getProxy} 返回的值。
     *
     * Strategy for generating dynamic agents (options: "jdk" or "javassist").
     */
    protected String proxy;

    /**
     * 集群。由 {@link #setCluster} 更新，{@link #getCluster} 读取。
     *
     * Cluster type for service.
     */
    protected String cluster;

    /**
     * 过滤器。由 {@link #setFilter} 更新，{@link #getFilter} 读取。
     *
     * Filters for service exposure or reference (multiple filters can be separated by commas).
     */
    protected String filter;

    /**
     * 监听器。由 {@link #setListener} 更新，{@link #getListener} 读取。
     *
     * Listeners for service exposure or reference (multiple listeners can be separated by commas).
     */
    protected String listener;

    /**
     * 由 {@link #setOwner} 更新，{@link #getOwner} 读取。
     *
     * Owner of the service providers.
     */
    protected String owner;

    /**
     * 由 {@link #setConnections} 更新，{@link #getConnections} 读取。
     *
     * Connection limits: 0 for shared connection, otherwise specifying connections for the service.
     */
    protected Integer connections;

    /**
     * 由 {@link #setLayer} 更新，{@link #getLayer} 读取。
     *
     * Layer of service providers.
     */
    protected String layer;

    /**
     * 应用。由 {@link #setApplication} 更新，{@link #getApplication} 读取。
     *
     * Application configuration for the service.
     */
    protected ApplicationConfig application;

    /**
     * 模块。由 {@link #setModule} 更新，{@link #getModule} 读取。
     *
     * Module configuration for the service.
     */
    protected ModuleConfig module;

    /**
     * 由 {@link #setRegistries} 更新，{@link #getRegistries} 读取。
     *
     * Registries where the service will be registered (use this or registryIds, not both).
     */
    protected List<RegistryConfig> registries;

    /**
     * 方法集合。由 {@link #setMethods} 更新，{@link #getMethods} 读取。
     *
     * Method-specific configuration.
     */
    private List<MethodConfig> methods;

    /**
     * 由 {@link #setRegistryIds} 更新，{@link #getRegistryIds} 读取。
     *
     * Registry IDs for service registration (use this or registries, not both).
     */
    protected String registryIds;

    /**
     * 由 {@link #setOnconnect} 更新，{@link #getOnconnect} 读取。
     *
     * Event handler for connection establishment.
     */
    protected String onconnect;

    /**
     * 由 {@link #setOndisconnect} 更新，{@link #getOndisconnect} 读取。
     *
     * Event handler for disconnection.
     */
    protected String ondisconnect;

    /**
     * 由 {@link #setMetadataReportConfig} 更新，{@link #getMetadataReportConfig} 读取。
     *
     * Metadata report configuration.
     */
    protected MetadataReportConfig metadataReportConfig;

    /**
     * 配置中心。由 {@link #setConfigCenter} 更新，{@link #getConfigCenter} 读取。
     *
     * Configuration center settings.
     */
    protected ConfigCenterConfig configCenter;

    /**
     * 由 {@link #setCallbacks} 更新，{@link #getCallbacks} 读取。
     *
     * Callback limits for the service.
     */
    private Integer callbacks;

    /**
     * 作用域。由 {@link #setScope} 更新，{@link #getScope} 读取。
     *
     * Service scope ("local" implies searching in the current JVM only).
     */
    private String scope;

    /**
     * 标签。由 {@link #setTag} 更新，{@link #getTag} 读取。
     *
     * Custom tag for the service configuration.
     */
    protected String tag;

    /**
     * 由 {@link #setAuth} 更新，{@link #getAuth} 读取。
     *
     * Enable service authentication.
     */
    private Boolean auth;

    /**
     * 由 {@link #setAuthenticator} 更新，{@link #getAuthenticator} 读取。
     *
     * Authenticator for authentication
     */
    private String authenticator;

    /**
     * 由 {@link #setUsername} 更新，{@link #getUsername} 读取。
     *
     * Username for basic authenticator
     */
    private String username;

    /**
     * 由 {@link #setPassword} 更新，{@link #getPassword} 读取。
     *
     * Password for basic authenticator
     */
    private String password;

    /**
     * 单例。由 {@link #setSingleton} 更新，{@link #getSingleton} 读取。
     *
     * Use separate instances for services with the same serviceKey (applies when using ReferenceConfig and SimpleReferenceCache together).
     * Directly calling ReferenceConfig.get() will not check this attribute.
     */
    private Boolean singleton;

    public AbstractInterfaceConfig() {}

    /**
     * 将 {@code moduleModel} 传给父类构造器。
     *
     * @param moduleModel 模块作用域模型
     */
    public AbstractInterfaceConfig(ModuleModel moduleModel) {
        super(moduleModel);
    }

    /**
     * URL集合。保存 {@link #getExportedUrls} 返回的值。
     *
     * The url of the reference service
     */
    protected final transient List<URL> urls = new ArrayList<>();

    /**
     * 读取URL集合。
     *
     * @return 导出标志URL集合
     */
    @Transient
    public List<URL> getExportedUrls() {
        return urls;
    }

    /**
     * 转换为URL。结果取自 {@code urls.isEmpty() ? null : urls.iterator().next()}。
     *
     * @return 本次操作得到的 URL
     */
    public URL toUrl() {
        return urls.isEmpty() ? null : urls.iterator().next();
    }

    /**
     * 读取URL集合。
     */
    public List<URL> toUrls() {
        return urls;
    }

    /**
     * 相关处理委托给 {@code this.configCenter.setScopeModel}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#postProcessAfterScopeModelChanged
     */
    @Override
    protected void postProcessAfterScopeModelChanged(ScopeModel oldScopeModel, ScopeModel newScopeModel) {
        super.postProcessAfterScopeModelChanged(oldScopeModel, newScopeModel);
        // change referenced config's scope model
        ApplicationModel applicationModel = ScopeModelUtil.getApplicationModel(getScopeModel());
        if (this.configCenter != null && this.configCenter.getScopeModel() != applicationModel) {
            this.configCenter.setScopeModel(applicationModel);
        }
        if (this.metadataReportConfig != null && this.metadataReportConfig.getScopeModel() != applicationModel) {
            this.metadataReportConfig.setScopeModel(applicationModel);
        }
        if (this.monitor != null && this.monitor.getScopeModel() != applicationModel) {
            this.monitor.setScopeModel(applicationModel);
        }
        if (CollectionUtils.isNotEmpty(this.registries)) {
            this.registries.forEach(registryConfig -> {
                if (registryConfig.getScopeModel() != applicationModel) {
                    registryConfig.setScopeModel(applicationModel);
                }
            });
        }
    }

    /**
     * 检查注册中心。内部调用 {@link #convertRegistryIdsToRegistries}。
     *
     * Check whether the registry config is exists, and then conversion it to {@link RegistryConfig}
     */
    protected void checkRegistry() {
        convertRegistryIdsToRegistries();

        for (RegistryConfig registryConfig : registries) {
            if (!registryConfig.isValid()) {
                throw new IllegalStateException("No registry config found or it's not a valid config! "
                        + "The registry config is: " + registryConfig);
            }
        }
    }

    /**
     * 追加运行时参数集合。通过 {@code map} 记录键值映射。
     *
     * @param map 映射表
     */
    public static void appendRuntimeParameters(Map<String, String> map) {
        map.put(DUBBO_VERSION_KEY, Version.getProtocolVersion());
        map.put(RELEASE_KEY, Version.getVersion());
        map.put(TIMESTAMP_KEY, String.valueOf(System.currentTimeMillis()));
        if (ConfigUtils.getPid() > 0) {
            map.put(PID_KEY, String.valueOf(ConfigUtils.getPid()));
        }
    }

    /**
     * 相关处理委托给 {@code NativeDetector.inNativeImage}。
     *
     * To obtain the method list in the port, use reflection when in native mode and javassist otherwise.
     *
     * @param interfaceClass
     * @return
     */
    protected String[] methods(Class<?> interfaceClass) {
        if (NativeDetector.inNativeImage()) {
            return Arrays.stream(interfaceClass.getMethods())
                    .map(Method::getName)
                    .toArray(String[]::new);
        } else {
            return ClassUtils.getMethodNames(interfaceClass);
        }
    }

    /**
     * 读取配置环境。结果取自 {@code getScopeModel().modelEnvironment()}。
     *
     * @return 配置环境
     */
    protected Environment getEnvironment() {
        return getScopeModel().modelEnvironment();
    }

    /**
     * 其中检查接口的步骤交给 {@link #checkInterface}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#processExtraRefresh
     */
    @Override
    protected void processExtraRefresh(String preferredPrefix, InmemoryConfiguration subPropsConfiguration) {
        if (StringUtils.hasText(interfaceName)) {
            Class<?> interfaceClass;
            try {
                interfaceClass = ClassUtils.forName(interfaceName);
            } catch (ClassNotFoundException e) {
                // There may be no interface class when generic call
                return;
            }

            checkInterface();

            // Auto create MethodConfig/ArgumentConfig according to config props
            Map<String, String> configProperties = subPropsConfiguration.getProperties();
            Method[] methods;
            try {
                methods = interfaceClass.getMethods();
            } catch (Throwable e) {
                // NoClassDefFoundError may be thrown if interface class's dependency jar is missing
                return;
            }

            for (Method method : methods) {
                if (ConfigurationUtils.hasSubProperties(configProperties, method.getName())) {
                    MethodConfig methodConfig = getMethodByName(method.getName());
                    // Add method config if not found
                    if (methodConfig == null) {
                        methodConfig = new MethodConfig();
                        methodConfig.setName(method.getName());
                        this.addMethod(methodConfig);
                    }
                    // Add argument config
                    // dubbo.service.{interfaceName}.{methodName}.{arg-index}.xxx=xxx
                    java.lang.reflect.Parameter[] arguments = method.getParameters();
                    for (int i = 0; i < arguments.length; i++) {
                        if (getArgumentByIndex(methodConfig, i) == null
                                && hasArgumentConfigProps(configProperties, methodConfig.getName(), i)) {

                            ArgumentConfig argumentConfig = new ArgumentConfig();
                            argumentConfig.setIndex(i);
                            methodConfig.addArgument(argumentConfig);
                        }
                    }
                }
            }

            // refresh MethodConfigs
            List<MethodConfig> methodConfigs = this.getMethods();
            if (methodConfigs != null && methodConfigs.size() > 0) {
                // whether ignore invalid method config
                Object ignoreInvalidMethodConfigVal = getEnvironment()
                        .getConfiguration()
                        .getProperty(ConfigKeys.DUBBO_CONFIG_IGNORE_INVALID_METHOD_CONFIG, "false");
                boolean ignoreInvalidMethodConfig = Boolean.parseBoolean(ignoreInvalidMethodConfigVal.toString());

                Class<?> finalInterfaceClass = interfaceClass;
                List<MethodConfig> validMethodConfigs = methodConfigs.stream()
                        .filter(methodConfig -> {
                            methodConfig.setParentPrefix(preferredPrefix);
                            methodConfig.setScopeModel(getScopeModel());
                            methodConfig.refresh();
                            // verify method config
                            return verifyMethodConfig(methodConfig, finalInterfaceClass, ignoreInvalidMethodConfig);
                        })
                        .collect(Collectors.toList());
                this.setMethods(validMethodConfigs);
            }
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * it is used for skipping the check of interface since dubbo 3.2
     * rest and triple protocol allow the service is implement class
     */
    protected void checkInterface() {}

    /**
     * 内部调用 {@link #isNeedCheckMethod}。
     *
     * @param methodConfig 方法配置
     * @param interfaceClass 服务接口类型
     * @return 条件是否成立
     */
    protected boolean verifyMethodConfig(
            MethodConfig methodConfig, Class<?> interfaceClass, boolean ignoreInvalidMethodConfig) {
        String methodName = methodConfig.getName();
        if (StringUtils.isEmpty(methodName)) {
            String msg = "<dubbo:method> name attribute is required! Please check: " + "<dubbo:service interface=\""
                    + interfaceName + "\" ... >" + "<dubbo:method name=\"\" ... /></<dubbo:reference>";
            if (ignoreInvalidMethodConfig) {
                logger.warn(CONFIG_NO_METHOD_FOUND, "", "", msg);
                return false;
            } else {
                throw new IllegalStateException(msg);
            }
        }

        boolean hasMethod = Arrays.stream(interfaceClass.getMethods())
                .anyMatch(method -> method.getName().equals(methodName));
        if (!hasMethod) {
            String msg = "Found invalid method config, the interface " + interfaceClass.getName()
                    + " not found method \"" + methodName + "\" : [" + methodConfig + "]";
            if (ignoreInvalidMethodConfig) {
                logger.warn(CONFIG_NO_METHOD_FOUND, "", "", msg);
                return false;
            } else {
                if (!isNeedCheckMethod()) {
                    msg = "Generic call: " + msg;
                    logger.warn(CONFIG_NO_METHOD_FOUND, "", "", msg);
                } else {
                    throw new IllegalStateException(msg);
                }
            }
        }
        return true;
    }

    /**
     * 相关处理委托给 {@code methodConfig.getArguments}。
     *
     * @param methodConfig 方法配置
     */
    private ArgumentConfig getArgumentByIndex(MethodConfig methodConfig, int argIndex) {
        if (methodConfig.getArguments() != null && methodConfig.getArguments().size() > 0) {
            for (ArgumentConfig argument : methodConfig.getArguments()) {
                if (argument.getIndex() != null && argument.getIndex() == argIndex) {
                    return argument;
                }
            }
        }
        return null;
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Transient
    protected boolean isNeedCheckMethod() {
        return true;
    }

    /**
     * 相关处理委托给 {@code ConfigurationUtils.hasSubProperties}。
     *
     * @param configProperties 配置属性集合
     * @param methodName 方法名
     * @return 条件是否成立
     */
    private boolean hasArgumentConfigProps(Map<String, String> configProperties, String methodName, int argIndex) {
        String argPrefix = methodName + "." + argIndex + ".";
        return ConfigurationUtils.hasSubProperties(configProperties, argPrefix);
    }

    protected MethodConfig getMethodByName(String name) {
        if (methods != null && methods.size() > 0) {
            for (MethodConfig methodConfig : methods) {
                if (StringUtils.isEquals(methodConfig.getName(), name)) {
                    return methodConfig;
                }
            }
        }
        return null;
    }

    /**
     * 内部调用 {@link #verifyStubAndLocal}。
     *
     * Legitimacy check of stub, note that: the local will deprecated, and replace with <code>stub</code>
     *
     * @param interfaceClass for provider side, it is the {@link Class} of the service that will be exported; for consumer
     *                       side, it is the {@link Class} of the remote service interface
     */
    protected void checkStubAndLocal(Class<?> interfaceClass) {
        verifyStubAndLocal(local, "Local", interfaceClass);
        verifyStubAndLocal(stub, "Stub", interfaceClass);
    }

    /**
     * 内部调用 {@link #verify}。
     *
     * @param className 类名
     * @param interfaceClass 服务接口类型
     */
    private void verifyStubAndLocal(String className, String label, Class<?> interfaceClass) {
        if (ConfigUtils.isNotEmpty(className)) {
            Class<?> localClass = ConfigUtils.isDefault(className)
                    ? ReflectUtils.forName(interfaceClass.getName() + label)
                    : ReflectUtils.forName(className);
            verify(interfaceClass, localClass);
        }
    }

    /**
     * {@code !interfaceClass.isAssignableFrom(localClass)} 成立时抛出 {@code IllegalStateException}。
     * 相关处理委托给 {@code interfaceClass.isAssignableFrom}。
     *
     * @param interfaceClass 服务接口类型
     * @param localClass 本地类
     */
    private void verify(Class<?> interfaceClass, Class<?> localClass) {
        if (!interfaceClass.isAssignableFrom(localClass)) {
            throw new IllegalStateException("The local implementation class " + localClass.getName()
                    + " not implement interface " + interfaceClass.getName());
        }

        try {
            // Check if the localClass a constructor with parameter whose type is interfaceClass
            ReflectUtils.findConstructor(localClass, interfaceClass);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("No such constructor \"public " + localClass.getSimpleName() + "("
                    + interfaceClass.getName() + ")\" in local implementation class " + localClass.getName());
        }
    }

    /**
     * 内部调用 {@link #computeValidRegistryIds}。
     */
    private void convertRegistryIdsToRegistries() {
        computeValidRegistryIds();
        if (StringUtils.isEmpty(registryIds)) {
            if (CollectionUtils.isEmpty(registries)) {
                List<RegistryConfig> registryConfigs = getConfigManager().getDefaultRegistries();
                registryConfigs = new ArrayList<>(registryConfigs);
                setRegistries(registryConfigs);
            }
        } else {
            String[] ids = COMMA_SPLIT_PATTERN.split(registryIds);
            List<RegistryConfig> tmpRegistries = new ArrayList<>();
            Arrays.stream(ids).forEach(id -> {
                if (tmpRegistries.stream().noneMatch(reg -> reg.getId().equals(id))) {
                    Optional<RegistryConfig> globalRegistry = getConfigManager().getRegistry(id);
                    if (globalRegistry.isPresent()) {
                        tmpRegistries.add(globalRegistry.get());
                    } else {
                        throw new IllegalStateException("Registry not found: " + id);
                    }
                }
            });
            setRegistries(tmpRegistries);
        }
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code CollectionUtils.isEmpty(registries) && StringUtils.isEmpty(registryIds)}。
     *
     * @return 条件是否成立
     */
    protected boolean notHasSelfRegistryProperty() {
        return CollectionUtils.isEmpty(registries) && StringUtils.isEmpty(registryIds);
    }

    /**
     * 其中设置应用的步骤交给 {@link #setApplication}。
     *
     * @param interfaceConfig 接口配置
     */
    protected void completeCompoundConfigs(AbstractInterfaceConfig interfaceConfig) {
        if (interfaceConfig != null) {
            if (application == null) {
                setApplication(interfaceConfig.getApplication());
            }
            if (module == null) {
                setModule(interfaceConfig.getModule());
            }
            if (notHasSelfRegistryProperty()) {
                setRegistries(interfaceConfig.getRegistries());
                setRegistryIds(interfaceConfig.getRegistryIds());
            }
            if (monitor == null) {
                setMonitor(interfaceConfig.getMonitor());
            }
        }
        if (module != null) {
            if (notHasSelfRegistryProperty()) {
                setRegistries(module.getRegistries());
            }
            if (monitor == null) {
                setMonitor(module.getMonitor());
            }
        }
        if (application != null) {
            if (notHasSelfRegistryProperty()) {
                setRegistries(application.getRegistries());
                setRegistryIds(application.getRegistryIds());
            }
            if (monitor == null) {
                setMonitor(application.getMonitor());
            }
        }
    }

    /**
     * 内部调用 {@link #notHasSelfRegistryProperty}。
     */
    protected void computeValidRegistryIds() {
        if (application != null && notHasSelfRegistryProperty()) {
            setRegistries(application.getRegistries());
            setRegistryIds(application.getRegistryIds());
        }
    }

    /**
     * 读取本地。
     *
     * @return local
     * @deprecated Replace to <code>getStub()</code>
     */
    @Deprecated
    public String getLocal() {
        return local;
    }

    /**
     * 设置本地。
     *
     * @param local
     * @deprecated Replace to <code>setStub(Boolean)</code>
     */
    @Deprecated
    public void setLocal(Boolean local) {
        if (local == null) {
            setLocal((String) null);
        } else {
            setLocal(local.toString());
        }
    }

    /**
     * 设置本地。
     *
     * @param local
     * @deprecated Replace to <code>setStub(String)</code>
     */
    @Deprecated
    public void setLocal(String local) {
        this.local = local;
    }

    /**
     * 返回字段 {@code stub}。
     */
    public String getStub() {
        return stub;
    }

    public void setStub(Boolean stub) {
        if (stub == null) {
            setStub((String) null);
        } else {
            setStub(stub.toString());
        }
    }

    /**
     * 将 {@code stub} 保存到字段 {@code stub}。
     */
    public void setStub(String stub) {
        this.stub = stub;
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
     * 读取代理对象。
     * {@code NativeDetector.inNativeImage()} 成立时返回 {@code DEFAULT_NATIVE_PROXY}。
     *
     * @return 供消费者按业务接口调用的代理对象
     */
    public String getProxy() {
        if (NativeDetector.inNativeImage()) {
            return DEFAULT_NATIVE_PROXY;
        } else {
            return this.proxy;
        }
    }

    /**
     * 设置代理对象。相关处理委托给 {@code AdaptiveCompiler.setDefaultCompiler}。
     *
     * @param proxy 代理对象
     */
    public void setProxy(String proxy) {
        if (NativeDetector.inNativeImage()) {
            this.proxy = DEFAULT_NATIVE_PROXY;
            AdaptiveCompiler.setDefaultCompiler(DEFAULT_NATIVE_PROXY);
        } else {
            this.proxy = proxy;
        }
    }

    /**
     * 返回字段 {@code connections}。
     */
    public Integer getConnections() {
        return connections;
    }

    /**
     * 将 {@code connections} 保存到字段 {@code connections}。
     */
    public void setConnections(Integer connections) {
        this.connections = connections;
    }

    /**
     * 读取过滤器。
     *
     * @return 过滤器
     */
    @Parameter(key = REFERENCE_FILTER_KEY, append = true)
    public String getFilter() {
        return filter;
    }

    /**
     * 设置过滤器。
     *
     * @param filter 过滤器
     */
    public void setFilter(String filter) {
        this.filter = filter;
    }

    /**
     * 读取监听器。
     *
     * @return 监听器
     */
    @Parameter(key = INVOKER_LISTENER_KEY, append = true)
    public String getListener() {
        return listener;
    }

    /**
     * 设置监听器。
     *
     * @param listener 监听器
     */
    public void setListener(String listener) {
        this.listener = listener;
    }

    /**
     * 返回字段 {@code layer}。
     */
    public String getLayer() {
        return layer;
    }

    /**
     * 将 {@code layer} 保存到字段 {@code layer}。
     */
    public void setLayer(String layer) {
        this.layer = layer;
    }

    /**
     * 读取应用。应用有值时返回 {@code application}。
     *
     * Always use the global ApplicationConfig
     *
     * @return 应用
     */
    public ApplicationConfig getApplication() {
        if (application != null) {
            return application;
        }
        return getConfigManager().getApplicationOrElseThrow();
    }

    /**
     * 设置应用。
     *
     * @param application
     * @deprecated Use {@link org.apache.dubbo.config.AbstractConfig#setScopeModel(ScopeModel)}
     */
    @Deprecated
    public void setApplication(ApplicationConfig application) {
        this.application = application;
        if (application != null) {
            getConfigManager().setApplication(application);
        }
    }

    /**
     * 读取模块。模块有值时返回 {@code module}。
     *
     * @return 模块
     */
    public ModuleConfig getModule() {
        if (module != null) {
            return module;
        }
        return getModuleConfigManager().getModule().orElse(null);
    }

    /**
     * 设置模块。
     *
     * @param module
     * @deprecated Use {@link org.apache.dubbo.config.AbstractConfig#setScopeModel(ScopeModel)}
     */
    @Deprecated
    public void setModule(ModuleConfig module) {
        this.module = module;
        if (module != null) {
            getModuleConfigManager().setModule(module);
        }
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
     * 设置注册中心。内部调用 {@link #setRegistries}。
     *
     * @param registry 注册中心
     */
    public void setRegistry(RegistryConfig registry) {
        if (registry != null) {
            List<RegistryConfig> registries = new ArrayList<>(1);
            registries.add(registry);
            setRegistries(registries);
        } else {
            this.registries = null;
        }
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
     * 返回字段 {@code registryIds}。
     */
    @Parameter(excluded = true)
    public String getRegistryIds() {
        return registryIds;
    }

    /**
     * 将 {@code registryIds} 保存到字段 {@code registryIds}。
     */
    public void setRegistryIds(String registryIds) {
        this.registryIds = registryIds;
    }

    /**
     * 读取方法集合。
     *
     * @return 方法集合
     */
    public List<MethodConfig> getMethods() {
        return methods;
    }

    /**
     * 将 {@code (methods != null) ? new ArrayList<>(methods) : null} 保存到字段 {@code methods}。
     *
     * @param methods 方法集合
     */
    public void setMethods(List<? extends MethodConfig> methods) {
        this.methods = (methods != null) ? new ArrayList<>(methods) : null;
    }

    /**
     * 设置方法集合JSON。相关处理委托给 {@code methodsJson.forEach}。
     *
     * It is only used in native scenarios to get methodConfigs.
     * @param methodsJson
     */
    public void setMethodsJson(List<String> methodsJson) {
        if (methodsJson != null) {
            this.methods = new ArrayList<>();
            methodsJson.forEach(
                    (methodConfigJson) -> methods.add(JsonUtils.toJavaObject(methodConfigJson, MethodConfig.class)));
        } else {
            this.methods = null;
        }
    }

    /**
     * 添加方法。通过 {@code this.methods} 追加条目。
     *
     * @param methodConfig 方法配置
     */
    public void addMethod(MethodConfig methodConfig) {
        if (this.methods == null) {
            this.methods = new ArrayList<>();
        }
        this.methods.add(methodConfig);
    }

    /**
     * 读取监控器。监控器有值时返回 {@code monitor}。
     *
     * @return 监控器
     */
    public MonitorConfig getMonitor() {
        if (monitor != null) {
            return monitor;
        }
        // FIXME: instead of return null, we should set default monitor when getMonitor() return null in ConfigManager
        return getConfigManager().getMonitor().orElse(null);
    }

    /**
     * 设置监控器。具体调用 {@code setMonitor(new MonitorConfig(monitor))}。
     *
     * @deprecated Use {@link org.apache.dubbo.config.context.ConfigManager#setMonitor(MonitorConfig)}
     * @param monitor 监控器
     */
    @Deprecated
    public void setMonitor(String monitor) {
        setMonitor(new MonitorConfig(monitor));
    }

    /**
     * 设置监控器。
     *
     * @deprecated Use {@link org.apache.dubbo.config.context.ConfigManager#setMonitor(MonitorConfig)}
     * @param monitor 监控器
     */
    @Deprecated
    public void setMonitor(MonitorConfig monitor) {
        this.monitor = monitor;
        if (monitor != null) {
            getConfigManager().setMonitor(monitor);
        }
    }

    /**
     * 返回字段 {@code owner}。
     */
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
     * 读取配置中心。配置中心有值时返回 {@code configCenter}。
     *
     * @deprecated Use {@link org.apache.dubbo.config.context.ConfigManager#getConfigCenter(String)}
     * @return 配置中心
     */
    @Deprecated
    public ConfigCenterConfig getConfigCenter() {
        if (configCenter != null) {
            return configCenter;
        }
        Collection<ConfigCenterConfig> configCenterConfigs = getConfigManager().getConfigCenters();
        if (CollectionUtils.isNotEmpty(configCenterConfigs)) {
            return configCenterConfigs.iterator().next();
        }
        return null;
    }

    /**
     * 设置配置中心。
     *
     * @deprecated Use {@link org.apache.dubbo.config.context.ConfigManager#addConfigCenter(ConfigCenterConfig)}
     * @param configCenter 配置中心
     */
    @Deprecated
    public void setConfigCenter(ConfigCenterConfig configCenter) {
        this.configCenter = configCenter;
        if (configCenter != null) {
            getConfigManager().addConfigCenter(configCenter);
        }
    }

    /**
     * 返回字段 {@code callbacks}。
     */
    public Integer getCallbacks() {
        return callbacks;
    }

    /**
     * 将 {@code callbacks} 保存到字段 {@code callbacks}。
     */
    public void setCallbacks(Integer callbacks) {
        this.callbacks = callbacks;
    }

    /**
     * 返回字段 {@code onconnect}。
     */
    public String getOnconnect() {
        return onconnect;
    }

    /**
     * 将 {@code onconnect} 保存到字段 {@code onconnect}。
     */
    public void setOnconnect(String onconnect) {
        this.onconnect = onconnect;
    }

    /**
     * 返回字段 {@code ondisconnect}。
     */
    public String getOndisconnect() {
        return ondisconnect;
    }

    /**
     * 将 {@code ondisconnect} 保存到字段 {@code ondisconnect}。
     */
    public void setOndisconnect(String ondisconnect) {
        this.ondisconnect = ondisconnect;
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
     * {@code metadataReportConfig}有值时返回 {@code metadataReportConfig}。
     * 相关处理委托给 {@code metadataReportConfigs.iterator}。
     *
     * @deprecated Use {@link org.apache.dubbo.config.context.ConfigManager#getMetadataConfigs()}
     */
    @Deprecated
    public MetadataReportConfig getMetadataReportConfig() {
        if (metadataReportConfig != null) {
            return metadataReportConfig;
        }
        Collection<MetadataReportConfig> metadataReportConfigs =
                getConfigManager().getMetadataConfigs();
        if (CollectionUtils.isNotEmpty(metadataReportConfigs)) {
            return metadataReportConfigs.iterator().next();
        }
        return null;
    }

    /**
     * 将 {@code metadataReportConfig} 保存到字段 {@code metadataReportConfig}。
     *
     * @deprecated Use {@link org.apache.dubbo.config.context.ConfigManager#addMetadataReport(MetadataReportConfig)}
     */
    @Deprecated
    public void setMetadataReportConfig(MetadataReportConfig metadataReportConfig) {
        this.metadataReportConfig = metadataReportConfig;
        if (metadataReportConfig != null) {
            getConfigManager().addMetadataReport(metadataReportConfig);
        }
    }

    /**
     * 读取标签。
     *
     * @return 标签
     */
    @Parameter(key = TAG_KEY)
    public String getTag() {
        return tag;
    }

    /**
     * 设置标签。
     *
     * @param tag 标签
     */
    public void setTag(String tag) {
        this.tag = tag;
    }

    /**
     * 返回字段 {@code auth}。
     *
     * @return 布尔结果
     */
    public Boolean getAuth() {
        return auth;
    }

    /**
     * 将 {@code auth} 保存到字段 {@code auth}。
     */
    public void setAuth(Boolean auth) {
        this.auth = auth;
    }

    /**
     * 返回字段 {@code authenticator}。
     */
    public String getAuthenticator() {
        return authenticator;
    }

    /**
     * 将 {@code authenticator} 保存到字段 {@code authenticator}。返回当前对象以便连续配置。
     */
    public AbstractInterfaceConfig setAuthenticator(String authenticator) {
        this.authenticator = authenticator;
        return this;
    }

    /**
     * 返回字段 {@code username}。
     */
    public String getUsername() {
        return username;
    }

    /**
     * 将 {@code username} 保存到字段 {@code username}。返回当前对象以便连续配置。
     */
    public AbstractInterfaceConfig setUsername(String username) {
        this.username = username;
        return this;
    }

    /**
     * 返回字段 {@code password}。
     */
    public String getPassword() {
        return password;
    }

    /**
     * 将 {@code password} 保存到字段 {@code password}。返回当前对象以便连续配置。
     */
    public AbstractInterfaceConfig setPassword(String password) {
        this.password = password;
        return this;
    }

    /**
     * 读取SSL配置。结果取自 {@code getConfigManager().getSsl().orElse(null)}。
     *
     * @return SSL配置
     */
    public SslConfig getSslConfig() {
        return getConfigManager().getSsl().orElse(null);
    }

    /**
     * 读取单例。
     *
     * @return 单例
     */
    public Boolean getSingleton() {
        return singleton;
    }

    /**
     * 设置单例。
     *
     * @param singleton 单例
     */
    public void setSingleton(Boolean singleton) {
        this.singleton = singleton;
    }

    /**
     * 初始化服务元数据。其中读取版本的步骤交给 {@code getVersion}。
     *
     * @param interfaceConfig 接口配置
     */
    protected void initServiceMetadata(AbstractInterfaceConfig interfaceConfig) {
        serviceMetadata.setVersion(getVersion(interfaceConfig));
        serviceMetadata.setGroup(getGroup(interfaceConfig));
        serviceMetadata.setDefaultGroup(getGroup(interfaceConfig));
        serviceMetadata.setServiceInterfaceName(getInterface());
    }

    /**
     * 读取分组。相关处理委托给 {@code interfaceConfig.getGroup}。
     *
     * @param interfaceConfig 接口配置
     * @return 分组
     */
    public String getGroup(AbstractInterfaceConfig interfaceConfig) {
        return StringUtils.isEmpty(getGroup())
                ? (interfaceConfig != null ? interfaceConfig.getGroup() : getGroup())
                : getGroup();
    }

    /**
     * 读取版本。相关处理委托给 {@code interfaceConfig.getVersion}。
     *
     * @param interfaceConfig 接口配置
     * @return 版本
     */
    public String getVersion(AbstractInterfaceConfig interfaceConfig) {
        return StringUtils.isEmpty(getVersion())
                ? (interfaceConfig != null ? interfaceConfig.getVersion() : getVersion())
                : getVersion();
    }

    /**
     * 读取版本。
     *
     * @return 版本
     */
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
     * 读取接口全名。
     *
     * @return 接口
     */
    public String getInterface() {
        return interfaceName;
    }

    /**
     * 设置接口全名。
     *
     * @param interfaceName 接口全名
     */
    public void setInterface(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    /**
     * 读取接口类加载器。
     *
     * @return 接口类加载器
     */
    @Transient
    public ClassLoader getInterfaceClassLoader() {
        return interfaceClassLoader;
    }

    /**
     * 设置接口类加载器。
     *
     * @param interfaceClassLoader 接口类加载器
     */
    public void setInterfaceClassLoader(ClassLoader interfaceClassLoader) {
        this.interfaceClassLoader = interfaceClassLoader;
    }
}
