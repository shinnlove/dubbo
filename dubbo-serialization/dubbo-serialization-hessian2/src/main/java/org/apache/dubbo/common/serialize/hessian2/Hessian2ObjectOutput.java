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
package org.apache.dubbo.common.serialize.hessian2;

import org.apache.dubbo.common.serialize.Cleanable;
import org.apache.dubbo.common.serialize.ObjectOutput;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.IOException;
import java.io.OutputStream;

import com.alibaba.com.caucho.hessian.io.Hessian2Output;

/**
 * 对象序列化中的 {@code Hessian2ObjectOutput}。
 * 承接 {@link org.apache.dubbo.common.serialize.ObjectOutput} 的约定。
 * 主要处理入口为 {@code writeBool}。
 *
 * Hessian2 object output implementation
 */
public class Hessian2ObjectOutput implements ObjectOutput, Cleanable {

    /** 在 构造函数 中通过 {@code setSerializerFactory} 访问的 {@code Hessian2Output}。 */
    private final Hessian2Output mH2o;

    /**
     * 使用{@code os} 创建 {@code Hessian2ObjectOutput}。
     */
    @Deprecated
    public Hessian2ObjectOutput(OutputStream os) {
        mH2o = new Hessian2Output(os);
        Hessian2FactoryManager hessian2FactoryManager =
                FrameworkModel.defaultModel().getBeanFactory().getOrRegisterBean(Hessian2FactoryManager.class);
        mH2o.setSerializerFactory(hessian2FactoryManager.getSerializerFactory(
                Thread.currentThread().getContextClassLoader()));
    }

    /**
     * 使用{@code os}、{@code hessian2FactoryManager} 创建 {@code Hessian2ObjectOutput}。
     */
    public Hessian2ObjectOutput(OutputStream os, Hessian2FactoryManager hessian2FactoryManager) {
        mH2o = new Hessian2Output(os);
        mH2o.setSerializerFactory(hessian2FactoryManager.getSerializerFactory(
                Thread.currentThread().getContextClassLoader()));
    }

    /**
     * 写入布尔。具体调用 {@code mH2o.writeBoolean(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeBool
     */
    @Override
    public void writeBool(boolean v) throws IOException {
        mH2o.writeBoolean(v);
    }

    /**
     * 写入字节。具体调用 {@code mH2o.writeInt(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeByte
     */
    @Override
    public void writeByte(byte v) throws IOException {
        mH2o.writeInt(v);
    }

    /**
     * 写入短整型。具体调用 {@code mH2o.writeInt(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeShort
     */
    @Override
    public void writeShort(short v) throws IOException {
        mH2o.writeInt(v);
    }

    /**
     * 写入整数。具体调用 {@code mH2o.writeInt(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeInt
     */
    @Override
    public void writeInt(int v) throws IOException {
        mH2o.writeInt(v);
    }

    /**
     * 写入长整型。具体调用 {@code mH2o.writeLong(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeLong
     */
    @Override
    public void writeLong(long v) throws IOException {
        mH2o.writeLong(v);
    }

    /**
     * 写入单精度浮点数。具体调用 {@code mH2o.writeDouble(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeFloat
     */
    @Override
    public void writeFloat(float v) throws IOException {
        mH2o.writeDouble(v);
    }

    /**
     * 写入双精度浮点数。具体调用 {@code mH2o.writeDouble(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeDouble
     */
    @Override
    public void writeDouble(double v) throws IOException {
        mH2o.writeDouble(v);
    }

    /**
     * 写入字节数据。具体调用 {@code mH2o.writeBytes(b)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeBytes(byte[])
     */
    @Override
    public void writeBytes(byte[] b) throws IOException {
        mH2o.writeBytes(b);
    }

    /**
     * 写入字节数据。具体调用 {@code mH2o.writeBytes(b, off, len)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeBytes(byte[],int,int)
     */
    @Override
    public void writeBytes(byte[] b, int off, int len) throws IOException {
        mH2o.writeBytes(b, off, len);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code mH2o.writeString(v)}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#writeUTF
     */
    @Override
    public void writeUTF(String v) throws IOException {
        mH2o.writeString(v);
    }

    /**
     * 写入对象。具体调用 {@code mH2o.writeObject(obj)}。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.serialize.ObjectOutput#writeObject
     */
    @Override
    public void writeObject(Object obj) throws IOException {
        mH2o.writeObject(obj);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code mH2o.flushBuffer()}。
     *
     * @see org.apache.dubbo.common.serialize.DataOutput#flushBuffer
     */
    @Override
    public void flushBuffer() throws IOException {
        mH2o.flushBuffer();
    }

    /**
     * 读取输出流。结果取自 {@code mH2o.getBytesOutputStream()}。
     *
     * @return 输出流
     */
    public OutputStream getOutputStream() throws IOException {
        return mH2o.getBytesOutputStream();
    }

    /**
     * 执行期间重置 {@code mH2o}。
     *
     * @see org.apache.dubbo.common.serialize.Cleanable#cleanup
     */
    @Override
    public void cleanup() {
        if (mH2o != null) {
            mH2o.reset();
        }
    }
}
