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
package org.apache.dubbo.mcp.transport;

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.HttpStatus;
import org.apache.dubbo.remoting.http12.exception.HttpResultPayloadException;
import org.apache.dubbo.remoting.http12.message.ServerSentEvent;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcServiceContext;

import java.io.ByteArrayInputStream;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpServerSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link org.apache.dubbo.mcp.transport.DubboMcpSseTransportProvider} 的测试。
 * 可从 {@code handleRequestHandlesGetRequest} 查看测试输入和断言。
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DubboMcpSseTransportProviderTest {

    /** 测试替身，用于控制 {@code StreamObserver} 的返回行为或验证调用。 */
    @Mock
    private StreamObserver<ServerSentEvent<String>> responseObserver;

    /** 测试替身，用于控制 {@code HttpRequest} 的返回行为或验证调用。 */
    @Mock
    private HttpRequest httpRequest;

    /** 测试替身，用于控制 {@code HttpResponse} 的返回行为或验证调用。 */
    @Mock
    private HttpResponse httpResponse;

    /** 测试替身，用于控制 {@code McpServerSession.Factory} 的返回行为或验证调用。 */
    @Mock
    private McpServerSession.Factory sessionFactory;

    /** 测试替身，用于控制 {@code RpcServiceContext} 的返回行为或验证调用。 */
    @Mock
    private RpcServiceContext rpcServiceContext;

    /** 测试替身，用于控制 {@code McpServerSession} 的返回行为或验证调用。 */
    @Mock
    private McpServerSession mockSession;

    /** 由 {@link #setUp} 更新的状态。 */
    private MockedStatic<RpcContext> rpcContextMockedStatic;

    /** 注入测试替身后执行断言的被测对象。 */
    @InjectMocks
    private DubboMcpSseTransportProvider transportProvider;

    /** 测试中创建并持有的 {@code ObjectMapper} 实例。 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 执行用例前调用 {@code mockStatic}，准备测试环境。
     */
    @BeforeEach
    void setUp() {
        rpcContextMockedStatic = mockStatic(RpcContext.class);
        rpcContextMockedStatic.when(RpcContext::getServiceContext).thenReturn(rpcServiceContext);
        when(rpcServiceContext.getRequest(HttpRequest.class)).thenReturn(httpRequest);
        when(rpcServiceContext.getResponse(HttpResponse.class)).thenReturn(httpResponse);
        transportProvider = new DubboMcpSseTransportProvider(objectMapper);
        transportProvider.setSessionFactory(sessionFactory);
    }

    /**
     * 验证 {@code ((String) evt.getData()).startsWith("/mcp/message?sessionId=")} 为真。
     */
    @Test
    void handleRequestHandlesGetRequest() {
        when(httpRequest.method()).thenReturn(HttpMethods.GET.name());
        when(sessionFactory.create(any())).thenReturn(mockSession);
        when(mockSession.getId()).thenReturn("1");

        transportProvider.handleRequest(responseObserver);

        verify(httpRequest, times(1)).method();
        ArgumentCaptor<ServerSentEvent> captor = ArgumentCaptor.forClass(ServerSentEvent.class);
        verify(responseObserver, times(1)).onNext(captor.capture());
        ServerSentEvent evt = captor.getValue();
        Assertions.assertEquals("endpoint", evt.getEvent());
        Assertions.assertTrue(((String) evt.getData()).startsWith("/mcp/message?sessionId="));
    }

    /**
     * 本用例执行 {@code HttpStatus.OK.getCode}。同时涉及 {@code httpRequest.method}。
     */
    @Test
    void handleRequestHandlesPostRequest() {
        when(httpRequest.method()).thenReturn(HttpMethods.GET.name());
        when(sessionFactory.create(any())).thenReturn(mockSession);
        when(mockSession.getId()).thenReturn("1");
        when(httpRequest.parameter("sessionId")).thenReturn("1");
        when(httpRequest.inputStream())
                .thenReturn(new ByteArrayInputStream("{\"jsonrpc\":\"2.0\",\"method\":\"test\"}".getBytes()));
        when(mockSession.handle(any(McpSchema.JSONRPCMessage.class))).thenReturn(mock());
        transportProvider.handleRequest(responseObserver);
        when(httpRequest.method()).thenReturn(HttpMethods.POST.name());
        transportProvider.handleRequest(responseObserver);
        verify(httpRequest, times(3)).method();
        verify(httpResponse).setStatus(HttpStatus.OK.getCode());
    }

    /**
     * 本用例执行 {@code transportProvider.handleRequest}。
     * 同时涉及 {@code httpRequest.method}。
     */
    @Test
    void handleRequestIgnoresUnsupportedMethods() {
        when(httpRequest.method()).thenReturn(HttpMethods.PUT.name());

        transportProvider.handleRequest(responseObserver);

        verify(httpRequest, times(2)).method();
        verifyNoInteractions(responseObserver);
        verifyNoInteractions(httpResponse);
    }

    /**
     * 本用例执行 {@code httpResultPayloadException.getResult}。
     * 同时涉及 {@code httpRequest.parameter}。
     */
    @Test
    void handleMessageReturnsBadRequestWhenSessionIdIsMissing() {
        when(httpRequest.parameter("sessionId")).thenReturn(null);

        try {
            transportProvider.handleMessage();
        } catch (Exception e) {
            Assertions.assertInstanceOf(HttpResultPayloadException.class, e);
            HttpResultPayloadException httpResultPayloadException = (HttpResultPayloadException) e;
            Assertions.assertEquals(
                    HttpStatus.BAD_REQUEST.getCode(),
                    httpResultPayloadException.getResult().getStatus());
        }
    }

    /**
     * 本用例执行 {@code httpResultPayloadException.getResult}。
     * 同时涉及 {@code httpRequest.parameter}。
     */
    @Test
    void handleMessageReturnsNotFoundForUnknownSessionId() {
        when(httpRequest.parameter("sessionId")).thenReturn("unknownSessionId");

        try {
            transportProvider.handleMessage();
        } catch (Exception e) {
            Assertions.assertInstanceOf(HttpResultPayloadException.class, e);
            HttpResultPayloadException httpResultPayloadException = (HttpResultPayloadException) e;
            Assertions.assertEquals(
                    HttpStatus.NOT_FOUND.getCode(),
                    httpResultPayloadException.getResult().getStatus());
        }
    }

    /**
     * 用例结束后调用 {@code rpcContextMockedStatic.close}，完成测试清理。
     */
    @AfterEach
    public void tearDown() {
        if (rpcContextMockedStatic != null) {
            rpcContextMockedStatic.close();
        }
    }
}
