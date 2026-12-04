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
package org.apache.dubbo.rpc.cluster.support.wrapper;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.metrics.event.MetricsDispatcher;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.ProxyFactory;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.cluster.LoadBalance;
import org.apache.dubbo.rpc.cluster.directory.StaticDirectory;
import org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.EXPORTER_LISTENER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.INTERFACE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.LOCALHOST_VALUE;
import static org.apache.dubbo.common.constants.CommonConstants.PATH_KEY;
import static org.apache.dubbo.rpc.Constants.LOCAL_PROTOCOL;
import static org.apache.dubbo.rpc.Constants.SCOPE_LOCAL;
import static org.apache.dubbo.rpc.cluster.Constants.PEER_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.REFER_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.SCOPE_KEY;

/**
 * {@link org.apache.dubbo.rpc.cluster.support.wrapper.ScopeClusterInvoker} 的测试。
 * 可从 {@code testScopeNull_RemoteInvoke} 查看测试输入和断言。
 */
class ScopeClusterInvokerTest {

    /** 测试使用的候选调用器集合。 */
    private final List<Invoker<DemoService>> invokers = new ArrayList<>();

    /** 测试使用的协议。 */
    private final Protocol protocol =
            ExtensionLoader.getExtensionLoader(Protocol.class).getAdaptiveExtension();

    /** 测试使用的代理对象。 */
    private final ProxyFactory proxy =
            ExtensionLoader.getExtensionLoader(ProxyFactory.class).getAdaptiveExtension();

    private final List<Exporter<?>> exporters = new ArrayList<>();

    /**
     * 执行用例前调用 {@code ApplicationModel.defaultModel}，准备测试环境。
     */
    @BeforeEach
    void beforeMonth() {
        ApplicationModel.defaultModel().getBeanFactory().registerBean(MetricsDispatcher.class);
    }

    /**
     * 用例结束后调用 {@code exporter.unexport}，完成测试清理。
     */
    @AfterEach
    void after() throws Exception {
        for (Exporter<?> exporter : exporters) {
            exporter.unexport();
        }
        exporters.clear();
        for (Invoker<DemoService> invoker : invokers) {
            invoker.destroy();
            if (invoker instanceof ScopeClusterInvoker) {
                Assertions.assertTrue(((ScopeClusterInvoker) invoker).isDestroyed());
            }
        }
        invokers.clear();
    }

    /**
     * 核对 {@code ret.getValue()} 的结果，预期为 {@code "doSomething1"}。
     */
    @Test
    void testScopeNull_RemoteInvoke() {
        URL url = URL.valueOf("remote://1.2.3.4/" + DemoService.class.getName());
        url = url.addParameter(REFER_KEY, URL.encode(PATH_KEY + "=" + DemoService.class.getName()));
        url = url.setScopeModel(ApplicationModel.defaultModel().getDefaultModule());

        Invoker<DemoService> cluster = getClusterInvoker(url);
        invokers.add(cluster);

        // Configured with mock
        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName("doSomething1");
        Result ret = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething1", ret.getValue());
    }

    /**
     * 核对 {@code ret.getValue()} 的结果，预期为 {@code "doSomething2"}。
     */
    @Test
    void testScopeNull_LocalInvoke() {
        URL url = URL.valueOf("remote://1.2.3.4/" + DemoService.class.getName());
        url = url.addParameter(REFER_KEY, URL.encode(PATH_KEY + "=" + DemoService.class.getName()));
        url = url.setScopeModel(ApplicationModel.defaultModel().getDefaultModule());

        URL injvmUrl = URL.valueOf("injvm://127.0.0.1/TestService")
                .addParameter(INTERFACE_KEY, DemoService.class.getName())
                .setScopeModel(ApplicationModel.defaultModel().getDefaultModule());
        Exporter<?> exporter = protocol.export(proxy.getInvoker(new DemoServiceImpl(), DemoService.class, injvmUrl));
        exporters.add(exporter);

        Invoker<DemoService> cluster = getClusterInvoker(url);
        invokers.add(cluster);

        // Configured with mock
        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName("doSomething2");
        invocation.setParameterTypes(new Class[] {});
        Result ret = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething2", ret.getValue());
    }

