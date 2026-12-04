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
package org.apache.dubbo.remoting.http12.message.codec;

import org.apache.dubbo.common.io.StreamUtils;
import org.apache.dubbo.remoting.http12.HttpJsonUtils;
import org.apache.dubbo.remoting.http12.exception.DecodeException;
import org.apache.dubbo.remoting.http12.exception.EncodeException;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.message.HttpMessageCodec;
import org.apache.dubbo.remoting.http12.message.MediaType;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;

/**
 * HTTP 消息与传输中的编解码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.HttpMessageCodec} 的约定。
 */
public final class PlainTextCodec implements HttpMessageCodec {

    public static final PlainTextCodec INSTANCE = new PlainTextCodec();

    /** HTTPJSON工具。 */
    private final HttpJsonUtils httpJsonUtils;

    /**
     * 沿用本类的构造流程，以 {@code FrameworkModel.defaultModel()} 作为委托参数。
     */
    private PlainTextCodec() {
        this(FrameworkModel.defaultModel());
    }

    /**
     * 使用框架作用域模型 创建 {@code PlainTextCodec}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public PlainTextCodec(FrameworkModel frameworkModel) {
        httpJsonUtils = frameworkModel.getBeanFactory().getOrRegisterBean(HttpJsonUtils.class);
    }

    /**
     * 数据为空时直接结束处理。相关处理委托给 {@code os.write}。
     *
     * @param data 数据
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object,java.nio.charset.Charset)
     */
    @Override
    public void encode(OutputStream os, Object data, Charset charset) throws EncodeException {
        if (data == null) {
            return;
        }
        try {
            if (data instanceof CharSequence) {
                os.write((data.toString()).getBytes(charset));
                return;
            }
            os.write(httpJsonUtils.toJson(data).getBytes(charset));
        } catch (HttpStatusException e) {
            throw e;
        } catch (Throwable t) {
            throw new EncodeException("Error encoding plain text", t);
        }
    }

    /**
     * 返回路径中使用 {@code StreamUtils.toString(is, charset)} 作为结果。
     *
     * @param targetType 目标类型
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class,java.nio.charset.Charset)
     */
    @Override
    public Object decode(InputStream is, Class<?> targetType, Charset charset) throws DecodeException {
        try {
            if (targetType == String.class) {
                return StreamUtils.toString(is, charset);
            }
        } catch (HttpStatusException e) {
            throw e;
        } catch (Throwable t) {
            throw new EncodeException("Error decoding plain text", t);
        }
        throw new DecodeException("'text/plain' media-type only supports String as method param.");
    }

    /**
     * 返回路径中使用 {@code MediaType.TEXT_PLAIN} 作为结果。
     *
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#mediaType
     */
    @Override
    public MediaType mediaType() {
        return MediaType.TEXT_PLAIN;
    }
}
