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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.rpc.model.UnPack;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Triple 协议调用中的 {@code PbUnpack}。
 * 承接 {@link org.apache.dubbo.rpc.model.UnPack} 的约定。
 */
public class PbUnpack<T> implements UnPack {

    private final Class<T> clz;

    /**
     * 构造时保存{@code clz}。
     */
    public PbUnpack(Class<T> clz) {
        this.clz = clz;
    }

    /**
     * 相关处理委托给 {@code SingleProtobufUtils.deserialize}。
     *
     * @param data 数据
     * @see org.apache.dubbo.rpc.model.UnPack#unpack(byte[])
     */
    @Override
    public Object unpack(byte[] data) throws IOException {
        final ByteArrayInputStream bais = new ByteArrayInputStream(data);
        return SingleProtobufUtils.deserialize(bais, clz);
    }

    /**
     * 结果取自 {@code SingleProtobufUtils.deserialize(inputStream, clz)}。
     *
     * @param inputStream 输入流
     * @see org.apache.dubbo.rpc.model.UnPack#unpack(java.io.InputStream)
     */
    @Override
    public Object unpack(InputStream inputStream) throws IOException {
        return SingleProtobufUtils.deserialize(inputStream, clz);
    }
}
