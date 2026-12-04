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
package org.apache.dubbo.common.config.configcenter.nop;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;

/**
 * Dubbo 配置中的 {@code NopDynamicConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.configcenter.DynamicConfiguration} 的约定。
 *
 * The default extension of {@link DynamicConfiguration}. If user does not specify a config center, or specifies one
 * that is not a valid extension, it will default to this one.
 */
@Deprecated
public class NopDynamicConfiguration implements DynamicConfiguration {

    /**
     * 使用URL 创建 {@code NopDynamicConfiguration}。
     *
     * @param url 本次操作使用的 URL
     */
    public NopDynamicConfiguration(URL url) {
        // no-op
    }

    /**
     * 读取内部属性。该实现固定返回 {@code null}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#addListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void addListener(String key, String group, ConfigurationListener listener) {
        // no-op
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#removeListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void removeListener(String key, String group, ConfigurationListener listener) {
        // no-op
    }

    /**
     * 读取配置。该实现固定返回 {@code null}。
     *
     * @param key 键
     * @param group 分组
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getConfig(String,String,long)
     */
    @Override
    public String getConfig(String key, String group, long timeout) throws IllegalStateException {
        // no-op
        return null;
    }

    /**
     * 发布配置。该实现固定返回 {@code true}。
     *
     * @since 2.7.5
     * @param key 键
     * @param group 分组
     * @param content 内容
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#publishConfig(String,String,String)
     */
    @Override
    public boolean publishConfig(String key, String group, String content) {
        return true;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#close
     */
    @Override
    public void close() throws Exception {
        // no-op
    }
}
