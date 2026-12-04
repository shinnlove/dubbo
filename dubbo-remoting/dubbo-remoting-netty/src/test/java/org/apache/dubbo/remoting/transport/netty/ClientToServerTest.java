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
package org.apache.dubbo.remoting.transport.netty;

import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;
import org.apache.dubbo.remoting.exchange.ExchangeServer;
import org.apache.dubbo.remoting.exchange.support.Replier;

import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@code ClientToServer} 的测试。可从 {@code testFuture} 查看测试输入和断言。
 *
 * ClientToServer
 */
public abstract class ClientToServerTest {

    protected static final String LOCALHOST = "127.0.0.1";

    /** 由 {@link #setUp} 更新的状态。 */
    protected ExchangeServer server;

    /** 由 {@link #setUp} 更新的状态。 */
    protected ExchangeChannel client;

    /** 测试中创建并持有的 {@code WorldHandler} 实例。 */
    protected WorldHandler handler = new WorldHandler();

    /**
     * 测试服务的 {@code newServer} 契约。调用方接收 {@code ExchangeServer} 类型的结果。
     *
     * @param port 端口
     */
    protected abstract ExchangeServer newServer(int port, Replier<?> receiver) throws RemotingException;

    /**
     * 测试服务的 {@code newClient} 契约。调用方接收 {@code ExchangeChannel} 类型的结果。
     *
     * @param port 端口
     */
    protected abstract ExchangeChannel newClient(int port) throws RemotingException;

    /**
     * 执行用例前调用 {@code NetUtils.getAvailablePort}，准备测试环境。
     */
    @BeforeEach
    protected void setUp() throws Exception {
        int port = NetUtils.getAvailablePort();
        server = newServer(port, handler);
        client = newClient(port);
    }

    /**
     * 执行用例前调用 {@code server.close}，准备测试环境。
     */
    @BeforeEach
    protected void tearDown() {
        try {
            if (server != null) server.close();
        } finally {
            if (client != null) client.close();
        }
    }

    /**
     * 核对 {@code result.getName()} 的结果，预期为 {@code "hello,world"}。
     */
    @Test
    void testFuture() throws Exception {
        CompletableFuture<Object> future = client.request(new World("world"));
        Hello result = (Hello) future.get();
        Assertions.assertEquals("hello,world", result.getName());
    }

    //    @Test
    //    public void testCallback() throws Exception {
    //        final Object waitter = new Object();
    //        client.invoke(new World("world"), new InvokeCallback<Hello>() {
    //            public void callback(Hello result) {
    //                Assertions.assertEquals("hello,world", result.getName());
    //                synchronized (waitter) {
    //                    waitter.notifyAll();
    //                }
    //            }
    //            public void onException(Throwable exception) {
    //            }
    //        });
    //        synchronized (waitter) {
    //            waitter.wait();
    //        }
    //    }

}
