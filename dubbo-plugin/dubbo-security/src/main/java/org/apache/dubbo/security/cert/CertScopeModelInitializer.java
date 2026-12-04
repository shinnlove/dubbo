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
package org.apache.dubbo.security.cert;

import org.apache.dubbo.common.beans.factory.ScopeBeanFactory;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModelInitializer;

/**
 * 在 Dubbo SPI 配置中以 {@code cert} 登记到 {@link org.apache.dubbo.rpc.model.ScopeModelInitializer}。
 * 所在模块负责org.apache.dubbo.security.cert。
 */
public class CertScopeModelInitializer implements ScopeModelInitializer {
    /**
     * 判断支持的条件是否成立。相关处理委托给 {@code ClassUtils.forName}。
     *
     * @return 条件是否成立
     */
    public static boolean isSupported() {
        try {
            ClassUtils.forName("io.grpc.Channel");
            ClassUtils.forName("org.bouncycastle.pkcs.jcajce.JcaPKCS10CertificationRequestBuilder");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * 初始化框架作用域模型。其中判断支持的条件是否成立的步骤交给 {@link #isSupported}。
     *
     * @param frameworkModel 框架作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelInitializer#initializeFrameworkModel
     */
    @Override
    public void initializeFrameworkModel(FrameworkModel frameworkModel) {
        ScopeBeanFactory beanFactory = frameworkModel.getBeanFactory();
        if (isSupported()) {
            beanFactory.registerBean(DubboCertManager.class);
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param applicationModel 应用作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelInitializer#initializeApplicationModel
     */
    @Override
    public void initializeApplicationModel(ApplicationModel applicationModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param moduleModel 模块作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelInitializer#initializeModuleModel
     */
    @Override
    public void initializeModuleModel(ModuleModel moduleModel) {}
}
