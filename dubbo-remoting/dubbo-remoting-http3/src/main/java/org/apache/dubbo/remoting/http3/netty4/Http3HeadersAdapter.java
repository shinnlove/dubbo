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
package org.apache.dubbo.remoting.http3.netty4;

import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;

import io.netty.handler.codec.Headers;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http3.Http3Headers;

/**
 * 远程通信中的适配器。承接 {@code Http3Headers} 的约定。
 */
public final class Http3HeadersAdapter implements Http3Headers {

    /** 首部集合。 */
    private final Http2Headers headers;

    /**
     * 构造时保存首部集合。
     *
     * @param headers 首部集合
     */
    public Http3HeadersAdapter(Http2Headers headers) {
        this.headers = headers;
    }

    /**
     * 返回用于遍历当前集合的迭代器。结果取自 {@code headers.iterator()}。
     */
    @Override
    public Iterator<Entry<CharSequence, CharSequence>> iterator() {
        return headers.iterator();
    }

    /**
     * 结果取自 {@code headers.valueIterator(name)}。
     *
     * @param name 名称
     */
    @Override
    public Iterator<CharSequence> valueIterator(CharSequence name) {
        return headers.valueIterator(name);
    }

    /**
     * 相关处理委托给 {@code headers.method}。
     *
     * @param value 值
     */
    @Override
    public Http3Headers method(CharSequence value) {
        headers.method(value);
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.scheme}。
     *
     * @param value 值
     */
    @Override
    public Http3Headers scheme(CharSequence value) {
        headers.scheme(value);
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.authority}。
     *
     * @param value 值
     */
    @Override
    public Http3Headers authority(CharSequence value) {
        headers.authority(value);
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.path}。
     *
     * @param value 值
     */
    @Override
    public Http3Headers path(CharSequence value) {
        headers.path(value);
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.status}。
     *
     * @param value 值
     */
    @Override
    public Http3Headers status(CharSequence value) {
        headers.status(value);
        return this;
    }

    /**
     * 结果取自 {@code headers.method()}。
     */
    @Override
    public CharSequence method() {
        return headers.method();
    }

    /**
     * 结果取自 {@code headers.scheme()}。
     */
    @Override
    public CharSequence scheme() {
        return headers.scheme();
    }

    /**
     * 结果取自 {@code headers.authority()}。
     */
    @Override
    public CharSequence authority() {
        return headers.authority();
    }

    /**
     * 结果取自 {@code headers.path()}。
     */
    @Override
    public CharSequence path() {
        return headers.path();
    }

    /**
     * 结果取自 {@code headers.status()}。
     */
    @Override
    public CharSequence status() {
        return headers.status();
    }

    /**
     * 检查当前状态。判定条件为 {@code headers.contains(name, value, caseInsensitive)}。
     *
     * @param name 名称
     * @param value 值
     * @return 条件是否成立
     */
    @Override
    public boolean contains(CharSequence name, CharSequence value, boolean caseInsensitive) {
        return headers.contains(name, value, caseInsensitive);
    }

    /**
     * 结果取自 {@code headers.get(charSequence)}。
     */
    @Override
    public CharSequence get(CharSequence charSequence) {
        return headers.get(charSequence);
    }

    /**
     * 结果取自 {@code headers.get(charSequence, charSequence2)}。
     */
    @Override
    public CharSequence get(CharSequence charSequence, CharSequence charSequence2) {
        return headers.get(charSequence, charSequence2);
    }

    /**
     * 结果取自 {@code headers.getAndRemove(charSequence)}。
     */
    @Override
    public CharSequence getAndRemove(CharSequence charSequence) {
        return headers.getAndRemove(charSequence);
    }

    /**
     * 结果取自 {@code headers.getAndRemove(charSequence, charSequence2)}。
     */
    @Override
    public CharSequence getAndRemove(CharSequence charSequence, CharSequence charSequence2) {
        return headers.getAndRemove(charSequence, charSequence2);
    }

    /**
     * 结果取自 {@code headers.getAll(charSequence)}。
     */
    @Override
    public List<CharSequence> getAll(CharSequence charSequence) {
        return headers.getAll(charSequence);
    }

