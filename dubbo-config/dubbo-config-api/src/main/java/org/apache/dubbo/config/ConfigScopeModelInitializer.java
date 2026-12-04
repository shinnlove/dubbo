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

import org.apache.dubbo.common.beans.factory.ScopeBeanFactory;
import org.apache.dubbo.common.deploy.ApplicationDeployer;
import org.apache.dubbo.common.deploy.ModuleDeployer;
import org.apache.dubbo.config.deploy.DefaultApplicationDeployer;
import org.apache.dubbo.config.deploy.DefaultModuleDeployer;
import org.apache.dubbo.config.deploy.FrameworkModelCleaner;
import org.apache.dubbo.config.utils.DefaultConfigValidator;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModelInitializer;

/**
 * 在 Dubbo SPI 配置中以 {@code dubbo-config-api} 登记到 {@link org.apache.dubbo.rpc.model.ScopeModelInitializer}。
 * 所在模块负责Dubbo 配置。
 */
public class ConfigScopeModelInitializer implements ScopeModelInitializer {

    /**
     * 初始化框架作用域模型。
     * 具体调用 {@code frameworkModel.addDestroyListener(new FrameworkModelCleaner())}。
     *
     * @param frameworkModel 框架作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelInitializer#initializeFrameworkModel
     */
    @Override
    public void initializeFrameworkModel(FrameworkModel frameworkModel) {
        frameworkModel.addDestroyListener(new FrameworkModelCleaner());
    }

    /**
     * 初始化应用作用域模型。相关处理委托给 {@code beanFactory.registerBean}。
     *
     * @param applicationModel 应用作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelInitializer#initializeApplicationModel
     */
    @Override
    public void initializeApplicationModel(ApplicationModel applicationModel) {
        ScopeBeanFactory beanFactory = applicationModel.getBeanFactory();
        beanFactory.registerBean(DefaultConfigValidator.class);
        // applicationDeployer
        ApplicationDeployer applicationDeployer = beanFactory.registerBean(DefaultApplicationDeployer.class);
        applicationModel.setDeployer(applicationDeployer);
    }

    /**
     * 初始化模块作用域模型。相关处理委托给 {@code beanFactory.registerBean}。
     *
     * @param moduleModel 模块作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelInitializer#initializeModuleModel
     */
    @Override
    public void initializeModuleModel(ModuleModel moduleModel) {
        ScopeBeanFactory beanFactory = moduleModel.getBeanFactory();
        // moduleDeployer
        ModuleDeployer moduleDeployer = beanFactory.registerBean(DefaultModuleDeployer.class);
        moduleModel.setDeployer(moduleDeployer);
    }
}
