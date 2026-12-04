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

import org.apache.dubbo.common.serialize.ObjectOutput;

import java.io.IOException;
import java.io.OutputStream;

import com.alibaba.fastjson2.JSONB;
import com.alibaba.fastjson2.JSONWriter;

/**
 * 对象序列化中的 {@code FastJson2ObjectOutput}。
 * 承接 {@link org.apache.dubbo.common.serialize.ObjectOutput} 的约定。
 * 主要处理入口为 {@code writeBool}。
 *
 * FastJson object output implementation
 */
public class FastJson2ObjectOutput implements ObjectOutput {

    /** 在 构造函数 中通过 {@code setCreator} 访问的 {@code Fastjson2CreatorManager}。 */
    private final Fastjson2CreatorManager fastjson2CreatorManager;

    /** 在 {@link #writeObject} 中通过 {@code getSecurityFilter} 访问的 {@code Fastjson2SecurityManager}。 */
    private final Fastjson2SecurityManager fastjson2SecurityManager;

    /** 类加载器。 */
    private volatile ClassLoader classLoader;

    /** 在 {@code writeBytes} 中通过 {@code write} 访问的 {@code OutputStream}。 */
    private final OutputStream os;

    /**
     * 构造时保存{@code fastjson2CreatorManager}、{@code fastjson2SecurityManager}、{@code os}。
     */
    public FastJson2ObjectOutput(
            Fastjson2CreatorManager fastjson2CreatorManager,
            Fastjson2SecurityManager fastjson2SecurityManager,
            OutputStream out) {
        this.fastjson2CreatorManager = fastjson2CreatorManager;
        this.fastjson2SecurityManager = fastjson2SecurityManager;
        this.classLoader = Thread.currentThread().getContextClassLoader();
        this.os = out;
        fastjson2CreatorManager.setCreator(classLoader);
    }

    /**
     * 写入布尔。具体调用 {@code writeObject(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeBool
     */
    @Override
    public void writeBool(boolean v) throws IOException {
        writeObject(v);
    }

    /**
     * 写入字节。具体调用 {@code writeObject(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeByte
     */
    @Override
    public void writeByte(byte v) throws IOException {
        writeObject(v);
    }

    /**
     * 写入短整型。具体调用 {@code writeObject(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeShort
     */
    @Override
    public void writeShort(short v) throws IOException {
        writeObject(v);
    }

    /**
     * 写入整数。具体调用 {@code writeObject(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeInt
     */
    @Override
    public void writeInt(int v) throws IOException {
        writeObject(v);
    }

    /**
     * 写入长整型。具体调用 {@code writeObject(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeLong
     */
    @Override
    public void writeLong(long v) throws IOException {
        writeObject(v);
    }

    /**
     * 写入单精度浮点数。具体调用 {@code writeObject(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeFloat
     */
    @Override
    public void writeFloat(float v) throws IOException {
        writeObject(v);
    }

    /**
     * 写入双精度浮点数。具体调用 {@code writeObject(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeDouble
     */
    @Override
    public void writeDouble(double v) throws IOException {
        writeObject(v);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code writeObject(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeUTF
     */
    @Override
    public void writeUTF(String v) throws IOException {
        writeObject(v);
    }

    /**
     * 写入字节数据。其中写入长度的步骤交给 {@link #writeLength}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeBytes(byte[])
     */
    @Override
    public void writeBytes(byte[] b) throws IOException {
        writeLength(b.length);
        os.write(b);
    }

    /**
     * 写入字节数据。其中写入长度的步骤交给 {@link #writeLength}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeBytes(byte[],int,int)
     */
    @Override
    public void writeBytes(byte[] b, int off, int len) throws IOException {
        writeLength(len);
        os.write(b, off, len);
    }

    /**
     * 写入对象。内部调用 {@link #updateClassLoaderIfNeed}。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.serialize.ObjectOutput#writeObject
     */
    @Override
    public void writeObject(Object obj) throws IOException {
        updateClassLoaderIfNeed();
        byte[] bytes;
        if (fastjson2SecurityManager.getSecurityFilter().isCheckSerializable()) {
            bytes = JSONB.toBytes(
                    obj,
                    JSONWriter.Feature.WriteClassName,
                    JSONWriter.Feature.FieldBased,
                    JSONWriter.Feature.ErrorOnNoneSerializable,
                    JSONWriter.Feature.ReferenceDetection,
                    JSONWriter.Feature.WriteNulls,
                    JSONWriter.Feature.NotWriteDefaultValue,
                    JSONWriter.Feature.NotWriteHashMapArrayListClassName,
                    JSONWriter.Feature.WriteNameAsSymbol);
        } else {
            bytes = JSONB.toBytes(
                    obj,
                    JSONWriter.Feature.WriteClassName,
                    JSONWriter.Feature.FieldBased,
                    JSONWriter.Feature.ReferenceDetection,
                    JSONWriter.Feature.WriteNulls,
                    JSONWriter.Feature.NotWriteDefaultValue,
                    JSONWriter.Feature.NotWriteHashMapArrayListClassName,
                    JSONWriter.Feature.WriteNameAsSymbol);
        }
        writeLength(bytes.length);
        os.write(bytes);
        os.flush();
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
     * 写入长度。相关处理委托给 {@code os.write}。
     *
     * @param value 值
     */
    private void writeLength(int value) throws IOException {
        byte[] bytes = new byte[Integer.BYTES];
        int length = bytes.length;
        for (int i = 0; i < length; i++) {
            bytes[length - i - 1] = (byte) (value & 0xFF);
            value >>= 8;
        }
        os.write(bytes);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code os.flush()}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#flushBuffer
     */
    @Override
    public void flushBuffer() throws IOException {
        os.flush();
    }
}
