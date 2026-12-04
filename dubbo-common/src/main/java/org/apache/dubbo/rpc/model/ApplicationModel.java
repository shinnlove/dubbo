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
package org.apache.dubbo.rpc.model;

import org.apache.dubbo.common.config.Environment;
import org.apache.dubbo.common.context.ApplicationExt;
import org.apache.dubbo.common.deploy.ApplicationDeployer;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.manager.ExecutorRepository;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.context.ConfigManager;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;

/**
 * 应用级作用域。应用拥有自己的配置、服务发现及一个或多个模块。部署多个接口时应用实例仍按应用维度发布。
 *
 * {@link ExtensionLoader}, {@code DubboBootstrap} and this class are at present designed to be
 * singleton or static (by itself totally static or uses some static fields). So the instances
 * returned from them are of process scope. If you want to support multiple dubbo servers in one
 * single process, you may need to refactor those three classes.
 * <p>
 * Represent an application which is using Dubbo and store basic metadata info for using
 * during the processing of RPC invoking.
 * <p>
 * ApplicationModel includes many ProviderModel which is about published services
 * and many Consumer Model which is about subscribed services.
 * <p>
 */
public class ApplicationModel extends ScopeModel {
    /** 记录 ApplicationModel 的运行日志。 */
    protected static final Logger LOGGER = LoggerFactory.getLogger(ApplicationModel.class);

    /** 字符串常量，取值为 {@code "ApplicationModel"}。 */
    public static final String NAME = "ApplicationModel";

    /** 由 {@link #addModule} 添加元素的列表模块模型。 */
    private final List<ModuleModel> moduleModels = new CopyOnWriteArrayList<>();

    /** 由 {@link #addModule} 添加元素的列表模块模型。 */
    private final List<ModuleModel> pubModuleModels = new CopyOnWriteArrayList<>();

    /** 配置环境。由 {@link #setEnvironment} 更新，{@link #modelEnvironment} 读取。 */
    private volatile Environment environment;

    /** 配置管理器。由 {@link #setConfigManager} 更新，{@link #getApplicationConfigManager} 读取。 */
    private volatile ConfigManager configManager;

    /** 服务仓库。由 {@link #setServiceRepository} 更新，{@link #getApplicationServiceRepository} 读取。 */
    private volatile ServiceRepository serviceRepository;

    /** 由 {@link #setDeployer} 更新，{@link #getDeployer} 读取。 */
    private volatile ApplicationDeployer deployer;

    /** 框架作用域模型。保存 {@link #getFrameworkModel} 返回的值。 */
    private final FrameworkModel frameworkModel;

    /** 内部模块。保存 {@link #getInternalModule} 返回的值。 */
    private final ModuleModel internalModule;

    /** 默认模块。保存 {@link #getDefaultModule} 返回的值。 */
    private volatile ModuleModel defaultModule;

    // internal module index is 0, default module index is 1
    /** 模块下标。 */
    private final AtomicInteger moduleIndex = new AtomicInteger(0);

    // --------- static methods ----------//

    /**
     * 应用作用域模型有值时返回 {@code applicationModel}。内部调用 {@link #defaultModel}。
     *
     * @param applicationModel 应用作用域模型
     */
    public static ApplicationModel ofNullable(ApplicationModel applicationModel) {
        if (applicationModel != null) {
            return applicationModel;
        } else {
            return defaultModel();
        }
    }

    /**
     * 结果取自 {@code FrameworkModel.defaultModel().defaultApplication()}。
     *
     * During destroying the default FrameworkModel, the FrameworkModel.defaultModel() or ApplicationModel.defaultModel()
     * will return a broken model, maybe cause unpredictable problem.
     * Recommendation: Avoid using the default model as much as possible.
     *
     * @return the global default ApplicationModel
     */
    public static ApplicationModel defaultModel() {
        // should get from default FrameworkModel, avoid out of sync
        return FrameworkModel.defaultModel().defaultApplication();
    }

    // ------------- instance methods ---------------//

