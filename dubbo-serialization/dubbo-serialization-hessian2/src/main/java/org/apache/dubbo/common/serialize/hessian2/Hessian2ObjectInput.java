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
import org.apache.dubbo.common.serialize.ObjectInput;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Objects;

import com.alibaba.com.caucho.hessian.io.Hessian2Input;

/**
 * 对象序列化中的 {@code Hessian2ObjectInput}。
 * 承接 {@link org.apache.dubbo.common.serialize.ObjectInput} 的约定。
 * 主要处理入口为 {@code readBool}。
 *
 * Hessian2 object input implementation
 */
public class Hessian2ObjectInput implements ObjectInput, Cleanable {
    /** 在 构造函数 中通过 {@code setSerializerFactory} 访问的 {@code Hessian2Input}。 */
    private final Hessian2Input mH2i;

    /** 在 构造函数 中通过 {@code getSerializerFactory} 访问的 {@code Hessian2FactoryManager}。 */
    private final Hessian2FactoryManager hessian2FactoryManager;

    /**
     * 使用{@code is} 创建 {@code Hessian2ObjectInput}。
     */
    @Deprecated
    public Hessian2ObjectInput(InputStream is) {
        mH2i = new Hessian2Input(is);
        this.hessian2FactoryManager =
                FrameworkModel.defaultModel().getBeanFactory().getOrRegisterBean(Hessian2FactoryManager.class);
        mH2i.setSerializerFactory(hessian2FactoryManager.getSerializerFactory(
                Thread.currentThread().getContextClassLoader()));
    }

    /**
     * 构造时保存{@code hessian2FactoryManager}。
     */
    public Hessian2ObjectInput(InputStream is, Hessian2FactoryManager hessian2FactoryManager) {
        mH2i = new Hessian2Input(is);
        this.hessian2FactoryManager = hessian2FactoryManager;
        mH2i.setSerializerFactory(hessian2FactoryManager.getSerializerFactory(
                Thread.currentThread().getContextClassLoader()));
    }

    /**
     * 读取布尔。判定条件为 {@code mH2i.readBoolean()}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readBool
     */
    @Override
    public boolean readBool() throws IOException {
        return mH2i.readBoolean();
    }

    /**
     * 读取字节。相关处理委托给 {@code mH2i.readInt}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readByte
     */
    @Override
    public byte readByte() throws IOException {
        return (byte) mH2i.readInt();
    }

    /**
     * 读取短整型。相关处理委托给 {@code mH2i.readInt}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readShort
     */
    @Override
    public short readShort() throws IOException {
        return (short) mH2i.readInt();
    }

    /**
     * 读取整数。结果取自 {@code mH2i.readInt()}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readInt
     */
    @Override
    public int readInt() throws IOException {
        return mH2i.readInt();
    }

    /**
     * 读取长整型。结果取自 {@code mH2i.readLong()}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readLong
     */
    @Override
    public long readLong() throws IOException {
        return mH2i.readLong();
    }

    /**
     * 读取单精度浮点数。相关处理委托给 {@code mH2i.readDouble}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readFloat
     */
    @Override
    public float readFloat() throws IOException {
        return (float) mH2i.readDouble();
    }

    /**
     * 读取双精度浮点数。结果取自 {@code mH2i.readDouble()}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readDouble
     */
    @Override
    public double readDouble() throws IOException {
        return mH2i.readDouble();
    }

    /**
     * 读取字节数据。结果取自 {@code mH2i.readBytes()}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readBytes
     */
    @Override
    public byte[] readBytes() throws IOException {
        return mH2i.readBytes();
    }

    /**
     * 结果取自 {@code mH2i.readString()}。
     *
     * @see org.apache.dubbo.common.serialize.DataInput#readUTF
     */
    @Override
    public String readUTF() throws IOException {
        return mH2i.readString();
    }

    /**
     * 读取对象。相关处理委托给 {@code mH2i.setSerializerFactory}。
     *
     * @see org.apache.dubbo.common.serialize.ObjectInput#readObject()
     */
    @Override
    public Object readObject() throws IOException {
        if (!Objects.equals(
                mH2i.getSerializerFactory().getClassLoader(),
                Thread.currentThread().getContextClassLoader())) {
            mH2i.setSerializerFactory(hessian2FactoryManager.getSerializerFactory(
                    Thread.currentThread().getContextClassLoader()));
        }
        return mH2i.readObject();
    }

    /**
     * 读取对象。相关处理委托给 {@code mH2i.setSerializerFactory}。
     *
     * @see org.apache.dubbo.common.serialize.ObjectInput#readObject(Class)
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T readObject(Class<T> cls) throws IOException, ClassNotFoundException {
        if (!Objects.equals(
                mH2i.getSerializerFactory().getClassLoader(),
                Thread.currentThread().getContextClassLoader())) {
            mH2i.setSerializerFactory(hessian2FactoryManager.getSerializerFactory(
                    Thread.currentThread().getContextClassLoader()));
        }
        return (T) mH2i.readObject(cls);
    }

    /**
     * 读取对象。相关处理委托给 {@code mH2i.setSerializerFactory}。
     *
     * @param type 类型
     * @see org.apache.dubbo.common.serialize.ObjectInput#readObject(Class,java.lang.reflect.Type)
     */
    @Override
    public <T> T readObject(Class<T> cls, Type type) throws IOException, ClassNotFoundException {
        if (!Objects.equals(
                mH2i.getSerializerFactory().getClassLoader(),
                Thread.currentThread().getContextClassLoader())) {
            mH2i.setSerializerFactory(hessian2FactoryManager.getSerializerFactory(
                    Thread.currentThread().getContextClassLoader()));
        }
        return readObject(cls);
    }

    /**
     * 读取输入流。结果取自 {@code mH2i.readInputStream()}。
     */
    public InputStream readInputStream() throws IOException {
        return mH2i.readInputStream();
    }

    /**
     * 执行期间重置 {@code mH2i}。
     *
     * @see org.apache.dubbo.common.serialize.Cleanable#cleanup
     */
    @Override
    public void cleanup() {
        if (mH2i != null) {
            mH2i.reset();
        }
    }
}
