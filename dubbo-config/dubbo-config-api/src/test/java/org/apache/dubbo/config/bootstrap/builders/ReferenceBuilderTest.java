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

import org.apache.dubbo.config.ConsumerConfig;
import org.apache.dubbo.config.MethodConfig;
import org.apache.dubbo.config.ReferenceConfig;
import org.apache.dubbo.config.api.DemoService;

import java.util.Collections;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.utils.CollectionUtils.ofSet;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.ReferenceBuilder} 的测试。
 * 可从 {@code interfaceName} 查看测试输入和断言。
 */
class ReferenceBuilderTest {

    /**
     * 核对 {@code builder.build().getInterface()} 的结果，预期为 {@code "org.apache.dubbo.config.api.DemoService"}。
     */
    @Test
    void interfaceName() {
        ReferenceBuilder builder = new ReferenceBuilder();
        builder.interfaceName(DemoService.class.getName());
        Assertions.assertEquals(
                "org.apache.dubbo.config.api.DemoService", builder.build().getInterface());
    }

    /**
     * 核对 {@code builder.build().getInterfaceClass()} 的结果，预期为 {@code DemoService.class}。
     */
    @Test
    void interfaceClass() {
        ReferenceBuilder builder = new ReferenceBuilder();
        builder.interfaceClass(DemoService.class);
        Assertions.assertEquals(DemoService.class, builder.build().getInterfaceClass());
    }

    /**
     * 核对 {@code builder.build().getClient()} 的结果，预期为 {@code "client"}。
     */
    @Test
    void client() {
        ReferenceBuilder builder = new ReferenceBuilder();
        builder.client("client");
        Assertions.assertEquals("client", builder.build().getClient());
    }

    /**
     * 核对 {@code builder.build().getUrl()} 的结果，预期为 {@code "url"}。
     */
    @Test
    void url() {
        ReferenceBuilder builder = new ReferenceBuilder();
        builder.url("url");
        Assertions.assertEquals("url", builder.build().getUrl());
    }

    /**
     * 核对 {@code builder.build().getMethods().size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void addMethods() {
        MethodConfig method = new MethodConfig();
        ReferenceBuilder builder = new ReferenceBuilder();
        builder.addMethods(Collections.singletonList(method));
        Assertions.assertTrue(builder.build().getMethods().contains(method));
        Assertions.assertEquals(1, builder.build().getMethods().size());
    }

    /**
     * 核对 {@code builder.build().getMethods().size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void addMethod() {
        MethodConfig method = new MethodConfig();
        ReferenceBuilder builder = new ReferenceBuilder();
        builder.addMethod(method);
        Assertions.assertTrue(builder.build().getMethods().contains(method));
        Assertions.assertEquals(1, builder.build().getMethods().size());
    }

    /**
     * 验证{@code builder.build().getConsumer()} 与 {@code consumer} 引用同一对象。
     */
    @Test
    void consumer() {
        ConsumerConfig consumer = new ConsumerConfig();
        ReferenceBuilder builder = new ReferenceBuilder();
        builder.consumer(consumer);
        Assertions.assertSame(consumer, builder.build().getConsumer());
    }

    /**
     * 核对 {@code builder.build().getProtocol()} 的结果，预期为 {@code "protocol"}。
     */
    @Test
    void protocol() {
        ReferenceBuilder builder = new ReferenceBuilder();
        builder.protocol("protocol");
        Assertions.assertEquals("protocol", builder.build().getProtocol());
    }

    /**
     * 核对 {@code config.getMethods().size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void build() {
        ConsumerConfig consumer = new ConsumerConfig();
        MethodConfig method = new MethodConfig();

        ReferenceBuilder<DemoService> builder = new ReferenceBuilder<>();
        builder.id("id")
                .interfaceClass(DemoService.class)
                .protocol("protocol")
                .client("client")
                .url("url")
                .consumer(consumer)
                .addMethod(method)
                // introduced since 2.7.8
                .services("test-service", "test-service2");

        ReferenceConfig config = builder.build();
        ReferenceConfig config2 = builder.build();

        Assertions.assertEquals("org.apache.dubbo.config.api.DemoService", config.getInterface());
        Assertions.assertEquals(DemoService.class, config.getInterfaceClass());
        Assertions.assertEquals("protocol", config.getProtocol());
        Assertions.assertEquals("client", config.getClient());
        Assertions.assertEquals("url", config.getUrl());
        Assertions.assertEquals(consumer, config.getConsumer());
        Assertions.assertEquals("test-service,test-service2", config.getServices());
        Assertions.assertEquals(ofSet("test-service", "test-service2"), config.getSubscribedServices());
        Assertions.assertTrue(config.getMethods().contains(method));
        Assertions.assertEquals(1, config.getMethods().size());
        Assertions.assertNotSame(config, config2);
    }
}
