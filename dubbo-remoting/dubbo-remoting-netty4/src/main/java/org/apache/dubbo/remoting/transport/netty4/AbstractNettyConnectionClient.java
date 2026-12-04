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
import org.apache.dubbo.common.Version;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.api.connection.AbstractConnectionClient;
import org.apache.dubbo.remoting.api.connection.ConnectionStateProvider;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.util.AttributeKey;
import io.netty.util.concurrent.DefaultPromise;
import io.netty.util.concurrent.GlobalEventExecutor;
import io.netty.util.concurrent.Promise;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_CLIENT_CONNECT_TIMEOUT;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_CONNECT_PROVIDER;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_RECONNECT;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_UNEXPECTED_EXCEPTION;

/**
 * Netty 4 传输中的 {@code AbstractNettyConnectionClient}。
 * 承接 {@link org.apache.dubbo.remoting.api.connection.AbstractConnectionClient} 的约定。
 * 主要处理入口为 {@code readyOnConnected}。
 */
public abstract class AbstractNettyConnectionClient extends AbstractConnectionClient {

    /** 由 {@link #initConnectionClient} 更新的状态。 */
    private AtomicReference<Promise<Object>> connectingPromiseRef;

    /** 通道业务实现的引用。由 {@link #initConnectionClient} 更新的状态。 */
    private AtomicReference<io.netty.channel.Channel> channelRef;

    /** 已连接异步写入凭据。由 {@link #initConnectionClient} 更新的状态。 */
    private Promise<Void> connectedPromise;

    /** 断连异步写入凭据。由 {@link #initConnectionClient} 更新的状态。 */
    private Promise<Void> disconnectedPromise;

    /** 关闭异步写入凭据。由 {@link #initConnectionClient} 更新，{@link #getClosePromise} 读取。 */
    private Promise<Void> closePromise;

    /** 由 {@link #initConnectionClient} 更新的状态。 */
    private AtomicBoolean isReconnecting;

    /** 连接监听器。由 {@link #initConnectionClient} 更新的状态。 */
    private ConnectionListener connectionListener;

    /** 由 {@link #initConnectionClient} 更新的状态。 */
    private StateTracker states;

    /** 由 {@link #initConnectionClient} 更新的状态。 */
    private AtomicInteger failedAttempts;

    /** 重连定时调度。由 {@link #initConnectionClient} 更新的状态。 */
    private AtomicBoolean reconnectScheduled;

    /** 由 {@link #initConnectionClient} 更新的状态。 */
    private AtomicReference<ChannelFuture> connectAttempt;

    public static final AttributeKey<AbstractConnectionClient> CONNECTION = AttributeKey.valueOf("connection");

    /**
     * 将 {@code url, handler} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public AbstractNettyConnectionClient(URL url, ChannelHandler handler) throws RemotingException {
        super(url, handler);
    }

    /**
     * 其中初始化连接客户端的步骤交给 {@link #initConnectionClient}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractClient#doOpen
     */
    @Override
    protected void doOpen() throws Throwable {
        initConnectionClient();
        initBootstrap();
    }

    /**
     * 初始化连接客户端。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#initConnectionClient
     */
    @Override
    protected void initConnectionClient() {
        remote = getConnectAddress();
        init = new AtomicBoolean(false);
        connectingPromiseRef = new AtomicReference<>();
        channelRef = new AtomicReference<>();
        connectedPromise = new DefaultPromise<>(GlobalEventExecutor.INSTANCE);
        disconnectedPromise = new DefaultPromise<>(GlobalEventExecutor.INSTANCE);
        closePromise = new DefaultPromise<>(GlobalEventExecutor.INSTANCE);
        isReconnecting = new AtomicBoolean(false);
        connectionListener = new ConnectionListener();
        states = new StateTracker();
        failedAttempts = new AtomicInteger();
        reconnectScheduled = new AtomicBoolean();
        connectAttempt = new AtomicReference<>();
        increase();
    }

    /**
     * 初始化启动。
     */
    protected abstract void initBootstrap() throws Exception;

    /**
     * 内部调用 {@link #performClose}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractClient#doClose
     */
    @Override
    protected void doClose() {
        // AbstractPeer close can set closed true.
        if (isClosed()) {
            if (logger.isDebugEnabled()) {
                logger.debug("Connection:{} freed", this);
            }
            performClose();
            closePromise.trySuccess(null);
        }
    }

