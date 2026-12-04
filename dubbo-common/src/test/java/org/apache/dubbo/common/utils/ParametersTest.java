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
package org.apache.dubbo.common.utils;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link org.apache.dubbo.common.Parameters} 的测试。
 * 可从 {@code testMap2Parameters} 查看测试输入和断言。
 */
class ParametersTest {
    /** 测试使用的服务名。 */
    final String ServiceName = "org.apache.dubbo.rpc.service.GenericService";

    /** 测试使用的服务版本。 */
    final String ServiceVersion = "1.0.15";

    /** 测试使用的负载均衡策略。 */
    final String LoadBalance = "lcr";

    /**
     * 核对 {@code LoadBalance} 的结果，预期为 {@code map.get("lb")}。
     */
    @Test
    void testMap2Parameters() {
        Map<String, String> map = new HashMap<String, String>();
        map.put("name", "org.apache.dubbo.rpc.service.GenericService");
        map.put("version", "1.0.15");
        map.put("lb", "lcr");
        map.put("max.active", "500");
        assertEquals(map.get("name"), ServiceName);
        assertEquals(map.get("version"), ServiceVersion);
        assertEquals(map.get("lb"), LoadBalance);
    }

    /**
     * 核对 {@code LoadBalance} 的结果，预期为 {@code map.get("lb")}。
     */
    @Test
    void testString2Parameters() throws Exception {
        String qs = "name=org.apache.dubbo.rpc.service.GenericService&version=1.0.15&lb=lcr";
        Map<String, String> map = StringUtils.parseQueryString(qs);
        assertEquals(map.get("name"), ServiceName);
        assertEquals(map.get("version"), ServiceVersion);
        assertEquals(map.get("lb"), LoadBalance);
    }
}
