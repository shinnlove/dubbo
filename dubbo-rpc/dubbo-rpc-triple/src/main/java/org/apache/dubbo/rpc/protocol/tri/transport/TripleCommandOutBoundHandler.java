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
package org.apache.dubbo.rpc.protocol.tri.transport;

import org.apache.dubbo.rpc.protocol.tri.command.QueuedCommand;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;

/**
 * Triple 协议调用中的处理器。承接 {@code ChannelOutboundHandlerAdapter} 的约定。
 */
public class TripleCommandOutBoundHandler extends ChannelOutboundHandlerAdapter {

    /**
     * 通过 {@code command} 发送消息。
     *
     * @param ctx 当前上下文
     * @param msg 消息
     * @param promise 异步写入凭据
     */
    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if (msg instanceof QueuedCommand) {
            QueuedCommand command = (QueuedCommand) msg;
            command.send(ctx, promise);
        } else {
            super.write(ctx, msg, promise);
        }
    }
}
