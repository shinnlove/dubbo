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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.apache.dubbo.common.constants.CommonConstants.$INVOKE;

/**
 * 保存服务运行时模型所需的方法、方法的形参类型数组、{@code parameterClasses}。
 * 相关操作从 {@code createParamSignature} 进入。
 *
 * Replaced with {@link MethodDescriptor}
 */
@Deprecated
public class ConsumerMethodModel {
    /** 方法。保存 {@link #getMethod} 返回的值。 */
    private final Method method;
    //    private final boolean isCallBack;
    //    private final boolean isFuture;

    /** 方法的形参类型数组。保存 {@link #getParameterTypes} 返回的值。 */
    private final String[] parameterTypes;

    /** 保存 {@link #getParameterClasses} 返回的值。 */
    private final Class<?>[] parameterClasses;

    /** 保存 {@link #getReturnClass} 返回的值。 */
    private final Class<?> returnClass;

    /** 方法名。保存 {@link #getMethodName} 返回的值。 */
    private final String methodName;

    /** 泛化调用标记。保存 {@link #isGeneric} 返回的值。 */
    private final boolean generic;

    /** 属性映射表的索引，映射类型为 {@code ConcurrentMap<String, Object>}。 */
    private final ConcurrentMap<String, Object> attributeMap = new ConcurrentHashMap<>();

    /**
     * 构造时保存方法。
     *
     * @param method 方法
     */
    public ConsumerMethodModel(Method method) {
        this.method = method;
        this.parameterClasses = method.getParameterTypes();
        this.returnClass = method.getReturnType();
        this.parameterTypes = this.createParamSignature(parameterClasses);
        this.methodName = method.getName();
        this.generic = methodName.equals($INVOKE) && parameterTypes != null && parameterTypes.length == 3;
    }

    /**
     * 读取方法。
     *
     * @return 方法
     */
    public Method getMethod() {
        return method;
    }

    //    public ConcurrentMap<String, Object> getAttributeMap() {
    //        return attributeMap;
    //    }

    /**
     * 添加属性。具体调用 {@code this.attributeMap.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    public void addAttribute(String key, Object value) {
        this.attributeMap.put(key, value);
    }

    /**
     * 读取属性。结果取自 {@code this.attributeMap.get(key)}。
     *
     * @param key 键
     * @return 属性
     */
    public Object getAttribute(String key) {
        return this.attributeMap.get(key);
    }

    /**
     * 返回字段 {@code returnClass}。
     *
     * @return 对应的 Java 类型
     */
    public Class<?> getReturnClass() {
        return returnClass;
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
     * 读取方法的形参类型数组。
     *
     * @return 方法的形参类型数组
     */
    public String[] getParameterTypes() {
        return parameterTypes;
    }

    private String[] createParamSignature(Class<?>[] args) {
        if (args == null || args.length == 0) {
            return new String[] {};
        }
        String[] paramSig = new String[args.length];
        for (int x = 0; x < args.length; x++) {
            paramSig[x] = args[x].getName();
        }
        return paramSig;
    }

    /**
     * 读取泛化调用标记。
     *
     * @return 条件是否成立
     */
    public boolean isGeneric() {
        return generic;
    }

    /**
     * 返回字段 {@code parameterClasses}。
     *
     * @return 对应的 Java 类型
     */
    public Class<?>[] getParameterClasses() {
        return parameterClasses;
    }
}