    /**
     * 沿用本类的构造流程，以 {@code frameworkModel, false} 作为委托参数。
     *
     * @param frameworkModel 框架作用域模型
     */
    protected ApplicationModel(FrameworkModel frameworkModel) {
        this(frameworkModel, false);
    }

    /**
     * 使用框架作用域模型、{@code isInternal} 创建 {@code ApplicationModel}。
     *
     * @param frameworkModel 框架作用域模型
     */
    protected ApplicationModel(FrameworkModel frameworkModel, boolean isInternal) {
        super(frameworkModel, ExtensionScope.APPLICATION, isInternal);
        synchronized (instLock) {
            Assert.notNull(frameworkModel, "FrameworkModel can not be null");
            this.frameworkModel = frameworkModel;
            frameworkModel.addApplication(this);
            if (LOGGER.isInfoEnabled()) {
                LOGGER.info(getDesc() + " is created");
            }
            initialize();

            this.internalModule = new ModuleModel(this, true);
            this.serviceRepository = new ServiceRepository(this);

            ExtensionLoader<ApplicationInitListener> extensionLoader =
                    this.getExtensionLoader(ApplicationInitListener.class);
            Set<String> listenerNames = extensionLoader.getSupportedExtensions();
            for (String listenerName : listenerNames) {
                extensionLoader.getExtension(listenerName).init();
            }

            initApplicationExts();

            ExtensionLoader<ScopeModelInitializer> initializerExtensionLoader =
                    this.getExtensionLoader(ScopeModelInitializer.class);
            Set<ScopeModelInitializer> initializers = initializerExtensionLoader.getSupportedExtensionInstances();
            for (ScopeModelInitializer initializer : initializers) {
                initializer.initializeApplicationModel(this);
            }

            Assert.notNull(getApplicationServiceRepository(), "ApplicationServiceRepository can not be null");
            Assert.notNull(getApplicationConfigManager(), "ApplicationConfigManager can not be null");
            Assert.assertTrue(
                    getApplicationConfigManager().isInitialized(), "ApplicationConfigManager can not be initialized");
        }
    }

    // already synchronized in constructor
    /**
     * 相关处理委托给 {@code this.getExtensionLoader}。
     */
    private void initApplicationExts() {
        Set<ApplicationExt> exts = this.getExtensionLoader(ApplicationExt.class).getSupportedExtensionInstances();
        for (ApplicationExt ext : exts) {
            ext.initialize();
        }
    }

    /**
     * 相关处理委托给 {@code frameworkModel.removeApplication}。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModel#onDestroy
     */
    @Override
    protected void onDestroy() {
        synchronized (instLock) {
            // 1. remove from frameworkModel
            frameworkModel.removeApplication(this);

            // 2. pre-destroy, set stopping
            if (deployer != null) {
                // destroy registries and unregister services from registries first to notify consumers to stop
                // consuming this instance.
                deployer.preDestroy();
            }

            // 3. Try to destroy protocols to stop this instance from receiving new requests from connections
            frameworkModel.tryDestroyProtocols();

            // 4. destroy application resources
            for (ModuleModel moduleModel : moduleModels) {
                if (moduleModel != internalModule) {
                    moduleModel.destroy();
                }
            }
            // 5. destroy internal module later
            internalModule.destroy();

            // 6. post-destroy, release registry resources
            if (deployer != null) {
                deployer.postDestroy();
            }

            // 7. destroy other resources (e.g. ZookeeperTransporter )
            notifyDestroy();

            if (environment != null) {
                environment.destroy();
                environment = null;
            }
            if (configManager != null) {
                configManager.destroy();
                configManager = null;
            }
            if (serviceRepository != null) {
                serviceRepository.destroy();
                serviceRepository = null;
            }

            // 8. destroy framework if none application
            frameworkModel.tryDestroy();
        }
    }

    /**
     * 读取框架作用域模型。
     *
     * @return 框架作用域模型
     */
    public FrameworkModel getFrameworkModel() {
        return frameworkModel;
    }

    /**
     * 新建模块。
     */
    public ModuleModel newModule() {
        synchronized (instLock) {
            return new ModuleModel(this);
        }
    }

