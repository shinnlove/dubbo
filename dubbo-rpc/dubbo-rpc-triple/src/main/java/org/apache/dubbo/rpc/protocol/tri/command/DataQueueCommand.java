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
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http2.DefaultHttp2DataFrame;

/**
 * Triple 协议调用中的 {@code DataQueueCommand}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.command.StreamQueueCommand} 的约定。
 * 主要处理入口为 {@code create}。
 */
public class DataQueueCommand extends StreamQueueCommand {

    /** 数据。保存 {@link #getData} 返回的值。 */
    private final byte[] data;

    /** 压缩标志。 */
    private final int compressFlag;

    /** 保存 {@link #isEndStream} 返回的值。 */
    private final boolean endStream;

    /**
     * 构造时保存数据、压缩标志、{@code endStream}。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param data 数据
     * @param compressFlag 压缩标志
     */
    private DataQueueCommand(
            TripleStreamChannelFuture streamChannelFuture, byte[] data, int compressFlag, boolean endStream) {
        super(streamChannelFuture);
        this.data = data;
        this.compressFlag = compressFlag;
        this.endStream = endStream;
    }

    /**
     * 新建并返回 {@code DataQueueCommand}。
     *
     * @param streamChannelFuture 流通道异步结果
     * @param data 数据
     * @param compressFlag 压缩标志
     */
    public static DataQueueCommand create(
            TripleStreamChannelFuture streamChannelFuture, byte[] data, boolean endStream, int compressFlag) {
        return new DataQueueCommand(streamChannelFuture, data, compressFlag, endStream);
    }

    /**
     * 相关处理委托给 {@code ctx.write}。
     *
     * @param ctx 当前上下文
     * @param promise 异步写入凭据
     * @see org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand#doSend
     */
    @Override
    public void doSend(ChannelHandlerContext ctx, ChannelPromise promise) {
        if (data == null) {
            ctx.write(new DefaultHttp2DataFrame(endStream), promise);
        } else {
            ByteBuf buf = ctx.alloc().buffer();
            buf.writeByte(compressFlag);
            buf.writeInt(data.length);
            buf.writeBytes(data);
            ctx.write(new DefaultHttp2DataFrame(buf, endStream), promise);
        }
    }

    // for test
    /**
     * 读取数据。
     *
     * @return 数据
     */
    public byte[] getData() {
        return data;
    }

    // for test
    /**
     * 返回字段 {@code endStream}。
     *
     * @return 条件是否成立
     */
    public boolean isEndStream() {
        return endStream;
    }
}
