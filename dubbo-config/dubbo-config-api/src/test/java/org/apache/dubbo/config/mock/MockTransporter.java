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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Client;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.RemotingServer;
import org.apache.dubbo.remoting.Transporter;

import org.mockito.Mockito;

/**
 * 测试使用的 {@code MockTransporter}，以 {@link org.apache.dubbo.remoting.Transporter} 作为协作契约。
 */
public class MockTransporter implements Transporter {
    /** 测试替身，用于控制 {@code RemotingServer} 的返回行为或验证调用。 */
    private RemotingServer server = Mockito.mock(RemotingServer.class);

    /** 测试替身，用于控制 {@code Client} 的返回行为或验证调用。 */
    private Client client = Mockito.mock(Client.class);

    /**
     * 读取服务端。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    @Override
    public RemotingServer bind(URL url, ChannelHandler handler) throws RemotingException {
        return server;
    }

    /**
     * 读取客户端。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    @Override
    public Client connect(URL url, ChannelHandler handler) throws RemotingException {
        return client;
    }
}
