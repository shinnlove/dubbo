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
package org.apache.dubbo.mcp.core;

import org.apache.dubbo.config.ServiceConfig;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link org.apache.dubbo.mcp.core.McpServiceExportListener} 的测试。
 * 可从 {@code testExported_WithNullRef} 查看测试输入和断言。
 */
class McpServiceExportListenerTest {

    /** 测试替身，用于控制 {@code ServiceConfig} 的返回行为或验证调用。 */
    @Mock
    private ServiceConfig serviceConfig;

    /** 由 {@link #setUp} 更新的状态。 */
    private McpServiceExportListener listener;

    /**
     * 执行用例前调用 {@code MockitoAnnotations.openMocks}，准备测试环境。
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        listener = new McpServiceExportListener();
    }

    /**
     * 本用例执行 {@code listener.exported}。同时涉及 {@code serviceConfig.getRef}。
     */
    @Test
    void testExported_WithNullRef() {
        when(serviceConfig.getRef()).thenReturn(null);

        listener.exported(serviceConfig);

        verify(serviceConfig).getRef();
        verify(serviceConfig, never()).getUniqueServiceName();
    }

    /**
     * 本用例执行 {@code listener.unexported}。同时涉及 {@code serviceConfig.getRef}。
     */
    @Test
    void testUnexported_WithNullRef() {
        when(serviceConfig.getRef()).thenReturn(null);

        listener.unexported(serviceConfig);

        verify(serviceConfig).getRef();
        verify(serviceConfig, never()).getUniqueServiceName();
    }

    /**
     * 本例涉及 {@code serviceConfig.getUniqueServiceName}，并用 {@code assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void testExported_WithValidRef() {
        Object serviceRef = new TestService();
        when(serviceConfig.getRef()).thenReturn(serviceRef);
        when(serviceConfig.getUniqueServiceName()).thenReturn("test.service");

        assertDoesNotThrow(() -> listener.exported(serviceConfig));

        verify(serviceConfig).getRef();
        verify(serviceConfig).getUniqueServiceName();
    }

    /**
     * 本例涉及 {@code serviceConfig.getUniqueServiceName}，并用 {@code assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void testUnexported_WithValidRef() {
        Object serviceRef = new TestService();
        when(serviceConfig.getRef()).thenReturn(serviceRef);
        when(serviceConfig.getUniqueServiceName()).thenReturn("test.service");

        assertDoesNotThrow(() -> listener.unexported(serviceConfig));

        verify(serviceConfig).getRef();
        verify(serviceConfig).getUniqueServiceName();
    }

    /**
     * 本例涉及 {@code serviceConfig.getUniqueServiceName}，并用 {@code assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void testExported_WithException() {
        when(serviceConfig.getRef()).thenReturn(new TestService());
        when(serviceConfig.getUniqueServiceName()).thenThrow(new RuntimeException("Test exception"));

        assertDoesNotThrow(() -> listener.exported(serviceConfig));

        verify(serviceConfig).getRef();
        verify(serviceConfig).getUniqueServiceName();
    }

    /**
     * 本例涉及 {@code serviceConfig.getUniqueServiceName}，并用 {@code assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void testUnexported_WithException() {
        when(serviceConfig.getRef()).thenReturn(new TestService());
        when(serviceConfig.getUniqueServiceName()).thenThrow(new RuntimeException("Test exception"));

        assertDoesNotThrow(() -> listener.unexported(serviceConfig));

        verify(serviceConfig).getRef();
        verify(serviceConfig).getUniqueServiceName();
    }

    /**
     * 验证 {@code newListener} 有值。
     */
    @Test
    void testListenerCreation() {

        McpServiceExportListener newListener = new McpServiceExportListener();
        assertNotNull(newListener);
    }

    /**
     * 供MCP 服务适配测试使用的 {@code TestService}。可从 {@code testMethod} 访问这个对象。
     */
    public static class TestService {
        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        public void testMethod() {
            // Test method
        }
    }
}
