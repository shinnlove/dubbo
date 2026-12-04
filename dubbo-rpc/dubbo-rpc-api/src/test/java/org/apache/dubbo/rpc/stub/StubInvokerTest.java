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
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.support.DemoService;
import org.apache.dubbo.rpc.support.DemoServiceImpl;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiConsumer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.rpc.stub.StubInvoker} 的测试。
 * 可从 {@code getUrl} 查看测试输入和断言。
 */
class StubInvokerTest {

    /** 测试场景使用的端点及参数。 */
    private final URL url = URL.valueOf("tri://0.0.0.0:50051/" + DemoService.class.getName());

    /** 测试使用的方法名。 */
    private final String methodName = "sayHello";

    private final BiConsumer<String, StreamObserver<String>> func = (a, o) -> {
        o.onNext("hello," + a);
        o.onCompleted();
    };

    /** 测试使用的方法映射表。 */
    private final Map<String, StubMethodHandler<?, ?>> methodMap =
            Collections.singletonMap(methodName, new UnaryStubMethodHandler<>(func));

    /** 测试使用的调用器。 */
    private final StubInvoker<DemoService> invoker =
            new StubInvoker<>(new DemoServiceImpl(), url, DemoService.class, methodMap);

    /**
     * 核对 {@code invoker.getUrl()} 的结果，预期为 {@code url}。
     */
    @Test
    void getUrl() {
        Assertions.assertEquals(url, invoker.getUrl());
    }

    /**
     * 验证 {@code invoker.isAvailable()} 为真。
     */
    @Test
    void isAvailable() {
        Assertions.assertTrue(invoker.isAvailable());
    }

    /**
     * 本用例执行 {@code invoker.destroy}。
     */
    @Test
    void destroy() {
        invoker.destroy();
    }

    /**
     * 核对 {@code invoker.getInterface()} 的结果，预期为 {@code DemoService.class}。
     */
    @Test
    void getInterface() {
        Assertions.assertEquals(DemoService.class, invoker.getInterface());
    }

    /**
     * 核对 {@code value} 的结果，预期为 {@code "hello,test"}。
     */
    @Test
    void invoke() {
        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName(methodName);
        invocation.setArguments(new Object[] {"test"});
        Result result = invoker.invoke(invocation);
        Object value = result.getValue();
        Assertions.assertEquals("hello,test", value);
    }
}
