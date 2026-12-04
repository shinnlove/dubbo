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
package org.apache.dubbo.rpc.protocol.tri.call;

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.protocol.tri.observer.ClientCallToObserverAdapter;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@code Backpressure} 的测试。
 * 可从 {@code testSetOnReadyHandlerStoresLocally} 查看测试输入和断言。
 *
 * Tests for backpressure implementation: isReady() and onReadyHandler.
 */
@Timeout(10) // 10 seconds timeout for all tests to prevent hanging
class BackpressureTest {

    /**
     * 核对 {@code adapter.getOnReadyHandler()} 的结果，预期为 {@code handler}。
     *
     * Test that ClientCallToObserverAdapter stores onReadyHandler locally.
     */
    @Test
    void testSetOnReadyHandlerStoresLocally() {
        MockClientCall mockCall = new MockClientCall();
        ClientCallToObserverAdapter<Object> adapter = new ClientCallToObserverAdapter<>(mockCall, true);

        assertNull(adapter.getOnReadyHandler());

        Runnable handler = () -> {};
        adapter.setOnReadyHandler(handler);

        assertNotNull(adapter.getOnReadyHandler());
        assertEquals(handler, adapter.getOnReadyHandler());
    }

    /**
     * 验证 {@code adapter.isReady()} 为假。
     *
     * Test that isReady() delegates to ClientCall.isReady().
     */
    @Test
    void testIsReadyDelegatesToClientCall() {
        MockClientCall mockCall = new MockClientCall();
        ClientCallToObserverAdapter<Object> adapter = new ClientCallToObserverAdapter<>(mockCall, true);

        mockCall.setReady(true);
        assertTrue(adapter.isReady());

        mockCall.setReady(false);
        assertFalse(adapter.isReady());
    }

    /**
     * 验证 {@code handlerCalled.get()} 为真。
     *
     * Test that ObserverToClientCallListenerAdapter.onReady() triggers the onReadyHandler.
     */
    @Test
    void testOnReadyTriggersHandler() {
        MockClientCall mockCall = new MockClientCall();
        ClientCallToObserverAdapter<Object> adapter = new ClientCallToObserverAdapter<>(mockCall, true);

        AtomicBoolean handlerCalled = new AtomicBoolean(false);
        adapter.setOnReadyHandler(() -> handlerCalled.set(true));

        // Create listener and set request adapter
        MockStreamObserver mockObserver = new MockStreamObserver();
        ObserverToClientCallListenerAdapter listener = new ObserverToClientCallListenerAdapter(mockObserver);
        listener.setRequestAdapter(adapter);

        // Trigger onReady
        listener.onReady();

        assertTrue(handlerCalled.get());
    }

    /**
     * 本用例执行 {@code listener.setRequestAdapter}。同时涉及 {@code listener.onReady}。
     *
     * Test that onReady does nothing when no handler is set.
     */
    @Test
    void testOnReadyWithNoHandler() {
        MockStreamObserver mockObserver = new MockStreamObserver();
        ObserverToClientCallListenerAdapter listener = new ObserverToClientCallListenerAdapter(mockObserver);

        // No adapter set - should not throw
        listener.onReady();

        // Adapter set but no handler - should not throw
        MockClientCall mockCall = new MockClientCall();
        ClientCallToObserverAdapter<Object> adapter = new ClientCallToObserverAdapter<>(mockCall, true);
        listener.setRequestAdapter(adapter);
        listener.onReady();
    }

    /**
     * 核对 {@code triggerCount.get()} 的结果，预期为 {@code 3}。
     *
     * Test that onReadyHandler can be triggered multiple times.
     */
    @Test
    void testOnReadyHandlerMultipleTriggers() {
        MockClientCall mockCall = new MockClientCall();
        ClientCallToObserverAdapter<Object> adapter = new ClientCallToObserverAdapter<>(mockCall, true);

        AtomicInteger triggerCount = new AtomicInteger(0);
        adapter.setOnReadyHandler(triggerCount::incrementAndGet);

        MockStreamObserver mockObserver = new MockStreamObserver();
        ObserverToClientCallListenerAdapter listener = new ObserverToClientCallListenerAdapter(mockObserver);
        listener.setRequestAdapter(adapter);

        // Trigger multiple times
        listener.onReady();
        listener.onReady();
        listener.onReady();

        assertEquals(3, triggerCount.get());
    }

