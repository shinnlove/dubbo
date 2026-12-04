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
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelEvent;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.api.WireProtocol;
import org.apache.dubbo.remoting.api.pu.AbstractPortUnificationServer;
import org.apache.dubbo.remoting.transport.dispatcher.ChannelHandlers;
import org.apache.dubbo.remoting.transport.netty4.ssl.SslContexts;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.util.concurrent.Future;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_VALUE;
import static org.apache.dubbo.common.constants.CommonConstants.IO_THREADS_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.KEEP_ALIVE_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_CLOSE;
import static org.apache.dubbo.remoting.Constants.EVENT_LOOP_BOSS_POOL_NAME;
import static org.apache.dubbo.remoting.Constants.EVENT_LOOP_WORKER_POOL_NAME;

/**
 * Netty 4 传输中的 {@code NettyPortUnificationServer}。
 * 承接 {@link org.apache.dubbo.remoting.api.pu.AbstractPortUnificationServer} 的约定。
 *
 * PortUnificationServer.
 */
public class NettyPortUnificationServer extends AbstractPortUnificationServer {

    private int serverShutdownTimeoutMills;

    /**
     * 启动。由 {@link #doOpen0} 更新的状态。
     *
     * netty server bootstrap.
     */
    private ServerBootstrap bootstrap;

    /**
     * 通道。
     *
     * the boss channel that receive connections and dispatch these to worker channel.
     */
    private io.netty.channel.Channel channel;

    /** 在 {@link #closeBootstrap} 中通过 {@code shutdownGracefully} 访问的 {@code EventLoopGroup}。 */
    private EventLoopGroup bossGroup;

    /** 在 {@link #closeBootstrap} 中通过 {@code shutdownGracefully} 访问的 {@code EventLoopGroup}。 */
    private EventLoopGroup workerGroup;

    /** Dubbo通道集合的索引，映射类型为 {@code Map<String, Channel>}。 */
    private Map<String, Channel> dubboChannels;

    /**
     * 将 {@code url, ChannelHandlers.wrap(handler, url)} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public NettyPortUnificationServer(URL url, ChannelHandler handler) throws RemotingException {
        super(url, ChannelHandlers.wrap(handler, url));
    }

    /**
     * 添加支持的协议。
     * 具体调用 {@code super.addSupportedProtocol(url, ChannelHandlers.wrap(handler, url))}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     * @see org.apache.dubbo.remoting.api.pu.AbstractPortUnificationServer#addSupportedProtocol
     */
    @Override
    public void addSupportedProtocol(URL url, ChannelHandler handler) {
        super.addSupportedProtocol(url, ChannelHandlers.wrap(handler, url));
    }

    /**
     * 内部调用 {@link #doClose}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractServer#close()
     */
    @Override
    public void close() {
        if (channel != null) {
            doClose();
        }
    }

    public void bind() throws Throwable {
        if (channel == null) {
            doOpen();
        }
    }

