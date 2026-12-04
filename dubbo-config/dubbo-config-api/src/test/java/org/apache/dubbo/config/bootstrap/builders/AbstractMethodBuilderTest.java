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

import org.apache.dubbo.config.AbstractMethodConfig;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.AbstractMethodBuilder} 的测试。
 * 可从 {@code timeout} 查看测试输入和断言。
 */
class AbstractMethodBuilderTest {

    /**
     * 核对 {@code builder.build().getTimeout()} 的结果，预期为 {@code 10}。
     */
    @Test
    void timeout() {
        MethodBuilder builder = new MethodBuilder();
        builder.timeout(10);

        Assertions.assertEquals(10, builder.build().getTimeout());
    }

    /**
     * 核对 {@code builder.build().getRetries()} 的结果，预期为 {@code 3}。
     */
    @Test
    void retries() {
        MethodBuilder builder = new MethodBuilder();
        builder.retries(3);

        Assertions.assertEquals(3, builder.build().getRetries());
    }

    /**
     * 核对 {@code builder.build().getActives()} 的结果，预期为 {@code 3}。
     */
    @Test
    void actives() {
        MethodBuilder builder = new MethodBuilder();
        builder.actives(3);

        Assertions.assertEquals(3, builder.build().getActives());
    }

    /**
     * 核对 {@code builder.build().getLoadbalance()} 的结果，预期为 {@code "mockloadbalance"}。
     */
    @Test
    void loadbalance() {
        MethodBuilder builder = new MethodBuilder();
        builder.loadbalance("mockloadbalance");

        Assertions.assertEquals("mockloadbalance", builder.build().getLoadbalance());
    }

    /**
     * 验证 {@code builder.build().isAsync()} 为真。
     */
    @Test
    void async() {
        MethodBuilder builder = new MethodBuilder();
        builder.async(true);

        Assertions.assertTrue(builder.build().isAsync());
    }

    /**
     * 验证 {@code builder.build().getSent()} 为真。
     */
    @Test
    void sent() {
        MethodBuilder builder = new MethodBuilder();
        builder.sent(true);

        Assertions.assertTrue(builder.build().getSent());
    }

    /**
     * 核对 {@code builder.build().getMock()} 的结果，预期为 {@code "return null"}。
     */
    @Test
    void mock() {
        MethodBuilder builder = new MethodBuilder();
        builder.mock("mock");
        Assertions.assertEquals("mock", builder.build().getMock());
        builder.mock("return null");
        Assertions.assertEquals("return null", builder.build().getMock());
    }

    /**
     * 核对 {@code builder.build().getMock()} 的结果，预期为 {@code "false"}。
     */
    @Test
    void mock1() {
        MethodBuilder builder = new MethodBuilder();
        builder.mock(true);
        Assertions.assertEquals("true", builder.build().getMock());
        builder.mock(false);
        Assertions.assertEquals("false", builder.build().getMock());
    }

    /**
     * 核对 {@code builder.build().getMerger()} 的结果，预期为 {@code "merger"}。
     */
    @Test
    void merger() {
        MethodBuilder builder = new MethodBuilder();
        builder.merger("merger");
        Assertions.assertEquals("merger", builder.build().getMerger());
    }

    /**
     * 核对 {@code builder.build().getCache()} 的结果，预期为 {@code "cache"}。
     */
    @Test
    void cache() {
        MethodBuilder builder = new MethodBuilder();
        builder.cache("cache");
        Assertions.assertEquals("cache", builder.build().getCache());
    }

    /**
     * 核对 {@code builder.build().getValidation()} 的结果，预期为 {@code "validation"}。
     */
    @Test
    void validation() {
        MethodBuilder builder = new MethodBuilder();
        builder.validation("validation");
        Assertions.assertEquals("validation", builder.build().getValidation());
    }

    /**
     * 核对 {@code parameters.get("num")} 的结果，预期为 {@code "ONE"}。
     */
    @Test
    void appendParameter() {
        MethodBuilder builder = new MethodBuilder();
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

        MethodBuilder builder = new MethodBuilder();
        builder.appendParameters(source);

        Map<String, String> parameters = builder.build().getParameters();

        Assertions.assertTrue(parameters.containsKey("default.num"));
        Assertions.assertEquals("ONE", parameters.get("num"));
    }

    /**
     * 核对 {@code builder.build().getForks()} 的结果，预期为 {@code 5}。
     */
    @Test
    void forks() {
        MethodBuilder builder = new MethodBuilder();
        builder.forks(5);

        Assertions.assertEquals(5, builder.build().getForks());
    }

    /**
     * 核对 {@code config.getParameters().get("default.num")} 的结果，预期为 {@code "one"}。
     */
    @Test
    void build() {
        MethodBuilder builder = new MethodBuilder();
        builder.id("id")
                .timeout(1)
                .retries(2)
                .actives(3)
                .loadbalance("mockloadbalance")
                .async(true)
                .sent(false)
                .mock("mock")
                .merger("merger")
                .cache("cache")
                .validation("validation")
                .appendParameter("default.num", "one");

        MethodConfig config = builder.build();
        MethodConfig config2 = builder.build();

        Assertions.assertEquals("id", config.getId());
        Assertions.assertEquals(1, config.getTimeout());
        Assertions.assertEquals(2, config.getRetries());
        Assertions.assertEquals(3, config.getActives());
        Assertions.assertEquals("mockloadbalance", config.getLoadbalance());
        Assertions.assertTrue(config.isAsync());
        Assertions.assertFalse(config.getSent());
        Assertions.assertEquals("mock", config.getMock());
        Assertions.assertEquals("merger", config.getMerger());
        Assertions.assertEquals("cache", config.getCache());
        Assertions.assertEquals("validation", config.getValidation());
        Assertions.assertTrue(config.getParameters().containsKey("default.num"));
        Assertions.assertEquals("one", config.getParameters().get("default.num"));

        Assertions.assertNotSame(config, config2);
    }

    /**
     * 测试使用的 {@code MethodBuilder}，以 {@link org.apache.dubbo.config.bootstrap.builders.AbstractMethodBuilder} 作为协作契约。
     */
    private static class MethodBuilder extends AbstractMethodBuilder<MethodConfig, MethodBuilder> {

        /**
         * 相关处理委托给 {@code super.build}。
         */
        public MethodConfig build() {
            MethodConfig parameterConfig = new MethodConfig();
            super.build(parameterConfig);

            return parameterConfig;
        }

        /**
         * 返回当前对象，供调用方继续链式操作。
         */
        @Override
        protected MethodBuilder getThis() {
            return this;
        }
    }

    /**
     * 测试使用的 {@code MethodConfig}，以 {@link org.apache.dubbo.config.AbstractMethodConfig} 作为协作契约。
     */
    private static class MethodConfig extends AbstractMethodConfig {}
}
