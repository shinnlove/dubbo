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
package org.apache.dubbo.config.spring.reference.localcallam;

import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.spring.ReferenceBean;
import org.apache.dubbo.config.spring.api.HelloService;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.apache.dubbo.rpc.RpcContext;

import java.net.InetSocketAddress;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.springframework.test.annotation.DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD;

/**
 * {@code LocalCallMultipleReferenceAnnotations} 的测试。
 * 可从 {@code testLocalCall} 查看测试输入和断言。
 */
@EnableDubbo
@ExtendWith(SpringExtension.class)
@PropertySource("classpath:/org/apache/dubbo/config/spring/reference/localcallam/local-call-config.properties")
@ContextConfiguration(
        classes = {
            LocalCallMultipleReferenceAnnotationsTest.class,
            LocalCallMultipleReferenceAnnotationsTest.LocalCallConfiguration.class
        })
@DirtiesContext(classMode = AFTER_EACH_TEST_METHOD)
@TestPropertySource(properties = {"dubbo.metrics.enabled=false", "dubbo.metrics.protocol=disabled"})
class LocalCallMultipleReferenceAnnotationsTest {

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeAll
    public static void setUp() {
        DubboBootstrap.reset();
    }

    /** 从测试用 Spring 容器注入的 {@code HelloService}。 */
    @Autowired
    private HelloService helloService;

    /** 从测试用 Spring 容器注入的 {@code HelloService}。 */
    @Autowired
    private HelloService demoHelloService;

    /** 从测试用 Spring 容器注入的 {@code ApplicationContext}。 */
    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 验证{@code demoHelloServiceReferenceBean} 与 {@code helloService3ReferenceBean} 引用同一对象。
     */
    @Test
    void testLocalCall() {
        // see also: org.apache.dubbo.rpc.protocol.injvm.InjvmInvoker.doInvoke
        // InjvmInvoker set remote address to 127.0.0.1:0
        String result = helloService.sayHello("world");
        Assertions.assertEquals(
                "Hello world, response from provider: " + InetSocketAddress.createUnresolved("127.0.0.1", 0), result);

        String demoResult = demoHelloService.sayHello("world");
        Assertions.assertEquals(
                "Hello world, response from provider: " + InetSocketAddress.createUnresolved("127.0.0.1", 0),
                demoResult);

        Map<String, ReferenceBean> referenceBeanMap = applicationContext.getBeansOfType(ReferenceBean.class);
        Assertions.assertEquals(2, referenceBeanMap.size());

        boolean hasHelloRef =
                referenceBeanMap.containsKey("&helloService") || referenceBeanMap.containsKey("&helloService3");
        boolean hasDemoRef =
                referenceBeanMap.containsKey("&demoHelloService") || referenceBeanMap.containsKey("&helloService3");

        Assertions.assertTrue(hasHelloRef, "Expected a hello reference bean (&helloService or &helloService3)");
        Assertions.assertTrue(hasDemoRef, "Expected a demo reference bean (&demoHelloService or &helloService3)");

        // helloService3 and demoHelloService share the same ReferenceConfig instance
        ReferenceBean helloService3ReferenceBean = applicationContext.getBean("&helloService3", ReferenceBean.class);
        ReferenceBean demoHelloServiceReferenceBean =
                applicationContext.getBean("&demoHelloService", ReferenceBean.class);
        Assertions.assertSame(helloService3ReferenceBean, demoHelloServiceReferenceBean);
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code LocalCallConfiguration}。
     */
    @Configuration
    public static class LocalCallConfiguration {
        @DubboReference
        private HelloService helloService;

        @DubboReference(group = "demo", version = "2.0.0")
        private HelloService demoHelloService;

        @DubboReference(group = "${biz.group}", version = "${biz.version}")
        private HelloService helloService3;
    }

    @Configuration
    public static class LocalCallConfiguration2 {

        @DubboReference
        private HelloService helloService;

        @DubboReference(group = "${biz.group}", version = "2.0.0")
        private HelloService demoHelloService;
    }

    @Configuration
    public static class LocalCallConfiguration3 {

        @DubboReference(group = "foo")
        private HelloService demoHelloService;
    }

    /**
     * 测试使用的 {@code AnotherLocalHelloServiceImpl}，以 {@link org.apache.dubbo.config.spring.api.HelloService} 作为协作契约。
     */
    @DubboService
    public static class AnotherLocalHelloServiceImpl implements HelloService {
        /**
         * 相关处理委托给 {@code RpcContext.getContext}。
         *
         * @param name 名称
         */
        @Override
        public String sayHello(String name) {
            return "Hello " + name + ", response from provider: "
                    + RpcContext.getContext().getLocalAddress();
        }
    }

    /**
     * 测试使用的 {@code DemoHelloServiceImpl}，以 {@link org.apache.dubbo.config.spring.api.HelloService} 作为协作契约。
     */
    @DubboService(group = "demo", version = "2.0.0")
    public static class DemoHelloServiceImpl implements HelloService {
        /**
         * 相关处理委托给 {@code RpcContext.getContext}。
         *
         * @param name 名称
         */
        @Override
        public String sayHello(String name) {
            return "Hello " + name + ", response from provider: "
                    + RpcContext.getContext().getLocalAddress();
        }
    }
}
