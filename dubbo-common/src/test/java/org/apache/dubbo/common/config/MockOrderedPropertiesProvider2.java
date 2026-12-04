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

import java.util.Properties;

/**
 * 测试使用的 {@code MockOrderedPropertiesProvider2}，以 {@link org.apache.dubbo.common.config.OrderedPropertiesProvider} 作为协作契约。
 */
public class MockOrderedPropertiesProvider2 implements OrderedPropertiesProvider {
    /**
     * 该实现固定返回 {@code 1}。
     */
    @Override
    public int priority() {
        return 1;
    }

    /**
     * 初始化属性集合。通过 {@code properties} 记录键值映射。
     */
    @Override
    public Properties initProperties() {
        Properties properties = new Properties();
        properties.put("testKey", "999");
        return properties;
    }
}
