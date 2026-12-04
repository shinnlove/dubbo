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
package org.apache.dubbo.config.utils;

import org.apache.dubbo.common.BaseServiceMetadata;
import org.apache.dubbo.common.config.ReferenceCache;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.ReferenceConfigBase;
import org.apache.dubbo.rpc.service.Destroyable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_API_WRONG_USE;

/**
 * Dubbo 配置中的 {@code SimpleReferenceCache}。
 * 承接 {@link org.apache.dubbo.common.config.ReferenceCache} 的约定。
 *
 * A simple util class for cache {@link ReferenceConfigBase}.
 * <p>
 * {@link ReferenceConfigBase} is a heavy Object, it's necessary to cache these object
 * for the framework which create {@link ReferenceConfigBase} frequently.
 * <p>
 * You can implement and use your own {@link ReferenceConfigBase} cache if you need use complicate strategy.
 */
public class SimpleReferenceCache implements ReferenceCache {
    /** 记录 SimpleReferenceCache 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(SimpleReferenceCache.class);

    public static final String DEFAULT_NAME = "_DEFAULT_";
    /**
     * Create the key with the <b>Group</b>, <b>Interface</b> and <b>version</b> attribute of {@link ReferenceConfigBase}.
     * <p>
     * key example: <code>group1/org.apache.dubbo.foo.FooService:1.0.0</code>.
     */
    public static final KeyGenerator DEFAULT_KEY_GENERATOR = referenceConfig -> {
        String iName = referenceConfig.getInterface();
        if (StringUtils.isBlank(iName)) {
            Class<?> clazz = referenceConfig.getInterfaceClass();
            iName = clazz.getName();
        }
        if (StringUtils.isBlank(iName)) {
            throw new IllegalArgumentException("No interface info in ReferenceConfig" + referenceConfig);
        }

        return BaseServiceMetadata.buildServiceKey(iName, referenceConfig.getGroup(), referenceConfig.getVersion());
    };

    /** 名称下标。 */
    private static final AtomicInteger nameIndex = new AtomicInteger();

    static final ConcurrentMap<String, SimpleReferenceCache> CACHE_HOLDER = new ConcurrentHashMap<>();

    /** 名称。 */
    private final String name;

    /** 生成器。 */
    private final KeyGenerator generator;

    /** 服务引用键映射表的索引，映射类型为 {@code ConcurrentMap<String, List<ReferenceConfigBase<?>>>}。 */
    private final ConcurrentMap<String, List<ReferenceConfigBase<?>>> referenceKeyMap = new ConcurrentHashMap<>();

    /** 服务引用类型映射表的索引，映射类型为 {@code ConcurrentMap<Class<?>, List<ReferenceConfigBase<?>>>}。 */
    private final ConcurrentMap<Class<?>, List<ReferenceConfigBase<?>>> referenceTypeMap = new ConcurrentHashMap<>();

    /** 引用集合的索引，映射类型为 {@code Map<ReferenceConfigBase<?>, Object>}。 */
    private final Map<ReferenceConfigBase<?>, Object> references = new ConcurrentHashMap<>();

    /**
     * 构造时保存名称、生成器。
     *
     * @param name 名称
     * @param generator 生成器
     */
    protected SimpleReferenceCache(String name, KeyGenerator generator) {
        this.name = name;
        this.generator = generator;
    }

    /**
     * 读取缓存。结果取自 {@code getCache(DEFAULT_NAME)}。
     *
     * Get the cache use default name and {@link #DEFAULT_KEY_GENERATOR} to generate cache key.
     * Create cache if not existed yet.
     *
     * @return 缓存
     */
    public static SimpleReferenceCache getCache() {
        return getCache(DEFAULT_NAME);
    }

    /**
     * 新建缓存。
     * 结果取自 {@code getCache(DEFAULT_NAME + "#" + nameIndex.incrementAndGet())}。
     */
    public static SimpleReferenceCache newCache() {
        return getCache(DEFAULT_NAME + "#" + nameIndex.incrementAndGet());
    }

    /**
     * 读取缓存。结果取自 {@code getCache(name, DEFAULT_KEY_GENERATOR)}。
     *
     * Get the cache use specified name and {@link KeyGenerator}.
     * Create cache if not existed yet.
     *
     * @param name 名称
     * @return 缓存
     */
    public static SimpleReferenceCache getCache(String name) {
        return getCache(name, DEFAULT_KEY_GENERATOR);
    }

    /**
     * 读取缓存。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * Get the cache use specified {@link KeyGenerator}.
     * Create cache if not existed yet.
     *
     * @param name 名称
     * @param keyGenerator 键生成器
     * @return 缓存
     */
    public static SimpleReferenceCache getCache(String name, KeyGenerator keyGenerator) {
        return ConcurrentHashMapUtils.computeIfAbsent(
                CACHE_HOLDER, name, k -> new SimpleReferenceCache(k, keyGenerator));
    }

