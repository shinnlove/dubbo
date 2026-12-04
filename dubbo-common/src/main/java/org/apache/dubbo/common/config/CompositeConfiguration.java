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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ArrayUtils;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_FAILED_LOAD_ENV_VARIABLE;

/**
 * Dubbo 配置中的 {@code CompositeConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.Configuration} 的约定。
 *
 * This is an abstraction specially customized for the sequence Dubbo retrieves properties.
 */
public class CompositeConfiguration implements Configuration {
    /** 记录 CompositeConfiguration 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(CompositeConfiguration.class);

    /**
     * 配置列表。
     *
     * List holding all the configuration
     */
    private final List<Configuration> configList = new CopyOnWriteArrayList<>();

    // FIXME, consider change configList to SortedMap to replace this boolean status.
    /** 由 {@link #setDynamicIncluded} 更新，{@link #isDynamicIncluded} 读取。 */
    private boolean dynamicIncluded;

    public CompositeConfiguration() {}

    /**
     * 使用{@code configurations} 创建 {@code CompositeConfiguration}。
     */
    public CompositeConfiguration(Configuration... configurations) {
        if (ArrayUtils.isNotEmpty(configurations)) {
            Arrays.stream(configurations)
                    .filter(config -> !configList.contains(config))
                    .forEach(configList::add);
        }
    }

    // FIXME, consider changing configList to SortedMap to replace this boolean status.
    /**
     * 返回字段 {@code dynamicIncluded}。
     *
     * @return 条件是否成立
     */
    public boolean isDynamicIncluded() {
        return dynamicIncluded;
    }

    /**
     * 将 {@code dynamicIncluded} 保存到字段 {@code dynamicIncluded}。
     */
    public void setDynamicIncluded(boolean dynamicIncluded) {
        this.dynamicIncluded = dynamicIncluded;
    }

    /**
     * 添加配置。{@code configList.contains(configuration)} 成立时直接结束处理。
     *
     * @param configuration 配置
     */
    public void addConfiguration(Configuration configuration) {
        if (configList.contains(configuration)) {
            return;
        }
        this.configList.add(configuration);
    }

    /**
     * 添加配置首项。具体调用 {@code this.addConfiguration(0, configuration)}。
     *
     * @param configuration 配置
     */
    public void addConfigurationFirst(Configuration configuration) {
        this.addConfiguration(0, configuration);
    }

    /**
     * 添加配置。具体调用 {@code this.configList.add(pos, configuration)}。
     *
     * @param configuration 配置
     */
    public void addConfiguration(int pos, Configuration configuration) {
        this.configList.add(pos, configuration);
    }

    /**
     * 读取内部属性。相关处理委托给 {@code config.getProperty}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        for (Configuration config : configList) {
            try {
                Object value = config.getProperty(key);
                if (!ConfigurationUtils.isEmptyValue(value)) {
                    return value;
                }
            } catch (Exception e) {
                logger.error(
                        CONFIG_FAILED_LOAD_ENV_VARIABLE,
                        "",
                        "",
                        "Error when trying to get value for key " + key + " from " + config + ", "
                                + "will continue to try the next one.");
            }
        }
        return null;
    }
}
