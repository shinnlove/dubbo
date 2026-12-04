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
package org.apache.dubbo.config.spring.extension;

import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.spring.SysProps;
import org.apache.dubbo.config.spring.api.DemoService;
import org.apache.dubbo.config.spring.api.HelloService;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.apache.dubbo.config.spring.impl.DemoServiceImpl;
import org.apache.dubbo.config.spring.impl.HelloServiceImpl;
import org.apache.dubbo.config.spring.util.DubboBeanUtils;
import org.apache.dubbo.rpc.Protocol;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * {@link org.apache.dubbo.config.spring.extension.SpringExtensionInjector} 的测试。
 * 可从 {@code testSpringInjector} 查看测试输入和断言。
 */
@EnableDubbo(scanBasePackages = "")
@Configuration
class SpringExtensionInjectorTest {

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeEach
    public void init() {
        DubboBootstrap.reset();
        SysProps.clear();
        SysProps.setProperty("dubbo.metrics.enabled", "false");
        SysProps.setProperty("dubbo.metrics.protocol", "disabled");
    }

    /**
     * 用例结束后调用 {@code DubboBootstrap.reset}，完成测试清理。
     */
    @AfterEach
    public void destroy() {
        DubboBootstrap.reset();
        SysProps.clear();
    }

    /**
     * 本例涉及 {@code context.close}，并用 {@code Assertions.assertThrows} 检查异常约定。
     */
    @Test
    void testSpringInjector() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        try {
            context.setDisplayName("Context1");
            context.register(getClass());
            context.refresh();

            SpringExtensionInjector springExtensionInjector =
                    SpringExtensionInjector.get(DubboBeanUtils.getApplicationModel(context));
            Assertions.assertEquals(springExtensionInjector.getContext(), context);

            Protocol protocol = springExtensionInjector.getInstance(Protocol.class, "protocol");
            Assertions.assertNull(protocol);

            DemoService demoServiceBean1 = springExtensionInjector.getInstance(DemoService.class, "bean1");
            Assertions.assertNotNull(demoServiceBean1);
            DemoService demoServiceBean2 = springExtensionInjector.getInstance(DemoService.class, "bean2");
            Assertions.assertNotNull(demoServiceBean2);

            HelloService helloServiceBean = springExtensionInjector.getInstance(HelloService.class, "hello");
            Assertions.assertNotNull(helloServiceBean);

            HelloService helloService = springExtensionInjector.getInstance(HelloService.class, null);
            Assertions.assertEquals(helloService, helloServiceBean);

            Assertions.assertThrows(
                    IllegalStateException.class,
                    () -> springExtensionInjector.getInstance(DemoService.class, null),
                    "Expect single but found 2 beans in spring context: [bean1, bean2]");

        } finally {
            context.close();
        }
    }

    /**
     * 新建并返回 {@code DemoServiceImpl}。
     */
    @Bean("bean1")
    public DemoService bean1() {
        return new DemoServiceImpl();
    }

    /**
     * 新建并返回 {@code DemoServiceImpl}。
     */
    @Bean("bean2")
    public DemoService bean2() {
        return new DemoServiceImpl();
    }

    /**
     * 新建并返回 {@code HelloServiceImpl}。
     */
    @Bean("hello")
    public HelloService helloService() {
        return new HelloServiceImpl();
    }

    /**
     * 新建并返回 {@code ApplicationConfig}。
     */
    @Bean
    public ApplicationConfig applicationConfig() {
        return new ApplicationConfig("test-app");
    }
}
