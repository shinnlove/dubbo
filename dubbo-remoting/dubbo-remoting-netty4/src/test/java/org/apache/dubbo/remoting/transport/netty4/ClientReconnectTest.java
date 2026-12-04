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
package org.apache.dubbo.remoting.transport.netty4;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.DubboAppender;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.context.ConfigManager;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.Client;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.RemotingServer;
import org.apache.dubbo.remoting.exchange.Exchangers;
import org.apache.dubbo.remoting.exchange.support.ExchangeHandlerAdapter;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleModel;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.apache.dubbo.common.constants.CommonConstants.EXECUTOR_MANAGEMENT_MODE_DEFAULT;
import static org.apache.dubbo.remoting.Constants.LEAST_RECONNECT_DURATION_KEY;

/**
 * {@code ClientReconnect} 的测试。可从 {@code testReconnect} 查看测试输入和断言。
 *
 * Client reconnect test
 */
class ClientReconnectTest {
    /** 记录 ClientReconnectTest 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(ClientReconnectTest.class);

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.info(String.valueOf(3 % 1))}。
     *
     * @param args 实参数组
     */
    public static void main(String[] args) {
        logger.info(String.valueOf(3 % 1));
    }

    /**
     * 执行用例前调用 {@code DubboAppender.clear}，准备测试环境。
     */
    @BeforeEach
    public void clear() {
        DubboAppender.clear();
    }

    /**
     * 本用例执行 {@code server.close}。同时涉及 {@code NetUtils.getAvailablePort}。
     */
    @Test
    void testReconnect() throws RemotingException, InterruptedException {
        {
            int port = NetUtils.getAvailablePort();
            Client client = startClient(port, 200);
            Assertions.assertFalse(client.isConnected());
            RemotingServer server = startServer(port);
            for (int i = 0; i < 100 && !client.isConnected(); i++) {
                Thread.sleep(20);
            }
            Assertions.assertTrue(client.isConnected());
            client.close(2000);
            server.close(2000);
        }
        {
            int port = NetUtils.getAvailablePort();
            Client client = startClient(port, 20000);
            Assertions.assertFalse(client.isConnected());
            RemotingServer server = startServer(port);
            for (int i = 0; i < 5; i++) {
                Thread.sleep(200);
            }
            Assertions.assertFalse(client.isConnected());
            client.close(2000);
            server.close(2000);
        }
    }

    /**
     * 启动客户端。相关处理委托给 {@code applicationConfig.setExecutorManagementMode}。
     *
     * @param port 端口
     * @param heartbeat 心跳间隔
     */
    public Client startClient(int port, int heartbeat) throws RemotingException {
        URL url = URL.valueOf("exchange://127.0.0.1:" + port + "/client.reconnect.test?client=netty4&check=false&"
                + Constants.HEARTBEAT_KEY + "=" + heartbeat + "&" + LEAST_RECONNECT_DURATION_KEY + "=0");
        FrameworkModel frameworkModel = new FrameworkModel();
        ApplicationModel applicationModel = frameworkModel.newApplication();
        ApplicationConfig applicationConfig = new ApplicationConfig("provider-app");
        applicationConfig.setExecutorManagementMode(EXECUTOR_MANAGEMENT_MODE_DEFAULT);
        ConfigManager configManager = new ConfigManager(applicationModel);
        configManager.setApplication(applicationConfig);
        configManager.getApplication();
        applicationModel.setConfigManager(configManager);
        url = url.putAttribute(CommonConstants.SCOPE_MODEL, applicationModel);
        return Exchangers.connect(url);
    }

    /**
     * 启动服务端。相关处理委托给 {@code applicationConfig.setExecutorManagementMode}。
     *
     * @param port 端口
     */
    public RemotingServer startServer(int port) throws RemotingException {
        URL url = URL.valueOf("exchange://127.0.0.1:" + port + "/client.reconnect.test?server=netty4");
        FrameworkModel frameworkModel = new FrameworkModel();
        ApplicationModel applicationModel = frameworkModel.newApplication();
        ApplicationConfig applicationConfig = new ApplicationConfig("provider-app");
        applicationConfig.setExecutorManagementMode(EXECUTOR_MANAGEMENT_MODE_DEFAULT);
        ConfigManager configManager = new ConfigManager(applicationModel);
        configManager.setApplication(applicationConfig);
        configManager.getApplication();
        applicationModel.setConfigManager(configManager);
        ModuleModel moduleModel = applicationModel.getDefaultModule();
        url = url.putAttribute(CommonConstants.SCOPE_MODEL, moduleModel);
        return Exchangers.bind(url, new HandlerAdapter());
    }

    /**
     * 测试使用的 {@code HandlerAdapter}，以 {@link org.apache.dubbo.remoting.exchange.support.ExchangeHandlerAdapter} 作为协作契约。
     */
    static class HandlerAdapter extends ExchangeHandlerAdapter {
        /**
         * 将 {@code FrameworkModel.defaultModel()} 传给父类构造器。
         */
        public HandlerAdapter() {
            super(FrameworkModel.defaultModel());
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param channel 通道
         */
        @Override
        public void connected(Channel channel) throws RemotingException {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param channel 通道
         */
        @Override
        public void disconnected(Channel channel) throws RemotingException {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param channel 通道
         * @param exception 异常
         */
        @Override
        public void caught(Channel channel, Throwable exception) throws RemotingException {}
    }
}
