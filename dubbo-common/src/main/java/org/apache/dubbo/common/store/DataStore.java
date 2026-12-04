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
package org.apache.dubbo.common.store;

import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

import java.util.Map;

/**
 * Dubbo 公共组件的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(value = "simple", scope = ExtensionScope.APPLICATION)
public interface DataStore {

    /**
     * 实现 {@code get} 时以{@code componentName}为输入，返回 {@code Map<String, Object>} 类型的结果。
     *
     * return a snapshot value of componentName
     */
    Map<String, Object> get(String componentName);

    /**
     * 实现 {@code get} 时以{@code componentName}、键为输入，返回 {@code Object} 类型的结果。
     *
     * @param key 键
     */
    Object get(String componentName, String key);

    /**
     * 实现 {@code put} 时以{@code componentName}、键为输入。
     *
     * @param key 键
     * @param value 值
     */
    void put(String componentName, String key, Object value);

    /**
     * 实现 {@code remove} 时以{@code componentName}、键为输入。
     *
     * @param key 键
     */
    void remove(String componentName, String key);

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    default void addListener(DataStoreUpdateListener dataStoreUpdateListener) {}
}