    /**
     * 结果取自 {@code headers.getAllAndRemove(charSequence)}。
     */
    @Override
    public List<CharSequence> getAllAndRemove(CharSequence charSequence) {
        return headers.getAllAndRemove(charSequence);
    }

    /**
     * 读取布尔值。判定条件为 {@code headers.getBoolean(charSequence)}。
     *
     * @return 布尔值
     */
    @Override
    public Boolean getBoolean(CharSequence charSequence) {
        return headers.getBoolean(charSequence);
    }

    /**
     * 读取布尔值。判定条件为 {@code headers.getBoolean(charSequence, b)}。
     *
     * @return 布尔值
     */
    @Override
    public boolean getBoolean(CharSequence charSequence, boolean b) {
        return headers.getBoolean(charSequence, b);
    }

    /**
     * 读取字节。结果取自 {@code headers.getByte(charSequence)}。
     *
     * @return 字节
     */
    @Override
    public Byte getByte(CharSequence charSequence) {
        return headers.getByte(charSequence);
    }

    /**
     * 读取字节。结果取自 {@code headers.getByte(charSequence, b)}。
     *
     * @return 字节
     */
    @Override
    public byte getByte(CharSequence charSequence, byte b) {
        return headers.getByte(charSequence, b);
    }

    /**
     * 读取字符。结果取自 {@code headers.getChar(charSequence)}。
     *
     * @return 字符
     */
    @Override
    public Character getChar(CharSequence charSequence) {
        return headers.getChar(charSequence);
    }

    /**
     * 读取字符。结果取自 {@code headers.getChar(charSequence, c)}。
     *
     * @return 字符
     */
    @Override
    public char getChar(CharSequence charSequence, char c) {
        return headers.getChar(charSequence, c);
    }

    /**
     * 读取短整型。结果取自 {@code headers.getShort(charSequence)}。
     *
     * @return 短整型
     */
    @Override
    public Short getShort(CharSequence charSequence) {
        return headers.getShort(charSequence);
    }

    /**
     * 读取短整型。结果取自 {@code headers.getShort(charSequence, i)}。
     *
     * @return 短整型
     */
    @Override
    public short getShort(CharSequence charSequence, short i) {
        return headers.getShort(charSequence, i);
    }

    /**
     * 读取整数。结果取自 {@code headers.getInt(charSequence)}。
     *
     * @return 整数
     */
    @Override
    public Integer getInt(CharSequence charSequence) {
        return headers.getInt(charSequence);
    }

    /**
     * 读取整数。结果取自 {@code headers.getInt(charSequence, i)}。
     *
     * @return 整数
     */
    @Override
    public int getInt(CharSequence charSequence, int i) {
        return headers.getInt(charSequence, i);
    }

    /**
     * 读取长整型。结果取自 {@code headers.getLong(charSequence)}。
     *
     * @return 长整型
     */
    @Override
    public Long getLong(CharSequence charSequence) {
        return headers.getLong(charSequence);
    }

    /**
     * 读取长整型。结果取自 {@code headers.getLong(charSequence, l)}。
     *
     * @return 长整型
     */
    @Override
    public long getLong(CharSequence charSequence, long l) {
        return headers.getLong(charSequence, l);
    }

    /**
     * 读取单精度浮点数。结果取自 {@code headers.getFloat(charSequence)}。
     *
     * @return 单精度浮点数
     */
    @Override
    public Float getFloat(CharSequence charSequence) {
        return headers.getFloat(charSequence);
    }

    /**
     * 读取单精度浮点数。结果取自 {@code headers.getFloat(charSequence, v)}。
     *
     * @return 单精度浮点数
     */
    @Override
    public float getFloat(CharSequence charSequence, float v) {
        return headers.getFloat(charSequence, v);
    }

    /**
     * 读取双精度浮点数。结果取自 {@code headers.getDouble(charSequence)}。
     *
     * @return 双精度浮点数
     */
    @Override
    public Double getDouble(CharSequence charSequence) {
        return headers.getDouble(charSequence);
    }

    /**
     * 读取双精度浮点数。结果取自 {@code headers.getDouble(charSequence, v)}。
     *
     * @return 双精度浮点数
     */
    @Override
    public double getDouble(CharSequence charSequence, double v) {
        return headers.getDouble(charSequence, v);
    }

