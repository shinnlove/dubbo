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
package org.apache.dubbo.remoting.transport;

import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;

/**
 * 网络传输与通道事件中的 {@code AbstractChannelHandlerDelegate}。
 * 承接 {@link org.apache.dubbo.remoting.transport.ChannelHandlerDelegate} 的约定。
 */
public abstract class AbstractChannelHandlerDelegate implements ChannelHandlerDelegate {

    /** 处理器。保存 {@link #getHandler} 返回的值。 */
    protected ChannelHandler handler;

    /**
     * 构造时保存处理器。
     *
     * @param handler 处理器
     */
    protected AbstractChannelHandlerDelegate(ChannelHandler handler) {
        Assert.notNull(handler, "handler == null");
        this.handler = handler;
    }

    /**
     * 读取处理器。
     * {@code handler instanceof ChannelHandlerDelegate} 成立时返回 {@code ((ChannelHandlerDelegate) handler).getHandler()}。
     *
     * @see org.apache.dubbo.remoting.transport.ChannelHandlerDelegate#getHandler
     */
    @Override
    public ChannelHandler getHandler() {
        if (handler instanceof ChannelHandlerDelegate) {
            return ((ChannelHandlerDelegate) handler).getHandler();
        }
        return handler;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.connected(channel)}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#connected
     */
    @Override
    public void connected(Channel channel) throws RemotingException {
        handler.connected(channel);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.disconnected(channel)}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#disconnected
     */
    @Override
    public void disconnected(Channel channel) throws RemotingException {
        handler.disconnected(channel);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.sent(channel, message)}。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#sent
     */
    @Override
    public void sent(Channel channel, Object message) throws RemotingException {
        handler.sent(channel, message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.received(channel, message)}。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#received
     */
    @Override
    public void received(Channel channel, Object message) throws RemotingException {
        handler.received(channel, message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.caught(channel, exception)}。
     *
     * @param channel 通道
     * @param exception 异常
     * @see org.apache.dubbo.remoting.ChannelHandler#caught
     */
    @Override
    public void caught(Channel channel, Throwable exception) throws RemotingException {
        handler.caught(channel, exception);
    }
}
