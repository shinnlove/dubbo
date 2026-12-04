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
package org.apache.dubbo.rpc.cluster.router.file;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.metrics.event.MetricsDispatcher;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.cluster.LoadBalance;
import org.apache.dubbo.rpc.cluster.directory.StaticDirectory;
import org.apache.dubbo.rpc.cluster.router.state.StateRouterFactory;
import org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker;
import org.apache.dubbo.rpc.model.ApplicationModel;

import javax.script.ScriptEngineManager;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.ENABLE_CONNECTIVITY_VALIDATION;
import static org.apache.dubbo.rpc.cluster.Constants.RUNTIME_KEY;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * {@code FileRouterEngine} 的测试。可从 {@code testRouteNotAvailable} 查看测试输入和断言。
 */
@SuppressWarnings("unchecked")
class FileRouterEngineTest {
    /** 测试中创建并持有的 {@code boolean} 实例。 */
    private static boolean isScriptUnsupported = new ScriptEngineManager().getEngineByName("javascript") == null;

    /** 测试使用的候选调用器集合。 */
    List<Invoker<FileRouterEngineTest>> invokers = new ArrayList<Invoker<FileRouterEngineTest>>();

    /** 测试替身，用于控制 {@code Invoker} 的返回行为或验证调用。 */
    Invoker<FileRouterEngineTest> invoker1 = mock(Invoker.class);

    /** 测试替身，用于控制 {@code Invoker} 的返回行为或验证调用。 */
    Invoker<FileRouterEngineTest> invoker2 = mock(Invoker.class);

    /** 由 {@link #initInvocation} 更新的状态。 */
    Invocation invocation;

    /** 由 {@link #initDic} 更新的状态。 */
    StaticDirectory<FileRouterEngineTest> dic;

    /** 测试中创建并持有的 {@code Result} 实例。 */
    Result result = new AppResponse();

    /** 测试使用的路由器工厂。 */
    private StateRouterFactory routerFactory =
            ExtensionLoader.getExtensionLoader(StateRouterFactory.class).getAdaptiveExtension();

    /**
     * 执行用例前调用 {@code ApplicationModel.defaultModel}，准备测试环境。
     */
    @BeforeAll
    public static void setUpBeforeClass() throws Exception {
        ApplicationModel.defaultModel().getBeanFactory().registerBean(MetricsDispatcher.class);
        System.setProperty(ENABLE_CONNECTIVITY_VALIDATION, "false");
    }

    /**
     * 执行用例前调用 {@code invokers.add}，准备测试环境。
     */
    @BeforeEach
    public void setUp() throws Exception {
        invokers.add(invoker1);
        invokers.add(invoker2);
    }

    /**
     * 用例结束后调用 {@code RpcContext.removeContext}，完成测试清理。
     */
    @AfterEach
    public void teardown() throws Exception {
        System.clearProperty(ENABLE_CONNECTIVITY_VALIDATION);
        RpcContext.removeContext();
    }

    /**
     * 本用例执行 {@code sinvoker.invoke}。
     */
    @Test
    void testRouteNotAvailable() {
        if (isScriptUnsupported) return;
        URL url = initUrl("notAvailablerule.javascript");
        initInvocation("method1");
        initInvokers(url, true, false);
        initDic(url);

        MockClusterInvoker<FileRouterEngineTest> sinvoker = new MockClusterInvoker<FileRouterEngineTest>(dic, url);
        for (int i = 0; i < 100; i++) {
            sinvoker.invoke(invocation);
            Invoker<FileRouterEngineTest> invoker = sinvoker.getSelectedInvoker();
            Assertions.assertEquals(invoker2, invoker);
        }
    }

    /**
     * 本用例执行 {@code sinvoker.invoke}。
     */
    @Test
    void testRouteAvailable() {
        if (isScriptUnsupported) return;
        URL url = initUrl("availablerule.javascript");
        initInvocation("method1");
        initInvokers(url);
        initDic(url);

        MockClusterInvoker<FileRouterEngineTest> sinvoker = new MockClusterInvoker<FileRouterEngineTest>(dic, url);
        for (int i = 0; i < 100; i++) {
            sinvoker.invoke(invocation);
            Invoker<FileRouterEngineTest> invoker = sinvoker.getSelectedInvoker();
            Assertions.assertEquals(invoker1, invoker);
        }
    }

