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
package org.apache.dubbo.serialization;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;

import com.alibaba.dubbo.common.serialize.ObjectInput;

/**
 * 测试使用的 {@code MyObjectInput}，以 {@link com.alibaba.dubbo.common.serialize.ObjectInput} 作为协作契约。
 */
public class MyObjectInput implements ObjectInput {

    /** 测试使用的读取器。 */
    private final BufferedReader reader;

    /**
     * 使用输入流 创建 {@code MyObjectInput}。
     *
     * @param inputStream 输入流
     */
    public MyObjectInput(InputStream inputStream) {
        this.reader = new BufferedReader(new InputStreamReader(inputStream));
    }

    /**
     * 读取对象。该实现固定返回 {@code null}。
     */
    @Override
    public Object readObject() throws IOException, ClassNotFoundException {
        return null;
    }

    /**
     * 读取对象。该实现固定返回 {@code null}。
     */
    @Override
    public <T> T readObject(Class<T> cls) throws IOException, ClassNotFoundException {
        return null;
    }

    /**
     * 读取对象。该实现固定返回 {@code null}。
     *
     * @param type 类型
     */
    @Override
    public <T> T readObject(Class<T> cls, Type type) throws IOException, ClassNotFoundException {
        return null;
    }

    /**
     * 读取布尔。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean readBool() throws IOException {
        return false;
    }

    /**
     * 读取字节。该实现固定返回 {@code 0}。
     */
    @Override
    public byte readByte() throws IOException {
        return 0;
    }

    /**
     * 读取短整型。该实现固定返回 {@code 0}。
     */
    @Override
    public short readShort() throws IOException {
        return 0;
    }

    /**
     * 读取整数。该实现固定返回 {@code 0}。
     */
    @Override
    public int readInt() throws IOException {
        return 0;
    }

    /**
     * 读取长整型。该实现固定返回 {@code 0}。
     */
    @Override
    public long readLong() throws IOException {
        return 0;
    }

    /**
     * 读取单精度浮点数。该实现固定返回 {@code 0}。
     */
    @Override
    public float readFloat() throws IOException {
        return 0;
    }

    /**
     * 读取双精度浮点数。该实现固定返回 {@code 0}。
     */
    @Override
    public double readDouble() throws IOException {
        return 0;
    }

    /**
     * 结果取自 {@code reader.readLine()}。
     */
    @Override
    public String readUTF() throws IOException {
        return reader.readLine();
    }

    /**
     * 读取字节数据。
     */
    @Override
    public byte[] readBytes() throws IOException {
        return new byte[0];
    }
}
