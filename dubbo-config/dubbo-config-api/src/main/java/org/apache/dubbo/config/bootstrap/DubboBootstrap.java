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
package org.apache.dubbo.config.bootstrap;

import org.apache.dubbo.common.config.Environment;
import org.apache.dubbo.common.config.ReferenceCache;
import org.apache.dubbo.common.deploy.ApplicationDeployer;
import org.apache.dubbo.common.deploy.DeployListenerAdapter;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.manager.ExecutorRepository;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ConfigCenterConfig;
import org.apache.dubbo.config.ConsumerConfig;
import org.apache.dubbo.config.MetadataReportConfig;
import org.apache.dubbo.config.MetricsConfig;
import org.apache.dubbo.config.ModuleConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.ProtocolConfig;
import org.apache.dubbo.config.ProviderConfig;
import org.apache.dubbo.config.ReferenceConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.ServiceConfig;
import org.apache.dubbo.config.SslConfig;
import org.apache.dubbo.config.TracingConfig;
import org.apache.dubbo.config.bootstrap.builders.ApplicationBuilder;
import org.apache.dubbo.config.bootstrap.builders.ConfigCenterBuilder;
import org.apache.dubbo.config.bootstrap.builders.ConsumerBuilder;
import org.apache.dubbo.config.bootstrap.builders.MetadataReportBuilder;
import org.apache.dubbo.config.bootstrap.builders.ProtocolBuilder;
import org.apache.dubbo.config.bootstrap.builders.ProviderBuilder;
import org.apache.dubbo.config.bootstrap.builders.ReferenceBuilder;
import org.apache.dubbo.config.bootstrap.builders.RegistryBuilder;
import org.apache.dubbo.config.bootstrap.builders.ServiceBuilder;
import org.apache.dubbo.config.context.ConfigManager;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;

import static java.util.Collections.singletonList;

/**
 * Java API 的启动门面。它收集应用、注册中心、服务及引用配置，并使用作用域模型中的部署器驱动生命周期。
 * Spring 模式还有自己的事件入口 <a href="https://github.com/shinnlove/dubbo/blob/3f7cd67fce4352e3e1c612b5f5f1e8e906adf0cc/dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/context/DubboDeployApplicationListener.java#L52">DubboDeployApplicationListener</a>。
 *
 * See {@link ApplicationModel} and {@link ExtensionLoader} for why this class is designed to be singleton.
 * <p>
 * The bootstrap class of Dubbo
 * <p>
 * Get singleton instance by calling static method {@link #getInstance()}.
 * Designed as singleton because some classes inside Dubbo, such as ExtensionLoader, are designed only for one instance per process.
 *
 * @since 2.7.5
 */
public final class DubboBootstrap {

    private static final String NAME = DubboBootstrap.class.getSimpleName();

    /** 记录 DubboBootstrap 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(DubboBootstrap.class);

    /** 实例映射表的索引，映射类型为 {@code ConcurrentMap<ApplicationModel, DubboBootstrap>}。 */
    private static final ConcurrentMap<ApplicationModel, DubboBootstrap> instanceMap = new ConcurrentHashMap<>();

    /** 实例。保存 {@code getInstance} 返回的值。 */
    private static volatile DubboBootstrap instance;

    /** 由 {@link #await} 查询的{@code AtomicBoolean}。 */
    private final AtomicBoolean awaited = new AtomicBoolean(false);

    /** 由 {@link #setTakeoverMode} 更新，{@link #getTakeoverMode} 读取。 */
    private volatile BootstrapTakeoverMode takeoverMode = BootstrapTakeoverMode.AUTO;

    /** 锁。 */
    private final Lock lock = new ReentrantLock();

    private final Condition condition = lock.newCondition();

    /** 执行器仓库。 */
    private final ExecutorRepository executorRepository;

    /** 配置环境。 */
    private final Environment environment;

    /** 应用作用域模型。保存 {@link #getApplicationModel} 返回的值。 */
    private final ApplicationModel applicationModel;

    /** 配置管理器。保存 {@link #getConfigManager} 返回的值。 */
    private final ConfigManager configManager;

    /** 在 构造函数 中通过 {@code addDeployListener} 访问的 {@code ApplicationDeployer}。 */
    private final ApplicationDeployer applicationDeployer;

    /**
     * 读取实例。相关处理委托给 {@code DubboBootstrap.getInstance}。
     *
     * See {@link ApplicationModel} and {@link ExtensionLoader} for why DubboBootstrap is designed to be singleton.
     *
     * @return 实例
     */
    public static DubboBootstrap getInstance() {
        if (instance == null) {
            synchronized (DubboBootstrap.class) {
                if (instance == null) {
                    instance = DubboBootstrap.getInstance(ApplicationModel.defaultModel());
                }
            }
        }
        return instance;
    }

    /**
     * 读取实例。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param applicationModel 应用作用域模型
     * @return 实例
     */
    public static DubboBootstrap getInstance(ApplicationModel applicationModel) {
        return ConcurrentHashMapUtils.computeIfAbsent(
                instanceMap, applicationModel, _k -> new DubboBootstrap(applicationModel));
    }

    /**
     * 新建实例。
     * 结果取自 {@code getInstance(FrameworkModel.defaultModel().newApplication())}。
     */
    public static DubboBootstrap newInstance() {
        return getInstance(FrameworkModel.defaultModel().newApplication());
    }

