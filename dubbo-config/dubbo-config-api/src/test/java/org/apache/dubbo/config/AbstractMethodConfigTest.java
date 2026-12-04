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

import org.apache.dubbo.config.bootstrap.DubboBootstrap;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.hamcrest.Matchers.sameInstance;

/**
 * {@link org.apache.dubbo.config.AbstractMethodConfig} 的测试。
 * 可从 {@code testTimeout} 查看测试输入和断言。
 */
class AbstractMethodConfigTest {

    /**
     * 用例结束后调用 {@code DubboBootstrap.reset}，完成测试清理。
     */
    @AfterAll
    public static void afterAll() {
        DubboBootstrap.reset();
    }

    /**
     * 本用例执行 {@code methodConfig.getTimeout}。
     * 同时涉及 {@code methodConfig.setTimeout}。
     */
    @Test
    void testTimeout() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setTimeout(10);
        assertThat(methodConfig.getTimeout(), equalTo(10));
    }

    /**
     * 本用例执行 {@code methodConfig.getForks}。同时涉及 {@code methodConfig.setForks}。
     */
    @Test
    void testForks() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setForks(10);
        assertThat(methodConfig.getForks(), equalTo(10));
    }

    /**
     * 本用例执行 {@code methodConfig.getRetries}。
     * 同时涉及 {@code methodConfig.setRetries}。
     */
    @Test
    void testRetries() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setRetries(3);
        assertThat(methodConfig.getRetries(), equalTo(3));
    }

    /**
     * 本用例执行 {@code methodConfig.getLoadbalance}。
     * 同时涉及 {@code methodConfig.setLoadbalance}。
     */
    @Test
    void testLoadbalance() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setLoadbalance("mockloadbalance");
        assertThat(methodConfig.getLoadbalance(), equalTo("mockloadbalance"));
    }

    /**
     * 本用例执行 {@code methodConfig.isAsync}。同时涉及 {@code methodConfig.setAsync}。
     */
    @Test
    void testAsync() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setAsync(true);
        assertThat(methodConfig.isAsync(), is(true));
    }

    /**
     * 本用例执行 {@code methodConfig.getActives}。
     * 同时涉及 {@code methodConfig.setActives}。
     */
    @Test
    void testActives() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setActives(10);
        assertThat(methodConfig.getActives(), equalTo(10));
    }

    /**
     * 本用例执行 {@code methodConfig.getSent}。同时涉及 {@code methodConfig.setSent}。
     */
    @Test
    void testSent() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setSent(true);
        assertThat(methodConfig.getSent(), is(true));
    }

    /**
     * 本用例执行 {@code methodConfig.getMock}。同时涉及 {@code methodConfig.setMock}。
     */
    @Test
    void testMock() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setMock((Boolean) null);
        assertThat(methodConfig.getMock(), isEmptyOrNullString());
        methodConfig.setMock(true);
        assertThat(methodConfig.getMock(), equalTo("true"));
        methodConfig.setMock("return null");
        assertThat(methodConfig.getMock(), equalTo("return null"));
        methodConfig.setMock("mock");
        assertThat(methodConfig.getMock(), equalTo("mock"));
    }

    /**
     * 本用例执行 {@code methodConfig.getMerger}。同时涉及 {@code methodConfig.setMerger}。
     */
    @Test
    void testMerger() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setMerger("merger");
        assertThat(methodConfig.getMerger(), equalTo("merger"));
    }

    /**
     * 本用例执行 {@code methodConfig.getCache}。同时涉及 {@code methodConfig.setCache}。
     */
    @Test
    void testCache() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setCache("cache");
        assertThat(methodConfig.getCache(), equalTo("cache"));
    }

    /**
     * 本用例执行 {@code methodConfig.getValidation}。
     * 同时涉及 {@code methodConfig.setValidation}。
     */
    @Test
    void testValidation() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setValidation("validation");
        assertThat(methodConfig.getValidation(), equalTo("validation"));
    }

    /**
     * 本用例执行 {@code methodConfig.getParameters}。同时涉及 {@code parameters.put}。
     */
    @Test
    void testParameters() throws Exception {
        MethodConfig methodConfig = new MethodConfig();
        Map<String, String> parameters = new HashMap<String, String>();
        parameters.put("key", "value");
        methodConfig.setParameters(parameters);
        assertThat(methodConfig.getParameters(), sameInstance(parameters));
    }

    /**
     * 测试使用的 {@code MethodConfig}，以 {@link org.apache.dubbo.config.AbstractMethodConfig} 作为协作契约。
     */
    private static class MethodConfig extends AbstractMethodConfig {}
}