    /**
     * 读取时间毫秒。结果取自 {@code headers.getTimeMillis(charSequence)}。
     *
     * @return 时间毫秒
     */
    @Override
    public Long getTimeMillis(CharSequence charSequence) {
        return headers.getTimeMillis(charSequence);
    }

    /**
     * 读取时间毫秒。结果取自 {@code headers.getTimeMillis(charSequence, l)}。
     *
     * @return 时间毫秒
     */
    @Override
    public long getTimeMillis(CharSequence charSequence, long l) {
        return headers.getTimeMillis(charSequence, l);
    }

    /**
     * 检查当前状态。判定条件为 {@code headers.getBooleanAndRemove(charSequence)}。
     *
     * @return 布尔结果
     */
    @Override
    public Boolean getBooleanAndRemove(CharSequence charSequence) {
        return headers.getBooleanAndRemove(charSequence);
    }

    /**
     * 检查当前状态。判定条件为 {@code headers.getBooleanAndRemove(charSequence, b)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean getBooleanAndRemove(CharSequence charSequence, boolean b) {
        return headers.getBooleanAndRemove(charSequence, b);
    }

    /**
     * 结果取自 {@code headers.getByteAndRemove(charSequence)}。
     */
    @Override
    public Byte getByteAndRemove(CharSequence charSequence) {
        return headers.getByteAndRemove(charSequence);
    }

    /**
     * 结果取自 {@code headers.getByteAndRemove(charSequence, b)}。
     */
    @Override
    public byte getByteAndRemove(CharSequence charSequence, byte b) {
        return headers.getByteAndRemove(charSequence, b);
    }

    /**
     * 结果取自 {@code headers.getCharAndRemove(charSequence)}。
     */
    @Override
    public Character getCharAndRemove(CharSequence charSequence) {
        return headers.getCharAndRemove(charSequence);
    }

    /**
     * 结果取自 {@code headers.getCharAndRemove(charSequence, c)}。
     */
    @Override
    public char getCharAndRemove(CharSequence charSequence, char c) {
        return headers.getCharAndRemove(charSequence, c);
    }

    /**
     * 结果取自 {@code headers.getShortAndRemove(charSequence)}。
     */
    @Override
    public Short getShortAndRemove(CharSequence charSequence) {
        return headers.getShortAndRemove(charSequence);
    }

    /**
     * 结果取自 {@code headers.getShortAndRemove(charSequence, i)}。
     */
    @Override
    public short getShortAndRemove(CharSequence charSequence, short i) {
        return headers.getShortAndRemove(charSequence, i);
    }

    /**
     * 结果取自 {@code headers.getIntAndRemove(charSequence)}。
     */
    @Override
    public Integer getIntAndRemove(CharSequence charSequence) {
        return headers.getIntAndRemove(charSequence);
    }

    /**
     * 结果取自 {@code headers.getIntAndRemove(charSequence, i)}。
     */
    @Override
    public int getIntAndRemove(CharSequence charSequence, int i) {
        return headers.getIntAndRemove(charSequence, i);
    }

    /**
     * 结果取自 {@code headers.getLongAndRemove(charSequence)}。
     */
    @Override
    public Long getLongAndRemove(CharSequence charSequence) {
        return headers.getLongAndRemove(charSequence);
    }

    /**
     * 结果取自 {@code headers.getLongAndRemove(charSequence, l)}。
     */
    @Override
    public long getLongAndRemove(CharSequence charSequence, long l) {
        return headers.getLongAndRemove(charSequence, l);
    }

    /**
     * 结果取自 {@code headers.getFloatAndRemove(charSequence)}。
     */
    @Override
    public Float getFloatAndRemove(CharSequence charSequence) {
        return headers.getFloatAndRemove(charSequence);
    }

    /**
     * 结果取自 {@code headers.getFloatAndRemove(charSequence, v)}。
     */
    @Override
    public float getFloatAndRemove(CharSequence charSequence, float v) {
        return headers.getFloatAndRemove(charSequence, v);
    }

    /**
     * 结果取自 {@code headers.getDoubleAndRemove(charSequence)}。
     */
    @Override
    public Double getDoubleAndRemove(CharSequence charSequence) {
        return headers.getDoubleAndRemove(charSequence);
    }

