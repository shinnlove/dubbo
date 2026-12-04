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
package org.apache.dubbo.remoting.transport;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.threadpool.manager.ExecutorRepository;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.common.utils.ExecutorUtil;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelEvent;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.RemotingServer;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ExecutorService;

import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_VALUE;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.config.Constants.SERVER_THREAD_POOL_NAME;
import static org.apache.dubbo.remoting.Constants.ACCEPTS_KEY;
import static org.apache.dubbo.remoting.Constants.DEFAULT_ACCEPTS;

/**
 * 网络传输与通道事件中的 {@code AbstractServer}。
 * 承接 {@link org.apache.dubbo.remoting.transport.AbstractEndpoint} 的约定。
 */
public abstract class AbstractServer extends AbstractEndpoint implements RemotingServer {

    /** 由 构造函数 添加元素的集合执行器服务。 */
    private Set<ExecutorService> executors = new ConcurrentHashSet<>();

    /** 本地地址。保存 {@link #getLocalAddress} 返回的值。 */
    private InetSocketAddress localAddress;

    /** 保存 {@link #getBindAddress} 返回的值。 */
    private InetSocketAddress bindAddress;

    /** 保存 {@link #getAccepts} 返回的值。 */
    private int accepts;

    /** 执行器仓库。 */
    private ExecutorRepository executorRepository;

    /**
     * 使用URL、处理器 创建 {@code AbstractServer}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public AbstractServer(URL url, ChannelHandler handler) throws RemotingException {
        super(url, handler);
        executorRepository = ExecutorRepository.getInstance(url.getOrDefaultApplicationModel());
        localAddress = getUrl().toInetSocketAddress();

        String bindIp = getUrl().getParameter(Constants.BIND_IP_KEY, getUrl().getHost());
        int bindPort = getUrl().getParameter(Constants.BIND_PORT_KEY, getUrl().getPort());
        if (url.getParameter(ANYHOST_KEY, false) || NetUtils.isInvalidLocalHost(bindIp)) {
            bindIp = ANYHOST_VALUE;
        }
        bindAddress = new InetSocketAddress(bindIp, bindPort);
        this.accepts = url.getParameter(ACCEPTS_KEY, DEFAULT_ACCEPTS);
        try {
            doOpen();
            if (logger.isInfoEnabled()) {
                logger.info("[SERVICE_PUBLISH][METADATA_REGISTER] Start "
                        + getClass().getSimpleName() + " bind " + getBindAddress() + ", export " + getLocalAddress());
            }
        } catch (Throwable t) {
            throw new RemotingException(
                    url.toInetSocketAddress(),
                    null,
                    "Failed to bind " + getClass().getSimpleName() + " on " + bindAddress + ", cause: "
                            + t.getMessage(),
                    t);
        }
        executors.add(
                executorRepository.createExecutorIfAbsent(ExecutorUtil.setThreadName(url, SERVER_THREAD_POOL_NAME)));
    }

    protected abstract void doOpen() throws Throwable;

    protected abstract void doClose() throws Throwable;

    /**
     * 读取通道集合大小。
     *
     * @return 通道集合大小
     */
    protected abstract int getChannelsSize();

    /**
     * URL为空时直接结束处理。相关处理委托给 {@code ExecutorUtil.setThreadName}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.remoting.transport.AbstractEndpoint#reset(org.apache.dubbo.common.URL)
     */
    @Override
    public void reset(URL url) {
        if (url == null) {
            return;
        }

        try {
            if (url.hasParameter(ACCEPTS_KEY)) {
                int a = url.getParameter(ACCEPTS_KEY, 0);
                if (a > 0) {
                    this.accepts = a;
                }
            }
        } catch (Throwable t) {
            logger.error(INTERNAL_ERROR, "unknown error in remoting module", "", t.getMessage(), t);
        }

        ExecutorService executor =
                executorRepository.createExecutorIfAbsent(ExecutorUtil.setThreadName(url, SERVER_THREAD_POOL_NAME));
        executors.add(executor);
        executorRepository.updateThreadpool(url, executor);
        super.setUrl(getUrl().addParameters(url.getParameters()));
    }

    /**
     * 通过 {@code channel} 发送消息。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        Collection<Channel> channels = getChannels();
        for (Channel channel : channels) {
            if (channel.isConnected()) {
                channel.send(message, sent);
            }
        }
    }

    /**
     * 内部调用 {@link #getBindAddress}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractPeer#close()
     */
    @Override
    public void close() {
        if (logger.isInfoEnabled()) {
            logger.info("Close " + getClass().getSimpleName() + " bind " + getBindAddress() + ", export "
                    + getLocalAddress());
        }

        for (ExecutorService executor : executors) {
            ExecutorUtil.shutdownNow(executor, 100);
        }

        try {
            super.close();
        } catch (Throwable e) {
            logger.warn(INTERNAL_ERROR, "unknown error in remoting module", "", e.getMessage(), e);
        }

        try {
            doClose();
        } catch (Throwable e) {
            logger.warn(INTERNAL_ERROR, "unknown error in remoting module", "", e.getMessage(), e);
        }
    }

    /**
     * 相关处理委托给 {@code ExecutorUtil.gracefulShutdown}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.transport.AbstractPeer#close(int)
     */
    @Override
    public void close(int timeout) {
        for (ExecutorService executor : executors) {
            ExecutorUtil.gracefulShutdown(executor, timeout);
        }
        close();
    }

    /**
     * 读取本地地址。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return localAddress;
    }

    /**
     * 返回字段 {@code bindAddress}。
     */
    public InetSocketAddress getBindAddress() {
        return bindAddress;
    }

    /**
     * 返回字段 {@code accepts}。
     */
    public int getAccepts() {
        return accepts;
    }

    /**
     * 其中读取通道集合大小的步骤交给 {@link #getChannelsSize}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractPeer#connected
     */
    @Override
    public void connected(Channel ch) throws RemotingException {
        // If the server has entered the shutdown process, reject any new connection
        if (this.isClosing() || this.isClosed()) {
            logger.warn(
                    INTERNAL_ERROR,
                    "unknown error in remoting module",
                    "",
                    "Close new channel " + ch
                            + ", cause: server is closing or has been closed. For example, receive a new connect request while in shutdown process.");
            ch.close();
            return;
        }

        if (accepts > 0 && getChannelsSize() > accepts) {
            logger.error(
                    INTERNAL_ERROR,
                    "unknown error in remoting module",
                    "",
                    "Close channel " + ch + ", cause: The server " + ch.getLocalAddress()
                            + " connections greater than max config " + accepts);
            ch.close();
            return;
        }
        super.connected(ch);
    }

    /**
     * 其中读取通道集合大小的步骤交给 {@link #getChannelsSize}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractPeer#disconnected
     */
    @Override
    public void disconnected(Channel ch) throws RemotingException {
        if (getChannelsSize() == 0) {
            logger.info(
                    "All clients has disconnected from " + ch.getLocalAddress() + ". You can graceful shutdown now.");
        }
        super.disconnected(ch);
    }

    @Override
    public void fireChannelEvent(ChannelEvent event) {
        // Default implementation does nothing.
        // Subclasses can override this method to implement protocol-specific event handling.
        logger.warn(
                INTERNAL_ERROR,
                "unknown error in remoting module",
                "",
                "The fireChannelEvent method is not implemented for "
                        + getClass().getName() + ", event: " + event);
    }
}
