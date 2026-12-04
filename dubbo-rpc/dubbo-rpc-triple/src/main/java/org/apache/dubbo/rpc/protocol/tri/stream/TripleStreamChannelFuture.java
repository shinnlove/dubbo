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
package org.apache.dubbo.rpc.protocol.tri.stream;

import org.apache.dubbo.common.utils.Assert;

import java.util.concurrent.CompletableFuture;

import io.netty.channel.Channel;
import io.netty.handler.codec.http2.Http2StreamChannel;

/**
 * Triple 协议调用中的 {@code TripleStreamChannelFuture}。
 * 承接 {@code CompletableFuture} 的约定。
 */
public class TripleStreamChannelFuture extends CompletableFuture<Channel> {

    /** 父级通道。保存 {@link #getParentChannel} 返回的值。 */
    private final Channel parentChannel;

    /** 异常原因。保存 {@link #cause} 返回的值。 */
    private Throwable cause;

    /**
     * 构造时保存父级通道。
     *
     * @param parentChannel 父级通道
     */
    public TripleStreamChannelFuture(Channel parentChannel) {
        Assert.notNull(parentChannel, "parentChannel cannot be null.");
        this.parentChannel = parentChannel;
    }

    /**
     * 使用通道 创建 {@code TripleStreamChannelFuture}。
     *
     * @param channel 通道
     */
    public TripleStreamChannelFuture(Http2StreamChannel channel) {
        this.complete(channel);
        this.parentChannel = channel.parent();
    }

    /**
     * 读取父级通道。
     *
     * @return 父级通道
     */
    public Channel getParentChannel() {
        return parentChannel;
    }

    /**
     * 通过 {@code super} 将等待结果以异常结束。
     *
     * @param cause 异常原因
     * @return 条件是否成立
     */
    @Override
    public boolean completeExceptionally(Throwable cause) {
        boolean result = super.completeExceptionally(cause);
        if (result) {
            this.cause = cause;
        }
        return result;
    }

    /**
     * 读取异常原因。
     */
    public Throwable cause() {
        return cause;
    }

    /**
     * 判断成功条件是否成立。判定条件为 {@code isDone() && cause() == null}。
     *
     * @return 条件是否成立
     */
    public boolean isSuccess() {
        return isDone() && cause() == null;
    }

    /**
     * 读取当前时间。结果取自 {@code getNow(null)}。
     *
     * @return 当前时间
     */
    public Channel getNow() {
        return getNow(null);
    }
}
