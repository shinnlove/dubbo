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
package org.apache.dubbo.spring.boot.autoconfigure;

import org.apache.dubbo.config.spring.beans.factory.annotation.ReferenceAnnotationBeanPostProcessor;
import org.apache.dubbo.config.spring.beans.factory.annotation.ServiceAnnotationPostProcessor;
import org.apache.dubbo.config.spring.context.config.ConfigurationBeanBinder;
import org.apache.dubbo.config.spring.util.DubboBeanUtils;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.util.ClassUtils;

import static org.apache.dubbo.spring.boot.util.DubboUtils.BASE_PACKAGES_BEAN_NAME;
import static org.apache.dubbo.spring.boot.util.DubboUtils.RELAXED_DUBBO_CONFIG_BINDER_BEAN_NAME;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link org.apache.dubbo.spring.boot.autoconfigure.DubboRelaxedBinding2AutoConfiguration} 的测试。
 * 可从 {@code testBeans} 查看测试输入和断言。
 *
 * {@link DubboRelaxedBinding2AutoConfiguration} Test
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(
        classes = DubboRelaxedBinding2AutoConfigurationTest.class,
        properties = {"dubbo.scan.basePackages = org.apache.dubbo.spring.boot.autoconfigure"})
@EnableAutoConfiguration
@PropertySource(value = "classpath:/dubbo.properties")
class DubboRelaxedBinding2AutoConfigurationTest {

    /** 从测试用 Spring 容器注入的 {@code Set}。 */
    @Autowired
    @Qualifier(BASE_PACKAGES_BEAN_NAME)
    private Set<String> packagesToScan;

    /** 从测试用 Spring 容器注入的 {@code ConfigurationBeanBinder}。 */
    @Autowired
    @Qualifier(RELAXED_DUBBO_CONFIG_BINDER_BEAN_NAME)
    private ConfigurationBeanBinder dubboConfigBinder;

    /** 从测试用 Spring 容器注入的 {@code ObjectProvider}。 */
    @Autowired
    private ObjectProvider<ServiceAnnotationPostProcessor> serviceAnnotationPostProcessor;

    /** 从测试用 Spring 容器注入的 {@code Environment}。 */
    @Autowired
    private Environment environment;

    /** 从测试用 Spring 容器注入的 {@code Map}。 */
    @Autowired
    private Map<String, Environment> environments;

    /** 从测试用 Spring 容器注入的 {@code ApplicationContext}。 */
    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 验证 {@code environments.containsValue(environment)} 为真。
     */
    @Test
    void testBeans() {

        assertTrue(ClassUtils.isAssignableValue(BinderDubboConfigBinder.class, dubboConfigBinder));

        assertNotNull(serviceAnnotationPostProcessor);
        assertNotNull(serviceAnnotationPostProcessor.getIfAvailable());

        ReferenceAnnotationBeanPostProcessor referenceAnnotationBeanPostProcessor =
                DubboBeanUtils.getReferenceAnnotationBeanPostProcessor(applicationContext);
        assertNotNull(referenceAnnotationBeanPostProcessor);

        assertNotNull(environment);
        assertNotNull(environments);

        assertEquals(1, environments.size());

        assertTrue(environments.containsValue(environment));
    }
}
