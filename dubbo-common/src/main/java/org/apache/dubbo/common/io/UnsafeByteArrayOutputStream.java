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
package org.apache.dubbo.common.io;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;

/**
 * Dubbo 公共组件中的 {@code UnsafeByteArrayOutputStream}。
 * 承接 {@code OutputStream} 的约定。主要处理入口为 {@code write}。
 *
 * UnsafeByteArrayOutputStream.
 */
public class UnsafeByteArrayOutputStream extends OutputStream {
    protected byte[] mBuffer;

    /** 由 {@code write} 更新，{@link #size} 读取。 */
    protected int mCount;

    /**
     * 沿用本类的构造流程，以 {@code 32} 作为委托参数。
     */
    public UnsafeByteArrayOutputStream() {
        this(32);
    }

    /**
     * 使用大小 创建 {@code UnsafeByteArrayOutputStream}。
     *
     * @param size 大小
     */
    public UnsafeByteArrayOutputStream(int size) {
        if (size < 0) {
            throw new IllegalArgumentException("Negative initial size: " + size);
        }
        mBuffer = new byte[size];
    }

    /**
     * 相关处理委托给 {@code Bytes.copyOf}。
     */
    @Override
    public void write(int b) {
        int newCount = mCount + 1;
        if (newCount > mBuffer.length) {
            mBuffer = Bytes.copyOf(mBuffer, Math.max(mBuffer.length << 1, newCount));
        }
        mBuffer[mCount] = (byte) b;
        mCount = newCount;
    }

    /**
     * {@code len == 0} 成立时直接结束处理。相关处理委托给 {@code Bytes.copyOf}。
     */
    @Override
    public void write(byte[] b, int off, int len) {
        if ((off < 0) || (off > b.length) || (len < 0) || ((off + len) > b.length) || ((off + len) < 0)) {
            throw new IndexOutOfBoundsException();
        }
        if (len == 0) {
            return;
        }
        int newCount = mCount + len;
        if (newCount > mBuffer.length) {
            mBuffer = Bytes.copyOf(mBuffer, Math.max(mBuffer.length << 1, newCount));
        }
        System.arraycopy(b, off, mBuffer, mCount, len);
        mCount = newCount;
    }

    /**
     * 返回字段 {@code mCount}。
     */
    public int size() {
        return mCount;
    }

    /**
     * 将 {@code 0} 保存到字段 {@code mCount}。
     */
    public void reset() {
        mCount = 0;
    }

    /**
     * 转换为字节数组。结果取自 {@code Bytes.copyOf(mBuffer, mCount)}。
     */
    public byte[] toByteArray() {
        return Bytes.copyOf(mBuffer, mCount);
    }

    /**
     * 转换为字节缓冲区。结果取自 {@code ByteBuffer.wrap(mBuffer, 0, mCount)}。
     */
    public ByteBuffer toByteBuffer() {
        return ByteBuffer.wrap(mBuffer, 0, mCount);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code out.write(mBuffer, 0, mCount)}。
     */
    public void writeTo(OutputStream out) throws IOException {
        out.write(mBuffer, 0, mCount);
    }

    /**
     * 新建并返回 {@code String}。转换为字符串。
     */
    @Override
    public String toString() {
        return new String(mBuffer, 0, mCount);
    }

    /**
     * 新建并返回 {@code String}。转换为字符串。
     *
     * @param charset 字符集
     */
    public String toString(String charset) throws UnsupportedEncodingException {
        return new String(mBuffer, 0, mCount, charset);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void close() throws IOException {}
}
