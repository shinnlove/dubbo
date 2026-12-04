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
import java.nio.channels.ClosedChannelException;
import java.nio.channels.GatheringByteChannel;
import java.nio.channels.ScatteringByteChannel;

/**
 * 远程通信中的 {@code HeapChannelBuffer}。
 * 承接 {@link org.apache.dubbo.remoting.buffer.AbstractChannelBuffer} 的约定。
 */
public class HeapChannelBuffer extends AbstractChannelBuffer {

    /**
     * 数组。保存 {@link #array} 返回的值。
     *
     * The underlying heap byte array that this buffer is wrapping.
     */
    protected final byte[] array;

    /**
     * 沿用本类的构造流程，以 {@code new byte[length], 0, 0} 作为委托参数。
     *
     * Creates a new heap buffer with a newly allocated byte array.
     *
     * @param length the length of the new byte array
     */
    public HeapChannelBuffer(int length) {
        this(new byte[length], 0, 0);
    }

    /**
     * 沿用本类的构造流程，以 {@code array, 0, array.length} 作为委托参数。
     *
     * Creates a new heap buffer with an existing byte array.
     *
     * @param array the byte array to wrap
     */
    public HeapChannelBuffer(byte[] array) {
        this(array, 0, array.length);
    }

    /**
     * 构造时保存数组。
     *
     * Creates a new heap buffer with an existing byte array.
     *
     * @param array       the byte array to wrap
     * @param readerIndex the initial reader index of this buffer
     * @param writerIndex the initial writer index of this buffer
     */
    protected HeapChannelBuffer(byte[] array, int readerIndex, int writerIndex) {
        if (array == null) {
            throw new NullPointerException("array");
        }
        this.array = array;
        setIndex(readerIndex, writerIndex);
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#isDirect
     */
    @Override
    public boolean isDirect() {
        return false;
    }

    /**
     * 返回路径中使用 {@code array.length} 作为结果。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#capacity
     */
    @Override
    public int capacity() {
        return array.length;
    }

    /**
     * 检查当前对象是否包含数组。该实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#hasArray
     */
    @Override
    public boolean hasArray() {
        return true;
    }

    /**
     * 读取数组。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#array
     */
    @Override
    public byte[] array() {
        return array;
    }

    /**
     * 该实现固定返回 {@code 0}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#arrayOffset
     */
    @Override
    public int arrayOffset() {
        return 0;
    }

    /**
     * 读取字节。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getByte
     */
    @Override
    public byte getByte(int index) {
        return array[index];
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
        if (dst instanceof HeapChannelBuffer) {
            getBytes(index, ((HeapChannelBuffer) dst).array, dstIndex, length);
        } else {
            dst.setBytes(dstIndex, array, index, length);
        }
    }

    /**
     * 读取字节数据。具体调用 {@code System.arraycopy(array, index, dst, dstIndex, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,byte[],int,int)
     */
    @Override
    public void getBytes(int index, byte[] dst, int dstIndex, int length) {
        System.arraycopy(array, index, dst, dstIndex, length);
    }

    /**
     * 读取字节数据。
     * 具体调用 {@code dst.put(array, index, Math.min(capacity() - index, dst.remaining()))}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,java.nio.ByteBuffer)
     */
    @Override
    public void getBytes(int index, ByteBuffer dst) {
        dst.put(array, index, Math.min(capacity() - index, dst.remaining()));
    }

    /**
     * 读取字节数据。具体调用 {@code out.write(array, index, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,java.io.OutputStream,int)
     */
    @Override
    public void getBytes(int index, OutputStream out, int length) throws IOException {
        out.write(array, index, length);
    }

    /**
     * 读取字节数据。结果取自 {@code out.write(ByteBuffer.wrap(array, index, length))}。
     *
     * @param index 下标
     * @param length 长度
     * @return 字节数据
     */
    public int getBytes(int index, GatheringByteChannel out, int length) throws IOException {
        return out.write(ByteBuffer.wrap(array, index, length));
    }

    /**
     * 设置字节。
     *
     * @param index 下标
     * @param value 值
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setByte
     */
    @Override
    public void setByte(int index, int value) {
        array[index] = (byte) value;
    }

    /**
     * 设置字节数据。相关处理委托给 {@code src.getBytes}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void setBytes(int index, ChannelBuffer src, int srcIndex, int length) {
        if (src instanceof HeapChannelBuffer) {
            setBytes(index, ((HeapChannelBuffer) src).array, srcIndex, length);
        } else {
            src.getBytes(srcIndex, array, index, length);
        }
    }

    /**
     * 设置字节数据。具体调用 {@code System.arraycopy(src, srcIndex, array, index, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,byte[],int,int)
     */
    @Override
    public void setBytes(int index, byte[] src, int srcIndex, int length) {
        System.arraycopy(src, srcIndex, array, index, length);
    }

    /**
     * 设置字节数据。具体调用 {@code src.get(array, index, src.remaining())}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,java.nio.ByteBuffer)
     */
    @Override
    public void setBytes(int index, ByteBuffer src) {
        src.get(array, index, src.remaining());
    }

    /**
     * 设置字节数据。相关处理委托给 {@code in.read}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,java.io.InputStream,int)
     */
    @Override
    public int setBytes(int index, InputStream in, int length) throws IOException {
        int readBytes = 0;
        do {
            int localReadBytes = in.read(array, index, length);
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

        return readBytes;
    }

    /**
     * 设置字节数据。相关处理委托给 {@code ByteBuffer.wrap}。
     *
     * @param index 下标
     * @param length 长度
     */
    public int setBytes(int index, ScatteringByteChannel in, int length) throws IOException {
        ByteBuffer buf = ByteBuffer.wrap(array, index, length);
        int readBytes = 0;

        do {
            int localReadBytes;
            try {
                localReadBytes = in.read(buf);
            } catch (ClosedChannelException e) {
                localReadBytes = -1;
            }
            if (localReadBytes < 0) {
                if (readBytes == 0) {
                    return -1;
                } else {
                    break;
                }
            } else if (localReadBytes == 0) {
                break;
            }
            readBytes += localReadBytes;
        } while (readBytes < length);

        return readBytes;
    }

    /**
     * {@code index < 0 || length < 0 || index + length > array.length} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#copy(int,int)
     */
    @Override
    public ChannelBuffer copy(int index, int length) {
        if (index < 0 || length < 0 || index + length > array.length) {
            throw new IndexOutOfBoundsException();
        }

        byte[] copiedArray = new byte[length];
        System.arraycopy(array, index, copiedArray, 0, length);
        return new HeapChannelBuffer(copiedArray);
    }

    /**
     * 结果取自 {@code HeapChannelBufferFactory.getInstance()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#factory
     */
    @Override
    public ChannelBufferFactory factory() {
        return HeapChannelBufferFactory.getInstance();
    }

    /**
     * 转换为字节缓冲区。结果取自 {@code ByteBuffer.wrap(array, index, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#toByteBuffer(int,int)
     */
    @Override
    public ByteBuffer toByteBuffer(int index, int length) {
        return ByteBuffer.wrap(array, index, length);
    }
}
