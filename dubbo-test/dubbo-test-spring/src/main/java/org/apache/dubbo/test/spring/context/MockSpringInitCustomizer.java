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
package org.apache.dubbo.test.spring.context;

import org.apache.dubbo.config.spring.context.DubboSpringInitContext;
import org.apache.dubbo.config.spring.context.DubboSpringInitCustomizer;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 在 Dubbo SPI 配置中以 {@code mock} 登记到 {@link org.apache.dubbo.config.spring.context.DubboSpringInitCustomizer}。
 * 所在模块负责测试基础设施。
 */
public class MockSpringInitCustomizer implements DubboSpringInitCustomizer {

    /** 保存 {@link #getContexts} 返回的值。 */
    private List<DubboSpringInitContext> contexts = new ArrayList<>();

    /**
     * 通过 {@code this.contexts} 追加条目。
     *
     * @param context 上下文
     * @see org.apache.dubbo.config.spring.context.DubboSpringInitCustomizer#customize
     */
    @Override
    public void customize(DubboSpringInitContext context) {
        this.contexts.add(context);

        // register post-processor bean, expecting the bean is loaded and invoked by spring container
        AbstractBeanDefinition beanDefinition = BeanDefinitionBuilder.rootBeanDefinition(
                        CustomBeanFactoryPostProcessor.class)
                .getBeanDefinition();
        context.getRegistry().registerBeanDefinition(CustomBeanFactoryPostProcessor.class.getName(), beanDefinition);
    }

    /**
     * 返回字段 {@code contexts}。
     */
    public List<DubboSpringInitContext> getContexts() {
        return contexts;
    }

    /**
     * 测试基础设施中的处理器。承接 {@code BeanFactoryPostProcessor} 的约定。
     */
    private static class CustomBeanFactoryPostProcessor implements BeanFactoryPostProcessor {
        /** Spring容器。由 {@link #postProcessBeanFactory} 更新的状态。 */
        private ConfigurableListableBeanFactory beanFactory;

        /**
         * 设置Spring容器。
         *
         * @param beanFactory Spring容器
         */
        @Override
        public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
            this.beanFactory = beanFactory;
        }
    }

    /**
     * 相关处理委托给 {@code FrameworkModel.defaultModel}。
     *
     * @param applicationContext Spring应用上下文
     */
    public static void checkCustomizer(ConfigurableApplicationContext applicationContext) {
        Set<DubboSpringInitCustomizer> customizers = FrameworkModel.defaultModel()
                .getExtensionLoader(DubboSpringInitCustomizer.class)
                .getSupportedExtensionInstances();

        MockSpringInitCustomizer mockCustomizer = null;
        for (DubboSpringInitCustomizer customizer : customizers) {
            if (customizer instanceof MockSpringInitCustomizer) {
                mockCustomizer = (MockSpringInitCustomizer) customizer;
                break;
            }
        }
        Assertions.assertNotNull(mockCustomizer);

        // check applicationContext
        boolean foundInitContext = false;
        List<DubboSpringInitContext> contexts = mockCustomizer.getContexts();
        for (DubboSpringInitContext initializationContext : contexts) {
            if (initializationContext.getRegistry() == applicationContext.getBeanFactory()) {
                foundInitContext = true;
                break;
            }
        }
        Assertions.assertEquals(true, foundInitContext);

        // expect CustomBeanFactoryPostProcessor is loaded and invoked
        CustomBeanFactoryPostProcessor customBeanFactoryPostProcessor =
                applicationContext.getBean(CustomBeanFactoryPostProcessor.class);
        Assertions.assertEquals(applicationContext.getBeanFactory(), customBeanFactoryPostProcessor.beanFactory);
    }
}
