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
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.ServerService;
import org.apache.dubbo.rpc.model.ServiceDescriptor;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.when;

/**
 * {@link org.apache.dubbo.rpc.stub.StubProxyFactory} 的测试。
 * 可从 {@code getProxy} 查看测试输入和断言。
 */
class StubProxyFactoryTest {

    /** 测试中创建并持有的 {@code StubProxyFactory} 实例。 */
    private final StubProxyFactory factory = new StubProxyFactory();

    /** 测试替身，用于控制 {@code Invoker} 的返回行为或验证调用。 */
    private final Invoker<MockInterface> invoker2 = Mockito.mock(Invoker.class);

    /**
     * 核对 {@code factory.getProxy(invoker, false)} 的结果，预期为 {@code invoker}。
     */
    @Test
    void getProxy() {
        Invoker<?> invoker = Mockito.mock(Invoker.class);
        URL url = Mockito.mock(URL.class);
        when(invoker.getUrl()).thenReturn(url);
        String service = "SERV_PROX";
        when(url.getServiceInterface()).thenReturn(service);
        StubSuppliers.addSupplier(service, i -> invoker);
        Assertions.assertEquals(invoker, factory.getProxy(invoker));
        Assertions.assertEquals(invoker, factory.getProxy(invoker, false));
    }

    private interface MockInterface {}

    /**
     * 测试使用的 {@code MockStub}，以 {@link org.apache.dubbo.rpc.ServerService} 作为协作契约。
     */
    private class MockStub implements ServerService<MockInterface>, MockInterface {

        /**
         * 读取调用器。
         *
         * @param url 本次操作使用的 URL
         * @return 用于执行目标调用的 Invoker
         */
        @Override
        public Invoker<MockInterface> getInvoker(URL url) {
            return invoker2;
        }

        /**
         * 读取服务描述符。该实现固定返回 {@code null}。
         *
         * @return 服务描述符
         */
        @Override
        public ServiceDescriptor getServiceDescriptor() {
            return null;
        }
    }

    /**
     * 核对 {@code factory.getInvoker(new MockStub(), MockInterface.class, url)} 的结果，预期为 {@code invoker2}。
     */
    @Test
    void getInvoker() {
        URL url = Mockito.mock(URL.class);
        Assertions.assertEquals(invoker2, factory.getInvoker(new MockStub(), MockInterface.class, url));
    }
}
