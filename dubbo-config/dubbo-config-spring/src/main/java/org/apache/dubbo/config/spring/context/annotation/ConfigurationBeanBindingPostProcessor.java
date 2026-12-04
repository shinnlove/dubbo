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

import org.apache.dubbo.config.spring.context.config.ConfigurationBeanBinder;
import org.apache.dubbo.config.spring.context.config.ConfigurationBeanCustomizer;
import org.apache.dubbo.config.spring.context.config.DefaultConfigurationBeanBinder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.core.PriorityOrdered;

import static org.apache.dubbo.config.spring.context.annotation.ConfigurationBeanBindingRegistrar.ENABLE_CONFIGURATION_BINDING_CLASS;
import static org.apache.dubbo.config.spring.util.WrapperUtils.unwrap;
import static org.springframework.beans.factory.BeanFactoryUtils.beansOfTypeIncludingAncestors;
import static org.springframework.core.annotation.AnnotationAwareOrderComparator.sort;
import static org.springframework.util.ClassUtils.getUserClass;
import static org.springframework.util.ObjectUtils.nullSafeEquals;

/**
 * Spring 容器中的服务配置中的处理器。承接 {@code BeanPostProcessor} 的约定。
 *
 * The {@link BeanPostProcessor} class to bind the configuration bean
 *
 */
@SuppressWarnings("unchecked")
public class ConfigurationBeanBindingPostProcessor implements BeanPostProcessor, BeanFactoryAware, PriorityOrdered {

    /**
     * 字符串常量，取值为 {@code "configurationBeanBindingPostProcessor"}。
     *
     * The bean name of {@link ConfigurationBeanBindingPostProcessor}
     */
    public static final String BEAN_NAME = "configurationBeanBindingPostProcessor";

    /** 字符串常量，取值为 {@code "configurationProperties"}。 */
    static final String CONFIGURATION_PROPERTIES_ATTRIBUTE_NAME = "configurationProperties";

    /** 字符串常量，取值为 {@code "ignoreUnknownFields"}。 */
    static final String IGNORE_UNKNOWN_FIELDS_ATTRIBUTE_NAME = "ignoreUnknownFields";

    /** 字符串常量，取值为 {@code "ignoreInvalidFields"}。 */
    static final String IGNORE_INVALID_FIELDS_ATTRIBUTE_NAME = "ignoreInvalidFields";

    /** 在 {@link #bindConfigurationBean} 中通过 {@code isInfoEnabled} 访问的 {@code Log}。 */
    private final Log log = LogFactory.getLog(getClass());

    /** Spring容器。由 {@link #setBeanFactory} 更新的状态。 */
    private ConfigurableListableBeanFactory beanFactory = null;

    /** 由 {@link #setConfigurationBeanBinder} 更新，{@link #getConfigurationBeanBinder} 读取。 */
    private ConfigurationBeanBinder configurationBeanBinder = null;

    /** 由 {@link #setConfigurationBeanCustomizers} 更新，{@link #getConfigurationBeanCustomizers} 读取。 */
    private List<ConfigurationBeanCustomizer> configurationBeanCustomizers = null;

    /** 顺序。由 {@link #setOrder} 更新，{@link #getOrder} 读取。 */
    private int order = LOWEST_PRECEDENCE;

    /**
     * 内部调用 {@link #getNullableBeanDefinition}。
     *
     * @param bean Bean对象
     * @param beanName Bean名称
     */
    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {

        BeanDefinition beanDefinition = getNullableBeanDefinition(beanName);

        if (isConfigurationBean(bean, beanDefinition)) {
            bindConfigurationBean(bean, beanDefinition);
            customize(beanName, bean);
        }

        return bean;
    }

