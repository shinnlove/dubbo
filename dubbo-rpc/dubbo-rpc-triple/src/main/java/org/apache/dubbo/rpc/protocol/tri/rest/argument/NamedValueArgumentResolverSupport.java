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
package org.apache.dubbo.rpc.protocol.tri.rest.argument;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.rest.ParamType;
import org.apache.dubbo.rpc.protocol.tri.rest.Messages;
import org.apache.dubbo.rpc.protocol.tri.rest.RestParameterException;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.NamedValueMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.util.TypeUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/**
 * 保存REST 方法参数解析所需的缓存。相关操作从 {@code resolve} 进入。
 */
public abstract class NamedValueArgumentResolverSupport {

    /** 缓存的索引，映射类型为 {@code Map<ParameterMeta, NamedValueMeta>}。 */
    protected final Map<ParameterMeta, NamedValueMeta> cache = CollectionUtils.newConcurrentHashMap();

    /**
     * {@code type.isArray() || Collection.class.isAssignableFrom(type)} 成立时返回 {@code resolveCollectionValue(meta, request, response)}。
     * 其中解析集合值的步骤交给 {@link #resolveCollectionValue}。
     *
     * @param request 请求
     * @param response 响应
     */
    protected final Object resolve(NamedValueMeta meta, HttpRequest request, HttpResponse response) {
        Class<?> type = meta.type();
        if (type.isArray() || Collection.class.isAssignableFrom(type)) {
            return resolveCollectionValue(meta, request, response);
        }
        if (Map.class.isAssignableFrom(type)) {
            return resolveMapValue(meta, request, response);
        }
        Object arg = resolveValue(meta, request, response);
        if (arg != null) {
            return filterValue(arg, meta);
        }
        arg = meta.defaultValue();
        if (arg != null) {
            return arg;
        }
        if (meta.required()) {
            throw new RestParameterException(Messages.ARGUMENT_VALUE_MISSING, meta.name(), type);
        }
        return null;
    }

    /**
     * 其中读取参数类型的步骤交给 {@link #getParamType}。
     *
     * @param parameter 参数
     */
    protected final NamedValueMeta updateNamedValueMeta(ParameterMeta parameter, NamedValueMeta meta) {
        if (meta.isNameEmpty()) {
            meta.setName(parameter.getName());
        }
        if (meta.paramType() == null) {
            meta.setParamType(getParamType(meta));
        }
        Class<?> type = parameter.getActualType();
        meta.setType(type);
        meta.setGenericType(parameter.getActualGenericType());
        if (type.isArray()) {
            meta.setNestedTypes(new Class<?>[] {type});
        } else {
            meta.setNestedTypes(TypeUtils.getNestedActualTypes(meta.genericType()));
        }
        meta.setParameter(parameter);
        return meta;
    }

    /**
     * 读取参数类型。该实现固定返回 {@code null}。
     *
     * @return 参数类型
     */
    protected ParamType getParamType(NamedValueMeta meta) {
        return null;
    }

    /**
     * 结果取自 {@code meta.defaultValue()}。
     */
    protected String emptyDefaultValue(NamedValueMeta meta) {
        return meta.defaultValue();
    }

    /**
     * 解析值。
     *
     * @param request 请求
     * @param response 响应
     */
    protected abstract Object resolveValue(NamedValueMeta meta, HttpRequest request, HttpResponse response);

    /**
     * 筛选值。
     *
     * @param value 值
     */
    protected Object filterValue(Object value, NamedValueMeta meta) {
        return value;
    }

    /**
     * 解析集合值。结果取自 {@code resolveValue(meta, request, response)}。
     *
     * @param request 请求
     * @param response 响应
     */
    protected Object resolveCollectionValue(NamedValueMeta meta, HttpRequest request, HttpResponse response) {
        return resolveValue(meta, request, response);
    }

    /**
     * 解析映射表值。其中解析值的步骤交给 {@link #resolveValue}。
     *
     * @param request 请求
     * @param response 响应
     */
    protected Object resolveMapValue(NamedValueMeta meta, HttpRequest request, HttpResponse response) {
        Object value = resolveValue(meta, request, response);
        return value instanceof Map ? value : Collections.singletonMap(meta.name(), value);
    }
}
