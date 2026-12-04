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

import java.nio.ByteBuffer;

/**
 * 远程通信中的工厂。
 * 承接 {@link org.apache.dubbo.remoting.buffer.ChannelBufferFactory} 的约定。
 */
public class HeapChannelBufferFactory implements ChannelBufferFactory {

    private static final HeapChannelBufferFactory INSTANCE = new HeapChannelBufferFactory();

    /**
     * 初始化 {@code HeapChannelBufferFactory}。
     */
    public HeapChannelBufferFactory() {
        super();
    }

    /**
     * 读取实例。
     *
     * @return 实例
     */
    public static ChannelBufferFactory getInstance() {
        return INSTANCE;
    }

    /**
     * 读取缓冲区。结果取自 {@code ChannelBuffers.buffer(capacity)}。
     *
     * @param capacity 容量
     * @see org.apache.dubbo.remoting.buffer.ChannelBufferFactory#getBuffer(int)
     */
    @Override
    public ChannelBuffer getBuffer(int capacity) {
        return ChannelBuffers.buffer(capacity);
    }

    /**
     * 读取缓冲区。结果取自 {@code ChannelBuffers.wrappedBuffer(array, offset, length)}。
     *
     * @param array 数组
     * @param offset 偏移量
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBufferFactory#getBuffer(byte[],int,int)
     */
    @Override
    public ChannelBuffer getBuffer(byte[] array, int offset, int length) {
        return ChannelBuffers.wrappedBuffer(array, offset, length);
    }

    /**
     * 读取缓冲区。
     * {@code nioBuffer.hasArray()} 成立时返回 {@code ChannelBuffers.wrappedBuffer(nioBuffer)}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBufferFactory#getBuffer(java.nio.ByteBuffer)
     */
    @Override
    public ChannelBuffer getBuffer(ByteBuffer nioBuffer) {
        if (nioBuffer.hasArray()) {
            return ChannelBuffers.wrappedBuffer(nioBuffer);
        }

        ChannelBuffer buf = getBuffer(nioBuffer.remaining());
        int pos = nioBuffer.position();
        buf.writeBytes(nioBuffer);
        nioBuffer.position(pos);
        return buf;
    }
}
