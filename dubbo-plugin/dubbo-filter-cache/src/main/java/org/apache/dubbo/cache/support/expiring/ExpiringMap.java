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
package org.apache.dubbo.cache.support.expiring;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 调用结果缓存中的 {@code ExpiringMap}。承接 {@code Map} 的约定。
 *
 * can be expired map
 * Contains a background thread that periodically checks if the data is out of date
 */
public class ExpiringMap<K, V> implements Map<K, V> {

    /**
     * default time to live (second)
     */
    private static final int DEFAULT_TIME_TO_LIVE = 180;

    /**
     * {@code DEFAULT_EXPIRATION_INTERVAL}的取值为 {@code 1}。
     *
     * default expire check interval (second)
     */
    private static final int DEFAULT_EXPIRATION_INTERVAL = 1;

    private static final AtomicInteger expireCount = new AtomicInteger(1);

    /** 委托对象映射表的索引，映射类型为 {@code ConcurrentHashMap<K, ExpiryObject>}。 */
    private final ConcurrentHashMap<K, ExpiryObject> delegateMap;

    /** 保存 {@link #getExpireThread} 返回的值。 */
    private final ExpireThread expireThread;

    /**
     * 沿用本类的构造流程，以 {@code DEFAULT_TIME_TO_LIVE, DEFAULT_EXPIRATION_INTERVAL} 作为委托参数。
     */
    public ExpiringMap() {
        this(DEFAULT_TIME_TO_LIVE, DEFAULT_EXPIRATION_INTERVAL);
    }

    /**
     * 沿用本类的构造流程，以 {@code timeToLive, DEFAULT_EXPIRATION_INTERVAL} 作为委托参数。
     *
     * Constructor
     *
     * @param timeToLive time to live (second)
     */
    public ExpiringMap(int timeToLive) {
        this(timeToLive, DEFAULT_EXPIRATION_INTERVAL);
    }

    /**
     * 沿用本类的构造流程，以 {@code new ConcurrentHashMap<>(), timeToLive, expirationInterval} 作为委托参数。
     */
    public ExpiringMap(int timeToLive, int expirationInterval) {
        this(new ConcurrentHashMap<>(), timeToLive, expirationInterval);
    }

    /**
     * 构造时保存委托对象映射表。
     *
     * @param delegateMap 委托对象映射表
     */
    private ExpiringMap(ConcurrentHashMap<K, ExpiryObject> delegateMap, int timeToLive, int expirationInterval) {
        this.delegateMap = delegateMap;
        this.expireThread = new ExpireThread();
        expireThread.setTimeToLive(timeToLive);
        expireThread.setExpirationInterval(expirationInterval);
    }

    /**
     * {@code answer}为空时返回 {@code null}。通过 {@code delegateMap} 记录键值映射。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public V put(K key, V value) {
        ExpiryObject answer = delegateMap.put(key, new ExpiryObject(key, value, System.currentTimeMillis()));
        if (answer == null) {
            return null;
        }
        return answer.getValue();
    }

    /**
     * 通过 {@code delegateMap} 移除相应条目。
     *
     * @param key 键
     */
    @Override
    public V get(Object key) {
        ExpiryObject object = delegateMap.get(key);
        if (object != null) {
            long timeIdle = System.currentTimeMillis() - object.getLastAccessTime();
            int timeToLive = expireThread.getTimeToLive();
            if (timeToLive > 0 && timeIdle >= timeToLive * 1000L) {
                delegateMap.remove(object.getKey());
                return null;
            }
            object.setLastAccessTime(System.currentTimeMillis());
            return object.getValue();
        }
        return null;
    }

    /**
     * {@code answer}为空时返回 {@code null}。通过 {@code delegateMap} 移除相应条目。
     *
     * @param key 键
     */
    @Override
    public V remove(Object key) {
        ExpiryObject answer = delegateMap.remove(key);
        if (answer == null) {
            return null;
        }
        return answer.getValue();
    }

    /**
     * 检查是否包含键。判定条件为 {@code delegateMap.containsKey(key)}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    @Override
    public boolean containsKey(Object key) {
        return delegateMap.containsKey(key);
    }

    /**
     * 检查是否包含值。判定条件为 {@code delegateMap.containsValue(value)}。
     *
     * @param value 值
     * @return 条件是否成立
     */
    @Override
    public boolean containsValue(Object value) {
        return delegateMap.containsValue(value);
    }

