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

import org.apache.dubbo.remoting.http12.exception.DecodeException;
import org.apache.dubbo.remoting.http12.message.HttpMessageDecoder;
import org.apache.dubbo.remoting.http12.message.MediaType;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.Charset;

/**
 * Triple 协议调用中的包装器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.HttpMessageDecoder} 的约定。
 */
public final class HttpMessageDecoderWrapper implements HttpMessageDecoder {

    /** 字符集。 */
    private final Charset charset;

    /** HTTP消息解码器。 */
    private final HttpMessageDecoder httpMessageDecoder;

    /**
     * 构造时保存字符集、HTTP消息解码器。
     *
     * @param charset 字符集
     * @param httpMessageDecoder HTTP消息解码器
     */
    public HttpMessageDecoderWrapper(Charset charset, HttpMessageDecoder httpMessageDecoder) {
        this.charset = charset;
        this.httpMessageDecoder = httpMessageDecoder;
    }

    /**
     * 检查当前状态。判定条件为 {@code httpMessageDecoder.supports(mediaType)}。
     *
     * @param mediaType 媒体类型
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#supports
     */
    @Override
    public boolean supports(String mediaType) {
        return httpMessageDecoder.supports(mediaType);
    }

    /**
     * 结果取自 {@code httpMessageDecoder.decode(inputStream, targetType, this.charset)}。
     *
     * @param inputStream 输入流
     * @param targetType 目标类型
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class,java.nio.charset.Charset)
     */
    @Override
    public Object decode(InputStream inputStream, Class<?> targetType, Charset charset) throws DecodeException {
        return httpMessageDecoder.decode(inputStream, targetType, this.charset);
    }

    /**
     * 结果取自 {@code httpMessageDecoder.decode(inputStream, targetType, this.charset)}。
     *
     * @param inputStream 输入流
     * @param targetType 目标类型
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,java.lang.reflect.Type,java.nio.charset.Charset)
     */
    @Override
    public Object decode(InputStream inputStream, Type targetType, Charset charset) throws DecodeException {
        return httpMessageDecoder.decode(inputStream, targetType, this.charset);
    }

    /**
     * 结果取自 {@code httpMessageDecoder.decode(inputStream, targetTypes, this.charset)}。
     *
     * @param inputStream 输入流
     * @param targetTypes 目标类型集合
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class,java.nio.charset.Charset)
     */
    @Override
    public Object[] decode(InputStream inputStream, Class<?>[] targetTypes, Charset charset) throws DecodeException {
        return httpMessageDecoder.decode(inputStream, targetTypes, this.charset);
    }

    /**
     * 结果取自 {@code httpMessageDecoder.decode(inputStream, targetType, charset)}。
     *
     * @param inputStream 输入流
     * @param targetType 目标类型
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class)
     */
    @Override
    public Object decode(InputStream inputStream, Class<?> targetType) throws DecodeException {
        return httpMessageDecoder.decode(inputStream, targetType, charset);
    }

    /**
     * 结果取自 {@code httpMessageDecoder.decode(inputStream, targetType, charset)}。
     *
     * @param inputStream 输入流
     * @param targetType 目标类型
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,java.lang.reflect.Type)
     */
    @Override
    public Object decode(InputStream inputStream, Type targetType) throws DecodeException {
        return httpMessageDecoder.decode(inputStream, targetType, charset);
    }

    /**
     * 结果取自 {@code httpMessageDecoder.decode(inputStream, targetTypes, charset)}。
     *
     * @param inputStream 输入流
     * @param targetTypes 目标类型集合
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class)
     */
    @Override
    public Object[] decode(InputStream inputStream, Class<?>[] targetTypes) throws DecodeException {
        return httpMessageDecoder.decode(inputStream, targetTypes, charset);
    }

    /**
     * 结果取自 {@code httpMessageDecoder.mediaType()}。
     *
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#mediaType
     */
    @Override
    public MediaType mediaType() {
        return httpMessageDecoder.mediaType();
    }
}
