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
package org.apache.dubbo.common.serialization;

import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.ConcurrentHashSet;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 保存Dubbo 公共组件所需的类缓存。相关操作从 {@code loadClass} 进入。
 */
public class ClassHolder {
    /** 类缓存的索引，映射类型为 {@code ConcurrentHashMap<String, Set<Class<?>>>}。 */
    private final ConcurrentHashMap<String, Set<Class<?>>> classCache = new ConcurrentHashMap<>();

    /**
     * 相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param clazz Java类型
     */
    public void storeClass(Class<?> clazz) {
        ConcurrentHashMapUtils.computeIfAbsent(classCache, clazz.getName(), k -> new ConcurrentHashSet<>())
                .add(clazz);
    }

    /**
     * 加载类。类列表为空时返回 {@code null}。
     *
     * @param className 类名
     * @param classLoader 类加载器
     * @return 对应的 Java 类型
     */
    public Class<?> loadClass(String className, ClassLoader classLoader) {
        Set<Class<?>> classList = classCache.get(className);
        if (classList == null) {
            return null;
        }
        for (Class<?> clazz : classList) {
            if (classLoader.equals(clazz.getClassLoader())) {
                return clazz;
            }
        }
        return null;
    }
}
