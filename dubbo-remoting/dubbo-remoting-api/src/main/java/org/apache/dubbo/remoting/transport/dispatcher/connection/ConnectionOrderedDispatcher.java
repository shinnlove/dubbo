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
package org.apache.dubbo.remoting.transport.dispatcher.connection;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Dispatcher;

/**
 * 在 Dubbo SPI 配置中以 {@code connection} 登记到 {@link org.apache.dubbo.remoting.Dispatcher}。
 * 所在模块负责网络传输与通道事件。
 *
 * connect disconnect ensure the order
 */
public class ConnectionOrderedDispatcher implements Dispatcher {

    /** 字符串常量，取值为 {@code "connection"}。 */
    public static final String NAME = "connection";

    /**
     * 新建并返回 {@code ConnectionOrderedChannelHandler}。
     *
     * @param handler 处理器
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.remoting.Dispatcher#dispatch
     */
    @Override
    public ChannelHandler dispatch(ChannelHandler handler, URL url) {
        return new ConnectionOrderedChannelHandler(handler, url);
    }
}
