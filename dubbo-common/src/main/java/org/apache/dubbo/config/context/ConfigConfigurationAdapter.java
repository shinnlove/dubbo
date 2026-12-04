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
package org.apache.dubbo.config.context;

import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.AbstractConfig;

import java.util.Map;

/**
 * Dubbo 配置中的适配器。承接 {@link org.apache.dubbo.common.config.Configuration} 的约定。
 *
 * This class receives an {@link AbstractConfig} and exposes its attributes through {@link Configuration}
 */
public class ConfigConfigurationAdapter implements Configuration {

    /** {@code metaData}的索引，映射类型为 {@code Map<String, String>}。 */
    private final Map<String, String> metaData;

    /**
     * 使用配置、前缀 创建 {@code ConfigConfigurationAdapter}。
     *
     * @param config 配置
     * @param prefix 前缀
     */
    public ConfigConfigurationAdapter(AbstractConfig config, String prefix) {
        if (StringUtils.hasText(prefix)) {
            metaData = config.getMetaData(prefix);
        } else {
            metaData = config.getMetaData();
        }
    }

    /**
     * 读取内部属性。结果取自 {@code metaData.get(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        return metaData.get(key);
    }

    /**
     * 返回字段 {@code metaData}。
     *
     * @return 属性集合
     */
    public Map<String, String> getProperties() {
        return metaData;
    }
}
