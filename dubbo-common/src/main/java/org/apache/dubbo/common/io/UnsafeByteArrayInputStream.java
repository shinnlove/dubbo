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
import java.io.InputStream;

/**
 * Dubbo 公共组件中的 {@code UnsafeByteArrayInputStream}。
 * 承接 {@code InputStream} 的约定。主要处理入口为 {@code read}。
 *
 * UnsafeByteArrayInputStream.
 */
public class UnsafeByteArrayInputStream extends InputStream {
    protected byte[] mData;

    /** 由 {@link #reset} 更新，{@code position} 读取。 */
    protected int mPosition, mLimit, mMark = 0;

    /**
     * 沿用本类的构造流程，以 {@code buf, 0, buf.length} 作为委托参数。
     *
     * @param buf 缓冲区
     */
    public UnsafeByteArrayInputStream(byte[] buf) {
        this(buf, 0, buf.length);
    }

    /**
     * 沿用本类的构造流程，以 {@code buf, offset, buf.length - offset} 作为委托参数。
     *
     * @param buf 缓冲区
     * @param offset 偏移量
     */
    public UnsafeByteArrayInputStream(byte[] buf, int offset) {
        this(buf, offset, buf.length - offset);
    }

    /**
     * 构造时保存{@code mData}。
     *
     * @param buf 缓冲区
     * @param offset 偏移量
     * @param length 长度
     */
    public UnsafeByteArrayInputStream(byte[] buf, int offset, int length) {
        mData = buf;
        mPosition = mMark = offset;
        mLimit = Math.min(offset + length, buf.length);
    }

    /**
     * 返回路径中使用 {@code (mPosition < mLimit) ? (mData[mPosition++] & 0xff) : -1} 作为结果。
     */
    @Override
    public int read() {
        return (mPosition < mLimit) ? (mData[mPosition++] & 0xff) : -1;
    }

    /**
     * {@code b}为空时抛出 {@code NullPointerException}。
     */
    @Override
    public int read(byte[] b, int off, int len) {
        if (b == null) {
            throw new NullPointerException();
        }
        if (off < 0 || len < 0 || len > b.length - off) {
            throw new IndexOutOfBoundsException();
        }
        if (len == 0) {
            return 0;
        }
        if (mPosition >= mLimit) {
            return -1;
        }
        if (mPosition + len > mLimit) {
            len = mLimit - mPosition;
        }
        System.arraycopy(mData, mPosition, b, off, len);
        mPosition += len;
        return len;
    }

    /**
     * {@code len <= 0} 成立时返回 {@code 0}。
     */
    @Override
    public long skip(long len) {
        if (mPosition + len > mLimit) {
            len = mLimit - mPosition;
        }
        if (len <= 0) {
            return 0;
        }
        mPosition += len;
        return len;
    }

    /**
     * 返回路径中使用 {@code mLimit - mPosition} 作为结果。
     */
    @Override
    public int available() {
        return mLimit - mPosition;
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean markSupported() {
        return true;
    }

    /**
     * 将 {@code mPosition} 保存到字段 {@code mMark}。
     */
    @Override
    public void mark(int readAheadLimit) {
        mMark = mPosition;
    }

    /**
     * 将 {@code mMark} 保存到字段 {@code mPosition}。
     */
    @Override
    public void reset() {
        mPosition = mMark;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void close() throws IOException {}

    /**
     * 返回字段 {@code mPosition}。
     */
    public int position() {
        return mPosition;
    }

    /**
     * 将 {@code newPosition} 保存到字段 {@code mPosition}。
     */
    public void position(int newPosition) {
        mPosition = newPosition;
    }

    /**
     * 返回路径中使用 {@code mData == null ? 0 : mData.length} 作为结果。
     */
    public int size() {
        return mData == null ? 0 : mData.length;
    }
}
