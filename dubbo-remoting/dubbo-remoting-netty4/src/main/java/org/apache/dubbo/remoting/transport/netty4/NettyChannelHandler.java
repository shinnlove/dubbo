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
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;

import java.net.InetSocketAddress;
import java.util.Map;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

/**
 * Netty 4 传输中的处理器。承接 {@code ChannelInboundHandlerAdapter} 的约定。
 */
public class NettyChannelHandler extends ChannelInboundHandlerAdapter {
    /** 记录 NettyChannelHandler 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(NettyChannelHandler.class);

    /** Dubbo通道集合的索引，映射类型为 {@code Map<String, Channel>}。 */
    private final Map<String, Channel> dubboChannels;

    private final URL url;

    /** 处理器。 */
    private final ChannelHandler handler;

    /**
     * 构造时保存Dubbo通道集合、URL、处理器。
     *
     * @param dubboChannels Dubbo通道集合
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public NettyChannelHandler(Map<String, Channel> dubboChannels, URL url, ChannelHandler handler) {
        this.dubboChannels = dubboChannels;
        this.url = url;
        this.handler = handler;
    }

    /**
     * 处理底层通道变为活动状态的事件。通过 {@code dubboChannels} 记录键值映射。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        io.netty.channel.Channel ch = ctx.channel();
        NettyChannel channel = NettyChannel.getOrAddChannel(ch, url, handler);
        if (channel != null) {
            dubboChannels.put(NetUtils.toAddressString((InetSocketAddress) ch.remoteAddress()), channel);
            handler.connected(channel);

            if (logger.isInfoEnabled()) {
                logger.info(
                        "The connection {} of {} -> {} is established.",
                        ch,
                        channel.getRemoteAddressKey(),
                        channel.getLocalAddressKey());
            }
        }
    }

    /**
     * 处理底层通道失效的事件。通过 {@code dubboChannels} 移除相应条目。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);
        io.netty.channel.Channel ch = ctx.channel();
        NettyChannel channel = NettyChannel.getOrAddChannel(ch, url, handler);
        try {
            dubboChannels.remove(NetUtils.toAddressString((InetSocketAddress) ch.remoteAddress()));
            if (channel != null) {
                handler.disconnected(channel);

                if (logger.isInfoEnabled()) {
                    logger.info(
                            "The connection {} of {} -> {} is disconnected.",
                            ch,
                            channel.getRemoteAddressKey(),
                            channel.getLocalAddressKey());
                }
            }
        } finally {
            NettyChannel.removeChannel(ch);
        }
    }
}
