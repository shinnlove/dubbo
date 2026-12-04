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
package org.apache.dubbo.remoting.transport.netty4;

import org.apache.dubbo.common.BatchExecutorQueue;
import org.apache.dubbo.remoting.exchange.support.MultiMessage;

import java.util.LinkedList;
import java.util.Queue;

import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelPromise;
import io.netty.channel.EventLoop;

/**
 * Netty 4 传输中的 {@code Netty4BatchWriteQueue}。
 * 承接 {@link org.apache.dubbo.common.BatchExecutorQueue} 的约定。
 * 主要处理入口为 {@code createWriteQueue}。
 *
 * netty4 batch write queue
 */
public class Netty4BatchWriteQueue extends BatchExecutorQueue<Netty4BatchWriteQueue.MessageTuple> {

    /** 通道。 */
    private final Channel channel;

    private final EventLoop eventLoop;

    /** 由 {@link #prepare} 添加元素的队列通道异步写入凭据。 */
    private final Queue<ChannelPromise> promises = new LinkedList<>();

    /** 由 {@link #flush} 查询的{@code MultiMessage}。 */
    private final MultiMessage multiMessage = MultiMessage.create();

    /**
     * 构造时保存通道。
     *
     * @param channel 通道
     */
    private Netty4BatchWriteQueue(Channel channel) {
        this.channel = channel;
        this.eventLoop = channel.eventLoop();
    }

    /**
     * 结果取自 {@code enqueue(message, channel.newPromise())}。
     *
     * @param message 消息
     */
    public ChannelFuture enqueue(Object message) {
        return enqueue(message, channel.newPromise());
    }

    /**
     * 相关处理委托给 {@code super.enqueue}。
     *
     * @param message 消息
     * @param channelPromise 通道异步写入凭据
     */
    public ChannelFuture enqueue(Object message, ChannelPromise channelPromise) {
        MessageTuple messageTuple = new MessageTuple(message, channelPromise);
        super.enqueue(messageTuple, eventLoop);
        return messageTuple.channelPromise;
    }

    /**
     * 相关处理委托给 {@code multiMessage.addMessage}。
     *
     * @see org.apache.dubbo.common.BatchExecutorQueue#prepare
     */
    @Override
    protected void prepare(MessageTuple item) {
        multiMessage.addMessage(item.originMessage);
        promises.add(item.channelPromise);
    }

    /**
     * 内部调用 {@link #prepare}。
     *
     * @see org.apache.dubbo.common.BatchExecutorQueue#flush
     */
    @Override
    protected void flush(MessageTuple item) {
        prepare(item);
        Object finalMessage = multiMessage;
        if (multiMessage.size() == 1) {
            finalMessage = multiMessage.get(0);
        }
        channel.writeAndFlush(finalMessage).addListener(new ChannelFutureListener() {
            @Override
            public void operationComplete(ChannelFuture future) throws Exception {
                ChannelPromise cp;
                while ((cp = promises.poll()) != null) {
                    if (future.isSuccess()) {
                        cp.setSuccess();
                    } else {
                        cp.setFailure(future.cause());
                    }
                }
            }
        });
        this.multiMessage.removeMessages();
    }

    /**
     * 新建并返回 {@code Netty4BatchWriteQueue}。
     *
     * @param channel 通道
     */
    public static Netty4BatchWriteQueue createWriteQueue(Channel channel) {
        return new Netty4BatchWriteQueue(channel);
    }

    /**
     * 保存Netty 4 传输所需的{@code originMessage}、通道异步写入凭据。
     */
    static class MessageTuple {

        private final Object originMessage;

        /** 通道异步写入凭据。 */
        private final ChannelPromise channelPromise;

        /**
         * 构造时保存{@code originMessage}、通道异步写入凭据。
         *
         * @param channelPromise 通道异步写入凭据
         */
        public MessageTuple(Object originMessage, ChannelPromise channelPromise) {
            this.originMessage = originMessage;
            this.channelPromise = channelPromise;
        }
    }
}