    /**
     * 结果取自 {@code headers.getDoubleAndRemove(charSequence, v)}。
     */
    @Override
    public double getDoubleAndRemove(CharSequence charSequence, double v) {
        return headers.getDoubleAndRemove(charSequence, v);
    }

    /**
     * 结果取自 {@code headers.getTimeMillisAndRemove(charSequence)}。
     */
    @Override
    public Long getTimeMillisAndRemove(CharSequence charSequence) {
        return headers.getTimeMillisAndRemove(charSequence);
    }

    /**
     * 结果取自 {@code headers.getTimeMillisAndRemove(charSequence, l)}。
     */
    @Override
    public long getTimeMillisAndRemove(CharSequence charSequence, long l) {
        return headers.getTimeMillisAndRemove(charSequence, l);
    }

    /**
     * 检查当前状态。判定条件为 {@code headers.contains(charSequence)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean contains(CharSequence charSequence) {
        return headers.contains(charSequence);
    }

    /**
     * 检查当前状态。判定条件为 {@code headers.contains(charSequence, charSequence2)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean contains(CharSequence charSequence, CharSequence charSequence2) {
        return headers.contains(charSequence, charSequence2);
    }

    /**
     * 检查是否包含对象。判定条件为 {@code headers.containsObject(charSequence, o)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean containsObject(CharSequence charSequence, Object o) {
        return headers.containsObject(charSequence, o);
    }

    /**
     * 检查是否包含布尔值。判定条件为 {@code headers.containsBoolean(charSequence, b)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean containsBoolean(CharSequence charSequence, boolean b) {
        return headers.containsBoolean(charSequence, b);
    }

    /**
     * 检查是否包含字节。判定条件为 {@code headers.containsByte(charSequence, b)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean containsByte(CharSequence charSequence, byte b) {
        return headers.containsByte(charSequence, b);
    }

    /**
     * 检查是否包含字符。判定条件为 {@code headers.containsChar(charSequence, c)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean containsChar(CharSequence charSequence, char c) {
        return headers.containsChar(charSequence, c);
    }

    /**
     * 检查是否包含短整型。判定条件为 {@code headers.containsShort(charSequence, i)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean containsShort(CharSequence charSequence, short i) {
        return headers.containsShort(charSequence, i);
    }

    /**
     * 检查是否包含整数。判定条件为 {@code headers.containsInt(charSequence, i)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean containsInt(CharSequence charSequence, int i) {
        return headers.containsInt(charSequence, i);
    }

    /**
     * 检查是否包含长整型。判定条件为 {@code headers.containsLong(charSequence, l)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean containsLong(CharSequence charSequence, long l) {
        return headers.containsLong(charSequence, l);
    }

    /**
     * 检查是否包含单精度浮点数。判定条件为 {@code headers.containsFloat(charSequence, v)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean containsFloat(CharSequence charSequence, float v) {
        return headers.containsFloat(charSequence, v);
    }

    /**
     * 检查是否包含双精度浮点数。判定条件为 {@code headers.containsDouble(charSequence, v)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean containsDouble(CharSequence charSequence, double v) {
        return headers.containsDouble(charSequence, v);
    }

    /**
     * 检查是否包含时间毫秒。判定条件为 {@code headers.containsTimeMillis(charSequence, l)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean containsTimeMillis(CharSequence charSequence, long l) {
        return headers.containsTimeMillis(charSequence, l);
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
     * 结果取自 {@code headers.names()}。
     */
    @Override
    public Set<CharSequence> names() {
        return headers.names();
    }

    /**
     * 通过 {@code headers} 追加条目。
     */
    @Override
    public Http3Headers add(CharSequence charSequence, CharSequence charSequence2) {
        headers.add(charSequence, charSequence2);
        return this;
    }

    /**
     * 通过 {@code headers} 追加条目。
     */
    @Override
    public Http3Headers add(CharSequence charSequence, Iterable<? extends CharSequence> iterable) {
        headers.add(charSequence, iterable);
        return this;
    }

