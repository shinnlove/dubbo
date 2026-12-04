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
 * 远程通信中的 {@code ByteBufferBackedChannelBuffer}。
 * 承接 {@link org.apache.dubbo.remoting.buffer.AbstractChannelBuffer} 的约定。
 */
public class ByteBufferBackedChannelBuffer extends AbstractChannelBuffer {

    /** 缓冲区。 */
    private final ByteBuffer buffer;

    /** 容量。保存 {@link #capacity} 返回的值。 */
    private final int capacity;

    /**
     * 使用缓冲区 创建 {@code ByteBufferBackedChannelBuffer}。
     *
     * @param buffer 缓冲区
     */
    public ByteBufferBackedChannelBuffer(ByteBuffer buffer) {
        if (buffer == null) {
            throw new NullPointerException("buffer");
        }

        this.buffer = buffer.slice();
        capacity = buffer.remaining();
        writerIndex(capacity);
    }

    /**
     * 使用缓冲区 创建 {@code ByteBufferBackedChannelBuffer}。
     *
     * @param buffer 缓冲区
     */
    public ByteBufferBackedChannelBuffer(ByteBufferBackedChannelBuffer buffer) {
        this.buffer = buffer.buffer;
        capacity = buffer.capacity;
        setIndex(buffer.readerIndex(), buffer.writerIndex());
    }

    /**
     * {@code buffer.isDirect()} 成立时返回 {@code DirectChannelBufferFactory.getInstance()}。
     * 相关处理委托给 {@code buffer.isDirect}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#factory
     */
    @Override
    public ChannelBufferFactory factory() {
        if (buffer.isDirect()) {
            return DirectChannelBufferFactory.getInstance();
        } else {
            return HeapChannelBufferFactory.getInstance();
        }
    }

    /**
     * 读取容量。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#capacity
     */
    @Override
    public int capacity() {
        return capacity;
    }

    /**
     * 通过 {@code dst} 记录键值映射。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#copy(int,int)
     */
    @Override
    public ChannelBuffer copy(int index, int length) {
        ByteBuffer src;
        try {
            src = (ByteBuffer) buffer.duplicate().position(index).limit(index + length);
        } catch (IllegalArgumentException e) {
            throw new IndexOutOfBoundsException();
        }

        ByteBuffer dst = buffer.isDirect() ? ByteBuffer.allocateDirect(length) : ByteBuffer.allocate(length);
        dst.put(src);
        dst.clear();
        return new ByteBufferBackedChannelBuffer(dst);
    }

    /**
     * 读取字节。结果取自 {@code buffer.get(index)}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getByte
     */
    @Override
    public byte getByte(int index) {
        return buffer.get(index);
    }

    /**
     * 读取字节数据。相关处理委托给 {@code buffer.duplicate}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,byte[],int,int)
     */
    @Override
    public void getBytes(int index, byte[] dst, int dstIndex, int length) {
        ByteBuffer data = buffer.duplicate();
        try {
            data.limit(index + length).position(index);
        } catch (IllegalArgumentException e) {
            throw new IndexOutOfBoundsException();
        }
        data.get(dst, dstIndex, length);
    }

    /**
     * 读取字节数据。内部调用 {@link #capacity}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,java.nio.ByteBuffer)
     */
    @Override
    public void getBytes(int index, ByteBuffer dst) {
        ByteBuffer data = buffer.duplicate();
        int bytesToCopy = Math.min(capacity() - index, dst.remaining());
        try {
            data.limit(index + bytesToCopy).position(index);
        } catch (IllegalArgumentException e) {
            throw new IndexOutOfBoundsException();
        }
        dst.put(data);
    }

