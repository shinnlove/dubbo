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

/**
 * 服务运行时模型的接口。调用方可通过 {@code getMethodName} 使用这一契约。
 */
public interface MethodDescriptor {

    /**
     * 读取方法名。
     *
     * Retrieves the method name.
     * <p>
     * In Protobuf scenarios, this name may start with an uppercase letter.
     *
     * @return the method name
     */
    String getMethodName();

    /**
     * 实现 {@code getJavaMethodName} 时返回 {@code String} 类型的结果。
     *
     * Retrieves the Java method name.
     * <p>
     * In Protobuf scenarios, This name is typically converted to start with a lowercase letter for Java naming conventions.
     *
     * @return the Java method name as a String
     */
    String getJavaMethodName();

    /**
     * 实现 {@code getParamDesc} 时返回 {@code String} 类型的结果。
     */
    String getParamDesc();

    /**
     * 实现 {@code getCompatibleParamSignatures} 时返回 {@code String[]} 类型的结果。
     *
     * duplicate filed as paramDesc, but with different format.
     */
    String[] getCompatibleParamSignatures();

    /**
     * 实现 {@code getParameterClasses} 时返回 {@code Class<?>[]} 类型的结果。
     *
     * @return 对应的 Java 类型
     */
    Class<?>[] getParameterClasses();

    /**
     * 实现 {@code getReturnClass} 时返回 {@code Class<?>} 类型的结果。
     *
     * @return 对应的 Java 类型
     */
    Class<?> getReturnClass();

    /**
     * 读取返回类型集合。
     *
     * @return 返回类型集合
     */
    Type[] getReturnTypes();

    /**
     * 实现 {@code getRpcType} 时返回 {@code RpcType} 类型的结果。
     */
    RpcType getRpcType();

    /**
     * 判断泛化调用标记条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isGeneric();

    /**
     * 读取方法。
     *
     * Only available for ReflectionMethod
     *
     * @return method
     */
    Method getMethod();

    /**
     * 添加属性。
     *
     * @param key 键
     * @param value 值
     */
    void addAttribute(String key, Object value);

    /**
     * 读取属性。
     *
     * @param key 键
     * @return 属性
     */
    Object getAttribute(String key);

    /**
     * 读取实际值请求类型集合。
     *
     * @return 实际值请求类型集合
     */
    Class<?>[] getActualRequestTypes();

    /**
     * 读取实际值响应类型。
     *
     * @return 实际值响应类型
     */
    Class<?> getActualResponseType();

    /**
     * 服务运行时模型使用的枚举。
     * 可选值包括 {@code UNARY}、{@code CLIENT_STREAM}、{@code SERVER_STREAM}、{@code BI_STREAM}。
     */
    enum RpcType {
        UNARY,
        CLIENT_STREAM,
        SERVER_STREAM,
        BI_STREAM
    }
}
