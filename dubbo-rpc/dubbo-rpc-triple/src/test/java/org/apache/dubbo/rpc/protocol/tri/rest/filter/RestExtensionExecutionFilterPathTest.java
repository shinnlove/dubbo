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
package org.apache.dubbo.rpc.protocol.tri.rest.filter;

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.rest.Mapping;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;
import org.apache.dubbo.rpc.protocol.tri.test.TestRequest;
import org.apache.dubbo.rpc.protocol.tri.test.TestResponse;
import org.apache.dubbo.rpc.protocol.tri.test.TestRunner;
import org.apache.dubbo.rpc.protocol.tri.test.TestRunnerBuilder;

import java.util.Collections;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@code RestExtensionExecutionFilterPath} 的测试。
 * 可从 {@code cannotUseAnExcludedPathToReachProtectedHandler} 查看测试输入和断言。
 */
class RestExtensionExecutionFilterPathTest {

    /** 测试中创建并持有的 {@code PathServiceImpl} 实例。 */
    private final PathServiceImpl service = new PathServiceImpl();

    private TestRunner runner;

    /**
     * 用例结束后调用 {@code runner.destroy}，完成测试清理。
     */
    @AfterEach
    void tearDown() {
        if (runner != null) {
            runner.destroy();
        }
        FrameworkModel.destroyAll();
    }

    /**
     * 核对 {@code service.calls} 的结果，预期为 {@code 1}。
     *
     * @param filter 过滤器
     * @param path 路径
     */
    @ParameterizedTest
    @MethodSource("protectedPaths")
    void appliesFilterToEveryPathReachingProtectedHandler(Class<? extends RestFilter> filter, String path) {
        start(filter);

        TestResponse denied = runner.run(new TestRequest(path));
        assertEquals(403, denied.getStatus(), path);
        assertEquals(0, service.calls, "Denied requests must not invoke the service");

        TestResponse allowed = runner.run(new TestRequest(path).setHeader("x-authorized", "true"));
        assertEquals(200, allowed.getStatus(), path);
        assertEquals("secret", allowed.getBody(String.class));
        assertEquals(path, allowed.getHeader("x-filter-uri"), "Keep the original request URI available to filters");
        assertEquals(1, service.calls);
    }

    static Stream<Arguments> protectedPaths() {
        return Stream.of(
                        "/admin/secret",
                        "//admin/secret",
                        "/./admin/secret",
                        "/public/../admin/secret",
                        "/admin//secret",
                        "/admin/./secret",
                        "/admin/secret?name=value")
                .flatMap(path ->
                        Stream.of(Arguments.of(ExactFilter.class, path), Arguments.of(PrefixFilter.class, path)));
    }

    /**
     * 核对 {@code service.calls} 的结果，预期为 {@code 1}。
     *
     * @param path 路径
     */
    @ParameterizedTest
    @ValueSource(strings = {"/admin/open", "//admin/open", "/admin/./open"})
    void appliesExclusionsToTheNormalizedPath(String path) {
        start(ExcludingFilter.class);
        assertEquals("open", runner.get(path));
        assertEquals(1, service.calls);
    }

    /**
     * 核对 {@code service.calls} 的结果，预期为 {@code 0}。
     */
    @Test
    void cannotUseAnExcludedPathToReachProtectedHandler() {
        start(ExcludingFilter.class);
        assertEquals(403, runner.run(new TestRequest("/admin/open/../secret")).getStatus());
        assertEquals(0, service.calls);
    }

    /**
     * 核对 {@code service.calls} 的结果，预期为 {@code 0}。
     *
     * @param path 路径
     */
    @ParameterizedTest
    @ValueSource(strings = {"/items/42", "/items/%34%32", "/items//%34%32"})
    void matchesTheDecodedPath(String path) {
        start(ExactFilter.class);
        assertEquals(403, runner.run(new TestRequest(path)).getStatus());
        assertEquals(0, service.calls);
    }