    /**
     * 其中关闭启动的步骤交给 {@link #closeBootstrap}。
     *
     * @see org.apache.dubbo.remoting.api.pu.AbstractPortUnificationServer#doOpen0
     */
    @Override
    public void doOpen0() {
        SslContexts.prepareServerRefresh(getUrl());
        bootstrap = new ServerBootstrap();

        // initialize dubboChannels and serverShutdownTimeoutMills before potential usage to avoid NPE.
        dubboChannels = new ConcurrentHashMap<>();

        // you can customize name and type of client thread pool by THREAD_NAME_KEY and THREADPOOL_KEY in
        // CommonConstants.
        // the handler will be wrapped: MultiMessageHandler->HeartbeatHandler->handler
        // read config before destroy
        serverShutdownTimeoutMills = ConfigurationUtils.getServerShutdownTimeout(getUrl().getOrDefaultModuleModel());

        bossGroup = NettyEventLoopFactory.eventLoopGroup(1, EVENT_LOOP_BOSS_POOL_NAME);
        workerGroup = NettyEventLoopFactory.eventLoopGroup(
                getUrl().getPositiveParameter(IO_THREADS_KEY, Constants.DEFAULT_IO_THREADS),
                EVENT_LOOP_WORKER_POOL_NAME);

        boolean keepalive = getUrl().getParameter(KEEP_ALIVE_KEY, Boolean.FALSE);
        bootstrap
                .group(bossGroup, workerGroup)
                .channel(NettyEventLoopFactory.serverSocketChannelClass())
                .option(ChannelOption.SO_REUSEADDR, Boolean.TRUE)
                .childOption(ChannelOption.TCP_NODELAY, Boolean.TRUE)
                .childOption(ChannelOption.SO_KEEPALIVE, keepalive)
                .childOption(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) throws Exception {
                        // Do not add idle state handler here, because it should be added in the protocol handler.
                        final ChannelPipeline p = ch.pipeline();
                        NettyChannelHandler nettyChannelHandler =
                                new NettyChannelHandler(dubboChannels, getUrl(), NettyPortUnificationServer.this);
                        NettyPortUnificationServerHandler puHandler = new NettyPortUnificationServerHandler(
                                getUrl(),
                                true,
                                getProtocols(),
                                NettyPortUnificationServer.this,
                                getSupportedUrls(),
                                getSupportedHandlers());
                        p.addLast("channel-handler", nettyChannelHandler);
                        p.addLast("negotiation-protocol", puHandler);
                    }
                });
        // bind

        String bindIp = getUrl().getParameter(Constants.BIND_IP_KEY, getUrl().getHost());
        int bindPort = getUrl().getParameter(Constants.BIND_PORT_KEY, getUrl().getPort());
        if (getUrl().getParameter(ANYHOST_KEY, false) || NetUtils.isInvalidLocalHost(bindIp)) {
            bindIp = ANYHOST_VALUE;
        }
        InetSocketAddress bindAddress = new InetSocketAddress(bindIp, bindPort);
        try {
            ChannelFuture channelFuture = bootstrap.bind(bindAddress);
            channelFuture.syncUninterruptibly();
            channel = channelFuture.channel();
        } catch (Throwable t) {
            closeBootstrap();
            throw t;
        }
    }

    /**
     * 关闭启动。相关处理委托给 {@code ConfigurationUtils.reCalShutdownTime}。
     */
    private void closeBootstrap() {
        try {
            if (bootstrap != null) {
                long timeout = ConfigurationUtils.reCalShutdownTime(serverShutdownTimeoutMills);
                long quietPeriod = Math.min(2000L, timeout);
                Future<?> bossGroupShutdownFuture = bossGroup.shutdownGracefully(quietPeriod, timeout, MILLISECONDS);
                Future<?> workerGroupShutdownFuture =
                        workerGroup.shutdownGracefully(quietPeriod, timeout, MILLISECONDS);
                bossGroupShutdownFuture.awaitUninterruptibly(timeout, MILLISECONDS);
                workerGroupShutdownFuture.awaitUninterruptibly(timeout, MILLISECONDS);
            }
        } catch (Throwable e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
        }
    }

    /**
     * 其中读取通道集合的步骤交给 {@link #getChannels}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractServer#doClose
     */
    @Override
    public void doClose() {

        try {
            if (channel != null) {
                // unbind.
                channel.close();
                channel = null;
            }

        } catch (Throwable e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", "Interrupted while shutting down", e);
        }

        try {
            Collection<Channel> channels = getChannels();
            if (CollectionUtils.isNotEmpty(channels)) {
                for (Channel channel : channels) {
                    try {
                        channel.close();
                    } catch (Throwable e) {
                        logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
                    }
                }
            }
        } catch (Throwable e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
        }

        for (WireProtocol protocol : getProtocols().values()) {
            protocol.close();
        }

        closeBootstrap();
    }

    /**
     * 读取通道集合大小。结果取自 {@code dubboChannels.size()}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractServer#getChannelsSize
     */
    @Override
    protected int getChannelsSize() {
        return dubboChannels.size();
    }

    /**
     * 检查当前状态。判定条件为 {@code channel.isActive()}。
     *
     * @return 条件是否成立
     */
    public boolean isBound() {
        return channel.isActive();
    }

    /**
     * 读取通道集合。相关处理委托给 {@code chs.addAll}。
     *
     * @see org.apache.dubbo.remoting.RemotingServer#getChannels
     */
    @Override
    public Collection<Channel> getChannels() {
        Collection<Channel> chs = new ArrayList<>(this.dubboChannels.size());
        chs.addAll(this.dubboChannels.values());
        return chs;
    }

    /**
     * 读取通道。
     * 结果取自 {@code dubboChannels.get(NetUtils.toAddressString(remoteAddress))}。
     *
     * @param remoteAddress 对端地址
     * @see org.apache.dubbo.remoting.RemotingServer#getChannel
     */
    @Override
    public Channel getChannel(InetSocketAddress remoteAddress) {
        return dubboChannels.get(NetUtils.toAddressString(remoteAddress));
    }

    /**
     * 读取本地地址。相关处理委托给 {@code channel.localAddress}。
     *
     * @return 本地地址
     */
    public InetSocketAddress getLocalAddress() {
        return (InetSocketAddress) channel.localAddress();
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.remoting.IdleSensible#canHandleIdle
     */
    @Override
    public boolean canHandleIdle() {
        return true;
    }

    /**
     * {@code CollectionUtils.isEmpty(channels)} 成立时直接结束处理。
     * 其中读取通道集合的步骤交给 {@link #getChannels}。
     *
     * @param event 事件
     * @see org.apache.dubbo.remoting.transport.AbstractServer#fireChannelEvent
     */
    @Override
    public void fireChannelEvent(ChannelEvent event) {
        Collection<Channel> channels = getChannels();
        if (CollectionUtils.isEmpty(channels)) {
            return;
        }
        for (Channel channel : channels) {
            try {
                if (channel.isConnected()) {
                    fireChannelEventToChannel(channel, event);
                }
            } catch (Throwable e) {
                logger.warn(
                        TRANSPORT_FAILED_CLOSE,
                        "",
                        "",
                        "Failed to fire channel event to channel: " + channel + ", event: " + event,
                        e);
            }
        }
    }

    /**
     * 相关处理委托给 {@code nettyChannel.isActive}。
     *
     * Fire ChannelEvent to the channel.
     * The event will be handled by protocol-specific handlers (e.g., TripleServerConnectionHandler).
     *
     * @param channel the Dubbo channel
     * @param event the channel event to fire
     */
    private void fireChannelEventToChannel(Channel channel, ChannelEvent event) {
        // Get the underlying netty channel and fire the user event
        if (channel instanceof NettyChannel) {
            io.netty.channel.Channel nettyChannel = ((NettyChannel) channel).getNioChannel();
            if (nettyChannel != null && nettyChannel.isActive()) {
                nettyChannel.pipeline().fireUserEventTriggered(event);
            }
        }
    }
}
