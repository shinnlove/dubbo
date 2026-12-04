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
package org.apache.dubbo.remoting.transport.netty4.ssl;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.Constants;

import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;

import java.net.InetSocketAddress;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslHandler;
import io.netty.handler.ssl.SslHandshakeCompletionEvent;
import io.netty.util.AttributeKey;
import io.netty.util.concurrent.Future;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;

/**
 * Netty 4 传输中的处理器。承接 {@code ChannelInboundHandlerAdapter} 的约定。
 */
public class SslClientTlsHandler extends ChannelInboundHandlerAdapter {

    /** 记录 SslClientTlsHandler 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(SslClientTlsHandler.class);

    /** 在 {@link #userEventTriggered} 中通过 {@code log} 访问的 {@code TlsHandshakeFailureLogger}。 */
    private static final TlsHandshakeFailureLogger failures = new TlsHandshakeFailureLogger(logger);

    private static final AttributeKey<SSLSession> SSL_SESSION_KEY = AttributeKey.valueOf(Constants.SSL_SESSION_KEY);
    private static final AttributeKey<Future<Channel>> HANDSHAKE =
            AttributeKey.valueOf(SslClientTlsHandler.class, "handshakeFuture");

    /** SSL上下文。 */
    private final SslContext sslContext;

    /** 在 {@link #handlerAdded} 中通过 {@code getHostString} 访问的 {@code InetSocketAddress}。 */
    private final InetSocketAddress peerAddress;

    /** 服务端名称。 */
    private final String serverName;

    private final int handshakeTimeout;

    /**
     * 将初始化委托给另一构造重载。
     *
     * @param url 本次操作使用的 URL
     */
    public SslClientTlsHandler(URL url) {
        this(
                SslContexts.buildClientSslContext(url),
                url.toInetSocketAddress(),
                (String) url.getAttribute("ssl.server-name"),
                SslContexts.handshakeTimeout(url));
    }

    /**
     * 沿用本类的构造流程，以 {@code sslContext, null} 作为委托参数。
     *
     * @param sslContext SSL上下文
     */
    public SslClientTlsHandler(SslContext sslContext) {
        this(sslContext, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code sslContext, peerAddress, null} 作为委托参数。
     *
     * @param sslContext SSL上下文
     */
    public SslClientTlsHandler(SslContext sslContext, InetSocketAddress peerAddress) {
        this(sslContext, peerAddress, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code sslContext, peerAddress, serverName, 10000} 作为委托参数。
     *
     * @param sslContext SSL上下文
     * @param serverName 服务端名称
     */
    public SslClientTlsHandler(SslContext sslContext, InetSocketAddress peerAddress, String serverName) {
        this(sslContext, peerAddress, serverName, 10000);
    }

    /**
     * 新建并返回 {@code SslClientTlsHandler}。
     *
     * @param sslContext SSL上下文
     * @param url 本次操作使用的 URL
     */
    public static SslClientTlsHandler forUrl(SslContext sslContext, InetSocketAddress peerAddress, URL url) {
        return new SslClientTlsHandler(
                sslContext,
                peerAddress,
                (String) url.getAttribute("ssl.server-name"),
                SslContexts.handshakeTimeout(url));
    }

    /**
     * 构造时保存SSL上下文、{@code peerAddress}、服务端名称。
     *
     * @param sslContext SSL上下文
     * @param serverName 服务端名称
     */
    private SslClientTlsHandler(
            SslContext sslContext, InetSocketAddress peerAddress, String serverName, int handshakeTimeout) {
        this.sslContext = sslContext;
        this.peerAddress = peerAddress;
        this.serverName = serverName;
        this.handshakeTimeout = handshakeTimeout;
    }

    /**
     * 相关处理委托给 {@code handler.setHandshakeTimeoutMillis}。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void handlerAdded(ChannelHandlerContext ctx) {
        String peerHost = serverName;
        if (peerHost == null || peerHost.isEmpty()) {
            peerHost = peerAddress == null ? null : peerAddress.getHostString();
        }
        SSLEngine sslEngine = peerHost == null
                ? sslContext.newEngine(ctx.alloc())
                : sslContext.newEngine(ctx.alloc(), peerHost, peerAddress == null ? -1 : peerAddress.getPort());
        SslHandler handler = new SslHandler(sslEngine, false);
        handler.setHandshakeTimeoutMillis(handshakeTimeout);
        ctx.channel().attr(HANDSHAKE).set(handler.handshakeFuture());
        ctx.pipeline().addAfter(ctx.name(), null, handler);
    }

    /**
     * {@code handshake}有值时返回 {@code handshake}。相关处理委托给 {@code channel.attr}。
     *
     * @param channel 通道
     * @return 供调用者观察完成状态的 Future
     */
    public static Future<Channel> handshakeFuture(Channel channel) {
        Future<Channel> handshake = channel.attr(HANDSHAKE).get();
        if (handshake != null) {
            return handshake;
        }
        SslHandler handler = channel.pipeline().get(SslHandler.class);
        return handler == null ? null : handler.handshakeFuture();
    }

    /**
     * 执行期间关闭 {@code ctx}。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof SslHandshakeCompletionEvent) {
            SslHandshakeCompletionEvent handshakeEvent = (SslHandshakeCompletionEvent) evt;
            if (handshakeEvent.isSuccess()) {
                SSLSession session =
                        ctx.pipeline().get(SslHandler.class).engine().getSession();
                logger.info("TLS negotiation succeed with: " + session.getPeerHost());
                ctx.pipeline().remove(this);
                ctx.channel().attr(SSL_SESSION_KEY).set(session);
            } else {
                failures.log(INTERNAL_ERROR, "TLS client handshake failed", handshakeEvent.cause());
                ctx.fireExceptionCaught(handshakeEvent.cause());
                ctx.close();
            }
        }
    }
}
