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

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dubbo 配置中的 {@code InmemoryConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.Configuration} 的约定。
 *
 * In-memory configuration
 */
public class InmemoryConfiguration implements Configuration {

    /** 名称。 */
    private String name;

    // stores the configuration key-value pairs
    /** {@code store}的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> store = new LinkedHashMap<>();

    public InmemoryConfiguration() {}

    /**
     * 构造时保存名称。
     *
     * @param name 名称
     */
    public InmemoryConfiguration(String name) {
        this.name = name;
    }

    /**
     * 使用属性集合 创建 {@code InmemoryConfiguration}。
     *
     * @param properties 属性集合
     */
    public InmemoryConfiguration(Map<String, String> properties) {
        this.setProperties(properties);
    }

    /**
     * 读取内部属性。结果取自 {@code store.get(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        return store.get(key);
    }

    /**
     * 添加属性。具体调用 {@code store.put(key, value)}。
     *
     * Add one property into the store, the previous value will be replaced if the key exists
     *
     * @param key 键
     * @param value 值
     */
    public void addProperty(String key, String value) {
        store.put(key, value);
    }

    /**
     * 添加属性集合。相关处理委托给 {@code this.store.putAll}。
     *
     * Add a set of properties into the store
     *
     * @param properties 属性集合
     */
    public void addProperties(Map<String, String> properties) {
        if (properties != null) {
            this.store.putAll(properties);
        }
    }

    /**
     * 设置属性集合。
     *
     * set store
     *
     * @param properties 属性集合
     */
    public void setProperties(Map<String, String> properties) {
        if (properties != null) {
            this.store = properties;
        }
    }

    /**
     * 返回字段 {@code store}。
     *
     * @return 属性集合
     */
    public Map<String, String> getProperties() {
        return store;
    }
}
