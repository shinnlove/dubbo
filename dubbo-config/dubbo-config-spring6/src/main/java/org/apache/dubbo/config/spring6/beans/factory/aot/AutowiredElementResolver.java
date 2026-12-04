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
package org.apache.dubbo.config.spring6.beans.factory.aot;

import javax.lang.model.element.Element;

import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.beans.factory.config.DependencyDescriptor;
import org.springframework.core.log.LogMessage;

/**
 * Spring 容器中的服务配置中的解析器。
 *
 * Base class for resolvers that support autowiring related to an
 * {@link Element}.
 */
abstract class AutowiredElementResolver {

    /** 日志记录器。 */
    private final Log logger = LogFactory.getLog(getClass());

    /**
     * 相关处理委托给 {@code beanFactory.registerDependentBean}。
     *
     * @param beanFactory Spring容器
     * @param beanName Bean名称
     */
    protected final void registerDependentBeans(
            ConfigurableBeanFactory beanFactory, String beanName, Set<String> autowiredBeanNames) {

        for (String autowiredBeanName : autowiredBeanNames) {
            if (beanFactory.containsBean(autowiredBeanName)) {
                beanFactory.registerDependentBean(autowiredBeanName, beanName);
            }
            logger.trace(LogMessage.format(
                    "Autowiring by type from bean name %s' to bean named '%s'", beanName, autowiredBeanName));
        }
    }

    /**
     * Spring 容器中的服务配置中的 {@code ShortcutDependencyDescriptor}。
     * 承接 {@code DependencyDescriptor} 的约定。主要处理入口为 {@code resolveShortcut}。
     *
     * {@link DependencyDescriptor} that supports shortcut bean resolution.
     */
    @SuppressWarnings("serial")
    static class ShortcutDependencyDescriptor extends DependencyDescriptor {

        private final String shortcut;

        /** 必填标志类型。 */
        private final Class<?> requiredType;

        /**
         * 构造时保存{@code shortcut}、必填标志类型。
         *
         * @param original 原始
         * @param requiredType 必填标志类型
         */
        public ShortcutDependencyDescriptor(DependencyDescriptor original, String shortcut, Class<?> requiredType) {
            super(original);
            this.shortcut = shortcut;
            this.requiredType = requiredType;
        }

        /**
         * 结果取自 {@code beanFactory.getBean(this.shortcut, this.requiredType)}。
         *
         * @param beanFactory Spring容器
         */
        @Override
        public Object resolveShortcut(BeanFactory beanFactory) {
            return beanFactory.getBean(this.shortcut, this.requiredType);
        }
    }
}