    /**
     * 本用例执行 {@code sinvoker.invoke}。
     */
    @Test
    void testRouteByMethodName() {
        if (isScriptUnsupported) return;
        URL url = initUrl("methodrule.javascript");
        {
            initInvocation("method1");
            initInvokers(url, true, true);
            initDic(url);

            MockClusterInvoker<FileRouterEngineTest> sinvoker = new MockClusterInvoker<FileRouterEngineTest>(dic, url);
            for (int i = 0; i < 100; i++) {
                sinvoker.invoke(invocation);
                Invoker<FileRouterEngineTest> invoker = sinvoker.getSelectedInvoker();
                Assertions.assertEquals(invoker1, invoker);
            }
        }
        {
            initInvocation("method2");
            initInvokers(url, true, true);
            initDic(url);
            MockClusterInvoker<FileRouterEngineTest> sinvoker = new MockClusterInvoker<FileRouterEngineTest>(dic, url);
            for (int i = 0; i < 100; i++) {
                sinvoker.invoke(invocation);
                Invoker<FileRouterEngineTest> invoker = sinvoker.getSelectedInvoker();
                Assertions.assertEquals(invoker2, invoker);
            }
        }
    }

    /**
     * 初始化URL。相关处理委托给 {@code url.addParameter}。
     *
     * @return 本次操作得到的 URL
     */
    private URL initUrl(String filename) {
        filename = getClass()
                .getClassLoader()
                .getResource(getClass().getPackage().getName().replace('.', '/') + "/" + filename)
                .toString();
        URL url = URL.valueOf(filename);
        url = url.addParameter(RUNTIME_KEY, true);
        return url;
    }

    /**
     * 将 {@code new RpcInvocation()} 保存到字段 {@code invocation}。
     *
     * @param methodName 方法名
     */
    private void initInvocation(String methodName) {
        invocation = new RpcInvocation();
        ((RpcInvocation) invocation).setMethodName(methodName);
    }

    /**
     * 初始化候选调用器集合。具体调用 {@code initInvokers(url, true, false)}。
     *
     * @param url 本次操作使用的 URL
     */
    private void initInvokers(URL url) {
        initInvokers(url, true, false);
    }

    /**
     * 初始化候选调用器集合。通过 {@code invoker1} 委托执行调用。
     *
     * @param url 本次操作使用的 URL
     */
    private void initInvokers(URL url, boolean invoker1Status, boolean invoker2Status) {
        given(invoker1.invoke(invocation)).willReturn(result);
        given(invoker1.isAvailable()).willReturn(invoker1Status);
        given(invoker1.getUrl()).willReturn(url);
        given(invoker1.getInterface()).willReturn(FileRouterEngineTest.class);

        given(invoker2.invoke(invocation)).willReturn(result);
        given(invoker2.isAvailable()).willReturn(invoker2Status);
        given(invoker2.getUrl()).willReturn(url);
        given(invoker2.getInterface()).willReturn(FileRouterEngineTest.class);
    }

    /**
     * 相关处理委托给 {@code URL.valueOf}。
     *
     * @param url 本次操作使用的 URL
     */
    private void initDic(URL url) {
        // FIXME: this exposes the design flaw in RouterChain
        URL dicInitUrl = URL.valueOf(
                "consumer://localhost:20880/org.apache.dubbo.rpc.cluster.router.file.FileRouterEngineTest?application=FileRouterEngineTest");
        dic = new StaticDirectory<>(dicInitUrl, invokers);
        dic.buildRouterChain();
        dic.getRouterChain()
                .getCurrentChain()
                .setHeadStateRouter(routerFactory.getRouter(FileRouterEngineTest.class, url));
    }

    /**
     * 测试使用的 {@code MockClusterInvoker}，以 {@link org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker} 作为协作契约。
     */
    static class MockClusterInvoker<T> extends AbstractClusterInvoker<T> {
        /** 由 {@link #doInvoke} 更新，{@link #getSelectedInvoker} 读取。 */
        private Invoker<T> selectedInvoker;

        /**
         * 将 {@code directory} 传给父类构造器。
         *
         * @param directory 调用目录
         */
        public MockClusterInvoker(Directory<T> directory) {
            super(directory);
        }

        /**
         * 将 {@code directory, url} 传给父类构造器。
         *
         * @param directory 调用目录
         * @param url 本次操作使用的 URL
         */
        public MockClusterInvoker(Directory<T> directory, URL url) {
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
