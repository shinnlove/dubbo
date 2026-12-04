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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.command.CreateStreamQueueCommand;
import org.apache.dubbo.rpc.protocol.tri.stream.AbstractTripleClientStream;
import org.apache.dubbo.rpc.protocol.tri.stream.ClientStream;
import org.apache.dubbo.rpc.protocol.tri.stream.TripleStreamChannelFuture;
import org.apache.dubbo.rpc.protocol.tri.transport.TripleCommandOutBoundHandler;
import org.apache.dubbo.rpc.protocol.tri.transport.TripleHttp2ClientResponseHandler;
import org.apache.dubbo.rpc.protocol.tri.transport.TripleWriteQueue;

import java.util.concurrent.Executor;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http2.Http2Connection;
import io.netty.handler.codec.http2.Http2FrameCodec;
import io.netty.handler.codec.http2.Http2Stream;
import io.netty.handler.codec.http2.Http2StreamChannel;
import io.netty.handler.codec.http2.Http2StreamChannelBootstrap;
import io.netty.handler.codec.http2.Http2StreamChannelOption;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_RESPONSE;

/**
 * Triple 协议调用中的 {@code Http2TripleClientStream}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.stream.AbstractTripleClientStream} 的约定。
 */
public final class Http2TripleClientStream extends AbstractTripleClientStream {

    /** 记录 Http2TripleClientStream 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(Http2TripleClientStream.class);

    /** 父级。 */
    private final Channel parent;

    /**
     * 构造时保存父级。
     *
     * @param frameworkModel 框架作用域模型
     * @param executor 执行器
     * @param parent 父级
     * @param listener 监听器
     * @param writeQueue 写队列
     */
    public Http2TripleClientStream(
            FrameworkModel frameworkModel,
            Executor executor,
            Channel parent,
            ClientStream.Listener listener,
            TripleWriteQueue writeQueue) {
        super(frameworkModel, executor, writeQueue, listener, parent);
        this.parent = parent;
    }

    /**
     * 使用框架作用域模型、执行器、写队列 创建 {@code Http2TripleClientStream}。
     *
     * For test only
     *
     * @param frameworkModel 框架作用域模型
     * @param executor 执行器
     * @param writeQueue 写队列
     * @param listener 监听器
     */
    public Http2TripleClientStream(
            FrameworkModel frameworkModel,
            Executor executor,
            TripleWriteQueue writeQueue,
            ClientStream.Listener listener,
            Http2StreamChannel http2StreamChannel) {
        super(frameworkModel, executor, writeQueue, listener, http2StreamChannel);
        this.parent = http2StreamChannel.parent();
    }

    /**
     * 相关处理委托给 {@code bootstrap.option}。
     *
     * @param parent 父级
     * @see org.apache.dubbo.rpc.protocol.tri.stream.AbstractTripleClientStream#initStreamChannel0
     */
    @Override
    protected TripleStreamChannelFuture initStreamChannel0(Channel parent) {
        Http2StreamChannelBootstrap bootstrap = new Http2StreamChannelBootstrap(parent);
        // Disable Netty's automatic stream flow control to enable manual flow control
        bootstrap.option(Http2StreamChannelOption.AUTO_STREAM_FLOW_CONTROL, false);
        bootstrap.handler(new ChannelInboundHandlerAdapter() {
            @Override
            public void handlerAdded(ChannelHandlerContext ctx) {
                ctx.channel()
                        .pipeline()
                        .addLast(new TripleCommandOutBoundHandler())
                        .addLast(new TripleHttp2ClientResponseHandler(createTransportListener()));
            }
        });
        TripleStreamChannelFuture streamChannelFuture = new TripleStreamChannelFuture(parent);
        writeQueue.enqueue(CreateStreamQueueCommand.create(bootstrap, streamChannelFuture));
        return streamChannelFuture;
    }

    /**
     * {@code numBytes <= 0} 成立时直接结束处理。内部调用 {@link #consumeBytesInEventLoop}。
     *
     * @param numBytes 数量字节数据
     * @see org.apache.dubbo.rpc.protocol.tri.stream.AbstractTripleClientStream#consumeBytes
     */
    @Override
    protected void consumeBytes(int numBytes) {
        if (numBytes <= 0) {
            return;
        }

        // todo The current implementation is not optimal, and alternative implementations should be considered.

        Channel streamChannel = getStreamChannelFuture().getNow();
        if (!(streamChannel instanceof Http2StreamChannel)) {
            return;
        }

        Http2StreamChannel http2StreamChannel = (Http2StreamChannel) streamChannel;

        // The stream map, as well as the flow controller, belongs to the parent event loop.
        if (parent.eventLoop().inEventLoop()) {
            consumeBytesInEventLoop(http2StreamChannel, numBytes);
        } else {
            parent.eventLoop().execute(() -> consumeBytesInEventLoop(http2StreamChannel, numBytes));
        }
    }

    /**
     * 内部调用 {@link #getHttp2Connection}。
     *
     * @param channel 通道
     * @param numBytes 数量字节数据
     */
    private void consumeBytesInEventLoop(Http2StreamChannel channel, int numBytes) {
        Http2Connection connection = getHttp2Connection();
        if (connection == null) {
            LOGGER.debug("Http2Connection not available for flow control");
            return;
        }
        int streamId = channel.stream().id();
        Http2Stream stream = connection.stream(streamId);
        if (stream == null) {
            LOGGER.debug("Stream {} not found in connection, skip consumeBytes", streamId);
            return;
        }
        try {
            connection.local().flowController().consumeBytes(stream, numBytes);
        } catch (Exception e) {
            LOGGER.warn(PROTOCOL_FAILED_RESPONSE, "", "", "Failed to consumeBytes for stream " + streamId, e);
        }
    }

    /**
     * 父级为空时返回 {@code null}。相关处理委托给 {@code parent.pipeline}。
     *
     * Get Http2Connection from parent channel pipeline.
     */
    private Http2Connection getHttp2Connection() {
        if (parent == null) {
            return null;
        }
        ChannelHandlerContext ctx = parent.pipeline().context(Http2FrameCodec.class);
        if (ctx == null) {
            return null;
        }
        Http2FrameCodec codec = (Http2FrameCodec) ctx.handler();
        return codec.connection();
    }
}
