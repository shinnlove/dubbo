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

import org.apache.dubbo.config.RegistryConfig;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.RegistryBuilder} 的测试。
 * 可从 {@code address} 查看测试输入和断言。
 */
class RegistryBuilderTest {

    /**
     * 核对 {@code builder.build().getAddress()} 的结果，预期为 {@code "address"}。
     */
    @Test
    void address() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.address("address");
        Assertions.assertEquals("address", builder.build().getAddress());
    }

    /**
     * 核对 {@code builder.build().getUsername()} 的结果，预期为 {@code "username"}。
     */
    @Test
    void username() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.username("username");
        Assertions.assertEquals("username", builder.build().getUsername());
    }

    /**
     * 核对 {@code builder.build().getPassword()} 的结果，预期为 {@code "password"}。
     */
    @Test
    void password() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.password("password");
        Assertions.assertEquals("password", builder.build().getPassword());
    }

    /**
     * 核对 {@code builder.build().getPort()} 的结果，预期为 {@code 8080}。
     */
    @Test
    void port() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.port(8080);
        Assertions.assertEquals(8080, builder.build().getPort());
    }

    /**
     * 核对 {@code builder.build().getProtocol()} 的结果，预期为 {@code "protocol"}。
     */
    @Test
    void protocol() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.protocol("protocol");
        Assertions.assertEquals("protocol", builder.build().getProtocol());
    }

    /**
     * 核对 {@code builder.build().getTransporter()} 的结果，预期为 {@code "transporter"}。
     */
    @Test
    void transporter() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.transporter("transporter");
        Assertions.assertEquals("transporter", builder.build().getTransporter());
    }

    /**
     * 核对 {@code builder.build().getTransport()} 的结果，预期为 {@code "transport"}。
     */
    @Test
    void transport() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.transport("transport");
        Assertions.assertEquals("transport", builder.build().getTransport());
    }

    /**
     * 核对 {@code builder.build().getServer()} 的结果，预期为 {@code "server"}。
     */
    @Test
    void server() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.server("server");
        Assertions.assertEquals("server", builder.build().getServer());
    }

    /**
     * 核对 {@code builder.build().getClient()} 的结果，预期为 {@code "client"}。
     */
    @Test
    void client() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.client("client");
        Assertions.assertEquals("client", builder.build().getClient());
    }

    /**
     * 核对 {@code builder.build().getCluster()} 的结果，预期为 {@code "cluster"}。
     */
    @Test
    void cluster() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.cluster("cluster");
        Assertions.assertEquals("cluster", builder.build().getCluster());
    }

    /**
     * 核对 {@code builder.build().getGroup()} 的结果，预期为 {@code "group"}。
     */
    @Test
    void group() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.group("group");
        Assertions.assertEquals("group", builder.build().getGroup());
    }

    /**
     * 核对 {@code builder.build().getVersion()} 的结果，预期为 {@code "version"}。
     */
    @Test
    void version() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.version("version");
        Assertions.assertEquals("version", builder.build().getVersion());
    }

    /**
     * 核对 {@code builder.build().getTimeout()} 的结果，预期为 {@code 1000}。
     */
    @Test
    void timeout() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.timeout(1000);
        Assertions.assertEquals(1000, builder.build().getTimeout());
    }

    /**
     * 核对 {@code builder.build().getSession()} 的结果，预期为 {@code 2000}。
     */
    @Test
    void session() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.session(2000);
        Assertions.assertEquals(2000, builder.build().getSession());
    }

    /**
     * 核对 {@code builder.build().getFile()} 的结果，预期为 {@code "file"}。
     */
    @Test
    void file() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.file("file");
        Assertions.assertEquals("file", builder.build().getFile());
    }

    /**
     * 核对 {@code builder.build().getWait()} 的结果，预期为 {@code 1000}。
     */
    @Test
    void testWait() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.wait(Integer.valueOf(1000));
        Assertions.assertEquals(1000, builder.build().getWait());
    }

    /**
     * 验证 {@code builder.build().isCheck()} 为真。
     */
    @Test
    void isCheck() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.isCheck(true);
        Assertions.assertTrue(builder.build().isCheck());
    }

    /**
     * 验证 {@code builder.build().isDynamic()} 为真。
     */
    @Test
    void isDynamic() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.isDynamic(true);
        Assertions.assertTrue(builder.build().isDynamic());
    }

    /**
     * 验证 {@code builder.build().isRegister()} 为真。
     */
    @Test
    void register() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.register(true);
        Assertions.assertTrue(builder.build().isRegister());
    }

    /**
     * 验证 {@code builder.build().isSubscribe()} 为真。
     */
    @Test
    void subscribe() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.subscribe(true);
        Assertions.assertTrue(builder.build().isSubscribe());
    }

    /**
     * 核对 {@code parameters.get("num")} 的结果，预期为 {@code "ONE"}。
     */
    @Test
    void appendParameter() {
        RegistryBuilder builder = new RegistryBuilder();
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

        RegistryBuilder builder = new RegistryBuilder();
        builder.appendParameters(source);

        Map<String, String> parameters = builder.build().getParameters();

        Assertions.assertTrue(parameters.containsKey("default.num"));
        Assertions.assertEquals("ONE", parameters.get("num"));
    }

    /**
     * 验证 {@code builder.build().isDefault()} 为真。
     */
    @Test
    void isDefault() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.isDefault(true);
        Assertions.assertTrue(builder.build().isDefault());
    }

    /**
     * 验证 {@code builder.build().getSimplified()} 为真。
     */
    @Test
    void simplified() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.simplified(true);
        Assertions.assertTrue(builder.build().getSimplified());
    }

    /**
     * 核对 {@code builder.build().getExtraKeys()} 的结果，预期为 {@code "extraKeys"}。
     */
    @Test
    void extraKeys() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.extraKeys("extraKeys");
        Assertions.assertEquals("extraKeys", builder.build().getExtraKeys());
    }

    /**
     * 核对 {@code config.getId()} 的结果，预期为 {@code "id"}。
     */
    @Test
    void build() {
        RegistryBuilder builder = new RegistryBuilder();
        builder.address("address")
                .username("username")
                .password("password")
                .port(8080)
                .protocol("protocol")
                .transporter("transporter")
                .server("server")
                .client("client")
                .cluster("cluster")
                .group("group")
                .version("version")
                .timeout(1000)
                .session(2000)
                .file("file")
                .wait(Integer.valueOf(10))
                .isCheck(true)
                .isDynamic(false)
                .register(true)
                .subscribe(false)
                .isDefault(true)
                .simplified(false)
                .extraKeys("A")
                .parameter("default.num", "one")
                .id("id");

        RegistryConfig config = builder.build();
        RegistryConfig config2 = builder.build();

        Assertions.assertEquals(8080, config.getPort());
        Assertions.assertEquals(1000, config.getTimeout());
        Assertions.assertEquals(2000, config.getSession());
        Assertions.assertEquals(10, config.getWait());
        Assertions.assertTrue(config.isCheck());
        Assertions.assertFalse(config.isDynamic());
        Assertions.assertTrue(config.isRegister());
        Assertions.assertFalse(config.isSubscribe());
        Assertions.assertTrue(config.isDefault());
        Assertions.assertFalse(config.getSimplified());
        Assertions.assertEquals("address", config.getAddress());
        Assertions.assertEquals("username", config.getUsername());
        Assertions.assertEquals("password", config.getPassword());
        Assertions.assertEquals("protocol", config.getProtocol());
        Assertions.assertEquals("transporter", config.getTransporter());
        Assertions.assertEquals("server", config.getServer());
        Assertions.assertEquals("client", config.getClient());
        Assertions.assertEquals("cluster", config.getCluster());
        Assertions.assertEquals("group", config.getGroup());
        Assertions.assertEquals("version", config.getVersion());
        Assertions.assertEquals("file", config.getFile());
        Assertions.assertEquals("A", config.getExtraKeys());
        Assertions.assertTrue(config.getParameters().containsKey("default.num"));
        Assertions.assertEquals("one", config.getParameters().get("default.num"));
        Assertions.assertEquals("id", config.getId());
        Assertions.assertNotSame(config, config2);
    }
}
