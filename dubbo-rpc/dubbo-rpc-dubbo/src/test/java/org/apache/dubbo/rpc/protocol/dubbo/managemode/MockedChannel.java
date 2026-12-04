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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试使用的 {@code MockedChannel}，以 {@link org.apache.dubbo.remoting.Channel} 作为协作契约。
 */
public class MockedChannel implements Channel {
    /** 由 {@code close} 更新，{@link #isClosed} 读取。 */
    private boolean isClosed;

    /** 由 {@link #startClose} 更新的状态。 */
    private volatile boolean closing = false;

    /** 保存 {@link #getUrl} 返回的值。 */
    private URL url;

    /** 保存 {@link #getChannelHandler} 返回的值。 */
    private ChannelHandler handler;

    /** 测试使用的映射表。 */
    private Map<String, Object> map = new HashMap<String, Object>();

    /**
     * 初始化 {@code MockedChannel}。
     */
    public MockedChannel() {
        super();
    }

    /**
     * 读取URL。
     *
     * @return URL
     */
    @Override
    public URL getUrl() {
        return url;
    }

    /**
     * 读取处理器。
     *
     * @return 通道处理器
     */
    @Override
    public ChannelHandler getChannelHandler() {

        return this.handler;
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
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param message 消息
     */
    @Override
    public void send(Object message) throws RemotingException {}

    /**
     * 将处理委托给下层对象。具体调用 {@code this.send(message)}。
     *
     * @param message 消息
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        this.send(message);
    }

    /**
     * 将 {@code true} 保存到字段 {@code isClosed}。
     */
    @Override
    public void close() {
        isClosed = true;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.close()}。
     *
     * @param timeout 超时时间
     */
    @Override
    public void close(int timeout) {
        this.close();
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
     * 检查当前对象是否包含属性。判定条件为 {@code map.containsKey(key)}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    @Override
    public boolean hasAttribute(String key) {
        return map.containsKey(key);
    }

    /**
     * 读取属性。结果取自 {@code map.get(key)}。
     *
     * @param key 键
     * @return 属性
     */
    @Override
    public Object getAttribute(String key) {
        return map.get(key);
    }

    /**
     * 设置属性。具体调用 {@code map.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public void setAttribute(String key, Object value) {
        map.put(key, value);
    }

    /**
     * 移除属性。具体调用 {@code map.remove(key)}。
     *
     * @param key 键
     */
    @Override
    public void removeAttribute(String key) {
        map.remove(key);
    }
}
