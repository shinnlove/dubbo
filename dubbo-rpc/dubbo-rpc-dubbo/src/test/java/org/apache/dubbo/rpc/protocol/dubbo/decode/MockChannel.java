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
package org.apache.dubbo.rpc.protocol.dubbo.decode;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.url.component.ServiceConfigURL;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;

import java.net.InetSocketAddress;
import java.util.function.Consumer;

/**
 * 测试使用的 {@code MockChannel}，以 {@link org.apache.dubbo.remoting.Channel} 作为协作契约。
 */
public class MockChannel implements Channel {
    /** 测试使用的消费者。 */
    private Consumer consumer;

    public MockChannel() {}

    /**
     * 构造时保存消费者。
     *
     * @param consumer 消费者
     */
    public MockChannel(Consumer consumer) {
        this.consumer = consumer;
    }

    /**
     * 新建并返回 {@code InetSocketAddress}。读取对端地址。
     *
     * @return 对端地址
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        return new InetSocketAddress(NetUtils.getAvailablePort());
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
     * 检查当前对象是否包含属性。该实现固定返回 {@code false}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    @Override
    public boolean hasAttribute(String key) {
        return false;
    }

    /**
     * 读取属性。该实现固定返回 {@code null}。
     *
     * @param key 键
     * @return 属性
     */
    @Override
    public Object getAttribute(String key) {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public void setAttribute(String key, Object value) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param key 键
     */
    @Override
    public void removeAttribute(String key) {}

    /**
     * 新建并返回 {@code ServiceConfigURL}。读取URL。
     *
     * @return URL
     */
    @Override
    public URL getUrl() {
        return new ServiceConfigURL("dubbo", "localhost", 20880);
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
     * 新建并返回 {@code InetSocketAddress}。读取本地地址。
     *
     * @return 本地地址
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return new InetSocketAddress(20883);
    }

    /**
     * 相关处理委托给 {@code consumer.accept}。
     *
     * @param message 消息
     */
    @Override
    public void send(Object message) throws RemotingException {
        if (consumer != null) {
            consumer.accept(message);
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param message 消息
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void close() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param timeout 超时时间
     */
    @Override
    public void close(int timeout) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void startClose() {}

    /**
     * 判断关闭条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isClosed() {
        return false;
    }
}
