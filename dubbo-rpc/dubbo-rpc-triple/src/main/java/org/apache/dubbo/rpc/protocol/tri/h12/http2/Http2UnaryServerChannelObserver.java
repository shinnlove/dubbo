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
package org.apache.dubbo.rpc.protocol.tri.h12.http2;

import org.apache.dubbo.common.logger.FluentLogger;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpOutputMessage;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2MetadataFrame;
import org.apache.dubbo.remoting.http12.netty4.NettyHttpHeaders;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.TripleProtocol;
import org.apache.dubbo.rpc.protocol.tri.stream.StreamUtils;

import io.netty.handler.codec.http2.DefaultHttp2Headers;

/**
 * Triple 协议调用中的 {@code Http2UnaryServerChannelObserver}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.http2.Http2StreamServerChannelObserver} 的约定。
 * 主要处理入口为 {@code encodeHttpOutputMessage}。
 */
public class Http2UnaryServerChannelObserver extends Http2StreamServerChannelObserver {

    /** 记录 Http2UnaryServerChannelObserver 的运行日志。 */
    private static final FluentLogger LOGGER = FluentLogger.of(Http2UnaryServerChannelObserver.class);

    /**
     * 将 {@code frameworkModel, h2StreamChannel} 传给父类构造器。
     *
     * @param frameworkModel 框架作用域模型
     */
    public Http2UnaryServerChannelObserver(FrameworkModel frameworkModel, H2StreamChannel h2StreamChannel) {
        super(frameworkModel, h2StreamChannel);
    }

    /**
     * 处理下一项。内部调用 {@link #customizeTrailers}。
     *
     * @param data 数据
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#doOnNext
     */
    @Override
    protected void doOnNext(Object data) throws Throwable {
        int statusCode = resolveStatusCode(data);
        HttpOutputMessage message = buildMessage(statusCode, data);
        HttpMetadata metadata = buildMetadata(statusCode, data, null, message);
        customizeTrailers(metadata.headers(), null);
        sendMetadata(metadata);
        sendMessage(message);
    }

    /**
     * 处理错误。其中编码HTTP输出消息的步骤交给 {@link #encodeHttpOutputMessage}。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#doOnError
     */
    @Override
    protected void doOnError(Throwable throwable) throws Throwable {
        int statusCode = resolveErrorStatusCode(throwable);
        Object data = buildErrorResponse(statusCode, throwable);
        HttpOutputMessage message;
        try {
            message = buildMessage(statusCode, data);
        } catch (Throwable t) {
            LOGGER.internalError("Failed to build message", t);
            message = encodeHttpOutputMessage(data);
        }
        HttpMetadata metadata = buildMetadata(statusCode, data, throwable, message);
        customizeTrailers(metadata.headers(), throwable);
        sendMetadata(metadata);
        sendMessage(message);
    }

    /**
     * 相关处理委托给 {@code StreamUtils.putHeaders}。
     *
     * @param headers 首部集合
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#customizeTrailers
     */
    @Override
    protected void customizeTrailers(HttpHeaders headers, Throwable throwable) {
        StreamUtils.putHeaders(headers, getResponseAttachments(), TripleProtocol.CONVERT_NO_LOWER_HEADER);
        super.customizeTrailers(headers, throwable);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#doOnCompleted
     */
    @Override
    protected void doOnCompleted(Throwable throwable) {}

    /**
     * 编码HTTP输出消息。结果取自 {@code getHttpChannel().newOutputMessage(true)}。
     *
     * @param data 数据
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#encodeHttpOutputMessage
     */
    @Override
    protected HttpOutputMessage encodeHttpOutputMessage(Object data) {
        return getHttpChannel().newOutputMessage(true);
    }

    /**
     * 新建并返回 {@code Http2MetadataFrame}。编码HTTP元数据。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2ServerChannelObserver#encodeHttpMetadata
     */
    @Override
    protected HttpMetadata encodeHttpMetadata(boolean endStream) {
        return new Http2MetadataFrame(new NettyHttpHeaders<>(new DefaultHttp2Headers(false, 8)), endStream);
    }
}
