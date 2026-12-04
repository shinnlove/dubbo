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

import org.apache.dubbo.rpc.protocol.tri.stream.AbstractTripleClientStream;
import org.apache.dubbo.rpc.protocol.tri.stream.TripleStreamChannelFuture;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;

/**
 * Triple 协议调用中的 {@code InitOnReadyQueueCommand}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand} 的约定。
 * 主要处理入口为 {@code create}。
 *
 * Command to trigger initial onReady after the stream channel is created.
 * This is necessary because onReady is only triggered by channelWritabilityChanged,
 * which won't fire if the channel is always writable from creation.
 *
 * <p>This command should be enqueued immediately after CreateStreamQueueCommand.
 * Since the WriteQueue executes commands in order within the EventLoop,
 * this command will run after the stream channel has been created.
 */
public class InitOnReadyQueueCommand extends QueuedCommand {

    /** 流通道异步结果。 */
    private final TripleStreamChannelFuture streamChannelFuture;

    /** 流。 */
    private final AbstractTripleClientStream stream;

    /**
     * 构造时保存流通道异步结果、流。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param stream 流
     */
    private InitOnReadyQueueCommand(TripleStreamChannelFuture streamChannelFuture, AbstractTripleClientStream stream) {
        this.streamChannelFuture = streamChannelFuture;
        this.stream = stream;
        this.promise(streamChannelFuture.getParentChannel().newPromise());
        this.channel(streamChannelFuture.getParentChannel());
    }

    /**
     * 新建并返回 {@code InitOnReadyQueueCommand}。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param stream 流
     */
    public static InitOnReadyQueueCommand create(
            TripleStreamChannelFuture streamChannelFuture, AbstractTripleClientStream stream) {
        return new InitOnReadyQueueCommand(streamChannelFuture, stream);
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
        // NOOP - this command does not send any data
    }

    /**
     * 相关处理委托给 {@code streamChannelFuture.getNow}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand#run
     */
    @Override
    public void run(Channel channel) {
        // Work in I/O thread, after CreateStreamQueueCommand has completed
        Channel streamChannel = streamChannelFuture.getNow();
        if (streamChannel != null) {
            // Trigger initial onReady through the stream
            // update lastReadyState and notify the listener
            stream.triggerInitialOnReady();
        }
    }
}