    /**
     * 通过 {@code headers} 追加条目。
     */
    @Override
    public Http3Headers add(CharSequence charSequence, CharSequence... charSequences) {
        headers.add(charSequence, charSequences);
        return this;
    }

    /**
     * 添加对象。相关处理委托给 {@code headers.addObject}。
     */
    @Override
    public Http3Headers addObject(CharSequence charSequence, Object o) {
        headers.addObject(charSequence, o);
        return this;
    }

    /**
     * 添加对象。相关处理委托给 {@code headers.addObject}。
     */
    @Override
    public Http3Headers addObject(CharSequence charSequence, Iterable<?> iterable) {
        headers.addObject(charSequence, iterable);
        return this;
    }

    /**
     * 添加对象。相关处理委托给 {@code headers.addObject}。
     */
    @Override
    public Http3Headers addObject(CharSequence charSequence, Object... objects) {
        headers.addObject(charSequence, objects);
        return this;
    }

    /**
     * 添加布尔值。相关处理委托给 {@code headers.addBoolean}。
     */
    @Override
    public Http3Headers addBoolean(CharSequence charSequence, boolean b) {
        headers.addBoolean(charSequence, b);
        return this;
    }

    /**
     * 添加字节。相关处理委托给 {@code headers.addByte}。
     */
    @Override
    public Http3Headers addByte(CharSequence charSequence, byte b) {
        headers.addByte(charSequence, b);
        return this;
    }

    /**
     * 添加字符。相关处理委托给 {@code headers.addChar}。
     */
    @Override
    public Http3Headers addChar(CharSequence charSequence, char c) {
        headers.addChar(charSequence, c);
        return this;
    }

    /**
     * 添加短整型。相关处理委托给 {@code headers.addShort}。
     */
    @Override
    public Http3Headers addShort(CharSequence charSequence, short i) {
        headers.addShort(charSequence, i);
        return this;
    }

    /**
     * 添加整数。相关处理委托给 {@code headers.addInt}。
     */
    @Override
    public Http3Headers addInt(CharSequence charSequence, int i) {
        headers.addInt(charSequence, i);
        return this;
    }

    /**
     * 添加长整型。相关处理委托给 {@code headers.addLong}。
     */
    @Override
    public Http3Headers addLong(CharSequence charSequence, long l) {
        headers.addLong(charSequence, l);
        return this;
    }

    /**
     * 添加单精度浮点数。相关处理委托给 {@code headers.addFloat}。
     */
    @Override
    public Http3Headers addFloat(CharSequence charSequence, float v) {
        headers.addFloat(charSequence, v);
        return this;
    }

    /**
     * 添加双精度浮点数。相关处理委托给 {@code headers.addDouble}。
     */
    @Override
    public Http3Headers addDouble(CharSequence charSequence, double v) {
        headers.addDouble(charSequence, v);
        return this;
    }

    /**
     * 添加时间毫秒。相关处理委托给 {@code headers.addTimeMillis}。
     */
    @Override
    public Http3Headers addTimeMillis(CharSequence charSequence, long l) {
        headers.addTimeMillis(charSequence, l);
        return this;
    }

