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
package org.apache.dubbo.remoting.transport.netty;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.transport.AbstractChannel;
import org.apache.dubbo.remoting.utils.PayloadDropper;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.jboss.netty.channel.ChannelFuture;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_TIMEOUT;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_CLOSE;

/**
 * 网络传输与通道事件中的 {@code NettyChannel}。
 * 承接 {@link org.apache.dubbo.remoting.transport.AbstractChannel} 的约定。
 *
 * NettyChannel.
 */
final class NettyChannel extends AbstractChannel {

    /** 记录 NettyChannel 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(NettyChannel.class);

    private static final ConcurrentMap<org.jboss.netty.channel.Channel, NettyChannel> CHANNEL_MAP =
            new ConcurrentHashMap<>();

    /** 通道。 */
    private final org.jboss.netty.channel.Channel channel;

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private final Map<String, Object> attributes = new ConcurrentHashMap<>();

    /**
     * 构造时保存通道。
     *
     * @param channel 通道
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    private NettyChannel(org.jboss.netty.channel.Channel channel, URL url, ChannelHandler handler) {
        super(url, handler);
        if (channel == null) {
            throw new IllegalArgumentException("netty channel == null;");
        }
        this.channel = channel;
    }

    /**
     * {@code ch}为空时返回 {@code null}。通过 {@code CHANNEL_MAP} 保留先前已登记的值。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    static NettyChannel getOrAddChannel(org.jboss.netty.channel.Channel ch, URL url, ChannelHandler handler) {
        if (ch == null) {
            return null;
        }
        NettyChannel ret = CHANNEL_MAP.get(ch);
        if (ret == null) {
            NettyChannel nc = new NettyChannel(ch, url, handler);
            if (ch.isConnected()) {
                ret = CHANNEL_MAP.putIfAbsent(ch, nc);
            }
            if (ret == null) {
                ret = nc;
            }
        }
        return ret;
    }

    /**
     * 通过 {@code CHANNEL_MAP} 移除相应条目。
     */
    static void removeChannelIfDisconnected(org.jboss.netty.channel.Channel ch) {
        if (ch != null && !ch.isConnected()) {
            CHANNEL_MAP.remove(ch);
        }
    }

    /**
     * 读取本地地址。相关处理委托给 {@code channel.getLocalAddress}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return (InetSocketAddress) channel.getLocalAddress();
    }

    /**
     * 读取对端地址。相关处理委托给 {@code channel.getRemoteAddress}。
     *
     * @see org.apache.dubbo.remoting.Channel#getRemoteAddress
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        return (InetSocketAddress) channel.getRemoteAddress();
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
     * {@code !success} 成立时抛出 {@code RemotingException}。
     * 其中读取对端地址的步骤交给 {@link #getRemoteAddress}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.transport.AbstractChannel#send
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        super.send(message, sent);

        boolean success = true;
        int timeout = 0;
        try {
            ChannelFuture future = channel.write(message);
            if (sent) {
                timeout = getUrl().getPositiveParameter(TIMEOUT_KEY, DEFAULT_TIMEOUT);
                success = future.await(timeout);
            }
            Throwable cause = future.getCause();
            if (cause != null) {
                throw cause;
            }
        } catch (Throwable e) {
            throw new RemotingException(
                    this,
                    "Failed to send message " + PayloadDropper.getRequestWithoutData(message) + " to "
                            + getRemoteAddress() + ", cause: " + e.getMessage(),
                    e);
        }

        if (!success) {
            throw new RemotingException(
                    this,
                    "Failed to send message " + PayloadDropper.getRequestWithoutData(message) + " to "
                            + getRemoteAddress() + "in timeout(" + timeout + "ms) limit");
        }
    }

    /**
     * 内部调用 {@link #removeChannelIfDisconnected}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractPeer#close()
     */
    @Override
    public void close() {
        try {
            super.close();
        } catch (Exception e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
        }
        try {
            removeChannelIfDisconnected(channel);
        } catch (Exception e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
        }
        try {
            attributes.clear();
        } catch (Exception e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
        }
        try {
            if (logger.isInfoEnabled()) {
                logger.info("Close netty channel " + channel);
            }
            channel.close();
        } catch (Exception e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
        }
    }

    /**
     * 检查当前对象是否包含属性。判定条件为 {@code attributes.containsKey(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#hasAttribute
     */
    @Override
    public boolean hasAttribute(String key) {
        return attributes.containsKey(key);
    }

    /**
     * 读取属性。结果取自 {@code attributes.get(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#getAttribute
     */
    @Override
    public Object getAttribute(String key) {
        return attributes.get(key);
    }

    /**
     * 设置属性。通过 {@code attributes} 移除相应条目。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.remoting.Channel#setAttribute
     */
    @Override
    public void setAttribute(String key, Object value) {
        if (value == null) { // The null value unallowed in the ConcurrentHashMap.
            attributes.remove(key);
        } else {
            attributes.put(key, value);
        }
    }

    /**
     * 移除属性。具体调用 {@code attributes.remove(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#removeAttribute
     */
    @Override
    public void removeAttribute(String key) {
        attributes.remove(key);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((channel == null) ? 0 : channel.hashCode());
        return result;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }

        // FIXME: a hack to make org.apache.dubbo.remoting.exchange.support.DefaultFuture.closeChannel work
        if (obj instanceof NettyClient) {
            NettyClient client = (NettyClient) obj;
            return channel.equals(client.getNettyChannel());
        }

        if (getClass() != obj.getClass()) {
            return false;
        }
        NettyChannel other = (NettyChannel) obj;
        if (channel == null) {
            if (other.channel != null) {
                return false;
            }
        } else if (!channel.equals(other.channel)) {
            return false;
        }
        return true;
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractChannel#toString
     */
    @Override
    public String toString() {
        return "NettyChannel [channel=" + channel + "]";
    }
}
