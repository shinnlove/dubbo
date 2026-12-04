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
package org.apache.dubbo.common.serialize.fastjson2;

import org.apache.dubbo.common.serialize.ObjectInput;
import org.apache.dubbo.common.utils.ClassUtils;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;

import com.alibaba.fastjson2.JSONB;
import com.alibaba.fastjson2.JSONReader;

/**
 * 对象序列化中的 {@code FastJson2ObjectInput}。
 * 承接 {@link org.apache.dubbo.common.serialize.ObjectInput} 的约定。
 * 主要处理入口为 {@code readBool}。
 *
 * FastJson object input implementation
 */
public class FastJson2ObjectInput implements ObjectInput {

    /** 在 构造函数 中通过 {@code setCreator} 访问的 {@code Fastjson2CreatorManager}。 */
    private final Fastjson2CreatorManager fastjson2CreatorManager;

    /** 在 {@code readObject} 中通过 {@code getSecurityFilter} 访问的 {@code Fastjson2SecurityManager}。 */
    private final Fastjson2SecurityManager fastjson2SecurityManager;

    /** 类加载器。 */
    private volatile ClassLoader classLoader;

    /** 在 {@link #readBytes} 中通过 {@code read} 访问的 {@code InputStream}。 */
    private final InputStream is;

    /**
     * 构造时保存{@code fastjson2CreatorManager}、{@code fastjson2SecurityManager}、{@code is}。
     */
    public FastJson2ObjectInput(
            Fastjson2CreatorManager fastjson2CreatorManager,
            Fastjson2SecurityManager fastjson2SecurityManager,
            InputStream in) {
        this.fastjson2CreatorManager = fastjson2CreatorManager;
        this.fastjson2SecurityManager = fastjson2SecurityManager;
        this.classLoader = Thread.currentThread().getContextClassLoader();
        this.is = in;
        fastjson2CreatorManager.setCreator(classLoader);
    }

    /**
     * 读取布尔。判定条件为 {@code readObject(boolean.class)}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readBool
     */
    @Override
    public boolean readBool() throws IOException {
        return readObject(boolean.class);
    }

    /**
     * 读取字节。结果取自 {@code readObject(byte.class)}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readByte
     */
    @Override
    public byte readByte() throws IOException {
        return readObject(byte.class);
    }

    /**
     * 读取短整型。结果取自 {@code readObject(short.class)}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readShort
     */
    @Override
    public short readShort() throws IOException {
        return readObject(short.class);
    }

    /**
     * 读取整数。结果取自 {@code readObject(int.class)}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readInt
     */
    @Override
    public int readInt() throws IOException {
        return readObject(int.class);
    }

    /**
     * 读取长整型。结果取自 {@code readObject(long.class)}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readLong
     */
    @Override
    public long readLong() throws IOException {
        return readObject(long.class);
    }

    /**
     * 读取单精度浮点数。结果取自 {@code readObject(float.class)}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readFloat
     */
    @Override
    public float readFloat() throws IOException {
        return readObject(float.class);
    }

    /**
     * 读取双精度浮点数。结果取自 {@code readObject(double.class)}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readDouble
     */
    @Override
    public double readDouble() throws IOException {
        return readObject(double.class);
    }

    /**
     * 结果取自 {@code readObject(String.class)}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readUTF
     */
    @Override
    public String readUTF() throws IOException {
        return readObject(String.class);
    }

    /**
     * 读取字节数据。{@code read != length} 成立时抛出 {@code IllegalArgumentException}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readBytes
     */
    @Override
    public byte[] readBytes() throws IOException {
        int length = readLength();
        byte[] bytes = new byte[length];
        int read = is.read(bytes, 0, length);
        if (read != length) {
            throw new IllegalArgumentException(
                    "deserialize failed. expected read length: " + length + " but actual read: " + read);
        }
        return bytes;
    }

    /**
     * 读取对象。结果取自 {@code readObject(Object.class)}。
     *
     * @see org.apache.dubbo.common.serialize.ObjectInput#readObject()
     */
    @Override
    public Object readObject() throws IOException, ClassNotFoundException {
        return readObject(Object.class);
    }

