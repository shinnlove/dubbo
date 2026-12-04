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
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.http3.Http3SslContexts;
import org.apache.dubbo.remoting.transport.AbstractServer;
import org.apache.dubbo.remoting.transport.dispatcher.ChannelHandlers;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;
import io.netty.handler.codec.http3.Http3;
import io.netty.handler.codec.quic.InsecureQuicTokenHandler;
import io.netty.handler.codec.quic.QuicChannel;
import io.netty.util.concurrent.Future;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_CLOSE;
import static org.apache.dubbo.remoting.Constants.EVENT_LOOP_BOSS_POOL_NAME;
import static org.apache.dubbo.remoting.http3.netty4.Constants.PIPELINE_CONFIGURATOR_KEY;

/**
 * Netty 4 传输中的 {@code NettyHttp3Server}。
 * 承接 {@link org.apache.dubbo.remoting.transport.AbstractServer} 的约定。
 */
public class NettyHttp3Server extends AbstractServer {

    /** 通道集合的索引，映射类型为 {@code Map<String, Channel>}。 */
    private Map<String, Channel> channels;

    /** 启动。由 {@link #doOpen} 更新的状态。 */
    private Bootstrap bootstrap;

    /** 在 {@link #closeBootstrap} 中通过 {@code shutdownGracefully} 访问的 {@code EventLoopGroup}。 */
    private EventLoopGroup bossGroup;

    /** 通道。 */
    private io.netty.channel.Channel channel;

    private Consumer<ChannelPipeline> pipelineConfigurator;
    private int serverShutdownTimeoutMills;

    /**
     * 将 {@code url, ChannelHandlers.wrap(handler, url)} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public NettyHttp3Server(URL url, ChannelHandler handler) throws RemotingException {
        super(url, ChannelHandlers.wrap(handler, url));
    }

    /**
     * 其中关闭启动的步骤交给 {@link #closeBootstrap}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractServer#doOpen
     */
    @Override
    @SuppressWarnings("unchecked")
    protected void doOpen() throws Throwable {
        bootstrap = new Bootstrap();

        // initialize pipelineConfigurator and serverShutdownTimeoutMills before potential usage to avoid NPE.
        pipelineConfigurator = (Consumer<ChannelPipeline>) getUrl().getAttribute(PIPELINE_CONFIGURATOR_KEY);
        Objects.requireNonNull(pipelineConfigurator, "pipelineConfigurator should be set");
        serverShutdownTimeoutMills = ConfigurationUtils.getServerShutdownTimeout(getUrl().getOrDefaultModuleModel());

        bossGroup = NettyEventLoopFactory.eventLoopGroup(1, EVENT_LOOP_BOSS_POOL_NAME);
        NettyServerHandler nettyServerHandler = new NettyServerHandler(getUrl(), this);
        channels = nettyServerHandler.getChannels();
        try {
            ChannelFuture channelFuture = bootstrap
                    .group(bossGroup)
                    .channel(NioDatagramChannel.class)
                    .handler(Http3Helper.configCodec(Http3.newQuicServerCodecBuilder(), getUrl())
                            .sslContext(Http3SslContexts.buildServerSslContext(getUrl()))
                            .tokenHandler(InsecureQuicTokenHandler.INSTANCE)
                            .handler(new ChannelInitializer<QuicChannel>() {
                                @Override
                                protected void initChannel(QuicChannel ch) {
                                    ChannelPipeline pipeline = ch.pipeline();
                                    pipelineConfigurator.accept(pipeline);
                                    pipeline.addLast(nettyServerHandler);
                                }
                            })
                            .build())
                    .bind(getBindAddress());
            channelFuture.syncUninterruptibly();
            channel = channelFuture.channel();
        } catch (Throwable t) {
            closeBootstrap();
            throw t;
        }
    }

    /**
     * 其中读取通道集合的步骤交给 {@link #getChannels}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractServer#doClose
     */
    @Override
    protected void doClose() {
        try {
            if (channel != null) {
                // unbind.
                channel.close();
            }
        } catch (Throwable e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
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
        closeBootstrap();
        try {
            if (channels != null) {
                channels.clear();
            }
        } catch (Throwable e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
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
                bossGroupShutdownFuture.syncUninterruptibly();
            }
        } catch (Throwable e) {
            logger.warn(TRANSPORT_FAILED_CLOSE, "", "", e.getMessage(), e);
        }
    }

    /**
     * 读取通道集合大小。结果取自 {@code channels.size()}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractServer#getChannelsSize
     */
    @Override
    protected int getChannelsSize() {
        return channels.size();
    }

    /**
     * 新建并返回 {@code ArrayList}。读取通道集合。
     *
     * @see org.apache.dubbo.remoting.RemotingServer#getChannels
     */
    @Override
    public Collection<Channel> getChannels() {
        return new ArrayList<>(channels.values());
    }

    /**
     * 读取通道。结果取自 {@code channels.get(NetUtils.toAddressString(remoteAddress))}。
     *
     * @param remoteAddress 对端地址
     * @see org.apache.dubbo.remoting.RemotingServer#getChannel
     */
    @Override
    public Channel getChannel(InetSocketAddress remoteAddress) {
        return channels.get(NetUtils.toAddressString(remoteAddress));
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
     * 检查当前状态。判定条件为 {@code channel.isActive()}。
     *
     * @see org.apache.dubbo.remoting.RemotingServer#isBound
     */
    @Override
    public boolean isBound() {
        return channel.isActive();
    }
}
