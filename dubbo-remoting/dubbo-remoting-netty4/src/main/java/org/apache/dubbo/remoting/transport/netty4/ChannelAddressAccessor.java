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

import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

import java.net.InetSocketAddress;

import io.netty.channel.Channel;

/**
 * Netty 4 传输的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface ChannelAddressAccessor {

    /**
     * 读取协议。
     *
     * @return 协议
     */
    String getProtocol();

    /**
     * 读取对端地址。
     *
     * @param channel 通道
     * @return 对端地址
     */
    InetSocketAddress getRemoteAddress(Channel channel);

    /**
     * 读取本地地址。
     *
     * @param channel 通道
     * @return 本地地址
     */
    InetSocketAddress getLocalAddress(Channel channel);
}
