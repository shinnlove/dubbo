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

import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationMeta;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

import org.springframework.core.SpringVersion;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ValueConstants;

/**
 * Spring 风格的 REST 接口适配中的 {@code Helper}。可从 {@code isRequired} 查看具体处理。
 */
final class Helper {

    public static boolean IS_SPRING_6;

    /** 由 {@link #getStatusCode} 执行调用的方法。 */
    private static Method getStatusCode;

    /** 值。 */
    private static Method value;

    private Helper() {}

    static {
        try {
            String version = SpringVersion.getVersion();
            IS_SPRING_6 = StringUtils.hasLength(version) && version.charAt(0) >= '6';
        } catch (Throwable ignored) {
        }
    }

    /**
     * 判断必填条件是否成立。判定条件为 {@code annotation.getBoolean("required")}。
     *
     * @param annotation 注解
     * @return 条件是否成立
     */
    public static boolean isRequired(AnnotationMeta<Annotation> annotation) {
        return annotation.getBoolean("required");
    }

    /**
     * 结果取自 {@code defaultValue(annotation, "defaultValue")}。
     *
     * @param annotation 注解
     */
    public static String defaultValue(AnnotationMeta<Annotation> annotation) {
        return defaultValue(annotation, "defaultValue");
    }

    /**
     * 结果取自 {@code defaultValue(annotation.getString(name))}。
     *
     * @param annotation 注解
     * @param name 名称
     */
    public static String defaultValue(AnnotationMeta<Annotation> annotation, String name) {
        return defaultValue(annotation.getString(name));
    }

    /**
     * 返回路径中使用 {@code ValueConstants.DEFAULT_NONE.equals(value) ? null : value} 作为结果。
     *
     * @param value 值
     */
    public static String defaultValue(String value) {
        return ValueConstants.DEFAULT_NONE.equals(value) ? null : value;
    }

    /**
     * 读取状态代码。通过 {@code value} 委托执行调用。
     *
     * @return 状态代码
     */
    public static int getStatusCode(ResponseEntity<?> entity) {
        if (IS_SPRING_6) {
            try {
                if (getStatusCode == null) {
                    getStatusCode = ResponseEntity.class.getMethod("getStatusCode");
                    value = getStatusCode.getReturnType().getMethod("value");
                }
                return (Integer) value.invoke(getStatusCode.invoke(entity));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return entity.getStatusCode().value();
    }
}
