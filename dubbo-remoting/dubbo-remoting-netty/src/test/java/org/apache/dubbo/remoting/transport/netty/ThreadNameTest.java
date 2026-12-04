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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.apache.dubbo.common.constants.CommonConstants.EXECUTOR_MANAGEMENT_MODE_DEFAULT;

/**
 * {@code ThreadName} 的测试。可从 {@code testThreadName} 查看测试输入和断言。
 */
class ThreadNameTest {
    /** 记录 ThreadNameTest 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(ThreadNameTest.class);

    /** 由 {@link #before} 更新的状态。 */
    private NettyServer server;

    /** 由 {@link #before} 更新的状态。 */
    private NettyClient client;

    /** 由 {@link #before} 更新的状态。 */
    private URL serverURL;

    /** 由 {@link #before} 更新的状态。 */
    private URL clientURL;

    /** 由 {@link #before} 更新的状态。 */
    private ThreadNameVerifyHandler serverHandler;

    /** 由 {@link #before} 更新的状态。 */
    private ThreadNameVerifyHandler clientHandler;

    private static String serverRegex = "DubboServerHandler\\-localhost:(\\d+)\\-thread\\-(\\d+)";
    private static String clientRegex = "DubboClientHandler\\-thread\\-(\\d+)";

    /** 测试中创建并持有的 {@code CountDownLatch} 实例。 */
    private final CountDownLatch serverLatch = new CountDownLatch(1);

    /** 测试中创建并持有的 {@code CountDownLatch} 实例。 */
    private final CountDownLatch clientLatch = new CountDownLatch(1);

    /**
     * 执行用例前调用 {@code NetUtils.getAvailablePort}，准备测试环境。
     */
    @BeforeEach
    public void before() throws Exception {
        int port = NetUtils.getAvailablePort(20880 + new Random().nextInt(10000));
        serverURL = URL.valueOf("telnet://localhost?side=provider&codec=telnet").setPort(port);
        ApplicationModel applicationModel = ApplicationModel.defaultModel();
        ApplicationConfig applicationConfig = new ApplicationConfig("provider-app");
        applicationConfig.setExecutorManagementMode(EXECUTOR_MANAGEMENT_MODE_DEFAULT);
        applicationModel.getApplicationConfigManager().setApplication(applicationConfig);
        serverURL = serverURL.setScopeModel(applicationModel);
        clientURL = URL.valueOf("telnet://localhost?side=consumer&codec=telnet").setPort(port);
        clientURL = clientURL.setScopeModel(applicationModel);
        serverHandler = new ThreadNameVerifyHandler(serverRegex, false, serverLatch);
        clientHandler = new ThreadNameVerifyHandler(clientRegex, true, clientLatch);
        server = new NettyServer(serverURL, serverHandler);
        client = new NettyClient(clientURL, clientHandler);
    }

    /**
     * 用例结束后调用 {@code client.close}，完成测试清理。
     */
    @AfterEach
    public void after() throws Exception {
        if (client != null) {
            client.close();
            client = null;
        }

        if (server != null) {
            server.close();
            server = null;
        }
    }

    /**
     * 本用例执行 {@code client.send}。
     */
    @Test
    void testThreadName() throws Exception {
        client.send("hello");
        serverLatch.await(30, TimeUnit.SECONDS);
        clientLatch.await(30, TimeUnit.SECONDS);
        if (!serverHandler.isSuccess() || !clientHandler.isSuccess()) {
            Assertions.fail();
        }
    }

    /**
     * 测试使用的 {@code ThreadNameVerifyHandler}，以 {@link org.apache.dubbo.remoting.ChannelHandler} 作为协作契约。
     */
    class ThreadNameVerifyHandler implements ChannelHandler {

        /** 测试使用的消息。 */
        private String message;

        /** 保存 {@link #isSuccess} 返回的值。 */
        private boolean success;

        /** 测试使用的客户端。 */
        private boolean client;

        private CountDownLatch latch;

        /**
         * 构造时保存消息、客户端、{@code latch}。
         *
         * @param msg 消息
         * @param client 客户端
         */
        ThreadNameVerifyHandler(String msg, boolean client, CountDownLatch latch) {
            message = msg;
            this.client = client;
            this.latch = latch;
        }

        /**
         * 读取成功。
         *
         * @return 条件是否成立
         */
        public boolean isSuccess() {
            return success;
        }

        /**
         * 检查线程名。相关处理委托给 {@code Thread.currentThread}。
         */
        private void checkThreadName() {
            if (!success) {
                success = Thread.currentThread().getName().matches(message);
            }
            if (success) {
                latch.countDown();
            }
        }

        /**
         * 相关处理委托给 {@code Thread.currentThread}。
         *
         * @param method 方法
         */
        private void output(String method) {
            logger.info("{} {}", Thread.currentThread().getName(), client ? "client " + method : "server " + method);
        }

        /**
         * 内部调用 {@link #output}。
         *
         * @param channel 通道
         */
        @Override
        public void connected(Channel channel) throws RemotingException {
            output("connected");
            checkThreadName();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code output("disconnected")}。
         *
         * @param channel 通道
         */
        @Override
        public void disconnected(Channel channel) throws RemotingException {
            // client: DubboClientHandler thread, server: DubboServerHandler or DubboSharedHandler thread.
            output("disconnected");
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code output("sent")}。
         *
         * @param channel 通道
         * @param message 消息
         */
        @Override
        public void sent(Channel channel, Object message) throws RemotingException {
            // main thread.
            output("sent");
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code output("received")}。
         *
         * @param channel 通道
         * @param message 消息
         */
        @Override
        public void received(Channel channel, Object message) throws RemotingException {
            // server: DubboServerHandler or DubboSharedHandler thread.
            output("received");
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code output("caught")}。
         *
         * @param channel 通道
         * @param exception 异常
         */
        @Override
        public void caught(Channel channel, Throwable exception) throws RemotingException {
            // client: DubboClientHandler thread, server: ?
            output("caught");
        }
    }
}
