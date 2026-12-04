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
package org.apache.dubbo.rpc.protocol.dubbo.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.ProxyFactory;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.service.GenericService;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * {@code EnumBak} 的测试。可从 {@code testNormal} 查看测试输入和断言。
 */
public class EnumBak {

    /** 记录 EnumBak 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(EnumBak.class);

    /** 测试使用的协议。 */
    private Protocol protocol =
            ExtensionLoader.getExtensionLoader(Protocol.class).getAdaptiveExtension();

    /** 测试使用的代理对象。 */
    private ProxyFactory proxy =
            ExtensionLoader.getExtensionLoader(ProxyFactory.class).getAdaptiveExtension();

    /**
     * 核对 {@code demoProxy.getInt(Integer.MIN_VALUE)} 的结果，预期为 {@code Integer.MIN_VALUE}。
     */
    @Test
    public void testNormal() {
        int port = NetUtils.getAvailablePort();
        URL serviceurl = URL.valueOf("dubbo://127.0.0.1:" + port + "/test?proxy=jdk"
                + "&interface=" + DemoService.class.getName()
                + "&timeout=" + Integer.MAX_VALUE);
        DemoService demo = new DemoServiceImpl();

        ApplicationModel.defaultModel()
                .getDefaultModule()
                .getServiceRepository()
                .registerService("test", DemoService.class);

        Invoker<DemoService> invoker = proxy.getInvoker(demo, DemoService.class, serviceurl);
        protocol.export(invoker);

        URL consumerurl = serviceurl;
        Invoker<DemoService> reference = protocol.refer(DemoService.class, consumerurl);
        DemoService demoProxy = (DemoService) proxy.getProxy(reference);
        Assertions.assertEquals(Integer.MIN_VALUE, demoProxy.getInt(Integer.MIN_VALUE));

        reference.destroy();
    }

    /**
     * 本用例执行 {@code proxy.getInvoker}。同时涉及 {@code NetUtils.getAvailablePort}。
     */
    @Disabled
    @Test
    public void testExportService() throws InterruptedException {
        int port = NetUtils.getAvailablePort();
        URL serviceurl = URL.valueOf("dubbo://127.0.0.1:" + port + "/test?proxy=jdk&timeout=" + Integer.MAX_VALUE);
        DemoService demo = new DemoServiceImpl();
        Invoker<DemoService> invoker = proxy.getInvoker(demo, DemoService.class, serviceurl);
        protocol.export(invoker);
        synchronized (EnumBak.class) {
            EnumBak.class.wait();
        }

        //        URL consumerurl = serviceurl;
        //        Invoker<DemoService> reference = protocol.refer(DemoService.class, consumerurl);
        //        DemoService demoProxy = (DemoService)proxyFactory.createProxy(reference);
        ////        System.out.println(demoProxy.getThreadName());
        //        System.out.println("byte:"+demoProxy.getbyte((byte)-128));
        //
        //        invoker.destroy();
        //        reference.destroy();
    }

    /**
     * 核对 {@code type} 的结果，预期为 {@code Type.High}。
     */
    @Test
    public void testNormalEnum() {
        int port = NetUtils.getAvailablePort();
        URL serviceurl = URL.valueOf("dubbo://127.0.0.1:" + port + "/test?timeout=" + Integer.MAX_VALUE);
        DemoService demo = new DemoServiceImpl();

        ApplicationModel.defaultModel()
                .getDefaultModule()
                .getServiceRepository()
                .registerService("test", DemoService.class);

        Invoker<DemoService> invoker = proxy.getInvoker(demo, DemoService.class, serviceurl);
        protocol.export(invoker);

        URL consumerurl = serviceurl;
        Invoker<DemoService> reference = protocol.refer(DemoService.class, consumerurl);
        DemoService demoProxy = (DemoService) proxy.getProxy(reference);
        Type type = demoProxy.enumlength(Type.High);
        Assertions.assertEquals(Type.High, type);

        invoker.destroy();
        reference.destroy();
    }

