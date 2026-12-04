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

import org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit;
import org.apache.dubbo.rpc.protocol.tri.rest.util.TypeUtils;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Type;

/**
 * REST 请求到处理方法的映射中的 {@code TypeParameterMeta}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta} 的约定。
 */
public final class TypeParameterMeta extends ParameterMeta {

    /** 类型。保存 {@link #getGenericType} 返回的值。 */
    private final Type type;

    /**
     * 构造时保存类型。
     *
     * @param type 类型
     */
    public TypeParameterMeta(RestToolKit toolKit, Type type) {
        super(toolKit, null);
        this.type = type;
    }

    /**
     * 构造时保存类型。
     *
     * @param type 类型
     */
    public TypeParameterMeta(Type type) {
        super(null, null);
        this.type = type;
    }

    /**
     * 读取类型。结果取自 {@code TypeUtils.getActualType(type)}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getType
     */
    @Override
    public Class<?> getType() {
        return TypeUtils.getActualType(type);
    }

    /**
     * 读取类型。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getGenericType
     */
    @Override
    public Type getGenericType() {
        return type;
    }

    /**
     * 结果取自 {@code getActualType()}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElement
     */
    @Override
    protected AnnotatedElement getAnnotatedElement() {
        return getActualType();
    }
}