    /**
     * 通过 {@code referencesOfType} 追加条目。
     *
     * @see org.apache.dubbo.common.config.ReferenceCache#get(org.apache.dubbo.config.ReferenceConfigBase,boolean)
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(ReferenceConfigBase<T> rc, boolean check) {
        String key = generator.generateKey(rc);
        Class<?> type = rc.getInterfaceClass();

        boolean singleton = rc.getSingleton() == null || rc.getSingleton();
        T proxy = null;
        // Check existing proxy of the same 'key' and 'type' first.
        if (singleton) {
            proxy = get(key, (Class<T>) type);
        } else {
            logger.warn(
                    CONFIG_API_WRONG_USE,
                    "",
                    "",
                    "Using non-singleton ReferenceConfig and ReferenceCache at the same time may cause memory leak. "
                            + "Call ReferenceConfig#get() directly for non-singleton ReferenceConfig instead of using ReferenceCache#get(ReferenceConfig)");
        }

        if (proxy == null) {
            List<ReferenceConfigBase<?>> referencesOfType = ConcurrentHashMapUtils.computeIfAbsent(
                    referenceTypeMap, type, _t -> Collections.synchronizedList(new ArrayList<>()));
            referencesOfType.add(rc);
            List<ReferenceConfigBase<?>> referenceConfigList = ConcurrentHashMapUtils.computeIfAbsent(
                    referenceKeyMap, key, _k -> Collections.synchronizedList(new ArrayList<>()));
            referenceConfigList.add(rc);
            proxy = rc.get(check);
        }

        return proxy;
    }

    /**
     * {@code CollectionUtils.isNotEmpty(referenceConfigs)} 成立时返回 {@code (T) referenceConfigs.get(0).get()}。
     *
     * Fetch cache with the specified key. The key is decided by KeyGenerator passed-in. If the default KeyGenerator is
     * used, then the key is in the format of <code>group/interfaceClass:version</code>
     *
     * @param key  cache key
     * @param type object class
     * @param <T>  object type
     * @return object from the cached ReferenceConfigBase
     * @see KeyGenerator#generateKey(ReferenceConfigBase)
     * @see org.apache.dubbo.common.config.ReferenceCache#get(String,Class)
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        List<ReferenceConfigBase<?>> referenceConfigs = referenceKeyMap.get(key);
        if (CollectionUtils.isNotEmpty(referenceConfigs)) {
            return (T) referenceConfigs.get(0).get();
        }
        return null;
    }

    /**
     * {@code CollectionUtils.isNotEmpty(referenceConfigBases)} 成立时返回 {@code (T) referenceConfigBases.get(0).get()}。
     *
     * Check and return existing ReferenceConfig and its corresponding proxy instance.
     *
     * @param key ServiceKey
     * @param <T> service interface type
     * @return the existing proxy instance of the same service key
     * @see org.apache.dubbo.common.config.ReferenceCache#get(String)
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        List<ReferenceConfigBase<?>> referenceConfigBases = referenceKeyMap.get(key);
        if (CollectionUtils.isNotEmpty(referenceConfigBases)) {
            return (T) referenceConfigBases.get(0).get();
        }
        return null;
    }

    /**
     * {@code CollectionUtils.isEmpty(referenceConfigBases)} 成立时返回 {@code Collections.EMPTY_LIST}。
     * 通过 {@code proxiesOfType} 追加条目。
     *
     * @param type 类型
     * @see org.apache.dubbo.common.config.ReferenceCache#getAll
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> List<T> getAll(Class<T> type) {
        List<ReferenceConfigBase<?>> referenceConfigBases = referenceTypeMap.get(type);
        if (CollectionUtils.isEmpty(referenceConfigBases)) {
            return Collections.EMPTY_LIST;
        }
        List proxiesOfType = new ArrayList(referenceConfigBases.size());
        for (ReferenceConfigBase<?> rc : referenceConfigBases) {
            proxiesOfType.add(rc.get());
        }
        return Collections.unmodifiableList(proxiesOfType);
    }

    /**
     * {@code CollectionUtils.isNotEmpty(referenceConfigBases)} 成立时返回 {@code (T) referenceConfigBases.get(0).get()}。
     *
     * Check and return existing ReferenceConfig and its corresponding proxy instance.
     *
     * @param type service interface class
     * @param <T>  service interface type
     * @return the existing proxy instance of the same interface definition
     * @see org.apache.dubbo.common.config.ReferenceCache#get(Class)
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(Class<T> type) {
        List<ReferenceConfigBase<?>> referenceConfigBases = referenceTypeMap.get(type);
        if (CollectionUtils.isNotEmpty(referenceConfigBases)) {
            return (T) referenceConfigBases.get(0).get();
        }
        return null;
    }

    /**
     * {@code CollectionUtils.isEmpty(referencesOfKey)} 成立时直接结束处理。
     * 相关处理委托给 {@code rc.checkOrDestroy}。
     *
     * @param key 键
     * @param type 类型
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.config.ReferenceCache#check(String,Class,long)
     */
    @Override
    public void check(String key, Class<?> type, long timeout) {
        List<ReferenceConfigBase<?>> referencesOfKey = referenceKeyMap.get(key);
        if (CollectionUtils.isEmpty(referencesOfKey)) {
            return;
        }
        List<ReferenceConfigBase<?>> referencesOfType = referenceTypeMap.get(type);
        if (CollectionUtils.isEmpty(referencesOfType)) {
            return;
        }
        for (ReferenceConfigBase<?> rc : referencesOfKey) {
            rc.checkOrDestroy(timeout);
        }
    }

