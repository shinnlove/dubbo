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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.EXPORTER_LISTENER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SERVICE_FILTER_KEY;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * {@link org.apache.dubbo.config.AbstractServiceConfig} 的测试。
 * 可从 {@code testVersion} 查看测试输入和断言。
 */
class AbstractServiceConfigTest {
    /**
     * 本用例执行 {@code serviceConfig.getVersion}。
     * 同时涉及 {@code serviceConfig.setVersion}。
     */
    @Test
    void testVersion() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setVersion("version");
        assertThat(serviceConfig.getVersion(), equalTo("version"));
    }

    /**
     * 本用例执行 {@code serviceConfig.getGroup}。同时涉及 {@code serviceConfig.setGroup}。
     */
    @Test
    void testGroup() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setGroup("group");
        assertThat(serviceConfig.getGroup(), equalTo("group"));
    }

    /**
     * 本用例执行 {@code serviceConfig.getDelay}。同时涉及 {@code serviceConfig.setDelay}。
     */
    @Test
    void testDelay() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setDelay(1000);
        assertThat(serviceConfig.getDelay(), equalTo(1000));
    }

    /**
     * 本用例执行 {@code serviceConfig.getExport}。
     * 同时涉及 {@code serviceConfig.setExport}。
     */
    @Test
    void testExport() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setExport(true);
        assertThat(serviceConfig.getExport(), is(true));
    }

    /**
     * 本用例执行 {@code serviceConfig.getWeight}。
     * 同时涉及 {@code serviceConfig.setWeight}。
     */
    @Test
    void testWeight() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setWeight(500);
        assertThat(serviceConfig.getWeight(), equalTo(500));
    }

    /**
     * 本用例执行 {@code AbstractServiceConfig.appendParameters}。
     * 同时涉及 {@code serviceConfig.setDocument}。
     */
    @Test
    void testDocument() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setDocument("http://dubbo.apache.org");
        assertThat(serviceConfig.getDocument(), equalTo("http://dubbo.apache.org"));
        Map<String, String> parameters = new HashMap<String, String>();
        AbstractServiceConfig.appendParameters(parameters, serviceConfig);
        assertThat(parameters, hasEntry("document", "http%3A%2F%2Fdubbo.apache.org"));
    }

    /**
     * 本用例执行 {@code serviceConfig.getToken}。同时涉及 {@code serviceConfig.setToken}。
     */
    @Test
    void testToken() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setToken("token");
        assertThat(serviceConfig.getToken(), equalTo("token"));
        serviceConfig.setToken((Boolean) null);
        assertThat(serviceConfig.getToken(), nullValue());
        serviceConfig.setToken(true);
        assertThat(serviceConfig.getToken(), is("true"));
    }

    /**
     * 本用例执行 {@code serviceConfig.isDeprecated}。
     * 同时涉及 {@code serviceConfig.setDeprecated}。
     */
    @Test
    void testDeprecated() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setDeprecated(true);
        assertThat(serviceConfig.isDeprecated(), is(true));
    }

    /**
     * 本用例执行 {@code serviceConfig.isDynamic}。
     * 同时涉及 {@code serviceConfig.setDynamic}。
     */
    @Test
    void testDynamic() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setDynamic(true);
        assertThat(serviceConfig.isDynamic(), is(true));
    }

    /**
     * 本用例执行 {@code serviceConfig.getProtocols}。
     * 同时涉及 {@code serviceConfig.getProtocol}。
     */
    @Test
    void testProtocol() {
        ServiceConfig serviceConfig = new ServiceConfig();
        assertThat(serviceConfig.getProtocol(), nullValue());
        serviceConfig.setProtocol(new ProtocolConfig());
        assertThat(serviceConfig.getProtocol(), notNullValue());
        serviceConfig.setProtocols(new ArrayList<>(Collections.singletonList(new ProtocolConfig())));
        assertThat(serviceConfig.getProtocols(), hasSize(1));
    }

    /**
     * 本用例执行 {@code serviceConfig.getAccesslog}。
     * 同时涉及 {@code serviceConfig.setAccesslog}。
     */
    @Test
    void testAccesslog() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setAccesslog("access.log");
        assertThat(serviceConfig.getAccesslog(), equalTo("access.log"));
        serviceConfig.setAccesslog((Boolean) null);
        assertThat(serviceConfig.getAccesslog(), nullValue());
        serviceConfig.setAccesslog(true);
        assertThat(serviceConfig.getAccesslog(), equalTo("true"));
    }

    /**
     * 本用例执行 {@code serviceConfig.getExecutes}。
     * 同时涉及 {@code serviceConfig.setExecutes}。
     */
    @Test
    void testExecutes() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setExecutes(10);
        assertThat(serviceConfig.getExecutes(), equalTo(10));
    }

    /**
     * 本用例执行 {@code AbstractServiceConfig.appendParameters}。
     * 同时涉及 {@code serviceConfig.setFilter}。
     */
    @Test
    void testFilter() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setFilter("mockfilter");
        assertThat(serviceConfig.getFilter(), equalTo("mockfilter"));
        Map<String, String> parameters = new HashMap<String, String>();
        parameters.put(SERVICE_FILTER_KEY, "prefilter");
        AbstractServiceConfig.appendParameters(parameters, serviceConfig);
        assertThat(parameters, hasEntry(SERVICE_FILTER_KEY, "prefilter,mockfilter"));
    }

    /**
     * 本用例执行 {@code AbstractServiceConfig.appendParameters}。
     * 同时涉及 {@code serviceConfig.setListener}。
     */
    @Test
    void testListener() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setListener("mockexporterlistener");
        assertThat(serviceConfig.getListener(), equalTo("mockexporterlistener"));
        Map<String, String> parameters = new HashMap<String, String>();
        parameters.put(EXPORTER_LISTENER_KEY, "prelistener");
        AbstractServiceConfig.appendParameters(parameters, serviceConfig);
        assertThat(parameters, hasEntry(EXPORTER_LISTENER_KEY, "prelistener,mockexporterlistener"));
    }

    /**
     * 本用例执行 {@code serviceConfig.isRegister}。
     * 同时涉及 {@code serviceConfig.setRegister}。
     */
    @Test
    void testRegister() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setRegister(true);
        assertThat(serviceConfig.isRegister(), is(true));
    }

    /**
     * 本用例执行 {@code serviceConfig.getWarmup}。
     * 同时涉及 {@code serviceConfig.setWarmup}。
     */
    @Test
    void testWarmup() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setWarmup(100);
        assertThat(serviceConfig.getWarmup(), equalTo(100));
    }

    /**
     * 本用例执行 {@code serviceConfig.getSerialization}。
     * 同时涉及 {@code serviceConfig.setSerialization}。
     */
    @Test
    void testSerialization() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setSerialization("serialization");
        assertThat(serviceConfig.getSerialization(), equalTo("serialization"));
    }

    /**
     * 本用例执行 {@code serviceConfig.getPreferSerialization}。
     * 同时涉及 {@code serviceConfig.setPreferSerialization}。
     */
    @Test
    void testPreferSerialization() {
        ServiceConfig serviceConfig = new ServiceConfig();
        serviceConfig.setPreferSerialization("preferSerialization");
        assertThat(serviceConfig.getPreferSerialization(), equalTo("preferSerialization"));
    }

    /**
     * 验证 {@code serviceConfig.getPreferSerialization()} 为空。
     */
    @Test
    void testPreferSerializationDefault1() {
        ServiceConfig serviceConfig = new ServiceConfig();
        assertNull(serviceConfig.getPreferSerialization());

        serviceConfig.checkDefault();
        assertNull(serviceConfig.getPreferSerialization());

        serviceConfig = new ServiceConfig();
        serviceConfig.setSerialization("x-serialization");
        assertNull(serviceConfig.getPreferSerialization());

        serviceConfig.checkDefault();
        assertThat(serviceConfig.getPreferSerialization(), equalTo("x-serialization"));
    }

    /**
     * 验证 {@code serviceConfig.getPreferSerialization()} 为空。
     */
    @Test
    void testPreferSerializationDefault2() {
        ServiceConfig serviceConfig = new ServiceConfig();
        assertNull(serviceConfig.getPreferSerialization());

        serviceConfig.refresh();
        assertNull(serviceConfig.getPreferSerialization());

        serviceConfig = new ServiceConfig();
        serviceConfig.setSerialization("x-serialization");
        assertNull(serviceConfig.getPreferSerialization());

        serviceConfig.refresh();
        assertThat(serviceConfig.getPreferSerialization(), equalTo("x-serialization"));
    }

    /**
     * 测试使用的 {@code ServiceConfig}，以 {@link org.apache.dubbo.config.AbstractServiceConfig} 作为协作契约。
     */
    private static class ServiceConfig extends AbstractServiceConfig {}
}
