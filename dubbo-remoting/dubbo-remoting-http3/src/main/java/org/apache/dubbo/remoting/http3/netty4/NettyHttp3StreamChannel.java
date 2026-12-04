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
package org.apache.dubbo.remoting.http3.netty4;

import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpOutputMessage;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2OutputMessage;
import org.apache.dubbo.remoting.http12.h2.Http2OutputMessageFrame;
import org.apache.dubbo.remoting.http12.netty4.NettyHttpChannelFutureListener;

import java.net.SocketAddress;
import java.util.concurrent.CompletableFuture;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.handler.codec.quic.QuicStreamChannel;

/**
 * 远程通信中的 {@code NettyHttp3StreamChannel}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h2.H2StreamChannel} 的约定。
 * 主要处理入口为 {@code writeResetFrame}。
 */
public class NettyHttp3StreamChannel implements H2StreamChannel {

    /** 由 {@link #writeResetFrame} 关闭的{@code QuicStreamChannel}。 */
    private final QuicStreamChannel http3StreamChannel;

    /**
     * 构造时保存{@code http3StreamChannel}。
     */
    public NettyHttp3StreamChannel(QuicStreamChannel http3StreamChannel) {
        this.http3StreamChannel = http3StreamChannel;
    }

    /**
     * 执行期间关闭 {@code http3StreamChannel}。
     *
     * @param errorCode 错误代码
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#writeResetFrame
     */
    @Override
    public CompletableFuture<Void> writeResetFrame(long errorCode) {
        NettyHttpChannelFutureListener futureListener = new NettyHttpChannelFutureListener();
        http3StreamChannel.close().addListener(futureListener);
        return futureListener;
    }

    /**
     * 新建输出消息。相关处理委托给 {@code http3StreamChannel.alloc}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#newOutputMessage(boolean)
     */
    @Override
    public Http2OutputMessage newOutputMessage(boolean endStream) {
        ByteBuf buffer = http3StreamChannel.alloc().buffer();
        return new Http2OutputMessageFrame(new ByteBufOutputStream(buffer), endStream);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param numBytes 数量字节数据
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#consumeBytes
     */
    @Override
    public void consumeBytes(int numBytes) throws Exception {
        // HTTP/3 flow control is handled by Netty and QUIC implementation.
    }

    /**
     * 写入首部。相关处理委托给 {@code http3StreamChannel.write}。
     *
     * @param httpMetadata HTTP元数据
     * @see org.apache.dubbo.remoting.http12.HttpChannel#writeHeader
     */
    @Override
    public CompletableFuture<Void> writeHeader(HttpMetadata httpMetadata) {
        NettyHttpChannelFutureListener futureListener = new NettyHttpChannelFutureListener();
        http3StreamChannel.write(httpMetadata).addListener(futureListener);
        return futureListener;
    }

    /**
     * 写入消息。相关处理委托给 {@code http3StreamChannel.write}。
     *
     * @param httpOutputMessage HTTP输出消息
     * @see org.apache.dubbo.remoting.http12.HttpChannel#writeMessage
     */
    @Override
    public CompletableFuture<Void> writeMessage(HttpOutputMessage httpOutputMessage) {
        NettyHttpChannelFutureListener futureListener = new NettyHttpChannelFutureListener();
        http3StreamChannel.write(httpOutputMessage).addListener(futureListener);
        return futureListener;
    }

    /**
     * 结果取自 {@code http3StreamChannel.parent().remoteSocketAddress()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#remoteAddress
     */
    @Override
    public SocketAddress remoteAddress() {
        return http3StreamChannel.parent().remoteSocketAddress();
    }

    /**
     * 结果取自 {@code http3StreamChannel.parent().localSocketAddress()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#localAddress
     */
    @Override
    public SocketAddress localAddress() {
        return http3StreamChannel.parent().localSocketAddress();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code http3StreamChannel.flush()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#flush
     */
    @Override
    public void flush() {
        http3StreamChannel.flush();
    }

    /**
     * 检查当前状态。判定条件为 {@code http3StreamChannel.isWritable()}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#isReady
     */
    @Override
    public boolean isReady() {
        return http3StreamChannel.isWritable();
    }
}
