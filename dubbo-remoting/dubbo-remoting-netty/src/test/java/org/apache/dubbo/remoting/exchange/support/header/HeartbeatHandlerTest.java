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
package org.apache.dubbo.remoting.exchange.support.header;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;
import org.apache.dubbo.remoting.exchange.ExchangeClient;
import org.apache.dubbo.remoting.exchange.ExchangeHandler;
import org.apache.dubbo.remoting.exchange.ExchangeServer;
import org.apache.dubbo.remoting.exchange.Exchangers;
import org.apache.dubbo.remoting.transport.dispatcher.FakeChannelHandlers;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.EXECUTOR_MANAGEMENT_MODE_DEFAULT;

/**
 * {@link org.apache.dubbo.remoting.exchange.support.header.HeartbeatHandler} 的测试。
 * 可从 {@code testServerHeartbeat} 查看测试输入和断言。
 */
class HeartbeatHandlerTest {

    /** 记录 HeartbeatHandlerTest 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(HeartbeatHandlerTest.class);

    /** 由 {@link #testServerHeartbeat} 更新的状态。 */
    private ExchangeServer server;

    /** 由 {@link #testServerHeartbeat} 更新的状态。 */
    private ExchangeClient client;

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

        FakeChannelHandlers.resetChannelHandlers();

