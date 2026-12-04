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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.ModuleEnvironment;
import org.apache.dubbo.common.context.ModuleExt;
import org.apache.dubbo.common.deploy.ApplicationDeployer;
import org.apache.dubbo.common.deploy.DeployState;
import org.apache.dubbo.common.deploy.ModuleDeployer;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.config.context.ModuleConfigManager;

import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.locks.Lock;

/**
 * 模块级作用域，拥有本模块的配置和服务模型。Spring 登记的 ServiceBean 最终交给这个模块的部署器处理。
 *
 * Model of a service module
 */
public class ModuleModel extends ScopeModel {
    /** 记录 ModuleModel 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(ModuleModel.class);

    /** 字符串常量，取值为 {@code "ModuleModel"}。 */
    public static final String NAME = "ModuleModel";

    /** 应用作用域模型。保存 {@link #getApplicationModel} 返回的值。 */
    private final ApplicationModel applicationModel;

    /** 服务仓库。保存 {@link #getServiceRepository} 返回的值。 */
    private volatile ModuleServiceRepository serviceRepository;

    /** 模块配置环境。由 {@link #setModuleEnvironment} 更新，{@link #modelEnvironment} 读取。 */
    private volatile ModuleEnvironment moduleEnvironment;

    /** 模块配置管理器。保存 {@link #getConfigManager} 返回的值。 */
    private volatile ModuleConfigManager moduleConfigManager;

    /** 由 {@link #setDeployer} 更新，{@link #getDeployer} 读取。 */
    private volatile ModuleDeployer deployer;

    /** 由 {@link #setLifeCycleManagedExternally} 更新，{@link #isLifeCycleManagedExternally} 读取。 */
    private boolean lifeCycleManagedExternally = false;

    /**
     * 沿用本类的构造流程，以 {@code applicationModel, false} 作为委托参数。
     *
     * @param applicationModel 应用作用域模型
     */
    protected ModuleModel(ApplicationModel applicationModel) {
        this(applicationModel, false);
    }

    /**
     * 使用应用作用域模型、{@code isInternal} 创建 {@code ModuleModel}。
     *
     * @param applicationModel 应用作用域模型
     */
    protected ModuleModel(ApplicationModel applicationModel, boolean isInternal) {
        super(applicationModel, ExtensionScope.MODULE, isInternal);
        synchronized (instLock) {
            Assert.notNull(applicationModel, "ApplicationModel can not be null");
            this.applicationModel = applicationModel;
            applicationModel.addModule(this, isInternal);
            if (LOGGER.isInfoEnabled()) {
                LOGGER.info(getDesc() + " is created");
            }

            initialize();

            this.serviceRepository = new ModuleServiceRepository(this);

            initModuleExt();

            ExtensionLoader<ScopeModelInitializer> initializerExtensionLoader =
                    this.getExtensionLoader(ScopeModelInitializer.class);
            Set<ScopeModelInitializer> initializers = initializerExtensionLoader.getSupportedExtensionInstances();
            for (ScopeModelInitializer initializer : initializers) {
                initializer.initializeModuleModel(this);
            }
            Assert.notNull(getServiceRepository(), "ModuleServiceRepository can not be null");
            Assert.notNull(getConfigManager(), "ModuleConfigManager can not be null");
            Assert.assertTrue(getConfigManager().isInitialized(), "ModuleConfigManager can not be initialized");

            // notify application check state
            ApplicationDeployer applicationDeployer = applicationModel.getDeployer();
            if (applicationDeployer != null) {
                applicationDeployer.notifyModuleChanged(this, DeployState.PENDING);
            }
        }
    }

    // already synchronized in constructor
    /**
     * 相关处理委托给 {@code this.getExtensionLoader}。
     */
    private void initModuleExt() {
        Set<ModuleExt> exts = this.getExtensionLoader(ModuleExt.class).getSupportedExtensionInstances();
        for (ModuleExt ext : exts) {
            ext.initialize();
        }
    }

