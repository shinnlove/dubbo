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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.common.utils.ReflectUtils;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

import static org.apache.dubbo.common.constants.CommonConstants.$INVOKE;
import static org.apache.dubbo.common.constants.CommonConstants.$INVOKE_ASYNC;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_REFLECTIVE_OPERATION_FAILED;
import static org.apache.dubbo.common.utils.MethodUtils.toShortString;

/**
 * 保存 Java Method 的参数、返回类型、描述符与 RPC 调用形态。运行时可以复用这些描述，避免每次请求都从头扫描接口。
 */
public class ReflectionMethodDescriptor implements MethodDescriptor {
    /** 记录 ReflectionMethodDescriptor 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ReflectionMethodDescriptor.class);

    /** 属性映射表的索引，映射类型为 {@code ConcurrentMap<String, Object>}。 */
    private final ConcurrentMap<String, Object> attributeMap = new ConcurrentHashMap<>();

    /** 方法名。保存 {@link #getMethodName} 返回的值。 */
    public final String methodName;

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

    /** 方法。保存 {@link #getMethod} 返回的值。 */
    private final Method method;

    /** 泛化调用标记。保存 {@link #isGeneric} 返回的值。 */
    private final boolean generic;

    /** 保存 {@link #getRpcType} 返回的值。 */
    private final RpcType rpcType;

    /** 实际值请求类型集合。保存 {@link #getActualRequestTypes} 返回的值。 */
    private Class<?>[] actualRequestTypes;

    /** 实际值响应类型。保存 {@link #getActualResponseType} 返回的值。 */
    private Class<?> actualResponseType;

    /**
     * 构造时保存方法。
     *
     * @param method 方法
     */
    public ReflectionMethodDescriptor(Method method) {
        this.method = method;
        this.methodName = method.getName();
        this.parameterClasses = method.getParameterTypes();
        this.returnClass = method.getReturnType();
        Type[] returnTypesResult;
        try {
            returnTypesResult = ReflectUtils.getReturnTypes(method);
        } catch (Throwable throwable) {
            logger.error(
                    COMMON_REFLECTIVE_OPERATION_FAILED,
                    "",
                    "",
                    "fail to get return types. Method name: " + methodName + " Declaring class:"
                            + method.getDeclaringClass().getName(),
                    throwable);
            returnTypesResult = new Type[] {returnClass, returnClass};
        }
        this.returnTypes = returnTypesResult;
        this.paramDesc = ReflectUtils.getDesc(parameterClasses);
        this.compatibleParamSignatures =
                Stream.of(parameterClasses).map(Class::getName).toArray(String[]::new);
        this.generic = (methodName.equals($INVOKE) || methodName.equals($INVOKE_ASYNC)) && parameterClasses.length == 3;
        this.rpcType = determineRpcType();
    }

    /**
     * {@code generic} 成立时返回 {@code RpcType.UNARY}。
     * 其中判断流类型条件是否成立的步骤交给 {@link #isStreamType}。
     */
    private RpcType determineRpcType() {
        if (generic) {
            return RpcType.UNARY;
        }
        if (parameterClasses.length > 2) {
            return RpcType.UNARY;
        }
        Type[] genericParameterTypes = method.getGenericParameterTypes();
        if (parameterClasses.length == 1 && isStreamType(parameterClasses[0]) && isStreamType(returnClass)) {
            this.actualRequestTypes = new Class<?>[] {
                obtainActualTypeInStreamObserver(
                        ((ParameterizedType) method.getGenericReturnType()).getActualTypeArguments()[0])
            };
            actualResponseType = obtainActualTypeInStreamObserver(
                    ((ParameterizedType) genericParameterTypes[0]).getActualTypeArguments()[0]);
            return RpcType.BI_STREAM;
        }
        boolean returnIsVoid = returnClass.getName().equals(void.class.getName());
        if (returnIsVoid && parameterClasses.length == 1 && isStreamType(parameterClasses[0])) {
            actualRequestTypes = Collections.emptyList().toArray(new Class<?>[0]);
            actualResponseType = obtainActualTypeInStreamObserver(
                    ((ParameterizedType) method.getGenericParameterTypes()[0]).getActualTypeArguments()[0]);
            return RpcType.SERVER_STREAM;
        }
        if (returnIsVoid
                && parameterClasses.length == 2
                && !isStreamType(parameterClasses[0])
                && isStreamType(parameterClasses[1])) {
            actualRequestTypes = parameterClasses;
            actualResponseType = obtainActualTypeInStreamObserver(
                    ((ParameterizedType) method.getGenericParameterTypes()[1]).getActualTypeArguments()[0]);
            return RpcType.SERVER_STREAM;
        }
        if (Arrays.stream(parameterClasses).anyMatch(this::isStreamType) || isStreamType(returnClass)) {
            throw new IllegalStateException(
                    "Bad stream method signature. method(" + methodName + ":" + paramDesc + ")");
        }
        // Can not determine client stream because it has same signature with bi_stream
        return RpcType.UNARY;
    }

