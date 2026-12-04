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
package org.apache.dubbo.config.spring.reference;

import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.spring.api.HelloService;
import org.apache.dubbo.config.spring.context.DubboConfigBeanInitializer;
import org.apache.dubbo.config.spring.context.annotation.provider.ProviderConfiguration;
import org.apache.dubbo.config.spring.util.DubboBeanUtils;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * {@link org.apache.dubbo.config.spring.context.DubboConfigBeanInitializer} 的测试。
 * 可从 {@code test} 查看测试输入和断言。
 *
 * Tests for {@link org.apache.dubbo.config.spring.context.DubboConfigBeanInitializer}
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(
        classes = {
            DubboConfigBeanInitializerTest.class,
            DubboConfigBeanInitializerTest.AppConfiguration.class,
        })
@TestPropertySource(
        properties = {
            "dubbo.protocol.port=-1",
            "dubbo.registry.address=${zookeeper.connection.address}",
            "dubbo.metrics.enabled = false",
            "dubbo.metrics.protocol = disabled"
        })
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DubboConfigBeanInitializerTest {

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeAll
    public static void beforeAll() {
        DubboBootstrap.reset();
    }

    /**
     * 用例结束后调用 {@code DubboBootstrap.reset}，完成测试清理。
     */
    @AfterAll
    public static void afterAll() {
        DubboBootstrap.reset();
    }

    /** 从测试用 Spring 容器注入的 {@code FooService}。 */
    @Autowired
    private FooService fooService;

    /** 从测试用 Spring 容器注入的 {@code ApplicationContext}。 */
    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 验证 {@code fooServiceIndex < configInitializerIndex} 为真。
     */
    @Test
    void test() {
        Assertions.assertNotNull(fooService, "fooService is null");
        Assertions.assertNotNull(fooService.helloService, "ooService.helloService is null");

        // expect fooService is registered before dubbo config bean
        List<String> beanNames = Arrays.asList(applicationContext.getBeanDefinitionNames());
        int fooServiceIndex = beanNames.indexOf("fooService");
        int applicationConfigIndex = beanNames.indexOf("dubbo-demo-application");
        int registryConfigIndex = beanNames.indexOf("my-registry");
        int configInitializerIndex = beanNames.indexOf(DubboConfigBeanInitializer.BEAN_NAME);
        Assertions.assertTrue(fooServiceIndex < applicationConfigIndex);
        Assertions.assertTrue(fooServiceIndex < registryConfigIndex);
        Assertions.assertTrue(fooServiceIndex < configInitializerIndex);
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code AppConfiguration}。
     */
    @Configuration
    // Import BusinessConfig first, make sure FooService bean is register early,
    // expect dubbo config beans are initialized before FooService bean
    @Import({BusinessConfig.class, ConsumerConfig.class, ProviderConfiguration.class})
    static class AppConfiguration {}

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code BusinessConfig}。可从 {@code fooService} 访问这个对象。
     */
    @Configuration
    static class BusinessConfig {
        /**
         * 相关处理委托给 {@code Assertions.assertTrue}。
         *
         * @param applicationContext Spring应用上下文
         */
        @Bean
        public FooService fooService(ApplicationContext applicationContext) {
            // Dubbo config beans should be initialized at DubboConfigInitializer, before init FooService bean
            Assertions.assertTrue(DubboBeanUtils.getModuleModel(applicationContext)
                    .getDeployer()
                    .isInitialized());
            Assertions.assertTrue(DubboBeanUtils.getApplicationModel(applicationContext)
                    .getDeployer()
                    .isInitialized());
            Assertions.assertTrue(DubboBootstrap.getInstance().isInitialized());
            return new FooService();
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code ConsumerConfig}。
     */
    @Configuration
    static class ConsumerConfig {
        @DubboReference
        private HelloService helloService;
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code FooService}。
     */
    static class FooService {
        /** 从测试用 Spring 容器注入的 {@code HelloService}。 */
        @Autowired
        private HelloService helloService;
    }
}
