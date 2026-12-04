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
package org.apache.dubbo.remoting.http12.netty4;

import org.apache.dubbo.remoting.http12.command.HttpWriteQueue;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.EventLoop;

/**
 * HTTP 消息与传输中的处理器。承接 {@code ChannelInboundHandlerAdapter} 的约定。
 */
public class HttpWriteQueueHandler extends ChannelInboundHandlerAdapter {

    /** 写队列。由 {@link #handlerAdded} 更新，{@link #getWriteQueue} 读取。 */
    private HttpWriteQueue writeQueue;

    /**
     * 将 {@code new HttpWriteQueue(eventLoop, ctx.channel()::flush)} 保存到字段 {@code writeQueue}。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        EventLoop eventLoop = ctx.channel().eventLoop();
        // Flush the owning channel even when the last command targets a closed HTTP/2 stream.
        // Start at the pipeline tail so flush consolidation handlers still apply.
        this.writeQueue = new HttpWriteQueue(eventLoop, ctx.channel()::flush);
    }

    /**
     * 将 {@code null} 保存到字段 {@code writeQueue}。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        this.writeQueue = null;
    }

    /**
     * 读取写队列。
     *
     * @return 写队列
     */
    public HttpWriteQueue getWriteQueue() {
        return writeQueue;
    }
}
