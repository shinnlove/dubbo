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

import org.apache.dubbo.common.utils.ReflectUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

/**
 * 服务运行时模型中的 {@code StubMethodDescriptor}。
 * 承接 {@link org.apache.dubbo.rpc.model.MethodDescriptor} 的约定。
 */
public class StubMethodDescriptor implements MethodDescriptor, PackableMethod {
    /** 属性映射表的索引，映射类型为 {@code ConcurrentMap<String, Object>}。 */
    private final ConcurrentMap<String, Object> attributeMap = new ConcurrentHashMap<>();

    /** 方法名。保存 {@link #getMethodName} 返回的值。 */
    private final String methodName;

    /** 保存 {@link #getJavaMethodName} 返回的值。 */
    private final String javaMethodName;

    /** 保存 {@link #getCompatibleParamSignatures} 返回的值。 */
    private final String[] compatibleParamSignatures;

    /** 保存 {@link #getParameterClasses} 返回的值。 */
    private final Class<?>[] parameterClasses;

    /** 保存 {@link #getReturnClass} 返回的值。 */
    private final Class<?> returnClass;

    /** 返回类型集合。保存 {@link #getReturnTypes} 返回的值。 */
    private final Type[] returnTypes;

    /** 保存 {@link #getParamDesc} 返回的值。 */
    private final String paramDesc;

    /** 保存 {@link #getRpcType} 返回的值。 */
    private final RpcType rpcType;

    /** 保存 {@link #getRequestPack} 返回的值。 */
    private final Pack requestPack;

    /** 保存 {@link #getResponsePack} 返回的值。 */
    private final Pack responsePack;

    /** 保存 {@link #getRequestUnpack} 返回的值。 */
    private final UnPack requestUnpack;

    /** 保存 {@link #getResponseUnpack} 返回的值。 */
    private final UnPack responseUnpack;

    /**
     * 构造时保存方法名、{@code rpcType}、{@code requestPack}。
     */
    public StubMethodDescriptor(
            String methodName,
            Class<?> requestClass,
            Class<?> responseClass,
            RpcType rpcType,
            Pack requestPack,
            Pack responsePack,
            UnPack requestUnpack,
            UnPack responseUnpack) {
        this.methodName = methodName;
        this.javaMethodName = toJavaMethodName(methodName);
        this.rpcType = rpcType;
        this.requestPack = requestPack;
        this.responsePack = responsePack;
        this.responseUnpack = responseUnpack;
        this.requestUnpack = requestUnpack;
        this.parameterClasses = new Class<?>[] {requestClass};
        this.returnClass = responseClass;
        this.paramDesc = ReflectUtils.getDesc(parameterClasses);
        this.compatibleParamSignatures =
                Stream.of(parameterClasses).map(Class::getName).toArray(String[]::new);
        this.returnTypes = new Type[] {responseClass, responseClass};
    }

    /**
     * 读取方法名。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getMethodName
     */
    @Override
    public String getMethodName() {
        return methodName;
    }

    /**
     * 返回字段 {@code javaMethodName}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getJavaMethodName
     */
    @Override
    public String getJavaMethodName() {
        return javaMethodName;
    }

    /**
     * 返回字段 {@code paramDesc}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getParamDesc
     */
    @Override
    public String getParamDesc() {
        return paramDesc;
    }

    /**
     * 返回字段 {@code compatibleParamSignatures}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getCompatibleParamSignatures
     */
    @Override
    public String[] getCompatibleParamSignatures() {
        return compatibleParamSignatures;
    }

    /**
     * 返回字段 {@code parameterClasses}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getParameterClasses
     */
    @Override
    public Class<?>[] getParameterClasses() {
        return parameterClasses;
    }

    /**
     * 返回字段 {@code returnClass}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getReturnClass
     */
    @Override
    public Class<?> getReturnClass() {
        return returnClass;
    }

    /**
     * 读取返回类型集合。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getReturnTypes
     */
    @Override
    public Type[] getReturnTypes() {
        return returnTypes;
    }

    /**
     * 返回字段 {@code rpcType}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getRpcType
     */
    @Override
    public RpcType getRpcType() {
        return rpcType;
    }

    /**
     * 判断泛化调用标记条件是否成立。该实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#isGeneric
     */
    @Override
    public boolean isGeneric() {
        return false;
    }

    /**
     * 读取方法。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getMethod
     */
    @Override
    public Method getMethod() {
        return null;
    }

    /**
     * 添加属性。具体调用 {@code this.attributeMap.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#addAttribute
     */
    @Override
    public void addAttribute(String key, Object value) {
        this.attributeMap.put(key, value);
    }

    /**
     * 读取属性。结果取自 {@code this.attributeMap.get(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getAttribute
     */
    @Override
    public Object getAttribute(String key) {
        return this.attributeMap.get(key);
    }

    /**
     * 返回字段 {@code parameterClasses}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getActualRequestTypes
     */
    @Override
    public Class<?>[] getActualRequestTypes() {
        return this.parameterClasses;
    }

    /**
     * 返回字段 {@code returnClass}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getActualResponseType
     */
    @Override
    public Class<?> getActualResponseType() {
        return this.returnClass;
    }

    /**
     * 返回字段 {@code requestPack}。
     *
     * @see org.apache.dubbo.rpc.model.PackableMethod#getRequestPack
     */
    @Override
    public Pack getRequestPack() {
        return requestPack;
    }

    /**
     * 返回字段 {@code responsePack}。
     *
     * @see org.apache.dubbo.rpc.model.PackableMethod#getResponsePack
     */
    @Override
    public Pack getResponsePack() {
        return responsePack;
    }

    /**
     * 返回字段 {@code responseUnpack}。
     *
     * @see org.apache.dubbo.rpc.model.PackableMethod#getResponseUnpack
     */
    @Override
    public UnPack getResponseUnpack() {
        return responseUnpack;
    }

    /**
     * 返回字段 {@code requestUnpack}。
     *
     * @see org.apache.dubbo.rpc.model.PackableMethod#getRequestUnpack
     */
    @Override
    public UnPack getRequestUnpack() {
        return requestUnpack;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "StubMethodDescriptor{" + "method=" + methodName + '('
                + (parameterClasses.length > 0 ? parameterClasses[0].getSimpleName() : "") + "), rpcType='" + rpcType
                + "'}";
    }

    /**
     * 相关处理委托给 {@code methodName.charAt}。
     *
     * @param methodName 方法名
     */
    private static String toJavaMethodName(String methodName) {
        char ch = methodName.charAt(0);
        return Character.isUpperCase(ch) ? Character.toLowerCase(ch) + methodName.substring(1) : methodName;
    }
}
