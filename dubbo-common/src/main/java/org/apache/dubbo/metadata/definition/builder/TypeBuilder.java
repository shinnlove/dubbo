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
package org.apache.dubbo.metadata.definition.builder;

import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.common.lang.Prioritized;
import org.apache.dubbo.metadata.definition.model.TypeDefinition;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * 服务元数据的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 *
 * 2015/1/27.
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface TypeBuilder extends Prioritized {

    /**
     * 实现 {@code accept} 时以Java类型为输入，返回 {@code boolean} 类型的结果。
     *
     * Whether the build accept the class passed in.
     *
     * @param clazz Java类型
     * @return 条件是否成立
     */
    boolean accept(Class<?> clazz);

    /**
     * 实现 {@code build} 时以类型、Java类型为输入，返回 {@code TypeDefinition} 类型的结果。
     *
     * Build type definition with the type or class.
     *
     * @param type 类型
     * @param clazz Java类型
     * @param typeCache 类型缓存
     */
    TypeDefinition build(Type type, Class<?> clazz, Map<String, TypeDefinition> typeCache);
}
