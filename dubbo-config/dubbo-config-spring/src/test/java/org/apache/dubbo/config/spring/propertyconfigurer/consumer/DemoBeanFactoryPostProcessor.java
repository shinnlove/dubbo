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
package org.apache.dubbo.config.spring.propertyconfigurer.consumer;

import org.apache.dubbo.config.spring.api.HelloService;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.core.PriorityOrdered;

/**
 * 测试使用的 {@code DemoBeanFactoryPostProcessor}，以 {@code BeanFactoryPostProcessor} 作为协作契约。
 */
public class DemoBeanFactoryPostProcessor implements BeanFactoryPostProcessor, PriorityOrdered {

    private HelloService demoService;

    /**
     * 构造时保存{@code demoService}。
     */
    public DemoBeanFactoryPostProcessor(HelloService demoService) {
        this.demoService = demoService;
    }

    /**
     * {@code demoService}为空时抛出 {@code IllegalStateException}。
     *
     * @param beanFactory Spring容器
     */
    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        if (demoService == null) {
            throw new IllegalStateException("demoService is not injected");
        }
    }

    /**
     * 读取顺序。
     *
     * call before PropertyPlaceholderConfigurer
     *
     * @return 顺序
     */
    @Override
    public int getOrder() {
        return HIGHEST_PRECEDENCE;
    }
}
