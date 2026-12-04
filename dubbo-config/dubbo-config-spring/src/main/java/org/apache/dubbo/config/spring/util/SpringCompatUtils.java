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
package org.apache.dubbo.config.spring.util;

import org.apache.dubbo.config.spring.beans.factory.annotation.ReferenceAnnotationBeanPostProcessor;
import org.apache.dubbo.config.spring.beans.factory.annotation.ServiceAnnotationPostProcessor;
import org.apache.dubbo.config.spring.context.DubboInfraBeanRegisterPostProcessor;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.PropertyValue;
import org.springframework.beans.PropertyValues;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.TypedStringValue;
import org.springframework.core.type.MethodMetadata;
import org.springframework.core.type.StandardMethodMetadata;

/**
 * Spring 容器中的服务配置中的 {@code SpringCompatUtils}。
 * 可从 {@code getPropertyValue} 查看具体处理。
 *
 * Spring Compatibility Utils for spring 3.x/4.x/5.x/6.x
 */
public class SpringCompatUtils {

    /** 工厂方法元数据启用标志。保存 {@link #isFactoryMethodMetadataEnabled} 返回的值。 */
    private static volatile Boolean factoryMethodMetadataEnabled = null;

    /** 日志记录器。 */
    private static final Log logger = LogFactory.getLog(SpringCompatUtils.class);

    /**
     * 读取属性值。相关处理委托给 {@code pvs.getPropertyValue}。
     *
     * @param propertyName 属性名称
     * @return 属性值
     */
    public static <T> T getPropertyValue(PropertyValues pvs, String propertyName) {
        PropertyValue pv = pvs.getPropertyValue(propertyName);
        Object val = pv != null ? pv.getValue() : null;
        if (val instanceof TypedStringValue) {
            TypedStringValue typedString = (TypedStringValue) val;
            return (T) typedString.getValue();
        }
        return (T) val;
    }

    /**
     * 判断工厂方法元数据启用条件是否成立。相关处理委托给 {@code AnnotatedBeanDefinition.class.getMethod}。
     *
     * @return 条件是否成立
     */
    public static boolean isFactoryMethodMetadataEnabled() {
        if (factoryMethodMetadataEnabled == null) {
            try {
                // check AnnotatedBeanDefinition.getFactoryMethodMetadata() since spring 4.1
                AnnotatedBeanDefinition.class.getMethod("getFactoryMethodMetadata");

                // check MethodMetadata.getReturnTypeName() since spring 4.2
                MethodMetadata.class.getMethod("getReturnTypeName");

                factoryMethodMetadataEnabled = true;
            } catch (NoSuchMethodException e) {
                factoryMethodMetadataEnabled = false;
            }
        }
        return factoryMethodMetadataEnabled;
    }

    /**
     * 其中判断工厂方法元数据启用条件是否成立的步骤交给 {@link #isFactoryMethodMetadataEnabled}。
     *
     * @param annotatedBeanDefinition 带注解的Bean对象定义
     */
    public static String getFactoryMethodReturnType(AnnotatedBeanDefinition annotatedBeanDefinition) {
        try {
            if (isFactoryMethodMetadataEnabled()) {
                MethodMetadata factoryMethodMetadata = annotatedBeanDefinition.getFactoryMethodMetadata();
                return factoryMethodMetadata != null ? factoryMethodMetadata.getReturnTypeName() : null;
            } else {
                Object source = annotatedBeanDefinition.getSource();
                if (source instanceof StandardMethodMetadata) {
                    StandardMethodMetadata methodMetadata = (StandardMethodMetadata) source;
                    Method introspectedMethod = methodMetadata.getIntrospectedMethod();
                    if (introspectedMethod != null) {
                        return introspectedMethod.getReturnType().getName();
                    }
                }
            }
        } catch (Throwable e) {
            if (logger.isInfoEnabled()) {
                logger.info("get return type of AnnotatedBeanDefinition failed", e);
            }
        }
        return null;
    }

    /**
     * 读取工厂方法元数据。
     * {@code isFactoryMethodMetadataEnabled()} 成立时返回 {@code annotatedBeanDefinition.getFactoryMethodMetadata()}。
     *
     * @param annotatedBeanDefinition 带注解的Bean对象定义
     * @return 工厂方法元数据
     */
    public static MethodMetadata getFactoryMethodMetadata(AnnotatedBeanDefinition annotatedBeanDefinition) {
        if (isFactoryMethodMetadataEnabled()) {
            return annotatedBeanDefinition.getFactoryMethodMetadata();
        } else {
            Object source = annotatedBeanDefinition.getSource();
            if (source instanceof StandardMethodMetadata) {
                return (MethodMetadata) source;
            }
            return null;
        }
    }

    /**
     * 相关处理委托给 {@code introspectedMethod.getGenericReturnType}。
     *
     * Get the generic type of return type of the method.
     *
     * <pre>
     *  Source method:
     *  ReferenceBean&lt;DemoService> demoService()
     *
     *  Result: DemoService.class
     * </pre>
     *
     * @param factoryMethodMetadata
     * @return
     */
    public static Class getGenericTypeOfReturnType(MethodMetadata factoryMethodMetadata) {
        if (factoryMethodMetadata instanceof StandardMethodMetadata) {
            Method introspectedMethod = ((StandardMethodMetadata) factoryMethodMetadata).getIntrospectedMethod();
            Type returnType = introspectedMethod.getGenericReturnType();
            if (returnType instanceof ParameterizedType) {
                ParameterizedType parameterizedType = (ParameterizedType) returnType;
                Type actualTypeArgument = parameterizedType.getActualTypeArguments()[0];
                if (actualTypeArgument instanceof Class) {
                    return (Class) actualTypeArgument;
                }
            }
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code Class.forName}。
     *
     * @return 对应的 Java 类型
     */
    public static Class<?> referenceAnnotationBeanPostProcessor() {
        try {
            return Class.forName(
                    "org.apache.dubbo.config.spring6.beans.factory.annotation.ReferenceAnnotationWithAotBeanPostProcessor");
        } catch (ClassNotFoundException e) {
            return ReferenceAnnotationBeanPostProcessor.class;
        }
    }

    /**
     * 相关处理委托给 {@code Class.forName}。
     *
     * @return 对应的 Java 类型
     */
    public static Class<?> serviceAnnotationPostProcessor() {
        try {
            return Class.forName(
                    "org.apache.dubbo.config.spring6.beans.factory.annotation.ServiceAnnotationWithAotPostProcessor");
        } catch (ClassNotFoundException e) {
            return ServiceAnnotationPostProcessor.class;
        }
    }

    /**
     * 相关处理委托给 {@code Class.forName}。
     *
     * @return 对应的 Java 类型
     */
    public static Class<?> dubboInfraBeanRegisterPostProcessor() {
        try {
            return Class.forName("org.apache.dubbo.config.spring6.context.DubboInfraBeanRegisterPostProcessor");
        } catch (ClassNotFoundException e) {
            return DubboInfraBeanRegisterPostProcessor.class;
        }
    }
}
