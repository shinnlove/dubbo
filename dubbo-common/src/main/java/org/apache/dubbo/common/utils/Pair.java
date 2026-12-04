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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 框架公共工具中的 {@code Pair}。承接 {@code Serializable} 的约定。
 */
public final class Pair<L, R> implements Map.Entry<L, R>, Comparable<Pair<L, R>>, Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    @SuppressWarnings("rawtypes")
    private static final Pair NULL = new Pair<>(null, null);

    /** 左侧值。保存 {@link #getLeft} 返回的值。 */
    private final L left;

    /** 右侧值。保存 {@link #getRight} 返回的值。 */
    private final R right;

    /**
     * 内部调用 {@link #nullPair}。
     *
     * @param left 左侧值
     * @param right 右侧值
     */
    public static <L, R> Pair<L, R> of(L left, R right) {
        return left == null && right == null ? nullPair() : new Pair<>(left, right);
    }

    /**
     * 返回字段 {@code NULL}。
     */
    @SuppressWarnings("unchecked")
    public static <L, R> Pair<L, R> nullPair() {
        return NULL;
    }

    /**
     * 转换为映射表。{@code pairs}为空时返回 {@code Collections.emptyMap()}。
     */
    @SafeVarargs
    public static <L, R> Map<L, R> toMap(Pair<L, R>... pairs) {
        if (pairs == null) {
            return Collections.emptyMap();
        }
        return toMap(Arrays.asList(pairs));
    }

    /**
     * 转换为映射表。{@code pairs}为空时返回 {@code Collections.emptyMap()}。
     */
    public static <L, R> Map<L, R> toMap(Collection<Pair<L, R>> pairs) {
        if (pairs == null) {
            return Collections.emptyMap();
        }
        Map<L, R> map = CollectionUtils.newLinkedHashMap(pairs.size());
        for (Pair<L, R> pair : pairs) {
            map.put(pair.getLeft(), pair.getRight());
        }
        return map;
    }

    /**
     * 映射表为空时返回 {@code Collections.emptyList()}。内部调用 {@link #of}。
     *
     * @param map 映射表
     */
    public static <L, R> List<Pair<L, R>> toPairs(Map<L, R> map) {
        if (map == null) {
            return Collections.emptyList();
        }
        List<Pair<L, R>> pairs = new ArrayList<>(map.size());
        for (Map.Entry<L, R> entry : map.entrySet()) {
            pairs.add(of(entry.getKey(), entry.getValue()));
        }
        return pairs;
    }

    /**
     * 构造时保存左侧值、右侧值。
     *
     * @param left 左侧值
     * @param right 右侧值
     */
    public Pair(L left, R right) {
        this.left = left;
        this.right = right;
    }

    /**
     * 读取左侧值。
     *
     * @return 左侧值
     */
    public L getLeft() {
        return left;
    }

    /**
     * 读取右侧值。
     *
     * @return 右侧值
     */
    public R getRight() {
        return right;
    }

    /**
     * 检查当前状态。判定条件为 {@code this == NULL || left == null && right == null}。
     *
     * @return 条件是否成立
     */
    public boolean isNull() {
        return this == NULL || left == null && right == null;
    }

    /**
     * 读取左侧值。
     *
     * @return 键
     */
    @Override
    public L getKey() {
        return left;
    }

    /**
     * 读取右侧值。
     *
     * @return 值
     */
    @Override
    public R getValue() {
        return right;
    }

    /**
     * 设置值。
     *
     * @param value 值
     */
    @Override
    public R setValue(R value) {
        throw new UnsupportedOperationException();
    }

    /**
     * 按本类型的自然顺序与另一对象比较。
     *
     * @param other 比较对象
     */
    @Override
    @SuppressWarnings("unchecked")
    public int compareTo(Pair<L, R> other) {
        return left.equals(other.left)
                ? ((Comparable<R>) right).compareTo(other.right)
                : ((Comparable<L>) left).compareTo(other.left);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hashCode(left) ^ Objects.hashCode(right)}。
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(left) ^ Objects.hashCode(right);
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == other} 成立时返回 {@code true}。
     *
     * @param other 比较对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other instanceof Map.Entry) {
            Map.Entry<?, ?> that = (Map.Entry<?, ?>) other;
            return Objects.equals(left, that.getKey()) && Objects.equals(right, that.getValue());
        }
        return false;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "(" + left + ", " + right + ')';
    }
}
