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
package org.apache.dubbo.rpc.cluster;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.rpc.cluster.Constants.CLUSTER_STICKY_KEY;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * {@code Sticky} 的测试。可从 {@code testStickyNoCheck} 查看测试输入和断言。
 */
@SuppressWarnings("unchecked")
class StickyTest {

    /** 测试使用的候选调用器集合。 */
    private List<Invoker<StickyTest>> invokers = new ArrayList<Invoker<StickyTest>>();

    /** 测试替身，用于控制 {@code Invoker} 的返回行为或验证调用。 */
    private Invoker<StickyTest> invoker1 = mock(Invoker.class);

    /** 测试替身，用于控制 {@code Invoker} 的返回行为或验证调用。 */
    private Invoker<StickyTest> invoker2 = mock(Invoker.class);

    /** 由 {@link #setUp} 更新的状态。 */
    private RpcInvocation invocation;

    /** 由 {@link #setUp} 更新的状态。 */
    private Directory<StickyTest> dic;

    /** 测试中创建并持有的 {@code Result} 实例。 */
    private Result result = new AppResponse();

    /** 由 {@link #setUp} 更新的状态。 */
    private StickyClusterInvoker<StickyTest> clusterinvoker = null;

    /** 测试场景使用的端点及参数。 */
    private URL url =
            URL.valueOf("test://test:11/test?" + "&loadbalance=roundrobin" + "&" + CLUSTER_STICKY_KEY + "=true");

    private int runs = 1;

    /**
     * 执行用例前调用 {@code mock}，准备测试环境。
     */
    @BeforeEach
    public void setUp() throws Exception {
        dic = mock(Directory.class);

        invocation = new RpcInvocation();

        given(dic.getUrl()).willReturn(url);
        given(dic.getConsumerUrl()).willReturn(url);
        given(dic.list(invocation)).willReturn(invokers);
        given(dic.getInterface()).willReturn(StickyTest.class);

        invokers.add(invoker1);
        invokers.add(invoker2);

        clusterinvoker = new StickyClusterInvoker<StickyTest>(dic);
    }

    /**
     * 验证 {@code count > 0 && count <= runs} 为真。
     */
    @Test
    void testStickyNoCheck() {
        int count = testSticky("t1", false);
        Assertions.assertTrue(count > 0 && count <= runs);
    }

    /**
     * 验证 {@code count == 0 || count == runs} 为真。
     */
    @Test
    void testStickyForceCheck() {
        int count = testSticky("t2", true);
        Assertions.assertTrue(count == 0 || count == runs);
    }

    /**
     * 验证 {@code count > 0 && count <= runs} 为真。
     */
    @Test
    void testMethodStickyNoCheck() {
        int count = testSticky("method1", false);
        Assertions.assertTrue(count > 0 && count <= runs);
    }

    /**
     * 验证 {@code count == 0 || count == runs} 为真。
     */
    @Test
    void testMethodStickyForceCheck() {
        int count = testSticky("method1", true);
        Assertions.assertTrue(count == 0 || count == runs);
    }

    @Test
    void testMethodsSticky() {
        for (int i = 0; i < 100; i++) { // Two different methods should always use the same invoker every time.
            int count1 = testSticky("method1", true);
            int count2 = testSticky("method2", true);
            Assertions.assertEquals(count1, count2);
        }
    }

    /**
     * 相关处理委托给 {@code url.addParameter}。
     *
     * @param methodName 方法名
     */
    public int testSticky(String methodName, boolean check) {
        if (methodName == null) {
            url = url.addParameter(CLUSTER_STICKY_KEY, String.valueOf(check));
        } else {
            url = url.addParameter(methodName + "." + CLUSTER_STICKY_KEY, String.valueOf(check));
        }

        given(invoker1.invoke(invocation)).willReturn(result);
        given(invoker1.isAvailable()).willReturn(true);
        given(invoker1.getUrl()).willReturn(url.setPort(1));
        given(invoker1.getInterface()).willReturn(StickyTest.class);

        given(invoker2.invoke(invocation)).willReturn(result);
        given(invoker2.isAvailable()).willReturn(true);
        given(invoker2.getUrl()).willReturn(url.setPort(2));
        given(invoker2.getInterface()).willReturn(StickyTest.class);

        invocation.setMethodName(methodName);

        int count = 0;
        for (int i = 0; i < runs; i++) {
            Assertions.assertNull(clusterinvoker.invoke(invocation));
            if (invoker1 == clusterinvoker.getSelectedInvoker()) {
                count++;
            }
        }
        return count;
    }

    /**
     * 测试使用的 {@code StickyClusterInvoker}，以 {@link org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker} 作为协作契约。
     */
    static class StickyClusterInvoker<T> extends AbstractClusterInvoker<T> {
        /** 由 {@link #doInvoke} 更新，{@link #getSelectedInvoker} 读取。 */
        private Invoker<T> selectedInvoker;

        /**
         * 将 {@code directory} 传给父类构造器。
         *
         * @param directory 调用目录
         */
        public StickyClusterInvoker(Directory<T> directory) {
            super(directory);
        }

        /**
         * 将 {@code directory, url} 传给父类构造器。
         *
         * @param directory 调用目录
         * @param url 本次操作使用的 URL
         */
        public StickyClusterInvoker(Directory<T> directory, URL url) {
            super(directory, url);
        }

        /**
         * 返回路径中使用 {@code null} 作为结果。
         *
         * @param invocation 本次调用描述
         * @param invokers 候选调用器集合
         * @param loadbalance 负载均衡策略
         * @return 此次调用的 Dubbo 结果
         */
        @Override
        protected Result doInvoke(Invocation invocation, List<Invoker<T>> invokers, LoadBalance loadbalance)
                throws RpcException {
            Invoker<T> invoker = select(loadbalance, invocation, invokers, null);
            selectedInvoker = invoker;
            return null;
        }

        /**
         * 返回字段 {@code selectedInvoker}。
         *
         * @return 供上层发起调用的 Invoker
         */
        public Invoker<T> getSelectedInvoker() {
            return selectedInvoker;
        }
    }
}