    /**
     * 本用例执行 {@code listener.onReady}。
     *
     * Test ClientCall.Listener.onReady() default implementation.
     */
    @Test
    void testClientCallListenerOnReadyDefault() {
        ClientCall.Listener listener = new ClientCall.Listener() {
            @Override
            public boolean streamingResponse() {
                return true;
            }

            @Override
            public void onStart(ClientCall call) {}

            @Override
            public void onMessage(Object message, int actualContentLength) {}

            @Override
            public void onClose(TriRpcStatus status, Map<String, Object> trailers, boolean isReturnTriException) {}
        };

        // Default implementation should not throw
        listener.onReady();
    }

    /**
     * 验证 {@code mockCall.isAutoRequest()} 为假。
     *
     * Test disableAutoFlowControl delegates to ClientCall.setAutoRequest(false).
     */
    @Test
    void testDisableAutoFlowControl() {
        MockClientCall mockCall = new MockClientCall();
        ClientCallToObserverAdapter<Object> adapter = new ClientCallToObserverAdapter<>(mockCall, true);

        assertTrue(mockCall.isAutoRequest());
        adapter.disableAutoFlowControl();
        assertFalse(mockCall.isAutoRequest());
    }

    /**
     * 验证 {@code mockCall.isAutoRequest()} 为假。
     *
     * Test disableAutoRequestWithInitial delegates to ClientCall.setAutoRequestWithInitial().
     */
    @Test
    void testDisableAutoRequestWithInitial() {
        MockClientCall mockCall = new MockClientCall();
        ClientCallToObserverAdapter<Object> adapter = new ClientCallToObserverAdapter<>(mockCall, true);

        adapter.disableAutoRequestWithInitial(5);
        assertEquals(5, mockCall.getInitialRequest());
        assertFalse(mockCall.isAutoRequest());
    }

    /**
     * 核对 {@code mockCall.getRequestedCount()} 的结果，预期为 {@code 10}。
     *
     * Test request() delegates to ClientCall.request().
     */
    @Test
    void testRequestDelegation() {
        MockClientCall mockCall = new MockClientCall();
        ClientCallToObserverAdapter<Object> adapter = new ClientCallToObserverAdapter<>(mockCall, true);

        adapter.request(10);
        assertEquals(10, mockCall.getRequestedCount());
    }

    /**
     * 验证 {@code listener.streamingResponse()} 为真。
     *
     * Test that ObserverToClientCallListenerAdapter.streamingResponse() returns true.
     */
    @Test
    void testStreamingResponseReturnsTrue() {
        MockStreamObserver mockObserver = new MockStreamObserver();
        ObserverToClientCallListenerAdapter listener = new ObserverToClientCallListenerAdapter(mockObserver);
        assertTrue(listener.streamingResponse());
    }

    /**
     * 验证 {@code onNextCalled.get()} 为真。
     *
     * Test onNext calls delegate.onNext().
     */
    @Test
    void testOnNextCallsDelegate() {
        AtomicBoolean onNextCalled = new AtomicBoolean(false);
        StreamObserver<Object> delegate = new StreamObserver<Object>() {
            @Override
            public void onNext(Object data) {
                onNextCalled.set(true);
            }

            @Override
            public void onError(Throwable throwable) {}

            @Override
            public void onCompleted() {}
        };

        MockClientCall mockCall = new MockClientCall();
        ObserverToClientCallListenerAdapter listener = new ObserverToClientCallListenerAdapter(delegate);
        // Must call onStart first to initialize the call reference
        listener.onStart(mockCall);
        listener.onMessage("test", 4);

        assertTrue(onNextCalled.get());
    }

