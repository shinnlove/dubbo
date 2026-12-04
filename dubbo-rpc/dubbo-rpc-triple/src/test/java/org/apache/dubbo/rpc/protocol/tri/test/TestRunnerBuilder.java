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
package org.apache.dubbo.rpc.protocol.tri.test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static java.util.Objects.requireNonNull;

public final class TestRunnerBuilder {

    private final List<TProvider<?>> providers = new ArrayList<>();

    /**
     * 新建并返回 {@code TestRunnerBuilder}。
     */
    public static TestRunnerBuilder builder() {
        return new TestRunnerBuilder();
    }

    /**
     * 结果取自 {@code builder().provider(service)}。
     *
     * @param service 服务
     */
    public static TestRunnerBuilder of(Object service) {
        return builder().provider(service);
    }

    /**
     * 结果取自 {@code builder().provider(type, service)}。
     *
     * @param type 类型
     * @param service 服务
     */
    public static <T> TestRunnerBuilder of(Class<T> type, T service) {
        return builder().provider(type, service);
    }

    /**
     * 通过 {@code providers} 追加条目。
     *
     * @param type 类型
     * @param service 服务
     * @param parameters 参数集合
     */
    public <T> TestRunnerBuilder provider(Class<T> type, T service, Map<String, String> parameters) {
        providers.add(new TProvider<>(requireNonNull(type), requireNonNull(service), parameters));
        return this;
    }

    /**
     * 结果取自 {@code provider(type, service, Collections.emptyMap())}。
     *
     * @param type 类型
     * @param service 服务
     */
    public <T> TestRunnerBuilder provider(Class<T> type, T service) {
        return provider(type, service, Collections.emptyMap());
    }

    /**
     * 通过 {@code providers} 追加条目。
     *
     * @param service 服务
     * @param parameters 参数集合
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public TestRunnerBuilder provider(Object service, Map<String, String> parameters) {
        requireNonNull(service);
        Class<?>[] interfaces = service.getClass().getInterfaces();
        providers.add(new TProvider(interfaces[0], service, parameters));
        return this;
    }

    /**
     * 结果取自 {@code provider(service, Collections.emptyMap())}。
     *
     * @param service 服务
     */
    public TestRunnerBuilder provider(Object service) {
        return provider(service, Collections.emptyMap());
    }

    /**
     * 新建并返回 {@code TestRunnerImpl}。
     */
    public TestRunner build() {
        return new TestRunnerImpl(providers);
    }

    /**
     * 供Triple 协议调用测试使用的 {@code TProvider}。
     */
    static final class TProvider<T> {
        /** 测试使用的类型。 */
        final Class<T> type;

        /** 测试使用的服务。 */
        final T service;

        /** 测试使用的参数集合。 */
        final Map<String, String> parameters;

        /**
         * 构造时保存类型、服务、参数集合。
         *
         * @param type 类型
         * @param service 服务
         * @param parameters 参数集合
         */
        TProvider(Class<T> type, T service, Map<String, String> parameters) {
            this.type = type;
            this.service = service;
            this.parameters = parameters;
        }
    }
}