    /**
     * 返回路径中使用 {@code bean} 作为结果。
     *
     * @param bean Bean对象
     * @param beanName Bean名称
     */
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }

    /**
     * 设置顺序。
     *
     * Set the order for current instance
     *
     * @param order the order
     */
    public void setOrder(int order) {
        this.order = order;
    }

    /**
     * 内部调用 {@link #initConfigurationBeanBinder}。
     */
    public ConfigurationBeanBinder getConfigurationBeanBinder() {
        if (configurationBeanBinder == null) {
            initConfigurationBeanBinder();
        }
        return configurationBeanBinder;
    }

    /**
     * 将 {@code configurationBeanBinder} 保存到字段 {@code configurationBeanBinder}。
     */
    public void setConfigurationBeanBinder(ConfigurationBeanBinder configurationBeanBinder) {
        this.configurationBeanBinder = configurationBeanBinder;
    }

    /**
     * 内部调用 {@link #initBindConfigurationBeanCustomizers}。
     *
     * Get the {@link List} of {@link ConfigurationBeanCustomizer ConfigurationBeanCustomizers}
     *
     * @return non-null
     */
    public List<ConfigurationBeanCustomizer> getConfigurationBeanCustomizers() {
        if (configurationBeanCustomizers == null) {
            initBindConfigurationBeanCustomizers();
        }
        return configurationBeanCustomizers;
    }

    public void setConfigurationBeanCustomizers(Collection<ConfigurationBeanCustomizer> configurationBeanCustomizers) {
        List<ConfigurationBeanCustomizer> customizers =
                new ArrayList<ConfigurationBeanCustomizer>(configurationBeanCustomizers);
        sort(customizers);
        this.configurationBeanCustomizers = Collections.unmodifiableList(customizers);
    }

    /**
     * 相关处理委托给 {@code beanFactory.containsBeanDefinition}。
     *
     * @param beanName Bean名称
     */
    private BeanDefinition getNullableBeanDefinition(String beanName) {
        return beanFactory.containsBeanDefinition(beanName) ? beanFactory.getBeanDefinition(beanName) : null;
    }

    /**
     * 判断配置Bean对象条件是否成立。其中读取Bean对象类名称的步骤交给 {@link #getBeanClassName}。
     *
     * @param bean Bean对象
     * @param beanDefinition Bean定义
     * @return 条件是否成立
     */
    private boolean isConfigurationBean(Object bean, BeanDefinition beanDefinition) {
        return beanDefinition != null
                && ENABLE_CONFIGURATION_BINDING_CLASS.equals(beanDefinition.getSource())
                && nullSafeEquals(getBeanClassName(bean), beanDefinition.getBeanClassName());
    }

    /**
     * 读取Bean对象类名称。结果取自 {@code getUserClass(bean.getClass()).getName()}。
     *
     * @param bean Bean对象
     * @return Bean对象类名称
     */
    private String getBeanClassName(Object bean) {
        return getUserClass(bean.getClass()).getName();
    }

    /**
     * 绑定配置Bean对象。其中读取配置属性集合的步骤交给 {@link #getConfigurationProperties}。
     *
     * @param configurationBean 配置Bean对象
     * @param beanDefinition Bean定义
     */
    private void bindConfigurationBean(Object configurationBean, BeanDefinition beanDefinition) {

        Map<String, Object> configurationProperties = getConfigurationProperties(beanDefinition);

        boolean ignoreUnknownFields = getIgnoreUnknownFields(beanDefinition);

        boolean ignoreInvalidFields = getIgnoreInvalidFields(beanDefinition);

        getConfigurationBeanBinder()
                .bind(configurationProperties, ignoreUnknownFields, ignoreInvalidFields, configurationBean);

        if (log.isInfoEnabled()) {
            log.info("The configuration bean [" + configurationBean + "] have been binding by the "
                    + "configuration properties [" + configurationProperties + "]");
        }
    }

    /**
     * 内部调用 {@link #defaultConfigurationBeanBinder}。
     */
    private void initConfigurationBeanBinder() {
        if (configurationBeanBinder == null) {
            try {
                configurationBeanBinder = beanFactory.getBean(ConfigurationBeanBinder.class);
            } catch (BeansException ignored) {
                if (log.isInfoEnabled()) {
                    log.info("configurationBeanBinder Bean can't be found in ApplicationContext.");
                }
                // Use Default implementation
                configurationBeanBinder = defaultConfigurationBeanBinder();
            }
        }
    }

    /**
     * 内部调用 {@link #setConfigurationBeanCustomizers}。
     */
    private void initBindConfigurationBeanCustomizers() {
        Collection<ConfigurationBeanCustomizer> customizers = beansOfTypeIncludingAncestors(
                        beanFactory, ConfigurationBeanCustomizer.class)
                .values();
        setConfigurationBeanCustomizers(customizers);
    }

    /**
     * 内部调用 {@link #getConfigurationBeanCustomizers}。
     *
     * @param beanName Bean名称
     * @param configurationBean 配置Bean对象
     */
    private void customize(String beanName, Object configurationBean) {
        for (ConfigurationBeanCustomizer customizer : getConfigurationBeanCustomizers()) {
            customizer.customize(beanName, configurationBean);
        }
    }

    /**
     * 新建并返回 {@code DefaultConfigurationBeanBinder}。
     *
     * Create {@link ConfigurationBeanBinder} instance.
     *
     * @return {@link DefaultConfigurationBeanBinder}
     */
    private ConfigurationBeanBinder defaultConfigurationBeanBinder() {
        return new DefaultConfigurationBeanBinder();
    }

    /**
     * 初始化Bean对象元数据属性集合。相关处理委托给 {@code beanDefinition.setAttribute}。
     *
     * @param beanDefinition Bean定义
     * @param configurationProperties 配置属性集合
     */
    static void initBeanMetadataAttributes(
            AbstractBeanDefinition beanDefinition,
            Map<String, Object> configurationProperties,
            boolean ignoreUnknownFields,
            boolean ignoreInvalidFields) {
        beanDefinition.setAttribute(CONFIGURATION_PROPERTIES_ATTRIBUTE_NAME, configurationProperties);
        beanDefinition.setAttribute(IGNORE_UNKNOWN_FIELDS_ATTRIBUTE_NAME, ignoreUnknownFields);
        beanDefinition.setAttribute(IGNORE_INVALID_FIELDS_ATTRIBUTE_NAME, ignoreInvalidFields);
    }

    /**
     * 读取属性。相关处理委托给 {@code beanDefinition.getAttribute}。
     *
     * @param beanDefinition Bean定义
     * @param attributeName 属性名称
     * @return 属性
     */
    private static <T> T getAttribute(BeanDefinition beanDefinition, String attributeName) {
        return (T) beanDefinition.getAttribute(attributeName);
    }

    /**
     * 读取配置属性集合。
     * 结果取自 {@code getAttribute(beanDefinition, CONFIGURATION_PROPERTIES_ATTRIBUTE_NAME)}。
     *
     * @param beanDefinition Bean定义
     * @return 配置属性集合
     */
    private static Map<String, Object> getConfigurationProperties(BeanDefinition beanDefinition) {
        return getAttribute(beanDefinition, CONFIGURATION_PROPERTIES_ATTRIBUTE_NAME);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code getAttribute(beanDefinition, IGNORE_UNKNOWN_FIELDS_ATTRIBUTE_NAME)}。
     *
     * @param beanDefinition Bean定义
     * @return 条件是否成立
     */
    private static boolean getIgnoreUnknownFields(BeanDefinition beanDefinition) {
        return getAttribute(beanDefinition, IGNORE_UNKNOWN_FIELDS_ATTRIBUTE_NAME);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code getAttribute(beanDefinition, IGNORE_INVALID_FIELDS_ATTRIBUTE_NAME)}。
     *
     * @param beanDefinition Bean定义
     * @return 条件是否成立
     */
    private static boolean getIgnoreInvalidFields(BeanDefinition beanDefinition) {
        return getAttribute(beanDefinition, IGNORE_INVALID_FIELDS_ATTRIBUTE_NAME);
    }

    /**
     * 将 {@code unwrap(beanFactory)} 保存到字段 {@code beanFactory}。
     *
     * @param beanFactory Spring容器
     */
    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = unwrap(beanFactory);
    }

    /**
     * 读取顺序。
     *
     * @return 顺序
     */
    @Override
    public int getOrder() {
        return order;
    }
}
