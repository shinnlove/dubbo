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
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.cluster.filter.DemoService;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * {@code BroadCastClusterInvoker} 的测试。可从 {@code testNormal} 查看测试输入和断言。
 *
 * @see BroadcastClusterInvoker
 */
class BroadCastClusterInvokerTest {
    /** 由 {@link #setUp} 更新的状态。 */
    private URL url;

    /** 由 {@link #setUp} 更新的状态。 */
    private Directory<DemoService> dic;

    /** 由 {@link #setUp} 更新的状态。 */
    private RpcInvocation invocation;

    /** 由 {@link #setUp} 更新的状态。 */
    private BroadcastClusterInvoker clusterInvoker;

    /** 由 {@link #setUp} 更新的状态。 */
    private MockInvoker invoker1;

    /** 由 {@link #setUp} 更新的状态。 */
    private MockInvoker invoker2;

    /** 由 {@link #setUp} 更新的状态。 */
    private MockInvoker invoker3;

    /** 由 {@link #setUp} 更新的状态。 */
    private MockInvoker invoker4;

    /**
     * 执行用例前调用 {@code mock}，准备测试环境。
     */
    @BeforeEach
    public void setUp() throws Exception {

        dic = mock(Directory.class);

        invoker1 = new MockInvoker();
        invoker2 = new MockInvoker();
        invoker3 = new MockInvoker();
        invoker4 = new MockInvoker();

        url = URL.valueOf("test://127.0.0.1:8080/test");
        given(dic.getUrl()).willReturn(url);
        given(dic.getConsumerUrl()).willReturn(url);
        given(dic.getInterface()).willReturn(DemoService.class);

        invocation = new RpcInvocation();
        invocation.setMethodName("test");

        clusterInvoker = new BroadcastClusterInvoker(dic);
    }

    /**
     * 验证 {@code invoker4.isInvoked()} 为真。
     */
    @Test
    void testNormal() {
        given(dic.list(invocation)).willReturn(Arrays.asList(invoker1, invoker2, invoker3, invoker4));
        // Every invoker will be called
        clusterInvoker.invoke(invocation);
        assertTrue(invoker1.isInvoked());
        assertTrue(invoker2.isInvoked());
        assertTrue(invoker3.isInvoked());
        assertTrue(invoker4.isInvoked());
    }

    /**
     * 验证 {@code invoker4.isInvoked()} 为真。
     */
    @Test
    void testEx() {
        given(dic.list(invocation)).willReturn(Arrays.asList(invoker1, invoker2, invoker3, invoker4));
        invoker1.invokeThrowEx();
        assertThrows(RpcException.class, () -> {
            clusterInvoker.invoke(invocation);
        });
        // The default failure percentage is 100, even if a certain invoker#invoke throws an exception, other invokers
        // will still be called
        assertTrue(invoker1.isInvoked());
        assertTrue(invoker2.isInvoked());
        assertTrue(invoker3.isInvoked());
        assertTrue(invoker4.isInvoked());
    }

    /**
     * 验证 {@code invoker4.isInvoked()} 为假。
     */
    @Test
    void testFailPercent() {
        given(dic.list(invocation)).willReturn(Arrays.asList(invoker1, invoker2, invoker3, invoker4));
        // We set the failure percentage to 75, which means that when the number of call failures is 4*(75/100) = 3,
        // an exception will be thrown directly and subsequent invokers will not be called.
        url = url.addParameter("broadcast.fail.percent", 75);
        given(dic.getConsumerUrl()).willReturn(url);
        invoker1.invokeThrowEx();
        invoker2.invokeThrowEx();
        invoker3.invokeThrowEx();
        invoker4.invokeThrowEx();
        assertThrows(RpcException.class, () -> {
            clusterInvoker.invoke(invocation);
        });
        assertTrue(invoker1.isInvoked());
        assertTrue(invoker2.isInvoked());
        assertTrue(invoker3.isInvoked());
        assertFalse(invoker4.isInvoked());
    }

    /**
     * 验证 {@code invoker4.isInvoked()} 为假。
     */
    @Test
    void testZeroFailPercent() {
        given(dic.list(invocation)).willReturn(Arrays.asList(invoker1, invoker2, invoker3, invoker4));
        // A failure percentage of 0 means that the exception is thrown as soon as the first call fails.
        url = url.addParameter("broadcast.fail.percent", 0);
        given(dic.getConsumerUrl()).willReturn(url);
        invoker1.invokeThrowEx();
        assertThrows(RpcException.class, () -> {
            clusterInvoker.invoke(invocation);
        });
        assertTrue(invoker1.isInvoked());
        assertFalse(invoker2.isInvoked());
        assertFalse(invoker3.isInvoked());
        assertFalse(invoker4.isInvoked());
    }
}

/**
 * 测试使用的 {@code MockInvoker}，以 {@link org.apache.dubbo.rpc.Invoker} 作为协作契约。
 */
class MockInvoker implements Invoker<DemoService> {
    /** 测试使用的数量。 */
    private static int count = 0;

    /** 保存 {@link #getUrl} 返回的值。 */
    private URL url = URL.valueOf("test://127.0.0.1:8080/test");

    /** 由 {@link #invokeThrowEx} 更新的状态。 */
    private boolean throwEx = false;

    /** 由 {@link #invoke} 更新，{@link #isInvoked} 读取。 */
    private boolean invoked = false;

    /**
     * 读取URL。
     *
     * @return URL
     */
    @Override
    public URL getUrl() {
        return url;
    }

    /**
     * 判断可用状态条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isAvailable() {
        return false;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void destroy() {}

    /**
     * 读取接口。
     *
     * @return 接口
     */
    @Override
    public Class<DemoService> getInterface() {
        return DemoService.class;
    }

    /**
     * 返回路径中使用 {@code null} 作为结果。
     *
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        invoked = true;
        if (throwEx) {
            throwEx = false;
            throw new RpcException();
        }
        return null;
    }

    /**
     * 将 {@code true} 保存到字段 {@code throwEx}。
     */
    public void invokeThrowEx() {
        throwEx = true;
    }

    /**
     * 返回字段 {@code invoked}。
     *
     * @return 条件是否成立
     */
    public boolean isInvoked() {
        return invoked;
    }
}