    /**
     * 新建实例。结果取自 {@code getInstance(frameworkModel.newApplication())}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public static DubboBootstrap newInstance(FrameworkModel frameworkModel) {
        return getInstance(frameworkModel.newApplication());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code reset(true)}。
     *
     * Try reset dubbo status for new instance.
     *
     * @deprecated For testing purposes only
     */
    @Deprecated
    public static void reset() {
        reset(true);
    }

    /**
     * 执行期间释放 {@code instance}。
     *
     * Try reset dubbo status for new instance.
     *
     * @deprecated For testing purposes only
     */
    @Deprecated
    public static void reset(boolean destroy) {
        if (destroy) {
            if (instance != null) {
                instance.destroy();
                instance = null;
            }
            FrameworkModel.destroyAll();
        } else {
            instance = null;
        }

        ApplicationModel.reset();
    }

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    private DubboBootstrap(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        configManager = applicationModel.getApplicationConfigManager();
        environment = applicationModel.modelEnvironment();

        executorRepository = ExecutorRepository.getInstance(applicationModel);
        applicationDeployer = applicationModel.getDeployer();
        // listen deploy events
        applicationDeployer.addDeployListener(new DeployListenerAdapter<ApplicationModel>() {
            @Override
            public void onStarted(ApplicationModel scopeModel) {
                notifyStarted(applicationModel);
            }

            @Override
            public void onStopped(ApplicationModel scopeModel) {
                notifyStopped(applicationModel);
            }

            @Override
            public void onFailure(ApplicationModel scopeModel, Throwable cause) {
                notifyStopped(applicationModel);
            }
        });
        // register DubboBootstrap bean
        applicationModel.getBeanFactory().registerBean(this);
    }

    /**
     * 通知已启动。相关处理委托给 {@code applicationModel.getExtensionLoader}。
     *
     * @param applicationModel 应用作用域模型
     */
    private void notifyStarted(ApplicationModel applicationModel) {
        ExtensionLoader<DubboBootstrapStartStopListener> exts =
                applicationModel.getExtensionLoader(DubboBootstrapStartStopListener.class);
        exts.getSupportedExtensionInstances().forEach(ext -> ext.onStart(DubboBootstrap.this));
    }

    /**
     * 通知已停止。内部调用 {@link #executeMutually}。
     *
     * @param applicationModel 应用作用域模型
     */
    private void notifyStopped(ApplicationModel applicationModel) {
        ExtensionLoader<DubboBootstrapStartStopListener> exts =
                applicationModel.getExtensionLoader(DubboBootstrapStartStopListener.class);
        exts.getSupportedExtensionInstances().forEach(ext -> ext.onStop(DubboBootstrap.this));
        executeMutually(() -> {
            awaited.set(true);
            condition.signalAll();
        });
        instanceMap.remove(applicationModel);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code applicationDeployer.initialize()}。
     *
     * Initialize
     */
    public void initialize() {
        applicationDeployer.initialize();
    }

    /**
     * 执行期间启动 {@code this}。
     *
     * Start dubbo application and wait for finish
     */
    public DubboBootstrap start() {
        this.start(true);
        return this;
    }

    /**
     * 执行期间启动 {@code applicationDeployer}。
     *
     * Start dubbo application
     *
     * @param wait If true, wait for startup to complete, or else no waiting.
     * @return
     */
    public DubboBootstrap start(boolean wait) {
        Future future = applicationDeployer.start();
        if (wait) {
            try {
                future.get();
            } catch (Exception e) {
                throw new IllegalStateException("await dubbo application start finish failure", e);
            }
        }
        return this;
    }

    /**
     * 结果取自 {@code applicationDeployer.start()}。
     *
     * Start dubbo application but no wait for finish.
     *
     * @return the future object
     */
    public Future asyncStart() {
        return applicationDeployer.start();
    }

    /**
     * 内部调用 {@link #destroy}。
     *
     * Stop dubbo application
     *
     * @return
     * @throws IllegalStateException
     */
    public DubboBootstrap stop() throws IllegalStateException {
        destroy();
        return this;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code applicationModel.destroy()}。
     */
    public void destroy() {
        applicationModel.destroy();
    }

    /**
     * 判断初始化条件是否成立。判定条件为 {@code applicationDeployer.isInitialized()}。
     *
     * @return 条件是否成立
     */
    public boolean isInitialized() {
        return applicationDeployer.isInitialized();
    }

    /**
     * 检查当前状态。判定条件为 {@code applicationDeployer.isPending()}。
     *
     * @return 条件是否成立
     */
    public boolean isPending() {
        return applicationDeployer.isPending();
    }

    /**
     * 检查当前状态。判定条件为 {@code applicationDeployer.isRunning()}。
     *
     * @return true if the dubbo application is starting or has been started.
     */
    public boolean isRunning() {
        return applicationDeployer.isRunning();
    }

    /**
     * 检查当前状态。判定条件为 {@code applicationDeployer.isStarting()}。
     *
     * @return true if the dubbo application is starting.
     * @see #isStarted()
     */
    public boolean isStarting() {
        return applicationDeployer.isStarting();
    }

    /**
     * 判断已启动条件是否成立。判定条件为 {@code applicationDeployer.isStarted()}。
     *
     * @return true if the dubbo application has been started.
     * @see #start()
     * @see #isStarting()
     */
    public boolean isStarted() {
        return applicationDeployer.isStarted();
    }