        // wait for timer to finish
        Thread.sleep(2000);
    }

    /**
     * 验证 {@code handler.disconnectCount > 0} 为真。
     */
    @Test
    void testServerHeartbeat() throws Exception {
        FakeChannelHandlers.resetChannelHandlers();
        URL serverURL = URL.valueOf("telnet://localhost:" + NetUtils.getAvailablePort(56780))
                .addParameter(Constants.EXCHANGER_KEY, HeaderExchanger.NAME)
                .addParameter(Constants.TRANSPORTER_KEY, "netty3")
                .addParameter(Constants.HEARTBEAT_KEY, 1000);
        CountDownLatch connect = new CountDownLatch(1);
        CountDownLatch disconnect = new CountDownLatch(1);
        ApplicationModel applicationModel = ApplicationModel.defaultModel();
        ApplicationConfig applicationConfig = new ApplicationConfig("provider-app");
        applicationConfig.setExecutorManagementMode(EXECUTOR_MANAGEMENT_MODE_DEFAULT);
        applicationModel.getApplicationConfigManager().setApplication(applicationConfig);
        serverURL = serverURL.setScopeModel(applicationModel);
        TestHeartbeatHandler handler = new TestHeartbeatHandler(connect, disconnect);
        server = Exchangers.bind(serverURL, handler);

        FakeChannelHandlers.setTestingChannelHandlers();
        serverURL = serverURL.removeParameter(Constants.HEARTBEAT_KEY);

        // Let the client not reply to the heartbeat, and turn off automatic reconnect to simulate the client dropped.
        serverURL = serverURL.addParameter(Constants.HEARTBEAT_KEY, 600 * 1000);
        serverURL = serverURL.addParameter(Constants.RECONNECT_KEY, false);
        serverURL = serverURL.addParameter(Constants.CODEC_KEY, "telnet");

        client = Exchangers.connect(serverURL);
        disconnect.await();
        Assertions.assertTrue(handler.disconnectCount > 0);
    }

    /**
     * 核对 {@code handler.connectCount} 的结果，预期为 {@code 1}。
     */
    @Test
    void testHeartbeat() throws Exception {
        URL serverURL = URL.valueOf("telnet://localhost:" + NetUtils.getAvailablePort(56785))
                .addParameter(Constants.EXCHANGER_KEY, HeaderExchanger.NAME)
                .addParameter(Constants.TRANSPORTER_KEY, "netty3")
                .addParameter(Constants.HEARTBEAT_KEY, 1000)
                .addParameter(Constants.CODEC_KEY, "telnet");
        ApplicationModel applicationModel = ApplicationModel.defaultModel();
        ApplicationConfig applicationConfig = new ApplicationConfig("provider-app");
        applicationConfig.setExecutorManagementMode(EXECUTOR_MANAGEMENT_MODE_DEFAULT);
        applicationModel.getApplicationConfigManager().setApplication(applicationConfig);
        serverURL = serverURL.setScopeModel(applicationModel);
        CountDownLatch connect = new CountDownLatch(1);
        CountDownLatch disconnect = new CountDownLatch(1);
        TestHeartbeatHandler handler = new TestHeartbeatHandler(connect, disconnect);
        server = Exchangers.bind(serverURL, handler);

        client = Exchangers.connect(serverURL);
        connect.await();
        Assertions.assertEquals(0, handler.disconnectCount);
        Assertions.assertEquals(1, handler.connectCount);
    }

    /**
     * 验证 {@code handler.connectCount > 0} 为真。
     */
    @Test
    void testClientHeartbeat() throws Exception {
        FakeChannelHandlers.setTestingChannelHandlers();
        URL serverURL = URL.valueOf("telnet://localhost:" + NetUtils.getAvailablePort(56790))
                .addParameter(Constants.EXCHANGER_KEY, HeaderExchanger.NAME)
                .addParameter(Constants.TRANSPORTER_KEY, "netty3")
                .addParameter(Constants.CODEC_KEY, "telnet");
        ApplicationModel applicationModel = ApplicationModel.defaultModel();
        ApplicationConfig applicationConfig = new ApplicationConfig("provider-app");
        applicationConfig.setExecutorManagementMode(EXECUTOR_MANAGEMENT_MODE_DEFAULT);
        applicationModel.getApplicationConfigManager().setApplication(applicationConfig);
        serverURL = serverURL.setScopeModel(applicationModel);
        CountDownLatch connect = new CountDownLatch(1);
        CountDownLatch disconnect = new CountDownLatch(1);
        TestHeartbeatHandler handler = new TestHeartbeatHandler(connect, disconnect);
        server = Exchangers.bind(serverURL, handler);

        FakeChannelHandlers.resetChannelHandlers();
        serverURL = serverURL.addParameter(Constants.HEARTBEAT_KEY, 1000);
        client = Exchangers.connect(serverURL);
        connect.await();
        Assertions.assertTrue(handler.connectCount > 0);
    }

    /**
     * 测试使用的 {@code TestHeartbeatHandler}，以 {@link org.apache.dubbo.remoting.exchange.ExchangeHandler} 作为协作契约。
     */
    class TestHeartbeatHandler implements ExchangeHandler {

        public int disconnectCount = 0;
        public int connectCount = 0;
        private CountDownLatch connectCountDownLatch;
        private CountDownLatch disconnectCountDownLatch;

        /**
         * 构造时保存{@code connectCountDownLatch}、{@code disconnectCountDownLatch}。
         */
        public TestHeartbeatHandler(CountDownLatch connectCountDownLatch, CountDownLatch disconnectCountDownLatch) {
            this.connectCountDownLatch = connectCountDownLatch;
            this.disconnectCountDownLatch = disconnectCountDownLatch;
        }

        /**
         * 结果取自 {@code CompletableFuture.completedFuture(request)}。
         *
         * @param channel 通道
         * @param request 请求
         * @return 表示后续完成结果的 Future
         */
        public CompletableFuture<Object> reply(ExchangeChannel channel, Object request) throws RemotingException {
            return CompletableFuture.completedFuture(request);
        }

        /**
         * 相关处理委托给 {@code connectCountDownLatch.countDown}。
         *
         * @param channel 通道
         */
        @Override
        public void connected(Channel channel) throws RemotingException {
            ++connectCount;
            connectCountDownLatch.countDown();
        }

        /**
         * 相关处理委托给 {@code disconnectCountDownLatch.countDown}。
         *
         * @param channel 通道
         */
        @Override
        public void disconnected(Channel channel) throws RemotingException {
            ++disconnectCount;
            disconnectCountDownLatch.countDown();
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param channel 通道
         * @param message 消息
         */
        @Override
        public void sent(Channel channel, Object message) throws RemotingException {}

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code logger.error(this.getClass().getSimpleName() + message.toString())}。
         *
         * @param channel 通道
         * @param message 消息
         */
        @Override
        public void received(Channel channel, Object message) throws RemotingException {
            logger.error(this.getClass().getSimpleName() + message.toString());
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code exception.printStackTrace()}。
         *
         * @param channel 通道
         * @param exception 异常
         */
        @Override
        public void caught(Channel channel, Throwable exception) throws RemotingException {
            exception.printStackTrace();
        }

        /**
         * 返回路径中使用 {@code message} 作为结果。
         *
         * @param channel 通道
         * @param message 消息
         */
        public String telnet(Channel channel, String message) throws RemotingException {
            return message;
        }
    }
}
