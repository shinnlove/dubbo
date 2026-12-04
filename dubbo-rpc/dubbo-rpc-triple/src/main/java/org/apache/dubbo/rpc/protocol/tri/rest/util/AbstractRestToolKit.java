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
package org.apache.dubbo.rpc.protocol.tri.rest.util;

import org.apache.dubbo.common.utils.AnnotationUtils;
import org.apache.dubbo.common.utils.DefaultParameterNameReader;
import org.apache.dubbo.common.utils.ParameterNameReader;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.rest.Messages;
import org.apache.dubbo.rpc.protocol.tri.rest.RestException;
import org.apache.dubbo.rpc.protocol.tri.rest.argument.CompositeArgumentResolver;
import org.apache.dubbo.rpc.protocol.tri.rest.argument.GeneralTypeConverter;
import org.apache.dubbo.rpc.protocol.tri.rest.argument.TypeConverter;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.NamedValueMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;

import javax.annotation.Nullable;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Triple 协议调用中的 {@code AbstractRestToolKit}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit} 的约定。
 * 主要处理入口为 {@code resolvePlaceholders}。
 */
public abstract class AbstractRestToolKit implements RestToolKit {

    /** 框架作用域模型。 */
    protected final FrameworkModel frameworkModel;

    /** 类型转换器。 */
    protected final TypeConverter typeConverter;

    /** 参数名称读取器。 */
    protected final ParameterNameReader parameterNameReader;

    /** 实参解析器。 */
    protected final CompositeArgumentResolver argumentResolver;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public AbstractRestToolKit(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
        typeConverter = frameworkModel.getOrRegisterBean(GeneralTypeConverter.class);
        parameterNameReader = frameworkModel.getOrRegisterBean(DefaultParameterNameReader.class);
        argumentResolver = frameworkModel.getOrRegisterBean(CompositeArgumentResolver.class);
    }

    /**
     * 相关处理委托给 {@code RestUtils.replacePlaceholder}。
     *
     * @param text 文本
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#resolvePlaceholders
     */
    @Override
    public String resolvePlaceholders(String text) {
        return RestUtils.replacePlaceholder(text, k -> frameworkModel
                .defaultApplication()
                .modelEnvironment()
                .getConfiguration()
                .getString(k));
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
        Object target = typeConverter.convert(value, parameter.getGenericType());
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
    @Nullable
    @Override
    public String[] getParameterNames(Constructor<?> ctor) {
        return parameterNameReader.readParameterNames(ctor);
    }

    /**
     * 读取属性集合。结果取自 {@code AnnotationUtils.getAttributes(annotation, false)}。
     *
     * @param annotation 注解
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#getAttributes
     */
    @Override
    public Map<String, Object> getAttributes(AnnotatedElement element, Annotation annotation) {
        return AnnotationUtils.getAttributes(annotation, false);
    }
}
