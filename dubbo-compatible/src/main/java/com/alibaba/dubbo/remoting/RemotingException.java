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
package com.alibaba.dubbo.remoting;

import org.apache.dubbo.remoting.Channel;

import java.net.InetSocketAddress;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.remoting.RemotingException}。
 */
@Deprecated
public class RemotingException extends org.apache.dubbo.remoting.RemotingException {

    /**
     * 将 {@code channel, msg} 传给父类构造器。
     *
     * @param channel 通道
     * @param msg 消息
     */
    public RemotingException(Channel channel, String msg) {
        super(channel, msg);
    }

    /**
     * 将 {@code localAddress, remoteAddress, message} 传给父类构造器。
     *
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @param message 消息
     */
    public RemotingException(InetSocketAddress localAddress, InetSocketAddress remoteAddress, String message) {
        super(localAddress, remoteAddress, message);
    }

    /**
     * 将 {@code channel, cause} 传给父类构造器。
     *
     * @param channel 通道
     * @param cause 异常原因
     */
    public RemotingException(Channel channel, Throwable cause) {
        super(channel, cause);
    }

    /**
     * 将 {@code localAddress, remoteAddress, cause} 传给父类构造器。
     *
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @param cause 异常原因
     */
    public RemotingException(InetSocketAddress localAddress, InetSocketAddress remoteAddress, Throwable cause) {
        super(localAddress, remoteAddress, cause);
    }

    /**
     * 将 {@code channel, message, cause} 传给父类构造器。
     *
     * @param channel 通道
     * @param message 消息
     * @param cause 异常原因
     */
    public RemotingException(Channel channel, String message, Throwable cause) {
        super(channel, message, cause);
    }

    /**
     * 将 {@code localAddress, remoteAddress, message, cause} 传给父类构造器。
     *
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @param message 消息
     * @param cause 异常原因
     */
    public RemotingException(
            InetSocketAddress localAddress, InetSocketAddress remoteAddress, String message, Throwable cause) {
        super(localAddress, remoteAddress, message, cause);
    }

    /**
     * 将 {@code null, e.getMessage()} 传给父类构造器。
     */
    public RemotingException(Exception e) {
        super(null, e.getMessage());
    }
}
