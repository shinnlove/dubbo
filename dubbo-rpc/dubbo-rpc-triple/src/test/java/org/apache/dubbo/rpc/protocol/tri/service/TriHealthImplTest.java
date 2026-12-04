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
package org.apache.dubbo.rpc.protocol.tri.service;

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.IdentityHashMap;

import io.grpc.health.v1.HealthCheckRequest;
import io.grpc.health.v1.HealthCheckResponse;
import io.grpc.health.v1.HealthCheckResponse.ServingStatus;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.rpc.protocol.tri.service.TriHealthImpl} 的测试。
 * 可从 {@code testCheck} 查看测试输入和断言。
 *
 * {@link TriHealthImpl}
 */
class TriHealthImplTest {

    /**
     * 验证该场景会抛出 {@code RpcException.class} 对应的异常。
     */
    @Test
    void testCheck() {
        TriHealthImpl triHealth = new TriHealthImpl();

        HealthCheckRequest request = HealthCheckRequest.newBuilder().build();
        HealthCheckResponse response = triHealth.check(request);
        Assertions.assertEquals(response.getStatus(), HealthCheckResponse.ServingStatus.SERVING);

        HealthCheckRequest badRequest =
                HealthCheckRequest.newBuilder().setService("test").build();
        Assertions.assertThrows(RpcException.class, () -> triHealth.check(badRequest));
    }

    /**
     * 验证 {@code watches.isEmpty()} 为真。
     */
    @Test
    void testWatch() throws Exception {
        TriHealthImpl triHealth = new TriHealthImpl();

        HealthCheckRequest request =
                HealthCheckRequest.newBuilder().setService("testWatch").build();
        triHealth.setStatus(request.getService(), ServingStatus.SERVING);
        StreamObserver<HealthCheckResponse> streamObserver = new MockStreamObserver();

        RpcContext.removeCancellationContext();
        // test watch
        triHealth.watch(request, streamObserver);
        Assertions.assertNotNull(RpcContext.getCancellationContext().getListeners());
        HashMap<String, IdentityHashMap<StreamObserver<HealthCheckResponse>, Boolean>> watches = getWatches(triHealth);
        Assertions.assertTrue(watches.containsKey(request.getService()));
        Assertions.assertTrue(watches.get(request.getService()).containsKey(streamObserver));
        Assertions.assertTrue(watches.get(request.getService()).get(streamObserver));
        MockStreamObserver mockStreamObserver = (MockStreamObserver) streamObserver;
        Assertions.assertEquals(mockStreamObserver.getCount(), 1);
        Assertions.assertEquals(
                mockStreamObserver.getResponse().getStatus(), HealthCheckResponse.ServingStatus.SERVING);

        // test setStatus
        triHealth.setStatus(request.getService(), HealthCheckResponse.ServingStatus.SERVICE_UNKNOWN);
        Assertions.assertEquals(mockStreamObserver.getCount(), 2);
        Assertions.assertEquals(
                mockStreamObserver.getResponse().getStatus(), HealthCheckResponse.ServingStatus.SERVICE_UNKNOWN);

        triHealth.enterTerminalState();
        Assertions.assertEquals(mockStreamObserver.getCount(), 3);
        Assertions.assertEquals(
                mockStreamObserver.getResponse().getStatus(), HealthCheckResponse.ServingStatus.NOT_SERVING);

        // test clearStatus
        turnOffTerminal(triHealth);
        triHealth.clearStatus(request.getService());
        Assertions.assertEquals(mockStreamObserver.getCount(), 4);
        Assertions.assertEquals(
                mockStreamObserver.getResponse().getStatus(), HealthCheckResponse.ServingStatus.SERVICE_UNKNOWN);

        // test listener
        RpcContext.getCancellationContext().close();
        Assertions.assertTrue(watches.isEmpty());
    }

    /**
     * 相关处理委托给 {@code terminalField.setAccessible}。
     */
    private void turnOffTerminal(TriHealthImpl triHealth) throws NoSuchFieldException, IllegalAccessException {
        Field terminalField = triHealth.getClass().getDeclaredField("terminal");
        terminalField.setAccessible(true);
        terminalField.set(triHealth, false);
    }

    /**
     * 相关处理委托给 {@code watchersField.setAccessible}。
     */
    private HashMap<String, IdentityHashMap<StreamObserver<HealthCheckResponse>, Boolean>> getWatches(
            TriHealthImpl triHealth) throws Exception {
        Field watchersField = triHealth.getClass().getDeclaredField("watchers");
        watchersField.setAccessible(true);
        HashMap<String, IdentityHashMap<StreamObserver<HealthCheckResponse>, Boolean>> watches =
                (HashMap<String, IdentityHashMap<StreamObserver<HealthCheckResponse>, Boolean>>)
                        watchersField.get(triHealth);
        return watches;
    }

    /**
     * 测试使用的 {@code MockStreamObserver}，以 {@link org.apache.dubbo.common.stream.StreamObserver} 作为协作契约。
     */
    class MockStreamObserver implements StreamObserver<HealthCheckResponse> {

        /** 保存 {@link #getCount} 返回的值。 */
        private int count = 0;

        /** 由 {@link #onNext} 更新，{@link #getResponse} 读取。 */
        private HealthCheckResponse response;

        /**
         * 将 {@code data} 保存到字段 {@code response}。
         *
         * @param data 数据
         */
        @Override
        public void onNext(HealthCheckResponse data) {
            count++;
            response = data;
        }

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

        /**
         * 读取数量。
         *
         * @return 数量
         */
        public int getCount() {
            return count;
        }

        /**
         * 读取响应。
         *
         * @return 响应
         */
        public HealthCheckResponse getResponse() {
            return response;
        }
    }
}
