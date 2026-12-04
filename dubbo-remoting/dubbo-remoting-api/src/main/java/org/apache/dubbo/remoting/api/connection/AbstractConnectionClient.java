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
package org.apache.dubbo.remoting.api.connection;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.api.WireProtocol;
import org.apache.dubbo.remoting.transport.AbstractClient;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLongFieldUpdater;
import java.util.function.Consumer;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_ERROR_CLOSE_CLIENT;

/**
 * 远程通信中的 {@code AbstractConnectionClient}。
 * 承接 {@link org.apache.dubbo.remoting.transport.AbstractClient} 的约定。
 */
public abstract class AbstractConnectionClient extends AbstractClient implements ConnectionStateProvider {

    /** 协议。 */
    protected WireProtocol protocol;

    /** 远端。 */
    protected InetSocketAddress remote;

    /** 初始化。 */
    protected AtomicBoolean init;

    protected static final Object CONNECTED_OBJECT = new Object();

    private volatile long counter;

    private static final AtomicLongFieldUpdater<AbstractConnectionClient> COUNTER_UPDATER =
            AtomicLongFieldUpdater.newUpdater(AbstractConnectionClient.class, "counter");

    /**
     * 将 {@code url, handler} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    protected AbstractConnectionClient(URL url, ChannelHandler handler) throws RemotingException {
        super(url, handler);
    }

    protected AbstractConnectionClient() {}

    @Override
    public State getConnectivityState() {
        return isClosed() ? State.SHUTDOWN : isConnected() ? State.READY : State.TRANSIENT_FAILURE;
    }

    /**
     * 内部调用 {@link #getConnectivityState}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.remoting.api.connection.ConnectionStateProvider#addConnectivityListener
     */
    @Override
    public AutoCloseable addConnectivityListener(Consumer<State> listener) {
        // Compatibility fallback for transports that do not expose repeated state notifications.
        listener.accept(getConnectivityState());
        return () -> {};
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * Called for channel loss; stale channels must not invalidate a replacement connection.
     *
     * @param channel 通道
     */
    public void onDisconnected(Object channel) {}

    /**
     * 将处理委托给下层对象。具体调用 {@code COUNTER_UPDATER.set(this, 1L)}。
     */
    public final void increase() {
        COUNTER_UPDATER.set(this, 1L);
    }

    /**
     * 执行期间递增 {@code COUNTER_UPDATER}。
     *
     * Increments the reference count by 1.
     *
     * @return 条件是否成立
     */
    public final boolean retain() {
        long oldCount = COUNTER_UPDATER.getAndIncrement(this);
        if (oldCount <= 0) {
            COUNTER_UPDATER.getAndDecrement(this);
            logger.info(
                    "Retain failed, because connection " + remote
                            + " has been destroyed but not yet removed, will create a new one instead."
                            + " Check logs below to confirm that this connection finally gets removed to make sure there's no potential memory leak!");
            return false;
        }
        return true;
    }

    /**
     * 内部调用 {@link #destroy}。
     *
     * Decreases the reference count by 1 and calls {@link this#destroy} if the reference count reaches 0.
     *
     * @return 条件是否成立
     */
    public boolean release() {
        long remainingCount = COUNTER_UPDATER.decrementAndGet(this);

        if (remainingCount == 0) {
            logger.info("Destroying connection to {}, because the reference count reaches 0", remote);
            destroy();
            return true;
        } else if (remainingCount <= -1) {
            logger.warn(PROTOCOL_ERROR_CLOSE_CLIENT, "", "", "This instance has been destroyed");
            return false;
        } else {
            return false;
        }
    }

    /**
     * 初始化连接客户端。
     *
     * init config and attribute.
     */
    protected abstract void initConnectionClient();

    /**
     * 判断可用状态条件是否成立。
     *
     * connection is available.
     *
     * @return boolean
     */
    public abstract boolean isAvailable();

    /**
     * 添加已连接监听器。
     *
     * add a listener that will be executed when a connection is established.
     *
     * @param func execute function
     */
    public abstract void addConnectedListener(Runnable func);

    /**
     * 添加断连监听器。
     *
     * Add a listener that will be executed when the connection is disconnected.
     *
     * @param func execute function
     */
    public abstract void addDisconnectedListener(Runnable func);

    /**
     * 添加关闭监听器。
     *
     * add a listener that will be executed when the connection is closed.
     *
     * @param func execute function
     */
    public abstract void addCloseListener(Runnable func);

    /**
     * 处理已连接。
     *
     * when connected, callback.
     *
     * @param channel Channel
     */
    public abstract void onConnected(Object channel);

    /**
     * 实现 {@code onGoaway} 时以通道为输入。
     *
     * when goaway, callback.
     *
     * @param channel Channel
     */
    public abstract void onGoaway(Object channel);

    /**
     * This method will be invoked when counter reaches 0, override this method to destroy materials related to the specific resource.
     */
    public abstract void destroy();

    /**
     * 读取通道。
     *
     * if generalizable, return NIOChannel
     * else return Dubbo Channel
     *
     * @param generalizable generalizable
     * @return Dubbo Channel or NIOChannel such as NettyChannel
     */
    public abstract <T> T getChannel(Boolean generalizable);

    /**
     * 结果取自 {@code COUNTER_UPDATER.get(this)}。
     *
     * Get counter
     */
    public long getCounter() {
        return COUNTER_UPDATER.get(this);
    }
}
