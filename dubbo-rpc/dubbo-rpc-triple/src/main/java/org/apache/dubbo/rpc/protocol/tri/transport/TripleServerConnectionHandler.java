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
import org.apache.dubbo.remoting.event.ReadOnlyEvent;

import java.io.IOException;
import java.net.SocketException;
import java.util.HashSet;
import java.util.Set;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http2.DefaultHttp2ResetFrame;
import io.netty.handler.codec.http2.Http2ChannelDuplexHandler;
import io.netty.handler.codec.http2.Http2Error;
import io.netty.handler.codec.http2.Http2GoAwayFrame;
import io.netty.handler.codec.http2.Http2PingFrame;
import io.netty.util.ReferenceCountUtil;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_RESPONSE;
import static org.apache.dubbo.rpc.protocol.tri.transport.GracefulShutdown.GRACEFUL_SHUTDOWN_PING;

/**
 * Triple 协议调用中的处理器。承接 {@code Http2ChannelDuplexHandler} 的约定。
 */
public class TripleServerConnectionHandler extends Http2ChannelDuplexHandler {
    /** 记录 TripleServerConnectionHandler 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(TripleServerConnectionHandler.class);
    // Some exceptions are not very useful and add too much noise to the log
    private static final Set<String> QUIET_EXCEPTIONS = new HashSet<>();
    private static final Set<Class<?>> QUIET_EXCEPTIONS_CLASS = new HashSet<>();

    static {
        QUIET_EXCEPTIONS.add("NativeIoException");
        QUIET_EXCEPTIONS_CLASS.add(IOException.class);
        QUIET_EXCEPTIONS_CLASS.add(SocketException.class);
    }

    /** 在 {@link #channelRead} 中通过 {@code secondGoAwayAndClose} 访问的 {@code GracefulShutdown}。 */
    private GracefulShutdown gracefulShutdown;

    /**
     * 相关处理委托给 {@code ReferenceCountUtil.release}。
     *
     * @param ctx 当前上下文
     * @param msg 消息
     */
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof Http2PingFrame) {
            if (((Http2PingFrame) msg).content() == GRACEFUL_SHUTDOWN_PING) {
                if (gracefulShutdown == null) {
                    // this should never happen
                    logger.warn(
                            PROTOCOL_FAILED_RESPONSE,
                            "",
                            "",
                            "Received GRACEFUL_SHUTDOWN_PING Ack but gracefulShutdown is null");
                } else {
                    gracefulShutdown.secondGoAwayAndClose(ctx);
                }
            }
        } else if (msg instanceof Http2GoAwayFrame) {
            ReferenceCountUtil.release(msg);
        } else {
            super.channelRead(ctx, msg);
        }
    }

    /**
     * 处理底层通道失效的事件。相关处理委托给 {@code super.channelInactive}。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);
        // reset all active stream on connection close
        forEachActiveStream(stream -> {
            // ignore remote side close
            if (!stream.state().remoteSideOpen()) {
                return true;
            }
            DefaultHttp2ResetFrame resetFrame = new DefaultHttp2ResetFrame(Http2Error.NO_ERROR).stream(stream);
            ctx.fireChannelRead(resetFrame);
            return true;
        });
    }

    /**
     * {@code QUIET_EXCEPTIONS_CLASS.contains(t.getClass())} 成立时返回 {@code true}。
     * 相关处理委托给 {@code QUIET_EXCEPTIONS_CLASS.contains}。
     *
     * @return 条件是否成立
     */
    private boolean isQuiteException(Throwable t) {
        if (QUIET_EXCEPTIONS_CLASS.contains(t.getClass())) {
            return true;
        }
        return QUIET_EXCEPTIONS.contains(t.getClass().getSimpleName());
    }

    /**
     * 相关处理委托给 {@code GracefulShutdown.sendGoAwayFrame}。
     *
     * Handle user events triggered on the channel.
     * <p>
     * This method specifically handles {@link ReadOnlyEvent} for graceful shutdown:
     * </p>
     * <ul>
     *   <li>When a {@link ReadOnlyEvent} is received, send a GOAWAY frame to the client
     *       indicating that the server is entering read-only mode and will not accept new streams.</li>
     *   <li>Other events are delegated to the superclass handler.</li>
     * </ul>
     * <p>
     * Note: Unlike the full graceful shutdown process (triggered by {@code close()}),
     * the ReadOnlyEvent only sends a GOAWAY frame without closing the connection.
     * This allows existing streams to complete while preventing new streams.
     * </p>
     *
     * @param ctx the channel handler context
     * @param evt the user event
     * @throws Exception if an error occurs during event handling
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof ReadOnlyEvent) {
            GracefulShutdown.sendGoAwayFrame(ctx);
            if (logger.isDebugEnabled()) {
                logger.debug("Sent GOAWAY frame for graceful shutdown (ReadOnlyEvent) on channel: " + ctx.channel());
            }
            return;
        }
        super.userEventTriggered(ctx, evt);
    }

    /**
     * 处理通道流水线传入的异常。内部调用 {@link #isQuiteException}。
     *
     * @param ctx 当前上下文
     * @param cause 异常原因
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        // this may be change in future follow https://github.com/apache/dubbo/pull/8644
        if (isQuiteException(cause)) {
            if (logger.isDebugEnabled()) {
                logger.debug(String.format("Channel:%s Error", ctx.channel()), cause);
            }
        } else {
            logger.warn(PROTOCOL_FAILED_RESPONSE, "", "", String.format("Channel:%s Error", ctx.channel()), cause);
        }
        ctx.close();
    }

    /**
     * 相关处理委托给 {@code gracefulShutdown.gracefulShutdown}。
     *
     * @param ctx 当前上下文
     * @param promise 异步写入凭据
     */
    @Override
    public void close(ChannelHandlerContext ctx, ChannelPromise promise) throws Exception {
        if (gracefulShutdown == null) {
            gracefulShutdown = new GracefulShutdown(ctx, "app_requested", promise);
        }
        gracefulShutdown.gracefulShutdown();
    }
}
