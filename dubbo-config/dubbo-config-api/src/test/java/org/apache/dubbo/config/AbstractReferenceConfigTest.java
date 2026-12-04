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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.rpc.cluster.router.condition.ConditionStateRouterFactory;
import org.apache.dubbo.rpc.cluster.router.condition.config.AppStateRouterFactory;
import org.apache.dubbo.rpc.cluster.router.state.StateRouterFactory;
import org.apache.dubbo.rpc.cluster.router.tag.TagStateRouterFactory;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.GENERIC_SERIALIZATION_NATIVE_JAVA;
import static org.apache.dubbo.common.constants.CommonConstants.INVOKER_LISTENER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REFERENCE_FILTER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.STUB_EVENT_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.CLUSTER_STICKY_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.ROUTER_KEY;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasValue;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link org.apache.dubbo.config.AbstractReferenceConfig} 的测试。
 * 可从 {@code testCheck} 查看测试输入和断言。
 */
class AbstractReferenceConfigTest {

    /**
     * 用例结束后调用 {@code FrameworkModel.destroyAll}，完成测试清理。
     */
    @AfterAll
    public static void afterAll() throws Exception {
        FrameworkModel.destroyAll();
    }

    /**
     * 本用例执行 {@code referenceConfig.isCheck}。
     * 同时涉及 {@code referenceConfig.setCheck}。
     */
    @Test
    void testCheck() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setCheck(true);
        assertThat(referenceConfig.isCheck(), is(true));
    }

    /**
     * 本用例执行 {@code referenceConfig.isInit}。同时涉及 {@code referenceConfig.setInit}。
     */
    @Test
    void testInit() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setInit(true);
        assertThat(referenceConfig.isInit(), is(true));
    }

    /**
     * 本用例执行 {@code AbstractInterfaceConfig.appendParameters}。
     * 同时涉及 {@code referenceConfig.setGeneric}。
     */
    @Test
    void testGeneric() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setGeneric(true);
        assertThat(referenceConfig.isGeneric(), is(true));
        Map<String, String> parameters = new HashMap<String, String>();
        AbstractInterfaceConfig.appendParameters(parameters, referenceConfig);
        // FIXME: not sure why AbstractReferenceConfig has both isGeneric and getGeneric
        assertThat(parameters, hasKey("generic"));
    }

    /**
     * 本用例执行 {@code referenceConfig.isInjvm}。
     * 同时涉及 {@code referenceConfig.setInjvm}。
     */
    @Test
    void testInjvm() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setInjvm(true);
        assertThat(referenceConfig.isInjvm(), is(true));
    }

    /**
     * 本用例执行 {@code AbstractInterfaceConfig.appendParameters}。
     * 同时涉及 {@code referenceConfig.setFilter}。
     */
    @Test
    void testFilter() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setFilter("mockfilter");
        assertThat(referenceConfig.getFilter(), equalTo("mockfilter"));
        Map<String, String> parameters = new HashMap<String, String>();
        parameters.put(REFERENCE_FILTER_KEY, "prefilter");
        AbstractInterfaceConfig.appendParameters(parameters, referenceConfig);
        assertThat(parameters, hasValue("prefilter,mockfilter"));
    }

    /**
     * 本用例执行 {@code routerFactories.stream}。
     * 同时涉及 {@code referenceConfig.setRouter}。
     */
    @Test
    void testRouter() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setRouter("condition");
        assertThat(referenceConfig.getRouter(), equalTo("condition"));
        Map<String, String> parameters = new HashMap<String, String>();
        parameters.put(ROUTER_KEY, "tag");
        AbstractInterfaceConfig.appendParameters(parameters, referenceConfig);
        assertThat(parameters, hasValue("tag,condition"));
        URL url = mock(URL.class);
        when(url.getParameter(ROUTER_KEY)).thenReturn("condition");
        List<StateRouterFactory> routerFactories =
                ExtensionLoader.getExtensionLoader(StateRouterFactory.class).getActivateExtension(url, ROUTER_KEY);
        assertThat(
                routerFactories.stream()
                        .anyMatch(routerFactory -> routerFactory.getClass().equals(ConditionStateRouterFactory.class)),
                is(true));
        when(url.getParameter(ROUTER_KEY)).thenReturn("-tag,-app");
        routerFactories =
                ExtensionLoader.getExtensionLoader(StateRouterFactory.class).getActivateExtension(url, ROUTER_KEY);
        assertThat(
                routerFactories.stream()
                        .allMatch(routerFactory -> !routerFactory.getClass().equals(TagStateRouterFactory.class)
                                && !routerFactory.getClass().equals(AppStateRouterFactory.class)),
                is(true));
    }

    /**
     * 本用例执行 {@code AbstractInterfaceConfig.appendParameters}。
     * 同时涉及 {@code referenceConfig.setListener}。
     */
    @Test
    void testListener() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setListener("mockinvokerlistener");
        assertThat(referenceConfig.getListener(), equalTo("mockinvokerlistener"));
        Map<String, String> parameters = new HashMap<String, String>();
        parameters.put(INVOKER_LISTENER_KEY, "prelistener");
        AbstractInterfaceConfig.appendParameters(parameters, referenceConfig);
        assertThat(parameters, hasValue("prelistener,mockinvokerlistener"));
    }

    /**
     * 本用例执行 {@code referenceConfig.getLazy}。
     * 同时涉及 {@code referenceConfig.setLazy}。
     */
    @Test
    void testLazy() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setLazy(true);
        assertThat(referenceConfig.getLazy(), is(true));
    }

    /**
     * 本用例执行 {@code referenceConfig.getStubevent}。
     * 同时涉及 {@code referenceConfig.setOnconnect}。
     */
    @Test
    void testOnconnect() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setOnconnect("onConnect");
        assertThat(referenceConfig.getOnconnect(), equalTo("onConnect"));
        assertThat(referenceConfig.getStubevent(), is(true));
    }

    /**
     * 本用例执行 {@code referenceConfig.getStubevent}。
     * 同时涉及 {@code referenceConfig.setOndisconnect}。
     */
    @Test
    void testOndisconnect() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setOndisconnect("onDisconnect");
        assertThat(referenceConfig.getOndisconnect(), equalTo("onDisconnect"));
        assertThat(referenceConfig.getStubevent(), is(true));
    }

    /**
     * 本用例执行 {@code AbstractInterfaceConfig.appendParameters}。
     * 同时涉及 {@code referenceConfig.setOnconnect}。
     */
    @Test
    void testStubevent() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setOnconnect("onConnect");
        Map<String, String> parameters = new HashMap<String, String>();
        AbstractInterfaceConfig.appendParameters(parameters, referenceConfig);
        assertThat(parameters, hasKey(STUB_EVENT_KEY));
    }

    /**
     * 本用例执行 {@code referenceConfig.getReconnect}。
     * 同时涉及 {@code referenceConfig.setReconnect}。
     */
    @Test
    void testReconnect() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setReconnect("reconnect");
        Map<String, String> parameters = new HashMap<String, String>();
        AbstractInterfaceConfig.appendParameters(parameters, referenceConfig);
        assertThat(referenceConfig.getReconnect(), equalTo("reconnect"));
        assertThat(parameters, hasKey(Constants.RECONNECT_KEY));
    }

    /**
     * 本用例执行 {@code referenceConfig.getSticky}。
     * 同时涉及 {@code referenceConfig.setSticky}。
     */
    @Test
    void testSticky() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setSticky(true);
        Map<String, String> parameters = new HashMap<String, String>();
        AbstractInterfaceConfig.appendParameters(parameters, referenceConfig);
        assertThat(referenceConfig.getSticky(), is(true));
        assertThat(parameters, hasKey(CLUSTER_STICKY_KEY));
    }

    /**
     * 本用例执行 {@code referenceConfig.getVersion}。
     * 同时涉及 {@code referenceConfig.setVersion}。
     */
    @Test
    void testVersion() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setVersion("version");
        assertThat(referenceConfig.getVersion(), equalTo("version"));
    }

    /**
     * 本用例执行 {@code referenceConfig.getGroup}。
     * 同时涉及 {@code referenceConfig.setGroup}。
     */
    @Test
    void testGroup() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setGroup("group");
        assertThat(referenceConfig.getGroup(), equalTo("group"));
    }

    /**
     * 验证 {@code referenceConfig2.getGeneric()} 为空。
     */
    @Test
    void testGenericOverride() {
        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setGeneric("false");
        referenceConfig.refresh();
        Assertions.assertFalse(referenceConfig.isGeneric());
        Assertions.assertEquals("false", referenceConfig.getGeneric());

        ReferenceConfig referenceConfig1 = new ReferenceConfig();
        referenceConfig1.setGeneric(GENERIC_SERIALIZATION_NATIVE_JAVA);
        referenceConfig1.refresh();
        Assertions.assertEquals(GENERIC_SERIALIZATION_NATIVE_JAVA, referenceConfig1.getGeneric());
        Assertions.assertTrue(referenceConfig1.isGeneric());

        ReferenceConfig referenceConfig2 = new ReferenceConfig();
        referenceConfig2.refresh();
        Assertions.assertNull(referenceConfig2.getGeneric());
    }

    /**
     * 测试使用的 {@code ReferenceConfig}，以 {@link org.apache.dubbo.config.AbstractReferenceConfig} 作为协作契约。
     */
    private static class ReferenceConfig extends AbstractReferenceConfig {}
}