    /**
     * 核对 {@code service.calls} 的结果，预期为 {@code 3}。
     */
    @Test
    void preservesUnprotectedRoutes() {
        start(ExactFilter.class);
        assertEquals("open", runner.get("/admin/open"));
        assertEquals("open", runner.get("/public/../admin/open"));
        assertEquals("item", runner.get("/items/43"));
        assertEquals(3, service.calls);
    }

    /**
     * 核对 {@code service.calls} 的结果，预期为 {@code 0}。
     *
     * @param path 路径
     */
    @ParameterizedTest
    @ValueSource(strings = {"/admin/secret", "//admin/secret", "/admin/open"})
    void preservesGlobalFilters(String path) {
        start(BlockingFilter.class);
        assertEquals(403, runner.run(new TestRequest(path)).getStatus());
        assertEquals(0, service.calls);
    }

    /**
     * 相关处理委托给 {@code TestRunnerBuilder.builder}。
     *
     * @param filter 过滤器
     */
    private void start(Class<? extends RestFilter> filter) {
        runner = TestRunnerBuilder.builder()
                .provider(
                        PathService.class,
                        service,
                        Collections.singletonMap(RestConstants.EXTENSION_KEY, filter.getName()))
                .build();
    }

    /**
     * 供Triple 协议调用测试使用的 {@code PathService}。可从 {@code secret} 访问这个对象。
     */
    @Mapping("/")
    public interface PathService {
        /**
         * 测试服务的 {@code secret} 契约。调用方接收 {@code String} 类型的结果。
         */
        @Mapping("/admin/secret")
        String secret();

        /**
         * 测试服务的 {@code open} 契约。调用方接收 {@code String} 类型的结果。
         */
        @Mapping("/admin/open")
        String open();

        /**
         * 测试服务的 {@code item} 契约。调用方接收 {@code String} 类型的结果。
         */
        @Mapping("/items/{id}")
        String item();
    }

    /**
     * 测试使用的 {@code PathServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtensionExecutionFilterPathTest.PathService} 作为协作契约。
     */
    public static class PathServiceImpl implements PathService {
        int calls;

        /**
         * 返回路径中使用 {@code "secret"} 作为结果。
         */
        public String secret() {
            calls++;
            return "secret";
        }

        /**
         * 返回路径中使用 {@code "open"} 作为结果。
         */
        public String open() {
            calls++;
            return "open";
        }

        /**
         * 返回路径中使用 {@code "item"} 作为结果。
         */
        public String item() {
            calls++;
            return "item";
        }
    }

    /**
     * 测试使用的 {@code BlockingFilter}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.RestFilter} 作为协作契约。
     */
    public static class BlockingFilter implements RestFilter {
        /**
         * 相关处理委托给 {@code response.setHeader}。
         *
         * @param request 请求
         * @param response 响应
         * @param chain 链
         */
        @Override
        public void doFilter(HttpRequest request, HttpResponse response, FilterChain chain) throws Exception {
            response.setHeader("x-filter-uri", request.uri());
            if ("true".equals(request.header("x-authorized"))) {
                chain.doFilter(request, response);
            } else {
                response.setStatus(403);
                response.setBody("blocked");
            }
        }
    }

    /**
     * 测试使用的 {@code ExactFilter}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtensionExecutionFilterPathTest.BlockingFilter} 作为协作契约。
     */
    public static class ExactFilter extends BlockingFilter {
        @Override
        public String[] getPatterns() {
            return new String[] {"/admin/secret", "/items/42"};
        }
    }

    /**
     * 测试使用的 {@code PrefixFilter}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtensionExecutionFilterPathTest.BlockingFilter} 作为协作契约。
     */
    public static class PrefixFilter extends BlockingFilter {
        @Override
        public String[] getPatterns() {
            return new String[] {"/admin/**"};
        }
    }

    /**
     * 测试使用的 {@code ExcludingFilter}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtensionExecutionFilterPathTest.BlockingFilter} 作为协作契约。
     */
    public static class ExcludingFilter extends BlockingFilter {
        @Override
        public String[] getPatterns() {
            return new String[] {"/admin/**", "!/admin/open"};
        }
    }
}
