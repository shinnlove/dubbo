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
package org.apache.dubbo.rpc.cluster.diagnostics;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.diagnostics.DiagnosticMetric;
import org.apache.dubbo.common.diagnostics.DiagnosticRecorder;
import org.apache.dubbo.common.diagnostics.DiagnosticSpan;
import org.apache.dubbo.common.utils.Holder;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.AsyncRpcResult;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.cluster.SingleRouterChain;
import org.apache.dubbo.rpc.cluster.directory.DirectoryDiagnostics;
import org.apache.dubbo.rpc.cluster.router.RouterSnapshotNode;
import org.apache.dubbo.rpc.cluster.router.RouterSnapshotSwitcher;
import org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter;
import org.apache.dubbo.rpc.cluster.router.state.BitList;
import org.apache.dubbo.rpc.cluster.support.FailoverClusterInvoker;
import org.apache.dubbo.rpc.diagnostics.DiagnosticInvoker;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@code InvocationDiagnostics} 的测试。
 * 可从 {@code retryKeepsOneLogicalCallAndSeparateAttemptIdentifiers} 查看测试输入和断言。
 */
class InvocationDiagnosticsTest {
    /** 测试中创建并持有的 {@code FrameworkModel} 实例。 */
    private final FrameworkModel framework = new FrameworkModel();

    /** 测试使用的应用。 */
    private final ApplicationModel application = framework.newApplication();

    /** 测试场景使用的端点及参数。 */
    private final URL url =
            URL.valueOf("dubbo://localhost:20880/Demo?retries=1").setScopeModel(application.getDefaultModule());

    /**
     * 用例结束后调用 {@code RpcContext.removeContext}，完成测试清理。
     */
    @AfterEach
    void cleanup() {
        RpcContext.removeContext();
        framework.destroy();
    }

    /**
     * 核对 {@code complete.get("diagnosticId")} 的结果，预期为 {@code invocation.getAttachment(RpcDiagnostics.CALL_ID)}。
     */
    @Test
    void retryKeepsOneLogicalCallAndSeparateAttemptIdentifiers() {
        RpcInvocation invocation = invocation();
        Invoker<Object> provider = provider(url);
        when(provider.invoke(invocation))
                .thenThrow(new RpcException(RpcException.NETWORK_EXCEPTION, "disconnect"))
                .thenReturn(AsyncRpcResult.newDefaultAsyncResult("ok", invocation));
        Result result = new FailoverClusterInvoker<>(directory(Collections.singletonList(provider))).invoke(invocation);
        assertEquals("ok", result.getValue());
        List<Map<String, Object>> events = events();
        Map<?, ?> complete = details(event(events, "call.complete"));
        assertEquals("2", complete.get("attempts"));
        assertEquals("true", complete.get("recoveredAfterRetry"));
        assertEquals("NETWORK", event(events, "attempt.complete").get("reason"));
        assertEquals(invocation.getAttachment(RpcDiagnostics.CALL_ID), complete.get("diagnosticId"));
        assertFalse(invocation.getAttachment(RpcDiagnostics.ATTEMPT_ID).equals(complete.get("diagnosticId")));
    }

    /**
     * 核对 {@code details(complete).get("attempts")} 的结果，预期为 {@code "0"}。
     */
    @Test
    void missingAddressRecordsEvidenceEvenWithNoPhysicalAttempt() {
        RpcInvocation invocation = invocation();
        assertThrows(RpcException.class, () -> new FailoverClusterInvoker<>(directory(Collections.emptyList()))
                .invoke(invocation));
        Map<String, Object> complete = event(events(), "call.complete");
        assertEquals("NO_ADDRESS", complete.get("reason"));
        assertEquals("0", details(complete).get("attempts"));
    }

