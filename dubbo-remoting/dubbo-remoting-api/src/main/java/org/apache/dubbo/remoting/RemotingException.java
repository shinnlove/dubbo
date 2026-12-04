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

import java.net.InetSocketAddress;

/**
 * 远程通信中传递的异常类型。
 *
 * RemotingException. (API, Prototype, ThreadSafe)
 *
 * @export
 * @see org.apache.dubbo.remoting.exchange.support.DefaultFuture#get()
 * @see org.apache.dubbo.remoting.Channel#send(Object, boolean)
 * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object)
 * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object, int)
 * @see org.apache.dubbo.remoting.Transporter#bind(org.apache.dubbo.common.URL, ChannelHandler)
 * @see org.apache.dubbo.remoting.Transporter#connect(org.apache.dubbo.common.URL, ChannelHandler)
 */
public class RemotingException extends Exception {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -3160452149606778709L;

    /** 本地地址。保存 {@link #getLocalAddress} 返回的值。 */
    private InetSocketAddress localAddress;

    /** 对端地址。保存 {@link #getRemoteAddress} 返回的值。 */
    private InetSocketAddress remoteAddress;

    /**
     * 将初始化委托给另一构造重载。
     *
     * @param channel 通道
     * @param msg 消息
     */
    public RemotingException(Channel channel, String msg) {
        this(
                channel == null ? null : channel.getLocalAddress(),
                channel == null ? null : channel.getRemoteAddress(),
                msg);
    }

    /**
     * 构造时保存本地地址、对端地址。
     *
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @param message 消息
     */
    public RemotingException(InetSocketAddress localAddress, InetSocketAddress remoteAddress, String message) {
        super(message);

        this.localAddress = localAddress;
        this.remoteAddress = remoteAddress;
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @param channel 通道
     * @param cause 异常原因
     */
    public RemotingException(Channel channel, Throwable cause) {
        this(
                channel == null ? null : channel.getLocalAddress(),
                channel == null ? null : channel.getRemoteAddress(),
                cause);
    }

    /**
     * 构造时保存本地地址、对端地址。
     *
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @param cause 异常原因
     */
    public RemotingException(InetSocketAddress localAddress, InetSocketAddress remoteAddress, Throwable cause) {
        super(cause);

        this.localAddress = localAddress;
        this.remoteAddress = remoteAddress;
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @param channel 通道
     * @param message 消息
     * @param cause 异常原因
     */
    public RemotingException(Channel channel, String message, Throwable cause) {
        this(
                channel == null ? null : channel.getLocalAddress(),
                channel == null ? null : channel.getRemoteAddress(),
                message,
                cause);
    }

    /**
     * 构造时保存本地地址、对端地址。
     *
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @param message 消息
     * @param cause 异常原因
     */
    public RemotingException(
            InetSocketAddress localAddress, InetSocketAddress remoteAddress, String message, Throwable cause) {
        super(message, cause);

        this.localAddress = localAddress;
        this.remoteAddress = remoteAddress;
    }

    /**
     * 读取本地地址。
     *
     * @return 本地地址
     */
    public InetSocketAddress getLocalAddress() {
        return localAddress;
    }

    /**
     * 读取对端地址。
     *
     * @return 对端地址
     */
    public InetSocketAddress getRemoteAddress() {
        return remoteAddress;
    }
}
