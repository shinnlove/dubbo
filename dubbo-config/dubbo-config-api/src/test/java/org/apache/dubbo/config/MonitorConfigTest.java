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

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.is;

/**
 * {@code MonitorConfig} 的测试。可从 {@code testAddress} 查看测试输入和断言。
 */
class MonitorConfigTest {
    /**
     * 本用例执行 {@code parameters.isEmpty}。同时涉及 {@code monitor.setAddress}。
     */
    @Test
    void testAddress() throws Exception {
        MonitorConfig monitor = new MonitorConfig();
        monitor.setAddress("monitor-addr");
        assertThat(monitor.getAddress(), equalTo("monitor-addr"));
        Map<String, String> parameters = new HashMap<String, String>();
        MonitorConfig.appendParameters(parameters, monitor);
        assertThat(parameters.isEmpty(), is(true));
    }

    /**
     * 本用例执行 {@code parameters.isEmpty}。同时涉及 {@code monitor.setProtocol}。
     */
    @Test
    void testProtocol() throws Exception {
        MonitorConfig monitor = new MonitorConfig();
        monitor.setProtocol("protocol");
        assertThat(monitor.getProtocol(), equalTo("protocol"));
        Map<String, String> parameters = new HashMap<String, String>();
        MonitorConfig.appendParameters(parameters, monitor);
        assertThat(parameters.isEmpty(), is(true));
    }

    /**
     * 本用例执行 {@code parameters.isEmpty}。同时涉及 {@code monitor.setUsername}。
     */
    @Test
    void testUsername() throws Exception {
        MonitorConfig monitor = new MonitorConfig();
        monitor.setUsername("user");
        assertThat(monitor.getUsername(), equalTo("user"));
        Map<String, String> parameters = new HashMap<String, String>();
        MonitorConfig.appendParameters(parameters, monitor);
        assertThat(parameters.isEmpty(), is(true));
    }

    /**
     * 本用例执行 {@code parameters.isEmpty}。同时涉及 {@code monitor.setPassword}。
     */
    @Test
    void testPassword() throws Exception {
        MonitorConfig monitor = new MonitorConfig();
        monitor.setPassword("secret");
        assertThat(monitor.getPassword(), equalTo("secret"));
        Map<String, String> parameters = new HashMap<String, String>();
        MonitorConfig.appendParameters(parameters, monitor);
        assertThat(parameters.isEmpty(), is(true));
    }

    /**
     * 本用例执行 {@code monitor.getGroup}。同时涉及 {@code monitor.setGroup}。
     */
    @Test
    void testGroup() throws Exception {
        MonitorConfig monitor = new MonitorConfig();
        monitor.setGroup("group");
        assertThat(monitor.getGroup(), equalTo("group"));
    }

    /**
     * 本用例执行 {@code monitor.getVersion}。同时涉及 {@code monitor.setVersion}。
     */
    @Test
    void testVersion() throws Exception {
        MonitorConfig monitor = new MonitorConfig();
        monitor.setVersion("1.0.0");
        assertThat(monitor.getVersion(), equalTo("1.0.0"));
    }

    /**
     * 本用例执行 {@code monitor.getParameters}。同时涉及 {@code monitor.setParameters}。
     */
    @Test
    void testParameters() throws Exception {
        MonitorConfig monitor = new MonitorConfig();
        Map<String, String> parameters = Collections.singletonMap("k1", "v1");
        monitor.setParameters(parameters);
        assertThat(monitor.getParameters(), hasEntry("k1", "v1"));
    }

    /**
     * 本用例执行 {@code monitor.isDefault}。同时涉及 {@code monitor.setDefault}。
     */
    @Test
    void testDefault() throws Exception {
        MonitorConfig monitor = new MonitorConfig();
        monitor.setDefault(true);
        assertThat(monitor.isDefault(), is(true));
    }

    /**
     * 本用例执行 {@code monitor.getInterval}。同时涉及 {@code monitor.setInterval}。
     */
    @Test
    void testInterval() throws Exception {
        MonitorConfig monitor = new MonitorConfig();
        monitor.setInterval("100");
        assertThat(monitor.getInterval(), equalTo("100"));
    }

    /**
     * 本用例执行 {@code metaData.size}。同时涉及 {@code config.getMetaData}。
     */
    @Test
    void testMetaData() {
        MonitorConfig config = new MonitorConfig();
        Map<String, String> metaData = config.getMetaData();
        Assertions.assertEquals(0, metaData.size(), "Expect empty metadata but found: " + metaData);
    }
}
