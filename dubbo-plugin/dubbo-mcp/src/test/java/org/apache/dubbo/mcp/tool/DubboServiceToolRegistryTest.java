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
package org.apache.dubbo.mcp.tool;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.mcp.core.McpServiceFilter;
import org.apache.dubbo.rpc.model.ProviderModel;
import org.apache.dubbo.rpc.model.ServiceDescriptor;

import java.util.ArrayList;
import java.util.List;

import io.modelcontextprotocol.server.McpAsyncServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * {@link org.apache.dubbo.mcp.tool.DubboServiceToolRegistry} 的测试。
 * 可从 {@code testRegistryConstruction} 查看测试输入和断言。
 */
class DubboServiceToolRegistryTest {

    /** 测试替身，用于控制 {@code McpAsyncServer} 的返回行为或验证调用。 */
    @Mock
    private McpAsyncServer mcpServer;

    /** 测试替身，用于控制 {@code DubboOpenApiToolConverter} 的返回行为或验证调用。 */
    @Mock
    private DubboOpenApiToolConverter toolConverter;

    /** 测试替身，用于控制 {@code DubboMcpGenericCaller} 的返回行为或验证调用。 */
    @Mock
    private DubboMcpGenericCaller genericCaller;

    /** 测试替身，用于控制 {@code McpServiceFilter} 的返回行为或验证调用。 */
    @Mock
    private McpServiceFilter mcpServiceFilter;

    /** 测试替身，用于控制 {@code ProviderModel} 的返回行为或验证调用。 */
    @Mock
    private ProviderModel providerModel;

    /** 测试替身，用于控制 {@code ServiceDescriptor} 的返回行为或验证调用。 */
    @Mock
    private ServiceDescriptor serviceDescriptor;

    /** 测试使用的注册中心。 */
    private DubboServiceToolRegistry registry;

    /**
     * 执行用例前调用 {@code MockitoAnnotations.openMocks}，准备测试环境。
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        registry = new DubboServiceToolRegistry(mcpServer, toolConverter, genericCaller, mcpServiceFilter);
    }

    /**
     * 验证 {@code registry} 有值。
     */
    @Test
    void testRegistryConstruction() {
        assertNotNull(registry);
    }

    /**
     * 核对 {@code result} 的结果，预期为 {@code 0}。
     */
    @Test
    void testRegisterService_WithNullUrls() {
        when(providerModel.getServiceModel()).thenReturn(serviceDescriptor);
        when(providerModel.getServiceUrls()).thenReturn(null);

        int result = registry.registerService(providerModel);

        assertEquals(0, result);
    }

    /**
     * 核对 {@code result} 的结果，预期为 {@code 0}。
     */
    @Test
    void testRegisterService_WithEmptyUrls() {
        when(providerModel.getServiceModel()).thenReturn(serviceDescriptor);
        when(providerModel.getServiceUrls()).thenReturn(new ArrayList<>());

        int result = registry.registerService(providerModel);

        assertEquals(0, result);
    }

    /**
     * 核对 {@code result} 的结果，预期为 {@code 0}。
     */
    @Test
    void testRegisterService_WithNullServiceInterface() {
        List<URL> urls = createMockUrls();
        when(providerModel.getServiceModel()).thenReturn(serviceDescriptor);
        when(providerModel.getServiceUrls()).thenReturn(urls);
        when(serviceDescriptor.getServiceInterfaceClass()).thenReturn(null);

        int result = registry.registerService(providerModel);

        assertEquals(0, result);
    }

    /**
     * 验证 {@code result > 0} 为真。
     */
    @Test
    void testRegisterService_WithValidService() {
        setupValidProviderModel();
        when(mcpServiceFilter.shouldExposeMethodAsMcpTool(any(), any())).thenReturn(true);
        when(mcpServiceFilter.getMcpToolConfig(any(), any())).thenReturn(createMockToolConfig());
        when(mcpServer.addTool(any())).thenReturn(Mono.empty());

        int result = registry.registerService(providerModel);

        assertTrue(result > 0);
        verify(mcpServer, atLeastOnce()).addTool(any());
    }

    /**
     * 验证 {@code result >= 0} 为真。
     */
    @Test
    void testRegisterService_WithServiceLevelTools() {
        setupValidProviderModel();
        when(mcpServiceFilter.shouldExposeMethodAsMcpTool(any(), any())).thenReturn(false);
        when(mcpServiceFilter.shouldExposeAsMcpTool(any())).thenReturn(true);
        when(toolConverter.convertToTools(any(), any(), any())).thenReturn(createMockTools());
        when(mcpServer.addTool(any())).thenReturn(Mono.empty());

        int result = registry.registerService(providerModel);

        assertTrue(result >= 0);
    }

