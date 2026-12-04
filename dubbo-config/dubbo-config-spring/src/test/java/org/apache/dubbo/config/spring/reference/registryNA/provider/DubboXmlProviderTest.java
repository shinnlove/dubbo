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
package org.apache.dubbo.config.spring.reference.registryNA.provider;

import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.spring.SysProps;
import org.apache.dubbo.config.spring.api.HelloService;
import org.apache.dubbo.rpc.RpcException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;

/**
 * {@code DubboXmlProvider} 的测试。可从 {@code testProvider} 查看测试输入和断言。
 */
public class DubboXmlProviderTest {

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeEach
    void setUp() {
        DubboBootstrap.reset();
        SysProps.clear();
        SysProps.setProperty("dubbo.metrics.enabled", "false");
        SysProps.setProperty("dubbo.metrics.protocol", "disabled");
    }

    /**
     * 用例结束后调用 {@code DubboBootstrap.reset}，完成测试清理。
     */
    @AfterEach
    void tearDown() {
        DubboBootstrap.reset();
        SysProps.clear();
    }

    /**
     * 验证 {@code bean} 有值。
     */
    @Test
    void testProvider() {
        ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext(
                "classpath:/org/apache/dubbo/config/spring/reference/registryNA/provider/dubbo-provider.xml");
        context.start();
        Object bean = context.getBean("helloService");
        Assertions.assertNotNull(bean);
    }

    /**
     * 验证 {@code helloService} 有值。
     */
    @Test
    void testProvider2() {
        ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext(
                "classpath:/org/apache/dubbo/config/spring/reference/registryNA/provider/dubbo-provider.xml");
        context.start();
        Assertions.assertNotNull(context.getBean("helloService"));
        ClassPathXmlApplicationContext context2 = new ClassPathXmlApplicationContext(
                "classpath:/org/apache/dubbo/config/spring/reference/registryNA/consumer/dubbo-consumer.xml");
        context2.start();
        HelloService helloService = context2.getBean("helloService", HelloService.class);
        Assertions.assertNotNull(helloService);
        RpcException exception = Assertions.assertThrows(RpcException.class, () -> helloService.sayHello("dubbo"));
        Assertions.assertTrue(
                exception
                        .getMessage()
                        .contains(
                                "Failed to invoke the method sayHello in the service org.apache.dubbo.config.spring.api.HelloService. No provider available for the service org.apache.dubbo.config.spring.api.HelloService"));
    }
}
