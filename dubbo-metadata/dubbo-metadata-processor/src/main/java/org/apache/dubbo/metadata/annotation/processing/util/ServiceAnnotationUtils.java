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
package org.apache.dubbo.metadata.annotation.processing.util;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.TypeElement;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import static java.lang.String.valueOf;
import static java.util.Arrays.asList;
import static java.util.Collections.unmodifiableSet;
import static org.apache.dubbo.metadata.annotation.processing.util.AnnotationUtils.getAttribute;
import static org.apache.dubbo.metadata.annotation.processing.util.AnnotationUtils.isAnnotationPresent;

/**
 * 服务元数据的接口。实现者通过 {@code resolveServiceInterfaceName} 参与处理。
 *
 * The utilities class for @Service annotation
 *
 * @since 2.7.6
 */
public interface ServiceAnnotationUtils {

    /**
     * 字符串常量，取值为 {@code "org.apache.dubbo.config.annotation.Service"}。
     *
     * The class name of @Service
     *
     * @deprecated Recommend {@link #DUBBO_SERVICE_ANNOTATION_TYPE}
     */
    @Deprecated
    String SERVICE_ANNOTATION_TYPE = "org.apache.dubbo.config.annotation.Service";

    /**
     * 字符串常量，取值为 {@code "com.alibaba.dubbo.config.annotation.Service"}。
     *
     * The class name of the legacy @Service
     *
     * @deprecated Recommend {@link #DUBBO_SERVICE_ANNOTATION_TYPE}
     */
    @Deprecated
    String LEGACY_SERVICE_ANNOTATION_TYPE = "com.alibaba.dubbo.config.annotation.Service";

    /**
     * 字符串常量，取值为 {@code "org.apache.dubbo.config.annotation.DubboService"}。
     *
     * The class name of @DubboService
     *
     * @since 2.7.9
     */
    String DUBBO_SERVICE_ANNOTATION_TYPE = "org.apache.dubbo.config.annotation.DubboService";

    /**
     * 字符串常量，取值为 {@code "interfaceClass"}。
     *
     * the attribute name of @Service.interfaceClass()
     */
    String INTERFACE_CLASS_ATTRIBUTE_NAME = "interfaceClass";

    /**
     * 字符串常量，取值为 {@code "interfaceName"}。
     *
     * the attribute name of @Service.interfaceName()
     */
    String INTERFACE_NAME_ATTRIBUTE_NAME = "interfaceName";

    /**
     * 字符串常量，取值为 {@code "group"}。
     *
     * the attribute name of @Service.group()
     */
    String GROUP_ATTRIBUTE_NAME = "group";

    /**
     * 字符串常量，取值为 {@code "version"}。
     *
     * the attribute name of @Service.version()
     */
    String VERSION_ATTRIBUTE_NAME = "version";

    Set<String> SUPPORTED_ANNOTATION_TYPES = unmodifiableSet(new LinkedHashSet<>(
            asList(DUBBO_SERVICE_ANNOTATION_TYPE, SERVICE_ANNOTATION_TYPE, LEGACY_SERVICE_ANNOTATION_TYPE)));

    /**
     * 判断服务注解存在条件是否成立。相关处理委托给 {@code SUPPORTED_ANNOTATION_TYPES.stream}。
     *
     * @param annotatedType 带注解的类型
     * @return 条件是否成立
     */
    static boolean isServiceAnnotationPresent(TypeElement annotatedType) {
        return SUPPORTED_ANNOTATION_TYPES.stream()
                .filter(type -> isAnnotationPresent(annotatedType, type))
                .findFirst()
                .isPresent();
    }

    /**
     * 读取注解。结果取自 {@code getAnnotation(annotatedClass.getAnnotationMirrors())}。
     *
     * @param annotatedClass 带注解的类
     * @return 注解
     */
    static AnnotationMirror getAnnotation(TypeElement annotatedClass) {
        return getAnnotation(annotatedClass.getAnnotationMirrors());
    }

    /**
     * 读取注解。
     * {@code matchedAnnotationMirror}为空时抛出 {@code IllegalArgumentException}。
     *
     * @return 注解
     */
    static AnnotationMirror getAnnotation(Iterable<? extends AnnotationMirror> annotationMirrors) {
        AnnotationMirror matchedAnnotationMirror = null;

        MAIN:
        for (String supportedAnnotationType : SUPPORTED_ANNOTATION_TYPES) { // Prioritized
            for (AnnotationMirror annotationMirror : annotationMirrors) {
                String annotationType = annotationMirror.getAnnotationType().toString();
                if (Objects.equals(supportedAnnotationType, annotationType)) {
                    matchedAnnotationMirror = annotationMirror;
                    break MAIN;
                }
            }
        }

        if (matchedAnnotationMirror == null) {
            throw new IllegalArgumentException(
                    "The annotated element must be annotated any of " + SUPPORTED_ANNOTATION_TYPES);
        }

        return matchedAnnotationMirror;
    }

    /**
     * 解析服务接口名称。
     *
     * @param annotatedClass 带注解的类
     * @param serviceAnnotation 服务注解
     */
    static String resolveServiceInterfaceName(TypeElement annotatedClass, AnnotationMirror serviceAnnotation) {
        Object interfaceClass = getAttribute(serviceAnnotation, INTERFACE_CLASS_ATTRIBUTE_NAME);

        if (interfaceClass == null) { // try to find the "interfaceName" attribute
            interfaceClass = getAttribute(serviceAnnotation, INTERFACE_NAME_ATTRIBUTE_NAME);
        }

        if (interfaceClass == null) {
            // last, get the interface class from first one
            interfaceClass = ((TypeElement) annotatedClass).getInterfaces().get(0);
        }

        return valueOf(interfaceClass);
    }

    /**
     * 读取分组。结果取自 {@code getAttribute(serviceAnnotation, GROUP_ATTRIBUTE_NAME)}。
     *
     * @param serviceAnnotation 服务注解
     * @return 分组
     */
    static String getGroup(AnnotationMirror serviceAnnotation) {
        return getAttribute(serviceAnnotation, GROUP_ATTRIBUTE_NAME);
    }

    /**
     * 读取版本。结果取自 {@code getAttribute(serviceAnnotation, VERSION_ATTRIBUTE_NAME)}。
     *
     * @param serviceAnnotation 服务注解
     * @return 版本
     */
    static String getVersion(AnnotationMirror serviceAnnotation) {
        return getAttribute(serviceAnnotation, VERSION_ATTRIBUTE_NAME);
    }
}
