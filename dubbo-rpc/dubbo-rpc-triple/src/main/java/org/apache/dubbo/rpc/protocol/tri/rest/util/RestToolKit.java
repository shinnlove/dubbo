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

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.NamedValueMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;

import javax.annotation.Nullable;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Triple 协议调用的接口。实现者通过 {@code resolvePlaceholders} 参与处理。
 */
public interface RestToolKit {

    /**
     * 实现 {@code getDialect} 时返回 {@code int} 类型的结果。
     */
    int getDialect();

    /**
     * 实现 {@code resolvePlaceholders} 时以文本为输入，返回 {@code String} 类型的结果。
     *
     * @param text 文本
     */
    String resolvePlaceholders(String text);

    /**
     * 实现 {@code convert} 时以值、参数为输入，返回 {@code Object} 类型的结果。
     *
     * @param value 值
     * @param parameter 参数
     */
    Object convert(Object value, ParameterMeta parameter);

    /**
     * 实现 {@code bind} 时以参数、请求为输入，返回 {@code Object} 类型的结果。
     *
     * @param parameter 参数
     * @param request 请求
     * @param response 响应
     */
    Object bind(ParameterMeta parameter, HttpRequest request, HttpResponse response);

    /**
     * 实现 {@code getNamedValueMeta} 时以参数为输入，返回 {@code NamedValueMeta} 类型的结果。
     *
     * @param parameter 参数
     */
    NamedValueMeta getNamedValueMeta(ParameterMeta parameter);

    /**
     * 读取参数名称集合。
     *
     * @param method 方法
     * @return 参数名称集合
     */
    @Nullable
    String[] getParameterNames(Method method);

    /**
     * 读取参数名称集合。
     *
     * @return 参数名称集合
     */
    @Nullable
    String[] getParameterNames(Constructor<?> ctor);

    /**
     * 读取属性集合。
     *
     * @param annotation 注解
     * @return 属性集合
     */
    Map<String, Object> getAttributes(AnnotatedElement element, Annotation annotation);
}
