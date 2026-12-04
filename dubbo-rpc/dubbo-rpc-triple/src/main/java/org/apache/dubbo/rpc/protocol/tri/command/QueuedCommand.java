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

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;

/**
 * 保存Triple 协议调用所需的通道、异步写入凭据。
 */
public abstract class QueuedCommand {

    /** 通道。由 {@code channel} 更新，{@code channel} 读取。 */
    protected Channel channel;

    /** 异步写入凭据。由 {@code promise} 更新，{@code promise} 读取。 */
    private ChannelPromise promise;

    /**
     * 读取异步写入凭据。
     */
    public ChannelPromise promise() {
        return promise;
    }

    /**
     * 设置异步写入凭据。
     *
     * @param promise 异步写入凭据
     */
    public void promise(ChannelPromise promise) {
        this.promise = promise;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code promise.tryFailure(new IllegalStateException("Canceled"))}。
     */
    public void cancel() {
        promise.tryFailure(new IllegalStateException("Canceled"));
    }

    /**
     * 相关处理委托给 {@code channel.write}。
     *
     * @param channel 通道
     */
    public void run(Channel channel) {
        if (channel.isActive()) {
            channel.write(this).addListener(future -> {
                if (future.isSuccess()) {
                    promise.setSuccess();
                } else {
                    promise.setFailure(future.cause());
                }
            });
        } else {
            promise.trySuccess();
        }
    }

    /**
     * 内部调用 {@link #doSend}。
     *
     * @param ctx 当前上下文
     * @param promise 异步写入凭据
     */
    public final void send(ChannelHandlerContext ctx, ChannelPromise promise) {
        if (ctx.channel().isActive()) {
            doSend(ctx, promise);
        }
    }

    /**
     * 设置通道。返回当前对象以便连续配置。
     *
     * @param channel 通道
     */
    public QueuedCommand channel(Channel channel) {
        this.channel = channel;
        return this;
    }

    /**
     * 读取通道。
     */
    public Channel channel() {
        return channel;
    }

    /**
     * 实现 {@code doSend} 时以当前上下文、异步写入凭据为输入。
     *
     * @param ctx 当前上下文
     * @param promise 异步写入凭据
     */
    public abstract void doSend(ChannelHandlerContext ctx, ChannelPromise promise);
}
