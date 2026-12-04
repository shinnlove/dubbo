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
package org.apache.dubbo.remoting;

import org.apache.dubbo.common.Resetable;

import java.net.InetSocketAddress;
import java.util.Collection;

/**
 * 远程通信的接口。承接 {@link org.apache.dubbo.remoting.Endpoint} 的约定。
 *
 * Remoting Server. (API/SPI, Prototype, ThreadSafe)
 * <p>
 * <a href="http://en.wikipedia.org/wiki/Client%E2%80%93server_model">Client/Server</a>
 *
 * @see org.apache.dubbo.remoting.Transporter#bind(org.apache.dubbo.common.URL, ChannelHandler)
 */
public interface RemotingServer extends Endpoint, Resetable, IdleSensible {

    /**
     * 实现 {@code isBound} 时返回 {@code boolean} 类型的结果。
     *
     * is bound.
     *
     * @return bound
     */
    boolean isBound();

    /**
     * 读取通道集合。
     *
     * get channels.
     *
     * @return channels
     */
    Collection<Channel> getChannels();

    /**
     * 实现 {@code fireChannelEvent} 时以事件为输入。
     *
     * Fire a custom event to all connected channels.
     * <p>
     * Different protocols can interpret and handle these events in their own way.
     *
     * @param event the event to fire
     */
    void fireChannelEvent(ChannelEvent event);

    /**
     * 读取通道。
     *
     * get channel.
     *
     * @param remoteAddress
     * @return channel
     */
    Channel getChannel(InetSocketAddress remoteAddress);

    /**
     * 实现 {@code reset} 时以参数集合为输入。
     *
     * @param parameters 参数集合
     */
    @Deprecated
    void reset(org.apache.dubbo.common.Parameters parameters);
}
