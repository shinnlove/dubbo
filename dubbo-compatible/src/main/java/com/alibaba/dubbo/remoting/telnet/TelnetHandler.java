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
package com.alibaba.dubbo.remoting.telnet;

import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.RemotingException;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.remoting.telnet.TelnetHandler}。
 */
@Deprecated
public interface TelnetHandler extends org.apache.dubbo.remoting.telnet.TelnetHandler {

    /**
     * 实现 {@code telnet} 时以通道、消息为输入，返回 {@code String} 类型的结果。
     *
     * @param channel 通道
     * @param message 消息
     */
    String telnet(com.alibaba.dubbo.remoting.Channel channel, String message)
            throws com.alibaba.dubbo.remoting.RemotingException;

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.telnet.TelnetHandler#telnet
     */
    @Override
    default String telnet(Channel channel, String message) throws RemotingException {
        return null;
    }
}
