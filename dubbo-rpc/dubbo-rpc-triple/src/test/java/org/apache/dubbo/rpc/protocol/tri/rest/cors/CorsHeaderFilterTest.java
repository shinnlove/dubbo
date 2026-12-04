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
package org.apache.dubbo.rpc.protocol.tri.rest.cors;

import org.apache.dubbo.remoting.http12.HttpConstants;
import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.HttpStatus;
import org.apache.dubbo.remoting.http12.exception.HttpResultPayloadException;
import org.apache.dubbo.remoting.http12.message.DefaultHttpResponse;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMapping;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.CorsMeta;

import java.util.Arrays;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * {@link org.apache.dubbo.rpc.protocol.tri.rest.cors.CorsHeaderFilter} 的测试。
 * 可从 {@code requestWithoutOriginHeader} 查看测试输入和断言。
 */
class CorsHeaderFilterTest {

    /** 由 {@link #setup} 更新的状态。 */
    private HttpRequest request;

    /** 由 {@link #setup} 更新的状态。 */
    private HttpResponse response;

    /** 由 {@link #setup} 更新的状态。 */
    private MockCorsHeaderFilter processor;

    /** 由 {@link #setup} 更新的状态。 */
    private RequestMapping build;

    /**
     * 测试使用的 {@code MockCorsHeaderFilter}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.cors.CorsHeaderFilter} 作为协作契约。
     */
    static class MockCorsHeaderFilter extends CorsHeaderFilter {

        /**
         * 将处理委托给下层对象。具体调用 {@code invoke(null, null, request, response)}。
         *
         * @param request 请求
         * @param response 响应
         */
        public void process(HttpRequest request, HttpResponse response) {
            invoke(null, null, request, response);
        }

        /**
         * 内部调用 {@link #process}。
         *
         * @param request 请求
         * @param response 响应
         * @param code 代码
         */
        public void preLightProcess(HttpRequest request, HttpResponse response, int code) {
            try {
                process(request, response);
                Assertions.fail();
            } catch (HttpResultPayloadException e) {
                Assertions.assertEquals(code, e.getStatusCode());
            } catch (Exception e) {
                Assertions.fail();
            }
        }
    }

    /**
     * 结果取自 {@code CorsMeta.builder().maxAge(1000L).build()}。
     */
    private CorsMeta defaultCorsMeta() {
        return CorsMeta.builder().maxAge(1000L).build();
    }

    /**
     * 执行用例前调用 {@code request.attribute}，准备测试环境。
     */
    @BeforeEach
    public void setup() {
        build = Mockito.mock(RequestMapping.class);
        request = Mockito.mock(HttpRequest.class);
        Mockito.when(request.attribute(RestConstants.MAPPING_ATTRIBUTE)).thenReturn(build);
        Mockito.when(request.uri()).thenReturn("/test.html");
        Mockito.when(request.serverName()).thenReturn("domain1.example");
        Mockito.when(request.scheme()).thenReturn(HttpConstants.HTTP);
        Mockito.when(request.serverPort()).thenReturn(80);
        Mockito.when(request.remoteHost()).thenReturn("127.0.0.1");
        response = new DefaultHttpResponse();
        response.setStatus(HttpStatus.OK.getCode());
        processor = new MockCorsHeaderFilter();
    }

