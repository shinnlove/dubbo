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
package org.apache.dubbo.metadata.definition;

import org.apache.dubbo.metadata.definition.builder.TypeBuilder;
import org.apache.dubbo.metadata.definition.model.TypeDefinition;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * 测试使用的 {@code Test3TypeBuilder}，以 {@link org.apache.dubbo.metadata.definition.builder.TypeBuilder} 作为协作契约。
 *
 * test for sort
 */
public class Test3TypeBuilder implements TypeBuilder {
    // it is smaller than the implements of TypeBuilder
    /**
     * 读取优先级。该实现固定返回 {@code 10}。
     *
     * @return 优先级
     */
    @Override
    public int getPriority() {
        return 10;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @param clazz Java类型
     * @return 条件是否成立
     */
    @Override
    public boolean accept(Class<?> clazz) {
        return false;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param type 类型
     * @param clazz Java类型
     * @param typeCache 类型缓存
     */
    @Override
    public TypeDefinition build(Type type, Class<?> clazz, Map<String, TypeDefinition> typeCache) {
        return null;
    }
}
