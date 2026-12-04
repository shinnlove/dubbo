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
package org.apache.dubbo.config.spring.boot.conditional4;

import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.spring.ReferenceBean;
import org.apache.dubbo.config.spring.api.HelloService;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.apache.dubbo.config.spring.context.annotation.provider.HelloServiceImpl;

import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

/**
 * {@code JavaConfigReferenceBeanConditionalTest4} 的测试。
 * 可从 {@code testConsumer} 查看测试输入和断言。
 *
 * issue: https://github.com/apache/dubbo-spring-boot-project/issues/779
 */
@SpringBootTest(
        properties = {"dubbo.application.name=consumer-app", "dubbo.registry.address=N/A", "myapp.group=demo"},
        classes = {JavaConfigReferenceBeanConditionalTest4.class})
@Configuration
// @ComponentScan
@EnableDubbo
public class JavaConfigReferenceBeanConditionalTest4 {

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

    /** 从测试用 Spring 容器注入的 {@code HelloService}。 */
    @Autowired
    private HelloService helloService;

    /** 从测试用 Spring 容器注入的 {@code ApplicationContext}。 */
    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 验证 {@code helloService instanceof HelloServiceImpl} 为真。
     */
    @Test
    public void testConsumer() {

        Map<String, HelloService> helloServiceMap = applicationContext.getBeansOfType(HelloService.class);
        Assertions.assertEquals(1, helloServiceMap.size());
        Assertions.assertNull(helloServiceMap.get("helloService"));
        HelloService helloService = helloServiceMap.get("helloServiceImpl");
        Assertions.assertNotNull(helloService);
        Assertions.assertTrue(
                helloService instanceof HelloServiceImpl, "Not expected bean type: " + helloService.getClass());
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code ServiceBeanConfiguration}。
     * 可从 {@code helloServiceImpl} 访问这个对象。
     */
    @Order(Integer.MAX_VALUE - 2)
    @Configuration
    public static class ServiceBeanConfiguration {

        /**
         * 新建并返回 {@code HelloServiceImpl}。
         */
        @Bean
        public HelloService helloServiceImpl() {
            return new HelloServiceImpl();
        }
    }

    // make sure that the one using condition runs after.
    /**
     * 供Spring 容器中的服务配置测试使用的 {@code AnnotationBeanConfiguration}。
     * 可从 {@code helloService} 访问这个对象。
     */
    @Order(Integer.MAX_VALUE - 1)
    @Configuration
    public static class AnnotationBeanConfiguration {

        // TEST Conditional, this bean should be ignored
        /**
         * 新建并返回 {@code ReferenceBean}。
         */
        @Bean
        @ConditionalOnMissingBean(HelloService.class)
        @DubboReference(group = "${myapp.group}", init = false)
        public ReferenceBean<HelloService> helloService() {
            return new ReferenceBean();
        }
    }
}
