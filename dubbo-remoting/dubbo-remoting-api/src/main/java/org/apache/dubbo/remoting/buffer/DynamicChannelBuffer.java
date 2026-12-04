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
import java.io.OutputStream;
import java.nio.ByteBuffer;

/**
 * 远程通信中的 {@code DynamicChannelBuffer}。
 * 承接 {@link org.apache.dubbo.remoting.buffer.AbstractChannelBuffer} 的约定。
 * 主要处理入口为 {@code writeByte}。
 */
public class DynamicChannelBuffer extends AbstractChannelBuffer {

    /** 工厂。保存 {@link #factory} 返回的值。 */
    private final ChannelBufferFactory factory;

    /** 缓冲区。由 {@link #ensureWritableBytes} 更新的状态。 */
    private ChannelBuffer buffer;

    /**
     * 沿用本类的构造流程，以 {@code estimatedLength, HeapChannelBufferFactory.getInstance()} 作为委托参数。
     */
    public DynamicChannelBuffer(int estimatedLength) {
        this(estimatedLength, HeapChannelBufferFactory.getInstance());
    }

    /**
     * 构造时保存工厂。
     *
     * @param factory 工厂
     */
    public DynamicChannelBuffer(int estimatedLength, ChannelBufferFactory factory) {
        if (estimatedLength < 0) {
            throw new IllegalArgumentException("estimatedLength: " + estimatedLength);
        }
        if (factory == null) {
            throw new NullPointerException("factory");
        }
        this.factory = factory;
        this.buffer = factory.getBuffer(estimatedLength);
    }

    /**
     * {@code minWritableBytes <= writableBytes()} 成立时直接结束处理。
     * 内部调用 {@link #capacity}。
     *
     * @see org.apache.dubbo.remoting.buffer.AbstractChannelBuffer#ensureWritableBytes
     */
    @Override
    public void ensureWritableBytes(int minWritableBytes) {
        if (minWritableBytes <= writableBytes()) {
            return;
        }

        int newCapacity = capacity() == 0 ? 1 : capacity();
        int minNewCapacity = writerIndex() + minWritableBytes;
        while (newCapacity < minNewCapacity) {
            newCapacity <<= 1;
        }

        ChannelBuffer newBuffer = factory().getBuffer(newCapacity);
        newBuffer.writeBytes(buffer, 0, writerIndex());
        buffer = newBuffer;
    }

    /**
     * 结果取自 {@code buffer.capacity()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#capacity
     */
    @Override
    public int capacity() {
        return buffer.capacity();
    }

    /**
     * 内部调用 {@link #factory}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#copy(int,int)
     */
    @Override
    public ChannelBuffer copy(int index, int length) {
        DynamicChannelBuffer copiedBuffer = new DynamicChannelBuffer(Math.max(length, 64), factory());
        copiedBuffer.buffer = buffer.copy(index, length);
        copiedBuffer.setIndex(0, length);
        return copiedBuffer;
    }

    /**
     * 读取工厂。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#factory
     */
    @Override
    public ChannelBufferFactory factory() {
        return factory;
    }

    /**
     * 读取字节。结果取自 {@code buffer.getByte(index)}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getByte
     */
    @Override
    public byte getByte(int index) {
        return buffer.getByte(index);
    }

    /**
     * 读取字节数据。具体调用 {@code buffer.getBytes(index, dst, dstIndex, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,byte[],int,int)
     */
    @Override
    public void getBytes(int index, byte[] dst, int dstIndex, int length) {
        buffer.getBytes(index, dst, dstIndex, length);
    }

    /**
     * 读取字节数据。具体调用 {@code buffer.getBytes(index, dst)}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,java.nio.ByteBuffer)
     */
    @Override
    public void getBytes(int index, ByteBuffer dst) {
        buffer.getBytes(index, dst);
    }

    /**
     * 读取字节数据。具体调用 {@code buffer.getBytes(index, dst, dstIndex, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void getBytes(int index, ChannelBuffer dst, int dstIndex, int length) {
        buffer.getBytes(index, dst, dstIndex, length);
    }

    /**
     * 读取字节数据。具体调用 {@code buffer.getBytes(index, dst, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,java.io.OutputStream,int)
     */
    @Override
    public void getBytes(int index, OutputStream dst, int length) throws IOException {
        buffer.getBytes(index, dst, length);
    }