    /**
     * 相关处理委托给 {@code applicationModel.removeModule}。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModel#onDestroy
     */
    @Override
    protected void onDestroy() {
        synchronized (instLock) {
            // 1. remove from applicationModel
            applicationModel.removeModule(this);

            // 2. set stopping
            if (deployer != null) {
                deployer.preDestroy();
            }

            // 3. release services
            if (deployer != null) {
                deployer.postDestroy();
            }

            // destroy other resources
            notifyDestroy();

            if (serviceRepository != null) {
                serviceRepository.destroy();
                serviceRepository = null;
            }

            if (moduleEnvironment != null) {
                moduleEnvironment.destroy();
                moduleEnvironment = null;
            }

            if (moduleConfigManager != null) {
                moduleConfigManager.destroy();
                moduleConfigManager = null;
            }

            // destroy application if none pub module
            applicationModel.tryDestroy();
        }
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
     * 读取服务仓库。
     *
     * @return 服务仓库
     */
    public ModuleServiceRepository getServiceRepository() {
        return serviceRepository;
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
        if (moduleEnvironment != null) {
            moduleEnvironment.refreshClassLoaders();
        }
    }

    /**
     * 相关处理委托给 {@code this.getExtensionLoader}。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModel#modelEnvironment
     */
    @Override
    public ModuleEnvironment modelEnvironment() {
        if (moduleEnvironment == null) {
            moduleEnvironment =
                    (ModuleEnvironment) this.getExtensionLoader(ModuleExt.class).getExtension(ModuleEnvironment.NAME);
        }
        return moduleEnvironment;
    }

    /**
     * 读取配置管理器。相关处理委托给 {@code this.getExtensionLoader}。
     *
     * @return 配置管理器
     */
    public ModuleConfigManager getConfigManager() {
        if (moduleConfigManager == null) {
            moduleConfigManager = (ModuleConfigManager)
                    this.getExtensionLoader(ModuleExt.class).getExtension(ModuleConfigManager.NAME);
        }
        return moduleConfigManager;
    }

    /**
     * 返回字段 {@code deployer}。
     */
    public ModuleDeployer getDeployer() {
        return deployer;
    }

    /**
     * 将 {@code deployer} 保存到字段 {@code deployer}。
     */
    public void setDeployer(ModuleDeployer deployer) {
        this.deployer = deployer;
    }

    /**
     * 结果取自 {@code getApplicationModel().getFrameworkModel().acquireDestroyLock()}。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModel#acquireDestroyLock
     */
    @Override
    protected Lock acquireDestroyLock() {
        return getApplicationModel().getFrameworkModel().acquireDestroyLock();
    }

    /**
     * 设置模块配置环境。
     *
     * for ut only
     *
     * @param moduleEnvironment 模块配置环境
     */
    @Deprecated
    public void setModuleEnvironment(ModuleEnvironment moduleEnvironment) {
        this.moduleEnvironment = moduleEnvironment;
    }

    /**
     * 注册内部消费者。相关处理委托给 {@code serviceMetadata.setVersion}。
     *
     * @param internalService 内部服务
     * @param url 本次操作使用的 URL
     * @param serviceDescriptor 服务描述符
     * @param proxyObject 代理对象对象
     */
    public ConsumerModel registerInternalConsumer(
            Class<?> internalService, URL url, ServiceDescriptor serviceDescriptor, Object proxyObject) {
        ServiceMetadata serviceMetadata = new ServiceMetadata();
        serviceMetadata.setVersion(url.getVersion());
        serviceMetadata.setGroup(url.getGroup());
        serviceMetadata.setDefaultGroup(url.getGroup());
        serviceMetadata.setServiceInterfaceName(internalService.getName());
        serviceMetadata.setServiceType(internalService);
        String serviceKey = URL.buildKey(internalService.getName(), url.getGroup(), url.getVersion());
        serviceMetadata.setServiceKey(serviceKey);
        ConsumerModel consumerModel = new ConsumerModel(
                serviceMetadata.getServiceKey(),
                proxyObject,
                serviceDescriptor == null
                        ? serviceRepository.lookupService(serviceMetadata.getServiceInterfaceName())
                        : serviceDescriptor,
                this,
                serviceMetadata,
                new HashMap<>(0),
                ClassUtils.getClassLoader(internalService));

        logger.info("[INSTANCE_REGISTER] Dynamically registering consumer model " + serviceKey + " into model "
                + this.getDesc());
        serviceRepository.registerConsumer(consumerModel);
        return consumerModel;
    }

    /**
     * 注册内部消费者。
     * 结果取自 {@code registerInternalConsumer(internalService, url, serviceDescriptor, null)}。
     *
     * @param internalService 内部服务
     * @param url 本次操作使用的 URL
     * @param serviceDescriptor 服务描述符
     */
    public ConsumerModel registerInternalConsumer(
            Class<?> internalService, URL url, ServiceDescriptor serviceDescriptor) {
        return registerInternalConsumer(internalService, url, serviceDescriptor, null);
    }

    /**
     * 注册内部消费者。
     * 结果取自 {@code registerInternalConsumer(internalService, url, null, null)}。
     *
     * @param internalService 内部服务
     * @param url 本次操作使用的 URL
     */
    public ConsumerModel registerInternalConsumer(Class<?> internalService, URL url) {
        return registerInternalConsumer(internalService, url, null, null);
    }

    /**
     * 返回字段 {@code lifeCycleManagedExternally}。
     *
     * @return 条件是否成立
     */
    public boolean isLifeCycleManagedExternally() {
        return lifeCycleManagedExternally;
    }

    /**
     * 将 {@code lifeCycleManagedExternally} 保存到字段 {@code lifeCycleManagedExternally}。
     */
    public void setLifeCycleManagedExternally(boolean lifeCycleManagedExternally) {
        this.lifeCycleManagedExternally = lifeCycleManagedExternally;
    }
}
