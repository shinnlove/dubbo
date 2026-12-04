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
package org.apache.dubbo.common.config;

import org.apache.dubbo.common.utils.ConfigUtils;
import org.apache.dubbo.rpc.model.ScopeModel;

import java.util.Map;
import java.util.Properties;

/**
 * Dubbo 配置中的 {@code PropertiesConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.Configuration} 的约定。
 *
 * Configuration from system properties and dubbo.properties
 */
public class PropertiesConfiguration implements Configuration {

    /** 属性集合。由 {@link #refresh} 更新的状态。 */
    private Properties properties;

    /** 当前作用域模型。 */
    private final ScopeModel scopeModel;

    /**
     * 构造时保存当前作用域模型。
     *
     * @param scopeModel 当前作用域模型
     */
    public PropertiesConfiguration(ScopeModel scopeModel) {
        this.scopeModel = scopeModel;
        refresh();
    }

    /**
     * 将 {@code ConfigUtils.getProperties(scopeModel.getClassLoaders())} 保存到字段 {@code properties}。
     */
    public void refresh() {
        properties = ConfigUtils.getProperties(scopeModel.getClassLoaders());
    }

    /**
     * 读取属性。结果取自 {@code properties.getProperty(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getProperty(String)
     */
    @Override
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * 读取内部属性。结果取自 {@code properties.getProperty(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * 设置属性。具体调用 {@code properties.setProperty(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    public void setProperty(String key, String value) {
        properties.setProperty(key, value);
    }

    /**
     * 通过 {@code properties} 移除相应条目。
     *
     * @param key 键
     */
    public String remove(String key) {
        return (String) properties.remove(key);
    }

    /**
     * 设置属性集合。
     *
     * @param properties 属性集合
     */
    @Deprecated
    public void setProperties(Properties properties) {
        this.properties = properties;
    }

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    public Map<String, String> getProperties() {
        return (Map) properties;
    }
}
