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
package org.apache.dubbo.rpc.protocol.tri.rest.openapi;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ScopeModelInitializer;

/**
 * 在 Dubbo SPI 配置中以 {@code openapi} 登记到 {@link org.apache.dubbo.rpc.model.ScopeModelInitializer}。
 * 所在模块负责REST 接口的 OpenAPI 描述。
 */
@Activate
public class OpenAPIScopeModelInitializer implements ScopeModelInitializer {

    /**
     * 初始化框架作用域模型。
     * 具体调用 {@code frameworkModel.getBeanFactory().registerBeanDefinition(DefaultOpenAPIService.class)}。
     *
     * @param frameworkModel 框架作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelInitializer#initializeFrameworkModel
     */
    @Override
    public void initializeFrameworkModel(FrameworkModel frameworkModel) {
        frameworkModel.getBeanFactory().registerBeanDefinition(DefaultOpenAPIService.class);
    }
}
