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

import org.apache.dubbo.rpc.model.ApplicationModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link org.apache.dubbo.mcp.core.McpApplicationDeployListener} 的测试。
 * 可从 {@code testOnInitialize} 查看测试输入和断言。
 */
class McpApplicationDeployListenerTest {

    /** 测试替身，用于控制 {@code ApplicationModel} 的返回行为或验证调用。 */
    @Mock
    private ApplicationModel applicationModel;

    /** 由 {@link #setUp} 更新的状态。 */
    private McpApplicationDeployListener listener;

    /**
     * 执行用例前调用 {@code MockitoAnnotations.openMocks}，准备测试环境。
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        listener = new McpApplicationDeployListener();
    }

    @Test
    void testOnInitialize() {
        assertDoesNotThrow(() -> listener.onInitialize(applicationModel));
    }

    @Test
    void testOnStarting() {
        assertDoesNotThrow(() -> listener.onStarting(applicationModel));
    }

    @Test
    void testOnStarted_WithNullModel() {

        assertDoesNotThrow(() -> listener.onStarted(null));
    }

    /**
     * 验证该场景会抛出 {@code NullPointerException.class} 对应的异常。
     */
    @Test
    void testOnStarted_WithMockModel() {
        assertThrows(NullPointerException.class, () -> listener.onStarted(applicationModel));
    }

    @Test
    void testOnStopping() {

        assertDoesNotThrow(() -> listener.onStopping(applicationModel));
    }

    @Test
    void testOnStopped() {

        assertDoesNotThrow(() -> listener.onStopped(applicationModel));
    }

    @Test
    void testOnFailure() {
        Throwable cause = new RuntimeException("Test failure");

        assertDoesNotThrow(() -> listener.onFailure(applicationModel, cause));
    }

    @Test
    void testGetDubboMcpSseTransportProvider() {

        assertDoesNotThrow(() -> McpApplicationDeployListener.getDubboMcpSseTransportProvider());
    }

    /**
     * 验证 {@code newListener} 有值。
     */
    @Test
    void testListenerCreation() {

        McpApplicationDeployListener newListener = new McpApplicationDeployListener();
        assertNotNull(newListener);
    }

    @Test
    void testBasicLifecycleMethods() {

        assertDoesNotThrow(() -> {
            listener.onInitialize(applicationModel);
            listener.onStarting(applicationModel);
            listener.onStopping(applicationModel);
            listener.onStopped(applicationModel);
            listener.onFailure(applicationModel, new Exception("test"));
        });
    }
}
