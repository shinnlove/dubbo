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
package org.apache.dubbo.rpc.stub;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.model.ConsumerModel;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.ServiceDescriptor;
import org.apache.dubbo.rpc.protocol.tri.support.IGreeter;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * {@link org.apache.dubbo.rpc.stub.StubInvocationUtil} 的测试。
 * 可从 {@code unaryCall} 查看测试输入和断言。
 */
class StubInvocationUtilTest {
    /** 由 {@link #init} 更新，{@link #createMockInvoker} 读取。 */
    private Invoker<IGreeter> invoker;

    /** 由 {@link #init} 更新，{@link #createMockMethodDescriptor} 读取。 */
    private MethodDescriptor method;

    /** 测试使用的请求。 */
    private String request = "request";

    /** 测试使用的响应。 */
    private String response = "response";

    /** 由 {@link #init} 更新，{@link #createMockResult} 读取。 */
    private Result result;

    /**
     * 创建降级模拟调用器。相关处理委托给 {@code invoker.getUrl}。
     *
     * @param url 本次操作使用的 URL
     * @return 供上层发起调用的 Invoker
     */
    private Invoker<IGreeter> createMockInvoker(URL url) {
        Invoker<IGreeter> invoker = Mockito.mock(Invoker.class);
        when(invoker.getUrl()).thenReturn(url);
        when(invoker.getInterface()).thenReturn(IGreeter.class);
        return invoker;
    }

    /**
     * 创建降级模拟URL。相关处理委托给 {@code url.getServiceModel}。
     *
     * @param consumerModel 消费者模型
     * @return 本次操作得到的 URL
     */
    private URL createMockURL(ConsumerModel consumerModel) {
        URL url = Mockito.mock(URL.class);
        when(url.getServiceModel()).thenReturn(consumerModel);
        when(url.getServiceInterface()).thenReturn(IGreeter.class.getName());
        when(url.getProtocolServiceKey()).thenReturn(IGreeter.class.getName());
        return url;
    }

    /**
     * 创建降级模拟消费者模型。相关处理委托给 {@code consumerModel.getServiceModel}。
     *
     * @param serviceDescriptor 服务描述符
     */
    private ConsumerModel createMockConsumerModel(ServiceDescriptor serviceDescriptor) {
        ConsumerModel consumerModel = Mockito.mock(ConsumerModel.class);
        when(consumerModel.getServiceModel()).thenReturn(serviceDescriptor);
        return consumerModel;
    }

    /**
     * 创建降级模拟结果。相关处理委托给 {@code result.recreate}。
     *
     * @param response 响应
     * @return 此次调用的 Dubbo 结果
     */
    private Result createMockResult(String response) throws Throwable {
        Result result = Mockito.mock(Result.class);
        when(result.recreate()).thenReturn(response);
        return result;
    }

    /**
     * 创建降级模拟方法描述符。相关处理委托给 {@code method.getParameterClasses}。
     */
    private MethodDescriptor createMockMethodDescriptor() {
        MethodDescriptor method = Mockito.mock(MethodDescriptor.class);
        when(method.getParameterClasses()).thenReturn(new Class[] {String.class});
        when(method.getMethodName()).thenReturn("sayHello");
        return method;
    }

    /**
     * 执行用例前调用 {@code createMockConsumerModel}，准备测试环境。
     */
    @BeforeEach
    void init() throws Throwable {
        ServiceDescriptor serviceDescriptor = Mockito.mock(ServiceDescriptor.class);
        ConsumerModel consumerModel = createMockConsumerModel(serviceDescriptor);
        URL url = createMockURL(consumerModel);
        invoker = createMockInvoker(url);
        result = createMockResult("response");
        method = createMockMethodDescriptor();
    }

    /**
     * 核对 {@code ret} 的结果，预期为 {@code response}。
     */
    @Test
    void unaryCall() {
        when(invoker.invoke(any(Invocation.class))).thenReturn(result);
        Object ret = StubInvocationUtil.unaryCall(invoker, method, request);
        Assertions.assertEquals(response, ret);
    }

