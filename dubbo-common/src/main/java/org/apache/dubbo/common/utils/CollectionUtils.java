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

import java.lang.reflect.Field;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.Collections.emptySet;
import static java.util.Collections.unmodifiableSet;

/**
 * 框架公共工具中的 {@code CollectionUtils}。可从 {@code sort} 查看具体处理。
 *
 * Miscellaneous collection utility methods.
 * Mainly for internal use within the framework.
 *
 * @since 2.0.7
 */
public class CollectionUtils {

    private static final Comparator<String> SIMPLE_NAME_COMPARATOR = (s1, s2) -> {
        if (s1 == null && s2 == null) {
            return 0;
        }
        if (s1 == null) {
            return -1;
        }
        if (s2 == null) {
            return 1;
        }
        int i1 = s1.lastIndexOf('.');
        if (i1 >= 0) {
            s1 = s1.substring(i1 + 1);
        }
        int i2 = s2.lastIndexOf('.');
        if (i2 >= 0) {
            s2 = s2.substring(i2 + 1);
        }
        return s1.compareToIgnoreCase(s2);
    };

    private CollectionUtils() {}

    /**
     * 内部调用 {@link #isNotEmpty}。
     *
     * @param list 列表
     */
    public static <T extends Comparable<? super T>> List<T> sort(List<T> list) {
        if (isNotEmpty(list)) {
            Collections.sort(list);
        }
        return list;
    }

    /**
     * 返回路径中使用 {@code list} 作为结果。
     *
     * @param list 列表
     */
    public static List<String> sortSimpleName(List<String> list) {
        if (list != null && list.size() > 0) {
            Collections.sort(list, SIMPLE_NAME_COMPARATOR);
        }
        return list;
    }

    /**
     * {@code isEmptyMap(map)} 成立时返回 {@code (Map<V, K>) map}。
     * 其中判断空值映射表条件是否成立的步骤交给 {@link #isEmptyMap}。
     *
     * Flip the specified {@link Map}
     *
     * @param map The specified {@link Map},Its value must be unique
     * @param <K> The key type of specified {@link Map}
     * @param <V> The value type of specified {@link Map}
     * @return {@link Map}
     */
    @SuppressWarnings("unchecked")
    public static <K, V> Map<V, K> flip(Map<K, V> map) {
        if (isEmptyMap(map)) {
            return (Map<V, K>) map;
        }
        Set<V> set = new HashSet<>(map.values());
        if (set.size() != map.size()) {
            throw new IllegalArgumentException("The map value must be unique.");
        }
        return map.entrySet().stream().collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
    }

