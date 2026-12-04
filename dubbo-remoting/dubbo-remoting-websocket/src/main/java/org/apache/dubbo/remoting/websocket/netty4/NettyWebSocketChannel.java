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
package org.apache.dubbo.remoting.websocket.netty4;

import org.apache.dubbo.config.nested.TripleConfig;
import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpOutputMessage;
import org.apache.dubbo.remoting.http12.LimitedByteBufOutputStream;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2OutputMessage;
import org.apache.dubbo.remoting.http12.h2.Http2OutputMessageFrame;
import org.apache.dubbo.remoting.http12.netty4.NettyHttpChannelFutureListener;

import java.net.SocketAddress;
import java.util.concurrent.CompletableFuture;

import io.netty.channel.Channel;

/**
 * 远程通信中的 {@code NettyWebSocketChannel}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h2.H2StreamChannel} 的约定。
 * 主要处理入口为 {@code writeResetFrame}。
 */
public class NettyWebSocketChannel implements H2StreamChannel {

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
    public NettyWebSocketChannel(Channel channel, TripleConfig tripleConfig) {
        this.channel = channel;
        this.tripleConfig = tripleConfig;
    }

    /**
     * 执行期间关闭 {@code channel}。
     *
     * @param errorCode 错误代码
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#writeResetFrame
     */
    @Override
    public CompletableFuture<Void> writeResetFrame(long errorCode) {
        NettyHttpChannelFutureListener futureListener = new NettyHttpChannelFutureListener();
        channel.close().addListener(futureListener);
        return futureListener;
    }

    /**
     * 新建输出消息。相关处理委托给 {@code channel.alloc}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#newOutputMessage(boolean)
     */
    @Override
    public Http2OutputMessage newOutputMessage(boolean endStream) {
        return new Http2OutputMessageFrame(
                new LimitedByteBufOutputStream(
                        channel.alloc().buffer(), tripleConfig.getMaxResponseBodySizeOrDefault()),
                endStream);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param numBytes 数量字节数据
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#consumeBytes
     */
    @Override
    public void consumeBytes(int numBytes) throws Exception {
        // do nothing
    }

    /**
     * 写入首部。相关处理委托给 {@code channel.write}。
     *
     * @param httpMetadata HTTP元数据
     * @see org.apache.dubbo.remoting.http12.HttpChannel#writeHeader
     */
    @Override
    public CompletableFuture<Void> writeHeader(HttpMetadata httpMetadata) {
        NettyHttpChannelFutureListener futureListener = new NettyHttpChannelFutureListener();
        channel.write(httpMetadata).addListener(futureListener);
        return futureListener;
    }

    /**
     * 写入消息。相关处理委托给 {@code channel.write}。
     *
     * @param httpOutputMessage HTTP输出消息
     * @see org.apache.dubbo.remoting.http12.HttpChannel#writeMessage
     */
    @Override
    public CompletableFuture<Void> writeMessage(HttpOutputMessage httpOutputMessage) {
        NettyHttpChannelFutureListener futureListener = new NettyHttpChannelFutureListener();
        channel.write(httpOutputMessage).addListener(futureListener);
        return futureListener;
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
     * 将处理委托给下层对象。具体调用 {@code channel.flush()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#flush
     */
    @Override
    public void flush() {
        channel.flush();
    }

    /**
     * 检查当前状态。判定条件为 {@code channel.isWritable()}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#isReady
     */
    @Override
    public boolean isReady() {
        return channel.isWritable();
    }
}
