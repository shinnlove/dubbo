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
package org.apache.dubbo.rpc.protocol.tri.rest.support.spring;

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.DefaultParameterNameReader;
import org.apache.dubbo.common.utils.ParameterNameReader;
import org.apache.dubbo.config.spring.extension.SpringExtensionInjector;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.rest.Messages;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;
import org.apache.dubbo.rpc.protocol.tri.rest.RestException;
import org.apache.dubbo.rpc.protocol.tri.rest.argument.CompositeArgumentResolver;
import org.apache.dubbo.rpc.protocol.tri.rest.argument.GeneralTypeConverter;
import org.apache.dubbo.rpc.protocol.tri.rest.argument.TypeConverter;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.MethodParameterMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.NamedValueMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.TypeDescriptor;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.util.PropertyPlaceholderHelper;

/**
 * Spring 风格的 REST 接口适配中的 {@code SpringRestToolKit}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit} 的约定。
 * 主要处理入口为 {@code resolvePlaceholders}。
 */
final class SpringRestToolKit implements RestToolKit {

    /** 记录 SpringRestToolKit 的运行日志。 */
    private static final Logger LOGGER = LoggerFactory.getLogger(SpringRestToolKit.class);

    /** 缓存的索引，映射类型为 {@code Map<MethodParameterMeta, TypeDescriptor>}。 */
    private final Map<MethodParameterMeta, TypeDescriptor> cache = CollectionUtils.newConcurrentHashMap();

    /** Spring容器。 */
    private final ConfigurableBeanFactory beanFactory;

    /** 在 {@link #resolvePlaceholders} 中通过 {@code replacePlaceholders} 访问的 {@code PropertyPlaceholderHelper}。 */
    private final PropertyPlaceholderHelper placeholderHelper;

    /** 配置。 */
    private final ConfigurationWrapper configuration;

    /** 在 {@link #convert} 中通过 {@code canConvert} 访问的 {@code ConversionService}。 */
    private final ConversionService conversionService;

    /** 类型转换器。 */
    private final TypeConverter typeConverter;

    /** 在 {@link #bind} 中通过 {@code bind} 访问的 {@code BeanArgumentBinder}。 */
    private final BeanArgumentBinder argumentBinder;

    /** 参数名称读取器。 */
    private final ParameterNameReader parameterNameReader;

    /** 实参解析器。 */
    private final CompositeArgumentResolver argumentResolver;

    /**
     * 使用框架作用域模型 创建 {@code SpringRestToolKit}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public SpringRestToolKit(FrameworkModel frameworkModel) {
        ApplicationModel applicationModel = frameworkModel.defaultApplication();
        SpringExtensionInjector injector = SpringExtensionInjector.get(applicationModel);
        ApplicationContext context = injector.getContext();
        if (context instanceof ConfigurableApplicationContext) {
            beanFactory = ((ConfigurableApplicationContext) context).getBeanFactory();
            placeholderHelper = null;
            configuration = null;
        } else {
            beanFactory = null;
            placeholderHelper = new PropertyPlaceholderHelper("${", "}", ":", true);
            configuration = new ConfigurationWrapper(applicationModel);
        }
        if (context != null && context.containsBean("mvcConversionService")) {
            conversionService = context.getBean("mvcConversionService", ConversionService.class);
        } else {
            conversionService = DefaultConversionService.getSharedInstance();
        }
        typeConverter = frameworkModel.getOrRegisterBean(GeneralTypeConverter.class);
        parameterNameReader = frameworkModel.getOrRegisterBean(DefaultParameterNameReader.class);
        argumentResolver = frameworkModel.getOrRegisterBean(CompositeArgumentResolver.class);
        argumentBinder = new BeanArgumentBinder(argumentResolver, conversionService);
    }

    /**
     * 返回路径中使用 {@code RestConstants.DIALECT_SPRING_MVC} 作为结果。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#getDialect
     */
    @Override
    public int getDialect() {
        return RestConstants.DIALECT_SPRING_MVC;
    }