    /**
     * 相关处理委托给 {@code this.getExtensionLoader}。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModel#modelEnvironment
     */
    @Override
    public Environment modelEnvironment() {
        if (environment == null) {
            environment =
                    (Environment) this.getExtensionLoader(ApplicationExt.class).getExtension(Environment.NAME);
        }
        return environment;
    }

    /**
     * 读取应用配置管理器。相关处理委托给 {@code this.getExtensionLoader}。
     *
     * @return 应用配置管理器
     */
    public ConfigManager getApplicationConfigManager() {
        if (configManager == null) {
            configManager = (ConfigManager)
                    this.getExtensionLoader(ApplicationExt.class).getExtension(ConfigManager.NAME);
        }
        return configManager;
    }

    /**
     * 读取服务仓库。
     *
     * @return 应用服务仓库
     */
    public ServiceRepository getApplicationServiceRepository() {
        return serviceRepository;
    }

    /**
     * 读取应用执行器仓库。结果取自 {@code ExecutorRepository.getInstance(this)}。
     *
     * @return 应用执行器仓库
     */
    public ExecutorRepository getApplicationExecutorRepository() {
        return ExecutorRepository.getInstance(this);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code !getApplicationConfigManager().getApplication().isPresent()}。
     *
     * @return 条件是否成立
     */
    public boolean NotExistApplicationConfig() {
        return !getApplicationConfigManager().getApplication().isPresent();
    }

    /**
     * 读取当前配置。
     * 结果取自 {@code getApplicationConfigManager().getApplicationOrElseThrow()}。
     *
     * @return 当前配置
     */
    public ApplicationConfig getCurrentConfig() {
        return getApplicationConfigManager().getApplicationOrElseThrow();
    }

    /**
     * 读取应用名称。结果取自 {@code getCurrentConfig().getName()}。
     *
     * @return 应用名称
     */
    public String getApplicationName() {
        return getCurrentConfig().getName();
    }

    /**
     * 其中读取应用配置管理器的步骤交给 {@link #getApplicationConfigManager}。
     */
    public String tryGetApplicationName() {
        Optional<ApplicationConfig> appCfgOptional =
                getApplicationConfigManager().getApplication();
        return appCfgOptional.isPresent() ? appCfgOptional.get().getName() : null;
    }

    /**
     * 添加模块。其中检查销毁标志的步骤交给 {@link #checkDestroyed}。
     *
     * @param moduleModel 模块作用域模型
     */
    void addModule(ModuleModel moduleModel, boolean isInternal) {
        synchronized (instLock) {
            if (!this.moduleModels.contains(moduleModel)) {
                checkDestroyed();
                this.moduleModels.add(moduleModel);
                moduleModel.setInternalId(buildInternalId(getInternalId(), moduleIndex.getAndIncrement()));
                if (!isInternal) {
                    pubModuleModels.add(moduleModel);
                }
            }
        }
    }

    /**
     * 移除模块。其中查找默认模块的步骤交给 {@link #findDefaultModule}。
     *
     * @param moduleModel 模块作用域模型
     */
    public void removeModule(ModuleModel moduleModel) {
        synchronized (instLock) {
            this.moduleModels.remove(moduleModel);
            this.pubModuleModels.remove(moduleModel);
            if (moduleModel == defaultModule) {
                defaultModule = findDefaultModule();
            }
        }
    }

    void tryDestroy() {
        synchronized (instLock) {
            if (this.moduleModels.isEmpty()
                    || (this.moduleModels.size() == 1 && this.moduleModels.get(0) == internalModule)) {
                destroy();
            }
        }
    }

    /**
     * 检查销毁标志。{@code isDestroyed()} 成立时抛出 {@code IllegalStateException}。
     */
    private void checkDestroyed() {
        if (isDestroyed()) {
            throw new IllegalStateException("ApplicationModel is destroyed");
        }
    }

    /**
     * 结果取自 {@code Collections.unmodifiableList(moduleModels)}。
     */
    public List<ModuleModel> getModuleModels() {
        return Collections.unmodifiableList(moduleModels);
    }

