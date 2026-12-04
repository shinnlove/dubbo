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
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Client;
import org.apache.dubbo.remoting.RemotingException;

import java.net.InetSocketAddress;

/**
 * 网络传输与通道事件中的 {@code ClientDelegate}。
 * 承接 {@link org.apache.dubbo.remoting.Client} 的约定。
 * 主要处理入口为 {@code startClose}。
 */
public class ClientDelegate implements Client {

    /** 客户端。由 {@link #setClient} 更新，{@link #getClient} 读取。 */
    private transient Client client;

    public ClientDelegate() {}

    /**
     * 使用客户端 创建 {@code ClientDelegate}。
     *
     * @param client 客户端
     */
    public ClientDelegate(Client client) {
        setClient(client);
    }

    /**
     * 读取客户端。
     *
     * @return 客户端
     */
    public Client getClient() {
        return client;
    }

    /**
     * 设置客户端。
     *
     * @param client 客户端
     */
    public void setClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("client == null");
        }
        this.client = client;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.reset(url)}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.Resetable#reset
     */
    @Override
    public void reset(URL url) {
        client.reset(url);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code reset(getUrl().addParameters(parameters.getParameters()))}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.remoting.Client#reset
     */
    @Override
    @Deprecated
    public void reset(org.apache.dubbo.common.Parameters parameters) {
        reset(getUrl().addParameters(parameters.getParameters()));
    }

    /**
     * 读取URL。结果取自 {@code client.getUrl()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getUrl
     */
    @Override
    public URL getUrl() {
        return client.getUrl();
    }

    /**
     * 读取对端地址。结果取自 {@code client.getRemoteAddress()}。
     *
     * @see org.apache.dubbo.remoting.Channel#getRemoteAddress
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        return client.getRemoteAddress();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.reconnect()}。
     *
     * @see org.apache.dubbo.remoting.Client#reconnect
     */
    @Override
    public void reconnect() throws RemotingException {
        client.reconnect();
    }

    /**
     * 读取通道处理器。结果取自 {@code client.getChannelHandler()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getChannelHandler
     */
    @Override
    public ChannelHandler getChannelHandler() {
        return client.getChannelHandler();
    }

    /**
     * 判断已连接条件是否成立。判定条件为 {@code client.isConnected()}。
     *
     * @see org.apache.dubbo.remoting.Channel#isConnected
     */
    @Override
    public boolean isConnected() {
        return client.isConnected();
    }

    /**
     * 读取本地地址。结果取自 {@code client.getLocalAddress()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return client.getLocalAddress();
    }

    /**
     * 检查当前对象是否包含属性。判定条件为 {@code client.hasAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#hasAttribute
     */
    @Override
    public boolean hasAttribute(String key) {
        return client.hasAttribute(key);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.send(message)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object)
     */
    @Override
    public void send(Object message) throws RemotingException {
        client.send(message);
    }

    /**
     * 读取属性。结果取自 {@code client.getAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#getAttribute
     */
    @Override
    public Object getAttribute(String key) {
        return client.getAttribute(key);
    }

    /**
     * 设置属性。具体调用 {@code client.setAttribute(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.remoting.Channel#setAttribute
     */
    @Override
    public void setAttribute(String key, Object value) {
        client.setAttribute(key, value);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.send(message, sent)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        client.send(message, sent);
    }

    /**
     * 移除属性。具体调用 {@code client.removeAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#removeAttribute
     */
    @Override
    public void removeAttribute(String key) {
        client.removeAttribute(key);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.close()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#close()
     */
    @Override
    public void close() {
        client.close();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.close(timeout)}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.Endpoint#close(int)
     */
    @Override
    public void close(int timeout) {
        client.close(timeout);
    }

    /**
     * 启动关闭。具体调用 {@code client.startClose()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#startClose
     */
    @Override
    public void startClose() {
        client.startClose();
    }

    /**
     * 判断关闭条件是否成立。判定条件为 {@code client.isClosed()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#isClosed
     */
    @Override
    public boolean isClosed() {
        return client.isClosed();
    }
}
