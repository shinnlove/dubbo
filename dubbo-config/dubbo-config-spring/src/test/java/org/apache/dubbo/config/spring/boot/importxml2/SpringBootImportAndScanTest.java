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
package org.apache.dubbo.config.spring.boot.importxml2;

import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.spring.ReferenceBean;
import org.apache.dubbo.config.spring.api.HelloService;
import org.apache.dubbo.config.spring.context.annotation.DubboComponentScan;
import org.apache.dubbo.config.spring.reference.ReferenceBeanManager;

import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

/**
 * {@code SpringBootImportAndScan} 的测试。可从 {@code testProvider} 查看测试输入和断言。
 */
@SpringBootTest(
        properties = {
            // "dubbo.scan.base-packages=org.apache.dubbo.config.spring.boot.importxml2",
            "dubbo.registry.address=N/A",
            "myapp.dubbo.port=20881",
            "myapp.name=dubbo-provider",
            "myapp.group=test",
            "dubbo.metrics.enabled=false",
            "dubbo.metrics.protocol=disabled"
        },
        classes = SpringBootImportAndScanTest.class)
@Configuration
@ComponentScan
@DubboComponentScan
@ImportResource("classpath:/org/apache/dubbo/config/spring/boot/importxml2/dubbo-provider.xml")
class SpringBootImportAndScanTest implements ApplicationContextAware {

    /** 由 {@link #setApplicationContext} 更新的状态。 */
    private ApplicationContext applicationContext;

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeAll
    public static void setUp() {
        DubboBootstrap.reset();
    }

    /**
     * 用例结束后调用 {@code DubboBootstrap.reset}，完成测试清理。
     */
    @AfterAll
    public static void tearDown() {
        DubboBootstrap.reset();
    }

    /** 从测试用 Spring 容器注入的 {@code HelloService}。 */
    @Autowired
    private HelloService helloService;

    /**
     * 验证 {@code referenceBeanManager.getById("helloService")} 有值。
     */
    @Test
    void testProvider() {

        String result = helloService.sayHello("dubbo");
        Assertions.assertEquals("Hello, dubbo", result);

        Map<String, ReferenceBean> referenceBeanMap = applicationContext.getBeansOfType(ReferenceBean.class);
        Assertions.assertEquals(1, referenceBeanMap.size());
        Assertions.assertNotNull(referenceBeanMap.get("&helloService"));

        ReferenceBeanManager referenceBeanManager =
                applicationContext.getBean(ReferenceBeanManager.BEAN_NAME, ReferenceBeanManager.class);
        Assertions.assertNotNull(referenceBeanManager.getById("helloService"));
    }

    /**
     * 设置Spring应用上下文。
     *
     * @param applicationContext Spring应用上下文
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code ConsumerConfiguration}。
     */
    @Configuration
    public static class ConsumerConfiguration {

        // Match and reuse 'helloService' reference bean definition in dubbo-provider.xml
        @DubboReference(group = "${myapp.group}")
        private HelloService helloService;
    }
}
