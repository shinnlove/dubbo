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
package org.apache.dubbo.rpc.model;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 保存服务运行时模型所需的方法、方法名、{@code parameterClasses}。
 *
 * Replaced with {@link MethodDescriptor}
 */
@Deprecated
public class ProviderMethodModel {
    /** 方法。保存 {@link #getMethod} 返回的值。 */
    private final Method method;

    /** 方法名。保存 {@link #getMethodName} 返回的值。 */
    private final String methodName;

    /** 保存 {@link #getParameterClasses} 返回的值。 */
    private final Class<?>[] parameterClasses;

    /** 保存 {@link #getMethodArgTypes} 返回的值。 */
    private final String[] methodArgTypes;

    /** 泛化调用标记参数类型集合。保存 {@link #getGenericParameterTypes} 返回的值。 */
    private final Type[] genericParameterTypes;

    /** 属性映射表的索引，映射类型为 {@code ConcurrentMap<String, Object>}。 */
    private final ConcurrentMap<String, Object> attributeMap = new ConcurrentHashMap<>();

    /**
     * 构造时保存方法。
     *
     * @param method 方法
     */
    public ProviderMethodModel(Method method) {
        this.method = method;
        this.methodName = method.getName();
        this.parameterClasses = method.getParameterTypes();
        this.methodArgTypes = getArgTypes(method);
        this.genericParameterTypes = method.getGenericParameterTypes();
    }

    /**
     * 读取方法。
     *
     * @return 方法
     */
    public Method getMethod() {
        return method;
    }

    /**
     * 读取方法名。
     *
     * @return 方法名
     */
    public String getMethodName() {
        return methodName;
    }

    /**
     * 返回字段 {@code methodArgTypes}。
     */
    public String[] getMethodArgTypes() {
        return methodArgTypes;
    }

    /**
     * 读取属性映射表。
     *
     * @return 属性映射表
     */
    public ConcurrentMap<String, Object> getAttributeMap() {
        return attributeMap;
    }

    /**
     * 相关处理委托给 {@code method.getParameterTypes}。
     *
     * @param method 方法
     */
    private static String[] getArgTypes(Method method) {
        String[] methodArgTypes = new String[0];
        Class<?>[] parameterTypes = method.getParameterTypes();
        if (parameterTypes.length > 0) {
            methodArgTypes = new String[parameterTypes.length];
            int index = 0;
            for (Class<?> paramType : parameterTypes) {
                methodArgTypes[index++] = paramType.getName();
            }
        }
        return methodArgTypes;
    }

    /**
     * 返回字段 {@code parameterClasses}。
     *
     * @return 对应的 Java 类型
     */
    public Class<?>[] getParameterClasses() {
        return parameterClasses;
    }

    /**
     * 读取泛化调用标记参数类型集合。
     *
     * @return 泛化调用标记参数类型集合
     */
    public Type[] getGenericParameterTypes() {
        return genericParameterTypes;
    }
}