    /**
     * 验证 {@code onCompletedCalled.get()} 为真。
     *
     * Test onClose with OK status calls delegate.onCompleted().
     */
    @Test
    void testOnCloseWithOkStatus() {
        AtomicBoolean onCompletedCalled = new AtomicBoolean(false);
        StreamObserver<Object> delegate = new StreamObserver<Object>() {
            @Override
            public void onNext(Object data) {}

            @Override
            public void onError(Throwable throwable) {}

            @Override
            public void onCompleted() {
                onCompletedCalled.set(true);
            }
        };

        ObserverToClientCallListenerAdapter listener = new ObserverToClientCallListenerAdapter(delegate);
        listener.onClose(TriRpcStatus.OK, null, false);

        assertTrue(onCompletedCalled.get());
    }

    /**
     * 验证 {@code onErrorCalled.get()} 为真。
     *
     * Test onClose with error status calls delegate.onError().
     */
    @Test
    void testOnCloseWithErrorStatus() {
        AtomicBoolean onErrorCalled = new AtomicBoolean(false);
        StreamObserver<Object> delegate = new StreamObserver<Object>() {
            @Override
            public void onNext(Object data) {}

            @Override
            public void onError(Throwable throwable) {
                onErrorCalled.set(true);
            }

            @Override
            public void onCompleted() {}
        };

        ObserverToClientCallListenerAdapter listener = new ObserverToClientCallListenerAdapter(delegate);
        listener.onClose(TriRpcStatus.INTERNAL.withDescription("error"), null, false);

        assertTrue(onErrorCalled.get());
    }

    /**
     * 测试使用的 {@code MockClientCall}，以 {@link org.apache.dubbo.rpc.protocol.tri.call.ClientCall} 作为协作契约。
     *
     * Mock ClientCall for testing.
     */
    private static class MockClientCall implements ClientCall {
        /** 由 {@link #setReady} 更新，{@link #isReady} 读取。 */
        private boolean ready = true;

        /** 由 {@link #setAutoRequestWithInitial} 更新，{@link #isAutoRequest} 读取。 */
        private boolean autoRequest = true;

        /** 由 {@link #setAutoRequestWithInitial} 更新，{@link #getInitialRequest} 读取。 */
        private int initialRequest = 0;

        /** 由 {@link #request} 更新，{@link #getRequestedCount} 读取。 */
        private int requestedCount = 0;

        /**
         * 将 {@code ready} 保存到字段 {@code ready}。
         */
        public void setReady(boolean ready) {
            this.ready = ready;
        }

        /**
         * 读取初始请求。
         *
         * @return 初始请求
         */
        public int getInitialRequest() {
            return initialRequest;
        }

        /**
         * 返回字段 {@code requestedCount}。
         */
        public int getRequestedCount() {
            return requestedCount;
        }

        /**
         * 返回字段 {@code ready}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean isReady() {
            return ready;
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        @Override
        public void cancelByLocal(Throwable t) {}

        /**
         * 将 {@code messageNumber} 保存到字段 {@code requestedCount}。
         *
         * @param messageNumber 消息数值
         */
        @Override
        public void request(int messageNumber) {
            this.requestedCount = messageNumber;
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param message 消息
         */
        @Override
        public void sendMessage(Object message) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param metadata 元数据
         * @param responseListener 响应监听器
         */
        @Override
        public void start(org.apache.dubbo.rpc.protocol.tri.RequestMetadata metadata, Listener responseListener) {
            // No-op for mock
        }

        /**
         * 返回字段 {@code autoRequest}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean isAutoRequest() {
            return autoRequest;
        }

        @Override
        public void setAutoRequestWithInitial(int initialRequest) {
            this.initialRequest = initialRequest;
            this.autoRequest = false;
        }

        /**
         * 将 {@code autoRequest} 保存到字段 {@code autoRequest}。
         */
        @Override
        public void setAutoRequest(boolean autoRequest) {
            this.autoRequest = autoRequest;
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        @Override
        public void halfClose() {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        @Override
        public void setCompression(String compression) {}
    }

    /**
     * 测试使用的 {@code MockStreamObserver}，以 {@link org.apache.dubbo.common.stream.StreamObserver} 作为协作契约。
     *
     * Mock StreamObserver for testing.
     */
    private static class MockStreamObserver implements StreamObserver<Object> {
        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param data 数据
         */
        @Override
        public void onNext(Object data) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param throwable 异常对象
         */
        @Override
        public void onError(Throwable throwable) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        @Override
        public void onCompleted() {}
    }
}