    /**
     * 核对 {@code event(events(), "call.complete").get("reason")} 的结果，预期为 {@code "FORBIDDEN"}。
     */
    @Test
    void forbiddenInvocationPreservesTheExceptionAndDoesNotIncrementNoAddressFailures() {
        RpcInvocation invocation = invocation();
        RpcException failure = new RpcException(RpcException.FORBIDDEN_EXCEPTION, "policy denied");
        Invoker<Object> provider = provider(url);
        when(provider.invoke(invocation)).thenThrow(failure);
        assertSame(failure, assertThrows(RpcException.class, () -> new DiagnosticInvoker<>(provider, "consumer")
                .invoke(invocation)));
        assertEquals("FORBIDDEN", event(events(), "call.complete").get("reason"));
        assertEquals(
                0,
                DiagnosticRecorder.get(application)
                        .counter(DiagnosticMetric.CALL_NO_ADDRESS)
                        .intValue());
    }

    /**
     * 核对 {@code details(event(events(), "call.complete")).get("attempts")} 的结果，预期为 {@code "1"}。
     */
    @Test
    void asynchronousFailureCompletesTheDiagnosticOnlyWhenTheFutureCompletes() throws Exception {
        RpcInvocation invocation = invocation();
        CompletableFuture<AppResponse> response = new CompletableFuture<>();
        Invoker<Object> provider = provider(url);
        when(provider.invoke(invocation)).thenReturn(new AsyncRpcResult(response, invocation));
        Result result = new FailoverClusterInvoker<>(directory(Collections.singletonList(provider))).invoke(invocation);
        assertTrue(events().isEmpty());
        response.completeExceptionally(new RpcException(RpcException.TIMEOUT_EXCEPTION, "wait timeout"));
        assertThrows(Exception.class, () -> result.get(1, TimeUnit.SECONDS));
        assertEquals("TIMEOUT", event(events(), "call.complete").get("reason"));
        assertEquals("1", details(event(events(), "call.complete")).get("attempts"));
    }

    /**
     * 核对 {@code details(event(events(), "call.complete")).get("side")} 的结果，预期为 {@code "provider"}。
     */
    @Test
    void providerFailuresBeforeBusinessInvocationPreserveTheOriginalException() {
        RpcInvocation invocation = invocation();
        invocation.setAttachment(RpcDiagnostics.CALL_ID, "call-client");
        Invoker<Object> provider = provider(url);
        RpcException failure = new RpcException(RpcException.FORBIDDEN_EXCEPTION, "filter rejected request");
        when(provider.invoke(invocation)).thenThrow(failure);
        assertSame(failure, assertThrows(RpcException.class, () -> new DiagnosticInvoker<>(provider, "provider")
                .invoke(invocation)));
        assertEquals("call-client", details(event(events(), "call.complete")).get("parentCallId"));
        assertEquals("provider", details(event(events(), "call.complete")).get("side"));
    }

    /**
     * 核对 {@code event(events(), "call.complete").get("reason")} 的结果，预期为 {@code "TIMEOUT"}。
     */
    @Test
    void streamInitializationDefersLogicalCompletionUntilStreamTerminates() {
        RpcInvocation invocation = invocation();
        RpcDiagnostics.Call call = RpcDiagnostics.start(url, invocation, "consumer");
        DiagnosticSpan attempt = RpcDiagnostics.beginAttempt(url, invocation);
        RpcDiagnostics.streamOpened(attempt);
        call.complete(null);
        assertTrue(events().isEmpty());
        assertEquals(
                0,
                DiagnosticRecorder.get(application)
                        .counter(DiagnosticMetric.CONSUMER_CALL_SUCCESS)
                        .longValue());
        RpcDiagnostics.streamCompleted(attempt, new RpcException(RpcException.TIMEOUT_EXCEPTION, "stream deadline"));
        assertEquals("TIMEOUT", event(events(), "call.complete").get("reason"));
        RpcDiagnostics.streamCompleted(attempt, null);
        assertEquals(
                1,
                DiagnosticRecorder.get(application)
                        .counter(DiagnosticMetric.CONSUMER_CALL_FAILURE)
                        .longValue());
    }