    /**
     * 验证该场景会抛出 {@code RuntimeException.class} 对应的异常。
     */
    @Test
    void testRegisterService_WithException() {
        when(providerModel.getServiceModel()).thenThrow(new RuntimeException("Test exception"));

        assertThrows(RuntimeException.class, () -> {
            registry.registerService(providerModel);
        });
    }

    /**
     * 本例涉及 {@code registry.registerService}，并用 {@code assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void testUnregisterService_WithExistingService() {
        setupValidProviderModel();
        when(mcpServiceFilter.shouldExposeMethodAsMcpTool(any(), any())).thenReturn(true);
        when(mcpServiceFilter.getMcpToolConfig(any(), any())).thenReturn(createMockToolConfig());
        when(mcpServer.addTool(any())).thenReturn(Mono.empty());
        when(mcpServer.removeTool(anyString())).thenReturn(Mono.empty());

        registry.registerService(providerModel);

        assertDoesNotThrow(() -> registry.unregisterService(providerModel));
    }

    /**
     * 本例涉及 {@code providerModel.getServiceKey}，并用 {@code assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void testUnregisterService_WithNonExistentService() {
        when(providerModel.getServiceKey()).thenReturn("nonExistentService");

        assertDoesNotThrow(() -> registry.unregisterService(providerModel));
    }

    /**
     * 本例涉及 {@code registry.registerService}，并用 {@code assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void testUnregisterService_WithException() {
        setupValidProviderModel();
        when(mcpServiceFilter.shouldExposeMethodAsMcpTool(any(), any())).thenReturn(true);
        when(mcpServiceFilter.getMcpToolConfig(any(), any())).thenReturn(createMockToolConfig());
        when(mcpServer.addTool(any())).thenReturn(Mono.empty());
        when(mcpServer.removeTool(anyString())).thenThrow(new RuntimeException("Test exception"));

        registry.registerService(providerModel);

        assertDoesNotThrow(() -> registry.unregisterService(providerModel));
    }

    @Test
    void testClearRegistry() {
        assertDoesNotThrow(() -> registry.clearRegistry());
    }

    /**
     * 其中创建降级模拟URL集合的步骤交给 {@link #createMockUrls}。
     */
    private void setupValidProviderModel() {
        List<URL> urls = createMockUrls();
        Class<?> mockInterface = TestInterface.class;

        when(providerModel.getServiceModel()).thenReturn(serviceDescriptor);
        when(providerModel.getServiceUrls()).thenReturn(urls);
        when(providerModel.getServiceKey()).thenReturn("testService");
        when(serviceDescriptor.getServiceInterfaceClass()).thenReturn((Class) mockInterface);
        when(serviceDescriptor.getInterfaceName()).thenReturn("TestInterface");
    }

    /**
     * 创建降级模拟URL集合。通过 {@code urls} 追加条目。
     */
    private List<URL> createMockUrls() {
        List<URL> urls = new ArrayList<>();
        URL url = URL.valueOf("dubbo://localhost:20880/TestInterface");
        urls.add(url);
        return urls;
    }

    /**
     * 相关处理委托给 {@code config.setToolName}。
     */
    private McpServiceFilter.McpToolConfig createMockToolConfig() {
        McpServiceFilter.McpToolConfig config = new McpServiceFilter.McpToolConfig();
        config.setToolName("testTool");
        config.setDescription("Test tool description");
        return config;
    }

    /**
     * 通过 {@code tools} 记录键值映射。
     */
    private java.util.Map<String, io.modelcontextprotocol.spec.McpSchema.Tool> createMockTools() {
        java.util.Map<String, io.modelcontextprotocol.spec.McpSchema.Tool> tools = new java.util.HashMap<>();
        io.modelcontextprotocol.spec.McpSchema.Tool tool =
                new io.modelcontextprotocol.spec.McpSchema.Tool("testTool", "Test description", "{}");
        tools.put("testTool", tool);
        return tools;
    }

    public interface TestInterface {
        /**
         * 测试服务的 {@code testMethod} 契约。调用方接收 {@code String} 类型的结果。
         *
         * @param param 参数
         */
        String testMethod(String param);

        /**
         * 测试服务的 {@code anotherMethod} 契约。
         *
         * @param value 值
         */
        void anotherMethod(int value);
    }
}
