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

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.rest.ParamType;
import org.apache.dubbo.rpc.protocol.tri.rest.Messages;
import org.apache.dubbo.rpc.protocol.tri.rest.RestException;

import java.lang.reflect.Type;
import java.util.Arrays;

/**
 * 保存REST 请求到处理方法的映射所需的名称、必填标志、缺省值。
 */
public class NamedValueMeta {

    public static final NamedValueMeta EMPTY = new NamedValueMeta();

    /** 名称。由 {@link #setName} 更新，{@link #name} 读取。 */
    private String name;

    /** 必填标志。保存 {@link #required} 返回的值。 */
    private final boolean required;

    /** 缺省值。保存 {@link #defaultValue} 返回的值。 */
    private final String defaultValue;

    /** 参数类型。由 {@link #setParamType} 更新，{@link #paramType} 读取。 */
    private ParamType paramType;

    /** 类型。由 {@link #setType} 更新，{@link #type} 读取。 */
    private Class<?> type;

    /** 泛化调用标记类型。由 {@link #setGenericType} 更新，{@link #genericType} 读取。 */
    private Type genericType;

    /** 由 {@link #setNestedTypes} 更新，{@link #nestedTypes} 读取。 */
    private Class<?>[] nestedTypes;

    /** 参数。由 {@link #setParameter} 更新，{@link #parameter} 读取。 */
    private ParameterMeta parameter;

    /**
     * 构造时保存名称、必填标志、缺省值。
     *
     * @param name 名称
     * @param required 必填标志
     * @param defaultValue 缺省值
     */
    public NamedValueMeta(String name, boolean required, String defaultValue) {
        this.name = name;
        this.required = required;
        this.defaultValue = defaultValue;
    }

    /**
     * 构造时保存名称、必填标志。
     *
     * @param name 名称
     * @param required 必填标志
     */
    public NamedValueMeta(String name, boolean required) {
        this.name = name;
        this.required = required;
        defaultValue = null;
    }

    /**
     * 初始化 {@code NamedValueMeta}。
     */
    public NamedValueMeta() {
        required = false;
        defaultValue = null;
    }

    /**
     * 名称为空时抛出 {@code RestException}。
     */
    public String name() {
        if (name == null) {
            throw new RestException(Messages.ARGUMENT_NAME_MISSING, type);
        }
        return name;
    }

    /**
     * 设置名称。返回当前对象以便连续配置。
     *
     * @param name 名称
     */
    public NamedValueMeta setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * 判断名称空值条件是否成立。判定条件为 {@code StringUtils.isEmpty(name)}。
     *
     * @return 条件是否成立
     */
    public boolean isNameEmpty() {
        return StringUtils.isEmpty(name);
    }

    /**
     * 读取必填标志。
     *
     * @return 条件是否成立
     */
    public boolean required() {
        return required;
    }

    /**
     * 读取缺省值。
     */
    public String defaultValue() {
        return defaultValue;
    }

    /**
     * 读取参数类型。
     */
    public ParamType paramType() {
        return paramType;
    }

    /**
     * 设置参数类型。返回当前对象以便连续配置。
     *
     * @param paramType 参数类型
     */
    public NamedValueMeta setParamType(ParamType paramType) {
        this.paramType = paramType;
        return this;
    }

    /**
     * 读取类型。
     *
     * @return 对应的 Java 类型
     */
    public Class<?> type() {
        return type;
    }

    /**
     * 设置类型。返回当前对象以便连续配置。
     *
     * @param type 类型
     */
    public NamedValueMeta setType(Class<?> type) {
        this.type = type;
        return this;
    }

    /**
     * 读取泛化调用标记类型。
     */
    public Type genericType() {
        return genericType;
    }

    /**
     * 设置泛化调用标记类型。返回当前对象以便连续配置。
     *
     * @param genericType 泛化调用标记类型
     */
    public NamedValueMeta setGenericType(Type genericType) {
        this.genericType = genericType;
        return this;
    }

    /**
     * 返回字段 {@code nestedTypes}。
     *
     * @return 对应的 Java 类型
     */
    public Class<?>[] nestedTypes() {
        return nestedTypes;
    }

    /**
     * 将 {@code nestedTypes} 保存到字段 {@code nestedTypes}。返回当前对象以便连续配置。
     */
    public NamedValueMeta setNestedTypes(Class<?>[] nestedTypes) {
        this.nestedTypes = nestedTypes;
        return this;
    }

    /**
     * 返回路径中使用 {@code nestedTypes == null ? null : nestedTypes[0]} 作为结果。
     *
     * @return 对应的 Java 类型
     */
    public Class<?> nestedType() {
        return nestedTypes == null ? null : nestedTypes[0];
    }

    /**
     * 返回路径中使用 {@code nestedTypes == null || nestedTypes.length <= index ? null : nestedTypes[index]} 作为结果。
     *
     * @param index 下标
     * @return 对应的 Java 类型
     */
    public Class<?> nestedType(int index) {
        return nestedTypes == null || nestedTypes.length <= index ? null : nestedTypes[index];
    }

    /**
     * 读取参数。
     */
    public ParameterMeta parameter() {
        return parameter;
    }

    /**
     * 设置参数。返回当前对象以便连续配置。
     *
     * @param parameter 参数
     */
    public NamedValueMeta setParameter(ParameterMeta parameter) {
        this.parameter = parameter;
        return this;
    }

    /**
     * 转换为字符串。相关处理委托给 {@code sb.append}。
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("NamedValueMeta{name='");
        sb.append(name).append('\'');
        if (required) {
            sb.append(", required=true");
        }
        if (defaultValue != null) {
            sb.append(", defaultValue='").append(defaultValue).append('\'');
        }
        if (paramType != null) {
            sb.append(", paramType=").append(paramType);
        }
        if (type != null) {
            sb.append(", type=").append(type);
            if (genericType != type) {
                sb.append(", genericType=").append(genericType);
            }
        }
        if (nestedTypes != null) {
            sb.append(", nestedTypes=").append(Arrays.toString(nestedTypes));
        }
        sb.append('}');
        return sb.toString();
    }
}