    /**
     * 检查当前状态。判定条件为 {@code applicationDeployer.isCompletion()}。
     *
     * @return 条件是否成立
     */
    public boolean isCompletion() {
        return applicationDeployer.isCompletion();
    }

    /**
     * 检查当前状态。判定条件为 {@code applicationDeployer.isStopping()}。
     *
     * @return true if the dubbo application is stopping.
     * @see #isStopped()
     */
    public boolean isStopping() {
        return applicationDeployer.isStopping();
    }

    /**
     * 判断已停止条件是否成立。判定条件为 {@code applicationDeployer.isStopped()}。
     *
     * @return true if the dubbo application is stopping.
     * @see #isStopped()
     */
    public boolean isStopped() {
        return applicationDeployer.isStopped();
    }

    /**
     * 其中判断已停止条件是否成立的步骤交给 {@link #isStopped}。
     *
     * Block current thread to be await.
     *
     * @return {@link DubboBootstrap}
     */
    public DubboBootstrap await() {
        // if has been waited, no need to wait again, return immediately
        if (!awaited.get()) {
            if (!isStopped()) {
                executeMutually(() -> {
                    while (!awaited.get()) {
                        if (logger.isInfoEnabled()) {
                            logger.info(NAME + " awaiting ...");
                        }
                        try {
                            condition.await();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                });
            }
        }
        return this;
    }

    /**
     * 读取缓存。结果取自 {@code applicationDeployer.getReferenceCache()}。
     *
     * @return 缓存
     */
    public ReferenceCache getCache() {
        return applicationDeployer.getReferenceCache();
    }

    /**
     * 相关处理委托给 {@code lock.lock}。
     */
    private void executeMutually(Runnable runnable) {
        try {
            lock.lock();
            runnable.run();
        } finally {
            lock.unlock();
        }
    }

    /**
     * 读取应用。结果取自 {@code configManager.getApplicationOrElseThrow()}。
     *
     * @return 应用
     */
    public ApplicationConfig getApplication() {
        return configManager.getApplicationOrElseThrow();
    }

    /**
     * 将 {@code takeoverMode} 保存到字段 {@code takeoverMode}。
     */
    public void setTakeoverMode(BootstrapTakeoverMode takeoverMode) {
        // TODO this.started.set(false);
        this.takeoverMode = takeoverMode;
    }

    /**
     * 返回字段 {@code takeoverMode}。
     */
    public BootstrapTakeoverMode getTakeoverMode() {
        return takeoverMode;
    }

    /**
     * 读取应用作用域模型。
     *
     * @return 应用作用域模型
     */
    public ApplicationModel getApplicationModel() {
        return applicationModel;
    }

    /**
     * 读取配置管理器。
     *
     * @return 配置管理器
     */
    public ConfigManager getConfigManager() {
        return configManager;
    }

    // MetadataReportConfig correlative methods

    /**
     * 结果取自 {@code metadataReport(null, consumerBuilder)}。
     *
     * @param consumerBuilder 消费者构建器
     */
    public DubboBootstrap metadataReport(Consumer<MetadataReportBuilder> consumerBuilder) {
        return metadataReport(null, consumerBuilder);
    }

    /**
     * 内部调用 {@link #createMetadataReportBuilder}。
     *
     * @param id 标识
     * @param consumerBuilder 消费者构建器
     */
    public DubboBootstrap metadataReport(String id, Consumer<MetadataReportBuilder> consumerBuilder) {
        MetadataReportBuilder metadataReportBuilder = createMetadataReportBuilder(id);
        consumerBuilder.accept(metadataReportBuilder);
        return this;
    }

    /**
     * 相关处理委托给 {@code configManager.addMetadataReport}。
     */
    public DubboBootstrap metadataReport(MetadataReportConfig metadataReportConfig) {
        configManager.addMetadataReport(metadataReportConfig);
        return this;
    }

    /**
     * {@code CollectionUtils.isEmpty(metadataReportConfigs)} 成立时返回 {@code this}。
     * 相关处理委托给 {@code configManager.addMetadataReports}。
     */
    public DubboBootstrap metadataReports(List<MetadataReportConfig> metadataReportConfigs) {
        if (CollectionUtils.isEmpty(metadataReportConfigs)) {
            return this;
        }

        configManager.addMetadataReports(metadataReportConfigs);
        return this;
    }

    // {@link ApplicationConfig} correlative methods

    /**
     * Set the name of application
     *
     * @param name the name of application
     * @return current {@link DubboBootstrap} instance
     */
    public DubboBootstrap application(String name) {
        return application(name, builder -> {
            // DO NOTHING
        });
    }

    /**
     * 其中创建应用构建器的步骤交给 {@link #createApplicationBuilder}。
     *
     * Set the name of application and it's future build
     *
     * @param name            the name of application
     * @param consumerBuilder {@link ApplicationBuilder}
     * @return current {@link DubboBootstrap} instance
     */
    public DubboBootstrap application(String name, Consumer<ApplicationBuilder> consumerBuilder) {
        ApplicationBuilder builder = createApplicationBuilder(name);
        consumerBuilder.accept(builder);
        return application(builder.build());
    }

    /**
     * 相关处理委托给 {@code applicationConfig.setScopeModel}。
     *
     * Set the {@link ApplicationConfig}
     *
     * @param applicationConfig the {@link ApplicationConfig}
     * @return current {@link DubboBootstrap} instance
     */
    public DubboBootstrap application(ApplicationConfig applicationConfig) {
        applicationConfig.setScopeModel(applicationModel);
        configManager.setApplication(applicationConfig);
        return this;
    }

    // {@link RegistryConfig} correlative methods

    /**
     * 结果取自 {@code registry(null, consumerBuilder)}。
     *
     * Add an instance of {@link RegistryConfig}
     *
     * @param consumerBuilder the {@link Consumer} of {@link RegistryBuilder}
     * @return current {@link DubboBootstrap} instance
     */
    public DubboBootstrap registry(Consumer<RegistryBuilder> consumerBuilder) {
        return registry(null, consumerBuilder);
    }

    /**
     * 其中创建注册中心构建器的步骤交给 {@link #createRegistryBuilder}。
     *
     * Add an instance of {@link RegistryConfig} with the specified ID
     *
     * @param id              the {@link RegistryConfig#getId() id}  of {@link RegistryConfig}
     * @param consumerBuilder the {@link Consumer} of {@link RegistryBuilder}
     * @return current {@link DubboBootstrap} instance
     */
    public DubboBootstrap registry(String id, Consumer<RegistryBuilder> consumerBuilder) {
        RegistryBuilder builder = createRegistryBuilder(id);
        consumerBuilder.accept(builder);
        return registry(builder.build());
    }

    /**
     * 相关处理委托给 {@code registryConfig.setScopeModel}。
     *
     * Add an instance of {@link RegistryConfig}
     *
     * @param registryConfig an instance of {@link RegistryConfig}
     * @return current {@link DubboBootstrap} instance
     */
    public DubboBootstrap registry(RegistryConfig registryConfig) {
        registryConfig.setScopeModel(applicationModel);
        configManager.addRegistry(registryConfig);
        return this;
    }

    /**
     * {@code CollectionUtils.isEmpty(registryConfigs)} 成立时返回 {@code this}。
     * 相关处理委托给 {@code registryConfigs.forEach}。
     *
     * Add an instance of {@link RegistryConfig}
     *
     * @param registryConfigs the multiple instances of {@link RegistryConfig}
     * @return current {@link DubboBootstrap} instance
     */
    public DubboBootstrap registries(List<RegistryConfig> registryConfigs) {
        if (CollectionUtils.isEmpty(registryConfigs)) {
            return this;
        }
        registryConfigs.forEach(this::registry);
        return this;
    }

    // {@link ProtocolConfig} correlative methods
    /**
     * 结果取自 {@code protocol(null, consumerBuilder)}。
     *
     * @param consumerBuilder 消费者构建器
     */
    public DubboBootstrap protocol(Consumer<ProtocolBuilder> consumerBuilder) {
        return protocol(null, consumerBuilder);
    }

    /**
     * 其中创建协议构建器的步骤交给 {@link #createProtocolBuilder}。
     *
     * @param id 标识
     * @param consumerBuilder 消费者构建器
     */
    public DubboBootstrap protocol(String id, Consumer<ProtocolBuilder> consumerBuilder) {
        ProtocolBuilder builder = createProtocolBuilder(id);
        consumerBuilder.accept(builder);
        return protocol(builder.build());
    }

    /**
     * 结果取自 {@code protocols(singletonList(protocolConfig))}。
     *
     * @param protocolConfig 协议配置
     */
    public DubboBootstrap protocol(ProtocolConfig protocolConfig) {
        return protocols(singletonList(protocolConfig));
    }

    /**
     * {@code CollectionUtils.isEmpty(protocolConfigs)} 成立时返回 {@code this}。
     * 相关处理委托给 {@code protocolConfig.setScopeModel}。
     *
     * @param protocolConfigs 协议配置集合
     */
    public DubboBootstrap protocols(List<ProtocolConfig> protocolConfigs) {
        if (CollectionUtils.isEmpty(protocolConfigs)) {
            return this;
        }
        for (ProtocolConfig protocolConfig : protocolConfigs) {
            protocolConfig.setScopeModel(applicationModel);
            configManager.addProtocol(protocolConfig);
        }
        return this;
    }

    // {@link ServiceConfig} correlative methods
    /**
     * 结果取自 {@code service(null, consumerBuilder)}。
     *
     * @param <S> 此方法使用的类型参数
     * @param consumerBuilder 消费者构建器
     */
    public <S> DubboBootstrap service(Consumer<ServiceBuilder<S>> consumerBuilder) {
        return service(null, consumerBuilder);
    }

    /**
     * 结果取自 {@code service(createServiceConfig(id, consumerBuilder))}。
     *
     * @param <S> 此方法使用的类型参数
     * @param id 标识
     * @param consumerBuilder 消费者构建器
     */
    public <S> DubboBootstrap service(String id, Consumer<ServiceBuilder<S>> consumerBuilder) {
        return service(createServiceConfig(id, consumerBuilder));
    }

    /**
     * 创建服务发布配置。其中创建服务构建器的步骤交给 {@link #createServiceBuilder}。
     *
     * @param <S> 此方法使用的类型参数
     * @param id 标识
     * @param consumerBuilder 消费者构建器
     */
    private <S> ServiceConfig createServiceConfig(String id, Consumer<ServiceBuilder<S>> consumerBuilder) {
        ServiceBuilder builder = createServiceBuilder(id);
        consumerBuilder.accept(builder);
        return builder.build();
    }

    /**
     * {@code CollectionUtils.isEmpty(serviceConfigs)} 成立时返回 {@code this}。
     * 内部调用 {@code service}。
     *
     * @param serviceConfigs 服务配置集合
     */
    public DubboBootstrap services(List<ServiceConfig> serviceConfigs) {
        if (CollectionUtils.isEmpty(serviceConfigs)) {
            return this;
        }
        for (ServiceConfig serviceConfig : serviceConfigs) {
            this.service(serviceConfig);
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code this.service}。
     *
     * @param serviceConfig 服务发布配置
     */
    public DubboBootstrap service(ServiceConfig<?> serviceConfig) {
        this.service(serviceConfig, applicationModel.getDefaultModule());
        return this;
    }

    /**
     * 相关处理委托给 {@code serviceConfig.setScopeModel}。
     *
     * @param serviceConfig 服务发布配置
     * @param moduleModel 模块作用域模型
     */
    public DubboBootstrap service(ServiceConfig<?> serviceConfig, ModuleModel moduleModel) {
        serviceConfig.setScopeModel(moduleModel);
        moduleModel.getConfigManager().addService(serviceConfig);
        return this;
    }

    // {@link Reference} correlative methods
    /**
     * 结果取自 {@code reference(null, consumerBuilder)}。
     *
     * @param <S> 此方法使用的类型参数
     * @param consumerBuilder 消费者构建器
     */
    public <S> DubboBootstrap reference(Consumer<ReferenceBuilder<S>> consumerBuilder) {
        return reference(null, consumerBuilder);
    }

    /**
     * 结果取自 {@code reference(createReferenceConfig(id, consumerBuilder))}。
     *
     * @param <S> 此方法使用的类型参数
     * @param id 标识
     * @param consumerBuilder 消费者构建器
     */
    public <S> DubboBootstrap reference(String id, Consumer<ReferenceBuilder<S>> consumerBuilder) {
        return reference(createReferenceConfig(id, consumerBuilder));
    }

    /**
     * 创建消费者引用配置。其中创建服务引用构建器的步骤交给 {@link #createReferenceBuilder}。
     *
     * @param <S> 此方法使用的类型参数
     * @param id 标识
     * @param consumerBuilder 消费者构建器
     */
    private <S> ReferenceConfig createReferenceConfig(String id, Consumer<ReferenceBuilder<S>> consumerBuilder) {
        ReferenceBuilder builder = createReferenceBuilder(id);
        consumerBuilder.accept(builder);
        return builder.build();
    }

    /**
     * {@code CollectionUtils.isEmpty(referenceConfigs)} 成立时返回 {@code this}。
     * 内部调用 {@code reference}。
     *
     * @param referenceConfigs 服务引用配置集合
     */
    public DubboBootstrap references(List<ReferenceConfig> referenceConfigs) {
        if (CollectionUtils.isEmpty(referenceConfigs)) {
            return this;
        }
        for (ReferenceConfig referenceConfig : referenceConfigs) {
            this.reference(referenceConfig);
        }
        return this;
    }

    /**
     * 结果取自 {@code reference(referenceConfig, applicationModel.getDefaultModule())}。
     *
     * @param referenceConfig 消费者引用配置
     */
    public DubboBootstrap reference(ReferenceConfig<?> referenceConfig) {
        return reference(referenceConfig, applicationModel.getDefaultModule());
    }

    /**
     * 相关处理委托给 {@code referenceConfig.setScopeModel}。
     *
     * @param referenceConfig 消费者引用配置
     * @param moduleModel 模块作用域模型
     */
    public DubboBootstrap reference(ReferenceConfig<?> referenceConfig, ModuleModel moduleModel) {
        referenceConfig.setScopeModel(moduleModel);
        moduleModel.getConfigManager().addReference(referenceConfig);
        return this;
    }

    // {@link ProviderConfig} correlative methods
    /**
     * 返回路径中使用 {@code this} 作为结果。
     *
     * @param builderConsumer 构建器消费者
     */
    public DubboBootstrap provider(Consumer<ProviderBuilder> builderConsumer) {
        provider(null, builderConsumer);
        return this;
    }

    /**
     * 其中创建提供者配置的步骤交给 {@link #createProviderConfig}。
     *
     * @param id 标识
     * @param builderConsumer 构建器消费者
     */
    public DubboBootstrap provider(String id, Consumer<ProviderBuilder> builderConsumer) {
        this.provider(createProviderConfig(id, builderConsumer));
        return this;
    }

    /**
     * 创建提供者配置。其中创建提供者构建器的步骤交给 {@link #createProviderBuilder}。
     *
     * @param id 标识
     * @param builderConsumer 构建器消费者
     */
    private ProviderConfig createProviderConfig(String id, Consumer<ProviderBuilder> builderConsumer) {
        ProviderBuilder builder = createProviderBuilder(id);
        builderConsumer.accept(builder);
        return builder.build();
    }

    /**
     * 结果取自 {@code this.provider(providerConfig, applicationModel.getDefaultModule())}。
     *
     * @param providerConfig 提供者配置
     */
    public DubboBootstrap provider(ProviderConfig providerConfig) {
        return this.provider(providerConfig, applicationModel.getDefaultModule());
    }

    /**
     * 内部调用 {@code provider}。
     *
     * @param providerConfigs 提供者配置集合
     */
    public DubboBootstrap providers(List<ProviderConfig> providerConfigs) {
        for (ProviderConfig providerConfig : providerConfigs) {
            this.provider(providerConfig, applicationModel.getDefaultModule());
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code providerConfig.setScopeModel}。
     *
     * @param providerConfig 提供者配置
     * @param moduleModel 模块作用域模型
     */
    public DubboBootstrap provider(ProviderConfig providerConfig, ModuleModel moduleModel) {
        providerConfig.setScopeModel(moduleModel);
        moduleModel.getConfigManager().addProvider(providerConfig);
        return this;
    }

    // {@link ConsumerConfig} correlative methods
    /**
     * 结果取自 {@code consumer(null, builderConsumer)}。
     *
     * @param builderConsumer 构建器消费者
     */
    public DubboBootstrap consumer(Consumer<ConsumerBuilder> builderConsumer) {
        return consumer(null, builderConsumer);
    }

    /**
     * 结果取自 {@code consumer(createConsumerConfig(id, builderConsumer))}。
     *
     * @param id 标识
     * @param builderConsumer 构建器消费者
     */
    public DubboBootstrap consumer(String id, Consumer<ConsumerBuilder> builderConsumer) {
        return consumer(createConsumerConfig(id, builderConsumer));
    }

    /**
     * 创建消费者配置。其中创建消费者构建器的步骤交给 {@link #createConsumerBuilder}。
     *
     * @param id 标识
     * @param builderConsumer 构建器消费者
     */
    private ConsumerConfig createConsumerConfig(String id, Consumer<ConsumerBuilder> builderConsumer) {
        ConsumerBuilder builder = createConsumerBuilder(id);
        builderConsumer.accept(builder);
        return builder.build();
    }

    /**
     * 结果取自 {@code this.consumer(consumerConfig, applicationModel.getDefaultModule())}。
     *
     * @param consumerConfig 消费者配置
     */
    public DubboBootstrap consumer(ConsumerConfig consumerConfig) {
        return this.consumer(consumerConfig, applicationModel.getDefaultModule());
    }

    /**
     * 内部调用 {@code consumer}。
     *
     * @param consumerConfigs 消费者配置集合
     */
    public DubboBootstrap consumers(List<ConsumerConfig> consumerConfigs) {
        for (ConsumerConfig consumerConfig : consumerConfigs) {
            this.consumer(consumerConfig, applicationModel.getDefaultModule());
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code consumerConfig.setScopeModel}。
     *
     * @param consumerConfig 消费者配置
     * @param moduleModel 模块作用域模型
     */
    public DubboBootstrap consumer(ConsumerConfig consumerConfig, ModuleModel moduleModel) {
        consumerConfig.setScopeModel(moduleModel);
        moduleModel.getConfigManager().addConsumer(consumerConfig);
        return this;
    }

    /**
     * 相关处理委托给 {@code this.module}。
     *
     * @param moduleConfig 模块配置
     */
    public DubboBootstrap module(ModuleConfig moduleConfig) {
        this.module(moduleConfig, applicationModel.getDefaultModule());
        return this;
    }

    /**
     * 相关处理委托给 {@code moduleConfig.setScopeModel}。
     *
     * @param moduleConfig 模块配置
     * @param moduleModel 模块作用域模型
     */
    public DubboBootstrap module(ModuleConfig moduleConfig, ModuleModel moduleModel) {
        moduleConfig.setScopeModel(moduleModel);
        moduleModel.getConfigManager().setModule(moduleConfig);
        return this;
    }
    // module configs end

    // {@link ConfigCenterConfig} correlative methods
    /**
     * 结果取自 {@code configCenter(null, consumerBuilder)}。
     *
     * @param consumerBuilder 消费者构建器
     */
    public DubboBootstrap configCenter(Consumer<ConfigCenterBuilder> consumerBuilder) {
        return configCenter(null, consumerBuilder);
    }

    /**
     * 内部调用 {@link #createConfigCenterBuilder}。
     *
     * @param id 标识
     * @param consumerBuilder 消费者构建器
     */
    public DubboBootstrap configCenter(String id, Consumer<ConfigCenterBuilder> consumerBuilder) {
        ConfigCenterBuilder configCenterBuilder = createConfigCenterBuilder(id);
        consumerBuilder.accept(configCenterBuilder);
        return this;
    }

    /**
     * 相关处理委托给 {@code configCenterConfig.setScopeModel}。
     */
    public DubboBootstrap configCenter(ConfigCenterConfig configCenterConfig) {
        configCenterConfig.setScopeModel(applicationModel);
        configManager.addConfigCenter(configCenterConfig);
        return this;
    }

    /**
     * {@code CollectionUtils.isEmpty(configCenterConfigs)} 成立时返回 {@code this}。
     * 内部调用 {@code configCenter}。
     */
    public DubboBootstrap configCenters(List<ConfigCenterConfig> configCenterConfigs) {
        if (CollectionUtils.isEmpty(configCenterConfigs)) {
            return this;
        }
        for (ConfigCenterConfig configCenterConfig : configCenterConfigs) {
            this.configCenter(configCenterConfig);
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code monitor.setScopeModel}。
     *
     * @param monitor 监控器
     */
    public DubboBootstrap monitor(MonitorConfig monitor) {
        monitor.setScopeModel(applicationModel);
        configManager.setMonitor(monitor);
        return this;
    }

    /**
     * 相关处理委托给 {@code metrics.setScopeModel}。
     *
     * @param metrics 指标
     */
    public DubboBootstrap metrics(MetricsConfig metrics) {
        metrics.setScopeModel(applicationModel);
        configManager.setMetrics(metrics);
        return this;
    }

    /**
     * 相关处理委托给 {@code tracing.setScopeModel}。
     */
    public DubboBootstrap tracing(TracingConfig tracing) {
        tracing.setScopeModel(applicationModel);
        configManager.setTracing(tracing);
        return this;
    }

    /**
     * 相关处理委托给 {@code sslConfig.setScopeModel}。
     *
     * @param sslConfig SSL配置
     */
    public DubboBootstrap ssl(SslConfig sslConfig) {
        sslConfig.setScopeModel(applicationModel);
        configManager.setSsl(sslConfig);
        return this;
    }

    /* serve for builder apis, begin */

    /**
     * 创建应用构建器。
     *
     * @param name 名称
     */
    private ApplicationBuilder createApplicationBuilder(String name) {
        return new ApplicationBuilder().name(name);
    }

    /**
     * 创建注册中心构建器。
     *
     * @param id 标识
     */
    private RegistryBuilder createRegistryBuilder(String id) {
        return new RegistryBuilder().id(id);
    }

    /**
     * 返回路径中使用 {@code new MetadataReportBuilder().id(id)} 作为结果。
     *
     * @param id 标识
     */
    private MetadataReportBuilder createMetadataReportBuilder(String id) {
        return new MetadataReportBuilder().id(id);
    }

    /**
     * 返回路径中使用 {@code new ConfigCenterBuilder().id(id)} 作为结果。
     *
     * @param id 标识
     */
    private ConfigCenterBuilder createConfigCenterBuilder(String id) {
        return new ConfigCenterBuilder().id(id);
    }

    /**
     * 创建协议构建器。
     *
     * @param id 标识
     */
    private ProtocolBuilder createProtocolBuilder(String id) {
        return new ProtocolBuilder().id(id);
    }

    /**
     * 创建服务构建器。
     *
     * @param id 标识
     */
    private ServiceBuilder createServiceBuilder(String id) {
        return new ServiceBuilder().id(id);
    }

    /**
     * 创建服务引用构建器。
     *
     * @param id 标识
     */
    private ReferenceBuilder createReferenceBuilder(String id) {
        return new ReferenceBuilder().id(id);
    }

    /**
     * 创建提供者构建器。
     *
     * @param id 标识
     */
    private ProviderBuilder createProviderBuilder(String id) {
        return new ProviderBuilder().id(id);
    }

    /**
     * 创建消费者构建器。
     *
     * @param id 标识
     */
    private ConsumerBuilder createConsumerBuilder(String id) {
        return new ConsumerBuilder().id(id);
    }
    /* serve for builder apis, end */

    /**
     * 新建并返回 {@code Module}。
     */
    public Module newModule() {
        return new Module(applicationModel.newModule());
    }

    /**
     * 新建模块。相关处理委托给 {@code moduleConfig.setScopeModel}。
     *
     * @param moduleConfig 模块配置
     */
    public Module newModule(ModuleConfig moduleConfig) {
        ModuleModel moduleModel = applicationModel.newModule();
        moduleConfig.setScopeModel(moduleModel);
        moduleModel.getConfigManager().setModule(moduleConfig);
        return new Module(moduleModel);
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     */
    public DubboBootstrap endModule() {
        return this;
    }

    /**
     * 保存Dubbo 启动配置所需的模块作用域模型、启动。
     */
    public class Module {
        /** 模块作用域模型。保存 {@link #getModuleModel} 返回的值。 */
        private ModuleModel moduleModel;

        /** 启动。 */
        private DubboBootstrap bootstrap;

        /**
         * 构造时保存模块作用域模型。
         *
         * @param moduleModel 模块作用域模型
         */
        public Module(ModuleModel moduleModel) {
            this.moduleModel = moduleModel;
            this.bootstrap = DubboBootstrap.this;
        }

        /**
         * 结果取自 {@code this.bootstrap.endModule()}。
         */
        public DubboBootstrap endModule() {
            return this.bootstrap.endModule();
        }

        /**
         * 读取模块作用域模型。
         *
         * @return 模块作用域模型
         */
        public ModuleModel getModuleModel() {
            return moduleModel;
        }

        /**
         * 相关处理委托给 {@code this.moduleModel.getConfigManager}。
         *
         * @param moduleConfig 模块配置
         */
        public Module config(ModuleConfig moduleConfig) {
            this.moduleModel.getConfigManager().setModule(moduleConfig);
            return this;
        }

        // {@link ServiceConfig} correlative methods
        /**
         * 结果取自 {@code service(null, consumerBuilder)}。
         *
         * @param consumerBuilder 消费者构建器
         */
        public <S> Module service(Consumer<ServiceBuilder<S>> consumerBuilder) {
            return service(null, consumerBuilder);
        }

        /**
         * 结果取自 {@code service(createServiceConfig(id, consumerBuilder))}。
         *
         * @param id 标识
         * @param consumerBuilder 消费者构建器
         */
        public <S> Module service(String id, Consumer<ServiceBuilder<S>> consumerBuilder) {
            return service(createServiceConfig(id, consumerBuilder));
        }

        /**
         * {@code CollectionUtils.isEmpty(serviceConfigs)} 成立时返回 {@code this}。
         * 内部调用 {@code service}。
         *
         * @param serviceConfigs 服务配置集合
         */
        public Module services(List<ServiceConfig> serviceConfigs) {
            if (CollectionUtils.isEmpty(serviceConfigs)) {
                return this;
            }
            for (ServiceConfig serviceConfig : serviceConfigs) {
                this.service(serviceConfig);
            }
            return this;
        }

        /**
         * 相关处理委托给 {@code DubboBootstrap.this.service}。
         *
         * @param serviceConfig 服务发布配置
         */
        public Module service(ServiceConfig<?> serviceConfig) {
            DubboBootstrap.this.service(serviceConfig, moduleModel);
            return this;
        }

        // {@link Reference} correlative methods
        /**
         * 结果取自 {@code reference(null, consumerBuilder)}。
         *
         * @param consumerBuilder 消费者构建器
         */
        public <S> Module reference(Consumer<ReferenceBuilder<S>> consumerBuilder) {
            return reference(null, consumerBuilder);
        }

        /**
         * 结果取自 {@code reference(createReferenceConfig(id, consumerBuilder))}。
         *
         * @param id 标识
         * @param consumerBuilder 消费者构建器
         */
        public <S> Module reference(String id, Consumer<ReferenceBuilder<S>> consumerBuilder) {
            return reference(createReferenceConfig(id, consumerBuilder));
        }

        /**
         * 相关处理委托给 {@code DubboBootstrap.this.reference}。
         *
         * @param referenceConfig 消费者引用配置
         */
        public Module reference(ReferenceConfig<?> referenceConfig) {
            DubboBootstrap.this.reference(referenceConfig, moduleModel);
            return this;
        }

        /**
         * {@code CollectionUtils.isEmpty(referenceConfigs)} 成立时返回 {@code this}。
         * 内部调用 {@code reference}。
         *
         * @param referenceConfigs 服务引用配置集合
         */
        public Module references(List<ReferenceConfig> referenceConfigs) {
            if (CollectionUtils.isEmpty(referenceConfigs)) {
                return this;
            }
            for (ReferenceConfig referenceConfig : referenceConfigs) {
                this.reference(referenceConfig);
            }
            return this;
        }

        // {@link ProviderConfig} correlative methods
        /**
         * 结果取自 {@code provider(null, builderConsumer)}。
         *
         * @param builderConsumer 构建器消费者
         */
        public Module provider(Consumer<ProviderBuilder> builderConsumer) {
            return provider(null, builderConsumer);
        }

        /**
         * 结果取自 {@code provider(createProviderConfig(id, builderConsumer))}。
         *
         * @param id 标识
         * @param builderConsumer 构建器消费者
         */
        public Module provider(String id, Consumer<ProviderBuilder> builderConsumer) {
            return provider(createProviderConfig(id, builderConsumer));
        }

        /**
         * 相关处理委托给 {@code DubboBootstrap.this.provider}。
         *
         * @param providerConfig 提供者配置
         */
        public Module provider(ProviderConfig providerConfig) {
            DubboBootstrap.this.provider(providerConfig, moduleModel);
            return this;
        }

        /**
         * {@code CollectionUtils.isEmpty(providerConfigs)} 成立时返回 {@code this}。
         * 相关处理委托给 {@code DubboBootstrap.this.provider}。
         *
         * @param providerConfigs 提供者配置集合
         */
        public Module providers(List<ProviderConfig> providerConfigs) {
            if (CollectionUtils.isEmpty(providerConfigs)) {
                return this;
            }
            for (ProviderConfig providerConfig : providerConfigs) {
                DubboBootstrap.this.provider(providerConfig, moduleModel);
            }
            return this;
        }

        // {@link ConsumerConfig} correlative methods
        /**
         * 结果取自 {@code consumer(null, builderConsumer)}。
         *
         * @param builderConsumer 构建器消费者
         */
        public Module consumer(Consumer<ConsumerBuilder> builderConsumer) {
            return consumer(null, builderConsumer);
        }

        /**
         * 结果取自 {@code consumer(createConsumerConfig(id, builderConsumer))}。
         *
         * @param id 标识
         * @param builderConsumer 构建器消费者
         */
        public Module consumer(String id, Consumer<ConsumerBuilder> builderConsumer) {
            return consumer(createConsumerConfig(id, builderConsumer));
        }

        /**
         * 相关处理委托给 {@code DubboBootstrap.this.consumer}。
         *
         * @param consumerConfig 消费者配置
         */
        public Module consumer(ConsumerConfig consumerConfig) {
            DubboBootstrap.this.consumer(consumerConfig, moduleModel);
            return this;
        }

        /**
         * {@code CollectionUtils.isEmpty(consumerConfigs)} 成立时返回 {@code this}。
         * 相关处理委托给 {@code DubboBootstrap.this.consumer}。
         *
         * @param consumerConfigs 消费者配置集合
         */
        public Module consumers(List<ConsumerConfig> consumerConfigs) {
            if (CollectionUtils.isEmpty(consumerConfigs)) {
                return this;
            }
            for (ConsumerConfig consumerConfig : consumerConfigs) {
                DubboBootstrap.this.consumer(consumerConfig, moduleModel);
            }
            return this;
        }
    }
}