    /**
     * 通过 {@code this.headers} 追加条目。
     *
     * @param headers 首部集合
     */
    @Override
    public Http3Headers add(Headers<? extends CharSequence, ? extends CharSequence, ?> headers) {
        this.headers.add(headers);
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     */
    @Override
    public Http3Headers set(CharSequence charSequence, CharSequence charSequence2) {
        headers.set(charSequence, charSequence2);
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     */
    @Override
    public Http3Headers set(CharSequence charSequence, Iterable<? extends CharSequence> iterable) {
        headers.set(charSequence, iterable);
        return this;
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     */
    @Override
    public Http3Headers set(CharSequence charSequence, CharSequence... charSequences) {
        headers.set(charSequence, charSequences);
        return this;
    }

    /**
     * 设置对象。相关处理委托给 {@code headers.setObject}。
     */
    @Override
    public Http3Headers setObject(CharSequence charSequence, Object o) {
        headers.setObject(charSequence, o);
        return this;
    }

    /**
     * 设置对象。相关处理委托给 {@code headers.setObject}。
     */
    @Override
    public Http3Headers setObject(CharSequence charSequence, Iterable<?> iterable) {
        headers.setObject(charSequence, iterable);
        return this;
    }

    /**
     * 设置对象。相关处理委托给 {@code headers.setObject}。
     */
    @Override
    public Http3Headers setObject(CharSequence charSequence, Object... objects) {
        headers.setObject(charSequence, objects);
        return this;
    }

    /**
     * 设置布尔值。相关处理委托给 {@code headers.setBoolean}。
     */
    @Override
    public Http3Headers setBoolean(CharSequence charSequence, boolean b) {
        headers.setBoolean(charSequence, b);
        return this;
    }

    /**
     * 设置字节。相关处理委托给 {@code headers.setByte}。
     */
    @Override
    public Http3Headers setByte(CharSequence charSequence, byte b) {
        headers.setByte(charSequence, b);
        return this;
    }

    /**
     * 设置字符。相关处理委托给 {@code headers.setChar}。
     */
    @Override
    public Http3Headers setChar(CharSequence charSequence, char c) {
        headers.setChar(charSequence, c);
        return this;
    }

    /**
     * 设置短整型。相关处理委托给 {@code headers.setShort}。
     */
    @Override
    public Http3Headers setShort(CharSequence charSequence, short i) {
        headers.setShort(charSequence, i);
        return this;
    }

    /**
     * 设置整数。相关处理委托给 {@code headers.setInt}。
     */
    @Override
    public Http3Headers setInt(CharSequence charSequence, int i) {
        headers.setInt(charSequence, i);
        return this;
    }

    /**
     * 设置长整型。相关处理委托给 {@code headers.setLong}。
     */
    @Override
    public Http3Headers setLong(CharSequence charSequence, long l) {
        headers.setLong(charSequence, l);
        return this;
    }

    /**
     * 设置单精度浮点数。相关处理委托给 {@code headers.setFloat}。
     */
    @Override
    public Http3Headers setFloat(CharSequence charSequence, float v) {
        headers.setFloat(charSequence, v);
        return this;
    }

    /**
     * 设置双精度浮点数。相关处理委托给 {@code headers.setDouble}。
     */
    @Override
    public Http3Headers setDouble(CharSequence charSequence, double v) {
        headers.setDouble(charSequence, v);
        return this;
    }

    /**
     * 设置时间毫秒。相关处理委托给 {@code headers.setTimeMillis}。
     */
    @Override
    public Http3Headers setTimeMillis(CharSequence charSequence, long l) {
        headers.setTimeMillis(charSequence, l);
        return this;
    }

    /**
     * 相关处理委托给 {@code this.headers.set}。
     *
     * @param headers 首部集合
     */
    @Override
    public Http3Headers set(Headers<? extends CharSequence, ? extends CharSequence, ?> headers) {
        this.headers.set(headers);
        return this;
    }

    /**
     * 相关处理委托给 {@code this.headers.setAll}。
     *
     * @param headers 首部集合
     */
    @Override
    public Http3Headers setAll(Headers<? extends CharSequence, ? extends CharSequence, ?> headers) {
        this.headers.setAll(headers);
        return this;
    }

    /**
     * 检查当前状态。判定条件为 {@code headers.remove(charSequence)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean remove(CharSequence charSequence) {
        return headers.remove(charSequence);
    }

    /**
     * 执行期间清空 {@code headers}。
     */
    @Override
    public Http3Headers clear() {
        headers.clear();
        return this;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code headers.forEach(action)}。
     *
     * @param action 操作
     */
    @Override
    public void forEach(Consumer<? super Entry<CharSequence, CharSequence>> action) {
        headers.forEach(action);
    }

    /**
     * 结果取自 {@code headers.spliterator()}。
     */
    @Override
    public Spliterator<Entry<CharSequence, CharSequence>> spliterator() {
        return headers.spliterator();
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code headers.hashCode()}。
     */
    @Override
    public int hashCode() {
        return headers.hashCode();
    }

    /**
     * 按本类型的相等规则比较两个对象。
     * 判定条件为 {@code this == obj || obj instanceof Http3Headers && headers.equals(obj)}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof Http3Headers && headers.equals(obj);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "Http3HeadersAdapter{headers=" + headers + '}';
    }
}
