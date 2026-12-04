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
package org.apache.dubbo.rpc.protocol.tri.command;

import org.apache.dubbo.rpc.protocol.tri.stream.TripleStreamChannelFuture;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http2.Http2StreamChannel;
import io.netty.handler.codec.http2.Http2StreamChannelBootstrap;
import io.netty.util.concurrent.Future;

/**
 * Triple 协议调用中的 {@code CreateStreamQueueCommand}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand} 的约定。
 * 主要处理入口为 {@code create}。
 */
public class CreateStreamQueueCommand extends QueuedCommand {

    /** 启动。 */
    private final Http2StreamChannelBootstrap bootstrap;

    /** 流通道异步结果。 */
    private final TripleStreamChannelFuture streamChannelFuture;

    /**
     * 构造时保存启动、流通道异步结果。
     *
     * @param bootstrap 启动
     * @param streamChannelFuture 流通道异步结果
     */
    private CreateStreamQueueCommand(
            Http2StreamChannelBootstrap bootstrap, TripleStreamChannelFuture streamChannelFuture) {
        this.bootstrap = bootstrap;
        this.streamChannelFuture = streamChannelFuture;
        this.promise(streamChannelFuture.getParentChannel().newPromise());
        this.channel(streamChannelFuture.getParentChannel());
    }

    /**
     * 新建并返回 {@code CreateStreamQueueCommand}。
     *
     * @param bootstrap 启动
     * @param streamChannelFuture 流通道异步结果
     */
    public static CreateStreamQueueCommand create(
            Http2StreamChannelBootstrap bootstrap, TripleStreamChannelFuture streamChannelFuture) {
        return new CreateStreamQueueCommand(bootstrap, streamChannelFuture);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param ctx 当前上下文
     * @param promise 异步写入凭据
     * @see org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand#doSend
     */
    @Override
    public void doSend(ChannelHandlerContext ctx, ChannelPromise promise) {
        // NOOP
    }

    /**
     * 通过 {@code streamChannelFuture} 完成等待结果。
     *
     * @param channel 通道
     * @see org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand#run
     */
    @Override
    public void run(Channel channel) {
        // work in I/O thread
        Future<Http2StreamChannel> future = bootstrap.open();
        if (future.isSuccess()) {
            streamChannelFuture.complete(future.getNow());
        } else {
            streamChannelFuture.completeExceptionally(future.cause());
        }
    }
}
