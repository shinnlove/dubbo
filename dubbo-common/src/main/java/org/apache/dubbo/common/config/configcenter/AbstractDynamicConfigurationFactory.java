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
package org.apache.dubbo.common.config.configcenter;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;

import java.util.concurrent.ConcurrentHashMap;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_KEY;

/**
 * Dubbo 配置中的工厂。
 * 承接 {@link org.apache.dubbo.common.config.configcenter.DynamicConfigurationFactory} 的约定。
 *
 * Abstract {@link DynamicConfigurationFactory} implementation with cache ability
 *
 * @see DynamicConfigurationFactory
 * @since 2.7.5
 */
public abstract class AbstractDynamicConfigurationFactory implements DynamicConfigurationFactory {

    /** {@code dynamicConfigurations}的索引，映射类型为 {@code ConcurrentHashMap<String, DynamicConfiguration>}。 */
    private volatile ConcurrentHashMap<String, DynamicConfiguration> dynamicConfigurations = new ConcurrentHashMap<>();

    /**
     * 读取动态配置。相关处理委托给 {@code url.toServiceString}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfigurationFactory#getDynamicConfiguration
     */
    @Override
    public final DynamicConfiguration getDynamicConfiguration(URL url) {
        String key = url == null ? DEFAULT_KEY : url.toServiceString();
        return ConcurrentHashMapUtils.computeIfAbsent(dynamicConfigurations, key, k -> createDynamicConfiguration(url));
    }

    /**
     * 创建动态配置。
     *
     * @param url 本次操作使用的 URL
     */
    protected abstract DynamicConfiguration createDynamicConfiguration(URL url);
}
