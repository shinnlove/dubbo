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
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;

/**
 * 在 Dubbo SPI 配置中以 {@code single} 登记到 {@link org.apache.dubbo.remoting.api.connection.ConnectionManager}。
 * 所在模块负责远程通信。
 */
public class SingleProtocolConnectionManager implements ConnectionManager {
    /** 记录 SingleProtocolConnectionManager 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(SingleProtocolConnectionManager.class);

    /** 字符串常量，取值为 {@code "single"}。 */
    public static final String NAME = "single";

    /** {@code connections}的索引，映射类型为 {@code ConcurrentMap<String, AbstractConnectionClient>}。 */
    private final ConcurrentMap<String, AbstractConnectionClient> connections = new ConcurrentHashMap<>(16);

    /** 框架作用域模型。 */
    private FrameworkModel frameworkModel;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public SingleProtocolConnectionManager(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * URL为空时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code url.getAttribute}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     * @see org.apache.dubbo.remoting.api.connection.ConnectionManager#connect
     */
    @Override
    public AbstractConnectionClient connect(URL url, ChannelHandler handler) {
        if (url == null) {
            throw new IllegalArgumentException("url == null");
        }
        String identity = (String) url.getAttribute("connection.identity");
        String key = identity == null ? url.getAddress() : url.getAddress() + "/" + identity;
        return connections.compute(key, (address, conn) -> {
            String transport = url.getParameter(Constants.TRANSPORTER_KEY, "netty4");
            if (conn == null) {
                return createAbstractConnectionClient(url, handler, address, transport);
            } else {
                boolean shouldReuse = conn.retain();
                if (!shouldReuse) {
                    logger.info("Trying to create a new connection for {}.", address);
                    return createAbstractConnectionClient(url, handler, address, transport);
                }
                return conn;
            }
        });
    }

    /**
     * 创建抽象连接客户端。相关处理委托给 {@code connectionClient.addCloseListener}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     * @param address 地址
     * @param transport 传输
     */
    private AbstractConnectionClient createAbstractConnectionClient(
            URL url, ChannelHandler handler, String address, String transport) {
        ConnectionManager manager =
                frameworkModel.getExtensionLoader(ConnectionManager.class).getExtension(transport);
        final AbstractConnectionClient connectionClient = manager.connect(url, handler);
        connectionClient.addCloseListener(() -> {
            logger.info(
                    "Remove closed connection (with reference count==0) for address {}, a new one will be created for upcoming RPC requests routing to this address.",
                    address);
            connections.remove(address, connectionClient);
        });
        return connectionClient;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code connections.values().forEach(connectionConsumer)}。
     *
     * @param connectionConsumer 连接消费者
     * @see org.apache.dubbo.remoting.api.connection.ConnectionManager#forEachConnection
     */
    @Override
    public void forEachConnection(Consumer<AbstractConnectionClient> connectionConsumer) {
        connections.values().forEach(connectionConsumer);
    }
}
