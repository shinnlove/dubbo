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
import java.io.Reader;

/**
 * Dubbo 公共组件中的 {@code UnsafeStringReader}。承接 {@code Reader} 的约定。
 * 主要处理入口为 {@code read}。
 *
 * Thread-unsafe StringReader.
 */
public class UnsafeStringReader extends Reader {
    /** 由 {@link #close} 更新的状态。 */
    private String mString;

    /** 由 {@link #reset} 更新的状态。 */
    private int mPosition, mLimit, mMark;

    /**
     * 构造时保存{@code mString}。
     */
    public UnsafeStringReader(String str) {
        mString = str;
        mLimit = str.length();
        mPosition = mMark = 0;
    }

    /**
     * {@code mPosition >= mLimit} 成立时返回 {@code -1}。内部调用 {@link #ensureOpen}。
     */
    @Override
    public int read() throws IOException {
        ensureOpen();
        if (mPosition >= mLimit) {
            return -1;
        }

        return mString.charAt(mPosition++);
    }

    /**
     * {@code len == 0} 成立时返回 {@code 0}。内部调用 {@link #ensureOpen}。
     */
    @Override
    public int read(char[] cs, int off, int len) throws IOException {
        ensureOpen();
        if ((off < 0) || (off > cs.length) || (len < 0) || ((off + len) > cs.length) || ((off + len) < 0)) {
            throw new IndexOutOfBoundsException();
        }

        if (len == 0) {
            return 0;
        }

        if (mPosition >= mLimit) {
            return -1;
        }

        int n = Math.min(mLimit - mPosition, len);
        mString.getChars(mPosition, mPosition + n, cs, off);
        mPosition += n;
        return n;
    }

    /**
     * {@code mPosition >= mLimit} 成立时返回 {@code 0}。内部调用 {@link #ensureOpen}。
     */
    @Override
    public long skip(long ns) throws IOException {
        ensureOpen();
        if (mPosition >= mLimit) {
            return 0;
        }

        long n = Math.min(mLimit - mPosition, ns);
        n = Math.max(-mPosition, n);
        mPosition += n;
        return n;
    }

    /**
     * 内部调用 {@link #ensureOpen}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean ready() throws IOException {
        ensureOpen();
        return true;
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
     * {@code readAheadLimit < 0} 成立时抛出 {@code IllegalArgumentException}。
     * 内部调用 {@link #ensureOpen}。
     */
    @Override
    public void mark(int readAheadLimit) throws IOException {
        if (readAheadLimit < 0) {
            throw new IllegalArgumentException("Read-ahead limit < 0");
        }

        ensureOpen();
        mMark = mPosition;
    }

    /**
     * 将 {@code mMark} 保存到字段 {@code mPosition}。
     */
    @Override
    public void reset() throws IOException {
        ensureOpen();
        mPosition = mMark;
    }

    /**
     * 将 {@code null} 保存到字段 {@code mString}。
     */
    @Override
    public void close() throws IOException {
        mString = null;
    }

    /**
     * {@code mString}为空时抛出 {@code IOException}。
     */
    private void ensureOpen() throws IOException {
        if (mString == null) {
            throw new IOException("Stream closed");
        }
    }
}