    /**
     * 核对 {@code second.get("private")} 的结果，预期为 {@code null}。
     */
    @Test
    void concurrentAttemptsCopyMutableContextAndShareOnlyTheLogicalCall() {
        RpcInvocation invocation = invocation();
        RpcDiagnostics.start(url, invocation, "consumer");
        Invocation first = RpcDiagnostics.copyForAttempt(invocation);
        Invocation second = RpcDiagnostics.copyForAttempt(invocation);
        DiagnosticSpan attempt1 = RpcDiagnostics.beginAttempt(url, first);
        DiagnosticSpan attempt2 = RpcDiagnostics.beginAttempt(url, second);
        assertSame(RpcDiagnostics.call(first), RpcDiagnostics.call(second));
        assertFalse(attempt1.getId().equals(attempt2.getId()));
        assertEquals(attempt1.getId(), first.getAttachment(RpcDiagnostics.ATTEMPT_ID));
        assertEquals(attempt2.getId(), second.getAttachment(RpcDiagnostics.ATTEMPT_ID));
        assertEquals(null, invocation.getAttachment(RpcDiagnostics.ATTEMPT_ID));
        first.put("private", "first");
        assertEquals(null, second.get("private"));
    }

    /**
     * 核对 {@code details(event(events(), "call.complete")).get("firstZero")} 的结果，预期为 {@code "ZeroRouter"}。
     */
    @Test
    void emptyRouteIsExecutedOnceAndIdentifiesTheRouterThatRemovedAllCandidates() {
        RpcInvocation invocation = invocation();
        RpcDiagnostics.Call call = RpcDiagnostics.start(url, invocation, "consumer");
        ZeroRouter router = new ZeroRouter(url);
        BitList<Invoker<Object>> candidates = new BitList<>(Collections.singletonList(provider(url)));
        SingleRouterChain<Object> chain = new SingleRouterChain<>(
                Collections.emptyList(), Collections.singletonList(router), true, mock(RouterSnapshotSwitcher.class));
        chain.setInvokers(candidates);
        assertTrue(chain.route(url, candidates.clone(), invocation).isEmpty());
        assertEquals(1, router.executions);
        call.complete(new RpcException(RpcException.NO_INVOKER_AVAILABLE_AFTER_FILTER, "no address after route"));
        assertEquals("ZeroRouter", details(event(events(), "call.complete")).get("firstZero"));
    }

    /**
     * 核对 {@code ((Map<?, ?>) received.get("details")).get("explicitEmpty")} 的结果，预期为 {@code "true"}。
     */
    @Test
    void rejectedAddressVersionDoesNotBecomeTheAppliedVersionWhenCacheIsReused() {
        DirectoryDiagnostics directory = new DirectoryDiagnostics(url, url);
        long first = directory.received(Collections.singletonList(url), "interface");
        directory.applied(first, 2, 2, 0, 0, "ADDRESS_UPDATE");
        directory.received(Collections.singletonList(url.setProtocol("empty")), "interface");
        directory.rejected("EMPTY_PROTECTION_USING_CACHE", 0);
        directory.applied(directory.getCandidateVersion(), 2, 2, 0, 0, "CACHE_REUSE");
        assertEquals(2, directory.getReceivedVersion());
        assertEquals(1, directory.getAppliedVersion());
        Map<?, ?> snapshot = DiagnosticRecorder.get(application).snapshot("Demo", directory.getId(), 0, 64);
        List<?> states = (List<?>) snapshot.get("states");
        assertEquals(2, states.size());
        assertTrue(states.stream()
                .anyMatch(state -> ((Map<?, ?>) state).get("outcome").equals("rejected")));
        Map<?, ?> applied = (Map<?, ?>) states.stream()
                .filter(state -> ((Map<?, ?>) state).get("stage").equals("applied"))
                .findFirst()
                .get();
        assertEquals("dubbo://localhost:20880", ((Map<?, ?>) applied.get("details")).get("addressSample"));
        Map<?, ?> received = (Map<?, ?>) states.stream()
                .filter(state -> ((Map<?, ?>) state).get("outcome").equals("rejected"))
                .findFirst()
                .get();
        assertEquals("true", ((Map<?, ?>) received.get("details")).get("explicitEmpty"));
    }

