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
package org.apache.dubbo.rpc;

import org.apache.dubbo.remoting.ChannelEvent;
import org.apache.dubbo.remoting.RemotingServer;
import org.apache.dubbo.remoting.event.ReadOnlyEvent;
import org.apache.dubbo.remoting.event.WriteableEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link org.apache.dubbo.rpc.AbstractGracefulShutdown} 的测试。
 * 可从 {@code testFireChannelEventSingleServer} 查看测试输入和断言。
 *
 * Unit tests for {@link AbstractGracefulShutdown}.
 */
class AbstractGracefulShutdownTest {

    /** 由 {@link #setUp} 更新的状态。 */
    private ProtocolServer mockServer1;

    /** 由 {@link #setUp} 更新的状态。 */
    private ProtocolServer mockServer2;

    /** 由 {@link #setUp} 更新的状态。 */
    private RemotingServer mockRemotingServer1;

    /** 由 {@link #setUp} 更新的状态。 */
    private RemotingServer mockRemotingServer2;

    /** 由 {@link #setUp} 更新的状态。 */
    private List<ChannelEvent> capturedEvents;

    /**
     * 执行用例前调用 {@code when}，准备测试环境。
     */
    @BeforeEach
    void setUp() {
        mockServer1 = Mockito.mock(ProtocolServer.class);
        mockServer2 = Mockito.mock(ProtocolServer.class);
        mockRemotingServer1 = Mockito.mock(RemotingServer.class);
        mockRemotingServer2 = Mockito.mock(RemotingServer.class);

        when(mockServer1.getRemotingServer()).thenReturn(mockRemotingServer1);
        when(mockServer2.getRemotingServer()).thenReturn(mockRemotingServer2);

        capturedEvents = new ArrayList<>();
    }

    /**
     * 本用例执行 {@code shutdown.readonly}。
     *
     * Test fireChannelEvent fires event to single server.
     */
    @Test
    void testFireChannelEventSingleServer() {
        TestGracefulShutdown shutdown = new TestGracefulShutdown(Collections.singletonList(mockServer1));

        shutdown.readonly();

        verify(mockRemotingServer1, times(1)).fireChannelEvent(ReadOnlyEvent.INSTANCE);
    }

    /**
     * 本用例执行 {@code shutdown.readonly}。
     *
     * Test fireChannelEvent fires event to multiple servers.
     */
    @Test
    void testFireChannelEventMultipleServers() {
        TestGracefulShutdown shutdown = new TestGracefulShutdown(Arrays.asList(mockServer1, mockServer2));

        shutdown.readonly();

        verify(mockRemotingServer1, times(1)).fireChannelEvent(ReadOnlyEvent.INSTANCE);
        verify(mockRemotingServer2, times(1)).fireChannelEvent(ReadOnlyEvent.INSTANCE);
    }

    /**
     * 验证{@code capturedEvent} 与 {@code ReadOnlyEvent.INSTANCE} 引用同一对象。
     *
     * Test readonly sends ReadOnlyEvent.
     */
    @Test
    void testReadonlySendsReadOnlyEvent() {
        TestGracefulShutdown shutdown = new TestGracefulShutdown(Collections.singletonList(mockServer1));

        shutdown.readonly();

        ArgumentCaptor<ChannelEvent> captor = ArgumentCaptor.forClass(ChannelEvent.class);
        verify(mockRemotingServer1).fireChannelEvent(captor.capture());

        ChannelEvent capturedEvent = captor.getValue();
        assertTrue(capturedEvent instanceof ReadOnlyEvent);
        assertSame(ReadOnlyEvent.INSTANCE, capturedEvent);
    }

    /**
     * 验证{@code capturedEvent} 与 {@code WriteableEvent.INSTANCE} 引用同一对象。
     *
     * Test writeable sends WriteableEvent.
     */
    @Test
    void testWriteableSendsWriteableEvent() {
        TestGracefulShutdown shutdown = new TestGracefulShutdown(Collections.singletonList(mockServer1));

        shutdown.writeable();

        ArgumentCaptor<ChannelEvent> captor = ArgumentCaptor.forClass(ChannelEvent.class);
        verify(mockRemotingServer1).fireChannelEvent(captor.capture());

        ChannelEvent capturedEvent = captor.getValue();
        assertTrue(capturedEvent instanceof WriteableEvent);
        assertSame(WriteableEvent.INSTANCE, capturedEvent);
    }

    /**
     * 本用例执行 {@code shutdown.readonly}。
     *
     * Test that exceptions are caught and don't propagate.
     */
    @Test
    void testExceptionsAreCaught() {
        Mockito.doThrow(new RuntimeException("Test exception"))
                .when(mockRemotingServer1)
                .fireChannelEvent(Mockito.any(ChannelEvent.class));

        TestGracefulShutdown shutdown = new TestGracefulShutdown(Collections.singletonList(mockServer1));

        // Should not throw exception
        shutdown.readonly();
    }

    /**
     * 本用例执行 {@code shutdown.writeable}。同时涉及 {@code shutdown.readonly}。
     *
     * Test with empty server list.
     */
    @Test
    void testEmptyServerList() {
        TestGracefulShutdown shutdown = new TestGracefulShutdown(Collections.emptyList());

        // Should not throw exception
        shutdown.readonly();
        shutdown.writeable();
    }

    /**
     * 测试使用的 {@code TestGracefulShutdown}，以 {@link org.apache.dubbo.rpc.AbstractGracefulShutdown} 作为协作契约。
     *
     * Test implementation of AbstractGracefulShutdown for testing purposes.
     */
    private static class TestGracefulShutdown extends AbstractGracefulShutdown {
        /** 保存 {@link #getServers} 返回的值。 */
        private final Collection<ProtocolServer> servers;

        /**
         * 构造时保存{@code servers}。
         */
        TestGracefulShutdown(Collection<ProtocolServer> servers) {
            this.servers = servers;
        }

        /**
         * 返回字段 {@code servers}。
         */
        @Override
        protected Collection<ProtocolServer> getServers() {
            return servers;
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code fireChannelEvent(ReadOnlyEvent.INSTANCE)}。
         */
        @Override
        public void readonly() {
            fireChannelEvent(ReadOnlyEvent.INSTANCE);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code fireChannelEvent(WriteableEvent.INSTANCE)}。
         */
        @Override
        public void writeable() {
            fireChannelEvent(WriteableEvent.INSTANCE);
        }
    }
}
