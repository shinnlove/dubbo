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
 * 远程通信中的 {@code AbstractChannelBuffer}。
 * 承接 {@link org.apache.dubbo.remoting.buffer.ChannelBuffer} 的约定。
 * 主要处理入口为 {@code readerIndex}。
 */
public abstract class AbstractChannelBuffer implements ChannelBuffer {

    /** 读取器下标。由 {@code readerIndex} 更新，{@code readerIndex} 读取。 */
    private int readerIndex;

    /** 写入器下标。由 {@code writerIndex} 更新，{@code writerIndex} 读取。 */
    private int writerIndex;

    /** 由 {@link #markReaderIndex} 更新的状态。 */
    private int markedReaderIndex;

    /** 由 {@link #markWriterIndex} 更新的状态。 */
    private int markedWriterIndex;

    /**
     * 读取读取器下标。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readerIndex()
     */
    @Override
    public int readerIndex() {
        return readerIndex;
    }

    /**
     * 设置读取器下标。
     *
     * @param readerIndex 读取器下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readerIndex(int)
     */
    @Override
    public void readerIndex(int readerIndex) {
        if (readerIndex < 0 || readerIndex > writerIndex) {
            throw new IndexOutOfBoundsException();
        }
        this.readerIndex = readerIndex;
    }

    /**
     * 读取写入器下标。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writerIndex()
     */
    @Override
    public int writerIndex() {
        return writerIndex;
    }

    /**
     * 设置写入器下标。
     *
     * @param writerIndex 写入器下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writerIndex(int)
     */
    @Override
    public void writerIndex(int writerIndex) {
        if (writerIndex < readerIndex || writerIndex > capacity()) {
            throw new IndexOutOfBoundsException();
        }
        this.writerIndex = writerIndex;
    }

    /**
     * 设置下标。
     * {@code readerIndex < 0 || readerIndex > writerIndex || writerIndex > capacity()} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * @param readerIndex 读取器下标
     * @param writerIndex 写入器下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setIndex
     */
    @Override
    public void setIndex(int readerIndex, int writerIndex) {
        if (readerIndex < 0 || readerIndex > writerIndex || writerIndex > capacity()) {
            throw new IndexOutOfBoundsException();
        }
        this.readerIndex = readerIndex;
        this.writerIndex = writerIndex;
    }

    /**
     * 将 {@code writerIndex = 0} 保存到字段 {@code readerIndex}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#clear
     */
    @Override
    public void clear() {
        readerIndex = writerIndex = 0;
    }

    /**
     * 检查当前状态。判定条件为 {@code readableBytes() > 0}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readable
     */
    @Override
    public boolean readable() {
        return readableBytes() > 0;
    }

    /**
     * 检查当前状态。判定条件为 {@code writableBytes() > 0}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writable
     */
    @Override
    public boolean writable() {
        return writableBytes() > 0;
    }

    /**
     * 返回路径中使用 {@code writerIndex - readerIndex} 作为结果。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readableBytes
     */
    @Override
    public int readableBytes() {
        return writerIndex - readerIndex;
    }

    /**
     * 返回路径中使用 {@code capacity() - writerIndex} 作为结果。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writableBytes
     */
    @Override
    public int writableBytes() {
        return capacity() - writerIndex;
    }

    /**
     * 将 {@code readerIndex} 保存到字段 {@code markedReaderIndex}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#markReaderIndex
     */
    @Override
    public void markReaderIndex() {
        markedReaderIndex = readerIndex;
    }

    /**
     * 重置读取器下标。具体调用 {@code readerIndex(markedReaderIndex)}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#resetReaderIndex
     */
    @Override
    public void resetReaderIndex() {
        readerIndex(markedReaderIndex);
    }

    /**
     * 将 {@code writerIndex} 保存到字段 {@code markedWriterIndex}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#markWriterIndex
     */
    @Override
    public void markWriterIndex() {
        markedWriterIndex = writerIndex;
    }

    /**
     * 将 {@code markedWriterIndex} 保存到字段 {@code writerIndex}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#resetWriterIndex
     */
    @Override
    public void resetWriterIndex() {
        writerIndex = markedWriterIndex;
    }

    /**
     * {@code readerIndex == 0} 成立时直接结束处理。其中设置字节数据的步骤交给 {@code setBytes}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#discardReadBytes
     */
    @Override
    public void discardReadBytes() {
        if (readerIndex == 0) {
            return;
        }
        setBytes(0, this, readerIndex, writerIndex - readerIndex);
        writerIndex -= readerIndex;
        markedReaderIndex = Math.max(markedReaderIndex - readerIndex, 0);
        markedWriterIndex = Math.max(markedWriterIndex - readerIndex, 0);
        readerIndex = 0;
    }