    /**
     * 验证 {@code events().isEmpty()} 为真。
     */
    @Test
    void disablingDiagnosticsKeepsInvocationAndAttachmentsUntouched() {
        DiagnosticRecorder.get(application).configure(key -> key.equals("dubbo.diagnostics.enabled") ? "false" : null);
        RpcInvocation invocation = invocation();
        Invoker<Object> provider = provider(url);
        when(provider.invoke(invocation)).thenReturn(AsyncRpcResult.newDefaultAsyncResult("ok", invocation));
        assertEquals(
                "ok",
                new FailoverClusterInvoker<>(directory(Collections.singletonList(provider)))
                        .invoke(invocation)
                        .getValue());
        assertEquals(null, invocation.getAttachment(RpcDiagnostics.CALL_ID));
        assertTrue(events().isEmpty());
    }

    /**
     * 新建并返回 {@code RpcInvocation}。
     */
    private RpcInvocation invocation() {
        return new RpcInvocation("hello", "Demo", "Demo", new Class<?>[0], new Object[0]);
    }

    /**
     * 相关处理委托给 {@code invoker.getUrl}。
     *
     * @param url 本次操作使用的 URL
     * @return 供上层发起调用的 Invoker
     */
    @SuppressWarnings("unchecked")
    private Invoker<Object> provider(URL url) {
        Invoker<Object> invoker = mock(Invoker.class);
        when(invoker.getUrl()).thenReturn(url);
        when(invoker.getInterface()).thenReturn(Object.class);
        when(invoker.isAvailable()).thenReturn(true);
        return invoker;
    }

    /**
     * 相关处理委托给 {@code directory.getUrl}。
     *
     * @return 服务地址目录
     */
    @SuppressWarnings("unchecked")
    private Directory<Object> directory(List<Invoker<Object>> providers) {
        Directory<Object> directory = mock(Directory.class);
        when(directory.getUrl()).thenReturn(url);
        when(directory.getConsumerUrl()).thenReturn(url);
        when(directory.getInterface()).thenReturn(Object.class);
        when(directory.list(any())).thenReturn(providers);
        return directory;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> events() {
        return (List<Map<String, Object>>)
                DiagnosticRecorder.get(application).snapshot("", "", 0, 256).get("events");
    }

    /**
     * 相关处理委托给 {@code events.stream}。
     *
     * @param events 事件集合
     */
    private Map<String, Object> event(List<Map<String, Object>> events, String stage) {
        return events.stream()
                .filter(event -> stage.equals(event.get("stage")))
                .findFirst()
                .orElseThrow(AssertionError::new);
    }

    /**
     * 返回路径中使用 {@code (Map<?, ?>) event.get("details")} 作为结果。
     *
     * @param event 事件
     */
    private Map<?, ?> details(Map<String, Object> event) {
        return (Map<?, ?>) event.get("details");
    }

    /**
     * 测试使用的 {@code ZeroRouter}，以 {@link org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter} 作为协作契约。
     */
    private static class ZeroRouter extends AbstractStateRouter<Object> {
        private int executions;

        /**
         * 将 {@code url} 传给父类构造器。
         *
         * @param url 本次操作使用的 URL
         */
        private ZeroRouter(URL url) {
            super(url);
        }

        /**
         * 相关处理委托给 {@code BitList.emptyList}。
         */
        @Override
        protected BitList<Invoker<Object>> doRoute(
                BitList<Invoker<Object>> invokers,
                URL url,
                Invocation invocation,
                boolean print,
                Holder<RouterSnapshotNode<Object>> node,
                Holder<String> message) {
            executions++;
            return BitList.emptyList();
        }
    }
}
