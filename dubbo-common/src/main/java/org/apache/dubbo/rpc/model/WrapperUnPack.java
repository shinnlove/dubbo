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
package org.apache.dubbo.rpc.model;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * 服务运行时模型的接口。承接 {@link org.apache.dubbo.rpc.model.UnPack} 的约定。
 */
public interface WrapperUnPack extends UnPack {

    /**
     * 结果取自 {@code unpack(data, false)}。
     *
     * @param data 数据
     * @see org.apache.dubbo.rpc.model.UnPack#unpack(byte[])
     */
    @Override
    default Object unpack(byte[] data) throws Exception {
        return unpack(data, false);
    }

    /**
     * 实现 {@code unpack} 时以数据、{@code isReturnTriException}为输入，返回 {@code Object} 类型的结果。
     *
     * @deprecated use {@link #unpack(InputStream, boolean)} instead
     * @param data 数据
     */
    @Deprecated
    Object unpack(byte[] data, boolean isReturnTriException) throws Exception;

    /**
     * 结果取自 {@code unpack(inputStream, false)}。
     *
     * @param inputStream 输入流
     * @see org.apache.dubbo.rpc.model.UnPack#unpack(java.io.InputStream)
     */
    @Override
    default Object unpack(InputStream inputStream) throws Exception {
        return unpack(inputStream, false);
    }

    /**
     * 相关处理委托给 {@code buffer.write}。
     *
     * @param inputStream 输入流
     */
    default Object unpack(InputStream inputStream, boolean isReturnTriException) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] tmp = new byte[4096];
        int len;
        while ((len = inputStream.read(tmp)) != -1) {
            buffer.write(tmp, 0, len);
        }
        return unpack(buffer.toByteArray(), isReturnTriException);
    }
}
