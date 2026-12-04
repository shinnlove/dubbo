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
import org.apache.dubbo.config.nested.TripleConfig;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpOutputMessage;
import org.apache.dubbo.remoting.http12.LimitedByteBufOutputStream;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2OutputMessage;
import org.apache.dubbo.remoting.http12.h2.Http2OutputMessageFrame;
import org.apache.dubbo.remoting.http12.netty4.NettyHttpChannelFutureListener;

import javax.net.ssl.SSLSession;

import java.net.SocketAddress;
import java.util.concurrent.CompletableFuture;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.handler.codec.http2.DefaultHttp2ResetFrame;
import io.netty.handler.codec.http2.Http2Connection;
import io.netty.handler.codec.http2.Http2Stream;
import io.netty.handler.codec.http2.Http2StreamChannel;
import io.netty.util.AttributeKey;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_RESPONSE;

/**
 * HTTP 消息与传输中的 {@code NettyH2StreamChannel}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h2.H2StreamChannel} 的约定。
 * 主要处理入口为 {@code writeHeader}。
 */
public class NettyH2StreamChannel implements H2StreamChannel {

    /** 记录 NettyH2StreamChannel 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(NettyH2StreamChannel.class);

    /** 在 {@link #writeHeader} 中通过 {@code write} 访问的 {@code Http2StreamChannel}。 */
    private final Http2StreamChannel http2StreamChannel;

    /** Triple配置。 */
    private final TripleConfig tripleConfig;

    /** 在 {@link #consumeBytesInEventLoop} 中通过 {@code stream} 访问的 {@code Http2Connection}。 */
    private final Http2Connection http2Connection;

    /**
     * 构造时保存{@code http2StreamChannel}、Triple配置、{@code http2Connection}。
     *
     * @param tripleConfig Triple配置
     */
    public NettyH2StreamChannel(
            Http2StreamChannel http2StreamChannel, TripleConfig tripleConfig, Http2Connection http2Connection) {
        this.http2StreamChannel = http2StreamChannel;
        this.tripleConfig = tripleConfig;
        this.http2Connection = http2Connection;
    }

    /**
     * 写入首部。相关处理委托给 {@code http2StreamChannel.write}。
     *
     * @param httpMetadata HTTP元数据
     * @see org.apache.dubbo.remoting.http12.HttpChannel#writeHeader
     */
    @Override
    public CompletableFuture<Void> writeHeader(HttpMetadata httpMetadata) {
        // WriteQueue.enqueue header frame
        NettyHttpChannelFutureListener nettyHttpChannelFutureListener = new NettyHttpChannelFutureListener();
        http2StreamChannel.write(httpMetadata).addListener(nettyHttpChannelFutureListener);
        return nettyHttpChannelFutureListener;
    }

    /**
     * 写入消息。相关处理委托给 {@code http2StreamChannel.write}。
     *
     * @param httpOutputMessage HTTP输出消息
     * @see org.apache.dubbo.remoting.http12.HttpChannel#writeMessage
     */
    @Override
    public CompletableFuture<Void> writeMessage(HttpOutputMessage httpOutputMessage) {
        NettyHttpChannelFutureListener nettyHttpChannelFutureListener = new NettyHttpChannelFutureListener();
        http2StreamChannel.write(httpOutputMessage).addListener(nettyHttpChannelFutureListener);
        return nettyHttpChannelFutureListener;
    }

    /**
     * 新建输出消息。相关处理委托给 {@code http2StreamChannel.alloc}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#newOutputMessage(boolean)
     */
    @Override
    public Http2OutputMessage newOutputMessage(boolean endStream) {
        ByteBuf buffer = http2StreamChannel.alloc().buffer();
        ByteBufOutputStream outputStream =
                new LimitedByteBufOutputStream(buffer, tripleConfig.getMaxResponseBodySizeOrDefault());
        return new Http2OutputMessageFrame(outputStream, endStream);
    }

    /**
     * 结果取自 {@code this.http2StreamChannel.remoteAddress()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#remoteAddress
     */
    @Override
    public SocketAddress remoteAddress() {
        return this.http2StreamChannel.remoteAddress();
    }

    /**
     * 结果取自 {@code this.http2StreamChannel.localAddress()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#localAddress
     */
    @Override
    public SocketAddress localAddress() {
        return this.http2StreamChannel.localAddress();
    }

    @Override
    public SSLSession sslSession() {
        return http2StreamChannel
                .parent()
                .attr(AttributeKey.<SSLSession>valueOf(Constants.SSL_SESSION_KEY))
                .get();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.http2StreamChannel.flush()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#flush
     */
    @Override
    public void flush() {
        this.http2StreamChannel.flush();
    }

    /**
     * 相关处理委托给 {@code http2StreamChannel.write}。
     *
     * @param errorCode 错误代码
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#writeResetFrame
     */
    @Override
    public CompletableFuture<Void> writeResetFrame(long errorCode) {
        DefaultHttp2ResetFrame resetFrame = new DefaultHttp2ResetFrame(errorCode);
        NettyHttpChannelFutureListener nettyHttpChannelFutureListener = new NettyHttpChannelFutureListener();
        http2StreamChannel.write(resetFrame).addListener(nettyHttpChannelFutureListener);
        return nettyHttpChannelFutureListener;
    }

    /**
     * {@code numBytes <= 0} 成立时直接结束处理。内部调用 {@link #consumeBytesInEventLoop}。
     *
     * @param numBytes 数量字节数据
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#consumeBytes
     */
    @Override
    public void consumeBytes(int numBytes) throws Exception {
        if (numBytes <= 0) {
            return;
        }

        if (http2Connection == null) {
            LOGGER.debug("Http2Connection not available, skip consumeBytes");
            return;
        }

        // Stream lookup must run on the event loop too: the connection map is not thread safe.
        if (http2StreamChannel.eventLoop().inEventLoop()) {
            consumeBytesInEventLoop(numBytes);
        } else {
            http2StreamChannel.eventLoop().execute(() -> {
                try {
                    consumeBytesInEventLoop(numBytes);
                } catch (Exception e) {
                    LOGGER.warn(PROTOCOL_FAILED_RESPONSE, "", "", "Failed to consumeBytes", e);
                }
            });
        }
    }

    /**
     * 相关处理委托给 {@code http2StreamChannel.stream}。
     *
     * @param numBytes 数量字节数据
     */
    private void consumeBytesInEventLoop(int numBytes) throws Exception {
        int streamId = http2StreamChannel.stream().id();
        Http2Stream stream = http2Connection.stream(streamId);
        if (stream == null) {
            LOGGER.debug("Stream {} not found in connection, skip consumeBytes", streamId);
            return;
        }
        http2Connection.local().flowController().consumeBytes(stream, numBytes);
    }

    /**
     * 检查当前状态。判定条件为 {@code http2StreamChannel.isWritable()}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#isReady
     */
    @Override
    public boolean isReady() {
        return http2StreamChannel.isWritable();
    }
}
