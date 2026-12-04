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
package org.apache.dubbo.registry.nacos;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.NetUtils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.registry.nacos.NacosRegistryFactory} 的测试。
 * 可从 {@code testCreateRegistryCacheKey} 查看测试输入和断言。
 *
 * Test for NacosRegistryFactory
 */
class NacosRegistryFactoryTest {

    /** 由 {@link #setup} 更新的状态。 */
    private NacosRegistryFactory nacosRegistryFactory;

    /**
     * 将 {@code new NacosRegistryFactory()} 保存到字段 {@code nacosRegistryFactory}。
     */
    @BeforeEach
    public void setup() {
        nacosRegistryFactory = new NacosRegistryFactory();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @AfterEach
    public void teardown() {}

    /**
     * 核对 {@code registryCacheKey2} 的结果，预期为 {@code registryCacheKey1}。
     */
    @Test
    void testCreateRegistryCacheKey() {
        URL url = URL.valueOf("dubbo://" + NetUtils.getLocalAddress().getHostAddress() + ":8080?nacos.check=false");
        String registryCacheKey1 = nacosRegistryFactory.createRegistryCacheKey(url);
        String registryCacheKey2 = nacosRegistryFactory.createRegistryCacheKey(url);
        Assertions.assertEquals(registryCacheKey1, registryCacheKey2);
    }

    /**
     * 核对 {@code registryCacheKey2} 的结果，预期为 {@code registryCacheKey1}。
     */
    @Test
    void testCreateRegistryCacheKeyWithNamespace() {
        URL url = URL.valueOf(
                "dubbo://" + NetUtils.getLocalAddress().getHostAddress() + ":8080?namespace=test&nacos.check=false");
        String registryCacheKey1 = nacosRegistryFactory.createRegistryCacheKey(url);
        String registryCacheKey2 = nacosRegistryFactory.createRegistryCacheKey(url);
        Assertions.assertEquals(registryCacheKey1, registryCacheKey2);
    }
}
