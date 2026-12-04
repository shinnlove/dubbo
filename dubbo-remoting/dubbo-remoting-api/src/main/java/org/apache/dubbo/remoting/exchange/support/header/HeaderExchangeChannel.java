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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.Version;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;
import org.apache.dubbo.remoting.exchange.ExchangeHandler;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;
import org.apache.dubbo.remoting.exchange.support.DefaultFuture;

import java.net.InetSocketAddress;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_TIMEOUT;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_CLOSE;

/**
 * 在可收发消息的 Channel 上建立请求与应答语义。
 * 双向请求以消息 ID 关联 {@link org.apache.dubbo.remoting.exchange.support.DefaultFuture}，发送失败时由该层取消等待。
 *
 * ExchangeReceiver
 */
final class HeaderExchangeChannel implements ExchangeChannel {

    /** 记录 HeaderExchangeChannel 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(HeaderExchangeChannel.class);

    private static final String CHANNEL_KEY = HeaderExchangeChannel.class.getName() + ".CHANNEL";

    /** 通道。 */
    private final Channel channel;

    private final int shutdownTimeout;

    /** 关闭标志。由 {@code close} 更新，{@link #isClosed} 读取。 */
    private volatile boolean closed = false;

    /**
     * 构造时保存通道。
     *
     * @param channel 通道
     */
    HeaderExchangeChannel(Channel channel) {
        if (channel == null) {
            throw new IllegalArgumentException("channel == null");
        }
        this.channel = channel;
        this.shutdownTimeout = Optional.ofNullable(channel.getUrl())
                .map(URL::getOrDefaultApplicationModel)
                .map(ConfigurationUtils::getServerShutdownTimeout)
                .orElse(DEFAULT_TIMEOUT);
    }

    /**
     * {@code ch}为空时返回 {@code null}。相关处理委托给 {@code ch.setAttribute}。
     */
    static HeaderExchangeChannel getOrAddChannel(Channel ch) {
        if (ch == null) {
            return null;
        }
        HeaderExchangeChannel ret = (HeaderExchangeChannel) ch.getAttribute(CHANNEL_KEY);
        if (ret == null) {
            ret = new HeaderExchangeChannel(ch);
            if (ch.isConnected()) {
                ch.setAttribute(CHANNEL_KEY, ret);
            }
        }
        return ret;
    }

    /**
     * 相关处理委托给 {@code ch.removeAttribute}。
     */
    static void removeChannelIfDisconnected(Channel ch) {
        if (ch != null && !ch.isConnected()) {
            ch.removeAttribute(CHANNEL_KEY);
        }
    }

    /**
     * 移除通道。相关处理委托给 {@code ch.removeAttribute}。
     */
    static void removeChannel(Channel ch) {
        if (ch != null) {
            ch.removeAttribute(CHANNEL_KEY);
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code send(message, false)}。
     *
     * @param message 消息
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.Endpoint#send(Object)
     */
    @Override
    public void send(Object message) throws RemotingException {
        send(message, false);
    }

    /**
     * {@code closed} 成立时抛出 {@code RemotingException}。
     * 其中读取本地地址的步骤交给 {@link #getLocalAddress}。
     *
     * @param message 消息
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        if (closed) {
            throw new RemotingException(
                    this.getLocalAddress(),
                    null,
                    "Failed to send message " + message + ", cause: The channel " + this + " is closed!");
        }
        if (message instanceof Request || message instanceof Response || message instanceof String) {
            channel.send(message, sent);
        } else {
            Request request = new Request();
            request.setVersion(Version.getProtocolVersion());
            request.setTwoWay(false);
            request.setData(message);
            channel.send(request, sent);
        }
    }

    /**
     * 结果取自 {@code request(request, null)}。
     *
     * @param request 请求
     * @return 表示后续完成结果的 Future
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object)
     */
    @Override
    public CompletableFuture<Object> request(Object request) throws RemotingException {
        return request(request, null);
    }

    /**
     * 结果取自 {@code request(request, timeout, null)}。
     *
     * @param request 请求
     * @param timeout 超时时间
     * @return 表示后续完成结果的 Future
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,int)
     */
    @Override
    public CompletableFuture<Object> request(Object request, int timeout) throws RemotingException {
        return request(request, timeout, null);
    }

    /**
     * 相关处理委托给 {@code channel.getUrl}。
     *
     * @param request 请求
     * @param executor 执行器
     * @return 表示后续完成结果的 Future
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,java.util.concurrent.ExecutorService)
     */
    @Override
    public CompletableFuture<Object> request(Object request, ExecutorService executor) throws RemotingException {
        return request(request, channel.getUrl().getPositiveParameter(TIMEOUT_KEY, DEFAULT_TIMEOUT), executor);
    }

    /**
     * 把负载整理为 Request，先在 {@link org.apache.dubbo.remoting.exchange.support.DefaultFuture#newFuture} 登记等待项，再发送。
     * 即使对端立即返回，响应也能找到 Future。发送异常时取消登记。
     *
     * @param request 请求
     * @param timeout 超时时间
     * @param executor 执行器
     * @return 表示后续完成结果的 Future
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,int,java.util.concurrent.ExecutorService)
     */
    @Override
    public CompletableFuture<Object> request(Object request, int timeout, ExecutorService executor)
            throws RemotingException {
        if (closed) {
            throw new RemotingException(
                    this.getLocalAddress(),
                    null,
                    "Failed to send request " + request + ", cause: The channel " + this + " is closed!");
        }
        Request req;
        if (request instanceof Request) {
            req = (Request) request;
        } else {
            // create request.
            req = new Request();
            req.setVersion(Version.getProtocolVersion());
            req.setTwoWay(true);
            req.setData(request);
        }
        // 先登记 ID 对应的 Future，再写通道，快速返回的应答也能找到等待方。
        DefaultFuture future = DefaultFuture.newFuture(channel, req, timeout, executor);
        try {
            channel.send(req);
        } catch (RemotingException e) {
            future.cancel();
            throw e;
        }
        return future;
    }

    /**
     * 读取关闭标志。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.remoting.Endpoint#isClosed
     */
    @Override
    public boolean isClosed() {
        return closed;
    }

    /**
     * {@code closed} 成立时直接结束处理。相关处理委托给 {@code DefaultFuture.closeChannel}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#close()
     */
    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            // graceful close
            DefaultFuture.closeChannel(channel, ConfigurationUtils.reCalShutdownTime(shutdownTimeout));
        } catch (Exception e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
        }

