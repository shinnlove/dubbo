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
package org.apache.dubbo.rpc.protocol.tri.rest;

import org.apache.dubbo.common.io.StreamUtils;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.exception.DecodeException;
import org.apache.dubbo.remoting.http12.exception.EncodeException;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.message.HttpMessageDecoder;
import org.apache.dubbo.remoting.http12.message.HttpMessageEncoder;
import org.apache.dubbo.remoting.http12.message.MediaType;
import org.apache.dubbo.rpc.protocol.tri.rest.argument.ArgumentResolver;
import org.apache.dubbo.rpc.protocol.tri.rest.argument.TypeConverter;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.Optional;

/**
 * Triple 协议调用中的编解码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.HttpMessageDecoder} 的约定。
 */
public final class RestHttpMessageCodec implements HttpMessageDecoder, HttpMessageEncoder {

    private static final Object[] EMPTY_ARGS = new Object[0];

    /** 请求。 */
    private final HttpRequest request;

    /** 响应。 */
    private final HttpResponse response;

    /** 参数集合。 */
    private final ParameterMeta[] parameters;

    /** 实参解析器。 */
    private final ArgumentResolver argumentResolver;

    /** 类型转换器。 */
    private final TypeConverter typeConverter;

    /** 消息编码器。保存 {@link #getMessageEncoder} 返回的值。 */
    private final HttpMessageEncoder messageEncoder;

    /** 字符集。 */
    private final Charset charset;

    /**
     * 构造时保存请求、响应、参数集合。
     */
    public RestHttpMessageCodec(
            HttpRequest request,
            HttpResponse response,
            ParameterMeta[] parameters,
            ArgumentResolver argumentResolver,
            TypeConverter typeConverter,
            HttpMessageEncoder messageEncoder) {
        this.request = request;
        this.response = response;
        this.parameters = parameters;
        this.argumentResolver = argumentResolver;
        this.typeConverter = typeConverter;
        this.messageEncoder = messageEncoder;
        charset = request.charsetOrDefault();
    }

    /**
     * 读取消息编码器。
     *
     * @return 消息编码器
     */
    public HttpMessageEncoder getMessageEncoder() {
        return messageEncoder;
    }

    @Override
    public Object decode(InputStream inputStream, Class<?> targetType, Charset charset) throws DecodeException {
        return decode(inputStream, new Class<?>[] {targetType}, charset);
    }

    /**
     * {@code len == 0} 成立时返回 {@code EMPTY_ARGS}。
     * 其中解码输入流的步骤交给 {@link #decodeInputStream}。
     *
     * @param inputStream 输入流
     * @param targetTypes 目标类型集合
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class,java.nio.charset.Charset)
     */
    @Override
    public Object[] decode(InputStream inputStream, Class<?>[] targetTypes, Charset charset) throws DecodeException {
        request.setInputStream(decodeInputStream(inputStream));
        ParameterMeta[] parameters = this.parameters;
        int len = parameters.length;
        if (len == 0) {
            return EMPTY_ARGS;
        }
        Object[] args = new Object[len];
        for (int i = 0; i < len; i++) {
            args[i] = argumentResolver.resolve(parameters[i], request, response);
        }
        return args;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code encode(os, data)}。
     *
     * @param data 数据
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object,java.nio.charset.Charset)
     */
    @Override
    public void encode(OutputStream os, Object data, Charset charset) throws EncodeException {
        encode(os, data);
    }

    /**
     * 解码输入流。
     * {@code is.getClass() == ByteArrayInputStream.class} 成立时返回 {@code is}。
     */
    private InputStream decodeInputStream(InputStream is) {
        if (is.getClass() == ByteArrayInputStream.class) {
            return is;
        }
        try {
            byte[] bytes = new byte[is.available()];
            is.read(bytes);
            return new ByteArrayInputStream(bytes);
        } catch (IOException e) {
            throw new DecodeException(e);
        }
    }

    /**
     * 相关处理委托给 {@code os.write}。
     *
     * @param data 数据
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object)
     */
    @Override
    public void encode(OutputStream os, Object data) throws EncodeException {
        if (data != null) {
            Class<?> type = data.getClass();
            if (type == Optional.class) {
                encode(os, ((Optional<?>) data).orElse(null));
                return;
            }
            try {
                if (type == byte[].class) {
                    os.write((byte[]) data);
                    return;
                }
                if (type == ByteArrayOutputStream.class) {
                    ((ByteArrayOutputStream) data).writeTo(os);
                    return;
                }
                if (data instanceof InputStream) {
                    try (InputStream is = (InputStream) data) {
                        StreamUtils.copy(is, os);
                    }
                    return;
                }
                if (messageEncoder.mediaType().isPureText() && type != String.class) {
                    data = typeConverter.convert(data, String.class);
                }
            } catch (HttpStatusException e) {
                throw e;
            } catch (Exception e) {
                throw new EncodeException(e);
            }
        }
        messageEncoder.encode(os, data, charset);
    }

    /**
     * 结果取自 {@code messageEncoder.mediaType()}。
     *
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#mediaType
     */
    @Override
    public MediaType mediaType() {
        return messageEncoder.mediaType();
    }

    /**
     * 相关处理委托给 {@code response.contentType}。
     *
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#contentType
     */
    @Override
    public String contentType() {
        String contentType = response.contentType();
        return contentType == null ? messageEncoder.contentType() : contentType;
    }
}
