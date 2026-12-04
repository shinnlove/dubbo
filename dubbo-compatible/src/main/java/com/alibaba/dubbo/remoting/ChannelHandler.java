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
package com.alibaba.dubbo.remoting;

import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.RemotingException;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.remoting.ChannelHandler}。
 */
@Deprecated
public interface ChannelHandler extends org.apache.dubbo.remoting.ChannelHandler {

    /**
     * 实现 {@code connected} 时以通道为输入。
     *
     * @param channel 通道
     */
    void connected(com.alibaba.dubbo.remoting.Channel channel) throws com.alibaba.dubbo.remoting.RemotingException;

    /**
     * 实现 {@code disconnected} 时以通道为输入。
     *
     * @param channel 通道
     */
    void disconnected(com.alibaba.dubbo.remoting.Channel channel) throws com.alibaba.dubbo.remoting.RemotingException;

    /**
     * 实现 {@code sent} 时以通道、消息为输入。
     *
     * @param channel 通道
     * @param message 消息
     */
    void sent(com.alibaba.dubbo.remoting.Channel channel, Object message)
            throws com.alibaba.dubbo.remoting.RemotingException;

    /**
     * 实现 {@code received} 时以通道、消息为输入。
     *
     * @param channel 通道
     * @param message 消息
     */
    void received(com.alibaba.dubbo.remoting.Channel channel, Object message)
            throws com.alibaba.dubbo.remoting.RemotingException;

    /**
     * 实现 {@code caught} 时以通道、异常为输入。
     *
     * @param channel 通道
     * @param exception 异常
     */
    void caught(com.alibaba.dubbo.remoting.Channel channel, Throwable exception)
            throws com.alibaba.dubbo.remoting.RemotingException;

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#connected
     */
    @Override
    default void connected(Channel channel) throws RemotingException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#disconnected
     */
    @Override
    default void disconnected(Channel channel) throws RemotingException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#sent
     */
    @Override
    default void sent(Channel channel, Object message) throws RemotingException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#received
     */
    @Override
    default void received(Channel channel, Object message) throws RemotingException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @param exception 异常
     * @see org.apache.dubbo.remoting.ChannelHandler#caught
     */
    @Override
    default void caught(Channel channel, Throwable exception) throws RemotingException {}
}
