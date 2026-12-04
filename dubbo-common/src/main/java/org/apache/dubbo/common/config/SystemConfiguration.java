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

import java.util.Map;

/**
 * Dubbo 配置中的 {@code SystemConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.Configuration} 的约定。
 *
 * Configuration from system properties
 */
public class SystemConfiguration implements Configuration {

    /**
     * 读取内部属性。结果取自 {@code System.getProperty(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        return System.getProperty(key);
    }

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    public Map<String, String> getProperties() {
        return (Map) System.getProperties();
    }
}
