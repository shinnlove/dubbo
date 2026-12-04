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
import java.io.OutputStream;

/**
 * 远程通信中的 {@code ChannelBufferOutputStream}。承接 {@code OutputStream} 的约定。
 * 主要处理入口为 {@code write}。
 */
public class ChannelBufferOutputStream extends OutputStream {

    /** 缓冲区。保存 {@link #buffer} 返回的值。 */
    private final ChannelBuffer buffer;

    /** 启动下标。 */
    private final int startIndex;

    /**
     * 构造时保存缓冲区。
     *
     * @param buffer 缓冲区
     */
    public ChannelBufferOutputStream(ChannelBuffer buffer) {
        if (buffer == null) {
            throw new NullPointerException("buffer");
        }
        this.buffer = buffer;
        startIndex = buffer.writerIndex();
    }

    /**
     * 相关处理委托给 {@code buffer.writerIndex}。
     */
    public int writtenBytes() {
        return buffer.writerIndex() - startIndex;
    }

    /**
     * {@code len == 0} 成立时直接结束处理。相关处理委托给 {@code buffer.writeBytes}。
     */
    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        if (len == 0) {
            return;
        }

        buffer.writeBytes(b, off, len);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.writeBytes(b)}。
     */
    @Override
    public void write(byte[] b) throws IOException {
        buffer.writeBytes(b);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.writeByte((byte) b)}。
     */
    @Override
    public void write(int b) throws IOException {
        buffer.writeByte((byte) b);
    }

    /**
     * 读取缓冲区。
     */
    public ChannelBuffer buffer() {
        return buffer;
    }
}
