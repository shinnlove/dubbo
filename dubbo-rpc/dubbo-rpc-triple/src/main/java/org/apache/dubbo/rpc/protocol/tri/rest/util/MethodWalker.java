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
package org.apache.dubbo.rpc.protocol.tri.rest.util;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * 保存Triple 协议调用所需的{@code classes}、方法集合映射表。
 */
public final class MethodWalker {

    /** 由 {@link #walkHierarchy} 添加元素的集合类。 */
    private final Set<Class<?>> classes = new LinkedHashSet<>();

    /** 方法集合映射表的索引，映射类型为 {@code Map<Key, List<Method>>}。 */
    private final Map<Key, List<Method>> methodsMap = new HashMap<>();

    /**
     * 内部调用 {@link #walkHierarchy}。
     *
     * @param clazz Java类型
     */
    public void walk(Class<?> clazz, BiConsumer<Set<Class<?>>, Consumer<Consumer<List<Method>>>> visitor) {
        if (clazz.getName().contains("$$")) {
            clazz = clazz.getSuperclass();
        }

        walkHierarchy(clazz);

        visitor.accept(classes, consumer -> {
            for (Map.Entry<Key, List<Method>> entry : methodsMap.entrySet()) {
                consumer.accept(entry.getValue());
            }
        });
    }

    /**
     * 通过 {@code classes} 追加条目。
     *
     * @param clazz Java类型
     */
    private void walkHierarchy(Class<?> clazz) {
        if (classes.isEmpty() || clazz.getDeclaredAnnotations().length > 0) {
            classes.add(clazz);
        }
        for (Method method : clazz.getDeclaredMethods()) {
            int modifiers = method.getModifiers();
            if ((modifiers & (Modifier.PUBLIC | Modifier.STATIC)) == Modifier.PUBLIC) {
                methodsMap
                        .computeIfAbsent(Key.of(method), k -> new ArrayList<>())
                        .add(method);
            }
        }
        Class<?> superClass = clazz.getSuperclass();
        if (superClass != null && superClass != Object.class) {
            walkHierarchy(superClass);
        }
        for (Class<?> itf : clazz.getInterfaces()) {
            walkHierarchy(itf);
        }
    }

    /**
     * 保存Triple 协议调用所需的名称、方法的形参类型数组。
     */
    private static final class Key {
        /** 名称。 */
        private final String name;

        /** 方法的形参类型数组。 */
        private final Class<?>[] parameterTypes;

        /**
         * 构造时保存名称、方法的形参类型数组。
         *
         * @param name 名称
         * @param parameterTypes 方法的形参类型数组
         */
        private Key(String name, Class<?>[] parameterTypes) {
            this.name = name;
            this.parameterTypes = parameterTypes;
        }

        /**
         * 新建并返回 {@code Key}。
         *
         * @param method 方法
         */
        private static Key of(Method method) {
            return new Key(method.getName(), method.getParameterTypes());
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @param obj 对象
         * @return 条件是否成立
         */
        @Override
        @SuppressWarnings({"EqualsWhichDoesntCheckParameterClass", "EqualsDoesntCheckParameterClass"})
        public boolean equals(Object obj) {
            Key key = (Key) obj;
            return name.equals(key.name) && Arrays.equals(parameterTypes, key.parameterTypes);
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。
         */
        @Override
        public int hashCode() {
            int result = name.hashCode();
            for (Class<?> type : parameterTypes) {
                result = 31 * result + type.hashCode();
            }
            return result;
        }

        /**
         * 转换为字符串。
         */
        @Override
        public String toString() {
            return name + Arrays.toString(parameterTypes);
        }
    }
}
