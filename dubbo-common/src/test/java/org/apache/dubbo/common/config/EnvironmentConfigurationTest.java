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

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.common.config.EnvironmentConfiguration} 的测试。
 * 可从 {@code testGetInternalProperty} 查看测试输入和断言。
 *
 * The type Environment configuration test.
 */
class EnvironmentConfigurationTest {

    private static final String MOCK_KEY = "DUBBO_KEY";
    private static final String MOCK_VALUE = "mockValue";

    /**
     * 新建并返回 {@code EnvironmentConfiguration}。
     *
     * @param map 映射表
     */
    private EnvironmentConfiguration envConfig(Map<String, String> map) {
        return new EnvironmentConfiguration() {
            @Override
            protected Map<String, String> getenv() {
                return map;
            }
        };
    }

    /**
     * 核对 {@code configuration.getInternalProperty(MOCK_KEY)} 的结果，预期为 {@code MOCK_VALUE}。
     */
    @Test
    void testGetInternalProperty() {
        Map<String, String> map = new HashMap<>();
        map.put(MOCK_KEY, MOCK_VALUE);
        EnvironmentConfiguration configuration = envConfig(map);
        Assertions.assertEquals(MOCK_VALUE, configuration.getInternalProperty("dubbo.key"));
        Assertions.assertEquals(MOCK_VALUE, configuration.getInternalProperty("key"));
        Assertions.assertEquals(MOCK_VALUE, configuration.getInternalProperty("dubbo_key"));
        Assertions.assertEquals(MOCK_VALUE, configuration.getInternalProperty(MOCK_KEY));
    }

    /**
     * 核对 {@code configuration.getProperties()} 的结果，预期为 {@code map}。
     */
    @Test
    void testGetProperties() {
        Map<String, String> map = new HashMap<>();
        map.put(MOCK_KEY, MOCK_VALUE);
        EnvironmentConfiguration configuration = new EnvironmentConfiguration() {
            @Override
            protected Map<String, String> getenv() {
                return map;
            }
        };
        Assertions.assertEquals(map, configuration.getProperties());
    }

    /**
     * 验证 {@code configuration.getProperty(dubboKey)} 为空。
     */
    @Test
    void testHyphenAndDotKeyResolveFromEnv() {
        Map<String, String> envMap = new HashMap<>();
        envMap.put("DUBBO_ABC_DEF_GHI", "v1");
        envMap.put("DUBBO_ABCDEF_GHI", "v2");
        envMap.put("DUBBO_ABC-DEF_GHI", "v3");
        envMap.put("dubbo_abc_def_ghi", "v4");

        EnvironmentConfiguration configuration = envConfig(envMap);

        String dubboKey = "dubbo.abc-def.ghi";

        Assertions.assertEquals("v1", configuration.getProperty(dubboKey));

        envMap.remove("DUBBO_ABC_DEF_GHI");
        configuration = envConfig(envMap);
        Assertions.assertEquals("v2", configuration.getProperty(dubboKey));

        envMap.remove("DUBBO_ABCDEF_GHI");
        configuration = envConfig(envMap);
        Assertions.assertEquals("v3", configuration.getProperty(dubboKey));

        envMap.remove("DUBBO_ABC-DEF_GHI");
        configuration = envConfig(envMap);
        Assertions.assertEquals("v4", configuration.getProperty(dubboKey));

        envMap.remove("dubbo_abc_def_ghi");
        configuration = envConfig(envMap);
        Assertions.assertNull(configuration.getProperty(dubboKey));
    }
}
