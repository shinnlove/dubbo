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
package org.apache.dubbo.config.spring.reference;

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.config.AbstractConfig;
import org.apache.dubbo.config.ArgumentConfig;
import org.apache.dubbo.config.ConsumerConfig;
import org.apache.dubbo.config.MethodConfig;
import org.apache.dubbo.config.ModuleConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.ReferenceConfig;
import org.apache.dubbo.config.annotation.Argument;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.Method;
import org.apache.dubbo.config.spring.beans.factory.annotation.AnnotationPropertyValuesAdapter;
import org.apache.dubbo.config.spring.util.AnnotationUtils;
import org.apache.dubbo.config.spring.util.DubboAnnotationUtils;
import org.apache.dubbo.config.spring.util.DubboBeanUtils;
import org.apache.dubbo.config.spring.util.ObjectUtils;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.Map;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.context.ApplicationContext;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.validation.DataBinder;

/**
 * 保存Spring 容器中的服务配置所需的属性集合、Spring应用上下文、类加载器。相关操作从 {@code build} 进入。
 *
 * {@link ReferenceConfig} Creator for @{@link DubboReference}
 *
 * @since 3.0
 */
public class ReferenceCreator {

    // Ignore those fields
    static final String[] IGNORE_FIELD_NAMES =
            ObjectUtils.of("application", "module", "consumer", "monitor", "registry", "interfaceClass");

    /** 字符串常量，取值为 {@code "onreturn"}。 */
    private static final String ONRETURN = "onreturn";

    /** 字符串常量，取值为 {@code "onthrow"}。 */
    private static final String ONTHROW = "onthrow";

    /** 字符串常量，取值为 {@code "oninvoke"}。 */
    private static final String ONINVOKE = "oninvoke";

    /** 字符串常量，取值为 {@code "isReturn"}。 */
    private static final String ISRETURN = "isReturn";

    /** 字符串常量，取值为 {@code "Method"}。 */
    private static final String METHOD = "Method";

    /** 记录 ReferenceCreator 的运行日志。 */
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    protected final Map<String, Object> attributes;

    /** Spring应用上下文。 */
    protected final ApplicationContext applicationContext;

    /** 类加载器。 */
    protected final ClassLoader classLoader;

    /** 默认接口类。由 {@link #defaultInterfaceClass} 更新的状态。 */
    protected Class<?> defaultInterfaceClass;

    /** 模块作用域模型。 */
    private final ModuleModel moduleModel;

    /**
     * 构造时保存属性集合、Spring应用上下文。
     *
     * @param attributes 属性集合
     * @param applicationContext Spring应用上下文
     */
    private ReferenceCreator(Map<String, Object> attributes, ApplicationContext applicationContext) {
        Assert.notNull(attributes, "The Annotation attributes must not be null!");
        Assert.notNull(applicationContext, "The ApplicationContext must not be null!");
        this.attributes = attributes;
        this.applicationContext = applicationContext;
        this.classLoader = applicationContext.getClassLoader() != null
                ? applicationContext.getClassLoader()
                : Thread.currentThread().getContextClassLoader();
        moduleModel = DubboBeanUtils.getModuleModel(applicationContext);
        Assert.notNull(moduleModel, "ModuleModel not found in Spring ApplicationContext");
    }

    /**
     * 内部调用 {@link #configureBean}。
     */
    public final ReferenceConfig build() throws Exception {

        ReferenceConfig configBean = new ReferenceConfig();

        configureBean(configBean);

        if (logger.isInfoEnabled()) {
            logger.info("The configBean[type:" + configBean.getClass().getSimpleName() + "<"
                    + defaultInterfaceClass.getTypeName() + ">" + "] has been built.");
        }

        return configBean;
    }

    /**
     * 内部调用 {@link #populateBean}。
     *
     * @param referenceConfig 消费者引用配置
     */
    protected void configureBean(ReferenceConfig referenceConfig) throws Exception {

        populateBean(referenceConfig);

        configureMonitorConfig(referenceConfig);

        configureModuleConfig(referenceConfig);

        configureConsumerConfig(referenceConfig);
    }

    /**
     * 其中读取配置的步骤交给 {@link #getConfig}。
     *
     * @param configBean 配置Bean对象
     */
    private void configureMonitorConfig(ReferenceConfig configBean) {
        String monitorConfigId = AnnotationUtils.getAttribute(attributes, "monitor");
        if (StringUtils.hasText(monitorConfigId)) {
            MonitorConfig monitorConfig = getConfig(monitorConfigId, MonitorConfig.class);
            configBean.setMonitor(monitorConfig);
        }
    }

    /**
     * 其中读取配置的步骤交给 {@link #getConfig}。
     *
     * @param configBean 配置Bean对象
     */
    private void configureModuleConfig(ReferenceConfig configBean) {
        String moduleConfigId = AnnotationUtils.getAttribute(attributes, "module");
        if (StringUtils.hasText(moduleConfigId)) {
            ModuleConfig moduleConfig = getConfig(moduleConfigId, ModuleConfig.class);
            configBean.setModule(moduleConfig);
        }
    }

    /**
     * 其中读取配置的步骤交给 {@link #getConfig}。
     *
     * @param referenceBean 服务引用Bean对象
     */
    private void configureConsumerConfig(ReferenceConfig<?> referenceBean) {
        ConsumerConfig consumerConfig = null;
        Object consumer = AnnotationUtils.getAttribute(attributes, "consumer");
        if (consumer != null) {
            if (consumer instanceof String) {
                consumerConfig = getConfig((String) consumer, ConsumerConfig.class);
            } else if (consumer instanceof ConsumerConfig) {
                consumerConfig = (ConsumerConfig) consumer;
            } else {
                throw new IllegalArgumentException("Unexpected 'consumer' attribute value: " + consumer);
            }
            referenceBean.setConsumer(consumerConfig);
        }
    }

