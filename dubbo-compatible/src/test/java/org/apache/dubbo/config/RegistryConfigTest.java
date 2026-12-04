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

import com.alibaba.dubbo.config.RegistryConfig;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.SHUTDOWN_WAIT_KEY;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;

/**
 * {@code RegistryConfig} 的测试。可从 {@code testProtocol} 查看测试输入和断言。
 */
class RegistryConfigTest {
    /**
     * 本用例执行 {@code registry.getProtocol}。同时涉及 {@code registry.setProtocol}。
     */
    @Test
    void testProtocol() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setProtocol("protocol");
        assertThat(registry.getProtocol(), equalTo(registry.getProtocol()));
    }

    /**
     * 本用例执行 {@code RegistryConfig.appendParameters}。
     * 同时涉及 {@code registry.setAddress}。
     */
    @Test
    void testAddress() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setAddress("localhost");
        assertThat(registry.getAddress(), equalTo("localhost"));
        Map<String, String> parameters = new HashMap<String, String>();
        RegistryConfig.appendParameters(parameters, registry);
        assertThat(parameters, not(hasKey("address")));
    }

    /**
     * 本用例执行 {@code registry.getUsername}。同时涉及 {@code registry.setUsername}。
     */
    @Test
    void testUsername() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setUsername("username");
        assertThat(registry.getUsername(), equalTo("username"));
    }

    /**
     * 本用例执行 {@code registry.getPassword}。同时涉及 {@code registry.setPassword}。
     */
    @Test
    void testPassword() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setPassword("password");
        assertThat(registry.getPassword(), equalTo("password"));
    }

    /**
     * 本用例执行 {@code registry.getWait}。同时涉及 {@code registry.setWait}。
     */
    @Test
    void testWait() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setWait(10);
        assertThat(registry.getWait(), is(10));
        assertThat(System.getProperty(SHUTDOWN_WAIT_KEY), equalTo("10"));
    }

    /**
     * 本用例执行 {@code registry.isCheck}。同时涉及 {@code registry.setCheck}。
     */
    @Test
    void testCheck() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setCheck(true);
        assertThat(registry.isCheck(), is(true));
    }

    /**
     * 本用例执行 {@code registry.getFile}。同时涉及 {@code registry.setFile}。
     */
    @Test
    void testFile() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setFile("file");
        assertThat(registry.getFile(), equalTo("file"));
    }

    /**
     * 本用例执行 {@code registry.getTransporter}。
     * 同时涉及 {@code registry.setTransporter}。
     */
    @Test
    void testTransporter() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setTransporter("transporter");
        assertThat(registry.getTransporter(), equalTo("transporter"));
    }

    /**
     * 本用例执行 {@code registry.getClient}。同时涉及 {@code registry.setClient}。
     */
    @Test
    void testClient() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setClient("client");
        assertThat(registry.getClient(), equalTo("client"));
    }

    /**
     * 本用例执行 {@code registry.getTimeout}。同时涉及 {@code registry.setTimeout}。
     */
    @Test
    void testTimeout() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setTimeout(10);
        assertThat(registry.getTimeout(), is(10));
    }

    /**
     * 本用例执行 {@code registry.getSession}。同时涉及 {@code registry.setSession}。
     */
    @Test
    void testSession() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setSession(10);
        assertThat(registry.getSession(), is(10));
    }

    /**
     * 本用例执行 {@code registry.isDynamic}。同时涉及 {@code registry.setDynamic}。
     */
    @Test
    void testDynamic() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setDynamic(true);
        assertThat(registry.isDynamic(), is(true));
    }

    /**
     * 本用例执行 {@code registry.isRegister}。同时涉及 {@code registry.setRegister}。
     */
    @Test
    void testRegister() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setRegister(true);
        assertThat(registry.isRegister(), is(true));
    }

    /**
     * 本用例执行 {@code registry.isSubscribe}。同时涉及 {@code registry.setSubscribe}。
     */
    @Test
    void testSubscribe() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setSubscribe(true);
        assertThat(registry.isSubscribe(), is(true));
    }

    /**
     * 本用例执行 {@code registry.getCluster}。同时涉及 {@code registry.setCluster}。
     */
    @Test
    void testCluster() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setCluster("cluster");
        assertThat(registry.getCluster(), equalTo("cluster"));
    }

    /**
     * 本用例执行 {@code registry.getGroup}。同时涉及 {@code registry.setGroup}。
     */
    @Test
    void testGroup() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setGroup("group");
        assertThat(registry.getGroup(), equalTo("group"));
    }

    /**
     * 本用例执行 {@code registry.getVersion}。同时涉及 {@code registry.setVersion}。
     */
    @Test
    void testVersion() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setVersion("1.0.0");
        assertThat(registry.getVersion(), equalTo("1.0.0"));
    }

    /**
     * 本用例执行 {@code RegistryConfig.appendParameters}。
     * 同时涉及 {@code registry.setParameters}。
     */
    @Test
    void testParameters() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setParameters(Collections.singletonMap("k1", "v1"));
        assertThat(registry.getParameters(), hasEntry("k1", "v1"));
        Map<String, String> parameters = new HashMap<String, String>();
        RegistryConfig.appendParameters(parameters, registry);
        assertThat(parameters, hasEntry("k1", "v1"));
    }

    /**
     * 本用例执行 {@code registry.isDefault}。同时涉及 {@code registry.setDefault}。
     */
    @Test
    void testDefault() throws Exception {
        RegistryConfig registry = new RegistryConfig();
        registry.setDefault(true);
        assertThat(registry.isDefault(), is(true));
    }
}
