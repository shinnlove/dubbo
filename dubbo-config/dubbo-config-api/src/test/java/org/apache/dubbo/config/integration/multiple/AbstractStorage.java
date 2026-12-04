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
package org.apache.dubbo.config.integration.multiple;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 测试使用的 {@code AbstractStorage}，以 {@link org.apache.dubbo.config.integration.multiple.Storage} 作为协作契约。
 *
 * This abstraction class to implement the basic methods for {@link Storage}.
 *
 * @param <T> The type to store
 */
public abstract class AbstractStorage<T> implements Storage<T> {

    private Map<String, T> storage = new ConcurrentHashMap<>();

    /**
     * 生成键。结果取自 {@code String.format("%s:%d", host, port)}。
     *
     * Generate the key for storage
     *
     * @param host the host in the register center.
     * @param port the port in the register center.
     * @return the generated key with the given host and port.
     */
    private String generateKey(String host, int port) {
        return String.format("%s:%d", host, port);
    }

    /**
     * 结果取自 {@code storage.get(generateKey(host, port))}。
     *
     * {@inheritDoc}
     *
     * @param host 主机名
     * @param port 端口
     */
    @Override
    public T get(String host, int port) {
        return storage.get(generateKey(host, port));
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code storage.put(generateKey(host, port), value)}。
     *
     * {@inheritDoc}
     *
     * @param host 主机名
     * @param port 端口
     * @param value 值
     */
    @Override
    public void put(String host, int port, T value) {
        storage.put(generateKey(host, port), value);
    }

    /**
     * 检查当前状态。判定条件为 {@code storage.containsKey(generateKey(host, port))}。
     *
     * {@inheritDoc}
     *
     * @param host 主机名
     * @param port 端口
     * @return 条件是否成立
     */
    @Override
    public boolean contains(String host, int port) {
        return storage.containsKey(generateKey(host, port));
    }

    /**
     * 结果取自 {@code storage.size()}。
     *
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return storage.size();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code storage.clear()}。
     *
     * {@inheritDoc}
     */
    @Override
    public void clear() {
        storage.clear();
    }
}
