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
package org.apache.dubbo.config.mock;

import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.telnet.TelnetHandler;

/**
 * 测试使用的 {@code MockTelnetHandler}，以 {@link org.apache.dubbo.remoting.telnet.TelnetHandler} 作为协作契约。
 */
public class MockTelnetHandler implements TelnetHandler {
    /**
     * 此实现固定返回 {@code null}。
     *
     * @param channel 通道
     * @param message 消息
     */
    @Override
    public String telnet(Channel channel, String message) throws RemotingException {
        return null;
    }
}
