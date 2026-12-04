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
package org.apache.dubbo.qos.server;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.qos.api.PermissionLevel;
import org.apache.dubbo.qos.api.QosConfiguration;
import org.apache.dubbo.qos.server.handler.QosProcessHandler;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.concurrent.atomic.AtomicBoolean;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.DefaultThreadFactory;

/**
 * 保存QoS 管理命令所需的主机名、端口、{@code acceptForeignIp}。相关操作从 {@code start} 进入。
 *
 * A server serves for both telnet access and http access
 * <ul>
 * <li>static initialize server</li>
 * <li>start server and bind port</li>
 * <li>close server</li>
 * </ul>
 */
public class Server {

    /** 记录 Server 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(Server.class);

    /** 主机名。由 {@link #setHost} 更新，{@link #getHost} 读取。 */
    private String host;

    /** 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。 */
    private int port;

    /** 由 {@link #setAcceptForeignIp} 更新，{@link #isAcceptForeignIp} 读取。 */
    private boolean acceptForeignIp = true;

    /** 由 {@link #setAcceptForeignIpWhitelist} 更新的状态。 */
    private String acceptForeignIpWhitelist = StringUtils.EMPTY_STRING;

    /** 由 {@link #setAnonymousAccessPermissionLevel} 更新的状态。 */
    private String anonymousAccessPermissionLevel = PermissionLevel.NONE.name();

    /** 由 {@link #setAnonymousAllowCommands} 更新的状态。 */
    private String anonymousAllowCommands = StringUtils.EMPTY_STRING;

    /** 在 {@link #stop} 中通过 {@code shutdownGracefully} 访问的 {@code EventLoopGroup}。 */
    private EventLoopGroup boss;

    /** 在 {@link #stop} 中通过 {@code shutdownGracefully} 访问的 {@code EventLoopGroup}。 */
    private EventLoopGroup worker;

    /** 框架作用域模型。 */
    private FrameworkModel frameworkModel;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public Server(FrameworkModel frameworkModel) {
        this.welcome = DubboLogo.DUBBO;
        this.frameworkModel = frameworkModel;
    }

    /** 由 {@link #setWelcome} 更新，{@link #getWelcome} 读取。 */
    private String welcome;

    /** 已启动。 */
    private AtomicBoolean started = new AtomicBoolean();

    /**
     * 将 {@code welcome} 保存到字段 {@code welcome}。
     *
     * welcome message
     */
    public void setWelcome(String welcome) {
        this.welcome = welcome;
    }

    /**
     * 读取端口。
     *
     * @return 端口
     */
    public int getPort() {
        return port;
    }

    /**
     * {@code !started.compareAndSet(false, true)} 成立时直接结束处理。
     * 相关处理委托给 {@code started.compareAndSet}。
     *
     * start server, bind port
     */
    public void start() throws Throwable {
        if (!started.compareAndSet(false, true)) {
            return;
        }
        boss = new NioEventLoopGroup(1, new DefaultThreadFactory("qos-boss", true));
        worker = new NioEventLoopGroup(0, new DefaultThreadFactory("qos-worker", true));
        ServerBootstrap serverBootstrap = new ServerBootstrap();
        serverBootstrap.group(boss, worker);
        serverBootstrap.channel(NioServerSocketChannel.class);
        serverBootstrap.option(ChannelOption.SO_REUSEADDR, true);
        serverBootstrap.childOption(ChannelOption.TCP_NODELAY, true);
        serverBootstrap.childHandler(new ChannelInitializer<Channel>() {

            @Override
            protected void initChannel(Channel ch) throws Exception {
                ch.pipeline()
                        .addLast(new QosProcessHandler(
                                frameworkModel,
                                QosConfiguration.builder()
                                        .welcome(welcome)
                                        .acceptForeignIp(acceptForeignIp)
                                        .acceptForeignIpWhitelist(acceptForeignIpWhitelist)
                                        .anonymousAccessPermissionLevel(anonymousAccessPermissionLevel)
                                        .anonymousAllowCommands(anonymousAllowCommands)
                                        .build()));
            }
        });
        try {
            if (StringUtils.isBlank(host)) {
                serverBootstrap.bind(port).sync();
            } else {
                serverBootstrap.bind(host, port).sync();
            }

            logger.info("qos-server bind localhost:" + port);
        } catch (Throwable throwable) {
            throw new QosBindException("qos-server can not bind localhost:" + port, throwable);
        }
    }

    /**
     * 相关处理委托给 {@code started.set}。
     *
     * close server
     */
    public void stop() {
        logger.info("qos-server stopped.");
        if (boss != null) {
            boss.shutdownGracefully();
        }
        if (worker != null) {
            worker.shutdownGracefully();
        }
        started.set(false);
    }

    /**
     * 读取主机名。
     *
     * @return 主机名
     */
    public String getHost() {
        return host;
    }

    /**
     * 设置主机名。
     *
     * @param host 主机名
     */
    public void setHost(String host) {
        this.host = host;
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public void setPort(int port) {
        this.port = port;
    }

    /**
     * 返回字段 {@code acceptForeignIp}。
     *
     * @return 条件是否成立
     */
    public boolean isAcceptForeignIp() {
        return acceptForeignIp;
    }

    /**
     * 将 {@code acceptForeignIp} 保存到字段 {@code acceptForeignIp}。
     */
    public void setAcceptForeignIp(boolean acceptForeignIp) {
        this.acceptForeignIp = acceptForeignIp;
    }

    /**
     * 将 {@code acceptForeignIpWhitelist} 保存到字段 {@code acceptForeignIpWhitelist}。
     */
    public void setAcceptForeignIpWhitelist(String acceptForeignIpWhitelist) {
        this.acceptForeignIpWhitelist = acceptForeignIpWhitelist;
    }

    /**
     * 将 {@code anonymousAccessPermissionLevel} 保存到字段 {@code anonymousAccessPermissionLevel}。
     */
    public void setAnonymousAccessPermissionLevel(String anonymousAccessPermissionLevel) {
        this.anonymousAccessPermissionLevel = anonymousAccessPermissionLevel;
    }

    /**
     * 将 {@code anonymousAllowCommands} 保存到字段 {@code anonymousAllowCommands}。
     */
    public void setAnonymousAllowCommands(String anonymousAllowCommands) {
        this.anonymousAllowCommands = anonymousAllowCommands;
    }

    /**
     * 返回字段 {@code welcome}。
     */
    public String getWelcome() {
        return welcome;
    }

    /**
     * 判断已启动条件是否成立。判定条件为 {@code started.get()}。
     *
     * @return 条件是否成立
     */
    public boolean isStarted() {
        return started.get();
    }
}
