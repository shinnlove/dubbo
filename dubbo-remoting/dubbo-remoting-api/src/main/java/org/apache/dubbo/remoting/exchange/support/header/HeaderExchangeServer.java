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
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.resource.GlobalResourceInitializer;
import org.apache.dubbo.common.timer.HashedWheelTimer;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelEvent;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.RemotingServer;
import org.apache.dubbo.remoting.event.ReadOnlyEvent;
import org.apache.dubbo.remoting.event.WriteableEvent;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;
import org.apache.dubbo.remoting.exchange.ExchangeServer;
import org.apache.dubbo.remoting.exchange.Request;

import java.net.InetSocketAddress;
import java.nio.channels.ClosedChannelException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static java.util.Collections.unmodifiableCollection;
import static org.apache.dubbo.common.constants.CommonConstants.READONLY_EVENT;
import static org.apache.dubbo.common.constants.CommonConstants.WRITEABLE_EVENT;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_CLOSE;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_RESPONSE;
import static org.apache.dubbo.remoting.Constants.HEARTBEAT_CHECK_TICK;
import static org.apache.dubbo.remoting.Constants.LEAST_HEARTBEAT_DURATION;
import static org.apache.dubbo.remoting.Constants.TICKS_PER_WHEEL;
import static org.apache.dubbo.remoting.utils.UrlUtils.getCloseTimeout;

/**
 * 包装底层服务端，管理交换通道的关闭过程和空闲连接清理。支持原生空闲处理的传输交给它自己的事件机制。
 *
 * ExchangeServerImpl
 */
public class HeaderExchangeServer implements ExchangeServer {

    /** 记录 HeaderExchangeServer 的运行日志。 */
    protected final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /** 服务端。保存 {@link #getServer} 返回的值。 */
    private final RemotingServer server;

    /** 关闭标志。 */
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public static GlobalResourceInitializer<HashedWheelTimer> IDLE_CHECK_TIMER = new GlobalResourceInitializer<>(
            () -> new HashedWheelTimer(
                    new NamedThreadFactory("dubbo-server-idleCheck", true), 1, TimeUnit.SECONDS, TICKS_PER_WHEEL),
            HashedWheelTimer::stop);

    /** 关闭定时器。 */
    private CloseTimerTask closeTimer;

    /**
     * 构造时保存服务端。
     *
     * @param server 服务端
     */
    public HeaderExchangeServer(RemotingServer server) {
        Assert.notNull(server, "server == null");
        this.server = server;
        startIdleCheckTask(getUrl());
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
     * 判断关闭条件是否成立。判定条件为 {@code server.isClosed()}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.remoting.Endpoint#isClosed
     */
    @Override
    public boolean isClosed() {
        return server.isClosed();
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code getChannels().stream().anyMatch(Channel::isConnected)}。
     *
     * @return 条件是否成立
     */
    private boolean isRunning() {
        // If there are any client connections,
        // our server should be running.
        return getChannels().stream().anyMatch(Channel::isConnected);
    }

    /**
     * {@code !closed.compareAndSet(false, true)} 成立时直接结束处理。
     * 内部调用 {@link #doClose}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#close()
     */
    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        doClose();
        server.close();
    }

