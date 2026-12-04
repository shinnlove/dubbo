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
package org.apache.dubbo.remoting.http12;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.remoting.http12.message.DefaultHttpHeaders;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * HTTP 消息与传输的接口。实现者通过 {@code create} 参与处理。
 */
public interface HttpHeaders extends Iterable<Entry<CharSequence, String>> {

    /**
     * 实现 {@code size} 时返回 {@code int} 类型的结果。
     */
    int size();

    /**
     * 判断空值条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isEmpty();

    /**
     * 检查是否包含键。
     *
     * @param key 键
     * @return 条件是否成立
     */
    boolean containsKey(CharSequence key);

    /**
     * 读取首项。
     *
     * @param name 名称
     * @return 首项
     */
    String getFirst(CharSequence name);

    /**
     * 实现 {@code get} 时以键为输入，返回 {@code List<String>} 类型的结果。
     *
     * @param key 键
     */
    List<String> get(CharSequence key);

    /**
     * 实现 {@code add} 时以名称、值为输入，返回 {@code HttpHeaders} 类型的结果。
     *
     * @param name 名称
     * @param value 值
     */
    HttpHeaders add(CharSequence name, String value);

    /**
     * 实现 {@code add} 时以名称、值为输入，返回 {@code HttpHeaders} 类型的结果。
     *
     * @param name 名称
     * @param value 值
     */
    HttpHeaders add(CharSequence name, Iterable<String> value);

    /**
     * 实现 {@code add} 时以名称、值为输入，返回 {@code HttpHeaders} 类型的结果。
     *
     * @param name 名称
     * @param value 值
     */
    HttpHeaders add(CharSequence name, String... value);

    /**
     * 实现 {@code add} 时以映射表为输入，返回 {@code HttpHeaders} 类型的结果。
     *
     * @param map 映射表
     */
    HttpHeaders add(Map<? extends CharSequence, ? extends Iterable<String>> map);

    /**
     * 实现 {@code add} 时以首部集合为输入，返回 {@code HttpHeaders} 类型的结果。
     *
     * @param headers 首部集合
     */
    HttpHeaders add(HttpHeaders headers);

    /**
     * 实现 {@code set} 时以名称、值为输入，返回 {@code HttpHeaders} 类型的结果。
     *
     * @param name 名称
     * @param value 值
     */
    HttpHeaders set(CharSequence name, String value);

    /**
     * 实现 {@code set} 时以名称、值为输入，返回 {@code HttpHeaders} 类型的结果。
     *
     * @param name 名称
     * @param value 值
     */
    HttpHeaders set(CharSequence name, Iterable<String> value);

    /**
     * 实现 {@code set} 时以名称、值为输入，返回 {@code HttpHeaders} 类型的结果。
     *
     * @param name 名称
     * @param value 值
     */
    HttpHeaders set(CharSequence name, String... value);

    /**
     * 实现 {@code set} 时以映射表为输入，返回 {@code HttpHeaders} 类型的结果。
     *
     * @param map 映射表
     */
    HttpHeaders set(Map<? extends CharSequence, ? extends Iterable<String>> map);

    /**
     * 实现 {@code set} 时以首部集合为输入，返回 {@code HttpHeaders} 类型的结果。
     *
     * @param headers 首部集合
     */
    HttpHeaders set(HttpHeaders headers);

    /**
     * 实现 {@code remove} 时以键为输入，返回 {@code List<String>} 类型的结果。
     *
     * @param key 键
     */
    List<String> remove(CharSequence key);

    void clear();

    /**
     * 实现 {@code names} 时返回 {@code Set<String>} 类型的结果。
     */
    Set<String> names();

    /**
     * 实现 {@code nameSet} 时返回 {@code Set<CharSequence>} 类型的结果。
     */
    Set<CharSequence> nameSet();

    /**
     * 实现 {@code asMap} 时返回 {@code Map<String, List<String>>} 类型的结果。
     */
    Map<String, List<String>> asMap();

    /**
     * 返回用于遍历当前集合的迭代器。
     */
    @Override
    Iterator<Entry<CharSequence, String>> iterator();

    /**
     * 转换为映射表。内部调用 {@link #size}。
     */
    default Map<String, List<String>> toMap() {
        Map<String, List<String>> map = CollectionUtils.newLinkedHashMap(size());
        for (Entry<CharSequence, String> entry : this) {
            map.computeIfAbsent(entry.getKey().toString(), k -> new ArrayList<>(1))
                    .add(entry.getValue());
        }
        return map;
    }

    /**
     * 相关处理委托给 {@code action.accept}。
     *
     * @param action 操作
     */
    default void forEach(BiConsumer<String, String> action) {
        for (Entry<CharSequence, String> entry : this) {
            action.accept(entry.getKey().toString(), entry.getValue());
        }
    }

    /**
     * 新建并返回 {@code DefaultHttpHeaders}。
     */
    static HttpHeaders create() {
        return new DefaultHttpHeaders();
    }
}
