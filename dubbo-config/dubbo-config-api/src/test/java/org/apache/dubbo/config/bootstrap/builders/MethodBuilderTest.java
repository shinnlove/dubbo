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

import org.apache.dubbo.config.ArgumentConfig;
import org.apache.dubbo.config.MethodConfig;

import java.util.Collections;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.MethodBuilder} 的测试。
 * 可从 {@code name} 查看测试输入和断言。
 */
class MethodBuilderTest {

    /**
     * 核对 {@code builder.build().getName()} 的结果，预期为 {@code "name"}。
     */
    @Test
    void name() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.name("name");
        Assertions.assertEquals("name", builder.build().getName());
    }

    /**
     * 核对 {@code builder.build().getStat()} 的结果，预期为 {@code 1}。
     */
    @Test
    void stat() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.stat(1);
        Assertions.assertEquals(1, builder.build().getStat());
    }

    /**
     * 验证 {@code builder.build().isRetry()} 为真。
     */
    @Test
    void retry() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.retry(true);
        Assertions.assertTrue(builder.build().isRetry());
    }

    /**
     * 验证 {@code builder.build().isReliable()} 为真。
     */
    @Test
    void reliable() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.reliable(true);
        Assertions.assertTrue(builder.build().isReliable());
    }

    /**
     * 核对 {@code builder.build().getExecutes()} 的结果，预期为 {@code 1}。
     */
    @Test
    void executes() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.executes(1);
        Assertions.assertEquals(1, builder.build().getExecutes());
    }

    /**
     * 验证 {@code builder.build().getDeprecated()} 为真。
     */
    @Test
    void deprecated() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.deprecated(true);
        Assertions.assertTrue(builder.build().getDeprecated());
    }

    /**
     * 验证 {@code builder.build().getSticky()} 为真。
     */
    @Test
    void sticky() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.sticky(true);
        Assertions.assertTrue(builder.build().getSticky());
    }

    /**
     * 验证 {@code builder.build().isReturn()} 为真。
     */
    @Test
    void isReturn() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.isReturn(true);
        Assertions.assertTrue(builder.build().isReturn());
    }

    /**
     * 核对 {@code builder.build().getOninvoke()} 的结果，预期为 {@code "on-invoke-object"}。
     */
    @Test
    void oninvoke() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.oninvoke("on-invoke-object");
        Assertions.assertEquals("on-invoke-object", builder.build().getOninvoke());
    }

    /**
     * 核对 {@code builder.build().getOninvokeMethod()} 的结果，预期为 {@code "on-invoke-method"}。
     */
    @Test
    void oninvokeMethod() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.oninvokeMethod("on-invoke-method");
        Assertions.assertEquals("on-invoke-method", builder.build().getOninvokeMethod());
    }

    /**
     * 核对 {@code builder.build().getOnreturn()} 的结果，预期为 {@code "on-return-object"}。
     */
    @Test
    void onreturn() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.onreturn("on-return-object");
        Assertions.assertEquals("on-return-object", builder.build().getOnreturn());
    }

    /**
     * 核对 {@code builder.build().getOnreturnMethod()} 的结果，预期为 {@code "on-return-method"}。
     */
    @Test
    void onreturnMethod() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.onreturnMethod("on-return-method");
        Assertions.assertEquals("on-return-method", builder.build().getOnreturnMethod());
    }

    /**
     * 核对 {@code builder.build().getOnthrow()} 的结果，预期为 {@code "on-throw-object"}。
     */
    @Test
    void onthrow() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.onthrow("on-throw-object");
        Assertions.assertEquals("on-throw-object", builder.build().getOnthrow());
    }

    /**
     * 核对 {@code builder.build().getOnthrowMethod()} 的结果，预期为 {@code "on-throw-method"}。
     */
    @Test
    void onthrowMethod() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.onthrowMethod("on-throw-method");
        Assertions.assertEquals("on-throw-method", builder.build().getOnthrowMethod());
    }

    /**
     * 核对 {@code builder.build().getArguments().size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void addArguments() {
        ArgumentConfig argument = new ArgumentConfig();
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.addArguments(Collections.singletonList(argument));
        Assertions.assertTrue(builder.build().getArguments().contains(argument));
        Assertions.assertEquals(1, builder.build().getArguments().size());
    }

    /**
     * 核对 {@code builder.build().getArguments().size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void addArgument() {
        ArgumentConfig argument = new ArgumentConfig();
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.addArgument(argument);
        Assertions.assertTrue(builder.build().getArguments().contains(argument));
        Assertions.assertEquals(1, builder.build().getArguments().size());
    }

    /**
     * 核对 {@code builder.build().getService()} 的结果，预期为 {@code "service"}。
     */
    @Test
    void service() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.service("service");
        Assertions.assertEquals("service", builder.build().getService());
    }

    /**
     * 核对 {@code builder.build().getServiceId()} 的结果，预期为 {@code "serviceId"}。
     */
    @Test
    void serviceId() {
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.serviceId("serviceId");
        Assertions.assertEquals("serviceId", builder.build().getServiceId());
    }

    /**
     * 核对 {@code config.getServiceId()} 的结果，预期为 {@code "serviceId"}。
     */
    @Test
    void build() {
        ArgumentConfig argument = new ArgumentConfig();
        MethodBuilder builder = MethodBuilder.newBuilder();
        builder.name("name")
                .stat(1)
                .retry(true)
                .reliable(false)
                .executes(2)
                .deprecated(true)
                .sticky(false)
                .isReturn(true)
                .oninvoke("on-invoke-object")
                .oninvokeMethod("on-invoke-method")
                .service("service")
                .onreturn("on-return-object")
                .onreturnMethod("on-return-method")
                .serviceId("serviceId")
                .onthrow("on-throw-object")
                .onthrowMethod("on-throw-method")
                .addArgument(argument);

        MethodConfig config = builder.build();
        MethodConfig config2 = builder.build();

        Assertions.assertTrue(config.isRetry());
        Assertions.assertFalse(config.isReliable());
        Assertions.assertTrue(config.getDeprecated());
        Assertions.assertFalse(config.getSticky());
        Assertions.assertTrue(config.isReturn());
        Assertions.assertEquals(1, config.getStat());
        Assertions.assertEquals(2, config.getExecutes());
        Assertions.assertEquals("on-invoke-object", config.getOninvoke());
        Assertions.assertEquals("on-invoke-method", config.getOninvokeMethod());
        Assertions.assertEquals("on-return-object", config.getOnreturn());
        Assertions.assertEquals("on-return-method", config.getOnreturnMethod());
        Assertions.assertEquals("on-throw-object", config.getOnthrow());
        Assertions.assertEquals("on-throw-method", config.getOnthrowMethod());
        Assertions.assertEquals("name", config.getName());
        Assertions.assertEquals("service", config.getService());
        Assertions.assertEquals("serviceId", config.getServiceId());
        Assertions.assertNotSame(config, config2);
    }
}
