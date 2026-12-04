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

import org.apache.dubbo.config.AbstractServiceConfig;
import org.apache.dubbo.config.ProtocolConfig;

import java.util.Collections;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.AbstractServiceBuilder} 的测试。
 * 可从 {@code version} 查看测试输入和断言。
 */
class AbstractServiceBuilderTest {

    /**
     * 核对 {@code builder.build().getVersion()} 的结果，预期为 {@code "version"}。
     */
    @Test
    void version() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.version("version");
        Assertions.assertEquals("version", builder.build().getVersion());
    }

    /**
     * 核对 {@code builder.build().getGroup()} 的结果，预期为 {@code "group"}。
     */
    @Test
    void group() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.group("group");
        Assertions.assertEquals("group", builder.build().getGroup());
    }

    /**
     * 验证 {@code builder.build().isDeprecated()} 为假。
     */
    @Test
    void deprecated() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.deprecated(true);
        Assertions.assertTrue(builder.build().isDeprecated());
        builder.deprecated(false);
        Assertions.assertFalse(builder.build().isDeprecated());
    }

    /**
     * 核对 {@code builder.build().getDelay()} 的结果，预期为 {@code 1000}。
     */
    @Test
    void delay() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.delay(1000);
        Assertions.assertEquals(1000, builder.build().getDelay());
    }

    /**
     * 验证 {@code builder.build().getExport()} 为假。
     */
    @Test
    void export() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.export(true);
        Assertions.assertTrue(builder.build().getExport());
        builder.export(false);
        Assertions.assertFalse(builder.build().getExport());
    }

    /**
     * 核对 {@code builder.build().getWeight()} 的结果，预期为 {@code 500}。
     */
    @Test
    void weight() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.weight(500);
        Assertions.assertEquals(500, builder.build().getWeight());
    }

    /**
     * 核对 {@code builder.build().getDocument()} 的结果，预期为 {@code "http://dubbo.apache.org"}。
     */
    @Test
    void document() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.document("http://dubbo.apache.org");
        Assertions.assertEquals("http://dubbo.apache.org", builder.build().getDocument());
    }

    /**
     * 验证 {@code builder.build().isDynamic()} 为假。
     */
    @Test
    void dynamic() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.dynamic(true);
        Assertions.assertTrue(builder.build().isDynamic());
        builder.dynamic(false);
        Assertions.assertFalse(builder.build().isDynamic());
    }

    /**
     * 核对 {@code builder.build().getToken()} 的结果，预期为 {@code "token"}。
     */
    @Test
    void token() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.token("token");
        Assertions.assertEquals("token", builder.build().getToken());
    }

    /**
     * 验证 {@code builder.build().getToken()} 为空。
     */
    @Test
    void token1() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.token(true);
        Assertions.assertEquals("true", builder.build().getToken());
        builder.token(false);
        Assertions.assertEquals("false", builder.build().getToken());
        builder.token((Boolean) null);
        Assertions.assertNull(builder.build().getToken());
    }

    /**
     * 核对 {@code builder.build().getAccesslog()} 的结果，预期为 {@code "accesslog"}。
     */
    @Test
    void accesslog() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.accesslog("accesslog");
        Assertions.assertEquals("accesslog", builder.build().getAccesslog());
    }

    /**
     * 验证 {@code builder.build().getAccesslog()} 为空。
     */
    @Test
    void accesslog1() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.accesslog(true);
        Assertions.assertEquals("true", builder.build().getAccesslog());
        builder.accesslog(false);
        Assertions.assertEquals("false", builder.build().getAccesslog());
        builder.accesslog((Boolean) null);
        Assertions.assertNull(builder.build().getAccesslog());
    }

    /**
     * 核对 {@code builder.build().getProtocols().size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void addProtocols() {
        ProtocolConfig protocol = new ProtocolConfig();
        ServiceBuilder builder = new ServiceBuilder();
        Assertions.assertNull(builder.build().getProtocols());
        builder.addProtocols(Collections.singletonList(protocol));
        Assertions.assertNotNull(builder.build().getProtocols());
        Assertions.assertEquals(1, builder.build().getProtocols().size());
    }

    /**
     * 核对 {@code builder.build().getProtocol()} 的结果，预期为 {@code protocol}。
     */
    @Test
    void addProtocol() {
        ProtocolConfig protocol = new ProtocolConfig();
        ServiceBuilder builder = new ServiceBuilder();
        Assertions.assertNull(builder.build().getProtocols());
        builder.addProtocol(protocol);
        Assertions.assertNotNull(builder.build().getProtocols());
        Assertions.assertEquals(1, builder.build().getProtocols().size());
        Assertions.assertEquals(protocol, builder.build().getProtocol());
    }

    /**
     * 核对 {@code builder.build().getProtocolIds()} 的结果，预期为 {@code "protocolIds"}。
     */
    @Test
    void protocolIds() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.protocolIds("protocolIds");
        Assertions.assertEquals("protocolIds", builder.build().getProtocolIds());
    }

    /**
     * 核对 {@code builder.build().getTag()} 的结果，预期为 {@code "tag"}。
     */
    @Test
    void tag() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.tag("tag");
        Assertions.assertEquals("tag", builder.build().getTag());
    }

    /**
     * 核对 {@code builder.build().getExecutes()} 的结果，预期为 {@code 10}。
     */
    @Test
    void executes() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.executes(10);
        Assertions.assertEquals(10, builder.build().getExecutes());
    }

    /**
     * 验证 {@code builder.build().isRegister()} 为假。
     */
    @Test
    void register() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.register(true);
        Assertions.assertTrue(builder.build().isRegister());
        builder.register(false);
        Assertions.assertFalse(builder.build().isRegister());
    }

    /**
     * 核对 {@code builder.build().getWarmup()} 的结果，预期为 {@code 100}。
     */
    @Test
    void warmup() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.warmup(100);
        Assertions.assertEquals(100, builder.build().getWarmup());
    }

    /**
     * 核对 {@code builder.build().getSerialization()} 的结果，预期为 {@code "serialization"}。
     */
    @Test
    void serialization() {
        ServiceBuilder builder = new ServiceBuilder();
        builder.serialization("serialization");
        Assertions.assertEquals("serialization", builder.build().getSerialization());
    }

    /**
     * 核对 {@code config.getWarmup()} 的结果，预期为 {@code 200}。
     */
    @Test
    void build() {
        ProtocolConfig protocol = new ProtocolConfig();

        ServiceBuilder builder = new ServiceBuilder();
        builder.version("version")
                .group("group")
                .deprecated(true)
                .delay(1000)
                .export(false)
                .weight(1)
                .document("document")
                .dynamic(true)
                .token("token")
                .accesslog("accesslog")
                .addProtocol(protocol)
                .protocolIds("protocolIds")
                .tag("tag")
                .executes(100)
                .register(false)
                .warmup(200)
                .serialization("serialization")
                .id("id");

        ServiceConfig config = builder.build();
        ServiceConfig config2 = builder.build();

        Assertions.assertEquals("id", config.getId());
        Assertions.assertEquals("version", config.getVersion());
        Assertions.assertEquals("group", config.getGroup());
        Assertions.assertEquals("document", config.getDocument());
        Assertions.assertEquals("token", config.getToken());
        Assertions.assertEquals("accesslog", config.getAccesslog());
        Assertions.assertEquals("protocolIds", config.getProtocolIds());
        Assertions.assertEquals("tag", config.getTag());
        Assertions.assertEquals("serialization", config.getSerialization());
        Assertions.assertTrue(config.isDeprecated());
        Assertions.assertFalse(config.getExport());
        Assertions.assertTrue(config.isDynamic());
        Assertions.assertFalse(config.isRegister());
        Assertions.assertEquals(1000, config.getDelay());
        Assertions.assertEquals(1, config.getWeight());
        Assertions.assertEquals(100, config.getExecutes());
        Assertions.assertEquals(200, config.getWarmup());

        Assertions.assertNotSame(config, config2);
    }

    /**
     * 测试使用的 {@code ServiceBuilder}，以 {@link org.apache.dubbo.config.bootstrap.builders.AbstractServiceBuilder} 作为协作契约。
     */
    private static class ServiceBuilder extends AbstractServiceBuilder<ServiceConfig, ServiceBuilder> {

        /**
         * 相关处理委托给 {@code super.build}。
         */
        public ServiceConfig build() {
            ServiceConfig parameterConfig = new ServiceConfig();
            super.build(parameterConfig);

            return parameterConfig;
        }

        /**
         * 返回当前对象，供调用方继续链式操作。
         */
        @Override
        protected ServiceBuilder getThis() {
            return this;
        }
    }

    /**
     * 测试使用的 {@code ServiceConfig}，以 {@link org.apache.dubbo.config.AbstractServiceConfig} 作为协作契约。
     */
    private static class ServiceConfig extends AbstractServiceConfig {}
}
