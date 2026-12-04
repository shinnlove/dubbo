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
package org.apache.dubbo.common.serialize;

import org.apache.dubbo.common.URL;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.util.Map;

/**
 * 在 Dubbo SPI 配置中以 {@code wrapper} 登记到 {@link org.apache.dubbo.common.serialize.Serialization}。
 * 所在模块负责对象序列化。
 */
public class DefaultSerializationExceptionWrapper implements Serialization {

    /** 序列化方式。 */
    private final Serialization serialization;

    /**
     * 构造时保存序列化方式。
     *
     * @param serialization 序列化方式
     */
    public DefaultSerializationExceptionWrapper(Serialization serialization) {
        if (serialization == null) {
            throw new IllegalArgumentException("serialization == null");
        }
        this.serialization = serialization;
    }

    /**
     * 读取内容类型标识。结果取自 {@code serialization.getContentTypeId()}。
     *
     * @see org.apache.dubbo.common.serialize.Serialization#getContentTypeId
     */
    @Override
    public byte getContentTypeId() {
        return serialization.getContentTypeId();
    }

    /**
     * 读取内容类型。结果取自 {@code serialization.getContentType()}。
     *
     * @see org.apache.dubbo.common.serialize.Serialization#getContentType
     */
    @Override
    public String getContentType() {
        return serialization.getContentType();
    }

    /**
     * 相关处理委托给 {@code serialization.serialize}。
     *
     * @param url 本次操作使用的 URL
     * @param output 输出
     * @see org.apache.dubbo.common.serialize.Serialization#serialize
     */
    @Override
    public ObjectOutput serialize(URL url, OutputStream output) throws IOException {
        ObjectOutput objectOutput = serialization.serialize(url, output);
        return new ProxyObjectOutput(objectOutput);
    }

    /**
     * 相关处理委托给 {@code serialization.deserialize}。
     *
     * @param url 本次操作使用的 URL
     * @param input 输入
     * @see org.apache.dubbo.common.serialize.Serialization#deserialize
     */
    @Override
    public ObjectInput deserialize(URL url, InputStream input) throws IOException {
        ObjectInput objectInput = serialization.deserialize(url, input);
        return new ProxyObjectInput(objectInput);
    }

    /**
     * 对象序列化中的 {@code ProxyObjectInput}。
     * 承接 {@link org.apache.dubbo.common.serialize.ObjectInput} 的约定。
     * 主要处理入口为 {@code readBool}。
     */
    static class ProxyObjectInput implements ObjectInput, Cleanable {

        /** 目标。 */
        private final ObjectInput target;

        /**
         * 构造时保存目标。
         *
         * @param target 目标
         */
        public ProxyObjectInput(ObjectInput target) {
            this.target = target;
        }

        @Override
        public void cleanup() {
            if (target instanceof Cleanable) {
                ((Cleanable) target).cleanup();
            }
        }

