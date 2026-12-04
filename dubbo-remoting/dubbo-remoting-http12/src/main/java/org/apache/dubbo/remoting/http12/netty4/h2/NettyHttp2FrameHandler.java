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
package org.apache.dubbo.remoting.http12.netty4.h2;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.http12.HttpStatus;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2Header;
import org.apache.dubbo.remoting.http12.h2.Http2InputMessage;
import org.apache.dubbo.remoting.http12.h2.Http2TransportListener;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http2.Http2ResetFrame;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_RESPONSE;

/**
 * HTTP 消息与传输中的处理器。承接 {@code ChannelDuplexHandler} 的约定。
 */
public class NettyHttp2FrameHandler extends ChannelDuplexHandler {

    /** 记录 NettyHttp2FrameHandler 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(NettyHttp2FrameHandler.class);

    /** 在 {@link #exceptionCaught} 中通过 {@code writeResetFrame} 访问的 {@code H2StreamChannel}。 */
    private final H2StreamChannel h2StreamChannel;

    /** 传输监听器。 */
    private final Http2TransportListener transportListener;

    /**
     * 构造时保存{@code h2StreamChannel}、传输监听器。
     *
     * @param transportListener 传输监听器
     */
    public NettyHttp2FrameHandler(H2StreamChannel h2StreamChannel, Http2TransportListener transportListener) {
        this.h2StreamChannel = h2StreamChannel;
        this.transportListener = transportListener;
    }

    /**
     * 相关处理委托给 {@code transportListener.onMetadata}。
     *
     * @param ctx 当前上下文
     * @param msg 消息
     */
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof Http2Header) {
            transportListener.onMetadata((Http2Header) msg);
        } else if (msg instanceof Http2InputMessage) {
            transportListener.onData((Http2InputMessage) msg);
        } else {
            super.channelRead(ctx, msg);
        }
    }

    /**
     * 相关处理委托给 {@code transportListener.cancelByRemote}。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        // reset frame
        if (evt instanceof Http2ResetFrame) {
            long errorCode = ((Http2ResetFrame) evt).errorCode();
            transportListener.cancelByRemote(errorCode);
        } else {
            super.userEventTriggered(ctx, evt);
        }
    }

    /**
     * 处理通道流水线传入的异常。相关处理委托给 {@code h2StreamChannel.writeResetFrame}。
     *
     * @param ctx 当前上下文
     * @param cause 异常原因
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        if (LOGGER.isWarnEnabled()) {
            LOGGER.warn(PROTOCOL_FAILED_RESPONSE, "", "", "Exception in processing triple message", cause);
        }
        int statusCode = HttpStatus.INTERNAL_SERVER_ERROR.getCode();
        if (cause instanceof HttpStatusException) {
            statusCode = ((HttpStatusException) cause).getStatusCode();
        }
        h2StreamChannel.writeResetFrame(statusCode);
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
