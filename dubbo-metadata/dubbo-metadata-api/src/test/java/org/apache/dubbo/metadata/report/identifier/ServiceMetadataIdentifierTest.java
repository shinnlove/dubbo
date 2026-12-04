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
package org.apache.dubbo.metadata.report.identifier;

import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.metadata.report.identifier.ServiceMetadataIdentifier} 的测试。
 * 可从 {@code testPutDuplicateIdentifier} 查看测试输入和断言。
 */
public class ServiceMetadataIdentifierTest {

    /**
     * 核对 {@code 1} 的结果，预期为 {@code map.size()}。
     */
    @Test
    void testPutDuplicateIdentifier() {
        ConcurrentHashMap<ServiceMetadataIdentifier, Object> map = new ConcurrentHashMap<>();
        map.put(
                new ServiceMetadataIdentifier("com.ServiceInterface", "1.0.0", "gray", "consumer", "testApp", "dubbo"),
                new Object());
        map.put(
                new ServiceMetadataIdentifier("com.ServiceInterface", "1.0.0", "gray", "consumer", "testApp", "dubbo"),
                new Object());
        map.put(
                new ServiceMetadataIdentifier("com.ServiceInterface", "1.0.0", "gray", "consumer", "testApp", "dubbo"),
                new Object());
        Assertions.assertEquals(map.size(), 1);
    }
}
