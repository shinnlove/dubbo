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
import org.apache.dubbo.common.resource.GlobalResourceInitializer;
import org.apache.dubbo.common.timer.HashedWheelTimer;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Client;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;
import org.apache.dubbo.remoting.exchange.ExchangeClient;
import org.apache.dubbo.remoting.exchange.ExchangeHandler;

import java.net.InetSocketAddress;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import static org.apache.dubbo.remoting.Constants.HEARTBEAT_CHECK_TICK;
import static org.apache.dubbo.remoting.Constants.LEAST_HEARTBEAT_DURATION;
import static org.apache.dubbo.remoting.Constants.LEAST_RECONNECT_DURATION;
import static org.apache.dubbo.remoting.Constants.LEAST_RECONNECT_DURATION_KEY;
import static org.apache.dubbo.remoting.Constants.TICKS_PER_WHEEL;
import static org.apache.dubbo.remoting.utils.UrlUtils.getHeartbeat;
import static org.apache.dubbo.remoting.utils.UrlUtils.getIdleTimeout;

/**
 * 在传输客户端之上提供双向交换、连接维护和定时任务管理。发送心跳与决定重连分别有自己的触发条件。
 *
 * DefaultMessageClient
 */
public class HeaderExchangeClient implements ExchangeClient {

    /** 客户端。 */
    private final Client client;

    /** 通道。 */
    private final ExchangeChannel channel;

    public static GlobalResourceInitializer<HashedWheelTimer> IDLE_CHECK_TIMER = new GlobalResourceInitializer<>(
            () -> new HashedWheelTimer(
                    new NamedThreadFactory("dubbo-client-heartbeat-reconnect", true),
                    1,
                    TimeUnit.SECONDS,
                    TICKS_PER_WHEEL),
            HashedWheelTimer::stop);

    /** 重连定时器任务。 */
    private ReconnectTimerTask reconnectTimerTask;

    /** 由 {@link #doClose} 取消任务的心跳间隔定时器任务。 */
    private HeartbeatTimerTask heartBeatTimerTask;

    /** 空闲超时时间。 */
    private final int idleTimeout;

    /**
     * 构造时保存客户端。
     *
     * @param client 客户端
     * @param startTimer 启动定时器
     */
    public HeaderExchangeClient(Client client, boolean startTimer) {
        Assert.notNull(client, "Client can't be null");
        this.client = client;
        this.channel = new HeaderExchangeChannel(client);

        if (startTimer) {
            URL url = client.getUrl();
            idleTimeout = getIdleTimeout(url);
            startReconnectTask(url);
            startHeartBeatTask(url);
        } else {
            idleTimeout = 0;
        }
    }

    /**
     * 结果取自 {@code channel.request(request)}。
     *
     * @param request 请求
     * @return 表示后续完成结果的 Future
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object)
     */
    @Override
    public CompletableFuture<Object> request(Object request) throws RemotingException {
        return channel.request(request);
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
     * 结果取自 {@code channel.request(request, timeout)}。
     *
     * @param request 请求
     * @param timeout 超时时间
     * @return 表示后续完成结果的 Future
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,int)
     */
    @Override
    public CompletableFuture<Object> request(Object request, int timeout) throws RemotingException {
        return channel.request(request, timeout);
    }

    /**
     * 结果取自 {@code channel.request(request, executor)}。
     *
     * @param request 请求
     * @param executor 执行器
     * @return 表示后续完成结果的 Future
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,java.util.concurrent.ExecutorService)
     */
    @Override
    public CompletableFuture<Object> request(Object request, ExecutorService executor) throws RemotingException {
        return channel.request(request, executor);
    }

