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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta;

import org.apache.dubbo.common.utils.MethodUtils;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.MethodDescriptor.RpcType;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit;
import org.apache.dubbo.rpc.protocol.tri.rest.util.TypeUtils;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * REST 请求到处理方法的映射中的 {@code MethodMeta}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport} 的约定。
 */
public final class MethodMeta extends AnnotationSupport {

    /** 保存 {@link #getHierarchy} 返回的值。 */
    private final List<Method> hierarchy;

    /** 方法。保存 {@link #getMethod} 返回的值。 */
    private final Method method;

    /** 方法描述符。由 {@link #setMethodDescriptor} 更新，{@link #getMethodDescriptor} 读取。 */
    private MethodDescriptor methodDescriptor;

    /** 参数集合。由 {@link #initParameters} 更新，{@link #getParameters} 读取。 */
    private ParameterMeta[] parameters;

    /** 保存 {@link #getReturnParameter} 返回的值。 */
    private ParameterMeta returnParameter;

    /** 保存 {@link #getServiceMeta} 返回的值。 */
    private final ServiceMeta serviceMeta;

    /**
     * 构造时保存{@code hierarchy}、方法描述符、{@code serviceMeta}。
     *
     * @param methodDescriptor 方法描述符
     */
    public MethodMeta(List<Method> hierarchy, MethodDescriptor methodDescriptor, ServiceMeta serviceMeta) {
        super(serviceMeta.getToolKit());
        this.hierarchy = hierarchy;
        method = initMethod(hierarchy, methodDescriptor);
        this.methodDescriptor = methodDescriptor;
        this.serviceMeta = serviceMeta;
    }

    /**
     * 初始化方法。相关处理委托给 {@code methodDescriptor.getMethod}。
     *
     * @param methodDescriptor 方法描述符
     */
    private Method initMethod(List<Method> hierarchy, MethodDescriptor methodDescriptor) {
        Method method = null;
        if (methodDescriptor != null) {
            method = methodDescriptor.getMethod();
        }
        return method == null ? hierarchy.get(hierarchy.size() - 1) : method;
    }

    /**
     * 初始化参数集合。通过 {@code parameterHierarchies} 追加条目。
     */
    public void initParameters() {
        RpcType rpcType = methodDescriptor.getRpcType();
        if (rpcType == RpcType.CLIENT_STREAM || rpcType == RpcType.BI_STREAM) {
            Type genericType = TypeUtils.getNestedGenericType(method.getGenericReturnType(), 0);
            parameters = new ParameterMeta[] {new StreamParameterMeta(getToolKit(), genericType, method, hierarchy)};
            return;
        }

        int count = rpcType == RpcType.SERVER_STREAM ? 1 : method.getParameterCount();
        List<List<Parameter>> parameterHierarchies = new ArrayList<>(count);
        for (int i = 0, size = hierarchy.size(); i < size; i++) {
            Method m = hierarchy.get(i);
            Parameter[] mps = m.getParameters();
            for (int j = 0; j < count; j++) {
                List<Parameter> parameterHierarchy;
                if (parameterHierarchies.size() <= j) {
                    parameterHierarchy = new ArrayList<>(size);
                    parameterHierarchies.add(parameterHierarchy);
                } else {
                    parameterHierarchy = parameterHierarchies.get(j);
                }
                parameterHierarchy.add(mps[j]);
            }
        }
        String[] parameterNames = getToolKit().getParameterNames(method);
        ParameterMeta[] parameters = new ParameterMeta[count];
        for (int i = 0; i < count; i++) {
            String parameterName = parameterNames == null ? null : parameterNames[i];
            parameters[i] = new MethodParameterMeta(parameterHierarchies.get(i), parameterName, i, this);
        }
        this.parameters = parameters;
    }