    /**
     * 结果取自 {@code Collections.unmodifiableList(pubModuleModels)}。
     */
    public List<ModuleModel> getPubModuleModels() {
        return Collections.unmodifiableList(pubModuleModels);
    }

    /**
     * 读取默认模块。其中查找默认模块的步骤交给 {@link #findDefaultModule}。
     *
     * @return 默认模块
     */
    public ModuleModel getDefaultModule() {
        if (defaultModule == null) {
            synchronized (instLock) {
                if (defaultModule == null) {
                    defaultModule = findDefaultModule();
                    if (defaultModule == null) {
                        defaultModule = this.newModule();
                    }
                }
            }
        }
        return defaultModule;
    }

    /**
     * 查找默认模块。
     */
    private ModuleModel findDefaultModule() {
        synchronized (instLock) {
            for (ModuleModel moduleModel : moduleModels) {
                if (moduleModel != internalModule) {
                    return moduleModel;
                }
            }
            return null;
        }
    }

    /**
     * 读取内部模块。
     *
     * @return 内部模块
     */
    public ModuleModel getInternalModule() {
        return internalModule;
    }

    /**
     * 添加类加载器。相关处理委托给 {@code super.addClassLoader}。
     *
     * @param classLoader 类加载器
     * @see org.apache.dubbo.rpc.model.ScopeModel#addClassLoader
     */
    @Override
    public void addClassLoader(ClassLoader classLoader) {
        super.addClassLoader(classLoader);
        if (environment != null) {
            environment.refreshClassLoaders();
        }
    }

    /**
     * 移除类加载器。相关处理委托给 {@code super.removeClassLoader}。
     *
     * @param classLoader 类加载器
     * @see org.apache.dubbo.rpc.model.ScopeModel#removeClassLoader
     */
    @Override
    public void removeClassLoader(ClassLoader classLoader) {
        super.removeClassLoader(classLoader);
        if (environment != null) {
            environment.refreshClassLoaders();
        }
    }

    /**
     * 其中检查是否包含类加载器的步骤交给 {@link #containsClassLoader}。
     *
     * @param classLoader 类加载器
     * @return 条件是否成立
     * @see org.apache.dubbo.rpc.model.ScopeModel#checkIfClassLoaderCanRemoved
     */
    @Override
    protected boolean checkIfClassLoaderCanRemoved(ClassLoader classLoader) {
        return super.checkIfClassLoaderCanRemoved(classLoader) && !containsClassLoader(classLoader);
    }

    /**
     * 检查是否包含类加载器。相关处理委托给 {@code moduleModels.stream}。
     *
     * @param classLoader 类加载器
     * @return 条件是否成立
     */
    protected boolean containsClassLoader(ClassLoader classLoader) {
        return moduleModels.stream()
                .anyMatch(moduleModel -> moduleModel.getClassLoaders().contains(classLoader));
    }

    /**
     * 返回字段 {@code deployer}。
     */
    public ApplicationDeployer getDeployer() {
        return deployer;
    }

    /**
     * 将 {@code deployer} 保存到字段 {@code deployer}。
     */
    public void setDeployer(ApplicationDeployer deployer) {
        this.deployer = deployer;
    }

    /**
     * 结果取自 {@code frameworkModel.acquireDestroyLock()}。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModel#acquireDestroyLock
     */
    @Override
    protected Lock acquireDestroyLock() {
        return frameworkModel.acquireDestroyLock();
    }

    // =============================== Deprecated Methods Start =======================================

    /**
     * 结果取自 {@code defaultModel().getApplicationServiceRepository().allConsumerModels()}。
     *
     * @deprecated use {@link ServiceRepository#allConsumerModels()}
     */
    @Deprecated
    public static Collection<ConsumerModel> allConsumerModels() {
        return defaultModel().getApplicationServiceRepository().allConsumerModels();
    }

    /**
     * 结果取自 {@code defaultModel().getApplicationServiceRepository().allProviderModels()}。
     *
     * @deprecated use {@link ServiceRepository#allProviderModels()}
     */
    @Deprecated
    public static Collection<ProviderModel> allProviderModels() {
        return defaultModel().getApplicationServiceRepository().allProviderModels();
    }

