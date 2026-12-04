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

import org.apache.dubbo.config.spring.aot.AotWithSpringDetector;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ClassPathBeanDefinitionScanner;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ResourceLoader;

import static org.springframework.context.annotation.AnnotationConfigUtils.registerAnnotationConfigProcessors;

/**
 * Spring 容器中的服务配置中的 {@code DubboClassPathBeanDefinitionScanner}。
 * 承接 {@code ClassPathBeanDefinitionScanner} 的约定。
 *
 * Dubbo {@link ClassPathBeanDefinitionScanner} that exposes some methods to be public.
 *
 * @see #doScan(String...)
 * @see #registerDefaultFilters()
 * @since 2.5.7
 */
public class DubboClassPathBeanDefinitionScanner extends ClassPathBeanDefinitionScanner {

    /**
     * Bean对象定义映射表的索引，映射类型为 {@code ConcurrentMap<String, Set<BeanDefinition>>}。
     *
     * key is package to scan, value is BeanDefinition
     */
    private final ConcurrentMap<String, Set<BeanDefinition>> beanDefinitionMap = new ConcurrentHashMap<>();

    /**
     * 使用注册中心、{@code useDefaultFilters}、配置环境 创建 {@code DubboClassPathBeanDefinitionScanner}。
     *
     * @param registry Spring Bean 定义注册表
     * @param environment 配置环境
     * @param resourceLoader 资源加载器
     */
    public DubboClassPathBeanDefinitionScanner(
            BeanDefinitionRegistry registry,
            boolean useDefaultFilters,
            Environment environment,
            ResourceLoader resourceLoader) {

        super(registry, useDefaultFilters);

        setEnvironment(environment);

        setResourceLoader(resourceLoader);

        if (!AotWithSpringDetector.useGeneratedArtifacts()) {
            registerAnnotationConfigProcessors(registry);
        }
    }

    /**
     * 沿用本类的构造流程，以 {@code registry, false, environment, resourceLoader} 作为委托参数。
     *
     * @param registry Spring Bean 定义注册表
     * @param environment 配置环境
     * @param resourceLoader 资源加载器
     */
    public DubboClassPathBeanDefinitionScanner(
            BeanDefinitionRegistry registry, Environment environment, ResourceLoader resourceLoader) {

        this(registry, false, environment, resourceLoader);
    }

    /**
     * 通过 {@code beanDefinitionMap} 记录键值映射。
     */
    @Override
    public Set<BeanDefinition> findCandidateComponents(String basePackage) {
        Set<BeanDefinition> beanDefinitions = beanDefinitionMap.get(basePackage);
        // if beanDefinitions size is null => scan
        if (Objects.isNull(beanDefinitions)) {
            beanDefinitions = super.findCandidateComponents(basePackage);
            beanDefinitionMap.put(basePackage, beanDefinitions);
        }
        return beanDefinitions;
    }
}