    /**
     * 核对 {@code ret.getValue()} 的结果，预期为 {@code "doSomething3"}。
     */
    @Test
    void testScopeRemoteInvoke() {
        URL url = URL.valueOf("remote://1.2.3.4/" + DemoService.class.getName());
        url = url.addParameter(REFER_KEY, URL.encode(PATH_KEY + "=" + DemoService.class.getName()));
        url = url.addParameter(SCOPE_KEY, "remote");
        url = url.setScopeModel(ApplicationModel.defaultModel().getDefaultModule());

        URL injvmUrl = URL.valueOf("injvm://127.0.0.1/TestService")
                .addParameter(INTERFACE_KEY, DemoService.class.getName())
                .setScopeModel(ApplicationModel.defaultModel().getDefaultModule());
        Exporter<?> exporter = protocol.export(proxy.getInvoker(new DemoServiceImpl(), DemoService.class, injvmUrl));
        exporters.add(exporter);

        Invoker<DemoService> cluster = getClusterInvoker(url);
        invokers.add(cluster);

        // Configured with mock
        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName("doSomething3");
        invocation.setParameterTypes(new Class[] {});
        Result ret = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething3", ret.getValue());
    }

    /**
     * 核对 {@code ret2.getValue()} 的结果，预期为 {@code "doSomething4"}。
     */
    @Test
    void testScopeLocalInvoke() {
        URL url = URL.valueOf("remote://1.2.3.4/" + DemoService.class.getName());
        url = url.addParameter(REFER_KEY, URL.encode(PATH_KEY + "=" + DemoService.class.getName()));
        url = url.addParameter(SCOPE_KEY, SCOPE_LOCAL);
        url = url.setScopeModel(ApplicationModel.defaultModel().getDefaultModule());

        Invoker<DemoService> cluster = getClusterInvoker(url);
        invokers.add(cluster);

        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName("doSomething4");
        invocation.setParameterTypes(new Class[] {});
        Assertions.assertFalse(cluster.isAvailable(), "");
        RpcInvocation finalInvocation = invocation;
        Assertions.assertThrows(RpcException.class, () -> cluster.invoke(finalInvocation));

        URL injvmUrl =
                URL.valueOf("injvm://127.0.0.1/TestService").addParameter(INTERFACE_KEY, DemoService.class.getName());
        injvmUrl = injvmUrl.addParameter(EXPORTER_LISTENER_KEY, LOCAL_PROTOCOL)
                .setScopeModel(ApplicationModel.defaultModel().getDefaultModule());
        Exporter<?> exporter = protocol.export(proxy.getInvoker(new DemoServiceImpl(), DemoService.class, injvmUrl));
        exporters.add(exporter);

        invocation = new RpcInvocation();
        invocation.setMethodName("doSomething4");
        invocation.setParameterTypes(new Class[] {});
        Assertions.assertTrue(cluster.isAvailable(), "");
        Result ret2 = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething4", ret2.getValue());
    }

    /**
     * 核对 {@code ret.getValue()} 的结果，预期为 {@code "doSomething5"}。
     */
    @Test
    void testInjvmRefer() {
        URL url = new URL(LOCAL_PROTOCOL, LOCALHOST_VALUE, 0, DemoService.class.getName());
        url = url.addParameter(REFER_KEY, URL.encode(PATH_KEY + "=" + DemoService.class.getName()));
        url = url.setScopeModel(ApplicationModel.defaultModel().getDefaultModule());

        URL injvmUrl = URL.valueOf("injvm://127.0.0.1/TestService")
                .addParameter(INTERFACE_KEY, DemoService.class.getName())
                .setScopeModel(ApplicationModel.defaultModel().getDefaultModule());
        Exporter<?> exporter = protocol.export(proxy.getInvoker(new DemoServiceImpl(), DemoService.class, injvmUrl));
        exporters.add(exporter);

        Invoker<DemoService> cluster = getClusterInvoker(url);
        invokers.add(cluster);

        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName("doSomething5");
        invocation.setParameterTypes(new Class[] {});
        Assertions.assertTrue(cluster.isAvailable(), "");
        Result ret = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething5", ret.getValue());
    }

    /**
     * 验证 {@code ((AtomicBoolean) isExported.get(cluster)).get()} 为假。
     */
    @Test
    void testListenUnExport() throws NoSuchFieldException, IllegalAccessException {
        URL url = URL.valueOf("remote://1.2.3.4/" + DemoService.class.getName());
        url = url.addParameter(REFER_KEY, URL.encode(PATH_KEY + "=" + DemoService.class.getName()));
        url = url.addParameter(SCOPE_KEY, "local");
        url = url.setScopeModel(ApplicationModel.defaultModel().getDefaultModule());

        URL injvmUrl = URL.valueOf("injvm://127.0.0.1/TestService")
                .addParameter(INTERFACE_KEY, DemoService.class.getName())
                .setScopeModel(ApplicationModel.defaultModel().getDefaultModule());
        Exporter<?> exporter = protocol.export(proxy.getInvoker(new DemoServiceImpl(), DemoService.class, injvmUrl));

        Invoker<DemoService> cluster = getClusterInvoker(url);
        invokers.add(cluster);

        exporter.unexport();

        Assertions.assertTrue(cluster instanceof ScopeClusterInvoker);

        Field injvmInvoker = cluster.getClass().getDeclaredField("injvmInvoker");
        injvmInvoker.setAccessible(true);
        Assertions.assertNull(injvmInvoker.get(cluster));

        Field isExported = cluster.getClass().getDeclaredField("isExported");
        isExported.setAccessible(true);
        Assertions.assertFalse(((AtomicBoolean) isExported.get(cluster)).get());
    }

