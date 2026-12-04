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
package org.apache.dubbo.remoting.transport.netty4;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Codec;
import org.apache.dubbo.remoting.Codec2;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.buffer.ChannelBuffer;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;
import org.apache.dubbo.remoting.transport.AbstractChannel;
import org.apache.dubbo.remoting.transport.codec.CodecAdapter;
import org.apache.dubbo.remoting.utils.PayloadDropper;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.handler.codec.EncoderException;
import io.netty.util.ReferenceCountUtil;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_ENCODE_IN_IO_THREAD;
import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_TIMEOUT;
import static org.apache.dubbo.common.constants.CommonConstants.ENCODE_IN_IO_THREAD_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_CLOSE;
import static org.apache.dubbo.rpc.model.ScopeModelUtil.getFrameworkModel;

/**
 * Netty 4 传输中的 {@code NettyChannel}。
 * 承接 {@link org.apache.dubbo.remoting.transport.AbstractChannel} 的约定。
 * 主要处理入口为 {@code buildErrorResponse}。
 *
 * NettyChannel maintains the cache of channel.
 */
final class NettyChannel extends AbstractChannel {

    /** 记录 NettyChannel 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(NettyChannel.class);
    /**
     * the cache for netty channel and dubbo channel
     */
    private static final ConcurrentMap<Channel, NettyChannel> CHANNEL_MAP = new ConcurrentHashMap<>();

    /**
     * 通道。保存 {@link #getNioChannel} 返回的值。
     *
     * netty channel
     */
    private final Channel channel;

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private final Map<String, Object> attributes = new ConcurrentHashMap<>();

    /** 活跃状态。 */
    private final AtomicBoolean active = new AtomicBoolean(false);

    /** 写队列。 */
    private final Netty4BatchWriteQueue writeQueue;

    private final boolean encodeInIOThread;

    /** 编解码器。由 {@link #setCodec} 更新的状态。 */
    private Codec2 codec;

    /**
     * 构造时保存通道。
     *
     * The constructor of NettyChannel.
     * It is private so NettyChannel usually create by {@link NettyChannel#getOrAddChannel(Channel, URL, ChannelHandler)}
     *
     * @param channel netty channel
     * @param url     dubbo url
     * @param handler dubbo handler that contain netty handler
     */
    private NettyChannel(Channel channel, URL url, ChannelHandler handler) {
        super(url, handler);
        if (channel == null) {
            throw new IllegalArgumentException("netty channel == null;");
        }
        this.channel = channel;
        this.writeQueue = Netty4BatchWriteQueue.createWriteQueue(channel);
        this.codec = getChannelCodec(url);
        this.encodeInIOThread = getUrl().getParameter(ENCODE_IN_IO_THREAD_KEY, DEFAULT_ENCODE_IN_IO_THREAD);
        AddressUtils.initAddressIfNecessary(this);
    }

    /**
     * {@code ch}为空时返回 {@code null}。通过 {@code CHANNEL_MAP} 保留先前已登记的值。
     *
     * Get dubbo channel by netty channel through channel cache.
     * Put netty channel into it if dubbo channel don't exist in the cache.
     *
     * @param ch      netty channel
     * @param url     dubbo url
     * @param handler dubbo handler that contain netty's handler
     */
    static NettyChannel getOrAddChannel(Channel ch, URL url, ChannelHandler handler) {
        if (ch == null) {
            return null;
        }
        NettyChannel ret = CHANNEL_MAP.get(ch);
        if (ret == null) {
            NettyChannel nettyChannel = new NettyChannel(ch, url, handler);
            if (ch.isActive()) {
                nettyChannel.markActive(true);
                ret = CHANNEL_MAP.putIfAbsent(ch, nettyChannel);
            }
            if (ret == null) {
                ret = nettyChannel;
            }
        } else {
            ret.markActive(true);
        }
        return ret;
    }

    /**
     * 通过 {@code CHANNEL_MAP} 移除相应条目。
     *
     * Remove the inactive channel.
     *
     * @param ch netty channel
     */
    static void removeChannelIfDisconnected(Channel ch) {
        if (ch != null && !ch.isActive()) {
            NettyChannel nettyChannel = CHANNEL_MAP.remove(ch);
            if (nettyChannel != null) {
                nettyChannel.markActive(false);
            }
        }
    }

    /**
     * 移除通道。通过 {@code CHANNEL_MAP} 移除相应条目。
     */
    static void removeChannel(Channel ch) {
        if (ch != null) {
            NettyChannel nettyChannel = CHANNEL_MAP.remove(ch);
            if (nettyChannel != null) {
                nettyChannel.markActive(false);
            }
        }
    }

    /**
     * 读取本地地址。结果取自 {@code AddressUtils.getLocalAddress(this)}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return AddressUtils.getLocalAddress(this);
    }

    /**
     * 读取对端地址。结果取自 {@code AddressUtils.getRemoteAddress(this)}。
     *
     * @see org.apache.dubbo.remoting.Channel#getRemoteAddress
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        return AddressUtils.getRemoteAddress(this);
    }

    /**
     * 读取本地地址键。结果取自 {@code AddressUtils.getLocalAddressKey(this)}。
     *
     * @return 本地地址键
     */
    public String getLocalAddressKey() {
        return AddressUtils.getLocalAddressKey(this);
    }