    // verify compatibility when 2.0.5 invokes 2.0.3
    /**
     * 核对 {@code type} 的结果，预期为 {@code Type.High}。
     */
    @Disabled
    @Test
    public void testEnumCompat() {
        int port = NetUtils.getAvailablePort();
        URL consumerurl = URL.valueOf("dubbo://127.0.0.1:" + port + "/test?timeout=" + Integer.MAX_VALUE);

        ApplicationModel.defaultModel()
                .getDefaultModule()
                .getServiceRepository()
                .registerService(DemoService.class);

        Invoker<DemoService> reference = protocol.refer(DemoService.class, consumerurl);
        DemoService demoProxy = (DemoService) proxy.getProxy(reference);
        Type type = demoProxy.enumlength(Type.High);
        Assertions.assertEquals(Type.High, type);
        reference.destroy();
    }

    // verify compatibility when 2.0.5 invokes 2.0.3
    /**
     * 本用例执行 {@code protocol.refer}。同时涉及 {@code NetUtils.getAvailablePort}。
     */
    @Disabled
    @Test
    public void testGenricEnumCompat() {
        int port = NetUtils.getAvailablePort();
        URL consumerurl = URL.valueOf("dubbo://127.0.0.1:" + port + "/test?timeout=" + Integer.MAX_VALUE);
        Invoker<GenericService> reference = protocol.refer(GenericService.class, consumerurl);

        GenericService demoProxy = (GenericService) proxy.getProxy(reference);
        Object obj = demoProxy.$invoke(
                "enumlength", new String[] {Type[].class.getName()}, new Object[] {new Type[] {Type.High, Type.High}});
        logger.info("obj----------> {}", obj);
        reference.destroy();
    }

    // verify compatibility when 2.0.5 invokes 2.0.3, enum in custom parameter
    /**
     * 本用例执行 {@code protocol.refer}。同时涉及 {@code NetUtils.getAvailablePort}。
     */
    @Disabled
    @Test
    public void testGenricCustomArg() {

        int port = NetUtils.getAvailablePort();
        URL consumerurl = URL.valueOf("dubbo://127.0.0.1:" + port + "/test?timeout=2000000");
        Invoker<GenericService> reference = protocol.refer(GenericService.class, consumerurl);

        GenericService demoProxy = (GenericService) proxy.getProxy(reference);
        Map<String, Object> arg = new HashMap<String, Object>();
        arg.put("type", "High");
        arg.put("name", "hi");

        Object obj = demoProxy.$invoke("get", new String[] {"org.apache.dubbo.rpc.CustomArgument"}, new Object[] {arg});
        logger.info("obj----------> {}", obj);
        reference.destroy();
    }

    /**
     * 本用例执行 {@code proxy.getInvoker}。同时涉及 {@code NetUtils.getAvailablePort}。
     */
    @Disabled
    @Test
    public void testGenericExport() throws InterruptedException {
        int port = NetUtils.getAvailablePort();
        // port = 20880;
        URL serviceurl = URL.valueOf("dubbo://127.0.0.1:" + port + "/test?timeout=" + Integer.MAX_VALUE);
        DemoService demo = new DemoServiceImpl();
        Invoker<DemoService> invoker = proxy.getInvoker(demo, DemoService.class, serviceurl);
        protocol.export(invoker);

        // SERVER
        Thread.sleep(Integer.MAX_VALUE);
    }

    /**
     * 本用例执行 {@code proxy.getInvoker}。同时涉及 {@code NetUtils.getAvailablePort}。
     */
    @Disabled
    @Test
    public void testGenericEnum() throws InterruptedException {
        int port = NetUtils.getAvailablePort();
        URL serviceurl = URL.valueOf("dubbo://127.0.0.1:" + port + "/test?timeout=" + Integer.MAX_VALUE);
        DemoService demo = new DemoServiceImpl();
        Invoker<DemoService> invoker = proxy.getInvoker(demo, DemoService.class, serviceurl);
        protocol.export(invoker);

        URL consumerurl = serviceurl;

        Invoker<GenericService> reference = protocol.refer(GenericService.class, consumerurl);

        GenericService demoProxy = (GenericService) proxy.getProxy(reference);
        Object obj = demoProxy.$invoke(
                "enumlength", new String[] {Type[].class.getName()}, new Object[] {new Type[] {Type.High, Type.High}});
        logger.info("obj----------> {}", obj);

        invoker.destroy();
        reference.destroy();
    }
}
