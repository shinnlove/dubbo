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

import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;

/**
 * 网络传输与通道事件中的适配器。承接 {@link org.apache.dubbo.remoting.ChannelHandler} 的约定。
 *
 * ChannelHandlerAdapter.
 */
public class ChannelHandlerAdapter implements ChannelHandler {

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#connected
     */
    @Override
    public void connected(Channel channel) throws RemotingException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#disconnected
     */
    @Override
    public void disconnected(Channel channel) throws RemotingException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#sent
     */
    @Override
    public void sent(Channel channel, Object message) throws RemotingException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#received
     */
    @Override
    public void received(Channel channel, Object message) throws RemotingException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @param exception 异常
     * @see org.apache.dubbo.remoting.ChannelHandler#caught
     */
    @Override
    public void caught(Channel channel, Throwable exception) throws RemotingException {}
}
