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
package org.apache.dubbo.rpc.protocol.tri.rest.support.spring;

import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Properties;

/**
 * Spring 风格的 REST 接口适配中的包装器。承接 {@code Properties} 的约定。
 */
@SuppressWarnings("serial")
public final class ConfigurationWrapper extends Properties {

    /** 配置。 */
    private final Configuration configuration;

    /**
     * 使用应用作用域模型 创建 {@code ConfigurationWrapper}。
     *
     * @param applicationModel 应用作用域模型
     */
    ConfigurationWrapper(ApplicationModel applicationModel) {
        configuration = applicationModel.modelEnvironment().getConfiguration();
    }

    /**
     * 读取属性。相关处理委托给 {@code configuration.getProperty}。
     *
     * @param key 键
     * @return 属性
     */
    @Override
    public String getProperty(String key) {
        Object value = configuration.getProperty(key);
        return value == null ? null : value.toString();
    }

    /**
     * 结果取自 {@code configuration.getProperty(key == null ? null : key.toString())}。
     *
     * @param key 键
     */
    @Override
    public Object get(Object key) {
        return configuration.getProperty(key == null ? null : key.toString());
    }
}