        /**
         * 读取布尔。相关处理委托给 {@code target.readBool}。
         *
         * @see org.apache.dubbo.common.serialize.DataInput#readBool
         */
        @Override
        public boolean readBool() throws IOException {
            try {
                return target.readBool();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取字节。相关处理委托给 {@code target.readByte}。
         *
         * @see org.apache.dubbo.common.serialize.DataInput#readByte
         */
        @Override
        public byte readByte() throws IOException {
            try {
                return target.readByte();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取短整型。相关处理委托给 {@code target.readShort}。
         *
         * @see org.apache.dubbo.common.serialize.DataInput#readShort
         */
        @Override
        public short readShort() throws IOException {
            try {
                return target.readShort();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取整数。相关处理委托给 {@code target.readInt}。
         *
         * @see org.apache.dubbo.common.serialize.DataInput#readInt
         */
        @Override
        public int readInt() throws IOException {
            try {
                return target.readInt();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取长整型。相关处理委托给 {@code target.readLong}。
         *
         * @see org.apache.dubbo.common.serialize.DataInput#readLong
         */
        @Override
        public long readLong() throws IOException {
            try {
                return target.readLong();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取单精度浮点数。相关处理委托给 {@code target.readFloat}。
         *
         * @see org.apache.dubbo.common.serialize.DataInput#readFloat
         */
        @Override
        public float readFloat() throws IOException {
            try {
                return target.readFloat();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取双精度浮点数。相关处理委托给 {@code target.readDouble}。
         *
         * @see org.apache.dubbo.common.serialize.DataInput#readDouble
         */
        @Override
        public double readDouble() throws IOException {
            try {
                return target.readDouble();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 相关处理委托给 {@code target.readUTF}。
         *
         * @see org.apache.dubbo.common.serialize.DataInput#readUTF
         */
        @Override
        public String readUTF() throws IOException {
            try {
                return target.readUTF();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取字节数据。相关处理委托给 {@code target.readBytes}。
         *
         * @see org.apache.dubbo.common.serialize.DataInput#readBytes
         */
        @Override
        public byte[] readBytes() throws IOException {
            try {
                return target.readBytes();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取对象。相关处理委托给 {@code target.readObject}。
         *
         * @see org.apache.dubbo.common.serialize.ObjectInput#readObject()
         */
        @Override
        public Object readObject() throws IOException, ClassNotFoundException {
            try {
                return target.readObject();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取对象。相关处理委托给 {@code target.readObject}。
         *
         * @see org.apache.dubbo.common.serialize.ObjectInput#readObject(Class)
         */
        @Override
        public <T> T readObject(Class<T> cls) throws IOException, ClassNotFoundException {
            try {
                return target.readObject(cls);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取对象。相关处理委托给 {@code target.readObject}。
         *
         * @param type 类型
         * @see org.apache.dubbo.common.serialize.ObjectInput#readObject(Class,java.lang.reflect.Type)
         */
        @Override
        public <T> T readObject(Class<T> cls, Type type) throws IOException, ClassNotFoundException {
            try {
                return target.readObject(cls, type);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取异常对象。相关处理委托给 {@code target.readThrowable}。
         *
         * @see org.apache.dubbo.common.serialize.ObjectInput#readThrowable
         */
        @Override
        public Throwable readThrowable() throws IOException {
            try {
                return target.readThrowable();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取事件。相关处理委托给 {@code target.readEvent}。
         *
         * @see org.apache.dubbo.common.serialize.ObjectInput#readEvent
         */
        @Override
        public String readEvent() throws IOException {
            try {
                return target.readEvent();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 读取调用附加信息。相关处理委托给 {@code target.readAttachments}。
         *
         * @see org.apache.dubbo.common.serialize.ObjectInput#readAttachments
         */
        @Override
        public Map<String, Object> readAttachments() throws IOException, ClassNotFoundException {
            try {
                return target.readAttachments();
            } catch (Exception e) {
                if (e instanceof ClassNotFoundException) {
                    throw e;
                }
                throw handleToIOException(e);
            }
        }
    }

    /**
     * 对象序列化中的 {@code ProxyObjectOutput}。
     * 承接 {@link org.apache.dubbo.common.serialize.ObjectOutput} 的约定。
     * 主要处理入口为 {@code writeBool}。
     */
    static class ProxyObjectOutput implements ObjectOutput, Cleanable {

        /** 目标。 */
        private final ObjectOutput target;

        /**
         * 构造时保存目标。
         *
         * @param target 目标
         */
        public ProxyObjectOutput(ObjectOutput target) {
            this.target = target;
        }

        @Override
        public void cleanup() {
            if (target instanceof Cleanable) {
                ((Cleanable) target).cleanup();
            }
        }

        /**
         * 写入布尔。相关处理委托给 {@code target.writeBool}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#writeBool
         */
        @Override
        public void writeBool(boolean v) throws IOException {
            try {
                target.writeBool(v);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入字节。相关处理委托给 {@code target.writeByte}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#writeByte
         */
        @Override
        public void writeByte(byte v) throws IOException {
            try {
                target.writeByte(v);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入短整型。相关处理委托给 {@code target.writeShort}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#writeShort
         */
        @Override
        public void writeShort(short v) throws IOException {
            try {
                target.writeShort(v);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入整数。相关处理委托给 {@code target.writeInt}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#writeInt
         */
        @Override
        public void writeInt(int v) throws IOException {
            try {
                target.writeInt(v);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入长整型。相关处理委托给 {@code target.writeLong}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#writeLong
         */
        @Override
        public void writeLong(long v) throws IOException {
            try {
                target.writeLong(v);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入单精度浮点数。相关处理委托给 {@code target.writeFloat}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#writeFloat
         */
        @Override
        public void writeFloat(float v) throws IOException {
            try {
                target.writeFloat(v);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入双精度浮点数。相关处理委托给 {@code target.writeDouble}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#writeDouble
         */
        @Override
        public void writeDouble(double v) throws IOException {
            try {
                target.writeDouble(v);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 相关处理委托给 {@code target.writeUTF}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#writeUTF
         */
        @Override
        public void writeUTF(String v) throws IOException {
            try {
                target.writeUTF(v);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入字节数据。相关处理委托给 {@code target.writeBytes}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#writeBytes(byte[])
         */
        @Override
        public void writeBytes(byte[] v) throws IOException {
            try {
                target.writeBytes(v);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入字节数据。相关处理委托给 {@code target.writeBytes}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#writeBytes(byte[],int,int)
         */
        @Override
        public void writeBytes(byte[] v, int off, int len) throws IOException {
            try {
                target.writeBytes(v, off, len);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 相关处理委托给 {@code target.flushBuffer}。
         *
         * @see org.apache.dubbo.common.serialize.DataOutput#flushBuffer
         */
        @Override
        public void flushBuffer() throws IOException {
            try {
                target.flushBuffer();
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入对象。相关处理委托给 {@code target.writeObject}。
         *
         * @param obj 对象
         * @see org.apache.dubbo.common.serialize.ObjectOutput#writeObject
         */
        @Override
        public void writeObject(Object obj) throws IOException {
            try {
                target.writeObject(obj);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入异常对象。相关处理委托给 {@code target.writeThrowable}。
         *
         * @param obj 对象
         * @see org.apache.dubbo.common.serialize.ObjectOutput#writeThrowable
         */
        @Override
        public void writeThrowable(Throwable obj) throws IOException {
            try {
                target.writeThrowable(obj);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入事件。相关处理委托给 {@code target.writeEvent}。
         *
         * @param data 数据
         * @see org.apache.dubbo.common.serialize.ObjectOutput#writeEvent
         */
        @Override
        public void writeEvent(String data) throws IOException {
            try {
                target.writeEvent(data);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }

        /**
         * 写入调用附加信息。相关处理委托给 {@code target.writeAttachments}。
         *
         * @param attachments 调用附加信息
         * @see org.apache.dubbo.common.serialize.ObjectOutput#writeAttachments
         */
        @Override
        public void writeAttachments(Map<String, Object> attachments) throws IOException {
            try {
                target.writeAttachments(attachments);
            } catch (Exception e) {
                throw handleToIOException(e);
            }
        }
    }

    /**
     * {@code !(e instanceof IOException)} 成立时返回 {@code new IOException(new SerializationException(e))}。
     */
    private static IOException handleToIOException(Exception e) {
        if (!(e instanceof IOException)) {
            return new IOException(new SerializationException(e));
        }
        return (IOException) e;
    }
}