    /**
     * 读取字节数据。相关处理委托给 {@code dst.setBytes}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void getBytes(int index, ChannelBuffer dst, int dstIndex, int length) {
        if (dst instanceof ByteBufferBackedChannelBuffer) {
            ByteBufferBackedChannelBuffer bbdst = (ByteBufferBackedChannelBuffer) dst;
            ByteBuffer data = bbdst.buffer.duplicate();

            data.limit(dstIndex + length).position(dstIndex);
            getBytes(index, data);
        } else if (buffer.hasArray()) {
            dst.setBytes(dstIndex, buffer.array(), index + buffer.arrayOffset(), length);
        } else {
            dst.setBytes(dstIndex, this, index, length);
        }
    }

    /**
     * 读取字节数据。{@code length == 0} 成立时直接结束处理。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,java.io.OutputStream,int)
     */
    @Override
    public void getBytes(int index, OutputStream out, int length) throws IOException {
        if (length == 0) {
            return;
        }

        if (buffer.hasArray()) {
            out.write(buffer.array(), index + buffer.arrayOffset(), length);
        } else {
            byte[] tmp = new byte[length];
            ((ByteBuffer) buffer.duplicate().position(index)).get(tmp);
            out.write(tmp);
        }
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
     * 设置字节。具体调用 {@code buffer.put(index, (byte) value)}。
     *
     * @param index 下标
     * @param value 值
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setByte
     */
    @Override
    public void setByte(int index, int value) {
        buffer.put(index, (byte) value);
    }

    /**
     * 设置字节数据。通过 {@code data} 记录键值映射。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,byte[],int,int)
     */
    @Override
    public void setBytes(int index, byte[] src, int srcIndex, int length) {
        ByteBuffer data = buffer.duplicate();
        data.limit(index + length).position(index);
        data.put(src, srcIndex, length);
    }

    /**
     * 设置字节数据。通过 {@code data} 记录键值映射。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,java.nio.ByteBuffer)
     */
    @Override
    public void setBytes(int index, ByteBuffer src) {
        ByteBuffer data = buffer.duplicate();
        data.limit(index + src.remaining()).position(index);
        data.put(src);
    }

    /**
     * 设置字节数据。相关处理委托给 {@code bbsrc.buffer.duplicate}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void setBytes(int index, ChannelBuffer src, int srcIndex, int length) {
        if (src instanceof ByteBufferBackedChannelBuffer) {
            ByteBufferBackedChannelBuffer bbsrc = (ByteBufferBackedChannelBuffer) src;
            ByteBuffer data = bbsrc.buffer.duplicate();

            data.limit(srcIndex + length).position(srcIndex);
            setBytes(index, data);
        } else if (buffer.hasArray()) {
            src.getBytes(srcIndex, buffer.array(), index + buffer.arrayOffset(), length);
        } else {
            src.getBytes(srcIndex, this, index, length);
        }
    }

    /**
     * 转换为字节缓冲区。
     * {@code index == 0 && length == capacity()} 成立时返回 {@code buffer.duplicate()}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#toByteBuffer(int,int)
     */
    @Override
    public ByteBuffer toByteBuffer(int index, int length) {
        if (index == 0 && length == capacity()) {
            return buffer.duplicate();
        } else {
            return ((ByteBuffer) buffer.duplicate().position(index).limit(index + length)).slice();
        }
    }

    /**
     * 设置字节数据。相关处理委托给 {@code buffer.hasArray}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,java.io.InputStream,int)
     */
    @Override
    public int setBytes(int index, InputStream in, int length) throws IOException {
        int readBytes = 0;

        if (buffer.hasArray()) {
            index += buffer.arrayOffset();
            do {
                int localReadBytes = in.read(buffer.array(), index, length);
                if (localReadBytes < 0) {
                    if (readBytes == 0) {
                        return -1;
                    } else {
                        break;
                    }
                }
                readBytes += localReadBytes;
                index += localReadBytes;
                length -= localReadBytes;
            } while (length > 0);
        } else {
            byte[] tmp = new byte[length];
            int i = 0;
            do {
                int localReadBytes = in.read(tmp, i, tmp.length - i);
                if (localReadBytes < 0) {
                    if (readBytes == 0) {
                        return -1;
                    } else {
                        break;
                    }
                }
                readBytes += localReadBytes;
                i += readBytes;
            } while (i < tmp.length);
            ((ByteBuffer) buffer.duplicate().position(index)).put(tmp);
        }

        return readBytes;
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
}
