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
package org.apache.dubbo.rpc.cluster.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.cluster.filter.DemoService;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * {@code FailSafeClusterInvoker} 的测试。
 * 可从 {@code testInvokeException} 查看测试输入和断言。
 *
 * FailfastClusterInvokerTest
 *
 */
@SuppressWarnings("unchecked")
class FailSafeClusterInvokerTest {
    /** 测试使用的候选调用器集合。 */
    List<Invoker<DemoService>> invokers = new ArrayList<Invoker<DemoService>>();

    /** 测试场景使用的端点及参数。 */
    URL url = URL.valueOf("test://test:11/test");

    /** 测试替身，用于控制 {@code Invoker} 的返回行为或验证调用。 */
    Invoker<DemoService> invoker = mock(Invoker.class);

    /** 测试中创建并持有的 {@code RpcInvocation} 实例。 */
    RpcInvocation invocation = new RpcInvocation();

    /** 由 {@link #setUp} 更新的状态。 */
    Directory<DemoService> dic;

    /** 测试中创建并持有的 {@code Result} 实例。 */
    Result result = new AppResponse();

    /**
     * 执行用例前调用 {@code RpcContext.removeServiceContext}，准备测试环境。
     *
     * @throws java.lang.Exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        RpcContext.removeServiceContext();

        dic = mock(Directory.class);

        given(dic.getUrl()).willReturn(url);
        given(dic.getConsumerUrl()).willReturn(url);
        given(dic.list(invocation)).willReturn(invokers);
        given(dic.getInterface()).willReturn(DemoService.class);
        invocation.setMethodName("method1");

        invokers.add(invoker);
    }

    /**
     * 通过 {@code invoker} 委托执行调用。
     */
    private void resetInvokerToException() {
        given(invoker.invoke(invocation)).willThrow(new RuntimeException());
        given(invoker.getUrl()).willReturn(url);
        given(invoker.getInterface()).willReturn(DemoService.class);
    }

    /**
     * 通过 {@code invoker} 委托执行调用。
     */
    private void resetInvokerToNoException() {
        given(invoker.invoke(invocation)).willReturn(result);
        given(invoker.getUrl()).willReturn(url);
        given(invoker.getInterface()).willReturn(DemoService.class);
    }

    // TODO assert error log
    /**
     * 验证 {@code RpcContext.getServiceContext().getInvoker()} 为空。
     */
    @Test
    void testInvokeException() {
        resetInvokerToException();
        FailsafeClusterInvoker<DemoService> invoker = new FailsafeClusterInvoker<DemoService>(dic);
        invoker.invoke(invocation);
        Assertions.assertNull(RpcContext.getServiceContext().getInvoker());
    }

    /**
     * 验证{@code ret} 与 {@code result} 引用同一对象。
     */
    @Test
    void testInvokeNoException() {
        resetInvokerToNoException();

        FailsafeClusterInvoker<DemoService> invoker = new FailsafeClusterInvoker<DemoService>(dic);
        Result ret = invoker.invoke(invocation);
        Assertions.assertSame(result, ret);
    }

    /**
     * 本用例执行 {@code invoker.invoke}。同时涉及 {@code dic.getUrl}。
     */
    @Test
    void testNoInvoke() {
        dic = mock(Directory.class);

        given(dic.getUrl()).willReturn(url);
        given(dic.getConsumerUrl()).willReturn(url);
        given(dic.list(invocation)).willReturn(null);
        given(dic.getInterface()).willReturn(DemoService.class);

        invocation.setMethodName("method1");

        resetInvokerToNoException();

        FailsafeClusterInvoker<DemoService> invoker = new FailsafeClusterInvoker<DemoService>(dic);

        try {
            invoker.invoke(invocation);
        } catch (RpcException e) {
            Assertions.assertTrue(e.getMessage().contains("No provider available"));
            assertFalse(e.getCause() instanceof RpcException);
        }
    }
}
