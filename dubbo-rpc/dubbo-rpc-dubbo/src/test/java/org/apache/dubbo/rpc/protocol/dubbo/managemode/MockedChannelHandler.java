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
package org.apache.dubbo.rpc.protocol.dubbo.managemode;

import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;

import java.util.Collections;
import java.util.Set;

/**
 * 测试使用的 {@code MockedChannelHandler}，以 {@link org.apache.dubbo.remoting.ChannelHandler} 作为协作契约。
 */
public class MockedChannelHandler implements ChannelHandler {
    //    ConcurrentMap<String, Channel> channels = new ConcurrentHashMap<String, Channel>();

    /** 测试使用的通道集合。 */
    ConcurrentHashSet<Channel> channels = new ConcurrentHashSet<Channel>();

    /**
     * 将处理委托给下层对象。具体调用 {@code channels.add(channel)}。
     *
     * @param channel 通道
     */
    @Override
    public void connected(Channel channel) throws RemotingException {
        channels.add(channel);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code channels.remove(channel)}。
     *
     * @param channel 通道
     */
    @Override
    public void disconnected(Channel channel) throws RemotingException {
        channels.remove(channel);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code channel.send(message)}。
     *
     * @param channel 通道
     * @param message 消息
     */
    @Override
    public void sent(Channel channel, Object message) throws RemotingException {
        channel.send(message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code channel.send(message)}。
     *
     * @param channel 通道
     * @param message 消息
     */
    @Override
    public void received(Channel channel, Object message) throws RemotingException {
        // echo
        channel.send(message);
    }

    @Override
    public void caught(Channel channel, Throwable exception) throws RemotingException {
        throw new RemotingException(channel, exception);
    }

    /**
     * 读取通道集合。结果取自 {@code Collections.unmodifiableSet(channels)}。
     *
     * @return 通道集合
     */
    public Set<Channel> getChannels() {
        return Collections.unmodifiableSet(channels);
    }
}
