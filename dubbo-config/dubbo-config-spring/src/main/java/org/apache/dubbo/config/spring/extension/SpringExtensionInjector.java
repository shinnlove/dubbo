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

import org.apache.dubbo.common.extension.ExtensionAccessor;
import org.apache.dubbo.common.extension.ExtensionInjector;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.common.utils.StringUtils;

import java.util.Arrays;

import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.context.ApplicationContext;

/**
 * 在 Dubbo SPI 配置中以 {@code spring} 登记到 {@link org.apache.dubbo.common.extension.ExtensionInjector}。
 * 所在模块负责Spring 容器中的服务配置。
 */
public class SpringExtensionInjector implements ExtensionInjector {

    /** 上下文。由 {@link #init} 更新，{@link #getContext} 读取。 */
    private ApplicationContext context;

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param context 上下文
     */
    @Deprecated
    public static void addApplicationContext(final ApplicationContext context) {}

    /**
     * 相关处理委托给 {@code extensionAccessor.getExtension}。
     */
    public static SpringExtensionInjector get(final ExtensionAccessor extensionAccessor) {
        return (SpringExtensionInjector) extensionAccessor.getExtension(ExtensionInjector.class, "spring");
    }

    /**
     * 读取上下文。
     *
     * @return 上下文
     */
    public ApplicationContext getContext() {
        return context;
    }

    /**
     * 设置上下文。
     *
     * @param context 上下文
     */
    public void init(final ApplicationContext context) {
        this.context = context;
    }

    /**
     * 读取实例。上下文为空时返回 {@code null}。
     *
     * @param type 类型
     * @param name 名称
     * @see org.apache.dubbo.common.extension.ExtensionInjector#getInstance
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T getInstance(Class<T> type, String name) {
        if (context == null) {
            // ignore if spring context is not bound
            return null;
        }

        // check @SPI annotation
        if (type.isInterface() && type.isAnnotationPresent(SPI.class)) {
            return null;
        }

        T bean = getOptionalBean(context, name, type);
        if (bean != null) {
            return bean;
        }

        // logger.warn("No spring extension (bean) named:" + name + ", try to find an extension (bean) of type " +
        // type.getName());
        return null;
    }

    /**
     * 读取可选值Bean对象。
     * {@code StringUtils.isEmpty(name)} 成立时返回 {@code getOptionalBeanByType(beanFactory, type)}。
     *
     * @param beanFactory Spring容器
     * @param name 名称
     * @param type 类型
     * @return 可选值Bean对象
     */
    private <T> T getOptionalBean(final ListableBeanFactory beanFactory, final String name, final Class<T> type) {
        if (StringUtils.isEmpty(name)) {
            return getOptionalBeanByType(beanFactory, type);
        }
        if (beanFactory.containsBean(name)) {
            return beanFactory.getBean(name, type);
        }
        return null;
    }

    /**
     * {@code beanNamesForType}为空时返回 {@code null}。
     * 相关处理委托给 {@code beanFactory.getBeanNamesForType}。
     *
     * @param beanFactory Spring容器
     * @param type 类型
     */
    private <T> T getOptionalBeanByType(final ListableBeanFactory beanFactory, final Class<T> type) {
        String[] beanNamesForType = beanFactory.getBeanNamesForType(type, true, false);
        if (beanNamesForType == null) {
            return null;
        }
        if (beanNamesForType.length > 1) {
            throw new IllegalStateException("Expect single but found " + beanNamesForType.length
                    + " beans in spring context: " + Arrays.toString(beanNamesForType));
        }
        return beanFactory.getBean(beanNamesForType[0], type);
    }
}