    /**
     * {@code !RestUtils.hasPlaceholder(text)} 成立时返回 {@code text}。
     * 相关处理委托给 {@code RestUtils.hasPlaceholder}。
     *
     * @param text 文本
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#resolvePlaceholders
     */
    @Override
    public String resolvePlaceholders(String text) {
        if (!RestUtils.hasPlaceholder(text)) {
            return text;
        }
        if (beanFactory != null) {
            return beanFactory.resolveEmbeddedValue(text);
        }
        return placeholderHelper.replacePlaceholders(text, configuration);
    }

    /**
     * {@code target == null && value != null} 成立时抛出 {@code RestException}。
     * 相关处理委托给 {@code typeConverter.convert}。
     *
     * @param value 值
     * @param parameter 参数
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#convert
     */
    @Override
    public Object convert(Object value, ParameterMeta parameter) {
        boolean tried = false;
        if (value instanceof Collection || value instanceof Map) {
            tried = true;
            Object target = typeConverter.convert(value, parameter.getGenericType());
            if (target != null) {
                return target;
            }
        }
        if (parameter instanceof MethodParameterMeta) {
            TypeDescriptor targetType = cache.computeIfAbsent(
                    (MethodParameterMeta) parameter,
                    k -> new TypeDescriptor(new MethodParameter(k.getMethod(), k.getIndex())));
            TypeDescriptor sourceType = TypeDescriptor.forObject(value);
            if (conversionService.canConvert(sourceType, targetType)) {
                try {
                    return conversionService.convert(value, sourceType, targetType);
                } catch (Throwable t) {
                    LOGGER.debug(
                            "Spring convert value '{}' from type [{}] to type [{}] failed",
                            value,
                            value.getClass(),
                            parameter.getGenericType(),
                            t);
                }
            }
        }
        Object target = tried ? null : typeConverter.convert(value, parameter.getGenericType());
        if (target == null && value != null) {
            throw new RestException(
                    Messages.ARGUMENT_CONVERT_ERROR,
                    parameter.getName(),
                    value,
                    value.getClass(),
                    parameter.getGenericType());
        }
        return target;
    }

    /**
     * 结果取自 {@code argumentBinder.bind(parameter, request, response)}。
     *
     * @param parameter 参数
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#bind
     */
    @Override
    public Object bind(ParameterMeta parameter, HttpRequest request, HttpResponse response) {
        return argumentBinder.bind(parameter, request, response);
    }

    /**
     * 结果取自 {@code argumentResolver.getNamedValueMeta(parameter)}。
     *
     * @param parameter 参数
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#getNamedValueMeta
     */
    @Override
    public NamedValueMeta getNamedValueMeta(ParameterMeta parameter) {
        return argumentResolver.getNamedValueMeta(parameter);
    }

    /**
     * 读取参数名称集合。结果取自 {@code parameterNameReader.readParameterNames(method)}。
     *
     * @param method 方法
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#getParameterNames(java.lang.reflect.Method)
     */
    @Override
    public String[] getParameterNames(Method method) {
        return parameterNameReader.readParameterNames(method);
    }

    /**
     * 读取参数名称集合。结果取自 {@code parameterNameReader.readParameterNames(ctor)}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#getParameterNames(java.lang.reflect.Constructor)
     */
    @Override
    public String[] getParameterNames(Constructor<?> ctor) {
        return parameterNameReader.readParameterNames(ctor);
    }

    /**
     * 读取属性集合。
     * 相关处理委托给 {@code AnnotatedElementUtils.getMergedAnnotationAttributes}。
     *
     * @param annotation 注解
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#getAttributes
     */
    @Override
    public Map<String, Object> getAttributes(AnnotatedElement element, Annotation annotation) {
        return AnnotatedElementUtils.getMergedAnnotationAttributes(element, annotation.annotationType());
    }
}
