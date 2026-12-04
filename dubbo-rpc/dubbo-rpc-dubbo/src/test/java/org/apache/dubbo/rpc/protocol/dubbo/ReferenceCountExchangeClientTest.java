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
package org.apache.dubbo.rpc.protocol.dubbo;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.utils.DubboAppender;
import org.apache.dubbo.common.utils.LogUtil;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.exchange.ExchangeClient;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.ProxyFactory;
import org.apache.dubbo.rpc.protocol.dubbo.support.ProtocolUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.remoting.Constants.CONNECTIONS_KEY;
import static org.apache.dubbo.rpc.protocol.dubbo.Constants.LAZY_REQUEST_WITH_WARNING_KEY;
import static org.apache.dubbo.rpc.protocol.dubbo.Constants.SHARE_CONNECTIONS_KEY;

/**
 * {@link org.apache.dubbo.rpc.protocol.dubbo.ReferenceCountExchangeClient} 的测试。
 * 可从 {@code test_share_connect} 查看测试输入和断言。
 */
class ReferenceCountExchangeClientTest {

    /** 测试使用的代理对象。 */
    public static ProxyFactory proxy =
            ExtensionLoader.getExtensionLoader(ProxyFactory.class).getAdaptiveExtension();

    /** 由 {@link #init} 更新的状态。 */
    Exporter<?> demoExporter;

    /** 由 {@link #init} 更新的状态。 */
    Exporter<?> helloExporter;

    /** 由 {@link #init} 更新的状态。 */
    Invoker<IDemoService> demoServiceInvoker;

    Invoker<IHelloService> helloServiceInvoker;

    /** 由 {@link #init} 更新的状态。 */
    IDemoService demoService;

    /** 由 {@link #init} 更新的状态。 */
    IHelloService helloService;

    /** 由 {@link #init} 更新的状态。 */
    ExchangeClient demoClient;

    /** 由 {@link #init} 更新的状态。 */
    ExchangeClient helloClient;

    /** 测试使用的错误消息。 */
    String errorMsg = "safe guard client , should not be called ,must have a bug";

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @BeforeAll
    public static void setUpBeforeClass() throws Exception {}

    /**
     * 用例结束后调用 {@code ProtocolUtils.closeAll}，完成测试清理。
     */
    @AfterAll
    public static void tearDownAfterClass() {
        ProtocolUtils.closeAll();
    }

    /**
     * 引用调用器。结果取自 {@code DubboProtocol.getDubboProtocol().refer(type, url)}。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @return 供上层发起调用的 Invoker
     */
    public static Invoker<?> referInvoker(Class<?> type, URL url) {
        return DubboProtocol.getDubboProtocol().refer(type, url);
    }

    /**
     * 结果取自 {@code export(instance, type, URL.valueOf(url))}。
     *
     * @param instance 实例
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @return 对应协议端点的导出句柄
     */
    public static <T> Exporter<T> export(T instance, Class<T> type, String url) {
        return export(instance, type, URL.valueOf(url));
    }