    /**
     * 相关处理委托给 {@code generator.generateKey}。
     *
     * @param referenceConfig 消费者引用配置
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.config.ReferenceCache#check(org.apache.dubbo.config.ReferenceConfigBase,long)
     */
    @Override
    public <T> void check(ReferenceConfigBase<T> referenceConfig, long timeout) {
        String key = generator.generateKey(referenceConfig);
        Class<?> type = referenceConfig.getInterfaceClass();
        check(key, type, timeout);
    }

    /**
     * {@code CollectionUtils.isEmpty(referencesOfKey)} 成立时直接结束处理。
     * 其中销毁服务引用的步骤交给 {@link #destroyReference}。
     *
     * @param key 键
     * @param type 类型
     * @see org.apache.dubbo.common.config.ReferenceCache#destroy(String,Class)
     */
    @Override
    public void destroy(String key, Class<?> type) {
        List<ReferenceConfigBase<?>> referencesOfKey = referenceKeyMap.remove(key);
        if (CollectionUtils.isEmpty(referencesOfKey)) {
            return;
        }
        List<ReferenceConfigBase<?>> referencesOfType = referenceTypeMap.get(type);
        if (CollectionUtils.isEmpty(referencesOfType)) {
            return;
        }
        for (ReferenceConfigBase<?> rc : referencesOfKey) {
            referencesOfType.remove(rc);
            destroyReference(rc);
        }
    }

    /**
     * 其中销毁服务引用的步骤交给 {@link #destroyReference}。
     *
     * @param type 类型
     * @see org.apache.dubbo.common.config.ReferenceCache#destroy(Class)
     */
    @Override
    public void destroy(Class<?> type) {
        List<ReferenceConfigBase<?>> referencesOfType = referenceTypeMap.remove(type);
        for (ReferenceConfigBase<?> rc : referencesOfType) {
            String key = generator.generateKey(rc);
            referenceKeyMap.remove(key);
            destroyReference(rc);
        }
    }

    /**
     * 相关处理委托给 {@code generator.generateKey}。
     *
     * clear and destroy one {@link ReferenceConfigBase} in the cache.
     *
     * @param referenceConfig use for create key.
     * @see org.apache.dubbo.common.config.ReferenceCache#destroy(org.apache.dubbo.config.ReferenceConfigBase)
     */
    @Override
    public <T> void destroy(ReferenceConfigBase<T> referenceConfig) {
        String key = generator.generateKey(referenceConfig);
        Class<?> type = referenceConfig.getInterfaceClass();
        destroy(key, type);
    }

    /**
     * {@code CollectionUtils.isEmptyMap(referenceKeyMap)} 成立时直接结束处理。
     * 执行期间清空 {@code referenceKeyMap}。
     *
     * clear and destroy all {@link ReferenceConfigBase} in the cache.
     *
     * @see org.apache.dubbo.common.config.ReferenceCache#destroyAll
     */
    @Override
    public void destroyAll() {
        if (CollectionUtils.isEmptyMap(referenceKeyMap)) {
            return;
        }

        referenceKeyMap.forEach((_k, referencesOfKey) -> {
            for (ReferenceConfigBase<?> rc : referencesOfKey) {
                destroyReference(rc);
            }
        });

        referenceKeyMap.clear();
        referenceTypeMap.clear();
    }

    /**
     * 销毁服务引用。执行期间释放 {@code rc}。
     */
    private void destroyReference(ReferenceConfigBase<?> rc) {
        Destroyable proxy = (Destroyable) rc.get();
        if (proxy != null) {
            proxy.$destroy();
        }
        rc.destroy();
    }

    /**
     * 读取服务引用键映射表。
     *
     * @return 服务引用映射表
     */
    public Map<String, List<ReferenceConfigBase<?>>> getReferenceMap() {
        return referenceKeyMap;
    }

    /**
     * 读取服务引用类型映射表。
     *
     * @return 服务引用类型映射表
     */
    public Map<Class<?>, List<ReferenceConfigBase<?>>> getReferenceTypeMap() {
        return referenceTypeMap;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ReferenceCache(name: " + name + ")";
    }

    /**
     * Dubbo 配置的接口。调用方可通过 {@code generateKey} 使用这一契约。
     */
    public interface KeyGenerator {
        /**
         * 生成键。
         *
         * @param referenceConfig 消费者引用配置
         */
        String generateKey(ReferenceConfigBase<?> referenceConfig);
    }
}
