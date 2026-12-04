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
import org.apache.dubbo.common.ssl.AuthPolicy;
import org.apache.dubbo.common.ssl.ProviderCert;
import org.apache.dubbo.remoting.Constants;

import javax.net.ssl.SSLSession;

import java.util.List;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslHandler;
import io.netty.handler.ssl.SslHandshakeCompletionEvent;
import io.netty.util.AttributeKey;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;

/**
 * Netty 4 传输中的处理器。承接 {@code ByteToMessageDecoder} 的约定。
 */
public class SslServerTlsHandler extends ByteToMessageDecoder {
    /** 记录 SslServerTlsHandler 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(SslServerTlsHandler.class);

    /** 在 {@link #exceptionCaught} 中通过 {@code log} 访问的 {@code TlsHandshakeFailureLogger}。 */
    private static final TlsHandshakeFailureLogger failures = new TlsHandshakeFailureLogger(logger);

    private final URL url;

    private final boolean sslDetected;
    private static final AttributeKey<SSLSession> SSL_SESSION_KEY = AttributeKey.valueOf(Constants.SSL_SESSION_KEY);

    /**
     * 构造时保存URL。
     *
     * @param url 本次操作使用的 URL
     */
    public SslServerTlsHandler(URL url) {
        this.url = url;
        this.sslDetected = false;
    }

    /**
     * 构造时保存URL、{@code sslDetected}。
     *
     * @param url 本次操作使用的 URL
     */
    public SslServerTlsHandler(URL url, boolean sslDetected) {
        this.url = url;
        this.sslDetected = sslDetected;
    }

    /**
     * 处理通道流水线传入的异常。执行期间关闭 {@code ctx}。
     *
     * @param ctx 当前上下文
     * @param cause 异常原因
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        failures.log(INTERNAL_ERROR, "TLS server negotiation failed", cause);
        ctx.fireExceptionCaught(cause);
        ctx.close();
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
                // Remove after handshake success.
                ctx.pipeline().remove(this);
                ctx.channel().attr(SSL_SESSION_KEY).set(session);
            } else {
                failures.log(INTERNAL_ERROR, "TLS server handshake failed", handshakeEvent.cause());
                ctx.close();
            }
        }
        super.userEventTriggered(ctx, evt);
    }

    /**
     * {@code byteBuf.readableBytes() < 5} 成立时直接结束处理。
     * 其中判断SSL条件是否成立的步骤交给 {@link #isSsl}。
     *
     * @param channelHandlerContext 通道处理器上下文
     * @param byteBuf 字节缓冲区
     * @param list 列表
     */
    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list)
            throws Exception {
        // Will use the first five bytes to detect a protocol.
        if (byteBuf.readableBytes() < 5) {
            return;
        }

        if (sslDetected) {
            return;
        }

        ProviderCert providerConnectionConfig = SslContexts.getServerCertificate(
                url, channelHandlerContext.channel().remoteAddress());

        if (providerConnectionConfig == null) {
            channelHandlerContext.pipeline().remove(this);
            return;
        }

        if (!providerConnectionConfig.isTlsEnabled()) {
            if (isSsl(byteBuf)) {
                channelHandlerContext.close();
            } else {
                channelHandlerContext.pipeline().remove(this);
            }
            return;
        }

        if (isSsl(byteBuf)) {
            SslContext sslContext = SslContexts.buildServerSslContext(url, providerConnectionConfig);
            enableSsl(channelHandlerContext, sslContext);
            return;
        }

        if (providerConnectionConfig.getAuthPolicy() == AuthPolicy.NONE) {
            channelHandlerContext.pipeline().remove(this);
            return;
        }

        logger.error(INTERNAL_ERROR, "", "", "TLS negotiation failed when trying to accept new connection.");
        channelHandlerContext.close();
    }

    /**
     * 判断SSL条件是否成立。判定条件为 {@code SslHandler.isEncrypted(buf)}。
     *
     * @param buf 缓冲区
     * @return 条件是否成立
     */
    private boolean isSsl(ByteBuf buf) {
        return SslHandler.isEncrypted(buf);
    }

    /**
     * 启用SSL。相关处理委托给 {@code p.addAfter}。
     *
     * @param ctx 当前上下文
     * @param sslContext SSL上下文
     */
    private void enableSsl(ChannelHandlerContext ctx, SslContext sslContext) {
        ChannelPipeline p = ctx.pipeline();
        p.addAfter(ctx.name(), null, SslContexts.newServerSslHandler(url, sslContext, ctx.alloc()));
        p.addLast("unificationA", new SslServerTlsHandler(url, true));
        p.remove(this);
    }
}