    /**
     * 相关处理委托给 {@code ExtensionLoader.getExtensionLoader}。
     *
     * @param instance 实例
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @return 对应协议端点的导出句柄
     */
    public static <T> Exporter<T> export(T instance, Class<T> type, URL url) {
        return ExtensionLoader.getExtensionLoader(Protocol.class)
                .getExtension(DubboProtocol.NAME)
                .export(proxy.getInvoker(instance, type, url));
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @BeforeEach
    public void setUp() throws Exception {}

    /**
     * 核对 {@code helloClient} 的结果，预期为 {@code demoClient}。
     *
     * test connection sharing
     */
    @Test
    void test_share_connect() {
        init(0, 1);
        Assertions.assertEquals(demoClient.getLocalAddress(), helloClient.getLocalAddress());
        Assertions.assertEquals(demoClient, helloClient);
        destroy();
    }

    /**
     * 本用例执行 {@code helloClient.getLocalAddress}。
     * 同时涉及 {@code demoClient.getLocalAddress}。
     *
     * test connection not sharing
     */
    @Test
    void test_not_share_connect() {
        init(1, 1);
        Assertions.assertNotSame(demoClient.getLocalAddress(), helloClient.getLocalAddress());
        Assertions.assertNotSame(demoClient, helloClient);
        destroy();
    }

    /**
     * 核对 {@code helloClient} 的结果，预期为 {@code demoClient}。
     *
     * test using multiple shared connections
     */
    @Test
    void test_multi_share_connect() {
        // here a three shared connection is established between a consumer process and a provider process.
        final int shareConnectionNum = 3;

        init(0, shareConnectionNum);

        List<ReferenceCountExchangeClient> helloReferenceClientList = getReferenceClientList(helloServiceInvoker);
        Assertions.assertEquals(shareConnectionNum, helloReferenceClientList.size());

        List<ReferenceCountExchangeClient> demoReferenceClientList = getReferenceClientList(demoServiceInvoker);
        Assertions.assertEquals(shareConnectionNum, demoReferenceClientList.size());

        // because helloServiceInvoker and demoServiceInvoker use share connect， so client list must be equal
        Assertions.assertEquals(helloReferenceClientList, demoReferenceClientList);

        Assertions.assertEquals(demoClient.getLocalAddress(), helloClient.getLocalAddress());
        Assertions.assertEquals(demoClient, helloClient);

        destroy();
    }

    /**
     * 核对 {@code helloService.hello()} 的结果，预期为 {@code "hello"}。
     *
     * test counter won't count down incorrectly when invoker is destroyed for multiple times
     */
    @Test
    void test_multi_destroy() {
        init(0, 1);
        DubboAppender.doStart();
        DubboAppender.clear();
        demoServiceInvoker.destroy();
        demoServiceInvoker.destroy();
        Assertions.assertEquals("hello", helloService.hello());
        Assertions.assertEquals(0, LogUtil.findMessage(errorMsg), "should not  warning message");
        LogUtil.checkNoError();
        DubboAppender.doStop();
        destroy();
    }

    /**
     * 核对 {@code helloService.hello()} 的结果，预期为 {@code "hello"}。
     *
     * Test against invocation still succeed even if counter has error
     */
    @Test
    void test_counter_error() {
        init(0, 1);
        DubboAppender.doStart();
        DubboAppender.clear();

        // because the two interfaces are initialized, the ReferenceCountExchangeClient reference counter is 2
        ReferenceCountExchangeClient client = getReferenceClient(helloServiceInvoker);

        // close once, counter counts down from 2 to 1, no warning occurs
        client.close();
        Assertions.assertEquals("hello", helloService.hello());
        Assertions.assertEquals(0, LogUtil.findMessage(errorMsg), "should not warning message");

        // close twice, counter counts down from 1 to 0, no warning occurs
        client.close();

        // wait close done.
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Assertions.fail();
        }

        // client has been replaced with lazy client, close status is false because a new lazy client's exchange client
        // is null.
        Assertions.assertFalse(client.isClosed(), "client status close");
        // invoker status is available because the default value of associated lazy client's initial state is true.
        Assertions.assertTrue(helloServiceInvoker.isAvailable(), "invoker status unavailable");

        // due to the effect of LazyConnectExchangeClient, the client will be "revived" whenever there is a call.
        Assertions.assertEquals("hello", helloService.hello());
        Assertions.assertEquals(1, LogUtil.findMessage(errorMsg), "should warning message");

        // output one error every 5000 invocations.
        Assertions.assertEquals("hello", helloService.hello());
        Assertions.assertEquals(1, LogUtil.findMessage(errorMsg), "should warning message");

        DubboAppender.doStop();

        /**
         * This is the third time to close the same client. Under normal circumstances,
         * a client value should be closed once (that is, the shutdown operation is irreversible).
         * After closing, the value of the reference counter of the client has become -1.
         *
         * But this is a bit special, because after the client is closed twice, there are several calls to helloService,
         * that is, the client inside the ReferenceCountExchangeClient is actually active, so the third shutdown here is still effective,
         * let the resurrection After the client is really closed.
         */
        client.close();

        // close status is false because the lazy client's exchange client is null again after close().
        Assertions.assertFalse(client.isClosed(), "client status close");
        // invoker status is available because the default value of associated lazy client's initial state is true.
        Assertions.assertTrue(helloServiceInvoker.isAvailable(), "invoker status unavailable");

        // revive: initial the lazy client's exchange client again.
        Assertions.assertEquals("hello", helloService.hello());

        destroy();
    }

    /**
     * 内部调用 {@code export}。
     */
    @SuppressWarnings("unchecked")
    private void init(int connections, int shareConnections) {
        Assertions.assertTrue(connections >= 0);
        Assertions.assertTrue(shareConnections >= 1);

        int port = NetUtils.getAvailablePort();
        String params = CONNECTIONS_KEY + "=" + connections
                + "&" + SHARE_CONNECTIONS_KEY + "=" + shareConnections
                + "&" + LAZY_REQUEST_WITH_WARNING_KEY + "=" + "true";
        URL demoUrl = URL.valueOf("dubbo://127.0.0.1:" + port + "/demo?" + params);
        URL helloUrl = URL.valueOf("dubbo://127.0.0.1:" + port + "/hello?" + params);

        demoExporter = export(new DemoServiceImpl(), IDemoService.class, demoUrl);
        helloExporter = export(new HelloServiceImpl(), IHelloService.class, helloUrl);

        demoServiceInvoker = (Invoker<IDemoService>) referInvoker(IDemoService.class, demoUrl);
        demoService = proxy.getProxy(demoServiceInvoker);
        Assertions.assertEquals("demo", demoService.demo());

        helloServiceInvoker = (Invoker<IHelloService>) referInvoker(IHelloService.class, helloUrl);
        helloService = proxy.getProxy(helloServiceInvoker);
        Assertions.assertEquals("hello", helloService.hello());

        demoClient = getClient(demoServiceInvoker);
        helloClient = getClient(helloServiceInvoker);
    }