    /**
     * 列表为空时返回 {@code null}。内部调用 {@link #split}。
     *
     * @param list 列表
     * @param separator 分隔符
     */
    public static Map<String, Map<String, String>> splitAll(Map<String, List<String>> list, String separator) {
        if (list == null) {
            return null;
        }
        Map<String, Map<String, String>> result = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : list.entrySet()) {
            result.put(entry.getKey(), split(entry.getValue(), separator));
        }
        return result;
    }

    /**
     * 映射表为空时返回 {@code null}。内部调用 {@code join}。
     *
     * @param map 映射表
     * @param separator 分隔符
     */
    public static Map<String, List<String>> joinAll(Map<String, Map<String, String>> map, String separator) {
        if (map == null) {
            return null;
        }
        Map<String, List<String>> result = new HashMap<>();
        for (Map.Entry<String, Map<String, String>> entry : map.entrySet()) {
            result.put(entry.getKey(), join(entry.getValue(), separator));
        }
        return result;
    }

    /**
     * 列表为空时返回 {@code null}。通过 {@code map} 记录键值映射。
     *
     * @param list 列表
     * @param separator 分隔符
     */
    public static Map<String, String> split(List<String> list, String separator) {
        if (list == null) {
            return null;
        }
        Map<String, String> map = new HashMap<>();
        if (list.isEmpty()) {
            return map;
        }
        for (String item : list) {
            int index = item.indexOf(separator);
            if (index == -1) {
                map.put(item, "");
            } else {
                map.put(item.substring(0, index), item.substring(index + 1));
            }
        }
        return map;
    }

    /**
     * 映射表为空时返回 {@code null}。通过 {@code list} 追加条目。
     *
     * @param map 映射表
     * @param separator 分隔符
     */
    public static List<String> join(Map<String, String> map, String separator) {
        if (map == null) {
            return null;
        }
        List<String> list = new ArrayList<>();
        if (map.size() == 0) {
            return list;
        }
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (StringUtils.isEmpty(value)) {
                list.add(key);
            } else {
                list.add(key + separator + value);
            }
        }
        return list;
    }

    /**
     * 相关处理委托给 {@code sb.length}。
     *
     * @param list 列表
     * @param separator 分隔符
     */
    public static String join(List<String> list, String separator) {
        StringBuilder sb = new StringBuilder();
        for (String ele : list) {
            if (sb.length() > 0) {
                sb.append(separator);
            }
            sb.append(ele);
        }
        return sb.toString();
    }

    /**
     * {@code map1 == null && map2 == null} 成立时返回 {@code true}。
     * 内部调用 {@link #objectEquals}。
     *
     * @return 条件是否成立
     */
    public static boolean mapEquals(Map<?, ?> map1, Map<?, ?> map2) {
        if (map1 == null && map2 == null) {
            return true;
        }
        if (map1 == null || map2 == null) {
            return false;
        }
        if (map1.size() != map2.size()) {
            return false;
        }
        for (Map.Entry<?, ?> entry : map1.entrySet()) {
            Object key = entry.getKey();
            Object value1 = entry.getValue();
            Object value2 = map2.get(key);
            if (!objectEquals(value1, value2)) {
                return false;
            }
        }
        return true;
    }

    /**
     * {@code obj1 == null && obj2 == null} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    private static boolean objectEquals(Object obj1, Object obj2) {
        if (obj1 == null && obj2 == null) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }
        return obj1.equals(obj2);
    }

    /**
     * 转换为字符串映射表。{@code ArrayUtils.isEmpty(pairs)} 成立时返回 {@code parameters}。
     */
    public static Map<String, String> toStringMap(String... pairs) {
        Map<String, String> parameters = new HashMap<>();
        if (ArrayUtils.isEmpty(pairs)) {
            return parameters;
        }

        if (pairs.length > 0) {
            if (pairs.length % 2 != 0) {
                throw new IllegalArgumentException("pairs must be even.");
            }
            for (int i = 0; i < pairs.length; i = i + 2) {
                parameters.put(pairs[i], pairs[i + 1]);
            }
        }
        return parameters;
    }

    /**
     * 转换为映射表。{@code pairs == null || pairs.length == 0} 成立时返回 {@code ret}。
     */
    @SuppressWarnings("unchecked")
    public static <K, V> Map<K, V> toMap(Object... pairs) {
        Map<K, V> ret = new HashMap<>();
        if (pairs == null || pairs.length == 0) {
            return ret;
        }

        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("Map pairs can not be odd number.");
        }
        int len = pairs.length / 2;
        for (int i = 0; i < len; i++) {
            ret.put((K) pairs[2 * i], (V) pairs[2 * i + 1]);
        }
        return ret;
    }

    /**
     * 相关处理委托给 {@code field.setAccessible}。
     *
     * @param object 对象
     */
    @SuppressWarnings("unchecked")
    public static <K, V> Map<K, V> objToMap(Object object) throws IllegalAccessException {
        Map<K, V> ret = new HashMap<>();
        if (object != null) {
            Field[] fields = object.getClass().getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                Object value = field.get(object);
                if (value != null) {
                    ret.put((K) field.getName(), (V) value);
                }
            }
        }
        return ret;
    }

    /**
     * 判断空值条件是否成立。判定条件为 {@code collection == null || collection.isEmpty()}。
     *
     * Return {@code true} if the supplied Collection is {@code null} or empty.
     * Otherwise, return {@code false}.
     *
     * @param collection the Collection to check
     * @return whether the given Collection is empty
     */
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * 检查当前状态。判定条件为 {@code !isEmpty(collection)}。
     *
     * Return {@code true} if the supplied Collection is {@code not null} or not empty.
     * Otherwise, return {@code false}.
     *
     * @param collection the Collection to check
     * @return whether the given Collection is not empty
     */
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }

    /**
     * 判断空值映射表条件是否成立。判定条件为 {@code map == null || map.isEmpty()}。
     *
     * Return {@code true} if the supplied Map is {@code null} or empty.
     * Otherwise, return {@code false}.
     *
     * @param map the Map to check
     * @return whether the given Map is empty
     */
    public static boolean isEmptyMap(Map map) {
        return map == null || map.isEmpty();
    }

    /**
     * 检查当前状态。判定条件为 {@code !isEmptyMap(map)}。
     *
     * Return {@code true} if the supplied Map is {@code not null} or not empty.
     * Otherwise, return {@code false}.
     *
     * @param map the Map to check
     * @return whether the given Map is not empty
     */
    public static boolean isNotEmptyMap(Map map) {
        return !isEmptyMap(map);
    }

    /**
     * {@code size < 1} 成立时返回 {@code emptySet()}。通过 {@code elements} 追加条目。
     *
     * Convert to multiple values to be {@link LinkedHashSet}
     *
     * @param values one or more values
     * @param <T>    the type of <code>values</code>
     * @return read-only {@link Set}
     */
    public static <T> Set<T> ofSet(T... values) {
        int size = values == null ? 0 : values.length;
        if (size < 1) {
            return emptySet();
        }

        float loadFactor = 1f / ((size + 1) * 1.0f);

        if (loadFactor > 0.75f) {
            loadFactor = 0.75f;
        }

        Set<T> elements = new LinkedHashSet<>(size, loadFactor);
        for (int i = 0; i < size; i++) {
            elements.add(values[i]);
        }
        return unmodifiableSet(elements);
    }

    /**
     * 返回路径中使用 {@code collection == null ? 0 : collection.size()} 作为结果。
     *
     * Get the size of the specified {@link Collection}
     *
     * @param collection the specified {@link Collection}
     * @return must be positive number
     * @since 2.7.6
     */
    public static int size(Collection<?> collection) {
        return collection == null ? 0 : collection.size();
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code one == another} 成立时返回 {@code true}。
     *
     * Compares the specified collection with another, the main implementation references
     * {@link AbstractSet}
     *
     * @param one     {@link Collection}
     * @param another {@link Collection}
     * @return if equals, return <code>true</code>, or <code>false</code>
     * @since 2.7.6
     */
    public static boolean equals(Collection<?> one, Collection<?> another) {

        if (one == another) {
            return true;
        }

        if (isEmpty(one) && isEmpty(another)) {
            return true;
        }

        if (size(one) != size(another)) {
            return false;
        }

        try {
            return one.containsAll(another);
        } catch (ClassCastException | NullPointerException unused) {
            return false;
        }
    }

    /**
     * {@code collection == null || size < 1} 成立时返回 {@code 0}。
     * 通过 {@code collection} 追加条目。
     *
     * Add the multiple values into {@link Collection the specified collection}
     *
     * @param collection {@link Collection the specified collection}
     * @param values     the multiple values
     * @param <T>        the type of values
     * @return the effected count after added
     * @since 2.7.6
     */
    public static <T> int addAll(Collection<T> collection, T... values) {

        int size = values == null ? 0 : values.length;

        if (collection == null || size < 1) {
            return 0;
        }

        int effectedCount = 0;
        for (int i = 0; i < size; i++) {
            if (collection.add(values[i])) {
                effectedCount++;
            }
        }

        return effectedCount;
    }

    /**
     * {@code isEmpty(values)} 成立时返回 {@code null}。
     * 其中判断空值条件是否成立的步骤交给 {@link #isEmpty}。
     *
     * Take the first element from the specified collection
     *
     * @param values the collection object
     * @param <T>    the type of element of collection
     * @return if found, return the first one, or <code>null</code>
     * @since 2.7.6
     */
    public static <T> T first(Collection<T> values) {
        if (isEmpty(values)) {
            return null;
        }
        if (values instanceof List) {
            return ((List<T>) values).get(0);
        } else {
            return values.iterator().next();
        }
    }

    /**
     * {@code isEmpty(values)} 成立时返回 {@code null}。
     * 其中判断空值条件是否成立的步骤交给 {@link #isEmpty}。
     *
     * @param values 多个值
     */
    public static <T> T first(List<T> values) {
        if (isEmpty(values)) {
            return null;
        }
        return values.get(0);
    }

    /**
     * {@code isEmpty(set)} 成立时返回 {@code set}。其中判断空值条件是否成立的步骤交给 {@link #isEmpty}。
     *
     * @param set 集合
     */
    public static <T extends Comparable<? super T>> Set<T> toTreeSet(Set<T> set) {
        if (isEmpty(set)) {
            return set;
        }
        if (!(set instanceof TreeSet)) {
            set = new TreeSet<>(set);
        }
        return set;
    }

    /**
     * 集合为空时返回 {@code set}。相关处理委托给 {@code treeSet.addAll}。
     *
     * @param set 集合
     * @param comparator 比较器
     */
    public static <T> Set<T> toTreeSet(Set<T> set, Comparator<? super T> comparator) {
        if (set == null) {
            return set;
        }
        Set<T> treeSet = new TreeSet<>(comparator);
        treeSet.addAll(set);
        return treeSet;
    }

    /**
     * 新建并返回 {@code HashSet}。
     *
     * @param expectedSize 期望值大小
     */
    public static <T> Set<T> newHashSet(int expectedSize) {
        return new HashSet<>(capacity(expectedSize));
    }

    /**
     * 新建并返回 {@code LinkedHashSet}。
     *
     * @param expectedSize 期望值大小
     */
    public static <T> Set<T> newLinkedHashSet(int expectedSize) {
        return new LinkedHashSet<>(capacity(expectedSize));
    }

    /**
     * 新建并返回 {@code HashMap}。
     *
     * @param expectedSize 期望值大小
     */
    public static <K, T> Map<K, T> newHashMap(int expectedSize) {
        return new HashMap<>(capacity(expectedSize));
    }

    /**
     * 新建并返回 {@code LinkedHashMap}。
     *
     * @param expectedSize 期望值大小
     */
    public static <K, T> Map<K, T> newLinkedHashMap(int expectedSize) {
        return new LinkedHashMap<>(capacity(expectedSize));
    }

    /**
     * {@code JRE.JAVA_8.isCurrentVersion()} 成立时返回 {@code new SafeConcurrentHashMap<>(capacity(expectedSize))}。
     * 内部调用 {@link #capacity}。
     *
     * @param expectedSize 期望值大小
     */
    public static <K, T> Map<K, T> newConcurrentHashMap(int expectedSize) {
        if (JRE.JAVA_8.isCurrentVersion()) {
            return new SafeConcurrentHashMap<>(capacity(expectedSize));
        }
        return new ConcurrentHashMap<>(capacity(expectedSize));
    }

    /**
     * {@code JRE.JAVA_8.isCurrentVersion()} 成立时返回 {@code new SafeConcurrentHashMap<>()}。
     * 相关处理委托给 {@code JRE.JAVA_8.isCurrentVersion}。
     */
    public static <K, T> Map<K, T> newConcurrentHashMap() {
        if (JRE.JAVA_8.isCurrentVersion()) {
            return new SafeConcurrentHashMap<>();
        }
        return new ConcurrentHashMap<>();
    }

    /**
     * {@code expectedSize < 1 << (Integer.SIZE - 2)} 成立时返回 {@code (int) (expectedSize / 0.75F + 1.0F)}。
     *
     * @param expectedSize 期望值大小
     */
    public static int capacity(int expectedSize) {
        if (expectedSize < 3) {
            if (expectedSize < 0) {
                throw new IllegalArgumentException("expectedSize cannot be negative but was: " + expectedSize);
            }
            return expectedSize + 1;
        }
        if (expectedSize < 1 << (Integer.SIZE - 2)) {
            return (int) (expectedSize / 0.75F + 1.0F);
        }
        return Integer.MAX_VALUE;
    }

    /**
     * 框架公共工具中的 {@code SafeConcurrentHashMap}。承接 {@code ConcurrentHashMap} 的约定。
     */
    public static class SafeConcurrentHashMap<K, V> extends ConcurrentHashMap<K, V> {
        /** Java 序列化使用的类版本标识。 */
        private static final long serialVersionUID = 1L;

        public SafeConcurrentHashMap() {}

        /**
         * 将 {@code initialCapacity} 传给父类构造器。
         *
         * @param initialCapacity 初始容量
         */
        public SafeConcurrentHashMap(int initialCapacity) {
            super(initialCapacity);
        }

        /**
         * 将 {@code m} 传给父类构造器。
         */
        public SafeConcurrentHashMap(Map<? extends K, ? extends V> m) {
            super(m);
        }

        /**
         * 值有值时返回 {@code value}。相关处理委托给 {@code mappingFunction.apply}。
         *
         * @param key 键
         */
        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            V value = get(key);
            if (value != null) {
                return value;
            }
            value = mappingFunction.apply(key);
            if (value == null) {
                return null;
            }
            V exists = putIfAbsent(key, value);
            if (exists != null) {
                return exists;
            }
            return value;
        }
    }
}
