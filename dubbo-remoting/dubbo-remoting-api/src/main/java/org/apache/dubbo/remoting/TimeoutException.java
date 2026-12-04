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
 * 远程通信中传递的异常类型。承接 {@link org.apache.dubbo.remoting.RemotingException} 的约定。
 *
 * TimeoutException. (API, Prototype, ThreadSafe)
 *
 * @export
 * @see org.apache.dubbo.remoting.exchange.support.DefaultFuture#get()
 */
public class TimeoutException extends RemotingException {

    public static final int CLIENT_SIDE = 0;
    public static final int SERVER_SIDE = 1;

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 3122966731958222692L;

    /** 保存 {@link #getPhase} 返回的值。 */
    private final int phase;

    /**
     * 使用{@code serverSide}、通道、消息 创建 {@code TimeoutException}。
     *
     * @param channel 通道
     * @param message 消息
     */
    public TimeoutException(boolean serverSide, Channel channel, String message) {
        super(channel, message);
        this.phase = serverSide ? SERVER_SIDE : CLIENT_SIDE;
    }

    /**
     * 使用{@code serverSide}、本地地址、对端地址 创建 {@code TimeoutException}。
     *
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @param message 消息
     */
    public TimeoutException(
            boolean serverSide, InetSocketAddress localAddress, InetSocketAddress remoteAddress, String message) {
        super(localAddress, remoteAddress, message);
        this.phase = serverSide ? SERVER_SIDE : CLIENT_SIDE;
    }

    /**
     * 返回字段 {@code phase}。
     */
    public int getPhase() {
        return phase;
    }

    /**
     * 检查当前状态。判定条件为 {@code phase == 1}。
     *
     * @return 条件是否成立
     */
    public boolean isServerSide() {
        return phase == 1;
    }

    /**
     * 检查当前状态。判定条件为 {@code phase == 0}。
     *
     * @return 条件是否成立
     */
    public boolean isClientSide() {
        return phase == 0;
    }
}
