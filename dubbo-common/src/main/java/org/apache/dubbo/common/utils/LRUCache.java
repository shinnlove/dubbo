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

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;

/**
 * 框架公共工具中的 {@code LRUCache}。承接 {@code LinkedHashMap} 的约定。
 *
 * A 'least recently used' cache based on LinkedHashMap.
 *
 * @param <K> key
 * @param <V> value
 */
public class LRUCache<K, V> extends LinkedHashMap<K, V> {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -5167631809472116969L;

    private static final float DEFAULT_LOAD_FACTOR = 0.75f;

    /** 默认最大值容量的取值为 {@code 1000}。 */
    private static final int DEFAULT_MAX_CAPACITY = 1000;

    /** 锁。 */
    private final Lock lock = new ReentrantLock();

    /** 最大值容量。保存 {@link #getMaxCapacity} 返回的值。 */
    private volatile int maxCapacity;

    /**
     * 沿用本类的构造流程，以 {@code DEFAULT_MAX_CAPACITY} 作为委托参数。
     */
    public LRUCache() {
        this(DEFAULT_MAX_CAPACITY);
    }

    /**
     * 构造时保存最大值容量。
     *
     * @param maxCapacity 最大值容量
     */
    public LRUCache(int maxCapacity) {
        super(16, DEFAULT_LOAD_FACTOR, true);
        this.maxCapacity = maxCapacity;
    }

    /**
     * 检查当前状态。判定条件为 {@code size() > maxCapacity}。
     *
     * @return 条件是否成立
     */
    @Override
    protected boolean removeEldestEntry(java.util.Map.Entry<K, V> eldest) {
        return size() > maxCapacity;
    }

    /**
     * 检查是否包含键。相关处理委托给 {@code lock.lock}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    @Override
    public boolean containsKey(Object key) {
        lock.lock();
        try {
            return super.containsKey(key);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 相关处理委托给 {@code lock.lock}。
     *
     * @param key 键
     */
    @Override
    public V get(Object key) {
        lock.lock();
        try {
            return super.get(key);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 通过 {@code super} 记录键值映射。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public V put(K key, V value) {
        lock.lock();
        try {
            return super.put(key, value);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 通过 {@code super} 移除相应条目。
     *
     * @param key 键
     */
    @Override
    public V remove(Object key) {
        lock.lock();
        try {
            return super.remove(key);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 相关处理委托给 {@code lock.lock}。
     */
    @Override
    public int size() {
        lock.lock();
        try {
            return super.size();
        } finally {
            lock.unlock();
        }
    }

    /**
     * 执行期间清空 {@code super}。
     */
    @Override
    public void clear() {
        lock.lock();
        try {
            super.clear();
        } finally {
            lock.unlock();
        }
    }

    /**
     * 通过 {@code super} 保留先前已登记的值。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public V putIfAbsent(K key, V value) {
        lock.lock();
        try {
            return super.putIfAbsent(key, value);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 相关处理委托给 {@code lock.lock}。
     *
     * @param key 键
     */
    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> fn) {
        V value = get(key);
        if (value == null) {
            lock.lock();
            try {
                return super.computeIfAbsent(key, fn);
            } finally {
                lock.unlock();
            }
        }
        return value;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code lock.lock()}。
     */
    public void lock() {
        lock.lock();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code lock.unlock()}。
     */
    public void releaseLock() {
        lock.unlock();
    }

    /**
     * 读取最大值容量。
     *
     * @return 最大值容量
     */
    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * 设置最大值容量。内部调用 {@link #trimToSize}。
     *
     * @param maxCapacity 最大值容量
     */
    public void setMaxCapacity(int maxCapacity) {
        lock.lock();
        try {
            this.maxCapacity = maxCapacity;
            trimToSize();
        } finally {
            lock.unlock();
        }
    }

    /**
     * 通过 {@code it} 移除相应条目。
     */
    private void trimToSize() {
        while (super.size() > maxCapacity) {
            Iterator<Map.Entry<K, V>> it = super.entrySet().iterator();
            if (it.hasNext()) {
                it.next();
                it.remove();
            }
        }
    }
}