    /**
     * 核对 {@code ret.getValue()} 的结果，预期为 {@code "doSomething6"}。
     */
    @Test
    void testPeerInvoke() {
        URL url = URL.valueOf("remote://1.2.3.4/" + DemoService.class.getName());
        url = url.addParameter(REFER_KEY, URL.encode(PATH_KEY + "=" + DemoService.class.getName()));
        Map<String, Object> peer = new HashMap<>();
        peer.put(PEER_KEY, true);
        url = url.addAttributes(peer);
        url = url.setScopeModel(ApplicationModel.defaultModel().getDefaultModule());

        Invoker<DemoService> cluster = getClusterInvoker(url);
        invokers.add(cluster);

        // Configured with mock
        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName("doSomething6");
        invocation.setParameterTypes(new Class[] {});
        Result ret = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething6", ret.getValue());
    }

    /**
     * 核对 {@code ret.getValue()} 的结果，预期为 {@code "doSomething7"}。
     */
    @Test
    void testInjvmUrlInvoke() {
        URL url = URL.valueOf("injvm://1.2.3.4/" + DemoService.class.getName());
        url = url.addParameter(REFER_KEY, URL.encode(PATH_KEY + "=" + DemoService.class.getName()));
        url = url.setScopeModel(ApplicationModel.defaultModel().getDefaultModule());

        Invoker<DemoService> cluster = getClusterInvoker(url);
        invokers.add(cluster);

        // Configured with mock
        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName("doSomething7");
        invocation.setParameterTypes(new Class[] {});
        Result ret = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething7", ret.getValue());
    }

    /**
     * 核对 {@code ret3.getValue()} 的结果，预期为 {@code "doSomething8"}。
     */
    @Test
    void testDynamicInvoke() {
        URL url = URL.valueOf("remote://1.2.3.4/" + DemoService.class.getName());
        url = url.addParameter(REFER_KEY, URL.encode(PATH_KEY + "=" + DemoService.class.getName()));
        url = url.setScopeModel(ApplicationModel.defaultModel().getDefaultModule());

        Invoker<DemoService> cluster = getClusterInvoker(url);
        invokers.add(cluster);

        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName("doSomething8");
        invocation.setParameterTypes(new Class[] {});
        Result ret1 = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething8", ret1.getValue());

        RpcContext.getServiceContext().setLocalInvoke(true);

        invocation = new RpcInvocation();
        invocation.setMethodName("doSomething8");
        invocation.setParameterTypes(new Class[] {});
        RpcInvocation finalInvocation = invocation;
        Assertions.assertThrows(RpcException.class, () -> cluster.invoke(finalInvocation));

        URL injvmUrl = URL.valueOf("injvm://127.0.0.1/TestService")
                .addParameter(INTERFACE_KEY, DemoService.class.getName())
                .setScopeModel(ApplicationModel.defaultModel().getDefaultModule());
        Exporter<?> exporter = protocol.export(proxy.getInvoker(new DemoServiceImpl(), DemoService.class, injvmUrl));
        exporters.add(exporter);

        invocation = new RpcInvocation();
        invocation.setMethodName("doSomething8");
        invocation.setParameterTypes(new Class[] {});
        Result ret2 = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething8", ret2.getValue());

        RpcContext.getServiceContext().setLocalInvoke(false);

        invocation = new RpcInvocation();
        invocation.setMethodName("doSomething8");
        invocation.setParameterTypes(new Class[] {});
        Result ret3 = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething8", ret3.getValue());
    }

    /**
     * 核对 {@code ret.getValue()} 的结果，预期为 {@code "doSomething8"}。
     */
    @Test
    void testBroadcast() {
        URL url = URL.valueOf("remote://1.2.3.4/" + DemoService.class.getName());
        url = url.addParameter(REFER_KEY, URL.encode(PATH_KEY + "=" + DemoService.class.getName()));
        url = url.addParameter("cluster", "broadcast");
        url = url.setScopeModel(ApplicationModel.defaultModel().getDefaultModule());
        Invoker<DemoService> cluster = getClusterInvoker(url);

        invokers.add(cluster);

        RpcInvocation invocation = new RpcInvocation();
        invocation.setMethodName("doSomething8");
        invocation.setParameterTypes(new Class[] {});
        Result ret = cluster.invoke(invocation);
        Assertions.assertEquals("doSomething8", ret.getValue());
    }

