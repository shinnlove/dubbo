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
package org.apache.dubbo.rpc.protocol.dubbo.decode;

import org.apache.dubbo.remoting.ChannelHandler;

import java.util.function.Consumer;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;

/**
 * 测试使用的 {@code MockHandler}，以 {@code ChannelDuplexHandler} 作为协作契约。
 */
public class MockHandler extends ChannelDuplexHandler {
    /** 测试使用的消费者。 */
    private final Consumer consumer;

    /** 测试使用的处理器。 */
    private final ChannelHandler handler;

    /**
     * 构造时保存消费者、处理器。
     *
     * @param consumer 消费者
     * @param handler 处理器
     */
    public MockHandler(Consumer consumer, ChannelHandler handler) {
        this.consumer = consumer;
        this.handler = handler;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.handler.received(new MockChannel(consumer), msg)}。
     *
     * @param ctx 当前上下文
     * @param msg 消息
     */
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        this.handler.received(new MockChannel(consumer), msg);
    }
}
