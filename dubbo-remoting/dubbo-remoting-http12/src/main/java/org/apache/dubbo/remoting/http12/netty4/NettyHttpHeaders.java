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
package org.apache.dubbo.remoting.http12.netty4;

import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.message.HttpHeadersMapAdapter;

import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import io.netty.handler.codec.Headers;

/**
 * HTTP 消息与传输中的 {@code NettyHttpHeaders}。
 * 承接 {@link org.apache.dubbo.remoting.http12.HttpHeaders} 的约定。
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public class NettyHttpHeaders<T extends Headers<CharSequence, CharSequence, ?>> implements HttpHeaders {

    /** 首部集合。保存 {@link #getHeaders} 返回的值。 */
    private final T headers;

    /**
     * 构造时保存首部集合。
     *
     * @param headers 首部集合
     */
    public NettyHttpHeaders(T headers) {
        this.headers = headers;
    }

    /**
     * 结果取自 {@code headers.size()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#size
     */
    @Override
    public final int size() {
        return headers.size();
    }

    /**
     * 判断空值条件是否成立。判定条件为 {@code headers.isEmpty()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#isEmpty
     */
    @Override
    public final boolean isEmpty() {
        return headers.isEmpty();
    }

    /**
     * 检查是否包含键。判定条件为 {@code headers.contains(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#containsKey
     */
    @Override
    public final boolean containsKey(CharSequence key) {
        return headers.contains(key);
    }

    /**
     * 读取首项。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#getFirst
     */
    @Override
    public final String getFirst(CharSequence name) {
        CharSequence value = headers.get(name);
        return value == null ? null : value.toString();
    }

    /**
     * {@code all.isEmpty()} 成立时返回 {@code Collections.emptyList()}。
     * 相关处理委托给 {@code it.set}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#get
     */
    @Override
    public final List<String> get(CharSequence key) {
        List<CharSequence> all = headers.getAll(key);
        if (all.isEmpty()) {
            return Collections.emptyList();
        }
        ListIterator<CharSequence> it = all.listIterator();
        while (it.hasNext()) {
            CharSequence next = it.next();
            if (next != null && next.getClass() != String.class) {
                it.set(next.toString());
            }
        }
        return (List) all;
    }

    /**
     * 通过 {@code headers} 追加条目。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpHeaders
     */
    @Override
    public final HttpHeaders add(CharSequence name, String value) {
        headers.add(name, value);
        return this;
    }

    /**
     * 通过 {@code headers} 追加条目。
     *
     * @param name 名称
     * @param values 多个值
     */
    public final HttpHeaders add(CharSequence name, Iterable<String> values) {
        headers.add(name, values);
        return this;
    }

    /**
     * 通过 {@code headers} 追加条目。
     *
     * @param name 名称
     * @param values 多个值
     * @see org.apache.dubbo.remoting.http12.HttpHeaders
     */
    @Override
    public final HttpHeaders add(CharSequence name, String... values) {
        if (values != null && values.length != 0) {
            headers.add(name, Arrays.asList(values));
        }
        return this;
    }

    /**
     * 通过 {@code headers} 追加条目。
     *
     * @param map 映射表
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#add(java.util.Map)
     */
    @Override
    public final HttpHeaders add(Map<? extends CharSequence, ? extends Iterable<String>> map) {
        for (Entry<? extends CharSequence, ? extends Iterable<String>> entry : map.entrySet()) {
            headers.add(entry.getKey(), entry.getValue());
        }
        return this;
    }

    /**
     * 通过 {@code this.headers} 追加条目。
     *
     * @param headers 首部集合
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#add(org.apache.dubbo.remoting.http12.HttpHeaders)
     */
    @Override
    public final HttpHeaders add(HttpHeaders headers) {
        for (Entry<CharSequence, String> entry : headers) {
            this.headers.add(entry.getKey(), entry.getValue());
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpHeaders
     */
    @Override
    public final HttpHeaders set(CharSequence name, String value) {
        headers.set(name, value);
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     *
     * @param name 名称
     * @param values 多个值
     */
    public final HttpHeaders set(CharSequence name, Iterable<String> values) {
        headers.set(name, values);
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     *
     * @param name 名称
     * @param values 多个值
     * @see org.apache.dubbo.remoting.http12.HttpHeaders
     */
    @Override
    public final HttpHeaders set(CharSequence name, String... values) {
        if (values != null && values.length != 0) {
            headers.set(name, Arrays.asList(values));
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     *
     * @param map 映射表
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#set(java.util.Map)
     */
    @Override
    public final HttpHeaders set(Map<? extends CharSequence, ? extends Iterable<String>> map) {
        for (Entry<? extends CharSequence, ? extends Iterable<String>> entry : map.entrySet()) {
            headers.set(entry.getKey(), entry.getValue());
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code this.headers.set}。
     *
     * @param headers 首部集合
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#set(org.apache.dubbo.remoting.http12.HttpHeaders)
     */
    @Override
    public final HttpHeaders set(HttpHeaders headers) {
        for (Entry<CharSequence, String> entry : headers) {
            this.headers.set(entry.getKey(), entry.getValue());
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.getAllAndRemove}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#remove
     */
    @Override
    public final List<String> remove(CharSequence key) {
        return (List) headers.getAllAndRemove(key);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code headers.clear()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#clear
     */
    @Override
    public final void clear() {
        headers.clear();
    }

    /**
     * 相关处理委托给 {@code headers.names}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#names
     */
    @Override
    public final Set<String> names() {
        Set<CharSequence> names = headers.names();
        return new AbstractSet<String>() {
            @Override
            public Iterator<String> iterator() {
                Iterator<CharSequence> it = names.iterator();
                return new Iterator<String>() {
                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public String next() {
                        CharSequence next = it.next();
                        return next == null ? null : next.toString();
                    }

                    @Override
                    public void remove() {
                        it.remove();
                    }
                };
            }

            @Override
            public int size() {
                return names.size();
            }

            @Override
            public boolean contains(Object o) {
                return names.contains(o);
            }
        };
    }

    /**
     * 结果取自 {@code headers.names()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#nameSet
     */
    @Override
    public Set<CharSequence> nameSet() {
        return headers.names();
    }

    /**
     * 结果取自 {@code headers.isEmpty() ? Collections.emptyMap() : new HttpHeadersMapAdapter(this)}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#asMap
     */
    @Override
    public final Map<String, List<String>> asMap() {
        return headers.isEmpty() ? Collections.emptyMap() : new HttpHeadersMapAdapter(this);
    }

    /**
     * 新建并返回 {@code StringValueIterator}。返回用于遍历当前集合的迭代器。
     *
     * @see org.apache.dubbo.remoting.http12.HttpHeaders#iterator
     */
    @Override
    public final Iterator<Entry<CharSequence, String>> iterator() {
        return new StringValueIterator(headers.iterator());
    }

    /**
     * 读取首部集合。
     *
     * @return 首部集合
     */
    public final T getHeaders() {
        return headers;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        return obj instanceof NettyHttpHeaders && headers.equals(((NettyHttpHeaders<?>) obj).headers);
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
        return getClass().getSimpleName() + "{" + "headers=" + headers + '}';
    }
}
