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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.ConfigCenterConfig;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.ConfigCenterBuilder} 的测试。
 * 可从 {@code protocol} 查看测试输入和断言。
 */
class ConfigCenterBuilderTest {

    /**
     * 核对 {@code builder.build().getProtocol()} 的结果，预期为 {@code "protocol"}。
     */
    @Test
    void protocol() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.protocol("protocol");
        Assertions.assertEquals("protocol", builder.build().getProtocol());
    }

    /**
     * 核对 {@code builder.build().getAddress()} 的结果，预期为 {@code "address"}。
     */
    @Test
    void address() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.address("address");
        Assertions.assertEquals("address", builder.build().getAddress());
    }

    /**
     * 核对 {@code builder.build().getCluster()} 的结果，预期为 {@code "cluster"}。
     */
    @Test
    void cluster() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.cluster("cluster");
        Assertions.assertEquals("cluster", builder.build().getCluster());
    }

    /**
     * 核对 {@code builder.build().getNamespace()} 的结果，预期为 {@code "namespace"}。
     */
    @Test
    void namespace() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.namespace("namespace");
        Assertions.assertEquals("namespace", builder.build().getNamespace());
    }

    /**
     * 核对 {@code builder.build().getGroup()} 的结果，预期为 {@code "group"}。
     */
    @Test
    void group() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.group("group");
        Assertions.assertEquals("group", builder.build().getGroup());
    }

    /**
     * 核对 {@code builder.build().getUsername()} 的结果，预期为 {@code "username"}。
     */
    @Test
    void username() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.username("username");
        Assertions.assertEquals("username", builder.build().getUsername());
    }

    /**
     * 核对 {@code builder.build().getPassword()} 的结果，预期为 {@code "password"}。
     */
    @Test
    void password() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.password("password");
        Assertions.assertEquals("password", builder.build().getPassword());
    }

    /**
     * 核对 {@code builder.build().getTimeout()} 的结果，预期为 {@code 1000L}。
     */
    @Test
    void timeout() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.timeout(1000L);
        Assertions.assertEquals(1000L, builder.build().getTimeout());
    }

    /**
     * 验证 {@code builder.build().isHighestPriority()} 为真。
     */
    @Test
    void highestPriority() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.highestPriority(true);
        Assertions.assertTrue(builder.build().isHighestPriority());
    }

    /**
     * 验证 {@code builder.build().isCheck()} 为真。
     */
    @Test
    void check() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.check(true);
        Assertions.assertTrue(builder.build().isCheck());
    }

    /**
     * 核对 {@code builder.build().getConfigFile()} 的结果，预期为 {@code "configFile"}。
     */
    @Test
    void configFile() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.configFile("configFile");
        Assertions.assertEquals("configFile", builder.build().getConfigFile());
    }

    /**
     * 核对 {@code builder.build().getAppConfigFile()} 的结果，预期为 {@code "appConfigFile"}。
     */
    @Test
    void appConfigFile() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.appConfigFile("appConfigFile");
        Assertions.assertEquals("appConfigFile", builder.build().getAppConfigFile());
    }

    /**
     * 核对 {@code parameters.get("num")} 的结果，预期为 {@code "ONE"}。
     */
    @Test
    void appendParameter() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.appendParameter("default.num", "one").appendParameter("num", "ONE");

        Map<String, String> parameters = builder.build().getParameters();

        Assertions.assertTrue(parameters.containsKey("default.num"));
        Assertions.assertEquals("ONE", parameters.get("num"));
    }

    /**
     * 核对 {@code parameters.get("num")} 的结果，预期为 {@code "ONE"}。
     */
    @Test
    void appendParameters() {
        Map<String, String> source = new HashMap<>();
        source.put("default.num", "one");
        source.put("num", "ONE");

        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.appendParameters(source);

        Map<String, String> parameters = builder.build().getParameters();

        Assertions.assertTrue(parameters.containsKey("default.num"));
        Assertions.assertEquals("ONE", parameters.get("num"));
    }

    /**
     * 核对 {@code config.getId()} 的结果，预期为 {@code "id"}。
     */
    @Test
    void build() {
        ConfigCenterBuilder builder = ConfigCenterBuilder.newBuilder();
        builder.check(true)
                .protocol("protocol")
                .address("address")
                .appConfigFile("appConfigFile")
                .cluster("cluster")
                .configFile("configFile")
                .group("group")
                .highestPriority(false)
                .namespace("namespace")
                .password("password")
                .timeout(1000L)
                .username("usernama")
                .appendParameter("default.num", "one")
                .id("id");

        ConfigCenterConfig config = builder.build();
        ConfigCenterConfig config2 = builder.build();

        Assertions.assertTrue(config.isCheck());
        Assertions.assertFalse(config.isHighestPriority());
        Assertions.assertEquals(1000L, config.getTimeout());
        Assertions.assertEquals("protocol", config.getProtocol());
        Assertions.assertEquals("address", config.getAddress());
        Assertions.assertEquals("appConfigFile", config.getAppConfigFile());
        Assertions.assertEquals("cluster", config.getCluster());
        Assertions.assertEquals("configFile", config.getConfigFile());
        Assertions.assertEquals("group", config.getGroup());
        Assertions.assertEquals("namespace", config.getNamespace());
        Assertions.assertEquals("password", config.getPassword());
        Assertions.assertEquals("usernama", config.getUsername());
        Assertions.assertTrue(config.getParameters().containsKey("default.num"));
        Assertions.assertEquals("one", config.getParameters().get("default.num"));
        Assertions.assertEquals("id", config.getId());

        Assertions.assertNotSame(config, config2);
    }
}
