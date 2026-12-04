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
package org.apache.dubbo.common.utils;

import org.apache.dubbo.rpc.model.FrameworkModel;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 框架公共工具中的 {@code DefaultParameterNameReader}。
 * 承接 {@link org.apache.dubbo.common.utils.ParameterNameReader} 的约定。
 * 主要处理入口为 {@code readParameterNames}。
 */
public final class DefaultParameterNameReader implements ParameterNameReader {

    /** 缓存的索引，映射类型为 {@code Map<Object, Optional<String[]>>}。 */
    private final Map<Object, Optional<String[]>> cache = CollectionUtils.newConcurrentHashMap();

    private final List<ParameterNameReader> readers;

    /**
     * 使用框架作用域模型 创建 {@code DefaultParameterNameReader}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public DefaultParameterNameReader(FrameworkModel frameworkModel) {
        readers = frameworkModel.getActivateExtensions(ParameterNameReader.class);
    }

    /**
     * 读取参数名称集合。相关处理委托给 {@code cache.computeIfAbsent}。
     *
     * @param method 方法
     * @see org.apache.dubbo.common.utils.ParameterNameReader#readParameterNames(java.lang.reflect.Method)
     */
    @Override
    public String[] readParameterNames(Method method) {
        return cache.computeIfAbsent(method, k -> {
                    String[] names = readByReflection(method.getParameters());
                    if (names == null) {
                        for (ParameterNameReader reader : readers) {
                            names = reader.readParameterNames(method);
                            if (names != null) {
                                break;
                            }
                        }
                    }
                    return Optional.ofNullable(names);
                })
                .orElse(null);
    }

    /**
     * 读取参数名称集合。相关处理委托给 {@code cache.computeIfAbsent}。
     *
     * @see org.apache.dubbo.common.utils.ParameterNameReader#readParameterNames(java.lang.reflect.Constructor)
     */
    @Override
    public String[] readParameterNames(Constructor<?> ctor) {
        return cache.computeIfAbsent(ctor, k -> {
                    String[] names = readByReflection(ctor.getParameters());
                    if (names == null) {
                        for (ParameterNameReader reader : readers) {
                            names = reader.readParameterNames(ctor);
                            if (names != null) {
                                break;
                            }
                        }
                    }
                    return Optional.ofNullable(names);
                })
                .orElse(null);
    }

    /**
     * {@code len == 0} 成立时返回 {@code StringUtils.EMPTY_STRING_ARRAY}。
     * 相关处理委托给 {@code param.isNamePresent}。
     *
     * @param parameters 参数集合
     */
    private static String[] readByReflection(Parameter[] parameters) {
        int len = parameters.length;
        if (len == 0) {
            return StringUtils.EMPTY_STRING_ARRAY;
        }
        String[] names = new String[len];
        for (int i = 0; i < len; i++) {
            Parameter param = parameters[i];
            if (!param.isNamePresent()) {
                return null;
            }
            names[i] = param.getName();
        }
        return names;
    }
}
