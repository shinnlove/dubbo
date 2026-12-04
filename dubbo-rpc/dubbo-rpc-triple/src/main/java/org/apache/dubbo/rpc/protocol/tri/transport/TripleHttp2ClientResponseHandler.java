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
package org.apache.dubbo.rpc.protocol.tri.transport;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.TriRpcStatus;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http2.Http2DataFrame;
import io.netty.handler.codec.http2.Http2Error;
import io.netty.handler.codec.http2.Http2GoAwayFrame;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.Http2ResetFrame;
import io.netty.handler.codec.http2.Http2StreamFrame;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_SERIALIZE_TRIPLE;

/**
 * Triple 协议调用中的处理器。承接 {@code SimpleChannelInboundHandler} 的约定。
 */
public final class TripleHttp2ClientResponseHandler extends SimpleChannelInboundHandler<Http2StreamFrame> {

    /** 记录 TripleHttp2ClientResponseHandler 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(TripleHttp2ClientResponseHandler.class);

    /** 传输监听器。 */
    private final H2TransportListener transportListener;

    /**
     * 构造时保存传输监听器。
     *
     * @param listener 监听器
     */
    public TripleHttp2ClientResponseHandler(H2TransportListener listener) {
        super(false);
        this.transportListener = listener;
    }

    /**
     * 内部调用 {@link #onResetRead}。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        super.userEventTriggered(ctx, evt);
        if (evt instanceof Http2GoAwayFrame) {
            Http2GoAwayFrame event = (Http2GoAwayFrame) evt;
            ctx.close();
            LOGGER.debug(
                    "Event triggered, event name is: " + event.name() + ", last stream id is: " + event.lastStreamId());
        } else if (evt instanceof Http2ResetFrame) {
            onResetRead(ctx, (Http2ResetFrame) evt);
        }
    }

    /**
     * 相关处理委托给 {@code transportListener.onHeader}。
     *
     * @param ctx 当前上下文
     * @param msg 消息
     */
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Http2StreamFrame msg) throws Exception {
        if (msg instanceof Http2HeadersFrame) {
            final Http2HeadersFrame headers = (Http2HeadersFrame) msg;
            transportListener.onHeader(headers.headers(), headers.isEndStream());
        } else if (msg instanceof Http2DataFrame) {
            final Http2DataFrame data = (Http2DataFrame) msg;
            transportListener.onData(data.content(), data.isEndStream());
        } else {
            super.channelRead(ctx, msg);
        }
    }

    /**
     * 相关处理委托给 {@code transportListener.cancelByRemote}。
     *
     * @param ctx 当前上下文
     */
    private void onResetRead(ChannelHandlerContext ctx, Http2ResetFrame resetFrame) {
        LOGGER.warn(
                PROTOCOL_FAILED_SERIALIZE_TRIPLE,
                "",
                "",
                "Triple Client received remote reset errorCode=" + resetFrame.errorCode());
        transportListener.cancelByRemote(resetFrame.errorCode());
        ctx.close();
    }

    /**
     * 处理底层通道失效的事件。执行期间关闭 {@code ctx}。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        transportListener.onClose();
        ctx.close();
    }

    /**
     * 处理通道流水线传入的异常。相关处理委托给 {@code transportListener.cancelByRemote}。
     *
     * @param ctx 当前上下文
     * @param cause 异常原因
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        final TriRpcStatus status = TriRpcStatus.INTERNAL.withCause(cause);
        LOGGER.warn(
                PROTOCOL_FAILED_SERIALIZE_TRIPLE,
                "",
                "",
                "Meet Exception on ClientResponseHandler, status code is: " + status.code,
                cause);
        transportListener.cancelByRemote(Http2Error.INTERNAL_ERROR.code());
        ctx.close();
    }

    /**
     * 相关处理委托给 {@code transportListener.onWritabilityChanged}。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void channelWritabilityChanged(ChannelHandlerContext ctx) throws Exception {
        // Notify the transport listener when writability changes
        // This enables application-level backpressure via isReady/onReadyHandler
        transportListener.onWritabilityChanged();
        super.channelWritabilityChanged(ctx);
    }
}
