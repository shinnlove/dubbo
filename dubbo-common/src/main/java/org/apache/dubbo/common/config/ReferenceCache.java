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
package org.apache.dubbo.common.config;

import org.apache.dubbo.config.ReferenceConfigBase;

import java.util.List;

/**
 * Dubbo 配置的接口。调用方可通过 {@code get} 使用这一契约。
 */
public interface ReferenceCache {
    /**
     * 结果取自 {@code get(referenceConfig, true)}。
     *
     * @param referenceConfig 消费者引用配置
     */
    @SuppressWarnings("unchecked")
    default <T> T get(ReferenceConfigBase<T> referenceConfig) {
        return get(referenceConfig, true);
    }

    /**
     * 实现 {@code get} 时以消费者引用配置、{@code check}为输入，返回 {@code T} 类型的结果。
     *
     * @param referenceConfig 消费者引用配置
     */
    @SuppressWarnings("unchecked")
    <T> T get(ReferenceConfigBase<T> referenceConfig, boolean check);

    /**
     * 实现 {@code get} 时以键、类型为输入，返回 {@code T} 类型的结果。
     *
     * @param key 键
     * @param type 类型
     */
    @SuppressWarnings("unchecked")
    <T> T get(String key, Class<T> type);

    /**
     * 实现 {@code get} 时以键为输入，返回 {@code T} 类型的结果。
     *
     * @param key 键
     */
    @SuppressWarnings("unchecked")
    <T> T get(String key);

    /**
     * 实现 {@code getAll} 时以类型为输入，返回 {@code List<T>} 类型的结果。
     *
     * @param type 类型
     */
    @SuppressWarnings("unchecked")
    <T> List<T> getAll(Class<T> type);

    /**
     * 实现 {@code get} 时以类型为输入，返回 {@code T} 类型的结果。
     *
     * @param type 类型
     */
    @SuppressWarnings("unchecked")
    <T> T get(Class<T> type);

    /**
     * 实现 {@code check} 时以消费者引用配置、超时时间为输入。
     *
     * @param referenceConfig 消费者引用配置
     * @param timeout 超时时间
     */
    @SuppressWarnings("unchecked")
    <T> void check(ReferenceConfigBase<T> referenceConfig, long timeout);

    /**
     * 实现 {@code check} 时以键、类型为输入。
     *
     * @param key 键
     * @param type 类型
     * @param timeout 超时时间
     */
    void check(String key, Class<?> type, long timeout);

    /**
     * 实现 {@code destroy} 时以键、类型为输入。
     *
     * @param key 键
     * @param type 类型
     */
    void destroy(String key, Class<?> type);

    /**
     * 实现 {@code destroy} 时以类型为输入。
     *
     * @param type 类型
     */
    void destroy(Class<?> type);

    /**
     * 实现 {@code destroy} 时以消费者引用配置为输入。
     *
     * @param referenceConfig 消费者引用配置
     */
    <T> void destroy(ReferenceConfigBase<T> referenceConfig);

    void destroyAll();
}