    /**
     * 判断流类型条件是否成立。
     * 判定条件为 {@code StreamObserver.class.isAssignableFrom(classType)}。
     *
     * @param classType 类类型
     * @return 条件是否成立
     */
    private boolean isStreamType(Class<?> classType) {
        return StreamObserver.class.isAssignableFrom(classType);
    }

    /**
     * 读取方法名。
     *
     * @return 方法名
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getMethodName
     */
    @Override
    public String getMethodName() {
        return methodName;
    }

    /**
     * 结果取自 {@code method.getName()}。
     *
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getJavaMethodName
     */
    @Override
    public String getJavaMethodName() {
        return method.getName();
    }

    /**
     * 读取方法。
     *
     * @return 方法
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getMethod
     */
    @Override
    public Method getMethod() {
        return method;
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
     * @return 对应的 Java 类型
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getParameterClasses
     */
    @Override
    public Class<?>[] getParameterClasses() {
        return parameterClasses;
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
     * 返回字段 {@code returnClass}。
     *
     * @return 对应的 Java 类型
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getReturnClass
     */
    @Override
    public Class<?> getReturnClass() {
        return returnClass;
    }

    /**
     * 读取返回类型集合。
     *
     * @return 返回类型集合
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
     * 读取泛化调用标记。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#isGeneric
     */
    @Override
    public boolean isGeneric() {
        return generic;
    }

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
     * 读取实际值请求类型集合。
     *
     * @return 实际值请求类型集合
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getActualRequestTypes
     */
    @Override
    public Class<?>[] getActualRequestTypes() {
        return actualRequestTypes;
    }

    /**
     * 读取实际值响应类型。
     *
     * @return 实际值响应类型
     * @see org.apache.dubbo.rpc.model.MethodDescriptor#getActualResponseType
     */
    @Override
    public Class<?> getActualResponseType() {
        return actualResponseType;
    }

    private Class<?> obtainActualTypeInStreamObserver(Type typeInStreamObserver) {
        return (Class<?>)
                (typeInStreamObserver instanceof ParameterizedType
                        ? ((ParameterizedType) typeInStreamObserver).getRawType()
                        : typeInStreamObserver);
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ReflectionMethodDescriptor that = (ReflectionMethodDescriptor) o;
        return generic == that.generic
                && Objects.equals(method, that.method)
                && Objects.equals(paramDesc, that.paramDesc)
                && Arrays.equals(compatibleParamSignatures, that.compatibleParamSignatures)
                && Arrays.equals(parameterClasses, that.parameterClasses)
                && Objects.equals(returnClass, that.returnClass)
                && Arrays.equals(returnTypes, that.returnTypes)
                && Objects.equals(methodName, that.methodName)
                && Objects.equals(attributeMap, that.attributeMap);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        int result = Objects.hash(method, paramDesc, returnClass, methodName, generic, attributeMap);
        result = 31 * result + Arrays.hashCode(compatibleParamSignatures);
        result = 31 * result + Arrays.hashCode(parameterClasses);
        result = 31 * result + Arrays.hashCode(returnTypes);
        return result;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ReflectionMethodDescriptor{method='" + toShortString(method) + "', rpcType=" + rpcType + '}';
    }
}
