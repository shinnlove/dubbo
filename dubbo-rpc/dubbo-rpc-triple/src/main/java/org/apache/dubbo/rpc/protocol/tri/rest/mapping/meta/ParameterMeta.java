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

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.protocol.tri.ReflectionPackableMethod;
import org.apache.dubbo.rpc.protocol.tri.rest.Messages;
import org.apache.dubbo.rpc.protocol.tri.rest.RestException;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit;
import org.apache.dubbo.rpc.protocol.tri.rest.util.TypeUtils;

import javax.annotation.Nullable;

import java.lang.reflect.Type;
import java.util.Collection;

/**
 * REST 请求到处理方法的映射中的 {@code ParameterMeta}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport} 的约定。
 */
public abstract class ParameterMeta extends AnnotationSupport {

    /** 前缀。保存 {@link #getPrefix} 返回的值。 */
    private final String prefix;

    /** 名称。保存 {@link #getName} 返回的值。 */
    private final String name;

    /** 简单。保存 {@link #isSimple} 返回的值。 */
    private Boolean simple;

    /** 实际值类型。 */
    private Class<?> actualType;

    /** 实际值泛化调用标记类型。 */
    private Type actualGenericType;

    /** 保存 {@link #getBeanMeta} 返回的值。 */
    private BeanMeta beanMeta;

    /** 保存 {@link #getNamedValueMeta} 返回的值。 */
    private NamedValueMeta namedValueMeta;

    /**
     * 构造时保存前缀、名称。
     *
     * @param prefix 前缀
     * @param name 名称
     */
    protected ParameterMeta(RestToolKit toolKit, String prefix, String name) {
        super(toolKit);
        this.prefix = prefix;
        this.name = name;
    }

    /**
     * 构造时保存名称。
     *
     * @param name 名称
     */
    protected ParameterMeta(RestToolKit toolKit, String name) {
        super(toolKit);
        prefix = null;
        this.name = name;
    }

    /**
     * 读取前缀。
     *
     * @return 前缀
     */
    public String getPrefix() {
        return prefix;
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    @Nullable
    public String getName() {
        return name;
    }

    /**
     * 读取必填标志名称。名称为空时抛出 {@code RestException}。
     *
     * @return 必填标志名称
     */
    public String getRequiredName() {
        String name = getName();
        if (name == null) {
            throw new RestException(Messages.ARGUMENT_NAME_MISSING, getType());
        }
        return name;
    }

    /**
     * 判断简单条件是否成立。其中读取类型的步骤交给 {@link #getType}。
     *
     * @return 条件是否成立
     */
    public final boolean isSimple() {
        Boolean simple = this.simple;
        if (simple == null) {
            Class<?> type = Collection.class.isAssignableFrom(getType())
                    ? TypeUtils.getNestedActualType(getGenericType(), 0)
                    : getActualType();
            simple = TypeUtils.isSimpleProperty(type);
            this.simple = simple;
        }
        return simple;
    }

    /**
     * 判断流条件是否成立。判定条件为 {@code ReflectionPackableMethod.isStreamType(getType())}。
     *
     * @return 条件是否成立
     */
    public final boolean isStream() {
        return ReflectionPackableMethod.isStreamType(getType());
    }

    /**
     * 读取实际值类型。其中读取类型的步骤交给 {@link #getType}。
     *
     * @return 实际值类型
     */
    public final Class<?> getActualType() {
        Class<?> type = actualType;
        if (type == null) {
            type = getType();
            if (TypeUtils.isWrapperType(type)) {
                type = TypeUtils.getNestedActualType(getGenericType(), 0);
                if (type == null) {
                    type = Object.class;
                }
            }
            actualType = type;
        }
        return type;
    }

    /**
     * 读取实际值泛化调用标记类型。其中读取泛化调用标记类型的步骤交给 {@link #getGenericType}。
     *
     * @return 实际值泛化调用标记类型
     */
    public final Type getActualGenericType() {
        Type type = actualGenericType;
        if (type == null) {
            type = getGenericType();
            if (TypeUtils.isWrapperType(TypeUtils.getActualType(type))) {
                type = TypeUtils.getNestedGenericType(type, 0);
                if (type == null) {
                    type = Object.class;
                }
            }
            actualGenericType = type;
        }
        return type;
    }

    /**
     * 其中读取实际值类型的步骤交给 {@link #getActualType}。
     */
    public final BeanMeta getBeanMeta() {
        BeanMeta beanMeta = this.beanMeta;
        if (beanMeta == null) {
            this.beanMeta = beanMeta = new BeanMeta(getToolKit(), getActualType());
        }
        return beanMeta;
    }

    /**
     * 结果取自 {@code getToolKit().bind(this, request, response)}。
     *
     * @param request 请求
     * @param response 响应
     */
    public final Object bind(HttpRequest request, HttpResponse response) {
        return getToolKit().bind(this, request, response);
    }

    /**
     * 返回路径中使用 {@code namedValueMeta} 作为结果。
     */
    public final NamedValueMeta getNamedValueMeta() {
        NamedValueMeta namedValueMeta = this.namedValueMeta;
        if (namedValueMeta == null) {
            namedValueMeta = getToolKit().getNamedValueMeta(this);
            if (namedValueMeta == null) {
                namedValueMeta = NamedValueMeta.EMPTY;
            }
            this.namedValueMeta = namedValueMeta;
        }
        return namedValueMeta;
    }

    /**
     * 读取下标。该实现固定返回 {@code -1}。
     *
     * @return 下标
     */
    public int getIndex() {
        return -1;
    }

    /**
     * 读取名称。
     *
     * @return 描述
     */
    public String getDescription() {
        return name;
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public abstract Class<?> getType();

    /**
     * 读取泛化调用标记类型。
     *
     * @return 泛化调用标记类型
     */
    public abstract Type getGenericType();

    /**
     * 转换为字符串。其中读取类型的步骤交给 {@link #getType}。
     */
    @Override
    public String toString() {
        return "ParameterMeta{name='" + name + "', type=" + getType() + '}';
    }
}