    /**
     * 读取远端地址键。结果取自 {@code AddressUtils.getRemoteAddressKey(this)}。
     *
     * @return 远端地址键
     */
    public String getRemoteAddressKey() {
        return AddressUtils.getRemoteAddressKey(this);
    }

    /**
     * 判断已连接条件是否成立。判定条件为 {@code !isClosed() && active.get()}。
     *
     * @see org.apache.dubbo.remoting.Channel#isConnected
     */
    @Override
    public boolean isConnected() {
        return !isClosed() && active.get();
    }

    /**
     * 判断活跃状态条件是否成立。判定条件为 {@code active.get()}。
     *
     * @return 条件是否成立
     */
    public boolean isActive() {
        return active.get();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code active.set(isActive)}。
     */
    public void markActive(boolean isActive) {
        active.set(isActive);
    }

    /**
     * {@code !success} 成立时抛出 {@code RemotingException}。
     * 内部调用 {@link #removeChannelIfDisconnected}。
     *
     * Send message by netty and whether to wait the completion of the sending.
     *
     * @param message message that need send.
     * @param sent    whether to ack async-sent
     * @throws RemotingException throw RemotingException if wait until timeout or any exception thrown by method body that surrounded by try-catch.
     * @see org.apache.dubbo.remoting.transport.AbstractChannel#send
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        // whether the channel is closed
        super.send(message, sent);

        boolean success = true;
        int timeout = 0;
        ByteBuf buf = null;
        try {
            Object outputMessage = message;
            if (!encodeInIOThread) {
                buf = channel.alloc().buffer();
                ChannelBuffer buffer = new NettyBackedChannelBuffer(buf);
                codec.encode(this, buffer, message);
                outputMessage = buf;
            }
            ChannelFuture future = writeQueue.enqueue(outputMessage).addListener((ChannelFutureListener) f -> {
                if (!(message instanceof Request)) {
                    return;
                }
                ChannelHandler handler = getChannelHandler();
                if (f.isSuccess()) {
                    handler.sent(NettyChannel.this, message);
                } else {
                    Throwable t = f.cause();
                    if (t == null) {
                        return;
                    }
                    Response response = buildErrorResponse((Request) message, t);
                    handler.received(NettyChannel.this, response);
                }
            });

            if (sent) {
                // wait timeout ms
                timeout = getUrl().getPositiveParameter(TIMEOUT_KEY, DEFAULT_TIMEOUT);
                success = future.await(timeout);
            }
            Throwable cause = future.cause();
            if (cause != null) {
                throw cause;
            }
        } catch (Throwable e) {
            removeChannelIfDisconnected(channel);
            if (buf != null) {
                // Release the ByteBuf if an exception occurs
                ReferenceCountUtil.safeRelease(buf);
            }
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
        // The null value is not allowed in the ConcurrentHashMap.
        if (value == null) {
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
     * 设置URL。具体调用 {@code super.setUrl(url)}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.remoting.transport.AbstractChannel#setUrl
     */
    @Override
    protected void setUrl(URL url) {
        super.setUrl(url);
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

        return getClass() == obj.getClass() && Objects.equals(channel, ((NettyChannel) obj).channel);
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

    /**
     * 读取通道。
     */
    public Channel getNioChannel() {
        return channel;
    }

    /**
     * 构造错误响应。相关处理委托给 {@code response.setStatus}。
     *
     * build a bad request's response
     *
     * @param request the request
     * @param t       the throwable. In most cases, serialization fails.
     * @return the response
     */
    private static Response buildErrorResponse(Request request, Throwable t) {
        Response response = new Response(request.getId(), request.getVersion());
        if (t instanceof EncoderException) {
            response.setStatus(Response.SERIALIZATION_ERROR);
        } else {
            response.setStatus(Response.BAD_REQUEST);
        }
        response.setErrorMessage(StringUtils.toString(t));
        return response;
    }

    /**
     * 读取通道编解码器。相关处理委托给 {@code url.getParameter}。
     *
     * @param url 本次操作使用的 URL
     * @return 通道编解码器
     */
    @SuppressWarnings("deprecation")
    private static Codec2 getChannelCodec(URL url) {
        String codecName = url.getParameter(Constants.CODEC_KEY);
        if (StringUtils.isEmpty(codecName)) {
            // codec extension name must stay the same with protocol name
            codecName = url.getProtocol();
        }
        FrameworkModel frameworkModel = getFrameworkModel(url.getScopeModel());
        if (frameworkModel.getExtensionLoader(Codec2.class).hasExtension(codecName)) {
            return frameworkModel.getExtensionLoader(Codec2.class).getExtension(codecName);
        } else if (frameworkModel.getExtensionLoader(Codec.class).hasExtension(codecName)) {
            return new CodecAdapter(
                    frameworkModel.getExtensionLoader(Codec.class).getExtension(codecName));
        } else {
            return frameworkModel.getExtensionLoader(Codec2.class).getExtension("default");
        }
    }

    /**
     * 设置编解码器。
     *
     * @param codec 编解码器
     */
    public void setCodec(Codec2 codec) {
        this.codec = codec;
    }
}