    /**
     * {@code writableBytes > writableBytes()} 成立时抛出 {@code IndexOutOfBoundsException}。
     * 内部调用 {@link #writableBytes}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#ensureWritableBytes
     */
    @Override
    public void ensureWritableBytes(int writableBytes) {
        if (writableBytes > writableBytes()) {
            throw new IndexOutOfBoundsException();
        }
    }

    /**
     * 读取字节数据。具体调用 {@code getBytes(index, dst, 0, dst.length)}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,byte[])
     */
    @Override
    public void getBytes(int index, byte[] dst) {
        getBytes(index, dst, 0, dst.length);
    }

    /**
     * 读取字节数据。具体调用 {@code getBytes(index, dst, dst.writableBytes())}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#getBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer)
     */
    @Override
    public void getBytes(int index, ChannelBuffer dst) {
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
        if (length > dst.writableBytes()) {
            throw new IndexOutOfBoundsException();
        }
        getBytes(index, dst, dst.writerIndex(), length);
        dst.writerIndex(dst.writerIndex() + length);
    }

    /**
     * 设置字节数据。具体调用 {@code setBytes(index, src, 0, src.length)}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,byte[])
     */
    @Override
    public void setBytes(int index, byte[] src) {
        setBytes(index, src, 0, src.length);
    }

    /**
     * 设置字节数据。具体调用 {@code setBytes(index, src, src.readableBytes())}。
     *
     * @param index 下标
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#setBytes(int,org.apache.dubbo.remoting.buffer.ChannelBuffer)
     */
    @Override
    public void setBytes(int index, ChannelBuffer src) {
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
        if (length > src.readableBytes()) {
            throw new IndexOutOfBoundsException();
        }
        setBytes(index, src, src.readerIndex(), length);
        src.readerIndex(src.readerIndex() + length);
    }

    /**
     * 读取字节。
     * {@code readerIndex == writerIndex} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readByte
     */
    @Override
    public byte readByte() {
        if (readerIndex == writerIndex) {
            throw new IndexOutOfBoundsException();
        }
        return getByte(readerIndex++);
    }

    /**
     * 读取字节数据。{@code length == 0} 成立时返回 {@code ChannelBuffers.EMPTY_BUFFER}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(int)
     */
    @Override
    public ChannelBuffer readBytes(int length) {
        checkReadableBytes(length);
        if (length == 0) {
            return ChannelBuffers.EMPTY_BUFFER;
        }
        ChannelBuffer buf = factory().getBuffer(length);
        buf.writeBytes(this, readerIndex, length);
        readerIndex += length;
        return buf;
    }

    /**
     * 读取字节数据。内部调用 {@link #checkReadableBytes}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(byte[],int,int)
     */
    @Override
    public void readBytes(byte[] dst, int dstIndex, int length) {
        checkReadableBytes(length);
        getBytes(readerIndex, dst, dstIndex, length);
        readerIndex += length;
    }

    /**
     * 读取字节数据。具体调用 {@code readBytes(dst, 0, dst.length)}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(byte[])
     */
    @Override
    public void readBytes(byte[] dst) {
        readBytes(dst, 0, dst.length);
    }

    /**
     * 读取字节数据。具体调用 {@code readBytes(dst, dst.writableBytes())}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer)
     */
    @Override
    public void readBytes(ChannelBuffer dst) {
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
        if (length > dst.writableBytes()) {
            throw new IndexOutOfBoundsException();
        }
        readBytes(dst, dst.writerIndex(), length);
        dst.writerIndex(dst.writerIndex() + length);
    }

    /**
     * 读取字节数据。内部调用 {@link #checkReadableBytes}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void readBytes(ChannelBuffer dst, int dstIndex, int length) {
        checkReadableBytes(length);
        getBytes(readerIndex, dst, dstIndex, length);
        readerIndex += length;
    }

    /**
     * 读取字节数据。内部调用 {@link #checkReadableBytes}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(java.nio.ByteBuffer)
     */
    @Override
    public void readBytes(ByteBuffer dst) {
        int length = dst.remaining();
        checkReadableBytes(length);
        getBytes(readerIndex, dst);
        readerIndex += length;
    }

    /**
     * 读取字节数据。内部调用 {@link #checkReadableBytes}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#readBytes(java.io.OutputStream,int)
     */
    @Override
    public void readBytes(OutputStream out, int length) throws IOException {
        checkReadableBytes(length);
        getBytes(readerIndex, out, length);
        readerIndex += length;
    }

