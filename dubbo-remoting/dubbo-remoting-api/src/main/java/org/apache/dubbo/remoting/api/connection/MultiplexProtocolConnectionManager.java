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
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;

/**
 * 在 Dubbo SPI 配置中以 {@code multiple} 登记到 {@link org.apache.dubbo.remoting.api.connection.ConnectionManager}。
 * 所在模块负责远程通信。
 */
public class MultiplexProtocolConnectionManager implements ConnectionManager {
    /** 字符串常量，取值为 {@code "multiple"}。 */
    public static final String NAME = "multiple";

    /** 协议集合的索引，映射类型为 {@code ConcurrentMap<String, ConnectionManager>}。 */
    private final ConcurrentMap<String, ConnectionManager> protocols = new ConcurrentHashMap<>(1);

    /** 框架作用域模型。 */
    private FrameworkModel frameworkModel;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public MultiplexProtocolConnectionManager(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * 相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     * @see org.apache.dubbo.remoting.api.connection.ConnectionManager#connect
     */
    @Override
    public AbstractConnectionClient connect(URL url, ChannelHandler handler) {
        final ConnectionManager manager = ConcurrentHashMapUtils.computeIfAbsent(
                protocols, url.getProtocol(), this::createSingleProtocolConnectionManager);
        return manager.connect(url, handler);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code protocols.values().forEach(p -> p.forEachConnection(connectionConsumer))}。
     *
     * @param connectionConsumer 连接消费者
     * @see org.apache.dubbo.remoting.api.connection.ConnectionManager#forEachConnection
     */
    @Override
    public void forEachConnection(Consumer<AbstractConnectionClient> connectionConsumer) {
        protocols.values().forEach(p -> p.forEachConnection(connectionConsumer));
    }

    private ConnectionManager createSingleProtocolConnectionManager(String protocol) {
        return frameworkModel
                .getExtensionLoader(ConnectionManager.class)
                .getExtension(SingleProtocolConnectionManager.NAME);
    }
}
