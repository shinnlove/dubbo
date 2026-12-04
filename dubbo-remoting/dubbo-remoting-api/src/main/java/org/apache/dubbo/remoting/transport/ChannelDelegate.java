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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;

import java.net.InetSocketAddress;

/**
 * 网络传输与通道事件中的 {@code ChannelDelegate}。
 * 承接 {@link org.apache.dubbo.remoting.Channel} 的约定。
 * 主要处理入口为 {@code startClose}。
 */
public class ChannelDelegate implements Channel {

    /** 通道。由 {@link #setChannel} 更新，{@link #getChannel} 读取。 */
    private transient Channel channel;

    public ChannelDelegate() {}

    /**
     * 使用通道 创建 {@code ChannelDelegate}。
     *
     * @param channel 通道
     */
    public ChannelDelegate(Channel channel) {
        setChannel(channel);
    }

    /**
     * 读取通道。
     *
     * @return 通道
     */
    public Channel getChannel() {
        return channel;
    }

    /**
     * 设置通道。
     *
     * @param channel 通道
     */
    public void setChannel(Channel channel) {
        if (channel == null) {
            throw new IllegalArgumentException("channel == null");
        }
        this.channel = channel;
    }

    /**
     * 读取URL。结果取自 {@code channel.getUrl()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getUrl
     */
    @Override
    public URL getUrl() {
        return channel.getUrl();
    }

    /**
     * 读取对端地址。结果取自 {@code channel.getRemoteAddress()}。
     *
     * @see org.apache.dubbo.remoting.Channel#getRemoteAddress
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        return channel.getRemoteAddress();
    }

    /**
     * 读取通道处理器。结果取自 {@code channel.getChannelHandler()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getChannelHandler
     */
    @Override
    public ChannelHandler getChannelHandler() {
        return channel.getChannelHandler();
    }

    /**
     * 判断已连接条件是否成立。判定条件为 {@code channel.isConnected()}。
     *
     * @see org.apache.dubbo.remoting.Channel#isConnected
     */
    @Override
    public boolean isConnected() {
        return channel.isConnected();
    }

    /**
     * 读取本地地址。结果取自 {@code channel.getLocalAddress()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return channel.getLocalAddress();
    }

    /**
     * 检查当前对象是否包含属性。判定条件为 {@code channel.hasAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#hasAttribute
     */
    @Override
    public boolean hasAttribute(String key) {
        return channel.hasAttribute(key);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code channel.send(message)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object)
     */
    @Override
    public void send(Object message) throws RemotingException {
        channel.send(message);
    }

    /**
     * 读取属性。结果取自 {@code channel.getAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#getAttribute
     */
    @Override
    public Object getAttribute(String key) {
        return channel.getAttribute(key);
    }

    /**
     * 设置属性。具体调用 {@code channel.setAttribute(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.remoting.Channel#setAttribute
     */
    @Override
    public void setAttribute(String key, Object value) {
        channel.setAttribute(key, value);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code channel.send(message, sent)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        channel.send(message, sent);
    }

    /**
     * 移除属性。具体调用 {@code channel.removeAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#removeAttribute
     */
    @Override
    public void removeAttribute(String key) {
        channel.removeAttribute(key);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code channel.close()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#close()
     */
    @Override
    public void close() {
        channel.close();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code channel.close(timeout)}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.Endpoint#close(int)
     */
    @Override
    public void close(int timeout) {
        channel.close(timeout);
    }

    /**
     * 启动关闭。具体调用 {@code channel.startClose()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#startClose
     */
    @Override
    public void startClose() {
        channel.startClose();
    }

    /**
     * 判断关闭条件是否成立。判定条件为 {@code channel.isClosed()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#isClosed
     */
    @Override
    public boolean isClosed() {
        return channel.isClosed();
    }
}