    /**
     * 核对 {@code response.status()} 的结果，预期为 {@code HttpStatus.OK.getCode()}。
     */
    @Test
    void requestWithoutOriginHeader() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        Mockito.when(build.getCors()).thenReturn(CorsMeta.builder().build());
        Mockito.when(build.getCors()).thenReturn(defaultCorsMeta());
        processor.process(request, response);
        Assertions.assertFalse(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
        Assertions.assertTrue(response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ORIGIN));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS));
        Assertions.assertEquals(HttpStatus.OK.getCode(), response.status());
    }

    /**
     * 核对 {@code response.status()} 的结果，预期为 {@code HttpStatus.OK.getCode()}。
     */
    @Test
    void sameOriginRequest() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("http://domain1.example");
        Mockito.when(build.getCors()).thenReturn(defaultCorsMeta());
        processor.process(request, response);
        Assertions.assertFalse(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
        Assertions.assertTrue(response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ORIGIN));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS));
        Assertions.assertEquals(HttpStatus.OK.getCode(), response.status());
    }

    /**
     * 验证该场景会抛出 {@code HttpResultPayloadException.class} 对应的异常。
     */
    @Test
    void actualRequestWithOriginHeader() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(build.getCors()).thenReturn(defaultCorsMeta());
        Assertions.assertThrows(HttpResultPayloadException.class, () -> processor.process(request, response));
    }

    /**
     * 核对 {@code response.status()} 的结果，预期为 {@code HttpStatus.OK.getCode()}。
     */
    @Test
    void actualRequestWithOriginHeaderAndNullConfig() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(build.getCors()).thenReturn(null);
        processor.process(request, response);
        Assertions.assertFalse(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
        Assertions.assertEquals(HttpStatus.OK.getCode(), response.status());
    }

    /**
     * 核对 {@code response.status()} 的结果，预期为 {@code HttpStatus.OK.getCode()}。
     */
    @Test
    void actualRequestWithOriginHeaderAndAllowedOrigin() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(build.getCors()).thenReturn(CorsMeta.builder().build().applyDefault());
        processor.process(request, response);
        Assertions.assertTrue(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
        Assertions.assertEquals("*", response.header(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
        Assertions.assertFalse(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_MAX_AGE));
        Assertions.assertFalse(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_EXPOSE_HEADERS));
        Assertions.assertTrue(response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ORIGIN));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS));
        Assertions.assertEquals(HttpStatus.OK.getCode(), response.status());
    }

    /**
     * 验证 {@code response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN)} 为真。
     */
    @Test
    void actualRequestCaseInsensitiveOriginMatch() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(build.getCors())
                .thenReturn(CorsMeta.builder()
                        .allowedOrigins("https://DOMAIN2.com")
                        .build()
                        .applyDefault());
        processor.process(request, response);
        Assertions.assertEquals(HttpStatus.OK.getCode(), response.status());
        Assertions.assertTrue(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    /**
     * 验证 {@code response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN)} 为真。
     */
    @Test
    void actualRequestTrailingSlashOriginMatch() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(build.getCors())
                .thenReturn(CorsMeta.builder()
                        .allowedOrigins("https://domain2.com/")
                        .build()
                        .applyDefault());
        processor.process(request, response);
        Assertions.assertEquals(HttpStatus.OK.getCode(), response.status());
        Assertions.assertTrue(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    /**
     * 核对 {@code response.status()} 的结果，预期为 {@code HttpStatus.OK.getCode()}。
     */
    @Test
    void actualRequestExposedHeaders() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.doReturn(CorsMeta.builder()
                        .allowedOrigins("https://domain2.com")
                        .exposedHeaders("header1", "header2")
                        .build()
                        .applyDefault())
                .when(build)
                .getCors();
        processor.process(request, response);
        Assertions.assertTrue(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
        Assertions.assertEquals("https://domain2.com", response.header(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
        Assertions.assertTrue(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_EXPOSE_HEADERS));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.ACCESS_CONTROL_EXPOSE_HEADERS).contains("header1"));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.ACCESS_CONTROL_EXPOSE_HEADERS).contains("header2"));
        Assertions.assertTrue(response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ORIGIN));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS));
        Assertions.assertEquals(HttpStatus.OK.getCode(), response.status());
    }

    /**
     * 核对 {@code response.status()} 的结果，预期为 {@code HttpStatus.OK.getCode()}。
     */
    @Test
    void actualRequestCredentials() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.doReturn(CorsMeta.builder()
                        .allowedOrigins("https://domain1.com", "https://domain2.com")
                        .allowCredentials(true)
                        .build()
                        .applyDefault())
                .when(build)
                .getCors();
        processor.process(request, response);
        Assertions.assertTrue(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
        Assertions.assertEquals("https://domain2.com", response.header(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_ORIGIN));
        Assertions.assertTrue(response.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_CREDENTIALS));
        Assertions.assertEquals("true", response.header(CorsHeaderFilter.ACCESS_CONTROL_ALLOW_CREDENTIALS));
        Assertions.assertTrue(response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ORIGIN));
        Assertions.assertEquals(HttpStatus.OK.getCode(), response.status());
    }

    /**
     * 验证该场景会抛出 {@code IllegalArgumentException.class} 对应的异常。
     */
    @Test
    void actualRequestCredentialsWithWildcardOrigin() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.doReturn(CorsMeta.builder()
                        .allowedOrigins("*")
                        .allowCredentials(true)
                        .build()
                        .applyDefault())
                .when(build)
                .getCors();

        Assertions.assertThrows(IllegalArgumentException.class, () -> processor.process(request, response));
    }

    /**
     * 本用例执行 {@code HttpStatus.FORBIDDEN.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestWrongAllowedMethod() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn("DELETE");
        Mockito.when(request.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn(true);
        Mockito.when(build.getCors())
                .thenReturn(CorsMeta.builder().allowedOrigins("*").build());
        processor.preLightProcess(request, response, HttpStatus.FORBIDDEN.getCode());
    }

    /**
     * 本用例执行 {@code HttpStatus.NO_CONTENT.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestMatchedAllowedMethod() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn("GET");
        Mockito.when(request.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn(true);
        Mockito.when(build.getCors()).thenReturn(CorsMeta.builder().build().applyDefault());
        processor.preLightProcess(request, response, HttpStatus.NO_CONTENT.getCode());
    }

    /**
     * 本用例执行 {@code HttpStatus.FORBIDDEN.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestTestWithOriginButWithoutOtherHeaders() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn(true);
        Mockito.when(build.getCors()).thenReturn(defaultCorsMeta());
        processor.preLightProcess(request, response, HttpStatus.FORBIDDEN.getCode());
    }

    /**
     * 本用例执行 {@code HttpStatus.FORBIDDEN.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestWithoutRequestMethod() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS))
                .thenReturn("Header1");
        Mockito.when(request.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn(true);
        Mockito.when(build.getCors()).thenReturn(defaultCorsMeta());
        processor.preLightProcess(request, response, HttpStatus.FORBIDDEN.getCode());
    }

    /**
     * 本用例执行 {@code HttpStatus.FORBIDDEN.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestWithRequestAndMethodHeaderButNoConfig() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn("GET");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS))
                .thenReturn("Header1");
        Mockito.when(request.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn(true);
        Mockito.when(build.getCors()).thenReturn(defaultCorsMeta());
        processor.preLightProcess(request, response, HttpStatus.FORBIDDEN.getCode());
    }

    /**
     * 本用例执行 {@code HttpStatus.NO_CONTENT.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestValidRequestAndConfig() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn("GET");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS))
                .thenReturn("Header1");
        Mockito.when(request.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn(true);
        Mockito.when(build.getCors())
                .thenReturn(CorsMeta.builder()
                        .allowedOrigins("*")
                        .allowedMethods("GET", "PUT")
                        .allowedHeaders("Header1", "Header2")
                        .build());
        processor.preLightProcess(request, response, HttpStatus.NO_CONTENT.getCode());
    }

    /**
     * 本用例执行 {@code HttpStatus.NO_CONTENT.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestAllowedHeaders() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn("GET");
        Mockito.when(request.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn(true);
        Mockito.doReturn(Arrays.asList("Header1", "Header2"))
                .when(request)
                .headerValues(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS);
        Mockito.doReturn(CorsMeta.builder()
                        .allowedOrigins("https://domain2.com")
                        .allowedHeaders("Header1", "Header2")
                        .build()
                        .applyDefault())
                .when(build)
                .getCors();
        processor.preLightProcess(request, response, HttpStatus.NO_CONTENT.getCode());
    }

    /**
     * 本用例执行 {@code HttpStatus.NO_CONTENT.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestAllowsAllHeaders() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn("GET");

        Mockito.when(request.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn(true);
        Mockito.when(request.headerValues(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS))
                .thenReturn(Arrays.asList("Header1", "Header2"));
        Mockito.when(build.getCors())
                .thenReturn(CorsMeta.builder()
                        .allowedOrigins("https://domain2.com")
                        .allowedHeaders("*")
                        .build()
                        .applyDefault());
        processor.preLightProcess(request, response, HttpStatus.NO_CONTENT.getCode());
    }

    /**
     * 本用例执行 {@code HttpStatus.NO_CONTENT.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestWithEmptyHeaders() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn("GET");
        Mockito.when(request.hasHeader(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn(true);
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS))
                .thenReturn("");
        Mockito.when(build.getCors())
                .thenReturn(CorsMeta.builder()
                        .allowedOrigins("https://domain2.com")
                        .allowedHeaders("*")
                        .build()
                        .applyDefault());
        processor.preLightProcess(request, response, HttpStatus.NO_CONTENT.getCode());
    }

    /**
     * 本用例执行 {@code HttpStatus.FORBIDDEN.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestWithNullConfig() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn("GET");
        Mockito.when(build.getCors())
                .thenReturn(CorsMeta.builder().allowedOrigins("*").build());
        processor.preLightProcess(request, response, HttpStatus.FORBIDDEN.getCode());
    }

    /**
     * 本用例执行 {@code HttpStatus.NO_CONTENT.getCode}。同时涉及 {@code request.method}。
     */
    @Test
    void preflightRequestCredentials() {
        Mockito.when(request.method()).thenReturn(HttpMethods.OPTIONS.name());
        Mockito.when(request.header(CorsHeaderFilter.ORIGIN)).thenReturn("https://domain2.com");
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD))
                .thenReturn("GET");
        Mockito.doReturn(true).when(request).hasHeader(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD);
        Mockito.when(request.header(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS))
                .thenReturn("Header1");
        Mockito.doReturn(CorsMeta.builder()
                        .allowedOrigins("https://domain1.com", "https://domain2.com", "http://domain3.example")
                        .allowedHeaders("Header1")
                        .allowCredentials(true)
                        .build()
                        .applyDefault())
                .when(build)
                .getCors();
        processor.preLightProcess(request, response, HttpStatus.NO_CONTENT.getCode());
    }

    /**
     * 验证 {@code response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ORIGIN)} 为真。
     */
    @Test
    void preventDuplicatedVaryHeaders() {
        Mockito.when(request.method()).thenReturn(HttpMethods.GET.name());
        response.setHeader(
                CorsHeaderFilter.VARY,
                CorsHeaderFilter.ORIGIN + "," + CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD + ","
                        + CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS);
        processor.process(request, response);
        Assertions.assertTrue(response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ORIGIN));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_METHOD));
        Assertions.assertTrue(
                response.header(CorsHeaderFilter.VARY).contains(CorsHeaderFilter.ACCESS_CONTROL_REQUEST_HEADERS));
    }
}