    /**
     * 执行期间释放 {@code demoServiceInvoker}。
     */
    private void destroy() {
        demoServiceInvoker.destroy();
        helloServiceInvoker.destroy();
        demoExporter.getInvoker().destroy();
        helloExporter.getInvoker().destroy();
    }

    /**
     * 读取客户端。
     * {@code invoker.getUrl().getParameter(CONNECTIONS_KEY, 1) == 1} 成立时返回 {@code getInvokerClient(invoker)}。
     *
     * @param invoker 调用器
     * @return 客户端
     */
    private ExchangeClient getClient(Invoker<?> invoker) {
        if (invoker.getUrl().getParameter(CONNECTIONS_KEY, 1) == 1) {
            return getInvokerClient(invoker);
        } else {
            ReferenceCountExchangeClient client = getReferenceClient(invoker);
            try {
                Field clientField = ReferenceCountExchangeClient.class.getDeclaredField("client");
                clientField.setAccessible(true);
                return (ExchangeClient) clientField.get(client);
            } catch (Exception e) {
                e.printStackTrace();
                Assertions.fail(e.getMessage());
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * 读取服务引用客户端。结果取自 {@code getReferenceClientList(invoker).get(0)}。
     *
     * @param invoker 调用器
     * @return 服务引用客户端
     */
    private ReferenceCountExchangeClient getReferenceClient(Invoker<?> invoker) {
        return getReferenceClientList(invoker).get(0);
    }

    /**
     * 读取服务引用客户端列表。其中读取调用器客户端列表的步骤交给 {@link #getInvokerClientList}。
     *
     * @param invoker 调用器
     * @return 服务引用客户端列表
     */
    private List<ReferenceCountExchangeClient> getReferenceClientList(Invoker<?> invoker) {
        List<ExchangeClient> invokerClientList = getInvokerClientList(invoker);

        List<ReferenceCountExchangeClient> referenceCountExchangeClientList = new ArrayList<>(invokerClientList.size());
        for (ExchangeClient exchangeClient : invokerClientList) {
            Assertions.assertTrue(exchangeClient instanceof ReferenceCountExchangeClient);
            referenceCountExchangeClientList.add((ReferenceCountExchangeClient) exchangeClient);
        }

        return referenceCountExchangeClientList;
    }

    /**
     * 读取调用器客户端。结果取自 {@code getInvokerClientList(invoker).get(0)}。
     *
     * @param invoker 调用器
     * @return 调用器客户端
     */
    private ExchangeClient getInvokerClient(Invoker<?> invoker) {
        return getInvokerClientList(invoker).get(0);
    }

    /**
     * 读取调用器客户端列表。相关处理委托给 {@code clientField.setAccessible}。
     *
     * @param invoker 调用器
     * @return 调用器客户端列表
     */
    private List<ExchangeClient> getInvokerClientList(Invoker<?> invoker) {
        @SuppressWarnings("rawtypes")
        DubboInvoker dInvoker = (DubboInvoker) invoker;
        try {
            Field clientField = DubboInvoker.class.getDeclaredField("clientsProvider");
            clientField.setAccessible(true);
            ClientsProvider clientsProvider = (ClientsProvider) clientField.get(dInvoker);
            List<? extends ExchangeClient> clients = clientsProvider.getClients();

            List<ExchangeClient> clientList = new ArrayList<ExchangeClient>(clients.size());
            for (ExchangeClient client : clients) {
                clientList.add(client);
            }

            // sorting makes it easy to compare between lists
            Collections.sort(clientList, Comparator.comparing(c -> Integer.valueOf(Objects.hashCode(c))));

            return clientList;

        } catch (Exception e) {
            e.printStackTrace();
            Assertions.fail(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * 供经典 Dubbo 协议调用测试使用的 {@code IDemoService}。可从 {@code demo} 访问这个对象。
     */
    public interface IDemoService {
        /**
         * 测试服务的 {@code demo} 契约。调用方接收 {@code String} 类型的结果。
         */
        String demo();
    }

    /**
     * 供经典 Dubbo 协议调用测试使用的 {@code IHelloService}。可从 {@code hello} 访问这个对象。
     */
    public interface IHelloService {
        /**
         * 测试服务的 {@code hello} 契约。调用方接收 {@code String} 类型的结果。
         */
        String hello();
    }

    /**
     * 测试使用的 {@code DemoServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.dubbo.ReferenceCountExchangeClientTest.IDemoService} 作为协作契约。
     */
    public class DemoServiceImpl implements IDemoService {
        /**
         * 该实现固定返回 {@code "demo"}。
         */
        public String demo() {
            return "demo";
        }
    }

    /**
     * 测试使用的 {@code HelloServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.dubbo.ReferenceCountExchangeClientTest.IHelloService} 作为协作契约。
     */
    public class HelloServiceImpl implements IHelloService {
        /**
         * 该实现固定返回 {@code "hello"}。
         */
        public String hello() {
            return "hello";
        }
    }
}
