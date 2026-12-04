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
package org.apache.dubbo.rpc.filter;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.support.DemoService;
import org.apache.dubbo.rpc.support.MockInvocation;
import org.apache.dubbo.rpc.support.MyInvoker;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * {@link org.apache.dubbo.rpc.filter.ContextFilter} 的测试。
 * 可从 {@code testSetContext} 查看测试输入和断言。
 *
 * ContextFilterTest.java
 * TODO need to enhance assertion
 */
class ContextFilterTest {

    /** 测试中创建并持有的 {@code Filter} 实例。 */
    Filter contextFilter = new ContextFilter(ApplicationModel.defaultModel());

    /** 由 {@link #testSetContext} 更新的状态。 */
    Invoker<DemoService> invoker;

    /** 由 {@link #testSetContext} 更新的状态。 */
    Invocation invocation;

    /**
     * 验证 {@code RpcContext.getServiceContext().getInvoker()} 有值。
     */
    @SuppressWarnings("unchecked")
    @Test
    void testSetContext() {
        invocation = mock(Invocation.class);
        given(invocation.getMethodName()).willReturn("$enumlength");
        given(invocation.getParameterTypes()).willReturn(new Class<?>[] {Enum.class});
        given(invocation.getArguments()).willReturn(new Object[] {"hello"});
        given(invocation.getObjectAttachments()).willReturn(null);

        invoker = mock(Invoker.class);
        given(invoker.isAvailable()).willReturn(true);
        given(invoker.getInterface()).willReturn(DemoService.class);
        AppResponse result = new AppResponse();
        result.setValue("High");
        given(invoker.invoke(invocation)).willReturn(result);
        URL url = URL.valueOf("test://test:11/test?group=dubbo&version=1.1");
        given(invoker.getUrl()).willReturn(url);

        contextFilter.invoke(invoker, invocation);
        assertNotNull(RpcContext.getServiceContext().getInvoker());
    }

    /**
     * 验证 {@code RpcContext.getServiceContext().getInvoker()} 有值。
     */
    @Test
    void testWithAttachments() {
        URL url = URL.valueOf("test://test:11/test?group=dubbo&version=1.1");
        Invoker<DemoService> invoker = new MyInvoker<DemoService>(url);
        Invocation invocation = new MockInvocation();
        Result result = contextFilter.invoke(invoker, invocation);
        assertNotNull(RpcContext.getServiceContext().getInvoker());
    }
}
