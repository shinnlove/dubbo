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

import javax.annotation.Nullable;

import java.lang.reflect.Type;

/**
 * REST 方法参数解析的接口。实现者通过 {@code convert} 参与处理。
 */
public interface TypeConverter {

    /**
     * 实现 {@code convert} 时以来源、目标类为输入，返回 {@code T} 类型的结果。
     *
     * @param source 来源
     * @param targetClass 目标类
     */
    @Nullable
    <T> T convert(Object source, Class<T> targetClass);

    /**
     * 实现 {@code convert} 时以来源、目标类型为输入，返回 {@code T} 类型的结果。
     *
     * @param source 来源
     * @param targetType 目标类型
     */
    @Nullable
    <T> T convert(Object source, Type targetType);
}
