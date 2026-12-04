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

import org.apache.dubbo.config.MonitorConfig;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.MonitorBuilder} 的测试。
 * 可从 {@code protocol} 查看测试输入和断言。
 */
class MonitorBuilderTest {

    /**
     * 核对 {@code builder.build().getProtocol()} 的结果，预期为 {@code "protocol"}。
     */
    @Test
    void protocol() {
        MonitorBuilder builder = MonitorBuilder.newBuilder();
        builder.protocol("protocol");
        Assertions.assertEquals("protocol", builder.build().getProtocol());
    }

    /**
     * 核对 {@code builder.build().getAddress()} 的结果，预期为 {@code "address"}。
     */
    @Test
    void address() {
        MonitorBuilder builder = MonitorBuilder.newBuilder();
        builder.address("address");
        Assertions.assertEquals("address", builder.build().getAddress());
    }

    /**
     * 核对 {@code builder.build().getUsername()} 的结果，预期为 {@code "username"}。
     */
    @Test
    void username() {
        MonitorBuilder builder = MonitorBuilder.newBuilder();
        builder.username("username");
        Assertions.assertEquals("username", builder.build().getUsername());
    }

    /**
     * 核对 {@code builder.build().getPassword()} 的结果，预期为 {@code "password"}。
     */
    @Test
    void password() {
        MonitorBuilder builder = MonitorBuilder.newBuilder();
        builder.password("password");
        Assertions.assertEquals("password", builder.build().getPassword());
    }

    /**
     * 核对 {@code builder.build().getGroup()} 的结果，预期为 {@code "group"}。
     */
    @Test
    void group() {
        MonitorBuilder builder = MonitorBuilder.newBuilder();
        builder.group("group");
        Assertions.assertEquals("group", builder.build().getGroup());
    }

    /**
     * 核对 {@code builder.build().getVersion()} 的结果，预期为 {@code "version"}。
     */
    @Test
    void version() {
        MonitorBuilder builder = MonitorBuilder.newBuilder();
        builder.version("version");
        Assertions.assertEquals("version", builder.build().getVersion());
    }

    /**
     * 核对 {@code builder.build().getInterval()} 的结果，预期为 {@code "interval"}。
     */
    @Test
    void interval() {
        MonitorBuilder builder = MonitorBuilder.newBuilder();
        builder.interval("interval");
        Assertions.assertEquals("interval", builder.build().getInterval());
    }

    /**
     * 验证 {@code builder.build().isDefault()} 为真。
     */
    @Test
    void isDefault() {
        MonitorBuilder builder = MonitorBuilder.newBuilder();
        builder.isDefault(true);
        Assertions.assertTrue(builder.build().isDefault());
    }

    /**
     * 核对 {@code parameters.get("num")} 的结果，预期为 {@code "ONE"}。
     */
    @Test
    void appendParameter() {
        MonitorBuilder builder = MonitorBuilder.newBuilder();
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

        MonitorBuilder builder = MonitorBuilder.newBuilder();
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
        MonitorBuilder builder = MonitorBuilder.newBuilder();
        builder.protocol("protocol")
                .address("address")
                .group("group")
                .interval("interval")
                .isDefault(true)
                .password("password")
                .username("username")
                .version("version")
                .appendParameter("default.num", "one")
                .id("id");

        MonitorConfig config = builder.build();
        MonitorConfig config2 = builder.build();

        Assertions.assertEquals("protocol", config.getProtocol());
        Assertions.assertEquals("address", config.getAddress());
        Assertions.assertEquals("group", config.getGroup());
        Assertions.assertEquals("interval", config.getInterval());
        Assertions.assertEquals("password", config.getPassword());
        Assertions.assertEquals("username", config.getUsername());
        Assertions.assertEquals("version", config.getVersion());
        Assertions.assertTrue(config.isDefault());
        Assertions.assertTrue(config.getParameters().containsKey("default.num"));
        Assertions.assertEquals("one", config.getParameters().get("default.num"));
        Assertions.assertEquals("id", config.getId());
        Assertions.assertNotSame(config, config2);
    }
}