    /**
     * 读取配置。配置为空时抛出 {@code IllegalArgumentException}。
     *
     * @param configType 配置类型
     * @return 配置
     */
    private <T extends AbstractConfig> T getConfig(String configIdOrName, Class<T> configType) {
        // 1. find in ModuleConfigManager
        T config = moduleModel
                .getConfigManager()
                .getConfig(configType, configIdOrName)
                .orElse(null);
        if (config == null) {
            // 2. find in Spring ApplicationContext
            if (applicationContext.containsBean(configIdOrName)) {
                config = applicationContext.getBean(configIdOrName, configType);
            }
        }
        if (config == null) {
            throw new IllegalArgumentException(configType.getSimpleName() + " not found: " + configIdOrName);
        }
        return config;
    }

    /**
     * 相关处理委托给 {@code dataBinder.registerCustomEditor}。
     *
     * @param referenceConfig 消费者引用配置
     */
    protected void populateBean(ReferenceConfig referenceConfig) {
        Assert.notNull(defaultInterfaceClass, "The default interface class cannot be empty!");
        // convert attributes, e.g. interface, registry
        ReferenceBeanSupport.convertReferenceProps(attributes, defaultInterfaceClass);

        DataBinder dataBinder = new DataBinder(referenceConfig);
        // Register CustomEditors for special fields
        dataBinder.registerCustomEditor(String.class, "filter", new StringTrimmerEditor(true));
        dataBinder.registerCustomEditor(String.class, "listener", new StringTrimmerEditor(true));

        DefaultConversionService conversionService = new DefaultConversionService();

        // convert String[] to Map (such as @Method.parameters())
        conversionService.addConverter(String[].class, Map.class, DubboAnnotationUtils::convertParameters);

        // convert Map to MethodConfig
        conversionService.addConverter(
                Map.class, MethodConfig.class, source -> createMethodConfig(source, conversionService));

        // convert @Method to MethodConfig
        conversionService.addConverter(Method.class, MethodConfig.class, source -> {
            Map<String, Object> methodAttributes = AnnotationUtils.getAnnotationAttributes(source, true);
            return createMethodConfig(methodAttributes, conversionService);
        });

        // convert Map to ArgumentConfig
        conversionService.addConverter(Map.class, ArgumentConfig.class, source -> {
            ArgumentConfig argumentConfig = new ArgumentConfig();
            DataBinder argDataBinder = new DataBinder(argumentConfig);
            argDataBinder.setConversionService(conversionService);
            argDataBinder.bind(new AnnotationPropertyValuesAdapter(source, applicationContext.getEnvironment()));
            return argumentConfig;
        });

        // convert @Argument to ArgumentConfig
        conversionService.addConverter(Argument.class, ArgumentConfig.class, source -> {
            ArgumentConfig argumentConfig = new ArgumentConfig();
            DataBinder argDataBinder = new DataBinder(argumentConfig);
            argDataBinder.setConversionService(conversionService);
            argDataBinder.bind(new AnnotationPropertyValuesAdapter(source, applicationContext.getEnvironment()));
            return argumentConfig;
        });

        // Bind annotation attributes
        dataBinder.setConversionService(conversionService);
        dataBinder.bind(new AnnotationPropertyValuesAdapter(
                attributes, applicationContext.getEnvironment(), IGNORE_FIELD_NAMES));
    }

    /**
     * 创建方法配置。通过 {@code methodAttributes} 记录键值映射。
     *
     * @param methodAttributes 方法属性集合
     */
    private MethodConfig createMethodConfig(
            Map<String, Object> methodAttributes, DefaultConversionService conversionService) {
        String[] callbacks = new String[] {ONINVOKE, ONRETURN, ONTHROW};
        for (String callbackName : callbacks) {
            Object value = methodAttributes.get(callbackName);
            if (value instanceof String) {
                // parse callback: beanName.methodName
                String strValue = (String) value;
                int index = strValue.lastIndexOf(".");
                if (index != -1) {
                    String beanName = strValue.substring(0, index);
                    String methodName = strValue.substring(index + 1);
                    methodAttributes.put(callbackName, applicationContext.getBean(beanName));
                    methodAttributes.put(callbackName + METHOD, methodName);
                } else {
                    methodAttributes.put(callbackName, applicationContext.getBean(strValue));
                }
            }
        }

        MethodConfig methodConfig = new MethodConfig();
        DataBinder mcDataBinder = new DataBinder(methodConfig);
        methodConfig.setReturn((Boolean) methodAttributes.get(ISRETURN));
        mcDataBinder.setConversionService(conversionService);
        AnnotationPropertyValuesAdapter propertyValues =
                new AnnotationPropertyValuesAdapter(methodAttributes, applicationContext.getEnvironment());
        mcDataBinder.bind(propertyValues);
        return methodConfig;
    }

    /**
     * 新建并返回 {@code ReferenceCreator}。
     *
     * @param attributes 属性集合
     * @param applicationContext Spring应用上下文
     */
    public static ReferenceCreator create(Map<String, Object> attributes, ApplicationContext applicationContext) {
        return new ReferenceCreator(attributes, applicationContext);
    }

    /**
     * 将 {@code interfaceClass} 保存到字段 {@code defaultInterfaceClass}。返回当前对象以便连续配置。
     *
     * @param interfaceClass 服务接口类型
     */
    public ReferenceCreator defaultInterfaceClass(Class<?> interfaceClass) {
        this.defaultInterfaceClass = interfaceClass;
        return this;
    }
}
