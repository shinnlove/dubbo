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
package org.apache.dubbo.remoting.buffer;

import java.io.IOException;
import java.io.InputStream;

/**
 * 远程通信中的 {@code ChannelBufferInputStream}。承接 {@code InputStream} 的约定。
 * 主要处理入口为 {@code readBytes}。
 */
public class ChannelBufferInputStream extends InputStream {

    /** 缓冲区。 */
    private final ChannelBuffer buffer;

    /** 启动下标。 */
    private final int startIndex;

    private final int endIndex;

    /**
     * 沿用本类的构造流程，以 {@code buffer, buffer.readableBytes()} 作为委托参数。
     *
     * @param buffer 缓冲区
     */
    public ChannelBufferInputStream(ChannelBuffer buffer) {
        this(buffer, buffer.readableBytes());
    }

    /**
     * 构造时保存缓冲区。
     *
     * @param buffer 缓冲区
     * @param length 长度
     */
    public ChannelBufferInputStream(ChannelBuffer buffer, int length) {
        if (buffer == null) {
            throw new NullPointerException("buffer");
        }
        if (length < 0) {
            throw new IllegalArgumentException("length: " + length);
        }
        if (length > buffer.readableBytes()) {
            throw new IndexOutOfBoundsException();
        }

        this.buffer = buffer;
        startIndex = buffer.readerIndex();
        endIndex = startIndex + length;
        buffer.markReaderIndex();
    }

    /**
     * 读取字节数据。相关处理委托给 {@code buffer.readerIndex}。
     */
    public int readBytes() {
        return buffer.readerIndex() - startIndex;
    }

    /**
     * 相关处理委托给 {@code buffer.readerIndex}。
     */
    @Override
    public int available() throws IOException {
        return endIndex - buffer.readerIndex();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.markReaderIndex()}。
     *
     * @param readLimit 读上限
     */
    @Override
    public synchronized void mark(int readLimit) {
        buffer.markReaderIndex();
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
     * {@code !buffer.readable()} 成立时返回 {@code -1}。
     * 相关处理委托给 {@code buffer.readable}。
     */
    @Override
    public int read() throws IOException {
        if (!buffer.readable()) {
            return -1;
        }
        return buffer.readByte() & 0xff;
    }

    /**
     * {@code available == 0} 成立时返回 {@code -1}。内部调用 {@link #available}。
     */
    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        int available = available();
        if (available == 0) {
            return -1;
        }

        len = Math.min(available, len);
        buffer.readBytes(b, off, len);
        return len;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.resetReaderIndex()}。
     */
    @Override
    public synchronized void reset() throws IOException {
        buffer.resetReaderIndex();
    }

    /**
     * {@code n > Integer.MAX_VALUE} 成立时返回 {@code skipBytes(Integer.MAX_VALUE)}。
     * 内部调用 {@link #skipBytes}。
     */
    @Override
    public long skip(long n) throws IOException {
        if (n > Integer.MAX_VALUE) {
            return skipBytes(Integer.MAX_VALUE);
        } else {
            return skipBytes((int) n);
        }
    }

    /**
     * 内部调用 {@link #available}。
     */
    private int skipBytes(int n) throws IOException {
        int nBytes = Math.min(available(), n);
        buffer.skipBytes(nBytes);
        return nBytes;
    }
}
