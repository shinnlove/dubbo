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
package org.apache.dubbo.spring.boot.autoconfigure.base;

import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ConsumerConfig;
import org.apache.dubbo.config.ModuleConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.ProtocolConfig;
import org.apache.dubbo.config.ProviderConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.spring.boot.autoconfigure.DubboAutoConfiguration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@code DubboAutoConfigurationOnSingleConfig} 的测试。
 * 可从 {@code testSingleConfig} 查看测试输入和断言。
 *
 * {@link DubboAutoConfiguration} Test On single Dubbo Configuration
 *
 * @since 2.7.0
 */
@ExtendWith(SpringExtension.class)
@TestPropertySource(
        properties = {
            "dubbo.application.name = dubbo-demo-single-application",
            "dubbo.module.name = dubbo-demo-module",
            "dubbo.registry.address = test://192.168.99.100:32770",
            "dubbo.protocol.name=dubbo",
            "dubbo.protocol.port=20880",
            "dubbo.monitor.address=test://127.0.0.1:32770",
            "dubbo.provider.host=127.0.0.1",
            "dubbo.consumer.client=netty"
        })
@SpringBootTest(classes = {DubboAutoConfigurationOnSingleConfigTest.class})
@EnableAutoConfiguration
@ComponentScan
class DubboAutoConfigurationOnSingleConfigTest {

    /** 从测试用 Spring 容器注入的 {@code ApplicationConfig}。 */
    @Autowired
    private ApplicationConfig applicationConfig;

    /** 从测试用 Spring 容器注入的 {@code ModuleConfig}。 */
    @Autowired
    private ModuleConfig moduleConfig;

    /** 从测试用 Spring 容器注入的 {@code RegistryConfig}。 */
    @Autowired
    private RegistryConfig registryConfig;

    /** 从测试用 Spring 容器注入的 {@code MonitorConfig}。 */
    @Autowired
    private MonitorConfig monitorConfig;

    /** 从测试用 Spring 容器注入的 {@code ProviderConfig}。 */
    @Autowired
    private ProviderConfig providerConfig;

    /** 从测试用 Spring 容器注入的 {@code ConsumerConfig}。 */
    @Autowired
    private ConsumerConfig consumerConfig;

    /** 从测试用 Spring 容器注入的 {@code ProtocolConfig}。 */
    @Autowired
    private ProtocolConfig protocolConfig;

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeEach
    void init() {
        DubboBootstrap.reset();
    }

    /**
     * 用例结束后调用 {@code DubboBootstrap.reset}，完成测试清理。
     */
    @AfterEach
    void destroy() {
        DubboBootstrap.reset();
    }

    /**
     * 核对 {@code providerConfig.getHost()} 的结果，预期为 {@code "127.0.0.1"}。
     */
    @Test
    void testSingleConfig() {
        // application
        assertEquals("dubbo-demo-single-application", applicationConfig.getName());
        // module
        assertEquals("dubbo-demo-module", moduleConfig.getName());
        // registry
        assertEquals("test://192.168.99.100:32770", registryConfig.getAddress());
        // monitor
        assertEquals("test://127.0.0.1:32770", monitorConfig.getAddress());
        // protocol
        assertEquals("dubbo", protocolConfig.getName());
        assertEquals(Integer.valueOf(20880), protocolConfig.getPort());
        // consumer
        assertEquals("netty", consumerConfig.getClient());
        // provider
        assertEquals("127.0.0.1", providerConfig.getHost());
    }
}
