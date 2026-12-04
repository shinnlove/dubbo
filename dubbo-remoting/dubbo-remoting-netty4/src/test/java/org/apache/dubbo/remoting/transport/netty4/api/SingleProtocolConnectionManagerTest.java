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
package org.apache.dubbo.remoting.transport.netty4.api;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.context.ConfigManager;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.api.connection.AbstractConnectionClient;
import org.apache.dubbo.remoting.api.connection.ConnectionManager;
import org.apache.dubbo.remoting.api.connection.SingleProtocolConnectionManager;
import org.apache.dubbo.remoting.api.pu.DefaultPuHandler;
import org.apache.dubbo.remoting.transport.netty4.NettyConnectionClient;
import org.apache.dubbo.remoting.transport.netty4.NettyPortUnificationServer;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.EXECUTOR_MANAGEMENT_MODE_DEFAULT;

/**
 * {@link org.apache.dubbo.remoting.api.connection.SingleProtocolConnectionManager} 的测试。
 * 可从 {@code testConnect} 查看测试输入和断言。
 */
public class SingleProtocolConnectionManagerTest {

    /** 由 {@link #init} 更新的状态。 */
    private static URL url;

    /** 由 {@link #init} 更新的状态。 */
    private static NettyPortUnificationServer server;

    /** 测试使用的连接管理器。 */
    private static ConnectionManager connectionManager;

    /**
     * 执行用例前调用 {@code NetUtils.getAvailablePort}，准备测试环境。
     */
    @BeforeAll
    public static void init() throws Throwable {
        int port = NetUtils.getAvailablePort();
        url = URL.valueOf("empty://127.0.0.1:" + port + "?foo=bar");
        ApplicationModel applicationModel = ApplicationModel.defaultModel();
        ApplicationConfig applicationConfig = new ApplicationConfig("provider-app");
        applicationConfig.setExecutorManagementMode(EXECUTOR_MANAGEMENT_MODE_DEFAULT);
        applicationModel.getApplicationConfigManager().setApplication(applicationConfig);
        ConfigManager configManager = new ConfigManager(applicationModel);
        configManager.setApplication(applicationConfig);
        configManager.getApplication();
        applicationModel.setConfigManager(configManager);
        url = url.setScopeModel(applicationModel);
        ModuleModel moduleModel = applicationModel.getDefaultModule();
        url = url.putAttribute(CommonConstants.SCOPE_MODEL, moduleModel);
        server = new NettyPortUnificationServer(url, new DefaultPuHandler());
        server.bind();
        connectionManager = url.getOrDefaultFrameworkModel()
                .getExtensionLoader(ConnectionManager.class)
                .getExtension(SingleProtocolConnectionManager.NAME);
    }

    /**
     * 用例结束后调用 {@code server.close}，完成测试清理。
     */
    @AfterAll
    public static void close() {
        try {
            server.close();
        } catch (Throwable e) {
            // ignored
        }
    }

    /**
     * 验证 {@code protocolMap.get(url.getAddress())} 为空。
     */
    @Test
    public void testConnect() throws Exception {
        final NettyConnectionClient connectionClient =
                (NettyConnectionClient) connectionManager.connect(url, new DefaultPuHandler());
        Assertions.assertNotNull(connectionClient);
        Field protocolsField = connectionManager.getClass().getDeclaredField("connections");
        protocolsField.setAccessible(true);
        Map protocolMap = (Map) protocolsField.get(connectionManager);
        Assertions.assertNotNull(protocolMap.get(url.getAddress()));
        connectionClient.close();

        // Test whether closePromise's listener removes entry
        connectionClient.getClosePromise().await();
        while (protocolMap.containsKey(url.getAddress())) {}
        Assertions.assertNull(protocolMap.get(url.getAddress()));
    }

    /**
     * 本用例执行 {@code connectionManager.connect}。
     */
    @Test
    public void testForEachConnection() throws RemotingException {
        AbstractConnectionClient connectionClient = connectionManager.connect(url, new DefaultPuHandler());

        {
            Consumer<AbstractConnectionClient> consumer1 = connection ->
                    Assertions.assertEquals("empty", connection.getUrl().getProtocol());

            connectionManager.forEachConnection(consumer1);
        }

        {
            Consumer<AbstractConnectionClient> consumer2 = connection ->
                    Assertions.assertNotEquals("not-empty", connection.getUrl().getProtocol());

            connectionManager.forEachConnection(consumer2);
        }
        connectionClient.close();
    }

    /**
     * 本用例执行 {@code connectionManager.connect}。同时涉及 {@code url.toFullString}。
     */
    @Test
    public void sameAddressReusesOnlyTheSameConnectionIdentity() throws Exception {
        URL firstUrl = URL.valueOf(url.toFullString()).setScopeModel(url.getScopeModel());
        firstUrl = firstUrl.putAttribute("connection.identity", "policy-first");
        URL otherUrl = URL.valueOf(url.toFullString()).setScopeModel(url.getScopeModel());
        otherUrl = otherUrl.putAttribute("connection.identity", "policy-other");
        NettyConnectionClient first =
                (NettyConnectionClient) connectionManager.connect(firstUrl, new DefaultPuHandler());
        AbstractConnectionClient reused = connectionManager.connect(firstUrl, new DefaultPuHandler());
        AbstractConnectionClient other = connectionManager.connect(otherUrl, new DefaultPuHandler());
        boolean releasedFirst = false;
        try {
            Assertions.assertSame(first, reused);
            Assertions.assertNotSame(first, other);
            first.close();
            reused.close();
            releasedFirst = true;
            Assertions.assertTrue(first.getClosePromise().await(5, TimeUnit.SECONDS));
            AbstractConnectionClient retainedOther = connectionManager.connect(otherUrl, new DefaultPuHandler());
            try {
                Assertions.assertSame(other, retainedOther);
            } finally {
                retainedOther.close();
            }
        } finally {
            if (!releasedFirst) {
                first.close();
                reused.close();
            }
            other.close();
        }
    }
}