    /**
     * 本用例执行 {@code invoker.invoke}。
     */
    @Test
    void unaryCall2() {
        when(invoker.invoke(any(Invocation.class)))
                .thenThrow(new RuntimeException("a"))
                .thenThrow(new Error("b"));
        try {
            StubInvocationUtil.unaryCall(invoker, method, request);
            fail();
        } catch (Throwable t) {
            // pass
        }
        try {
            StubInvocationUtil.unaryCall(invoker, method, request);
            fail();
        } catch (Throwable t) {
            // pass
        }
    }

    /**
     * 核对 {@code atomicReference.get()} 的结果，预期为 {@code response}。
     */
    @Test
    void testUnaryCall() throws Throwable {
        when(invoker.invoke(any(Invocation.class))).then(invocationOnMock -> result);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Object> atomicReference = new AtomicReference<>();
        StreamObserver<Object> responseObserver = new StreamObserver<Object>() {
            @Override
            public void onNext(Object data) {
                atomicReference.set(data);
            }

            @Override
            public void onError(Throwable throwable) {}

            @Override
            public void onCompleted() {
                latch.countDown();
            }
        };
        StubInvocationUtil.unaryCall(invoker, method, request, responseObserver);
        latch.await(1, TimeUnit.SECONDS);
        Assertions.assertEquals(response, atomicReference.get());
    }

    /**
     * 验证 {@code latch.await(1, TimeUnit.SECONDS)} 为真。
     */
    @Test
    void biOrClientStreamCall() throws InterruptedException {
        when(invoker.invoke(any(Invocation.class))).then(invocationOnMock -> {
            Invocation invocation = (Invocation) invocationOnMock.getArguments()[0];
            StreamObserver<Object> observer =
                    (StreamObserver<Object>) invocation.getArguments()[0];
            observer.onNext(response);
            observer.onCompleted();
            when(result.recreate()).then(invocationOnMock1 -> new StreamObserver<Object>() {
                @Override
                public void onNext(Object data) {
                    observer.onNext(data);
                }

                @Override
                public void onError(Throwable throwable) {}

                @Override
                public void onCompleted() {
                    observer.onCompleted();
                }
            });
            return result;
        });
        CountDownLatch latch = new CountDownLatch(11);
        StreamObserver<Object> responseObserver = new StreamObserver<Object>() {
            @Override
            public void onNext(Object data) {
                latch.countDown();
            }

            @Override
            public void onError(Throwable throwable) {}

            @Override
            public void onCompleted() {
                latch.countDown();
            }
        };
        StreamObserver<Object> observer = StubInvocationUtil.biOrClientStreamCall(invoker, method, responseObserver);
        for (int i = 0; i < 10; i++) {
            observer.onNext(request);
        }
        observer.onCompleted();
        Assertions.assertTrue(latch.await(1, TimeUnit.SECONDS));
    }

    /**
     * 验证 {@code latch.await(1, TimeUnit.SECONDS)} 为真。
     */
    @Test
    void serverStreamCall() throws InterruptedException {
        when(invoker.invoke(any(Invocation.class))).then(invocationOnMock -> {
            Invocation invocation = (Invocation) invocationOnMock.getArguments()[0];
            StreamObserver<Object> observer =
                    (StreamObserver<Object>) invocation.getArguments()[1];
            for (int i = 0; i < 10; i++) {
                observer.onNext(response);
            }
            observer.onCompleted();
            return result;
        });
        CountDownLatch latch = new CountDownLatch(11);
        StreamObserver<Object> responseObserver = new StreamObserver<Object>() {
            @Override
            public void onNext(Object data) {
                latch.countDown();
            }

            @Override
            public void onError(Throwable throwable) {}

            @Override
            public void onCompleted() {
                latch.countDown();
            }
        };
        StubInvocationUtil.serverStreamCall(invoker, method, request, responseObserver);
        Assertions.assertTrue(latch.await(1, TimeUnit.SECONDS));
    }
}
