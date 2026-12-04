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
package org.apache.dubbo.remoting.zookeeper.curator5;

import org.apache.dubbo.common.URL;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.listen.StandardListenerManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.apache.dubbo.common.constants.CommonConstants.CHECK_KEY;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.IsNot.not;
import static org.hamcrest.core.IsNull.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

/**
 * {@code Curator5ZookeeperClientManager} 的测试。
 * 可从 {@code testZookeeperClient} 查看测试输入和断言。
 */
class Curator5ZookeeperClientManagerTest {
    /** 由 {@link #setUp} 更新的状态。 */
    private ZookeeperClient zookeeperClient;

    /** 由 {@link #beforeAll} 更新的状态。 */
    private static URL zookeeperUrl;

    /** 由 {@link #beforeAll} 更新的状态。 */
    private static MockedStatic<CuratorFrameworkFactory> curatorFrameworkFactoryMockedStatic;

    /** 由 {@link #beforeAll} 更新的状态。 */
    private static CuratorFramework mockCuratorFramework;

    /**
     * 执行用例前调用 {@code URL.valueOf}，准备测试环境。
     */
    @BeforeAll
    public static void beforeAll() {
        String zookeeperConnectionAddress1 = "zookeeper://127.0.0.1:2181";
        zookeeperUrl = URL.valueOf(zookeeperConnectionAddress1 + "/service");

        CuratorFrameworkFactory.Builder realBuilder = CuratorFrameworkFactory.builder();
        CuratorFrameworkFactory.Builder spyBuilder = spy(realBuilder);

        curatorFrameworkFactoryMockedStatic = mockStatic(CuratorFrameworkFactory.class);
        curatorFrameworkFactoryMockedStatic
                .when(CuratorFrameworkFactory::builder)
                .thenReturn(spyBuilder);
        mockCuratorFramework = mock(CuratorFramework.class);
        doReturn(mockCuratorFramework).when(spyBuilder).build();
    }

    /**
     * 执行用例前调用 {@code when}，准备测试环境。
     */
    @BeforeEach
    public void setUp() throws InterruptedException {
        when(mockCuratorFramework.blockUntilConnected(anyInt(), any())).thenReturn(true);
        when(mockCuratorFramework.getConnectionStateListenable()).thenReturn(StandardListenerManager.standard());
        zookeeperClient = new ZookeeperClientManager().connect(zookeeperUrl);
    }

    /**
     * 本用例执行 {@code zookeeperClient.close}。
     */
    @Test
    void testZookeeperClient() {
        assertThat(zookeeperClient, not(nullValue()));
        zookeeperClient.close();
    }

    /**
     * 本用例执行 {@code mockCuratorFramework.blockUntilConnected}。
     */
    @Test
    void testRegistryCheckConnectDefault() throws InterruptedException {
        when(mockCuratorFramework.blockUntilConnected(anyInt(), any())).thenReturn(false);

        ZookeeperClientManager zookeeperClientManager = new ZookeeperClientManager();
        Assertions.assertThrowsExactly(IllegalStateException.class, () -> {
            zookeeperClientManager.connect(zookeeperUrl);
        });
    }

    /**
     * 本例涉及 {@code zookeeperUrl.addParameter}，并用 {@code Assertions.assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void testRegistryNotCheckConnect() throws InterruptedException {
        when(mockCuratorFramework.blockUntilConnected(anyInt(), any())).thenReturn(false);

        URL url = zookeeperUrl.addParameter(CHECK_KEY, false);
        ZookeeperClientManager zookeeperClientManager = new ZookeeperClientManager();
        Assertions.assertDoesNotThrow(() -> {
            zookeeperClientManager.connect(url);
        });
    }

    /**
     * 用例结束后调用 {@code curatorFrameworkFactoryMockedStatic.close}，完成测试清理。
     */
    @AfterAll
    public static void afterAll() {
        curatorFrameworkFactoryMockedStatic.close();
    }
}
