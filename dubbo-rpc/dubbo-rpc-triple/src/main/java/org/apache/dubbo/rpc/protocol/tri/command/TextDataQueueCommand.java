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

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http2.DefaultHttp2DataFrame;

/**
 * Triple 协议调用中的 {@code TextDataQueueCommand}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.command.StreamQueueCommand} 的约定。
 * 主要处理入口为 {@code createCommand}。
 */
public class TextDataQueueCommand extends StreamQueueCommand {

    /** 数据。 */
    private final String data;

    private final boolean endStream;

    /**
     * 构造时保存数据、{@code endStream}。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param text 文本
     */
    private TextDataQueueCommand(TripleStreamChannelFuture streamChannelFuture, String text, boolean endStream) {
        super(streamChannelFuture);
        this.data = text;
        this.endStream = endStream;
    }

    /**
     * 新建并返回 {@code TextDataQueueCommand}。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param data 数据
     */
    public static TextDataQueueCommand createCommand(
            TripleStreamChannelFuture streamChannelFuture, String data, boolean endStream) {
        return new TextDataQueueCommand(streamChannelFuture, data, endStream);
    }

    /**
     * 相关处理委托给 {@code ByteBufUtil.writeUtf8}。
     *
     * @param ctx 当前上下文
     * @param promise 异步写入凭据
     * @see org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand#doSend
     */
    @Override
    public void doSend(ChannelHandlerContext ctx, ChannelPromise promise) {
        ByteBuf buf = ByteBufUtil.writeUtf8(ctx.alloc(), data);
        ctx.write(new DefaultHttp2DataFrame(buf, endStream), promise);
    }
}
