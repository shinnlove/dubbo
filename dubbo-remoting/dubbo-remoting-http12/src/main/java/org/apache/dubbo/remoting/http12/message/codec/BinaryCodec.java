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
import org.apache.dubbo.remoting.http12.exception.DecodeException;
import org.apache.dubbo.remoting.http12.exception.EncodeException;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.message.HttpMessageCodec;
import org.apache.dubbo.remoting.http12.message.MediaType;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;

/**
 * HTTP 消息与传输中的编解码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.HttpMessageCodec} 的约定。
 */
public class BinaryCodec implements HttpMessageCodec {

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
            if (data instanceof byte[]) {
                os.write((byte[]) data);
                return;
            }
        } catch (IOException e) {
            throw new EncodeException(e);
        }
        throw new EncodeException("'application/octet-stream' media-type only supports byte[] return type.");
    }

    /**
     * 相关处理委托给 {@code StreamUtils.readBytes}。
     *
     * @param targetType 目标类型
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class,java.nio.charset.Charset)
     */
    @Override
    public Object decode(InputStream is, Class<?> targetType, Charset charset) throws DecodeException {
        try {
            return StreamUtils.readBytes(is);
        } catch (HttpStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new DecodeException(e);
        }
    }

    /**
     * 返回路径中使用 {@code MediaType.APPLICATION_OCTET_STREAM} 作为结果。
     *
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#mediaType
     */
    @Override
    public MediaType mediaType() {
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}