    /**
     * 其中读取Netty通道的步骤交给 {@link #getNettyChannel}。
     */
    protected void performClose() {
        if (states != null) states.update(State.SHUTDOWN);
        ChannelFuture attempt = connectAttempt == null ? null : connectAttempt.getAndSet(null);
        if (attempt != null) {
            attempt.cancel(false);
            attempt.channel().close();
        }
        Promise<Object> connecting = connectingPromiseRef == null ? null : connectingPromiseRef.get();
        if (connecting != null) connecting.tryFailure(new IllegalStateException("Connection closed"));
        io.netty.channel.Channel current = getNettyChannel();
        if (current != null) {
            current.close();
        }
        clearNettyChannel();
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code doConnect(System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(getConnectTimeout()))}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractClient#doConnect
     */
    @Override
    protected void doConnect() throws RemotingException {
        doConnect(System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(getConnectTimeout()));
    }

    /**
     * {@code !isReconnecting.compareAndSet(false, true)} 成立时直接结束处理。
     * 内部调用 {@link #getOrCreateConnectingPromise}。
     */
    protected final void doConnect(long deadline) throws RemotingException {
        if (!isReconnecting.compareAndSet(false, true)) {
            return;
        }

        if (isClosed()) {
            isReconnecting.set(false);
            if (logger.isDebugEnabled()) {
                logger.debug("Connection:{} aborted to reconnect cause connection closed", this);
            }
            return;
        }

        states.update(State.CONNECTING);

        if (logger.isDebugEnabled()) {
            logger.debug("Connection:{} attempting to reconnect to server {}", this, getConnectAddress());
        }

        init.compareAndSet(false, true);
        long start = System.currentTimeMillis();

        Promise<Object> connectingPromise = getOrCreateConnectingPromise();
        ChannelFuture connectPromise = performConnect();
        connectAttempt.set(connectPromise);
        if (isClosed()) {
            connectPromise.cancel(false);
            connectPromise.channel().close();
            connectingPromise.tryFailure(new IllegalStateException("Connection closed"));
        }
        connectPromise.addListener(connectionListener);

        boolean ret =
                connectingPromise.awaitUninterruptibly(TlsConnectBudget.remaining(deadline), TimeUnit.NANOSECONDS);
        // destroy connectingPromise after used
        synchronized (this) {
            connectingPromiseRef.set(null);
        }

        if (connectPromise.cause() != null) {
            Throwable cause = connectPromise.cause();

            // 6-1 Failed to connect to provider server by other reason.
            RemotingException remotingException = new RemotingException(
                    this,
                    "client(url: " + getUrl() + ") failed to connect to server " + getConnectAddress()
                            + ", error message is:" + cause.getMessage(),
                    cause);

            logger.error(
                    TRANSPORT_FAILED_CONNECT_PROVIDER,
                    "network disconnected",
                    "",
                    "Failed to connect to provider server by other reason",
                    cause);

            throw remotingException;
        } else if (!ret || !connectPromise.isSuccess()) {
            states.update(State.TRANSIENT_FAILURE);
            // 6-2 Client-side timeout
            RemotingException remotingException = new RemotingException(
                    this,
                    "client(url: " + getUrl() + ") failed to connect to server " + getConnectAddress()
                            + " client-side timeout " + getConnectTimeout() + "ms (elapsed: "
                            + (System.currentTimeMillis() - start) + "ms) from netty client " + NetUtils.getLocalHost()
                            + " using dubbo version "
                            + Version.getVersion());

            logger.error(
                    TRANSPORT_CLIENT_CONNECT_TIMEOUT, "provider crash", "", "Client-side timeout", remotingException);

            throw remotingException;
        }
    }

