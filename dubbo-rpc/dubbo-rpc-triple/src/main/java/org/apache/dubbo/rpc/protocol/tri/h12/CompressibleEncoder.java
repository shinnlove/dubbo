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
import org.apache.dubbo.rpc.protocol.tri.compressor.Compressor;

import java.io.OutputStream;
import java.nio.charset.Charset;

/**
 * Triple 协议调用中的编码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.HttpMessageEncoder} 的约定。
 */
public class CompressibleEncoder implements HttpMessageEncoder {

    /** 委托对象。 */
    private final HttpMessageEncoder delegate;

    /** 压缩器。由 {@link #setCompressor} 更新的状态。 */
    private Compressor compressor = Compressor.NONE;

    /**
     * 构造时保存委托对象。
     *
     * @param delegate 委托对象
     */
    public CompressibleEncoder(HttpMessageEncoder delegate) {
        this.delegate = delegate;
    }

    /**
     * 设置压缩器。
     *
     * @param compressor 压缩器
     */
    public void setCompressor(Compressor compressor) {
        this.compressor = compressor;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code delegate.encode(compressor.decorate(outputStream), data, charset)}。
     *
     * @param outputStream 输出流
     * @param data 数据
     * @param charset 字符集
     */
    public void encode(OutputStream outputStream, Object data, Charset charset) throws EncodeException {
        delegate.encode(compressor.decorate(outputStream), data, charset);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code delegate.encode(outputStream, data, charset)}。
     *
     * @param outputStream 输出流
     * @param data 数据
     * @param charset 字符集
     */
    public void encode(OutputStream outputStream, Object[] data, Charset charset) throws EncodeException {
        delegate.encode(outputStream, data, charset);
    }

    /**
     * 结果取自 {@code delegate.mediaType()}。
     *
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#mediaType
     */
    @Override
    public MediaType mediaType() {
        return delegate.mediaType();
    }
}
