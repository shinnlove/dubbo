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
package org.apache.dubbo.config.spring.beans.factory.annotation;

import org.apache.dubbo.config.annotation.Reference;
import org.apache.dubbo.config.annotation.Service;
import org.apache.dubbo.config.spring.ReferenceBean;
import org.apache.dubbo.config.spring.ServiceBean;
import org.apache.dubbo.config.spring.util.AnnotationUtils;

import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import static org.apache.dubbo.config.spring.util.DubboAnnotationUtils.resolveInterfaceName;
import static org.springframework.core.annotation.AnnotationUtils.getAnnotationAttributes;

/**
 * Spring 容器中的服务配置中的构建器。处理入口为 {@code create}。
 *
 * Dubbo {@link Service @Service} Bean Builder
 *
 * @see Service
 * @see Reference
 * @see ServiceBean
 * @see ReferenceBean
 * @since 2.6.5
 */
public class ServiceBeanNameBuilder {

    private static final String SEPARATOR = ":";

    // Required
    /** 接口类名称。 */
    private final String interfaceClassName;

    /** 配置环境。 */
    private final Environment environment;

    // Optional
    /** 版本。由 {@link #version} 更新的状态。 */
    private String version;

    /** 分组。由 {@link #group} 更新的状态。 */
    private String group;

    /**
     * 沿用本类的构造流程，以 {@code interfaceClass.getName(), environment} 作为委托参数。
     *
     * @param interfaceClass 服务接口类型
     * @param environment 配置环境
     */
    private ServiceBeanNameBuilder(Class<?> interfaceClass, Environment environment) {
        this(interfaceClass.getName(), environment);
    }

    /**
     * 构造时保存接口类名称、配置环境。
     *
     * @param interfaceClassName 接口类名称
     * @param environment 配置环境
     */
    private ServiceBeanNameBuilder(String interfaceClassName, Environment environment) {
        this.interfaceClassName = interfaceClassName;
        this.environment = environment;
    }

    /**
     * 使用属性集合、默认接口类、配置环境 创建 {@code ServiceBeanNameBuilder}。
     *
     * @param attributes 属性集合
     * @param defaultInterfaceClass 默认接口类
     * @param environment 配置环境
     */
    private ServiceBeanNameBuilder(
            AnnotationAttributes attributes, Class<?> defaultInterfaceClass, Environment environment) {
        this(resolveInterfaceName(attributes, defaultInterfaceClass), environment);
        this.group(AnnotationUtils.getAttribute(attributes, "group"));
        this.version(AnnotationUtils.getAttribute(attributes, "version"));
    }

    /**
     * 新建并返回 {@code ServiceBeanNameBuilder}。
     *
     * @param attributes
     * @param defaultInterfaceClass
     * @param environment
     * @return
     * @since 2.7.3
     */
    public static ServiceBeanNameBuilder create(
            AnnotationAttributes attributes, Class<?> defaultInterfaceClass, Environment environment) {
        return new ServiceBeanNameBuilder(attributes, defaultInterfaceClass, environment);
    }

    /**
     * 新建并返回 {@code ServiceBeanNameBuilder}。
     *
     * @param interfaceClass 服务接口类型
     * @param environment 配置环境
     */
    public static ServiceBeanNameBuilder create(Class<?> interfaceClass, Environment environment) {
        return new ServiceBeanNameBuilder(interfaceClass, environment);
    }

    /**
     * 新建并返回 {@code ServiceBeanNameBuilder}。
     *
     * @param interfaceClass 服务接口类型
     * @param environment 配置环境
     */
    public static ServiceBeanNameBuilder create(String interfaceClass, Environment environment) {
        return new ServiceBeanNameBuilder(interfaceClass, environment);
    }

    public static ServiceBeanNameBuilder create(Service service, Class<?> interfaceClass, Environment environment) {
        return create(getAnnotationAttributes(service, false, false), interfaceClass, environment);
    }

    public static ServiceBeanNameBuilder create(Reference reference, Class<?> interfaceClass, Environment environment) {
        return create(getAnnotationAttributes(reference, false, false), interfaceClass, environment);
    }

    /**
     * 相关处理委托给 {@code builder.append}。
     *
     * @param builder 构建器
     * @param value 值
     */
    private static void append(StringBuilder builder, String value) {
        builder.append(SEPARATOR);
        if (StringUtils.hasText(value)) {
            builder.append(value);
        }
    }

    /**
     * 设置分组。返回当前对象以便连续配置。
     *
     * @param group 分组
     */
    public ServiceBeanNameBuilder group(String group) {
        this.group = group;
        return this;
    }

    /**
     * 设置版本。返回当前对象以便连续配置。
     *
     * @param version 版本
     */
    public ServiceBeanNameBuilder version(String version) {
        this.version = version;
        return this;
    }

    /**
     * 内部调用 {@link #append}。
     */
    public String build() {
        StringBuilder beanNameBuilder = new StringBuilder("ServiceBean");
        // Required
        append(beanNameBuilder, interfaceClassName);
        // Optional
        append(beanNameBuilder, version);
        append(beanNameBuilder, group);
        // Build and remove last ":"
        String rawBeanName = beanNameBuilder.toString();
        // Resolve placeholders
        return environment.resolvePlaceholders(rawBeanName);
    }
}
