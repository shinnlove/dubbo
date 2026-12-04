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
import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.remoting.http12.rest.OpenAPIRequest;
import org.apache.dubbo.rpc.model.ServiceDescriptor;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.DefaultOpenAPIService;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.OpenAPI;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Operation;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Parameter;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.PathItem;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Schema;

import java.util.HashMap;
import java.util.Map;

import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * {@link org.apache.dubbo.mcp.tool.DubboOpenApiToolConverter} 的测试。
 * 可从 {@code testConverterConstruction} 查看测试输入和断言。
 */
class DubboOpenApiToolConverterTest {

    /** 测试替身，用于控制 {@code DefaultOpenAPIService} 的返回行为或验证调用。 */
    @Mock
    private DefaultOpenAPIService openApiService;

    /** 测试替身，用于控制 {@code ServiceDescriptor} 的返回行为或验证调用。 */
    @Mock
    private ServiceDescriptor serviceDescriptor;

    /** 测试替身，用于控制 {@code URL} 的返回行为或验证调用。 */
    @Mock
    private URL serviceUrl;

    /** 由 {@link #setUp} 更新的状态。 */
    private DubboOpenApiToolConverter converter;

    /**
     * 执行用例前调用 {@code MockitoAnnotations.openMocks}，准备测试环境。
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        converter = new DubboOpenApiToolConverter(openApiService);
    }

    /**
     * 验证 {@code converter} 有值。
     */
    @Test
    void testConverterConstruction() {
        assertNotNull(converter);
    }

    /**
     * 验证 {@code result.isEmpty()} 为真。
     */
    @Test
    void testConvertToTools_WithNullOpenAPI() {
        when(serviceDescriptor.getInterfaceName()).thenReturn("TestService");
        when(openApiService.getOpenAPI(any(OpenAPIRequest.class))).thenReturn(null);

        Map<String, McpSchema.Tool> result = converter.convertToTools(serviceDescriptor, serviceUrl, null);

        assertTrue(result.isEmpty());
    }

    /**
     * 验证 {@code result.isEmpty()} 为真。
     */
    @Test
    void testConvertToTools_WithEmptyPaths() {
        when(serviceDescriptor.getInterfaceName()).thenReturn("TestService");

        OpenAPI openAPI = new OpenAPI();
        openAPI.setPaths(new HashMap<>());
        when(openApiService.getOpenAPI(any(OpenAPIRequest.class))).thenReturn(openAPI);

        Map<String, McpSchema.Tool> result = converter.convertToTools(serviceDescriptor, serviceUrl, null);

        assertTrue(result.isEmpty());
    }

    /**
     * 验证 {@code tool.inputSchema()} 有值。
     */
    @Test
    void testConvertToTools_WithValidOperation() {
        when(serviceDescriptor.getInterfaceName()).thenReturn("TestService");

        OpenAPI openAPI = createMockOpenAPI();
        when(openApiService.getOpenAPI(any(OpenAPIRequest.class))).thenReturn(openAPI);

        Map<String, McpSchema.Tool> result = converter.convertToTools(serviceDescriptor, serviceUrl, null);

        assertFalse(result.isEmpty());
        assertTrue(result.containsKey("testOperation"));

        McpSchema.Tool tool = result.get("testOperation");
        assertEquals("testOperation", tool.name());
        assertNotNull(tool.description());
        assertNotNull(tool.inputSchema());
    }

    /**
     * 核对 {@code tool.description()} 的结果，预期为 {@code "Custom description"}。
     */
    @Test
    void testConvertToTools_WithCustomToolConfig() {
        when(serviceDescriptor.getInterfaceName()).thenReturn("TestService");

        OpenAPI openAPI = createMockOpenAPI();
        when(openApiService.getOpenAPI(any(OpenAPIRequest.class))).thenReturn(openAPI);

        McpServiceFilter.McpToolConfig toolConfig = new McpServiceFilter.McpToolConfig();
        toolConfig.setToolName("customTool");
        toolConfig.setDescription("Custom description");

        Map<String, McpSchema.Tool> result = converter.convertToTools(serviceDescriptor, serviceUrl, toolConfig);

        assertFalse(result.isEmpty());
        McpSchema.Tool tool = result.values().iterator().next();
        assertEquals("customTool", tool.name());
        assertEquals("Custom description", tool.description());
    }

