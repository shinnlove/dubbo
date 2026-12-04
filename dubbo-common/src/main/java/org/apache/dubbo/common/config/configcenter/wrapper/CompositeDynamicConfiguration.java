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
package org.apache.dubbo.common.config.configcenter.wrapper;

import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;

/**
 * Dubbo 配置中的 {@code CompositeDynamicConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.configcenter.DynamicConfiguration} 的约定。
 *
 * support multiple config center, simply iterating each concrete config center.
 */
public class CompositeDynamicConfiguration implements DynamicConfiguration {

    /** 字符串常量，取值为 {@code "COMPOSITE"}。 */
    public static final String NAME = "COMPOSITE";

    /** 记录 CompositeDynamicConfiguration 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(CompositeDynamicConfiguration.class);

    /** 保存 {@link #getInnerConfigurations} 返回的值。 */
    private final Set<DynamicConfiguration> configurations = new HashSet<>();

    /**
     * 添加配置。通过 {@code this.configurations} 追加条目。
     *
     * @param configuration 配置
     */
    public void addConfiguration(DynamicConfiguration configuration) {
        if (configuration != null) {
            this.configurations.add(configuration);
        }
    }

    /**
     * 返回字段 {@code configurations}。
     */
    public Set<DynamicConfiguration> getInnerConfigurations() {
        return configurations;
    }

    /**
     * 添加监听器。
     * 具体调用 {@code iterateListenerOperation(configuration -> configuration.addListener(key, group, listener))}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#addListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void addListener(String key, String group, ConfigurationListener listener) {
        iterateListenerOperation(configuration -> configuration.addListener(key, group, listener));
    }

    /**
     * 移除监听器。
     * 具体调用 {@code iterateListenerOperation(configuration -> configuration.removeListener(key, group, listener))}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#removeListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void removeListener(String key, String group, ConfigurationListener listener) {
        iterateListenerOperation(configuration -> configuration.removeListener(key, group, listener));
    }

    /**
     * 读取配置。内部调用 {@link #iterateConfigOperation}。
     *
     * @param key 键
     * @param group 分组
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getConfig(String,String,long)
     */
    @Override
    public String getConfig(String key, String group, long timeout) throws IllegalStateException {
        return (String) iterateConfigOperation(configuration -> configuration.getConfig(key, group, timeout));
    }

    /**
     * 读取属性集合。内部调用 {@link #iterateConfigOperation}。
     *
     * @param key 键
     * @param group 分组
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getProperties(String,String,long)
     */
    @Override
    public String getProperties(String key, String group, long timeout) throws IllegalStateException {
        return (String) iterateConfigOperation(configuration -> configuration.getProperties(key, group, timeout));
    }

    /**
     * 读取内部属性。
     * 结果取自 {@code iterateConfigOperation(configuration -> configuration.getInternalProperty(key))}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        return iterateConfigOperation(configuration -> configuration.getInternalProperty(key));
    }

    /**
     * 发布配置。相关处理委托给 {@code configuration.publishConfig}。
     *
     * @param key 键
     * @param group 分组
     * @param content 内容
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#publishConfig(String,String,String)
     */
    @Override
    public boolean publishConfig(String key, String group, String content) throws UnsupportedOperationException {
        boolean publishedAll = true;
        for (DynamicConfiguration configuration : configurations) {
            if (!configuration.publishConfig(key, group, content)) {
                publishedAll = false;
            }
        }
        return publishedAll;
    }

    /**
     * 执行期间关闭 {@code configuration}。
     *
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#close
     */
    @Override
    public void close() throws Exception {
        for (DynamicConfiguration configuration : configurations) {
            try {
                configuration.close();
            } catch (Exception e) {
                logger.warn(
                        INTERNAL_ERROR,
                        "unknown error in configuration-center related code in common module",
                        "",
                        "close dynamic configuration "
                                + configuration.getClass().getName() + "failed: " + e.getMessage(),
                        e);
            }
        }
        configurations.clear();
    }

    /**
     * 相关处理委托给 {@code consumer.accept}。
     *
     * @param consumer 消费者
     */
    private void iterateListenerOperation(Consumer<DynamicConfiguration> consumer) {
        for (DynamicConfiguration configuration : configurations) {
            consumer.accept(configuration);
        }
    }

    /**
     * 相关处理委托给 {@code func.apply}。
     */
    private Object iterateConfigOperation(Function<DynamicConfiguration, Object> func) {
        Object value = null;
        for (DynamicConfiguration configuration : configurations) {
            value = func.apply(configuration);
            if (value != null) {
                break;
            }
        }
        return value;
    }
}
