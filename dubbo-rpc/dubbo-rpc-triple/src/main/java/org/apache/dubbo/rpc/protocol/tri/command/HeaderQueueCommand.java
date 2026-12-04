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
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.handler.codec.http2.Http2Headers;

/**
 * Triple 协议调用中的 {@code HeaderQueueCommand}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.command.StreamQueueCommand} 的约定。
 * 主要处理入口为 {@code createHeaders}。
 */
public class HeaderQueueCommand extends StreamQueueCommand {

    /** 首部集合。保存 {@link #getHeaders} 返回的值。 */
    private final Http2Headers headers;

    /** 保存 {@link #isEndStream} 返回的值。 */
    private final boolean endStream;

    /**
     * 构造时保存首部集合、{@code endStream}。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param headers 首部集合
     */
    private HeaderQueueCommand(TripleStreamChannelFuture streamChannelFuture, Http2Headers headers, boolean endStream) {
        super(streamChannelFuture);
        this.headers = headers;
        this.endStream = endStream;
    }

    /**
     * 新建并返回 {@code HeaderQueueCommand}。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param headers 首部集合
     */
    public static HeaderQueueCommand createHeaders(
            TripleStreamChannelFuture streamChannelFuture, Http2Headers headers) {
        return new HeaderQueueCommand(streamChannelFuture, headers, false);
    }

    /**
     * 新建并返回 {@code HeaderQueueCommand}。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param headers 首部集合
     */
    public static HeaderQueueCommand createHeaders(
            TripleStreamChannelFuture streamChannelFuture, Http2Headers headers, boolean endStream) {
        return new HeaderQueueCommand(streamChannelFuture, headers, endStream);
    }

    /**
     * 读取首部集合。
     *
     * @return 首部集合
     */
    public Http2Headers getHeaders() {
        return headers;
    }

    /**
     * 返回字段 {@code endStream}。
     *
     * @return 条件是否成立
     */
    public boolean isEndStream() {
        return endStream;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code ctx.write(new DefaultHttp2HeadersFrame(headers, endStream), promise)}。
     *
     * @param ctx 当前上下文
     * @param promise 异步写入凭据
     * @see org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand#doSend
     */
    @Override
    public void doSend(ChannelHandlerContext ctx, ChannelPromise promise) {
        ctx.write(new DefaultHttp2HeadersFrame(headers, endStream), promise);
    }
}
