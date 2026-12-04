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
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.api.connection.AbstractConnectionClient;
import org.apache.dubbo.remoting.api.connection.ConnectionManager;

import java.util.function.Consumer;

/**
 * 在 Dubbo SPI 配置中以 {@code netty4} 登记到 {@link org.apache.dubbo.remoting.api.connection.ConnectionManager}。
 * 所在模块负责Netty 4 传输。
 */
public class NettyConnectionManager implements ConnectionManager {
    /** 字符串常量，取值为 {@code "netty4"}。 */
    public static final String NAME = "netty4";

    /**
     * 返回路径中使用 {@code new NettyConnectionClient(url, handler)} 作为结果。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     * @see org.apache.dubbo.remoting.api.connection.ConnectionManager#connect
     */
    @Override
    public AbstractConnectionClient connect(URL url, ChannelHandler handler) {
        try {
            return new NettyConnectionClient(url, handler);
        } catch (RemotingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param connectionConsumer 连接消费者
     * @see org.apache.dubbo.remoting.api.connection.ConnectionManager#forEachConnection
     */
    @Override
    public void forEachConnection(Consumer<AbstractConnectionClient> connectionConsumer) {
        // Do nothing.
    }
}