    /**
     * {@code newReaderIndex > writerIndex} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#skipBytes
     */
    @Override
    public void skipBytes(int length) {
        int newReaderIndex = readerIndex + length;
        if (newReaderIndex > writerIndex) {
            throw new IndexOutOfBoundsException();
        }
        readerIndex = newReaderIndex;
    }

    /**
     * 写入字节。具体调用 {@code setByte(writerIndex++, value)}。
     *
     * @param value 值
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeByte
     */
    @Override
    public void writeByte(int value) {
        setByte(writerIndex++, value);
    }

    /**
     * 写入字节数据。其中设置字节数据的步骤交给 {@code setBytes}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(byte[],int,int)
     */
    @Override
    public void writeBytes(byte[] src, int srcIndex, int length) {
        setBytes(writerIndex, src, srcIndex, length);
        writerIndex += length;
    }

    /**
     * 写入字节数据。具体调用 {@code writeBytes(src, 0, src.length)}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(byte[])
     */
    @Override
    public void writeBytes(byte[] src) {
        writeBytes(src, 0, src.length);
    }

    /**
     * 写入字节数据。具体调用 {@code writeBytes(src, src.readableBytes())}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer)
     */
    @Override
    public void writeBytes(ChannelBuffer src) {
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
        if (length > src.readableBytes()) {
            throw new IndexOutOfBoundsException();
        }
        writeBytes(src, src.readerIndex(), length);
        src.readerIndex(src.readerIndex() + length);
    }

    /**
     * 写入字节数据。其中设置字节数据的步骤交给 {@code setBytes}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(org.apache.dubbo.remoting.buffer.ChannelBuffer,int,int)
     */
    @Override
    public void writeBytes(ChannelBuffer src, int srcIndex, int length) {
        setBytes(writerIndex, src, srcIndex, length);
        writerIndex += length;
    }

    /**
     * 写入字节数据。其中设置字节数据的步骤交给 {@code setBytes}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(java.nio.ByteBuffer)
     */
    @Override
    public void writeBytes(ByteBuffer src) {
        int length = src.remaining();
        setBytes(writerIndex, src);
        writerIndex += length;
    }

    /**
     * 写入字节数据。其中设置字节数据的步骤交给 {@code setBytes}。
     *
     * @param length 长度
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#writeBytes(java.io.InputStream,int)
     */
    @Override
    public int writeBytes(InputStream in, int length) throws IOException {
        int writtenBytes = setBytes(writerIndex, in, length);
        if (writtenBytes > 0) {
            writerIndex += writtenBytes;
        }
        return writtenBytes;
    }

    /**
     * 结果取自 {@code copy(readerIndex, readableBytes())}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#copy()
     */
    @Override
    public ChannelBuffer copy() {
        return copy(readerIndex, readableBytes());
    }

    /**
     * 转换为字节缓冲区。结果取自 {@code toByteBuffer(readerIndex, readableBytes())}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#toByteBuffer()
     */
    @Override
    public ByteBuffer toByteBuffer() {
        return toByteBuffer(readerIndex, readableBytes());
    }

    /**
     * 按本类型的相等规则比较两个对象。
     * 判定条件为 {@code o instanceof ChannelBuffer && ChannelBuffers.equals(this, (ChannelBuffer) o)}。
     *
     * @see org.apache.dubbo.remoting.buffer.ChannelBuffer#equals
     */
    @Override
    public boolean equals(Object o) {
        return o instanceof ChannelBuffer && ChannelBuffers.equals(this, (ChannelBuffer) o);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code ChannelBuffers.hasCode(this)}。
     */
    @Override
    public int hashCode() {
        return ChannelBuffers.hasCode(this);
    }

    /**
     * 按本类型的自然顺序与另一对象比较。结果取自 {@code ChannelBuffers.compare(this, that)}。
     */
    @Override
    public int compareTo(ChannelBuffer that) {
        return ChannelBuffers.compare(this, that);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + '(' + "ridx="
                + readerIndex + ", " + "widx="
                + writerIndex + ", " + "cap="
                + capacity() + ')';
    }

    /**
     * {@code readableBytes() < minimumReadableBytes} 成立时抛出 {@code IndexOutOfBoundsException}。
     * 内部调用 {@link #readableBytes}。
     */
    protected void checkReadableBytes(int minimumReadableBytes) {
        if (readableBytes() < minimumReadableBytes) {
            throw new IndexOutOfBoundsException();
        }
    }
}