    /**
     * 返回字段 {@code hierarchy}。
     */
    public List<Method> getHierarchy() {
        return hierarchy;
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
     * 读取方法名。方法描述符为空时返回 {@code method.getName()}。
     *
     * @return 方法名
     */
    public String getMethodName() {
        if (methodDescriptor == null) {
            return method.getName();
        }
        return methodDescriptor.getMethodName();
    }

    /**
     * 读取方法描述符。
     *
     * @return 方法描述符
     */
    public MethodDescriptor getMethodDescriptor() {
        return methodDescriptor;
    }

    /**
     * 设置方法描述符。
     *
     * @param methodDescriptor 方法描述符
     */
    public void setMethodDescriptor(MethodDescriptor methodDescriptor) {
        this.methodDescriptor = methodDescriptor;
    }

    /**
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public ParameterMeta[] getParameters() {
        return parameters;
    }

    /**
     * 返回路径中使用 {@code returnParameter} 作为结果。
     */
    public ParameterMeta getReturnParameter() {
        ParameterMeta returnParameter = this.returnParameter;
        if (returnParameter == null) {
            this.returnParameter = returnParameter = new ReturnParameterMeta(getToolKit(), hierarchy, method);
        }
        return returnParameter;
    }

    /**
     * 返回字段 {@code serviceMeta}。
     */
    public ServiceMeta getServiceMeta() {
        return serviceMeta;
    }

    /**
     * 读取返回类型。结果取自 {@code method.getReturnType()}。
     *
     * @return 返回类型
     */
    public Class<?> getReturnType() {
        return method.getReturnType();
    }

    /**
     * 结果取自 {@code getReturnParameter().getActualType()}。
     *
     * @return 对应的 Java 类型
     */
    public Class<?> getActualReturnType() {
        return getReturnParameter().getActualType();
    }

    /**
     * 结果取自 {@code method.getGenericReturnType()}。
     */
    public Type getGenericReturnType() {
        return method.getGenericReturnType();
    }

    /**
     * 结果取自 {@code getReturnParameter().getActualGenericType()}。
     */
    public Type getActualGenericReturnType() {
        return getReturnParameter().getActualGenericType();
    }

    /**
     * 返回字段 {@code hierarchy}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElements
     */
    @Override
    public List<? extends AnnotatedElement> getAnnotatedElements() {
        return hierarchy;
    }

    /**
     * 读取方法。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElement
     */
    @Override
    protected AnnotatedElement getAnnotatedElement() {
        return method;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code method.hashCode()}。
     */
    @Override
    public int hashCode() {
        return method.hashCode();
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || obj.getClass() != MethodMeta.class) {
            return false;
        }
        return method.equals(((MethodMeta) obj).method);
    }

    /**
     * 转换为字符串。其中转换为短整型字符串的步骤交给 {@link #toShortString}。
     */
    @Override
    public String toString() {
        return "MethodMeta{method=" + toShortString() + ", service=" + serviceMeta.toShortString() + '}';
    }

    /**
     * 转换为短整型字符串。结果取自 {@code MethodUtils.toShortString(method)}。
     */
    public String toShortString() {
        return MethodUtils.toShortString(method);
    }

    /**
     * REST 请求到处理方法的映射中的 {@code StreamParameterMeta}。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta} 的约定。
     */
    public static final class StreamParameterMeta extends ParameterMeta {

        /** 类型。保存 {@link #getType} 返回的值。 */
        private final Class<?> type;

        /** 泛化调用标记类型。保存 {@link #getGenericType} 返回的值。 */
        private final Type genericType;

        /** 保存 {@link #getAnnotatedElement} 返回的值。 */
        private final AnnotatedElement element;

        /** 保存 {@link #getAnnotatedElements} 返回的值。 */
        private final List<? extends AnnotatedElement> elements;

        /**
         * 构造时保存泛化调用标记类型、{@code element}、{@code elements}。
         *
         * @param genericType 泛化调用标记类型
         */
        StreamParameterMeta(
                RestToolKit toolKit,
                Type genericType,
                AnnotatedElement element,
                List<? extends AnnotatedElement> elements) {
            super(toolKit, "value");
            type = TypeUtils.getActualType(genericType);
            this.genericType = genericType;
            this.element = element;
            this.elements = elements;
        }

        /**
         * 读取描述。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getDescription
         */
        @Override
        public String getDescription() {
            return "Stream parameter [" + element + "]";
        }

        /**
         * 读取类型。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getType
         */
        @Override
        public Class<?> getType() {
            return type;
        }

        /**
         * 读取泛化调用标记类型。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getGenericType
         */
        @Override
        public Type getGenericType() {
            return genericType;
        }

        /**
         * 返回字段 {@code element}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElement
         */
        @Override
        protected AnnotatedElement getAnnotatedElement() {
            return element;
        }

        /**
         * 返回字段 {@code elements}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElements
         */
        @Override
        public List<? extends AnnotatedElement> getAnnotatedElements() {
            return elements;
        }
    }

    /**
     * REST 请求到处理方法的映射中的 {@code ReturnParameterMeta}。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta} 的约定。
     */
    public static final class ReturnParameterMeta extends ParameterMeta {

        /** 保存 {@link #getAnnotatedElements} 返回的值。 */
        private final List<Method> hierarchy;

        /** 方法。保存 {@link #getMethod} 返回的值。 */
        private final Method method;

        /**
         * 构造时保存{@code hierarchy}、方法。
         *
         * @param method 方法
         */
        ReturnParameterMeta(RestToolKit toolKit, List<Method> hierarchy, Method method) {
            super(toolKit, null);
            this.hierarchy = hierarchy;
            this.method = method;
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
         * 读取类型。结果取自 {@code method.getReturnType()}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getType
         */
        @Override
        public Class<?> getType() {
            return method.getReturnType();
        }

        /**
         * 读取泛化调用标记类型。结果取自 {@code method.getGenericReturnType()}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getGenericType
         */
        @Override
        public Type getGenericType() {
            return method.getGenericReturnType();
        }

        /**
         * 返回字段 {@code hierarchy}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElements
         */
        @Override
        public List<? extends AnnotatedElement> getAnnotatedElements() {
            return hierarchy;
        }

        /**
         * 读取方法。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElement
         */
        @Override
        protected AnnotatedElement getAnnotatedElement() {
            return method;
        }
    }
}
