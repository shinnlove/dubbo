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
package org.apache.dubbo.config;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;

import java.io.File;
import java.nio.file.Path;
import java.util.Collections;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@link org.apache.dubbo.config.AbstractInterfaceConfig} 的测试。
 * 可从 {@code checkStub1} 查看测试输入和断言。
 */
class AbstractInterfaceConfigTest {

    /**
     * 执行用例前调用 {@code folder.resolve}，准备测试环境。
     */
    @BeforeAll
    public static void setUp(@TempDir Path folder) {
        File dubboProperties = folder.resolve(CommonConstants.DubboProperty.DUBBO_PROPERTIES_KEY)
                .toFile();
        SystemPropertyConfigUtils.setSystemProperty(
                CommonConstants.DubboProperty.DUBBO_PROPERTIES_KEY, dubboProperties.getAbsolutePath());
    }

    /**
     * 用例结束后调用 {@code SystemPropertyConfigUtils.clearSystemProperty}，完成测试清理。
     */
    @AfterAll
    public static void tearDown() {
        SystemPropertyConfigUtils.clearSystemProperty(CommonConstants.DubboProperty.DUBBO_PROPERTIES_KEY);
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void checkStub1() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            InterfaceConfig interfaceConfig = new InterfaceConfig();
            interfaceConfig.setLocal(GreetingLocal1.class.getName());
            interfaceConfig.checkStubAndLocal(Greeting.class);
        });
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void checkStub2() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            InterfaceConfig interfaceConfig = new InterfaceConfig();
            interfaceConfig.setLocal(GreetingLocal2.class.getName());
            interfaceConfig.checkStubAndLocal(Greeting.class);
        });
    }

    /**
     * 本用例执行 {@code interfaceConfig.checkStubAndLocal}。
     * 同时涉及 {@code interfaceConfig.setLocal}。
     */
    @Test
    void checkStub3() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setLocal(GreetingLocal3.class.getName());
        interfaceConfig.checkStubAndLocal(Greeting.class);
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void checkStub4() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            InterfaceConfig interfaceConfig = new InterfaceConfig();
            interfaceConfig.setStub(GreetingLocal1.class.getName());
            interfaceConfig.checkStubAndLocal(Greeting.class);
        });
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void checkStub5() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            InterfaceConfig interfaceConfig = new InterfaceConfig();
            interfaceConfig.setStub(GreetingLocal2.class.getName());
            interfaceConfig.checkStubAndLocal(Greeting.class);
        });
    }

    /**
     * 本用例执行 {@code interfaceConfig.checkStubAndLocal}。
     * 同时涉及 {@code interfaceConfig.setStub}。
     */
    @Test
    void checkStub6() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setStub(GreetingLocal3.class.getName());
        interfaceConfig.checkStubAndLocal(Greeting.class);
    }

    /**
     * 核对 {@code interfaceConfig.getLocal()} 的结果，预期为 {@code "GreetingMock"}。
     */
    @Test
    void testLocal() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setLocal((Boolean) null);
        Assertions.assertNull(interfaceConfig.getLocal());
        interfaceConfig.setLocal(true);
        Assertions.assertEquals("true", interfaceConfig.getLocal());
        interfaceConfig.setLocal("GreetingMock");
        Assertions.assertEquals("GreetingMock", interfaceConfig.getLocal());
    }

    /**
     * 核对 {@code interfaceConfig.getStub()} 的结果，预期为 {@code "GreetingMock"}。
     */
    @Test
    void testStub() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setStub((Boolean) null);
        Assertions.assertNull(interfaceConfig.getStub());
        interfaceConfig.setStub(true);
        Assertions.assertEquals("true", interfaceConfig.getStub());
        interfaceConfig.setStub("GreetingMock");
        Assertions.assertEquals("GreetingMock", interfaceConfig.getStub());
    }

    /**
     * 核对 {@code interfaceConfig.getCluster()} 的结果，预期为 {@code "mockcluster"}。
     */
    @Test
    void testCluster() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setCluster("mockcluster");
        Assertions.assertEquals("mockcluster", interfaceConfig.getCluster());
    }

    /**
     * 核对 {@code interfaceConfig.getProxy()} 的结果，预期为 {@code "mockproxyfactory"}。
     */
    @Test
    void testProxy() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setProxy("mockproxyfactory");
        Assertions.assertEquals("mockproxyfactory", interfaceConfig.getProxy());
    }

    /**
     * 核对 {@code interfaceConfig.getConnections().intValue()} 的结果，预期为 {@code 1}。
     */
    @Test
    void testConnections() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setConnections(1);
        Assertions.assertEquals(1, interfaceConfig.getConnections().intValue());
    }

    /**
     * 核对 {@code interfaceConfig.getFilter()} 的结果，预期为 {@code "mockfilter"}。
     */
    @Test
    void testFilter() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setFilter("mockfilter");
        Assertions.assertEquals("mockfilter", interfaceConfig.getFilter());
    }

    /**
     * 核对 {@code interfaceConfig.getListener()} 的结果，预期为 {@code "mockinvokerlistener"}。
     */
    @Test
    void testListener() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setListener("mockinvokerlistener");
        Assertions.assertEquals("mockinvokerlistener", interfaceConfig.getListener());
    }

    /**
     * 核对 {@code interfaceConfig.getLayer()} 的结果，预期为 {@code "layer"}。
     */
    @Test
    void testLayer() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setLayer("layer");
        Assertions.assertEquals("layer", interfaceConfig.getLayer());
    }

    /**
     * 验证{@code interfaceConfig.getApplication()} 与 {@code applicationConfig} 引用同一对象。
     */
    @Test
    void testApplication() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        ApplicationConfig applicationConfig = new ApplicationConfig("AbstractInterfaceConfigTest");
        interfaceConfig.setApplication(applicationConfig);
        Assertions.assertSame(applicationConfig, interfaceConfig.getApplication());
    }

    /**
     * 验证{@code interfaceConfig.getModule()} 与 {@code moduleConfig} 引用同一对象。
     */
    @Test
    void testModule() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        ModuleConfig moduleConfig = new ModuleConfig();
        interfaceConfig.setModule(moduleConfig);
        Assertions.assertSame(moduleConfig, interfaceConfig.getModule());
    }

    /**
     * 验证{@code interfaceConfig.getRegistry()} 与 {@code registryConfig} 引用同一对象。
     */
    @Test
    void testRegistry() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        RegistryConfig registryConfig = new RegistryConfig();
        interfaceConfig.setRegistry(registryConfig);
        Assertions.assertSame(registryConfig, interfaceConfig.getRegistry());
    }

    /**
     * 验证{@code interfaceConfig.getRegistries().get(0)} 与 {@code registryConfig} 引用同一对象。
     */
    @Test
    void testRegistries() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        RegistryConfig registryConfig = new RegistryConfig();
        interfaceConfig.setRegistries(Collections.singletonList(registryConfig));
        Assertions.assertEquals(1, interfaceConfig.getRegistries().size());
        Assertions.assertSame(registryConfig, interfaceConfig.getRegistries().get(0));
    }

    /**
     * 验证{@code interfaceConfig.getMonitor()} 与 {@code monitorConfig} 引用同一对象。
     */
    @Test
    void testMonitor() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setMonitor("monitor-addr");
        Assertions.assertEquals("monitor-addr", interfaceConfig.getMonitor().getAddress());
        MonitorConfig monitorConfig = new MonitorConfig();
        monitorConfig.setAddress("monitor-addr");
        interfaceConfig.setMonitor(monitorConfig);
        Assertions.assertSame(monitorConfig, interfaceConfig.getMonitor());
    }

    /**
     * 核对 {@code interfaceConfig.getOwner()} 的结果，预期为 {@code "owner"}。
     */
    @Test
    void testOwner() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setOwner("owner");
        Assertions.assertEquals("owner", interfaceConfig.getOwner());
    }

    /**
     * 核对 {@code interfaceConfig.getCallbacks().intValue()} 的结果，预期为 {@code 2}。
     */
    @Test
    void testCallbacks() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setCallbacks(2);
        Assertions.assertEquals(2, interfaceConfig.getCallbacks().intValue());
    }

    /**
     * 核对 {@code interfaceConfig.getOnconnect()} 的结果，预期为 {@code "onConnect"}。
     */
    @Test
    void testOnconnect() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setOnconnect("onConnect");
        Assertions.assertEquals("onConnect", interfaceConfig.getOnconnect());
    }

    /**
     * 核对 {@code interfaceConfig.getOndisconnect()} 的结果，预期为 {@code "onDisconnect"}。
     */
    @Test
    void testOndisconnect() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setOndisconnect("onDisconnect");
        Assertions.assertEquals("onDisconnect", interfaceConfig.getOndisconnect());
    }

    /**
     * 核对 {@code interfaceConfig.getScope()} 的结果，预期为 {@code "scope"}。
     */
    @Test
    void testScope() {
        InterfaceConfig interfaceConfig = new InterfaceConfig();
        interfaceConfig.setScope("scope");
        Assertions.assertEquals("scope", interfaceConfig.getScope());
    }

    /**
     * 验证 {@code verifyResult2} 为假。
     */
    @Test
    void testVerifyMethod() {
        InterfaceConfig2 interfaceConfig2 = new InterfaceConfig2();
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setTimeout(5000);
        methodConfig.setName("sayHello");
        Class<?> clazz = Greeting.class;
        boolean verifyResult = interfaceConfig2.verifyMethodConfig(methodConfig, clazz, false);
        Assertions.assertTrue(verifyResult);

        boolean verifyResult2 = interfaceConfig2.verifyMethodConfig(methodConfig, clazz, true);
        Assertions.assertFalse(verifyResult2);
    }

    /**
     * 测试使用的 {@code InterfaceConfig2}，以 {@link org.apache.dubbo.config.AbstractInterfaceConfig} 作为协作契约。
     */
    public static class InterfaceConfig2 extends AbstractInterfaceConfig {
        /**
         * 此实现固定返回 {@code false}。
         *
         * @return 条件是否成立
         */
        @Override
        protected boolean isNeedCheckMethod() {
            return false;
        }
    }

    /**
     * 测试使用的 {@code InterfaceConfig}，以 {@link org.apache.dubbo.config.AbstractInterfaceConfig} 作为协作契约。
     */
    public static class InterfaceConfig extends AbstractInterfaceConfig {}
}
