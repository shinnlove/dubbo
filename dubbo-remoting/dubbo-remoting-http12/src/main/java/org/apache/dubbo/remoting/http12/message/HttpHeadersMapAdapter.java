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
package org.apache.dubbo.remoting.http12.message;

import org.apache.dubbo.remoting.http12.HttpHeaders;

import java.util.AbstractCollection;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * HTTP 消息与传输中的适配器。承接 {@code Map} 的约定。
 */
public final class HttpHeadersMapAdapter implements Map<String, List<String>> {

    /** 首部集合。 */
    private final HttpHeaders headers;

    /**
     * 构造时保存首部集合。
     *
     * @param headers 首部集合
     */
    public HttpHeadersMapAdapter(HttpHeaders headers) {
        this.headers = headers;
    }

    /**
     * 结果取自 {@code headers.size()}。
     */
    @Override
    public int size() {
        return headers.size();
    }

    /**
     * 判断空值条件是否成立。判定条件为 {@code headers.isEmpty()}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isEmpty() {
        return headers.isEmpty();
    }

    /**
     * 检查是否包含键。
     * 判定条件为 {@code key instanceof CharSequence && headers.containsKey((CharSequence) key)}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    @Override
    public boolean containsKey(Object key) {
        return key instanceof CharSequence && headers.containsKey((CharSequence) key);
    }

    /**
     * 检查是否包含值。相关处理委托给 {@code entry.getValue}。
     *
     * @param value 值
     * @return 条件是否成立
     */
    @Override
    public boolean containsValue(Object value) {
        for (Entry<CharSequence, String> entry : headers) {
            if (Objects.equals(value, entry.getValue())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<String> get(Object key) {
        return key instanceof CharSequence ? headers.get((CharSequence) key) : Collections.emptyList();
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public List<String> put(String key, List<String> value) {
        List<String> all = headers.get(key);
        headers.set(key, value);
        return all;
    }

    /**
     * 通过 {@code headers} 移除相应条目。
     *
     * @param key 键
     */
    @Override
    public List<String> remove(Object key) {
        return key instanceof CharSequence ? headers.remove((CharSequence) key) : Collections.emptyList();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code headers.set(m)}。
     */
    @Override
    public void putAll(Map<? extends String, ? extends List<String>> m) {
        headers.set(m);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code headers.clear()}。
     */
    @Override
    public void clear() {
        headers.clear();
    }

    /**
     * 结果取自 {@code headers.names()}。
     */
    @Override
    public Set<String> keySet() {
        return headers.names();
    }

    /**
     * 相关处理委托给 {@code headers.nameSet}。
     */
    @Override
    public Collection<List<String>> values() {
        Set<CharSequence> names = headers.nameSet();
        return new AbstractCollection<List<String>>() {
            @Override
            public Iterator<List<String>> iterator() {
                Iterator<CharSequence> it = names.iterator();
                return new Iterator<List<String>>() {
                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public List<String> next() {
                        CharSequence next = it.next();
                        return next == null ? Collections.emptyList() : headers.get(next);
                    }
                };
            }

            @Override
            public int size() {
                return names.size();
            }
        };
    }

    /**
     * 相关处理委托给 {@code headers.nameSet}。
     */
    @Override
    public Set<Entry<String, List<String>>> entrySet() {
        Set<CharSequence> names = headers.nameSet();
        return new AbstractSet<Entry<String, List<String>>>() {
            @Override
            public Iterator<Entry<String, List<String>>> iterator() {
                Iterator<CharSequence> it = names.iterator();
                return new Iterator<Entry<String, List<String>>>() {
                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public Entry<String, List<String>> next() {
                        CharSequence next = it.next();
                        return new Entry<String, List<String>>() {
                            @Override
                            public String getKey() {
                                return next == null ? null : next.toString();
                            }

                            @Override
                            public List<String> getValue() {
                                return next == null ? Collections.emptyList() : get(next);
                            }

                            @Override
                            public List<String> setValue(List<String> value) {
                                if (next == null) {
                                    return Collections.emptyList();
                                }
                                List<String> values = get(next);
                                headers.set(next, value);
                                return values;
                            }
                        };
                    }
                };
            }

            @Override
            public int size() {
                return names.size();
            }
        };
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        return obj instanceof HttpHeadersMapAdapter && headers.equals(((HttpHeadersMapAdapter) obj).headers);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code headers.hashCode()}。
     */
    @Override
    public int hashCode() {
        return headers.hashCode();
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "HttpHeadersMapAdapter{" + "headers=" + headers + '}';
    }
}
