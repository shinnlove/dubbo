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

import org.apache.dubbo.common.utils.StringUtils;

/**
 * Dubbo 配置中的 {@code PrefixedConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.Configuration} 的约定。
 */
public class PrefixedConfiguration implements Configuration {

    /** 前缀。 */
    private final String prefix;

    /** 在 {@link #getInternalProperty} 中通过 {@code getInternalProperty} 访问的 {@code Configuration}。 */
    private final Configuration origin;

    /**
     * 构造时保存{@code origin}、前缀。
     *
     * @param prefix 前缀
     */
    public PrefixedConfiguration(Configuration origin, String prefix) {
        this.origin = origin;
        this.prefix = prefix;
    }

    /**
     * 读取内部属性。
     * {@code StringUtils.isBlank(prefix)} 成立时返回 {@code origin.getInternalProperty(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        if (StringUtils.isBlank(prefix)) {
            return origin.getInternalProperty(key);
        }

        Object value = origin.getInternalProperty(prefix + "." + key);
        if (!ConfigurationUtils.isEmptyValue(value)) {
            return value;
        }
        return null;
    }
}
