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
package org.apache.dubbo.remoting.http12.message;

import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.remoting.http12.exception.EncodeException;

import java.io.OutputStream;
import java.nio.charset.Charset;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * HTTP 消息与传输的接口。实现者通过 {@code encode} 参与处理。
 */
public interface HttpMessageEncoder extends CodecMediaType {

    /**
     * 实现 {@code encode} 时以输出流、数据为输入。
     *
     * @param outputStream 输出流
     * @param data 数据
     * @param charset 字符集
     */
    void encode(OutputStream outputStream, Object data, Charset charset) throws EncodeException;

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code encode(outputStream, ArrayUtils.first(data), charset)}。
     *
     * @param outputStream 输出流
     * @param data 数据
     * @param charset 字符集
     */
    default void encode(OutputStream outputStream, Object[] data, Charset charset) throws EncodeException {
        encode(outputStream, ArrayUtils.first(data), charset);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code encode(outputStream, data, UTF_8)}。
     *
     * @param outputStream 输出流
     * @param data 数据
     */
    default void encode(OutputStream outputStream, Object data) throws EncodeException {
        encode(outputStream, data, UTF_8);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code encode(outputStream, ArrayUtils.first(data), UTF_8)}。
     *
     * @param outputStream 输出流
     * @param data 数据
     */
    default void encode(OutputStream outputStream, Object[] data) throws EncodeException {
        encode(outputStream, ArrayUtils.first(data), UTF_8);
    }

    /**
     * 结果取自 {@code mediaType().getName()}。
     */
    default String contentType() {
        return mediaType().getName();
    }
}
