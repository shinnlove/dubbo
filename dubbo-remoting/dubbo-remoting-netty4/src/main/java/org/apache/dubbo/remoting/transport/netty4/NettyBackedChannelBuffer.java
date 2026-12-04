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
package org.apache.dubbo.remoting.transport.netty4;

import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.remoting.buffer.ChannelBuffer;
import org.apache.dubbo.remoting.buffer.ChannelBufferFactory;
import org.apache.dubbo.remoting.buffer.ChannelBuffers;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;

import io.netty.buffer.ByteBuf;
import io.netty.util.ReferenceCountUtil;

/**
 * Netty 4 传输中的 {@code NettyBackedChannelBuffer}。
 * 承接 {@link org.apache.dubbo.remoting.buffer.ChannelBuffer} 的约定。
 * 主要处理入口为 {@code readable}。
 */
public class NettyBackedChannelBuffer implements ChannelBuffer {

    /** 缓冲区。 */
    private final ByteBuf buffer;

    /**
     * 构造时保存缓冲区。
     *
     * @param buffer 缓冲区
     */
    public NettyBackedChannelBuffer(ByteBuf buffer) {
        Assert.notNull(buffer, "buffer == null");
        this.buffer = buffer;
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
     * 新建并返回 {@code NettyBackedChannelBuffer}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#copy(int,int)
     */
    @Override
    public ChannelBuffer copy(int index, int length) {
        return new NettyBackedChannelBuffer(buffer.copy(index, length));
    }

    // has nothing use
    /**
     * 此实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#factory
     */
    @Override
    public ChannelBufferFactory factory() {
        return null;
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
     * 读取字节数据。相关处理委托给 {@code dst.setBytes}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void getBytes(int index, ChannelBuffer dst, int dstIndex, int length) {
        // use Netty ByteBuf
        if (dst instanceof NettyBackedChannelBuffer) {
            NettyBackedChannelBuffer nettyDst = (NettyBackedChannelBuffer) dst;
            buffer.getBytes(index, nettyDst.buffer, dstIndex, length);
        } else {
            byte[] data = new byte[length];
            buffer.getBytes(index, data, 0, length);
            dst.setBytes(dstIndex, data, 0, length);
        }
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
     * 设置字节数据。
     * {@code length > src.readableBytes()} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void setBytes(int index, ChannelBuffer src, int srcIndex, int length) {
        if (length > src.readableBytes()) {
            throw new IndexOutOfBoundsException();
        }
        // use Netty ByteBuf
        if (src instanceof NettyBackedChannelBuffer) {
            NettyBackedChannelBuffer nettySrc = (NettyBackedChannelBuffer) src;
            buffer.setBytes(index, nettySrc.buffer, srcIndex, length);
        } else {
            byte[] data = new byte[length];
            src.getBytes(srcIndex, data, 0, length);
            setBytes(index, data, 0, length);
        }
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
     * 转换为字节缓冲区。结果取自 {@code buffer.nioBuffer(index, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#toByteBuffer(int,int)
     */
    @Override
    public ByteBuffer toByteBuffer(int index, int length) {
        return buffer.nioBuffer(index, length);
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

    // AbstractChannelBuffer

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.clear()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#clear
     */
    @Override
    public void clear() {
        buffer.clear();
    }

    /**
     * 新建并返回 {@code NettyBackedChannelBuffer}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#copy()
     */
    @Override
    public ChannelBuffer copy() {
        return new NettyBackedChannelBuffer(buffer.copy());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.discardReadBytes()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#discardReadBytes
     */
    @Override
    public void discardReadBytes() {
        buffer.discardReadBytes();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.ensureWritable(writableBytes)}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#ensureWritableBytes
     */
    @Override
    public void ensureWritableBytes(int writableBytes) {
        buffer.ensureWritable(writableBytes);
    }

    /**
     * 读取字节数据。具体调用 {@code buffer.getBytes(index, dst)}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,byte[])
     */
    @Override
    public void getBytes(int index, byte[] dst) {
        buffer.getBytes(index, dst);
    }

    /**
     * 读取字节数据。具体调用 {@code getBytes(index, dst, dst.writableBytes())}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer)
     */
    @Override
    public void getBytes(int index, ChannelBuffer dst) {
        // careful
        getBytes(index, dst, dst.writableBytes());
    }

    /**
     * 读取字节数据。
     * {@code length > dst.writableBytes()} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer,int)
     */
    @Override
    public void getBytes(int index, ChannelBuffer dst, int length) {
        // careful
        if (length > dst.writableBytes()) {
            throw new IndexOutOfBoundsException();
        }
        getBytes(index, dst, dst.writerIndex(), length);
        dst.writerIndex(dst.writerIndex() + length);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.markReaderIndex()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#markReaderIndex
     */
    @Override
    public void markReaderIndex() {
        buffer.markReaderIndex();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.markWriterIndex()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#markWriterIndex
     */
    @Override
    public void markWriterIndex() {
        buffer.markWriterIndex();
    }

    /**
     * 检查当前状态。判定条件为 {@code buffer.isReadable()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readable
     */
    @Override
    public boolean readable() {
        return buffer.isReadable();
    }

    /**
     * 结果取自 {@code buffer.readableBytes()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readableBytes
     */
    @Override
    public int readableBytes() {
        return buffer.readableBytes();
    }

    /**
     * 读取字节。结果取自 {@code buffer.readByte()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readByte
     */
    @Override
    public byte readByte() {
        return buffer.readByte();
    }

    /**
     * 读取字节数据。具体调用 {@code buffer.readBytes(dst)}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(byte[])
     */
    @Override
    public void readBytes(byte[] dst) {
        buffer.readBytes(dst);
    }

    /**
     * 读取字节数据。具体调用 {@code buffer.readBytes(dst, dstIndex, length)}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(byte[],int,int)
     */
    @Override
    public void readBytes(byte[] dst, int dstIndex, int length) {
        buffer.readBytes(dst, dstIndex, length);
    }

    /**
     * 读取字节数据。具体调用 {@code buffer.readBytes(dst)}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(java.nio.ByteBuffer)
     */
    @Override
    public void readBytes(ByteBuffer dst) {
        buffer.readBytes(dst);
    }

    /**
     * 读取字节数据。具体调用 {@code readBytes(dst, dst.writableBytes())}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer)
     */
    @Override
    public void readBytes(ChannelBuffer dst) {
        // careful
        readBytes(dst, dst.writableBytes());
    }

    /**
     * 读取字节数据。
     * {@code length > dst.writableBytes()} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer,int)
     */
    @Override
    public void readBytes(ChannelBuffer dst, int length) {
        // careful
        if (length > dst.writableBytes()) {
            throw new IndexOutOfBoundsException();
        }
        readBytes(dst, dst.writerIndex(), length);
        dst.writerIndex(dst.writerIndex() + length);
    }

    /**
     * 读取字节数据。
     * {@code readableBytes() < length} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void readBytes(ChannelBuffer dst, int dstIndex, int length) {
        if (readableBytes() < length) {
            throw new IndexOutOfBoundsException();
        }
        // use Netty ByteBuf
        if (dst instanceof NettyBackedChannelBuffer) {
            NettyBackedChannelBuffer nettyDst = (NettyBackedChannelBuffer) dst;
            buffer.readBytes(nettyDst.buffer, dstIndex, length);
        } else {
            byte[] data = new byte[length];
            buffer.readBytes(data, 0, length);
            dst.setBytes(dstIndex, data, 0, length);
        }
    }

    /**
     * 新建并返回 {@code NettyBackedChannelBuffer}。读取字节数据。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(int)
     */
    @Override
    public ChannelBuffer readBytes(int length) {
        return new NettyBackedChannelBuffer(buffer.readBytes(length));
    }

    /**
     * 重置读取器下标。具体调用 {@code buffer.resetReaderIndex()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#resetReaderIndex
     */
    @Override
    public void resetReaderIndex() {
        buffer.resetReaderIndex();
    }

    /**
     * 重置写入器下标。具体调用 {@code buffer.resetWriterIndex()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#resetWriterIndex
     */
    @Override
    public void resetWriterIndex() {
        buffer.resetWriterIndex();
    }

    /**
     * 结果取自 {@code buffer.readerIndex()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readerIndex()
     */
    @Override
    public int readerIndex() {
        return buffer.readerIndex();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.readerIndex(readerIndex)}。
     *
     * @param readerIndex 读取器下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readerIndex(int)
     */
    @Override
    public void readerIndex(int readerIndex) {
        buffer.readerIndex(readerIndex);
    }

    /**
     * 读取字节数据。具体调用 {@code buffer.readBytes(dst, length)}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(java.io.OutputStream,int)
     */
    @Override
    public void readBytes(OutputStream dst, int length) throws IOException {
        buffer.readBytes(dst, length);
    }

    /**
     * 设置字节数据。具体调用 {@code buffer.setBytes(index, src)}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,byte[])
     */
    @Override
    public void setBytes(int index, byte[] src) {
        buffer.setBytes(index, src);
    }

    /**
     * 设置字节数据。具体调用 {@code setBytes(index, src, src.readableBytes())}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer)
     */
    @Override
    public void setBytes(int index, ChannelBuffer src) {
        // careful
        setBytes(index, src, src.readableBytes());
    }

    /**
     * 设置字节数据。
     * {@code length > src.readableBytes()} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer,int)
     */
    @Override
    public void setBytes(int index, ChannelBuffer src, int length) {
        // careful
        if (length > src.readableBytes()) {
            throw new IndexOutOfBoundsException();
        }
        setBytes(index, src, src.readerIndex(), length);
        src.readerIndex(src.readerIndex() + length);
    }

    /**
     * 设置下标。具体调用 {@code buffer.setIndex(readerIndex, writerIndex)}。
     *
     * @param readerIndex 读取器下标
     * @param writerIndex 写入器下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setIndex
     */
    @Override
    public void setIndex(int readerIndex, int writerIndex) {
        buffer.setIndex(readerIndex, writerIndex);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code buffer.skipBytes(length)}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#skipBytes
     */
    @Override
    public void skipBytes(int length) {
        buffer.skipBytes(length);
    }

    /**
     * 转换为字节缓冲区。结果取自 {@code buffer.nioBuffer()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#toByteBuffer()
     */
    @Override
    public ByteBuffer toByteBuffer() {
        return buffer.nioBuffer();
    }

    /**
     * 检查当前状态。判定条件为 {@code buffer.isWritable()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writable
     */
    @Override
    public boolean writable() {
        return buffer.isWritable();
    }

    /**
     * 结果取自 {@code buffer.writableBytes()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writableBytes
     */
    @Override
    public int writableBytes() {
        return buffer.writableBytes();
    }

    /**
     * 写入字节。具体调用 {@code buffer.writeByte(value)}。
     *
     * @param value 值
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeByte
     */
    @Override
    public void writeByte(int value) {
        buffer.writeByte(value);
    }

    /**
     * 写入字节数据。具体调用 {@code buffer.writeBytes(src)}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(byte[])
     */
    @Override
    public void writeBytes(byte[] src) {
        buffer.writeBytes(src);
    }

    /**
     * 写入字节数据。具体调用 {@code buffer.writeBytes(src, index, length)}。
     *
     * @param index 下标
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(byte[],int,int)
     */
    @Override
    public void writeBytes(byte[] src, int index, int length) {
        buffer.writeBytes(src, index, length);
    }

    /**
     * 写入字节数据。具体调用 {@code buffer.writeBytes(src)}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(java.nio.ByteBuffer)
     */
    @Override
    public void writeBytes(ByteBuffer src) {
        buffer.writeBytes(src);
    }

    /**
     * 写入字节数据。具体调用 {@code writeBytes(src, src.readableBytes())}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer)
     */
    @Override
    public void writeBytes(ChannelBuffer src) {
        // careful
        writeBytes(src, src.readableBytes());
    }

    /**
     * 写入字节数据。
     * {@code length > src.readableBytes()} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer,int)
     */
    @Override
    public void writeBytes(ChannelBuffer src, int length) {
        // careful
        if (length > src.readableBytes()) {
            throw new IndexOutOfBoundsException();
        }
        writeBytes(src, src.readerIndex(), length);
        src.readerIndex(src.readerIndex() + length);
    }

    /**
     * 写入字节数据。相关处理委托给 {@code buffer.writeBytes}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void writeBytes(ChannelBuffer src, int srcIndex, int length) {
        // use Netty ByteBuf
        if (src instanceof NettyBackedChannelBuffer) {
            NettyBackedChannelBuffer nettySrc = (NettyBackedChannelBuffer) src;
            buffer.writeBytes(nettySrc.buffer, srcIndex, length);
        } else {
            byte[] data = new byte[length];
            src.getBytes(srcIndex, data, 0, length);
            writeBytes(data, 0, length);
        }
    }

    /**
     * 写入字节数据。结果取自 {@code buffer.writeBytes(src, length)}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(java.io.InputStream,int)
     */
    @Override
    public int writeBytes(InputStream src, int length) throws IOException {
        return buffer.writeBytes(src, length);
    }

    /**
     * 结果取自 {@code buffer.writerIndex()}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writerIndex()
     */
    @Override
    public int writerIndex() {
        return buffer.writerIndex();
    }

    /**
     * 相关处理委托给 {@code buffer.writerIndex}。
     *
     * @param writerIndex 写入器下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writerIndex(int)
     */
    @Override
    public void writerIndex(int writerIndex) {
        buffer.ensureWritable(writerIndex);
        buffer.writerIndex(writerIndex);
    }

    /**
     * 按本类型的自然顺序与另一对象比较。结果取自 {@code ChannelBuffers.compare(this, o)}。
     */
    @Override
    public int compareTo(ChannelBuffer o) {
        return ChannelBuffers.compare(this, o);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code ReferenceCountUtil.safeRelease(buffer)}。
     */
    public void release() {
        ReferenceCountUtil.safeRelease(buffer);
    }
}