    /**
     * 读取集群调用器。相关处理委托给 {@code url.addParameter}。
     *
     * @param url 本次操作使用的 URL
     * @return 集群调用器
     */
    private Invoker<DemoService> getClusterInvoker(URL url) {
        final URL durl = url.addParameter("proxy", "jdk");
        invokers.clear();
        ProxyFactory proxy =
                ExtensionLoader.getExtensionLoader(ProxyFactory.class).getExtension("jdk");
        Invoker<DemoService> invoker1 = proxy.getInvoker(new DemoServiceImpl(), DemoService.class, durl);
        invokers.add(invoker1);

        StaticDirectory<DemoService> dic = new StaticDirectory<>(durl, invokers, null);
        dic.buildRouterChain();
        AbstractClusterInvoker<DemoService> cluster = new AbstractClusterInvoker(dic) {
            @Override
            protected Result doInvoke(Invocation invocation, List invokers, LoadBalance loadbalance)
                    throws RpcException {
                if (durl.getParameter("invoke_return_error", false)) {
                    throw new RpcException(RpcException.TIMEOUT_EXCEPTION, "test rpc exception");
                } else {
                    return ((Invoker<?>) invokers.get(0)).invoke(invocation);
                }
            }
        };
        ScopeClusterInvoker<DemoService> demoServiceScopeClusterInvoker = new ScopeClusterInvoker<>(dic, cluster);
        Assertions.assertNotNull(demoServiceScopeClusterInvoker.getDirectory());
        Assertions.assertNotNull(demoServiceScopeClusterInvoker.getInvoker());
        return demoServiceScopeClusterInvoker;
    }

    /**
     * 供集群调用与容错测试使用的 {@code DemoService}。可从 {@code doSomething1} 访问这个对象。
     */
    public static interface DemoService {
        /**
         * 测试服务的 {@code doSomething1} 契约。调用方接收 {@code String} 类型的结果。
         */
        String doSomething1();

        /**
         * 测试服务的 {@code doSomething2} 契约。调用方接收 {@code String} 类型的结果。
         */
        String doSomething2();

        /**
         * 测试服务的 {@code doSomething3} 契约。调用方接收 {@code String} 类型的结果。
         */
        String doSomething3();

        /**
         * 测试服务的 {@code doSomething4} 契约。调用方接收 {@code String} 类型的结果。
         */
        String doSomething4();

        /**
         * 测试服务的 {@code doSomething5} 契约。调用方接收 {@code String} 类型的结果。
         */
        String doSomething5();

        /**
         * 测试服务的 {@code doSomething6} 契约。调用方接收 {@code String} 类型的结果。
         */
        String doSomething6();

        /**
         * 测试服务的 {@code doSomething7} 契约。调用方接收 {@code String} 类型的结果。
         */
        String doSomething7();

        /**
         * 测试服务的 {@code doSomething8} 契约。调用方接收 {@code String} 类型的结果。
         */
        String doSomething8();
    }

    /**
     * 测试使用的 {@code DemoServiceImpl}，以 {@link org.apache.dubbo.rpc.cluster.support.wrapper.ScopeClusterInvokerTest.DemoService} 作为协作契约。
     */
    public static class DemoServiceImpl implements DemoService {

        /**
         * 该实现固定返回 {@code "doSomething1"}。
         */
        @Override
        public String doSomething1() {
            return "doSomething1";
        }

        /**
         * 该实现固定返回 {@code "doSomething2"}。
         */
        @Override
        public String doSomething2() {
            return "doSomething2";
        }

        /**
         * 该实现固定返回 {@code "doSomething3"}。
         */
        @Override
        public String doSomething3() {
            return "doSomething3";
        }

        /**
         * 该实现固定返回 {@code "doSomething4"}。
         */
        @Override
        public String doSomething4() {
            return "doSomething4";
        }

        /**
         * 该实现固定返回 {@code "doSomething5"}。
         */
        @Override
        public String doSomething5() {
            return "doSomething5";
        }

        /**
         * 该实现固定返回 {@code "doSomething6"}。
         */
        @Override
        public String doSomething6() {
            return "doSomething6";
        }

        /**
         * 该实现固定返回 {@code "doSomething7"}。
         */
        @Override
        public String doSomething7() {
            return "doSomething7";
        }

        /**
         * 该实现固定返回 {@code "doSomething8"}。
         */
        @Override
        public String doSomething8() {
            return "doSomething8";
        }
    }
}
