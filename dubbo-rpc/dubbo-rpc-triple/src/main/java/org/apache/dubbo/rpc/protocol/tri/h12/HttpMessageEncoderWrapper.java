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
package org.apache.dubbo.rpc.protocol.tri.h12;

import org.apache.dubbo.remoting.http12.exception.EncodeException;
import org.apache.dubbo.remoting.http12.message.HttpMessageEncoder;
import org.apache.dubbo.remoting.http12.message.MediaType;

import java.io.OutputStream;
import java.nio.charset.Charset;

/**
 * Triple 协议调用中的包装器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.HttpMessageEncoder} 的约定。
 */
public final class HttpMessageEncoderWrapper implements HttpMessageEncoder {

    /** 字符集。保存 {@link #charset} 返回的值。 */
    private final Charset charset;

    /** 媒体类型。保存 {@link #mediaType} 返回的值。 */
    private final MediaType mediaType;

    /** HTTP消息编码器。 */
    private final HttpMessageEncoder httpMessageEncoder;

    /**
     * 构造时保存字符集、媒体类型、HTTP消息编码器。
     *
     * @param charset 字符集
     * @param mediaType 媒体类型
     * @param httpMessageEncoder HTTP消息编码器
     */
    public HttpMessageEncoderWrapper(Charset charset, MediaType mediaType, HttpMessageEncoder httpMessageEncoder) {
        this.charset = charset;
        this.mediaType = mediaType;
        this.httpMessageEncoder = httpMessageEncoder;
    }

    /**
     * 构造时保存字符集、HTTP消息编码器。
     *
     * @param charset 字符集
     * @param httpMessageEncoder HTTP消息编码器
     */
    public HttpMessageEncoderWrapper(Charset charset, HttpMessageEncoder httpMessageEncoder) {
        this.charset = charset;
        mediaType = httpMessageEncoder.mediaType();
        this.httpMessageEncoder = httpMessageEncoder;
    }

    /**
     * 读取字符集。
     */
    public Charset charset() {
        return charset;
    }

    /**
     * 读取媒体类型。
     *
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#mediaType
     */
    @Override
    public MediaType mediaType() {
        return mediaType;
    }

    /**
     * 检查当前状态。判定条件为 {@code httpMessageEncoder.supports(mediaType)}。
     *
     * @param mediaType 媒体类型
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#supports
     */
    @Override
    public boolean supports(String mediaType) {
        return httpMessageEncoder.supports(mediaType);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code httpMessageEncoder.encode(outputStream, data, this.charset)}。
     *
     * @param outputStream 输出流
     * @param data 数据
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object,java.nio.charset.Charset)
     */
    @Override
    public void encode(OutputStream outputStream, Object data, Charset charset) throws EncodeException {
        httpMessageEncoder.encode(outputStream, data, this.charset);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code httpMessageEncoder.encode(outputStream, data, this.charset)}。
     *
     * @param outputStream 输出流
     * @param data 数据
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object,java.nio.charset.Charset)
     */
    @Override
    public void encode(OutputStream outputStream, Object[] data, Charset charset) throws EncodeException {
        httpMessageEncoder.encode(outputStream, data, this.charset);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code httpMessageEncoder.encode(outputStream, data, charset)}。
     *
     * @param outputStream 输出流
     * @param data 数据
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object)
     */
    @Override
    public void encode(OutputStream outputStream, Object data) throws EncodeException {
        httpMessageEncoder.encode(outputStream, data, charset);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code httpMessageEncoder.encode(outputStream, data, charset)}。
     *
     * @param outputStream 输出流
     * @param data 数据
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object)
     */
    @Override
    public void encode(OutputStream outputStream, Object[] data) throws EncodeException {
        httpMessageEncoder.encode(outputStream, data, charset);
    }

    /**
     * 相关处理委托给 {@code charset.name}。
     *
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#contentType
     */
    @Override
    public String contentType() {
        return mediaType.getName() + ";charset=" + charset.name();
    }
}
