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
import io.netty.handler.codec.http2.DefaultHttp2DataFrame;

/**
 * Triple 协议调用中的 {@code EndStreamQueueCommand}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.command.StreamQueueCommand} 的约定。
 * 主要处理入口为 {@code create}。
 */
public class EndStreamQueueCommand extends StreamQueueCommand {

    /**
     * 将 {@code streamChannelFuture} 传给父类构造器。
     *
     * @param streamChannelFuture 流通道异步结果
     */
    public EndStreamQueueCommand(TripleStreamChannelFuture streamChannelFuture) {
        super(streamChannelFuture);
    }

    /**
     * 新建并返回 {@code EndStreamQueueCommand}。
     *
     * @param streamChannelFuture 流通道异步结果
     */
    public static EndStreamQueueCommand create(TripleStreamChannelFuture streamChannelFuture) {
        return new EndStreamQueueCommand(streamChannelFuture);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code ctx.write(new DefaultHttp2DataFrame(true), promise)}。
     *
     * @param ctx 当前上下文
     * @param promise 异步写入凭据
     * @see org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand#doSend
     */
    @Override
    public void doSend(ChannelHandlerContext ctx, ChannelPromise promise) {
        ctx.write(new DefaultHttp2DataFrame(true), promise);
    }
}
