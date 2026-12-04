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
import org.apache.dubbo.remoting.ChannelEvent;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.RemotingServer;

import java.net.InetSocketAddress;
import java.util.Collection;

/**
 * 网络传输与通道事件中的 {@code ServerDelegate}。
 * 承接 {@link org.apache.dubbo.remoting.RemotingServer} 的约定。
 * 主要处理入口为 {@code startClose}。
 *
 * ServerDelegate
 *
 *
 */
public class ServerDelegate implements RemotingServer {

    /** 服务端。由 {@link #setServer} 更新，{@link #getServer} 读取。 */
    private transient RemotingServer server;

    public ServerDelegate() {}

    /**
     * 使用服务端 创建 {@code ServerDelegate}。
     *
     * @param server 服务端
     */
    public ServerDelegate(RemotingServer server) {
        setServer(server);
    }

    /**
     * 读取服务端。
     *
     * @return 服务端
     */
    public RemotingServer getServer() {
        return server;
    }

    /**
     * 设置服务端。
     *
     * @param server 服务端
     */
    public void setServer(RemotingServer server) {
        this.server = server;
    }

    /**
     * 检查当前状态。判定条件为 {@code server.isBound()}。
     *
     * @see org.apache.dubbo.remoting.RemotingServer#isBound
     */
    @Override
    public boolean isBound() {
        return server.isBound();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code server.reset(url)}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.Resetable#reset
     */
    @Override
    public void reset(URL url) {
        server.reset(url);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code reset(getUrl().addParameters(parameters.getParameters()))}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.remoting.RemotingServer#reset
     */
    @Override
    @Deprecated
    public void reset(org.apache.dubbo.common.Parameters parameters) {
        reset(getUrl().addParameters(parameters.getParameters()));
    }

    /**
     * 读取通道集合。结果取自 {@code server.getChannels()}。
     *
     * @see org.apache.dubbo.remoting.RemotingServer#getChannels
     */
    @Override
    public Collection<Channel> getChannels() {
        return server.getChannels();
    }

    /**
     * 读取通道。结果取自 {@code server.getChannel(remoteAddress)}。
     *
     * @param remoteAddress 对端地址
     * @see org.apache.dubbo.remoting.RemotingServer#getChannel
     */
    @Override
    public Channel getChannel(InetSocketAddress remoteAddress) {
        return server.getChannel(remoteAddress);
    }

    /**
     * 读取URL。结果取自 {@code server.getUrl()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getUrl
     */
    @Override
    public URL getUrl() {
        return server.getUrl();
    }

    /**
     * 读取通道处理器。结果取自 {@code server.getChannelHandler()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getChannelHandler
     */
    @Override
    public ChannelHandler getChannelHandler() {
        return server.getChannelHandler();
    }

    /**
     * 读取本地地址。结果取自 {@code server.getLocalAddress()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return server.getLocalAddress();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code server.send(message)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object)
     */
    @Override
    public void send(Object message) throws RemotingException {
        server.send(message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code server.send(message, sent)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        server.send(message, sent);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code server.close()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#close()
     */
    @Override
    public void close() {
        server.close();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code server.close(timeout)}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.Endpoint#close(int)
     */
    @Override
    public void close(int timeout) {
        server.close(timeout);
    }

    /**
     * 启动关闭。具体调用 {@code server.startClose()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#startClose
     */
    @Override
    public void startClose() {
        server.startClose();
    }

    /**
     * 判断关闭条件是否成立。判定条件为 {@code server.isClosed()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#isClosed
     */
    @Override
    public boolean isClosed() {
        return server.isClosed();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code server.fireChannelEvent(event)}。
     *
     * @param event 事件
     * @see org.apache.dubbo.remoting.RemotingServer#fireChannelEvent
     */
    @Override
    public void fireChannelEvent(ChannelEvent event) {
        server.fireChannelEvent(event);
    }
}
