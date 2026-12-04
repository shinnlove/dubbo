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
package org.apache.dubbo.config;

import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.service.DemoService;
import org.apache.dubbo.service.DemoServiceImpl;

import com.alibaba.dubbo.config.ReferenceConfig;
import com.alibaba.dubbo.config.ServiceConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.test.check.registrycenter.Config} 的测试。
 * 可从 {@code testConfig} 查看测试输入和断言。
 */
class ConfigTest {
    /** 测试中创建并持有的 {@code com.alibaba.dubbo.config.ApplicationConfig} 实例。 */
    private com.alibaba.dubbo.config.ApplicationConfig applicationConfig =
            new com.alibaba.dubbo.config.ApplicationConfig("first-dubbo-test");

    /** 测试中创建并持有的 {@code com.alibaba.dubbo.config.RegistryConfig} 实例。 */
    private com.alibaba.dubbo.config.RegistryConfig registryConfig =
            new com.alibaba.dubbo.config.RegistryConfig("multicast://224.5.6.7:1234");

    /**
     * 用例结束后调用 {@code DubboBootstrap.reset}，完成测试清理。
     */
    @AfterEach
    public void tearDown() {
        DubboBootstrap.reset();
    }

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeEach
    public void setup() {
        // In IDE env, make sure adding the following argument to VM options
        System.setProperty("java.net.preferIPv4Stack", "true");
        DubboBootstrap.reset();
    }

    /**
     * 核对 {@code message} 的结果，预期为 {@code "hello dubbo"}。
     */
    @Test
    void testConfig() {
        com.alibaba.dubbo.config.ServiceConfig<DemoService> service = new ServiceConfig<>();
        service.setApplication(applicationConfig);
        service.setRegistry(registryConfig);
        service.setInterface(DemoService.class);
        service.setRef(new DemoServiceImpl());

        com.alibaba.dubbo.config.ReferenceConfig<DemoService> reference = new ReferenceConfig<>();
        reference.setApplication(applicationConfig);
        reference.setRegistry(registryConfig);
        reference.setInterface(DemoService.class);

        DubboBootstrap bootstrap = DubboBootstrap.getInstance()
                .application(applicationConfig)
                .registry(registryConfig)
                .service(service)
                .reference(reference)
                .start();

        DemoService demoService = bootstrap.getCache().get(reference);
        String message = demoService.sayHello("dubbo");
        Assertions.assertEquals("hello dubbo", message);
    }
}
