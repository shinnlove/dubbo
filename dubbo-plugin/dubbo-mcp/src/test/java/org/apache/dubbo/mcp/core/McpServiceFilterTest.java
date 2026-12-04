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

import org.apache.dubbo.config.annotation.DubboService;
import org.apache.dubbo.mcp.annotations.McpTool;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.lang.reflect.Method;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link org.apache.dubbo.mcp.core.McpServiceFilter} 的测试。
 * 可从 {@code testMcpToolConfig_SettersAndGetters} 查看测试输入和断言。
 */
class McpServiceFilterTest {

    /** 测试替身，用于控制 {@code ApplicationModel} 的返回行为或验证调用。 */
    @Mock
    private ApplicationModel applicationModel;

    private McpServiceFilter mcpServiceFilter;

    /**
     * 执行用例前调用 {@code MockitoAnnotations.openMocks}，准备测试环境。
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        try {
            mcpServiceFilter = new McpServiceFilter(ApplicationModel.defaultModel());
        } catch (Exception e) {
            mcpServiceFilter = null;
        }
    }

    /**
     * 核对 {@code config.getPriority()} 的结果，预期为 {@code 10}。
     */
    @Test
    void testMcpToolConfig_SettersAndGetters() {
        McpServiceFilter.McpToolConfig config = new McpServiceFilter.McpToolConfig();

        config.setToolName("testTool");
        assertEquals("testTool", config.getToolName());

        config.setDescription("Test description");
        assertEquals("Test description", config.getDescription());

        config.setPriority(10);
        assertEquals(10, config.getPriority());
    }

    /**
     * 核对 {@code config.getPriority()} 的结果，预期为 {@code 0}。
     */
    @Test
    void testMcpToolConfig_DefaultValues() {
        McpServiceFilter.McpToolConfig config = new McpServiceFilter.McpToolConfig();

        assertNull(config.getToolName());
        assertNull(config.getDescription());
        assertEquals(0, config.getPriority());
    }

    /**
     * 核对 {@code mcpTool.priority()} 的结果，预期为 {@code 5}。
     */
    @Test
    void testTestServiceAnnotations() throws NoSuchMethodException {

        Class<?> testServiceClass = TestServiceImpl.class;
        assertTrue(testServiceClass.isAnnotationPresent(DubboService.class));

        Method annotatedMethod = testServiceClass.getMethod("annotatedMethod");
        assertTrue(annotatedMethod.isAnnotationPresent(McpTool.class));

        McpTool mcpTool = annotatedMethod.getAnnotation(McpTool.class);
        assertEquals("customTool", mcpTool.name());
        assertEquals("Custom tool description", mcpTool.description());
        assertEquals(5, mcpTool.priority());
    }

    /**
     * 验证 {@code mcpTool.enabled()} 为假。
     */
    @Test
    void testDisabledMethodAnnotation() throws NoSuchMethodException {
        Method disabledMethod = TestServiceImpl.class.getMethod("disabledMethod");
        assertTrue(disabledMethod.isAnnotationPresent(McpTool.class));

        McpTool mcpTool = disabledMethod.getAnnotation(McpTool.class);
        assertFalse(mcpTool.enabled());
    }

    /**
     * 验证 {@code java.lang.reflect.Modifier.isPublic(publicMethod.getModifiers())} 为真。
     */
    @Test
    void testPublicMethodExists() throws NoSuchMethodException {
        Method publicMethod = TestServiceImpl.class.getMethod("publicMethod");
        assertNotNull(publicMethod);
        assertTrue(java.lang.reflect.Modifier.isPublic(publicMethod.getModifiers()));
    }

    /**
     * 验证 {@code impl instanceof TestService} 为真。
     */
    @Test
    void testServiceImplementsInterface() {
        TestServiceImpl impl = new TestServiceImpl();
        assertTrue(impl instanceof TestService);
    }

    /**
     * 测试使用的 {@code TestServiceImpl}，以 {@link org.apache.dubbo.mcp.core.McpServiceFilterTest.TestService} 作为协作契约。
     */
    @DubboService
    public static class TestServiceImpl implements TestService {

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        public void publicMethod() {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        @McpTool(name = "customTool", description = "Custom tool description", priority = 5)
        public void annotatedMethod() {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        @McpTool(enabled = false)
        public void disabledMethod() {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        private void privateMethod() {}
    }

    /**
     * 供MCP 服务适配测试使用的 {@code TestService}。可从 {@code publicMethod} 访问这个对象。
     */
    public interface TestService {
        /**
         * 测试服务的 {@code publicMethod} 契约。
         */
        void publicMethod();

        /**
         * 测试服务的 {@code annotatedMethod} 契约。
         */
        void annotatedMethod();

        /**
         * 测试服务的 {@code disabledMethod} 契约。
         */
        void disabledMethod();
    }
}
