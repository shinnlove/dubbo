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

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.lang.reflect.Type;
import java.util.List;

/**
 * REST 请求到处理方法的映射中的 {@code MethodParameterMeta}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta} 的约定。
 */
public final class MethodParameterMeta extends ParameterMeta {

    /** 保存 {@link #getHierarchy} 返回的值。 */
    private final List<Parameter> hierarchy;

    /** 参数。保存 {@link #getParameter} 返回的值。 */
    private final Parameter parameter;

    /** 下标。保存 {@link #getIndex} 返回的值。 */
    private final int index;

    /** 保存 {@link #getMethodMeta} 返回的值。 */
    private final MethodMeta methodMeta;

    /**
     * 构造时保存{@code hierarchy}、下标、{@code methodMeta}。
     *
     * @param name 名称
     * @param index 下标
     */
    public MethodParameterMeta(List<Parameter> hierarchy, String name, int index, MethodMeta methodMeta) {
        super(methodMeta.getToolKit(), name);
        this.hierarchy = hierarchy;
        parameter = hierarchy.get(0);
        this.index = index;
        this.methodMeta = methodMeta;
    }

    /**
     * 返回字段 {@code hierarchy}。
     */
    public List<Parameter> getHierarchy() {
        return hierarchy;
    }

    /**
     * 读取参数。
     *
     * @return 参数
     */
    public Parameter getParameter() {
        return parameter;
    }

    /**
     * 读取下标。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getIndex
     */
    @Override
    public int getIndex() {
        return index;
    }

    /**
     * 返回字段 {@code methodMeta}。
     */
    public MethodMeta getMethodMeta() {
        return methodMeta;
    }

    /**
     * 读取类型。结果取自 {@code parameter.getType()}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getType
     */
    @Override
    public Class<?> getType() {
        return parameter.getType();
    }

    /**
     * 读取泛化调用标记类型。结果取自 {@code parameter.getParameterizedType()}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getGenericType
     */
    @Override
    public Type getGenericType() {
        return parameter.getParameterizedType();
    }

    /**
     * 读取描述。其中读取方法的步骤交给 {@link #getMethod}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getDescription
     */
    @Override
    public String getDescription() {
        return "parameter [" + getMethod() + "] in {" + index + "}";
    }

    /**
     * 读取方法。结果取自 {@code methodMeta.getMethod()}。
     *
     * @return 方法
     */
    public Method getMethod() {
        return methodMeta.getMethod();
    }

    /**
     * 读取参数。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElement
     */
    @Override
    protected AnnotatedElement getAnnotatedElement() {
        return parameter;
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
     * 返回对象的散列值，供哈希集合定位条目。其中读取方法的步骤交给 {@link #getMethod}。
     */
    @Override
    public int hashCode() {
        return 31 * getMethod().hashCode() + index;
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
        if (obj == null || obj.getClass() != MethodParameterMeta.class) {
            return false;
        }
        MethodParameterMeta other = (MethodParameterMeta) obj;
        return getMethod().equals(other.getMethod()) && index == other.index;
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#toString
     */
    @Override
    public String toString() {
        return "MethodParameterMeta{parameter=" + parameter + '}';
    }
}
