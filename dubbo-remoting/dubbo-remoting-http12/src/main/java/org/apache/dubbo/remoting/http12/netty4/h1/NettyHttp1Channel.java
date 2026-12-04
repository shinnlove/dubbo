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
package org.apache.dubbo.remoting.http12.netty4.h1;

import org.apache.dubbo.config.nested.TripleConfig;
import org.apache.dubbo.remoting.http12.HttpChannel;
import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpOutputMessage;
import org.apache.dubbo.remoting.http12.LimitedByteBufOutputStream;
import org.apache.dubbo.remoting.http12.h1.Http1OutputMessage;
import org.apache.dubbo.remoting.http12.netty4.NettyHttpChannelFutureListener;

import java.net.SocketAddress;
import java.util.concurrent.CompletableFuture;

import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;

/**
 * HTTP 消息与传输中的 {@code NettyHttp1Channel}。
 * 承接 {@link org.apache.dubbo.remoting.http12.HttpChannel} 的约定。
 * 主要处理入口为 {@code writeHeader}。
 */
public class NettyHttp1Channel implements HttpChannel {

    /** 通道。 */
    private final Channel channel;

    /** Triple配置。 */
    private final TripleConfig tripleConfig;

    /**
     * 构造时保存通道、Triple配置。
     *
     * @param channel 通道
     * @param tripleConfig Triple配置
     */
    public NettyHttp1Channel(Channel channel, TripleConfig tripleConfig) {
        this.channel = channel;
        this.tripleConfig = tripleConfig;
    }

    /**
     * 写入首部。相关处理委托给 {@code this.channel.writeAndFlush}。
     *
     * @param httpMetadata HTTP元数据
     * @see org.apache.dubbo.remoting.http12.HttpChannel#writeHeader
     */
    @Override
    public CompletableFuture<Void> writeHeader(HttpMetadata httpMetadata) {
        NettyHttpChannelFutureListener nettyHttpChannelFutureListener = new NettyHttpChannelFutureListener();
        this.channel.writeAndFlush(httpMetadata).addListener(nettyHttpChannelFutureListener);
        return nettyHttpChannelFutureListener;
    }

    /**
     * 写入消息。相关处理委托给 {@code this.channel.writeAndFlush}。
     *
     * @param httpOutputMessage HTTP输出消息
     * @see org.apache.dubbo.remoting.http12.HttpChannel#writeMessage
     */
    @Override
    public CompletableFuture<Void> writeMessage(HttpOutputMessage httpOutputMessage) {
        NettyHttpChannelFutureListener nettyHttpChannelFutureListener = new NettyHttpChannelFutureListener();
        this.channel.writeAndFlush(httpOutputMessage).addListener((ChannelFuture future) -> {
            if (!future.isSuccess()) {
                httpOutputMessage.close();
            }
            nettyHttpChannelFutureListener.operationComplete(future);
        });
        return nettyHttpChannelFutureListener;
    }

    /**
     * 新建并返回 {@code Http1OutputMessage}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#newOutputMessage
     */
    @Override
    public HttpOutputMessage newOutputMessage() {
        return new Http1OutputMessage(new LimitedByteBufOutputStream(
                channel.alloc().buffer(), tripleConfig.getMaxResponseBodySizeOrDefault()));
    }

    /**
     * 结果取自 {@code channel.remoteAddress()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#remoteAddress
     */
    @Override
    public SocketAddress remoteAddress() {
        return channel.remoteAddress();
    }

    /**
     * 结果取自 {@code channel.localAddress()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#localAddress
     */
    @Override
    public SocketAddress localAddress() {
        return channel.localAddress();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#flush
     */
    @Override
    public void flush() {}
}
