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
import java.io.Writer;

/**
 * Dubbo 公共组件中的 {@code UnsafeStringWriter}。承接 {@code Writer} 的约定。
 * 主要处理入口为 {@code write}。
 *
 * Thread-unsafe StringWriter.
 */
public class UnsafeStringWriter extends Writer {
    /** 在 {@code write} 中通过 {@code append} 访问的 {@code StringBuilder}。 */
    private final StringBuilder mBuffer;

    /**
     * 初始化 {@code UnsafeStringWriter}。
     */
    public UnsafeStringWriter() {
        lock = mBuffer = new StringBuilder();
    }

    /**
     * 使用大小 创建 {@code UnsafeStringWriter}。
     *
     * @param size 大小
     */
    public UnsafeStringWriter(int size) {
        if (size < 0) {
            throw new IllegalArgumentException("Negative buffer size");
        }

        lock = mBuffer = new StringBuilder(size);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code mBuffer.append((char) c)}。
     */
    @Override
    public void write(int c) {
        mBuffer.append((char) c);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code mBuffer.append(cs, 0, cs.length)}。
     */
    @Override
    public void write(char[] cs) throws IOException {
        mBuffer.append(cs, 0, cs.length);
    }

    /**
     * 相关处理委托给 {@code mBuffer.append}。
     */
    @Override
    public void write(char[] cs, int off, int len) throws IOException {
        if ((off < 0) || (off > cs.length) || (len < 0) || ((off + len) > cs.length) || ((off + len) < 0)) {
            throw new IndexOutOfBoundsException();
        }

        if (len > 0) {
            mBuffer.append(cs, off, len);
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code mBuffer.append(str)}。
     */
    @Override
    public void write(String str) {
        mBuffer.append(str);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code mBuffer.append(str, off, off + len)}。
     */
    @Override
    public void write(String str, int off, int len) {
        mBuffer.append(str, off, off + len);
    }

    /**
     * 内部调用 {@code write}。
     */
    @Override
    public Writer append(CharSequence csq) {
        if (csq == null) {
            write("null");
        } else {
            write(csq.toString());
        }
        return this;
    }

    /**
     * 内部调用 {@code write}。
     *
     * @param start 启动
     */
    @Override
    public Writer append(CharSequence csq, int start, int end) {
        CharSequence cs = (csq == null ? "null" : csq);
        write(cs.subSequence(start, end).toString());
        return this;
    }

    /**
     * 相关处理委托给 {@code mBuffer.append}。
     */
    @Override
    public Writer append(char c) {
        mBuffer.append(c);
        return this;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void close() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void flush() {}

    /**
     * 转换为字符串。结果取自 {@code mBuffer.toString()}。
     */
    @Override
    public String toString() {
        return mBuffer.toString();
    }
}
