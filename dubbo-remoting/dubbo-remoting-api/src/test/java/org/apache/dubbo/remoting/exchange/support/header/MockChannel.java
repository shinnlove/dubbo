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
package org.apache.dubbo.remoting.exchange.support.header;

import org.apache.dubbo.common.Parameters;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Client;
import org.apache.dubbo.remoting.RemotingException;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 测试使用的 {@code MockChannel}，以 {@link org.apache.dubbo.remoting.Channel} 作为协作契约。
 */
public class MockChannel implements Channel, Client {

    /** 测试使用的属性集合。 */
    private Map<String, Object> attributes = new HashMap<String, Object>();

    /** 由 {@code close} 更新，{@link #isClosed} 读取。 */
    private volatile boolean closed = false;

    /** 由 {@link #startClose} 更新，{@link #isClosing} 读取。 */
    private volatile boolean closing = false;

    /** 保存 {@link #getReconnectCount} 返回的值。 */
    private volatile int reconnectCount = 0;

    private List<Object> sentObjects = new ArrayList<Object>();

    /**
     * 读取对端地址。该实现固定返回 {@code null}。
     *
     * @return 对端地址
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        return null;
    }

    /**
     * 判断已连接条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isConnected() {
        return false;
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
     * 读取URL。该实现固定返回 {@code null}。
     *
     * @return URL
     */
    @Override
    public URL getUrl() {
        return null;
    }

    /**
     * 读取通道处理器。该实现固定返回 {@code null}。
     *
     * @return 通道处理器
     */
    @Override
    public ChannelHandler getChannelHandler() {
        return null;
    }

    /**
     * 读取本地地址。该实现固定返回 {@code null}。
     *
     * @return 本地地址
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return null;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code sentObjects.add(message)}。
     *
     * @param message 消息
     */
    @Override
    public void send(Object message) throws RemotingException {
        sentObjects.add(message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code sentObjects.add(message)}。
     *
     * @param message 消息
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        sentObjects.add(message);
    }

    /**
     * 将 {@code true} 保存到字段 {@code closed}。
     */
    @Override
    public void close() {
        closed = true;
    }

    /**
     * 将 {@code true} 保存到字段 {@code closed}。
     *
     * @param timeout 超时时间
     */
    @Override
    public void close(int timeout) {
        closed = true;
    }

    /**
     * 将 {@code true} 保存到字段 {@code closing}。
     */
    @Override
    public void startClose() {
        closing = true;
    }

    /**
     * 读取关闭标志。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isClosed() {
        return closed;
    }

    /**
     * 结果取自 {@code Collections.unmodifiableList(sentObjects)}。
     */
    public List<Object> getSentObjects() {
        return Collections.unmodifiableList(sentObjects);
    }

    /**
     * 返回字段 {@code closing}。
     *
     * @return 条件是否成立
     */
    public boolean isClosing() {
        return closing;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 本次操作使用的 URL
     */
    @Override
    public void reset(URL url) {}

    @Override
    public void reconnect() throws RemotingException {
        reconnectCount++;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param parameters 参数集合
     */
    @Override
    public void reset(Parameters parameters) {}

    /**
     * 读取重连数量。
     *
     * @return 重连数量
     */
    public int getReconnectCount() {
        return reconnectCount;
    }
}
