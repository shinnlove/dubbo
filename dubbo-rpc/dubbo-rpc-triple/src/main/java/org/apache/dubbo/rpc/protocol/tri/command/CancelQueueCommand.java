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

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http2.DefaultHttp2ResetFrame;
import io.netty.handler.codec.http2.Http2Error;

/**
 * Triple 协议调用中的 {@code CancelQueueCommand}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.command.StreamQueueCommand} 的约定。
 * 主要处理入口为 {@code createCommand}。
 */
public class CancelQueueCommand extends StreamQueueCommand {
    /** 错误。 */
    private final Http2Error error;

    /**
     * 构造时保存错误。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param error 错误
     */
    public CancelQueueCommand(TripleStreamChannelFuture streamChannelFuture, Http2Error error) {
        super(streamChannelFuture);
        this.error = error;
    }

    /**
     * 新建并返回 {@code CancelQueueCommand}。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param error 错误
     */
    public static CancelQueueCommand createCommand(TripleStreamChannelFuture streamChannelFuture, Http2Error error) {
        return new CancelQueueCommand(streamChannelFuture, error);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code ctx.write(new DefaultHttp2ResetFrame(error), promise)}。
     *
     * @param ctx 当前上下文
     * @param promise 异步写入凭据
     * @see org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand#doSend
     */
    @Override
    public void doSend(ChannelHandlerContext ctx, ChannelPromise promise) {
        ctx.write(new DefaultHttp2ResetFrame(error), promise);
    }
}
