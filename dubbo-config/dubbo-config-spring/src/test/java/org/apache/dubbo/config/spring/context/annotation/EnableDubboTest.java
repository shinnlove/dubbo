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
package org.apache.dubbo.config.spring.context.annotation;

import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.spring.SysProps;
import org.apache.dubbo.config.spring.api.DemoService;
import org.apache.dubbo.config.spring.beans.factory.annotation.ServiceAnnotationTestConfiguration;
import org.apache.dubbo.config.spring.context.annotation.consumer.test.TestConsumerConfiguration;
import org.apache.dubbo.config.spring.context.annotation.provider.DemoServiceImpl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.core.annotation.AnnotationUtils.findAnnotation;

/**
 * {@code EnableDubbo} 的测试。可从 {@code testConsumer} 查看测试输入和断言。
 *
 * {@link EnableDubbo} Test
 *
 * @since 2.5.8
 */
class EnableDubboTest {

    /** 由 {@code setUp} 更新的状态。 */
    private AnnotationConfigApplicationContext context;

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeEach
    public void setUp() {
        context = new AnnotationConfigApplicationContext();
        DubboBootstrap.reset();
        SysProps.clear();
        SysProps.setProperty("dubbo.metrics.enabled", "false");
        SysProps.setProperty("dubbo.metrics.protocol", "disabled");
    }

    /**
     * 用例结束后调用 {@code context.close}，完成测试清理。
     */
    @AfterEach
    public void tearDown() {
        context.close();
        DubboBootstrap.reset();
        SysProps.clear();
    }

    /**
     * 验证 {@code findAnnotation(beanClass, Transactional.class)} 有值。
     */
    @Test
    void testProvider() {

        context.register(TestProviderConfiguration.class);

        context.refresh();

        DemoService demoService = context.getBean(DemoService.class);

        String value = demoService.sayName("Mercy");

        Assertions.assertEquals("Hello,Mercy", value);

        Class<?> beanClass = AopUtils.getTargetClass(demoService);

        // DemoServiceImpl with @Transactional
        Assertions.assertEquals(DemoServiceImpl.class, beanClass);

        // Test @Transactional is present or not
        Assertions.assertNotNull(findAnnotation(beanClass, Transactional.class));
    }

    /**
     * 核对 {@code registryConfig.getAddress()} 的结果，预期为 {@code "N/A"}。
     */
    @Test
    void testConsumer() {

        context.register(TestProviderConfiguration.class, TestConsumerConfiguration.class);
        context.refresh();

        TestConsumerConfiguration consumerConfiguration = context.getBean(TestConsumerConfiguration.class);

        DemoService demoService = consumerConfiguration.getDemoService();
        String value = demoService.sayName("Mercy");
        Assertions.assertEquals("Hello,Mercy", value);

        DemoService autowiredDemoService = consumerConfiguration.getAutowiredDemoService();
        Assertions.assertEquals("Hello,Mercy", autowiredDemoService.sayName("Mercy"));

        DemoService autowiredReferDemoService = consumerConfiguration.getAutowiredReferDemoService();
        Assertions.assertEquals("Hello,Mercy", autowiredReferDemoService.sayName("Mercy"));

        TestConsumerConfiguration.Child child = context.getBean(TestConsumerConfiguration.Child.class);

        // From Child

        demoService = child.getDemoServiceFromChild();

        Assertions.assertNotNull(demoService);

        value = demoService.sayName("Mercy");

        Assertions.assertEquals("Hello,Mercy", value);

        // From Parent

        //        demoService = child.getDemoServiceFromParent();
        //
        //        Assertions.assertNotNull(demoService);
        //
        //        value = demoService.sayName("Mercy");
        //
        //        Assertions.assertEquals("Hello,Mercy", value);

        // From Ancestor

        demoService = child.getDemoServiceFromAncestor();

        Assertions.assertNotNull(demoService);

        value = demoService.sayName("Mercy");

        Assertions.assertEquals("Hello,Mercy", value);

        // Test my-registry2 bean presentation
        RegistryConfig registryConfig = context.getBean("my-registry", RegistryConfig.class);

        // Test multiple binding
        Assertions.assertEquals("N/A", registryConfig.getAddress());
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code TestProviderConfiguration}。
     * 可从 {@code platformTransactionManager} 访问这个对象。
     */
    @EnableDubbo(scanBasePackages = "org.apache.dubbo.config.spring.context.annotation.provider")
    @ComponentScan(basePackages = "org.apache.dubbo.config.spring.context.annotation.provider")
    @PropertySource("classpath:/META-INF/dubbo-provider.properties")
    @Import(ServiceAnnotationTestConfiguration.class)
    @EnableTransactionManagement
    public static class TestProviderConfiguration {

        /**
         * 构造 {@code PlatformTransactionManager} 并返回给调用方。
         */
        @Primary
        @Bean
        public PlatformTransactionManager platformTransactionManager() {
            return new PlatformTransactionManager() {

                @Override
                public TransactionStatus getTransaction(TransactionDefinition definition) throws TransactionException {
                    return null;
                }

                @Override
                public void commit(TransactionStatus status) throws TransactionException {}

                @Override
                public void rollback(TransactionStatus status) throws TransactionException {}
            };
        }
    }
}
