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
package org.apache.dubbo.configcenter.support.nacos;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.AbstractDynamicConfigurationFactory;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.rpc.model.ApplicationModel;

import com.alibaba.nacos.api.PropertyKeyConst;

/**
 * 在 Dubbo SPI 配置中以 {@code nacos} 登记到 {@link org.apache.dubbo.common.config.configcenter.DynamicConfigurationFactory}。
 * 所在模块负责Dubbo 配置。
 *
 * The nacos implementation of {@link AbstractDynamicConfigurationFactory}
 */
public class NacosDynamicConfigurationFactory extends AbstractDynamicConfigurationFactory {

    /** 应用作用域模型。 */
    private ApplicationModel applicationModel;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public NacosDynamicConfigurationFactory(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 创建动态配置。相关处理委托给 {@code url.removeParameter}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.config.configcenter.AbstractDynamicConfigurationFactory#createDynamicConfiguration
     */
    @Override
    protected DynamicConfiguration createDynamicConfiguration(URL url) {
        URL nacosURL = url;
        if (CommonConstants.DUBBO.equals(url.getParameter(PropertyKeyConst.NAMESPACE))) {
            // Nacos use empty string as default namespace, replace default namespace "dubbo" to ""
            nacosURL = url.removeParameter(PropertyKeyConst.NAMESPACE);
        }
        return new NacosDynamicConfiguration(nacosURL, applicationModel);
    }
}