    /**
     * 实现 {@code performConnect} 时返回 {@code ChannelFuture} 类型的结果。
     */
    protected abstract ChannelFuture performConnect();

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code NettyChannel.removeChannelIfDisconnected(getNettyChannel())}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractClient#doDisConnect
     */
    @Override
    protected void doDisConnect() {
        NettyChannel.removeChannelIfDisconnected(getNettyChannel());
    }

    /**
     * 其中重连延迟毫秒的步骤交给 {@link #reconnectDelayMillis}。
     */
    protected void scheduleReconnect(long reconnectDuration, TimeUnit unit) {
        boolean exponential = Boolean.TRUE.equals(getUrl().getAttribute(ConnectionStateProvider.BACKOFF_ATTRIBUTE));
        if (isClosed() || (exponential && !reconnectScheduled.compareAndSet(false, true))) return;
        long delayMillis = exponential
                ? reconnectDelayMillis(
                        failedAttempts.get(), ThreadLocalRandom.current().nextDouble())
                : unit.toMillis(reconnectDuration);
        connectivityExecutor.schedule(
                () -> {
                    if (exponential) reconnectScheduled.set(false);
                    try {
                        // Serialize TCP and protocol negotiation, and skip retries that became stale.
                        connect();
                    } catch (RemotingException e) {
                        logger.error(
                                TRANSPORT_FAILED_RECONNECT,
                                "",
                                "",
                                "Failed to connect to server: " + getConnectAddress());
                    }
                },
                delayMillis,
                TimeUnit.MILLISECONDS);
    }

    // gRPC-style bounded exponential delay with +/-20% jitter; explicit native opt-in only.
    /**
     * 重连延迟毫秒。
     */
    static long reconnectDelayMillis(int failures, double jitter) {
        double base = Math.min(120_000, 1_000 * Math.pow(1.6, Math.min(32, Math.max(0, failures))));
        return (long) (base * (0.8 + 0.4 * jitter));
    }

    /**
     * 相关处理委托给 {@code states.update}。
     */
    protected final void connectionReady() {
        if (!isConnected()) {
            states.update(isClosed() ? State.SHUTDOWN : State.TRANSIENT_FAILURE);
            return;
        }
        failedAttempts.set(0);
        states.update(State.READY);
        connectedPromise.trySuccess(null);
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     */
    protected boolean readyOnConnected() {
        return true;
    }

    /**
     * 相关处理委托给 {@code failedAttempts.updateAndGet}。
     */
    protected final void connectionFailed() {
        failedAttempts.updateAndGet(value -> Math.min(32, value + 1));
        states.update(State.TRANSIENT_FAILURE);
    }

    /**
     * 返回路径中使用 {@code states.state} 作为结果。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#getConnectivityState
     */
    @Override
    public State getConnectivityState() {
        return states.state;
    }

    /**
     * 结果取自 {@code states.subscribe(listener)}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#addConnectivityListener
     */
    @Override
    public AutoCloseable addConnectivityListener(Consumer<State> listener) {
        return states.subscribe(listener);
    }

    /**
     * 处理已连接。{@code !(channel instanceof io.netty.channel.Channel)} 成立时直接结束处理。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#onConnected
     */
    @Override
    public void onConnected(Object channel) {
        if (!(channel instanceof io.netty.channel.Channel)) {
            return;
        }

        io.netty.channel.Channel nettyChannel = ((io.netty.channel.Channel) channel);
        if (isClosed()) {
            nettyChannel.close();
            if (logger.isDebugEnabled()) {
                logger.debug("Connection:{} is closed, ignoring connected event", this);
            }
            return;
        }

        // Close the existing channel before setting a new channel
        io.netty.channel.Channel current = getNettyChannel();
        if (current != null) {
            current.close();
        }

        channelRef.set(nettyChannel);

        // This indicates that the connection is available.
        Promise<Object> connectingPromise = connectingPromiseRef.get();
        if (connectingPromise != null) {
            connectingPromise.trySuccess(CONNECTED_OBJECT);
        }

        nettyChannel.attr(CONNECTION).set(this);

        if (readyOnConnected()) connectionReady();

        if (logger.isDebugEnabled()) {
            logger.debug("Connection:{} connected", this);
        }
    }

    /**
     * {@code !(channel instanceof io.netty.channel.Channel)} 成立时直接结束处理。
     * 相关处理委托给 {@code states.update}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#onGoaway
     */
    @Override
    public void onGoaway(Object channel) {
        if (!(channel instanceof io.netty.channel.Channel)) {
            return;
        }

        io.netty.channel.Channel nettyChannel = (io.netty.channel.Channel) channel;
        if (channelRef.compareAndSet(nettyChannel, null)) {
            states.update(State.TRANSIENT_FAILURE);
            // Ensure the channel is closed
            if (nettyChannel.isOpen()) {
                nettyChannel.close();
            }
            NettyChannel.removeChannelIfDisconnected(nettyChannel);
            if (logger.isDebugEnabled()) {
                logger.debug("Connection:{} goaway", this);
            }
        }
    }

    /**
     * 处理断连。相关处理委托给 {@code states.update}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#onDisconnected
     */
    @Override
    public void onDisconnected(Object channel) {
        if (channel instanceof io.netty.channel.Channel
                && channelRef.compareAndSet((io.netty.channel.Channel) channel, null)) {
            states.update(State.TRANSIENT_FAILURE);
        }
    }

    /**
     * 读取通道。{@code c}为空时返回 {@code null}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractClient#getChannel
     */
    @Override
    protected Channel getChannel() {
        io.netty.channel.Channel c = getNettyChannel();
        if (c == null) {
            return null;
        }
        return NettyChannel.getOrAddChannel(c, getUrl(), this);
    }

    /**
     * 读取Netty通道。结果取自 {@code channelRef.get()}。
     *
     * @return Netty通道
     */
    private io.netty.channel.Channel getNettyChannel() {
        return channelRef.get();
    }

    /**
     * 清除Netty通道。具体调用 {@code channelRef.set(null)}。
     */
    protected void clearNettyChannel() {
        channelRef.set(null);
    }

    /**
     * 读取通道。
     * 结果取自 {@code Boolean.TRUE.equals(generalizable) ? (T) getNettyChannel() : (T) getChannel()}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#getChannel
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T getChannel(Boolean generalizable) {
        return Boolean.TRUE.equals(generalizable) ? (T) getNettyChannel() : (T) getChannel();
    }

    /**
     * 判断可用状态条件是否成立。{@code isClosed()} 成立时返回 {@code false}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#isAvailable
     */
    @Override
    public boolean isAvailable() {
        if (isClosed()) {
            return false;
        }
        io.netty.channel.Channel nettyChannel = getNettyChannel();
        if (nettyChannel != null && nettyChannel.isActive()) {
            return true;
        }

        if (init.compareAndSet(false, true)) {
            try {
                connect();
            } catch (RemotingException e) {
                logger.error(TRANSPORT_FAILED_RECONNECT, "", "", "Failed to connect to server: " + getConnectAddress());
            }
        }

        getOrCreateConnectingPromise().awaitUninterruptibly(getConnectTimeout(), TimeUnit.MILLISECONDS);
        // destroy connectingPromise after used
        synchronized (this) {
            connectingPromiseRef.set(null);
        }

        nettyChannel = getNettyChannel();
        return nettyChannel != null && nettyChannel.isActive();
    }

    /**
     * 相关处理委托给 {@code connectingPromiseRef.compareAndSet}。
     */
    private Promise<Object> getOrCreateConnectingPromise() {
        connectingPromiseRef.compareAndSet(null, new DefaultPromise<>(GlobalEventExecutor.INSTANCE));
        return connectingPromiseRef.get();
    }

    /**
     * 读取关闭异步写入凭据。
     *
     * @return 关闭异步写入凭据
     */
    public Promise<Void> getClosePromise() {
        return closePromise;
    }

    /**
     * 结果取自 {@code channel.attr(CONNECTION).get()}。
     *
     * @param channel 通道
     */
    public static AbstractConnectionClient getConnectionClientFromChannel(io.netty.channel.Channel channel) {
        return channel.attr(CONNECTION).get();
    }

    /**
     * {@code !isAvailable()} 成立时抛出 {@code RemotingException}。
     * 其中判断可用状态条件是否成立的步骤交给 {@link #isAvailable}。
     *
     * @param request 请求
     */
    public ChannelFuture write(Object request) throws RemotingException {
        if (!isAvailable()) {
            throw new RemotingException(
                    null,
                    null,
                    "Failed to send request " + request + ", cause: The channel to " + remote + " is closed!");
        }
        return getNettyChannel().writeAndFlush(request);
    }

    /**
     * 添加已连接监听器。具体调用 {@code connectedPromise.addListener(future -> func.run())}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#addConnectedListener
     */
    @Override
    public void addConnectedListener(Runnable func) {
        connectedPromise.addListener(future -> func.run());
    }

    /**
     * 添加断连监听器。
     * 具体调用 {@code disconnectedPromise.addListener(future -> func.run())}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#addDisconnectedListener
     */
    @Override
    public void addDisconnectedListener(Runnable func) {
        disconnectedPromise.addListener(future -> func.run());
    }

    /**
     * 添加关闭监听器。具体调用 {@code closePromise.addListener(future -> func.run())}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#addCloseListener
     */
    @Override
    public void addCloseListener(Runnable func) {
        closePromise.addListener(future -> func.run());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code close()}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#destroy
     */
    @Override
    public void destroy() {
        close();
    }

    /**
     * 转换为字符串。其中读取通道的步骤交给 {@code getChannel}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractClient#toString
     */
    @Override
    public String toString() {
        return super.toString() + " (Ref=" + getCounter() + ",local="
                + Optional.ofNullable(getChannel())
                        .map(Channel::getLocalAddress)
                        .orElse(null) + ",remote=" + getRemoteAddress();
    }

    /**
     * Netty 4 传输中的监听器。承接 {@code ChannelFutureListener} 的约定。
     */
    class ConnectionListener implements ChannelFutureListener {

        /**
         * {@code !isReconnecting.compareAndSet(true, false)} 成立时直接结束处理。
         * 相关处理委托给 {@code isReconnecting.compareAndSet}。
         *
         * @param future 异步结果
         */
        @Override
        public void operationComplete(ChannelFuture future) {
            if (!isReconnecting.compareAndSet(true, false)) {
                return;
            }
            if (future.isSuccess()) {
                return;
            }
            connectionFailed();
            Promise<Object> connecting = connectingPromiseRef.get();
            if (connecting != null) connecting.tryFailure(future.cause());
            AbstractNettyConnectionClient connectionClient = AbstractNettyConnectionClient.this;
            if (connectionClient.isClosed() || connectionClient.getCounter() == 0) {
                if (logger.isDebugEnabled()) {
                    logger.debug(
                            "Connection:{} aborted to reconnect. {}",
                            connectionClient,
                            future.cause().getMessage());
                }
                return;
            }
            if (logger.isDebugEnabled()) {
                logger.debug(
                        "Connection:{} is reconnecting, attempt=0 cause={}",
                        connectionClient,
                        future.cause().getMessage());
            }

            // Notify the connection is unavailable.
            disconnectedPromise.trySuccess(null);

            scheduleReconnect(reconnectDuration, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 保存Netty 4 传输所需的状态、监听器集合。
     */
    private final class StateTracker {
        /** 状态。由 {@link #update} 更新的状态。 */
        private volatile State state = State.IDLE;

        /** 监听器集合。 */
        private final Set<Consumer<State>> listeners = new LinkedHashSet<>();

        /**
         * 其中通知监听器的步骤交给 {@link #notifyListener}。
         *
         * @param listener 监听器
         */
        synchronized AutoCloseable subscribe(Consumer<State> listener) {
            Objects.requireNonNull(listener, "listener");
            Consumer<State> registration = listener::accept;
            if (state != State.SHUTDOWN) listeners.add(registration);
            notifyListener(registration);
            return () -> {
                synchronized (StateTracker.this) {
                    listeners.remove(registration);
                }
            };
        }

        /**
         * {@code state == State.SHUTDOWN || state == next} 成立时直接结束处理。
         * 其中通知监听器的步骤交给 {@link #notifyListener}。
         *
         * @param next 下一项
         */
        synchronized void update(State next) {
            if (state == State.SHUTDOWN || state == next) return;
            state = next;
            for (Consumer<State> listener : new ArrayList<>(listeners)) {
                if (listeners.contains(listener)) notifyListener(listener);
            }
            if (next == State.SHUTDOWN) listeners.clear();
        }

        /**
         * 通知监听器。相关处理委托给 {@code listener.accept}。
         *
         * @param listener 监听器
         */
        private void notifyListener(Consumer<State> listener) {
            try {
                listener.accept(state);
            } catch (RuntimeException error) {
                logger.warn(TRANSPORT_UNEXPECTED_EXCEPTION, "", "", "Connection state listener failed", error);
            }
        }
    }
}
