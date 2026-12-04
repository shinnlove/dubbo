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
package org.apache.dubbo.remoting.transport.dispatcher.all;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.ExecutionException;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.transport.dispatcher.ChannelEventRunnable;
import org.apache.dubbo.remoting.transport.dispatcher.ChannelEventRunnable.ChannelState;
import org.apache.dubbo.remoting.transport.dispatcher.WrappedChannelHandler;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

/**
 * all 分派策略的通道处理器，把相应通道事件包装成任务并送入执行器，让后续协议或业务处理可以离开 I/O 线程。
 */
public class AllChannelHandler extends WrappedChannelHandler {

    /**
     * 将 {@code handler, url} 传给父类构造器。
     *
     * @param handler 处理器
     * @param url 本次操作使用的 URL
     */
    public AllChannelHandler(ChannelHandler handler, URL url) {
        super(handler, url);
    }

    /**
     * 相关处理委托给 {@code executor.execute}。
     *
     * @param channel 通道
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.transport.dispatcher.WrappedChannelHandler#connected
     */
    @Override
    public void connected(Channel channel) throws RemotingException {
        ExecutorService executor = getSharedExecutorService();
        try {
            executor.execute(new ChannelEventRunnable(channel, handler, ChannelState.CONNECTED));
        } catch (Throwable t) {
            throw new ExecutionException(
                    "connect event", channel, getClass() + " error when process connected event .", t);
        }
    }

    /**
     * 相关处理委托给 {@code executor.execute}。
     *
     * @param channel 通道
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.transport.dispatcher.WrappedChannelHandler#disconnected
     */
    @Override
    public void disconnected(Channel channel) throws RemotingException {
        ExecutorService executor = getSharedExecutorService();
        try {
            executor.execute(new ChannelEventRunnable(channel, handler, ChannelState.DISCONNECTED));
        } catch (Throwable t) {
            throw new ExecutionException(
                    "disconnect event", channel, getClass() + " error when process disconnected event .", t);
        }
    }

    /**
     * 相关处理委托给 {@code executor.execute}。
     *
     * @param channel 通道
     * @param message 消息
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.transport.dispatcher.WrappedChannelHandler#received
     */
    @Override
    public void received(Channel channel, Object message) throws RemotingException {
        ExecutorService executor = getPreferredExecutorService(message);
        try {
            executor.execute(new ChannelEventRunnable(channel, handler, ChannelState.RECEIVED, message));
        } catch (Throwable t) {
            if (message instanceof Request && t instanceof RejectedExecutionException) {
                sendFeedback(channel, (Request) message, t);
                return;
            }
            throw new ExecutionException(message, channel, getClass() + " error when process received event .", t);
        }
    }

    /**
     * 相关处理委托给 {@code executor.execute}。
     *
     * @param channel 通道
     * @param exception 异常
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.transport.dispatcher.WrappedChannelHandler#caught
     */
    @Override
    public void caught(Channel channel, Throwable exception) throws RemotingException {
        ExecutorService executor = getSharedExecutorService();
        try {
            executor.execute(new ChannelEventRunnable(channel, handler, ChannelState.CAUGHT, exception));
        } catch (Throwable t) {
            throw new ExecutionException("caught event", channel, getClass() + " error when process caught event .", t);
        }
    }
}