        try {
            channel.close();
        } catch (Exception e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
        }
    }

    // graceful close
    /**
     * {@code closed} 成立时直接结束处理。相关处理委托给 {@code DefaultFuture.hasFuture}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#close
     */
    @Override
    public void close(int timeout) {
        if (closed) {
            return;
        }
        if (timeout > 0) {
            long start = System.currentTimeMillis();
            while (DefaultFuture.hasFuture(channel) && System.currentTimeMillis() - start < timeout) {
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
                }
            }
        }
        close();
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
     * 读取本地地址。结果取自 {@code channel.getLocalAddress()}。
     *
     * @return 本地地址
     * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return channel.getLocalAddress();
    }

    /**
     * 读取对端地址。结果取自 {@code channel.getRemoteAddress()}。
     *
     * @return 对端地址
     * @see org.apache.dubbo.remoting.Channel#getRemoteAddress
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        return channel.getRemoteAddress();
    }

    /**
     * 读取URL。结果取自 {@code channel.getUrl()}。
     *
     * @return URL
     * @see org.apache.dubbo.remoting.Endpoint#getUrl
     */
    @Override
    public URL getUrl() {
        return channel.getUrl();
    }

    /**
     * 判断已连接条件是否成立。判定条件为 {@code channel.isConnected()}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.remoting.Channel#isConnected
     */
    @Override
    public boolean isConnected() {
        return channel.isConnected();
    }

    /**
     * 读取通道处理器。结果取自 {@code channel.getChannelHandler()}。
     *
     * @return 通道处理器
     * @see org.apache.dubbo.remoting.Endpoint#getChannelHandler
     */
    @Override
    public ChannelHandler getChannelHandler() {
        return channel.getChannelHandler();
    }

    /**
     * 读取交换处理器。相关处理委托给 {@code channel.getChannelHandler}。
     *
     * @return 交换处理器
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#getExchangeHandler
     */
    @Override
    public ExchangeHandler getExchangeHandler() {
        return (ExchangeHandler) channel.getChannelHandler();
    }

    /**
     * 读取属性。结果取自 {@code channel.getAttribute(key)}。
     *
     * @param key 键
     * @return 属性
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
     * 检查当前对象是否包含属性。判定条件为 {@code channel.hasAttribute(key)}。
     *
     * @param key 键
     * @return 条件是否成立
     * @see org.apache.dubbo.remoting.Channel#hasAttribute
     */
    @Override
    public boolean hasAttribute(String key) {
        return channel.hasAttribute(key);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + channel.hashCode();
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
        if (getClass() != obj.getClass()) {
            return false;
        }
        HeaderExchangeChannel other = (HeaderExchangeChannel) obj;
        return channel.equals(other.channel);
    }

    /**
     * 转换为字符串。结果取自 {@code channel.toString()}。
     */
    @Override
    public String toString() {
        return channel.toString();
    }
}