    /**
     * 结果取自 {@code delegateMap.size()}。
     */
    @Override
    public int size() {
        return delegateMap.size();
    }

    /**
     * 判断空值条件是否成立。判定条件为 {@code delegateMap.isEmpty()}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isEmpty() {
        return delegateMap.isEmpty();
    }

    /**
     * 执行期间清空 {@code delegateMap}。
     */
    @Override
    public void clear() {
        delegateMap.clear();
        expireThread.stopExpiring();
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code delegateMap.hashCode()}。
     */
    @Override
    public int hashCode() {
        return delegateMap.hashCode();
    }

    /**
     * 结果取自 {@code delegateMap.keySet()}。
     */
    @Override
    public Set<K> keySet() {
        return delegateMap.keySet();
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        return delegateMap.equals(obj);
    }

    /**
     * 内部调用 {@link #put}。
     */
    @Override
    public void putAll(Map<? extends K, ? extends V> inMap) {
        for (Entry<? extends K, ? extends V> e : inMap.entrySet()) {
            this.put(e.getKey(), e.getValue());
        }
    }

    /**
     * 通过 {@code list} 追加条目。
     */
    @Override
    public Collection<V> values() {
        List<V> list = new ArrayList<>();
        Set<Entry<K, ExpiryObject>> delegatedSet = delegateMap.entrySet();
        for (Entry<K, ExpiryObject> entry : delegatedSet) {
            ExpiryObject value = entry.getValue();
            list.add(value.getValue());
        }
        return list;
    }

    @Override
    public Set<Entry<K, V>> entrySet() {
        throw new UnsupportedOperationException();
    }

    /**
     * 返回字段 {@code expireThread}。
     */
    public ExpireThread getExpireThread() {
        return expireThread;
    }

    /**
     * 结果取自 {@code expireThread.getExpirationInterval()}。
     */
    public int getExpirationInterval() {
        return expireThread.getExpirationInterval();
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code expireThread.setExpirationInterval(expirationInterval)}。
     */
    public void setExpirationInterval(int expirationInterval) {
        expireThread.setExpirationInterval(expirationInterval);
    }