    /**
     * {@code !closed.compareAndSet(false, true)} 成立时直接结束处理。
     * 其中启动关闭的步骤交给 {@link #startClose}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.Endpoint#close(int)
     */
    @Override
    public void close(final int timeout) {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        startClose();
        if (timeout > 0) {
            final long start = System.currentTimeMillis();
            if (getUrl().getParameter(Constants.CHANNEL_SEND_READONLYEVENT_KEY, true)) {
                sendChannelEvent(READONLY_EVENT);
            }
            while (HeaderExchangeServer.this.isRunning() && System.currentTimeMillis() - start < (long) timeout) {
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
                }
            }
        }
        doClose();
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
     * 发送通道事件。其中读取通道集合的步骤交给 {@link #getChannels}。
     *
     * @param event 事件
     */
    private void sendChannelEvent(String event) {
        Request request = new Request();
        request.setEvent(event);
        request.setTwoWay(false);
        request.setVersion(Version.getProtocolVersion());

        Collection<Channel> channels = getChannels();
        for (Channel channel : channels) {
            try {
                if (channel.isConnected()) {
                    channel.send(request, getUrl().getParameter(Constants.CHANNEL_READONLYEVENT_SENT_KEY, true));
                }
            } catch (RemotingException e) {
                if (closed.get() && e.getCause() instanceof ClosedChannelException) {
                    // ignore ClosedChannelException which means the connection has been closed.
                    continue;
                }
                logger.warn(TRANSPORT_FAILED_RESPONSE, "", "", "send cannot write message error.", e);
            }
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code cancelCloseTask()}。
     */
    private void doClose() {
        cancelCloseTask();
    }

    /**
     * 取消关闭任务。相关处理委托给 {@code closeTimer.cancel}。
     */
    private void cancelCloseTask() {
        if (closeTimer != null) {
            closeTimer.cancel();
        }
    }

    /**
     * 读取交换通道集合。通过 {@code exchangeChannels} 追加条目。
     *
     * @return 交换通道集合
     * @see org.apache.dubbo.remoting.exchange.ExchangeServer#getExchangeChannels
     */
    @Override
    public Collection<ExchangeChannel> getExchangeChannels() {
        Collection<ExchangeChannel> exchangeChannels = new ArrayList<>();
        Collection<Channel> channels = server.getChannels();
        if (CollectionUtils.isNotEmpty(channels)) {
            for (Channel channel : channels) {
                exchangeChannels.add(HeaderExchangeChannel.getOrAddChannel(channel));
            }
        }
        return exchangeChannels;
    }

    /**
     * 读取交换通道。相关处理委托给 {@code server.getChannel}。
     *
     * @param remoteAddress 对端地址
     * @return 交换通道
     * @see org.apache.dubbo.remoting.exchange.ExchangeServer#getExchangeChannel
     */
    @Override
    public ExchangeChannel getExchangeChannel(InetSocketAddress remoteAddress) {
        Channel channel = server.getChannel(remoteAddress);
        return HeaderExchangeChannel.getOrAddChannel(channel);
    }

    /**
     * 读取通道集合。其中读取交换通道集合的步骤交给 {@link #getExchangeChannels}。
     *
     * @return 通道集合
     * @see org.apache.dubbo.remoting.RemotingServer#getChannels
     */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Collection<Channel> getChannels() {
        return (Collection) getExchangeChannels();
    }

    /**
     * 读取通道。结果取自 {@code getExchangeChannel(remoteAddress)}。
     *
     * @param remoteAddress 对端地址
     * @return 通道
     * @see org.apache.dubbo.remoting.RemotingServer#getChannel
     */
    @Override
    public Channel getChannel(InetSocketAddress remoteAddress) {
        return getExchangeChannel(remoteAddress);
    }

    /**
     * 检查当前状态。判定条件为 {@code server.isBound()}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.remoting.RemotingServer#isBound
     */
    @Override
    public boolean isBound() {
        return server.isBound();
    }

    /**
     * 读取本地地址。结果取自 {@code server.getLocalAddress()}。
     *
     * @return 本地地址
     * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return server.getLocalAddress();
    }

    /**
     * 读取URL。结果取自 {@code server.getUrl()}。
     *
     * @return URL
     * @see org.apache.dubbo.remoting.Endpoint#getUrl
     */
    @Override
    public URL getUrl() {
        return server.getUrl();
    }

    /**
     * 读取通道处理器。结果取自 {@code server.getChannelHandler()}。
     *
     * @return 通道处理器
     * @see org.apache.dubbo.remoting.Endpoint#getChannelHandler
     */
    @Override
    public ChannelHandler getChannelHandler() {
        return server.getChannelHandler();
    }

    /**
     * 其中取消关闭任务的步骤交给 {@link #cancelCloseTask}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.Resetable#reset
     */
    @Override
    public void reset(URL url) {
        server.reset(url);
        try {
            int currCloseTimeout = getCloseTimeout(getUrl());
            int closeTimeout = getCloseTimeout(url);
            if (closeTimeout != currCloseTimeout) {
                cancelCloseTask();
                startIdleCheckTask(url);
            }
        } catch (Throwable t) {
            logger.error(INTERNAL_ERROR, "unknown error in remoting module", "", t.getMessage(), t);
        }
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
     * {@code closed.get()} 成立时抛出 {@code RemotingException}。
     * 其中读取本地地址的步骤交给 {@link #getLocalAddress}。
     *
     * @param message 消息
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.Endpoint#send(Object)
     */
    @Override
    public void send(Object message) throws RemotingException {
        if (closed.get()) {
            throw new RemotingException(
                    this.getLocalAddress(),
                    null,
                    "Failed to send message " + message + ", cause: The server " + getLocalAddress() + " is closed!");
        }
        server.send(message);
    }

    /**
     * {@code closed.get()} 成立时抛出 {@code RemotingException}。
     * 其中读取本地地址的步骤交给 {@link #getLocalAddress}。
     *
     * @param message 消息
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        if (closed.get()) {
            throw new RemotingException(
                    this.getLocalAddress(),
                    null,
                    "Failed to send message " + message + ", cause: The server " + getLocalAddress() + " is closed!");
        }
        server.send(message, sent);
    }

    /**
     * {@code time / HEARTBEAT_CHECK_TICK <= 0} 成立时返回 {@code LEAST_HEARTBEAT_DURATION}。
     *
     * Each interval cannot be less than 1000ms.
     *
     * @param time 时间
     */
    private long calculateLeastDuration(int time) {
        if (time / HEARTBEAT_CHECK_TICK <= 0) {
            return LEAST_HEARTBEAT_DURATION;
        } else {
            return time / HEARTBEAT_CHECK_TICK;
        }
    }

    /**
     * 内部调用 {@link #calculateLeastDuration}。
     *
     * @param url 本次操作使用的 URL
     */
    private void startIdleCheckTask(URL url) {
        if (!server.canHandleIdle()) {
            AbstractTimerTask.ChannelProvider cp =
                    () -> unmodifiableCollection(HeaderExchangeServer.this.getChannels());
            int closeTimeout = getCloseTimeout(url);
            long closeTimeoutTick = calculateLeastDuration(closeTimeout);
            this.closeTimer = new CloseTimerTask(cp, IDLE_CHECK_TIMER.get(), closeTimeoutTick, closeTimeout);
        }
    }

    /**
     * 其中发送通道事件的步骤交给 {@link #sendChannelEvent}。
     *
     * @param event 事件
     * @see org.apache.dubbo.remoting.RemotingServer#fireChannelEvent
     */
    @Override
    public void fireChannelEvent(ChannelEvent event) {
        if (event instanceof ReadOnlyEvent) {
            sendChannelEvent(READONLY_EVENT);
        } else if (event instanceof WriteableEvent) {
            sendChannelEvent(WRITEABLE_EVENT);
        } else {
            // For other events, delegate to the underlying server
            server.fireChannelEvent(event);
        }
    }
}