    /**
     * 检查当前状态。判定条件为 {@code buffer.isDirect()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#isDirect
     */
    @Override
    public boolean isDirect() {
        return buffer.isDirect();
    }

    /**
     * 设置字节。具体调用 {@code buffer.setByte(index, value)}。
     *
     * @param index 下标
     * @param value 值
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setByte
     */
    @Override
    public void setByte(int index, int value) {
        buffer.setByte(index, value);
    }

    /**
     * 设置字节数据。具体调用 {@code buffer.setBytes(index, src, srcIndex, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,byte[],int,int)
     */
    @Override
    public void setBytes(int index, byte[] src, int srcIndex, int length) {
        buffer.setBytes(index, src, srcIndex, length);
    }

    /**
     * 设置字节数据。具体调用 {@code buffer.setBytes(index, src)}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,java.nio.ByteBuffer)
     */
    @Override
    public void setBytes(int index, ByteBuffer src) {
        buffer.setBytes(index, src);
    }

    /**
     * 设置字节数据。具体调用 {@code buffer.setBytes(index, src, srcIndex, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void setBytes(int index, ChannelBuffer src, int srcIndex, int length) {
        buffer.setBytes(index, src, srcIndex, length);
    }

    /**
     * 设置字节数据。结果取自 {@code buffer.setBytes(index, src, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,java.io.InputStream,int)
     */
    @Override
    public int setBytes(int index, InputStream src, int length) throws IOException {
        return buffer.setBytes(index, src, length);
    }

    /**
     * 转换为字节缓冲区。结果取自 {@code buffer.toByteBuffer(index, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#toByteBuffer(int,int)
     */
    @Override
    public ByteBuffer toByteBuffer(int index, int length) {
        return buffer.toByteBuffer(index, length);
    }

    /**
     * 写入字节。内部调用 {@link #ensureWritableBytes}。
     *
     * @param value 值
     * @see org.apache.dubbo.remoting.buffer.AbstractChannelBuffer#writeByte
     */
    @Override
    public void writeByte(int value) {
        ensureWritableBytes(1);
        super.writeByte(value);
    }

    /**
     * 写入字节数据。内部调用 {@link #ensureWritableBytes}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.AbstractChannelBuffer#writeBytes(byte[],int,int)
     */
    @Override
    public void writeBytes(byte[] src, int srcIndex, int length) {
        ensureWritableBytes(length);
        super.writeBytes(src, srcIndex, length);
    }

    /**
     * 写入字节数据。内部调用 {@link #ensureWritableBytes}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.AbstractChannelBuffer#writeBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void writeBytes(ChannelBuffer src, int srcIndex, int length) {
        ensureWritableBytes(length);
        super.writeBytes(src, srcIndex, length);
    }

    /**
     * 写入字节数据。内部调用 {@link #ensureWritableBytes}。
     *
     * @see org.apache.dubbo.remoting.buffer.AbstractChannelBuffer#writeBytes(java.nio.ByteBuffer)
     */
    @Override
    public void writeBytes(ByteBuffer src) {
        ensureWritableBytes(src.remaining());
        super.writeBytes(src);
    }

    /**
     * 写入字节数据。内部调用 {@link #ensureWritableBytes}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.AbstractChannelBuffer#writeBytes(java.io.InputStream,int)
     */
    @Override
    public int writeBytes(InputStream in, int length) throws IOException {
        ensureWritableBytes(length);
        return super.writeBytes(in, length);
    }

    /**
     * 结果取自 {@code buffer.array()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#array
     */
    @Override
    public byte[] array() {
        return buffer.array();
    }

    /**
     * 检查当前对象是否包含数组。判定条件为 {@code buffer.hasArray()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#hasArray
     */
    @Override
    public boolean hasArray() {
        return buffer.hasArray();
    }

    /**
     * 结果取自 {@code buffer.arrayOffset()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#arrayOffset
     */
    @Override
    public int arrayOffset() {
        return buffer.arrayOffset();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.release()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#release
     */
    @Override
    public void release() {
        buffer.release();
    }
}
