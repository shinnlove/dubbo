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

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;

import com.alibaba.dubbo.common.serialize.ObjectOutput;

/**
 * 测试使用的 {@code MyObjectOutput}，以 {@link com.alibaba.dubbo.common.serialize.ObjectOutput} 作为协作契约。
 */
public class MyObjectOutput implements ObjectOutput {

    /** 测试使用的写入器。 */
    private final BufferedWriter writer;

    /**
     * 使用输出流 创建 {@code MyObjectOutput}。
     *
     * @param outputStream 输出流
     */
    public MyObjectOutput(OutputStream outputStream) {
        writer = new BufferedWriter(new OutputStreamWriter(outputStream));
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param obj 对象
     */
    @Override
    public void writeObject(Object obj) throws IOException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void writeBool(boolean v) throws IOException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void writeByte(byte v) throws IOException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void writeShort(short v) throws IOException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void writeInt(int v) throws IOException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void writeLong(long v) throws IOException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void writeFloat(float v) throws IOException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void writeDouble(double v) throws IOException {}

    /**
     * 相关处理委托给 {@code writer.write}。
     */
    @Override
    public void writeUTF(String v) throws IOException {
        writer.write(v);
        writer.write('\n');
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void writeBytes(byte[] v) throws IOException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void writeBytes(byte[] v, int off, int len) throws IOException {}

    /**
     * 将处理委托给下层对象。具体调用 {@code writer.flush()}。
     */
    @Override
    public void flushBuffer() throws IOException {
        writer.flush();
    }
}
