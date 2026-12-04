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
package org.apache.dubbo.remoting.exchange.support;

import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;
import org.apache.dubbo.remoting.exchange.ExchangeHandler;
import org.apache.dubbo.remoting.telnet.TelnetHandler;
import org.apache.dubbo.remoting.telnet.support.TelnetHandlerAdapter;
import org.apache.dubbo.remoting.transport.ChannelHandlerDispatcher;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.concurrent.CompletableFuture;

/**
 * 请求与应答的关联中的 {@code ExchangeHandlerDispatcher}。
 * 承接 {@link org.apache.dubbo.remoting.exchange.ExchangeHandler} 的约定。
 */
public class ExchangeHandlerDispatcher implements ExchangeHandler {

    /** 在 {@link #addReplier} 中通过 {@code addReplier} 访问的 {@code ReplierDispatcher}。 */
    private final ReplierDispatcher replierDispatcher;

    /** 处理器分派器。 */
    private final ChannelHandlerDispatcher handlerDispatcher;

    /** 在 {@link #telnet} 中通过 {@code telnet} 访问的 {@code TelnetHandler}。 */
    private final TelnetHandler telnetHandler;

    /**
     * 沿用本类的构造流程，以 {@code FrameworkModel.defaultModel(), null, (ChannelHandler) null} 作为委托参数。
     */
    public ExchangeHandlerDispatcher() {
        this(FrameworkModel.defaultModel(), null, (ChannelHandler) null);
    }

    /**
     * 沿用本类的构造流程，以 {@code FrameworkModel.defaultModel(), replier, (ChannelHandler) null} 作为委托参数。
     */
    public ExchangeHandlerDispatcher(Replier<?> replier) {
        this(FrameworkModel.defaultModel(), replier, (ChannelHandler) null);
    }

    /**
     * 沿用本类的构造流程，以 {@code FrameworkModel.defaultModel(), null, handlers} 作为委托参数。
     */
    public ExchangeHandlerDispatcher(ChannelHandler... handlers) {
        this(FrameworkModel.defaultModel(), null, handlers);
    }

    /**
     * 使用框架作用域模型、{@code replier}、{@code handlers} 创建 {@code ExchangeHandlerDispatcher}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public ExchangeHandlerDispatcher(FrameworkModel frameworkModel, Replier<?> replier, ChannelHandler... handlers) {
        replierDispatcher = new ReplierDispatcher(replier);
        handlerDispatcher = new ChannelHandlerDispatcher(handlers);
        telnetHandler = new TelnetHandlerAdapter(frameworkModel);
    }

    /**
     * 添加通道处理器。相关处理委托给 {@code handlerDispatcher.addChannelHandler}。
     *
     * @param handler 处理器
     */
    public ExchangeHandlerDispatcher addChannelHandler(ChannelHandler handler) {
        handlerDispatcher.addChannelHandler(handler);
        return this;
    }

    /**
     * 移除通道处理器。相关处理委托给 {@code handlerDispatcher.removeChannelHandler}。
     *
     * @param handler 处理器
     */
    public ExchangeHandlerDispatcher removeChannelHandler(ChannelHandler handler) {
        handlerDispatcher.removeChannelHandler(handler);
        return this;
    }

    /**
     * 相关处理委托给 {@code replierDispatcher.addReplier}。
     *
     * @param type 类型
     */
    public <T> ExchangeHandlerDispatcher addReplier(Class<T> type, Replier<T> replier) {
        replierDispatcher.addReplier(type, replier);
        return this;
    }

    /**
     * 相关处理委托给 {@code replierDispatcher.removeReplier}。
     *
     * @param type 类型
     */
    public <T> ExchangeHandlerDispatcher removeReplier(Class<T> type) {
        replierDispatcher.removeReplier(type);
        return this;
    }

    /**
     * 相关处理委托给 {@code CompletableFuture.completedFuture}。
     *
     * @param channel 通道
     * @param request 请求
     * @see org.apache.dubbo.remoting.exchange.ExchangeHandler#reply
     */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public CompletableFuture<Object> reply(ExchangeChannel channel, Object request) throws RemotingException {
        return CompletableFuture.completedFuture(((Replier) replierDispatcher).reply(channel, request));
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handlerDispatcher.connected(channel)}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#connected
     */
    @Override
    public void connected(Channel channel) {
        handlerDispatcher.connected(channel);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handlerDispatcher.disconnected(channel)}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#disconnected
     */
    @Override
    public void disconnected(Channel channel) {
        handlerDispatcher.disconnected(channel);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handlerDispatcher.sent(channel, message)}。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#sent
     */
    @Override
    public void sent(Channel channel, Object message) {
        handlerDispatcher.sent(channel, message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handlerDispatcher.received(channel, message)}。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#received
     */
    @Override
    public void received(Channel channel, Object message) {
        handlerDispatcher.received(channel, message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handlerDispatcher.caught(channel, exception)}。
     *
     * @param channel 通道
     * @param exception 异常
     * @see org.apache.dubbo.remoting.ChannelHandler#caught
     */
    @Override
    public void caught(Channel channel, Throwable exception) {
        handlerDispatcher.caught(channel, exception);
    }

    /**
     * 结果取自 {@code telnetHandler.telnet(channel, message)}。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.telnet.TelnetHandler#telnet
     */
    @Override
    public String telnet(Channel channel, String message) throws RemotingException {
        return telnetHandler.telnet(channel, message);
    }
}