    /**
     * 读取对象。{@code read != length} 成立时抛出 {@code IllegalArgumentException}。
     *
     * @see org.apache.dubbo.common.serialize.ObjectInput#readObject(Class)
     */
    @Override
    public <T> T readObject(Class<T> cls) throws IOException {
        updateClassLoaderIfNeed();
        int length = readLength();
        byte[] bytes = new byte[length];
        int read = is.read(bytes, 0, length);
        if (read != length) {
            throw new IllegalArgumentException(
                    "deserialize failed. expected read length: " + length + " but actual read: " + read);
        }
        Fastjson2SecurityManager.Handler securityFilter = fastjson2SecurityManager.getSecurityFilter();
        T result;
        if (securityFilter.isCheckSerializable()) {
            result = JSONB.parseObject(
                    bytes,
                    cls,
                    securityFilter,
                    JSONReader.Feature.UseDefaultConstructorAsPossible,
                    JSONReader.Feature.ErrorOnNoneSerializable,
                    JSONReader.Feature.IgnoreAutoTypeNotMatch,
                    JSONReader.Feature.UseNativeObject,
                    JSONReader.Feature.FieldBased);
        } else {
            result = JSONB.parseObject(
                    bytes,
                    cls,
                    securityFilter,
                    JSONReader.Feature.UseDefaultConstructorAsPossible,
                    JSONReader.Feature.UseNativeObject,
                    JSONReader.Feature.IgnoreAutoTypeNotMatch,
                    JSONReader.Feature.FieldBased);
        }
        if (result != null && cls != null && !ClassUtils.isMatch(result.getClass(), cls)) {
            throw new IllegalArgumentException(
                    "deserialize failed. expected class: " + cls + " but actual class: " + result.getClass());
        }
        return result;
    }

    /**
     * 读取对象。{@code read != length} 成立时抛出 {@code IllegalArgumentException}。
     *
     * @param type 类型
     * @see org.apache.dubbo.common.serialize.ObjectInput#readObject(Class,java.lang.reflect.Type)
     */
    @Override
    public <T> T readObject(Class<T> cls, Type type) throws IOException, ClassNotFoundException {
        updateClassLoaderIfNeed();
        int length = readLength();
        byte[] bytes = new byte[length];
        int read = is.read(bytes, 0, length);
        if (read != length) {
            throw new IllegalArgumentException(
                    "deserialize failed. expected read length: " + length + " but actual read: " + read);
        }
        Fastjson2SecurityManager.Handler securityFilter = fastjson2SecurityManager.getSecurityFilter();
        T result;
        if (securityFilter.isCheckSerializable()) {
            result = JSONB.parseObject(
                    bytes,
                    cls,
                    securityFilter,
                    JSONReader.Feature.UseDefaultConstructorAsPossible,
                    JSONReader.Feature.ErrorOnNoneSerializable,
                    JSONReader.Feature.IgnoreAutoTypeNotMatch,
                    JSONReader.Feature.UseNativeObject,
                    JSONReader.Feature.FieldBased);
        } else {
            result = JSONB.parseObject(
                    bytes,
                    cls,
                    securityFilter,
                    JSONReader.Feature.UseDefaultConstructorAsPossible,
                    JSONReader.Feature.UseNativeObject,
                    JSONReader.Feature.IgnoreAutoTypeNotMatch,
                    JSONReader.Feature.FieldBased);
        }
        if (result != null && cls != null && !ClassUtils.isMatch(result.getClass(), cls)) {
            throw new IllegalArgumentException(
                    "deserialize failed. expected class: " + cls + " but actual class: " + result.getClass());
        }
        return result;
    }

    /**
     * 相关处理委托给 {@code fastjson2CreatorManager.setCreator}。
     */
    private void updateClassLoaderIfNeed() {
        ClassLoader currentClassLoader = Thread.currentThread().getContextClassLoader();
        if (currentClassLoader != classLoader) {
            fastjson2CreatorManager.setCreator(currentClassLoader);
            classLoader = currentClassLoader;
        }
    }

    /**
     * 读取长度。{@code read != Integer.BYTES} 成立时抛出 {@code IllegalArgumentException}。
     */
    private int readLength() throws IOException {
        byte[] bytes = new byte[Integer.BYTES];
        int read = is.read(bytes, 0, Integer.BYTES);
        if (read != Integer.BYTES) {
            throw new IllegalArgumentException(
                    "deserialize failed. expected read length: " + Integer.BYTES + " but actual read: " + read);
        }
        int value = 0;
        for (byte b : bytes) {
            value = (value << 8) + (b & 0xFF);
        }
        return value;
    }
}
