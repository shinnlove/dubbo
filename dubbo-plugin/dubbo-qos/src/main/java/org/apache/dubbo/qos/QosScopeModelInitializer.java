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
package org.apache.dubbo.qos;

import org.apache.dubbo.common.beans.factory.ScopeBeanFactory;
import org.apache.dubbo.qos.command.ActuatorCommandExecutor;
import org.apache.dubbo.qos.command.util.SerializeCheckUtils;
import org.apache.dubbo.qos.server.Server;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ScopeModelInitializer;

/**
 * 在 Dubbo SPI 配置中以 {@code qos} 登记到 {@link org.apache.dubbo.rpc.model.ScopeModelInitializer}。
 * 所在模块负责QoS 管理命令。
 */
public class QosScopeModelInitializer implements ScopeModelInitializer {

    /**
     * 初始化框架作用域模型。相关处理委托给 {@code beanFactory.registerBean}。
     *
     * @param frameworkModel 框架作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelInitializer#initializeFrameworkModel
     */
    @Override
    public void initializeFrameworkModel(FrameworkModel frameworkModel) {
        ScopeBeanFactory beanFactory = frameworkModel.getBeanFactory();
        beanFactory.registerBean(Server.class);
        beanFactory.registerBean(SerializeCheckUtils.class);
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
        beanFactory.registerBean(ActuatorCommandExecutor.class);
    }
}