    /**
     * 结果取自 {@code expireThread.getTimeToLive()}。
     */
    public int getTimeToLive() {
        return expireThread.getTimeToLive();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code expireThread.setTimeToLive(timeToLive)}。
     */
    public void setTimeToLive(int timeToLive) {
        expireThread.setTimeToLive(timeToLive);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ExpiringMap{" + "delegateMap="
                + delegateMap.toString() + ", expireThread="
                + expireThread.toString() + '}';
    }

    /**
     * 保存调用结果缓存所需的键、值、末项访问时间。
     *
     * can be expired object
     */
    private class ExpiryObject {
        /** 键。保存 {@link #getKey} 返回的值。 */
        private K key;

        /** 值。保存 {@link #getValue} 返回的值。 */
        private V value;

        /** 末项访问时间。 */
        private AtomicLong lastAccessTime;

        /**
         * 构造时保存键、值。
         *
         * @param key 键
         * @param value 值
         * @param lastAccessTime 末项访问时间
         */
        ExpiryObject(K key, V value, long lastAccessTime) {
            if (value == null) {
                throw new IllegalArgumentException("An expiring object cannot be null.");
            }
            this.key = key;
            this.value = value;
            this.lastAccessTime = new AtomicLong(lastAccessTime);
        }

        /**
         * 读取末项访问时间。结果取自 {@code lastAccessTime.get()}。
         *
         * @return 末项访问时间
         */
        public long getLastAccessTime() {
            return lastAccessTime.get();
        }

        /**
         * 设置末项访问时间。具体调用 {@code this.lastAccessTime.set(lastAccessTime)}。
         *
         * @param lastAccessTime 末项访问时间
         */
        public void setLastAccessTime(long lastAccessTime) {
            this.lastAccessTime.set(lastAccessTime);
        }

        /**
         * 读取键。
         *
         * @return 键
         */
        public K getKey() {
            return key;
        }

        /**
         * 读取值。
         *
         * @return 值
         */
        public V getValue() {
            return value;
        }

        /**
         * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
         *
         * @param obj 对象
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            return value.equals(obj);
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code value.hashCode()}。
         */
        @Override
        public int hashCode() {
            return value.hashCode();
        }

        /**
         * 转换为字符串。
         */
        @Override
        public String toString() {
            return "ExpiryObject{" + "key=" + key + ", value=" + value + ", lastAccessTime=" + lastAccessTime + '}';
        }
    }

    /**
     * 保存调用结果缓存所需的{@code timeToLiveMillis}、{@code expirationIntervalMillis}、{@code running}。
     * 相关操作从 {@code processExpires} 进入。
     *
     * Background thread, periodically checking if the data is out of date
     */
    public class ExpireThread implements Runnable {
        /** 由 {@link #setTimeToLive} 更新的状态。 */
        private long timeToLiveMillis;

        /** 由 {@link #setExpirationInterval} 更新的状态。 */
        private long expirationIntervalMillis;

        /** 保存 {@link #isRunning} 返回的值。 */
        private volatile boolean running = false;

        /** 在 构造函数 中通过 {@code setDaemon} 访问的 {@code Thread}。 */
        private final Thread expirerThread;

        /**
         * 转换为字符串。
         */
        @Override
        public String toString() {
            return "ExpireThread{" + ", timeToLiveMillis="
                    + timeToLiveMillis + ", expirationIntervalMillis="
                    + expirationIntervalMillis + ", running="
                    + running + ", expirerThread="
                    + expirerThread + '}';
        }

        /**
         * 初始化 {@code ExpireThread}。相关处理委托给 {@code expirerThread.setDaemon}。
         */
        public ExpireThread() {
            expirerThread = new Thread(this, "ExpiryMapExpire-" + expireCount.getAndIncrement());
            expirerThread.setDaemon(true);
        }

        /**
         * 内部调用 {@link #processExpires}。
         */
        @Override
        public void run() {
            while (running) {
                processExpires();
                try {
                    Thread.sleep(expirationIntervalMillis);
                } catch (InterruptedException e) {
                    running = false;
                }
            }
        }

        /**
         * {@code timeToLiveMillis <= 0} 成立时直接结束处理。通过 {@code delegateMap} 移除相应条目。
         */
        private void processExpires() {
            long timeNow = System.currentTimeMillis();
            if (timeToLiveMillis <= 0) {
                return;
            }
            for (ExpiryObject o : delegateMap.values()) {
                long timeIdle = timeNow - o.getLastAccessTime();
                if (timeIdle >= timeToLiveMillis) {
                    delegateMap.remove(o.getKey());
                }
            }
        }

        /**
         * 执行期间启动 {@code expirerThread}。
         *
         * start expiring Thread
         */
        public void startExpiring() {
            if (!running) {
                running = true;
                expirerThread.start();
            }
        }

        /**
         * {@code running && timeToLiveMillis <= 0} 成立时直接结束处理。
         * 内部调用 {@link #startExpiring}。
         *
         * start thread
         */
        public void startExpiryIfNotStarted() {
            if (running && timeToLiveMillis <= 0) {
                return;
            }
            startExpiring();
        }

        /**
         * 相关处理委托给 {@code expirerThread.interrupt}。
         *
         * stop thread
         */
        public void stopExpiring() {
            if (running) {
                running = false;
                expirerThread.interrupt();
            }
        }

        /**
         * 返回字段 {@code running}。
         *
         * get thread state
         *
         * @return thread state
         */
        public boolean isRunning() {
            return running;
        }

        /**
         * 返回路径中使用 {@code (int) timeToLiveMillis / 1000} 作为结果。
         *
         * get time to live
         *
         * @return time to live
         */
        public int getTimeToLive() {
            return (int) timeToLiveMillis / 1000;
        }

        /**
         * 将 {@code timeToLive * 1000} 保存到字段 {@code timeToLiveMillis}。
         *
         * update time to live
         *
         * @param timeToLive time to live
         */
        public void setTimeToLive(long timeToLive) {
            this.timeToLiveMillis = timeToLive * 1000;
        }

        /**
         * 返回路径中使用 {@code (int) expirationIntervalMillis / 1000} 作为结果。
         *
         * get expiration interval
         *
         * @return expiration interval (second)
         */
        public int getExpirationInterval() {
            return (int) expirationIntervalMillis / 1000;
        }

        /**
         * 将 {@code expirationInterval * 1000} 保存到字段 {@code expirationIntervalMillis}。
         *
         * set expiration interval
         *
         * @param expirationInterval expiration interval (second)
         */
        public void setExpirationInterval(long expirationInterval) {
            this.expirationIntervalMillis = expirationInterval * 1000;
        }
    }
}