    /**
     * 读取提供者模型。内部调用 {@link #defaultModel}。
     *
     * @deprecated use {@link FrameworkServiceRepository#lookupExportedService(String)}
     * @param serviceKey 服务键
     * @return 提供者模型
     */
    @Deprecated
    public static ProviderModel getProviderModel(String serviceKey) {
        return defaultModel().getDefaultModule().getServiceRepository().lookupExportedService(serviceKey);
    }

    /**
     * 读取消费者模型。内部调用 {@link #defaultModel}。
     *
     * @deprecated ConsumerModel should fetch from context
     * @param serviceKey 服务键
     * @return 消费者模型
     */
    @Deprecated
    public static ConsumerModel getConsumerModel(String serviceKey) {
        return defaultModel().getDefaultModule().getServiceRepository().lookupReferredService(serviceKey);
    }

    /**
     * 读取配置环境。结果取自 {@code defaultModel().modelEnvironment()}。
     *
     * @deprecated Replace to {@link ScopeModel#modelEnvironment()}
     * @return 配置环境
     */
    @Deprecated
    public static Environment getEnvironment() {
        return defaultModel().modelEnvironment();
    }

    /**
     * 读取配置管理器。结果取自 {@code defaultModel().getApplicationConfigManager()}。
     *
     * @deprecated Replace to {@link ApplicationModel#getApplicationConfigManager()}
     * @return 配置管理器
     */
    @Deprecated
    public static ConfigManager getConfigManager() {
        return defaultModel().getApplicationConfigManager();
    }

    /**
     * 读取服务仓库。结果取自 {@code defaultModel().getApplicationServiceRepository()}。
     *
     * @deprecated Replace to {@link ApplicationModel#getApplicationServiceRepository()}
     * @return 服务仓库
     */
    @Deprecated
    public static ServiceRepository getServiceRepository() {
        return defaultModel().getApplicationServiceRepository();
    }

    /**
     * 读取执行器仓库。结果取自 {@code defaultModel().getApplicationExecutorRepository()}。
     *
     * @deprecated Replace to {@link ApplicationModel#getApplicationExecutorRepository()}
     * @return 执行器仓库
     */
    @Deprecated
    public static ExecutorRepository getExecutorRepository() {
        return defaultModel().getApplicationExecutorRepository();
    }

    /**
     * 读取应用配置。结果取自 {@code defaultModel().getCurrentConfig()}。
     *
     * @deprecated Replace to {@link ApplicationModel#getCurrentConfig()}
     * @return 应用配置
     */
    @Deprecated
    public static ApplicationConfig getApplicationConfig() {
        return defaultModel().getCurrentConfig();
    }

    /**
     * 读取名称。结果取自 {@code defaultModel().getCurrentConfig().getName()}。
     *
     * @deprecated Replace to {@link ApplicationModel#getApplicationName()}
     * @return 名称
     */
    @Deprecated
    public static String getName() {
        return defaultModel().getCurrentConfig().getName();
    }

    /**
     * 读取应用。结果取自 {@code getName()}。
     *
     * @deprecated Replace to {@link ApplicationModel#getApplicationName()}
     * @return 应用
     */
    @Deprecated
    public static String getApplication() {
        return getName();
    }

    // only for unit test
    /**
     * 相关处理委托给 {@code FrameworkModel.defaultModel}。
     */
    @Deprecated
    public static void reset() {
        if (FrameworkModel.defaultModel().getDefaultAppModel() != null) {
            FrameworkModel.defaultModel().getDefaultAppModel().destroy();
        }
    }

    /**
     * 设置配置环境。
     *
     * @deprecated only for ut
     * @param environment 配置环境
     */
    @Deprecated
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    /**
     * 设置配置管理器。
     *
     * @deprecated only for ut
     * @param configManager 配置管理器
     */
    @Deprecated
    public void setConfigManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    /**
     * 设置服务仓库。
     *
     * @deprecated only for ut
     * @param serviceRepository 服务仓库
     */
    @Deprecated
    public void setServiceRepository(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    // =============================== Deprecated Methods End =======================================
}
