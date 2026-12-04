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

import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Dubbo 配置中的 {@code OrderedPropertiesConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.Configuration} 的约定。
 */
public class OrderedPropertiesConfiguration implements Configuration {
    /** 属性集合。由 {@link #refresh} 更新的状态。 */
    private Properties properties;

    /** 模块作用域模型。 */
    private final ModuleModel moduleModel;

    /**
     * 构造时保存模块作用域模型。
     *
     * @param moduleModel 模块作用域模型
     */
    public OrderedPropertiesConfiguration(ModuleModel moduleModel) {
        this.moduleModel = moduleModel;
        refresh();
    }

    /**
     * {@code CollectionUtils.isEmpty(propertiesProviderNames)} 成立时直接结束处理。
     * 通过 {@code orderedPropertiesProviders} 追加条目。
     */
    public void refresh() {
        properties = new Properties();
        ExtensionLoader<OrderedPropertiesProvider> propertiesProviderExtensionLoader =
                moduleModel.getExtensionLoader(OrderedPropertiesProvider.class);
        Set<String> propertiesProviderNames = propertiesProviderExtensionLoader.getSupportedExtensions();
        if (CollectionUtils.isEmpty(propertiesProviderNames)) {
            return;
        }
        List<OrderedPropertiesProvider> orderedPropertiesProviders = new ArrayList<>();
        for (String propertiesProviderName : propertiesProviderNames) {
            orderedPropertiesProviders.add(propertiesProviderExtensionLoader.getExtension(propertiesProviderName));
        }

        // order the propertiesProvider according the priority descending
        orderedPropertiesProviders.sort((a, b) -> b.priority() - a.priority());

        // override the properties.
        for (OrderedPropertiesProvider orderedPropertiesProvider : orderedPropertiesProviders) {
            properties.putAll(orderedPropertiesProvider.initProperties());
        }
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
     * For ut only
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