    /**
     * 核对 {@code operation.getOperationId()} 的结果，预期为 {@code "testOperation"}。
     */
    @Test
    void testGetOperationByToolName_WithExistingTool() {
        when(serviceDescriptor.getInterfaceName()).thenReturn("TestService");

        OpenAPI openAPI = createMockOpenAPI();
        when(openApiService.getOpenAPI(any(OpenAPIRequest.class))).thenReturn(openAPI);

        converter.convertToTools(serviceDescriptor, serviceUrl, null);

        Operation operation = converter.getOperationByToolName("testOperation");
        assertNotNull(operation);
        assertEquals("testOperation", operation.getOperationId());
    }

    /**
     * 验证 {@code operation} 为空。
     */
    @Test
    void testGetOperationByToolName_WithNonExistentTool() {
        Operation operation = converter.getOperationByToolName("nonExistent");
        assertNull(operation);
    }

    /**
     * 验证 {@code tool.inputSchema()} 有值。
     */
    @Test
    void testConvertToTools_WithParameter() {
        when(serviceDescriptor.getInterfaceName()).thenReturn("TestService");

        OpenAPI openAPI = createMockOpenAPIWithParameters();
        when(openApiService.getOpenAPI(any(OpenAPIRequest.class))).thenReturn(openAPI);

        Map<String, McpSchema.Tool> result = converter.convertToTools(serviceDescriptor, serviceUrl, null);

        assertFalse(result.isEmpty());
        McpSchema.Tool tool = result.get("testOperation");
        assertNotNull(tool);
        assertNotNull(tool.inputSchema());
    }

    /**
     * 验证该场景会抛出 {@code RuntimeException.class} 对应的异常。
     */
    @Test
    void testConvertToTools_WithException() {
        when(serviceDescriptor.getInterfaceName()).thenReturn("TestService");
        when(openApiService.getOpenAPI(any(OpenAPIRequest.class))).thenThrow(new RuntimeException("Test exception"));

        assertThrows(RuntimeException.class, () -> {
            converter.convertToTools(serviceDescriptor, serviceUrl, null);
        });
    }

    /**
     * 创建降级模拟打开API。相关处理委托给 {@code operation.setOperationId}。
     */
    private OpenAPI createMockOpenAPI() {
        OpenAPI openAPI = new OpenAPI();
        Map<String, PathItem> paths = new HashMap<>();

        PathItem pathItem = new PathItem();
        Map<HttpMethods, Operation> operations = new HashMap<>();

        Operation operation = new Operation();
        operation.setOperationId("testOperation");
        operation.setSummary("Test operation summary");
        operation.setDescription("Test operation description");

        operations.put(HttpMethods.GET, operation);
        pathItem.setOperations(operations);

        paths.put("/test", pathItem);
        openAPI.setPaths(paths);

        return openAPI;
    }

    /**
     * 其中创建降级模拟打开API的步骤交给 {@link #createMockOpenAPI}。
     */
    private OpenAPI createMockOpenAPIWithParameters() {
        OpenAPI openAPI = createMockOpenAPI();

        PathItem pathItem = openAPI.getPaths().get("/test");
        Operation operation = pathItem.getOperations().get(HttpMethods.GET);

        Parameter parameter = new Parameter("testParam", Parameter.In.QUERY);
        parameter.setSchema(new Schema());

        operation.setParameters(java.util.Arrays.asList(parameter));

        return openAPI;
    }
}