    /**
     * 结果取自 {@code channel.request(request, timeout, executor)}。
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
        return channel.request(request, timeout, executor);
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
     * 判断已连接条件是否成立。相关处理委托给 {@code channel.isConnected}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.remoting.Channel#isConnected
     */
    @Override
    public boolean isConnected() {
        if (channel.isConnected()) {
            if (idleTimeout <= 0) {
                return true;
            }
            Long lastRead = (Long) channel.getAttribute(HeartbeatHandler.KEY_READ_TIMESTAMP);
            Long now = System.currentTimeMillis();

            return lastRead == null || now - lastRead < idleTimeout;
        }
        return false;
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
     * 读取交换处理器。结果取自 {@code channel.getExchangeHandler()}。
     *
     * @return 交换处理器
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#getExchangeHandler
     */
    @Override
    public ExchangeHandler getExchangeHandler() {
        return channel.getExchangeHandler();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code channel.send(message)}。
     *
     * @param message 消息
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.Endpoint#send(Object)
     */
    @Override
    public void send(Object message) throws RemotingException {
        channel.send(message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code channel.send(message, sent)}。
     *
     * @param message 消息
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        channel.send(message, sent);
    }

    /**
     * 判断关闭条件是否成立。判定条件为 {@code channel.isClosed()}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.remoting.Endpoint#isClosed
     */
    @Override
    public boolean isClosed() {
        return channel.isClosed();
    }

    /**
     * 内部调用 {@link #doClose}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#close()
     */
    @Override
    public synchronized void close() {
        doClose();
        channel.close();
    }

    /**
     * 其中启动关闭的步骤交给 {@link #startClose}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#close
     */
    @Override
    public void close(int timeout) {
        // Mark the client into the closure process
        startClose();
        doClose();
        channel.close(timeout);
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
     * 将处理委托给下层对象。具体调用 {@code client.reset(url)}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.Resetable#reset
     */
    @Override
    public void reset(URL url) {
        client.reset(url);
        // FIXME, should cancel and restart timer tasks if parameters in the new URL are different?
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
     * 将处理委托给下层对象。具体调用 {@code client.reconnect()}。
     *
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.Client#reconnect
     */
    @Override
    public synchronized void reconnect() throws RemotingException {
        client.reconnect();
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
     * 仅当传输客户端不能自行处理空闲事件时，基于时间轮安排 {@link org.apache.dubbo.remoting.exchange.support.header.HeartbeatTimerTask}。
     *
     * @param url 本次操作使用的 URL
     */
    private void startHeartBeatTask(URL url) {
        // 传输层自行处理空闲事件时跳过发送定时器，避免两套机制重复发心跳。
        if (!client.canHandleIdle()) {
            int heartbeat = getHeartbeat(url);
            long heartbeatTick = calculateLeastDuration(heartbeat);
            heartBeatTimerTask = new HeartbeatTimerTask(
                    () -> Collections.singleton(this), IDLE_CHECK_TIMER.get(), heartbeatTick, heartbeat);
        }
    }

    /**
     * 若配置允许重连，则安排 {@link org.apache.dubbo.remoting.exchange.support.header.ReconnectTimerTask}。
     * 重连检查独立于是否使用传输层自带的空闲检测。
     *
     * @param url 本次操作使用的 URL
     */
    private void startReconnectTask(URL url) {
        // 是否重连单独读取配置，即使由 Netty 发心跳也可以保留重连检查。
        if (shouldReconnect(url)) {
            long heartbeatTimeoutTick = calculateLeastDuration(idleTimeout);
            reconnectTimerTask = new ReconnectTimerTask(
                    () -> Collections.singleton(this),
                    IDLE_CHECK_TIMER.get(),
                    calculateReconnectDuration(url, heartbeatTimeoutTick),
                    idleTimeout);
        }
    }

    /**
     * 取消心跳和重连任务并清除引用，避免客户端已关闭后定时器继续使用它。
     */
    private void doClose() {
        if (heartBeatTimerTask != null) {
            heartBeatTimerTask.cancel();
            heartBeatTimerTask = null;
        }
        if (reconnectTimerTask != null) {
            reconnectTimerTask.cancel();
            reconnectTimerTask = null;
        }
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
     * 相关处理委托给 {@code url.getParameter}。
     *
     * @param url 本次操作使用的 URL
     */
    private long calculateReconnectDuration(URL url, long tick) {
        long leastReconnectDuration = url.getParameter(LEAST_RECONNECT_DURATION_KEY, LEAST_RECONNECT_DURATION);
        return Math.max(leastReconnectDuration, tick);
    }

    /**
     * 判断是否应重连。相关处理委托给 {@code url.getParameter}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    protected boolean shouldReconnect(URL url) {
        return !Boolean.FALSE.toString().equalsIgnoreCase(url.getParameter(Constants.RECONNECT_KEY));
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "HeaderExchangeClient [channel=" + channel + "]";
    }
}
