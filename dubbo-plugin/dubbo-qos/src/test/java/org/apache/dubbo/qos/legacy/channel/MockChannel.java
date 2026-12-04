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
package org.apache.dubbo.qos.legacy.channel;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

/**
 * 测试使用的 {@code MockChannel}，以 {@link org.apache.dubbo.remoting.Channel} 作为协作契约。
 */
public class MockChannel implements Channel {
    public static final String ERROR_WHEN_SEND = "error_when_send";

    /** 保存 {@link #getLocalAddress} 返回的值。 */
    InetSocketAddress localAddress;

    /** 保存 {@link #getRemoteAddress} 返回的值。 */
    InetSocketAddress remoteAddress;

    /** 保存 {@link #getUrl} 返回的值。 */
    private URL remoteUrl;

    /** 保存 {@link #getChannelHandler} 返回的值。 */
    private ChannelHandler handler;

    /** 由 {@code close} 更新，{@link #isClosed} 读取。 */
    private boolean isClosed;

    /** 由 {@link #startClose} 更新的状态。 */
    private volatile boolean closing;

    /** 测试使用的属性集合。 */
    private Map<String, Object> attributes = new HashMap<String, Object>(1);

    /** 保存 {@link #getReceivedObjects} 返回的值。 */
    private List<Object> receivedObjects = new LinkedList<>();

    private CountDownLatch latch;

    public MockChannel() {}

    /**
     * 构造时保存远端URL。
     *
     * @param remoteUrl 远端URL
     */
    public MockChannel(URL remoteUrl) {
        this.remoteUrl = remoteUrl;
    }

    /**
     * 构造时保存远端URL、{@code latch}。
     *
     * @param remoteUrl 远端URL
     */
    public MockChannel(URL remoteUrl, CountDownLatch latch) {
        this.remoteUrl = remoteUrl;
        this.latch = latch;
    }

    /**
     * 构造时保存处理器。
     *
     * @param handler 处理器
     */
    public MockChannel(ChannelHandler handler) {
        this.handler = handler;
    }

    /**
     * 读取远端URL。
     *
     * @return URL
     */
    @Override
    public URL getUrl() {
        return remoteUrl;
    }

    /**
     * 读取处理器。
     *
     * @return 通道处理器
     */
    @Override
    public ChannelHandler getChannelHandler() {
        return handler;
    }

    /**
     * 读取本地地址。
     *
     * @return 本地地址
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return localAddress;
    }

    /**
     * {@code remoteUrl.getParameter(ERROR_WHEN_SEND, Boolean.FALSE)} 成立时抛出 {@code RemotingException}。
     * 通过 {@code receivedObjects} 追加条目。
     *
     * @param message 消息
     */
    @Override
    public void send(Object message) throws RemotingException {
        if (remoteUrl.getParameter(ERROR_WHEN_SEND, Boolean.FALSE)) {
            throw new RemotingException(localAddress, remoteAddress, "mock error");
        } else {
            receivedObjects.add(message);
            if (latch != null) {
                latch.countDown();
            }
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code send(message)}。
     *
     * @param message 消息
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        send(message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code close(0)}。
     */
    @Override
    public void close() {
        close(0);
    }

    /**
     * 将 {@code true} 保存到字段 {@code isClosed}。
     *
     * @param timeout 超时时间
     */
    @Override
    public void close(int timeout) {
        isClosed = true;
    }

    /**
     * 将 {@code true} 保存到字段 {@code closing}。
     */
    @Override
    public void startClose() {
        closing = true;
    }

    /**
     * 返回字段 {@code isClosed}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isClosed() {
        return isClosed;
    }

    /**
     * 读取对端地址。
     *
     * @return 对端地址
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        return remoteAddress;
    }

    /**
     * 返回字段 {@code isClosed}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isConnected() {
        return isClosed;
    }

    /**
     * 检查当前对象是否包含属性。判定条件为 {@code attributes.containsKey(key)}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    @Override
    public boolean hasAttribute(String key) {
        return attributes.containsKey(key);
    }

    /**
     * 读取属性。结果取自 {@code attributes.get(key)}。
     *
     * @param key 键
     * @return 属性
     */
    @Override
    public Object getAttribute(String key) {
        return attributes.get(key);
    }

    /**
     * 设置属性。具体调用 {@code attributes.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }

    /**
     * 移除属性。具体调用 {@code attributes.remove(key)}。
     *
     * @param key 键
     */
    @Override
    public void removeAttribute(String key) {
        attributes.remove(key);
    }

    /**
     * 返回字段 {@code receivedObjects}。
     */
    public List<Object> getReceivedObjects() {
        return receivedObjects;
    }
}
