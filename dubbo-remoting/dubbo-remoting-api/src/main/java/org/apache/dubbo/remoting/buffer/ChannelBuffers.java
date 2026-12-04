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
 * 远程通信中的 {@code ChannelBuffers}。可从 {@code dynamicBuffer} 查看具体处理。
 */
public final class ChannelBuffers {

    public static final ChannelBuffer EMPTY_BUFFER = new HeapChannelBuffer(0);

    /** 默认容量的取值为 {@code 256}。 */
    public static final int DEFAULT_CAPACITY = 256;

    private ChannelBuffers() {}

    /**
     * 结果取自 {@code dynamicBuffer(DEFAULT_CAPACITY)}。
     */
    public static ChannelBuffer dynamicBuffer() {
        return dynamicBuffer(DEFAULT_CAPACITY);
    }

    /**
     * 新建并返回 {@code DynamicChannelBuffer}。
     *
     * @param capacity 容量
     */
    public static ChannelBuffer dynamicBuffer(int capacity) {
        return new DynamicChannelBuffer(capacity);
    }

    /**
     * 新建并返回 {@code DynamicChannelBuffer}。
     *
     * @param capacity 容量
     * @param factory 工厂
     */
    public static ChannelBuffer dynamicBuffer(int capacity, ChannelBufferFactory factory) {
        return new DynamicChannelBuffer(capacity, factory);
    }

    /**
     * {@code capacity < 0} 成立时抛出 {@code IllegalArgumentException}。
     *
     * @param capacity 容量
     */
    public static ChannelBuffer buffer(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity can not be negative");
        }
        if (capacity == 0) {
            return EMPTY_BUFFER;
        }
        return new HeapChannelBuffer(capacity);
    }

    /**
     * 数组为空时抛出 {@code NullPointerException}。
     *
     * @param array 数组
     * @param offset 偏移量
     * @param length 长度
     */
    public static ChannelBuffer wrappedBuffer(byte[] array, int offset, int length) {
        if (array == null) {
            throw new NullPointerException("array == null");
        }
        byte[] dest = new byte[length];
        System.arraycopy(array, offset, dest, 0, length);
        return wrappedBuffer(dest);
    }

    /**
     * 数组为空时抛出 {@code NullPointerException}。
     *
     * @param array 数组
     */
    public static ChannelBuffer wrappedBuffer(byte[] array) {
        if (array == null) {
            throw new NullPointerException("array == null");
        }
        if (array.length == 0) {
            return EMPTY_BUFFER;
        }
        return new HeapChannelBuffer(array);
    }

    /**
     * {@code !buffer.hasRemaining()} 成立时返回 {@code EMPTY_BUFFER}。
     * 相关处理委托给 {@code buffer.hasRemaining}。
     *
     * @param buffer 缓冲区
     */
    public static ChannelBuffer wrappedBuffer(ByteBuffer buffer) {
        if (!buffer.hasRemaining()) {
            return EMPTY_BUFFER;
        }
        if (buffer.hasArray()) {
            return wrappedBuffer(buffer.array(), buffer.arrayOffset() + buffer.position(), buffer.remaining());
        } else {
            return new ByteBufferBackedChannelBuffer(buffer);
        }
    }

    /**
     * {@code capacity == 0} 成立时返回 {@code EMPTY_BUFFER}。执行期间清空 {@code buffer}。
     *
     * @param capacity 容量
     */
    public static ChannelBuffer directBuffer(int capacity) {
        if (capacity == 0) {
            return EMPTY_BUFFER;
        }

        ChannelBuffer buffer = new ByteBufferBackedChannelBuffer(ByteBuffer.allocateDirect(capacity));
        buffer.clear();
        return buffer;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     * {@code aLen != bufferB.readableBytes()} 成立时返回 {@code false}。
     *
     * @return 条件是否成立
     */
    public static boolean equals(ChannelBuffer bufferA, ChannelBuffer bufferB) {
        final int aLen = bufferA.readableBytes();
        if (aLen != bufferB.readableBytes()) {
            return false;
        }

        final int byteCount = aLen & 7;

        int aIndex = bufferA.readerIndex();
        int bIndex = bufferB.readerIndex();

        for (int i = byteCount; i > 0; i--) {
            if (bufferA.getByte(aIndex) != bufferB.getByte(bIndex)) {
                return false;
            }
            aIndex++;
            bIndex++;
        }

        return true;
    }

    // prefix
    /**
     * {@code aLen < count || bLen < count} 成立时返回 {@code false}。
     * 相关处理委托给 {@code bufferA.readableBytes}。
     *
     * @param count 数量
     * @return 条件是否成立
     */
    public static boolean prefixEquals(ChannelBuffer bufferA, ChannelBuffer bufferB, int count) {
        final int aLen = bufferA.readableBytes();
        final int bLen = bufferB.readableBytes();
        if (aLen < count || bLen < count) {
            return false;
        }

        int aIndex = bufferA.readerIndex();
        int bIndex = bufferB.readerIndex();

        for (int i = count; i > 0; i--) {
            if (bufferA.getByte(aIndex) != bufferB.getByte(bIndex)) {
                return false;
            }
            aIndex++;
            bIndex++;
        }

        return true;
    }

    /**
     * 检查当前对象是否包含代码。相关处理委托给 {@code buffer.readableBytes}。
     *
     * @param buffer 缓冲区
     */
    public static int hasCode(ChannelBuffer buffer) {
        final int aLen = buffer.readableBytes();
        final int byteCount = aLen & 7;

        int hashCode = 1;
        int arrayIndex = buffer.readerIndex();

        for (int i = byteCount; i > 0; i--) {
            hashCode = 31 * hashCode + buffer.getByte(arrayIndex++);
        }

        if (hashCode == 0) {
            hashCode = 1;
        }

        return hashCode;
    }

    /**
     * 相关处理委托给 {@code bufferA.readableBytes}。
     */
    public static int compare(ChannelBuffer bufferA, ChannelBuffer bufferB) {
        final int aLen = bufferA.readableBytes();
        final int bLen = bufferB.readableBytes();
        final int minLength = Math.min(aLen, bLen);

        int aIndex = bufferA.readerIndex();
        int bIndex = bufferB.readerIndex();

        for (int i = minLength; i > 0; i--) {
            byte va = bufferA.getByte(aIndex);
            byte vb = bufferB.getByte(bIndex);
            if (va > vb) {
                return 1;
            } else if (va < vb) {
                return -1;
            }
            aIndex++;
            bIndex++;
        }

        return aLen - bLen;
    }
}
