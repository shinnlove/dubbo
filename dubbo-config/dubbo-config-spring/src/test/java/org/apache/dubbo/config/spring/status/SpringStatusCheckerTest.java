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
package org.apache.dubbo.config.spring.status;

import org.apache.dubbo.common.status.Status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.Lifecycle;
import org.springframework.web.context.support.GenericWebApplicationContext;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * {@link org.apache.dubbo.config.spring.status.SpringStatusChecker} 的测试。
 * 可从 {@code testWithoutApplicationContext} 查看测试输入和断言。
 */
class SpringStatusCheckerTest {

    //    @Mock
    //    private ApplicationLifeCycle applicationContext;

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @BeforeEach
    public void setUp() throws Exception {
        // initMocks(this);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @AfterEach
    public void tearDown() throws Exception {
        // Mockito.reset(applicationContext);
    }

    /**
     * 本用例执行 {@code status.getLevel}。同时涉及 {@code springStatusChecker.check}。
     */
    @Test
    void testWithoutApplicationContext() {
        SpringStatusChecker springStatusChecker = new SpringStatusChecker((ApplicationContext) null);
        Status status = springStatusChecker.check();

        assertThat(status.getLevel(), is(Status.Level.UNKNOWN));
    }

    /**
     * 本用例执行 {@code status.getMessage}。
     * 同时涉及 {@code applicationLifeCycle.getConfigLocations}。
     */
    @Test
    void testWithLifeCycleRunning() {
        ApplicationLifeCycle applicationLifeCycle = mock(ApplicationLifeCycle.class);
        given(applicationLifeCycle.getConfigLocations()).willReturn(new String[] {"test1", "test2"});
        given(applicationLifeCycle.isRunning()).willReturn(true);

        SpringStatusChecker springStatusChecker = new SpringStatusChecker(applicationLifeCycle);
        Status status = springStatusChecker.check();

        assertThat(status.getLevel(), is(Status.Level.OK));
        assertThat(status.getMessage(), is("test1,test2"));
    }

    /**
     * 本用例执行 {@code status.getLevel}。同时涉及 {@code applicationLifeCycle.isRunning}。
     */
    @Test
    void testWithoutLifeCycleRunning() {
        ApplicationLifeCycle applicationLifeCycle = mock(ApplicationLifeCycle.class);
        given(applicationLifeCycle.isRunning()).willReturn(false);

        SpringStatusChecker springStatusChecker = new SpringStatusChecker(applicationLifeCycle);
        Status status = springStatusChecker.check();

        assertThat(status.getLevel(), is(Status.Level.ERROR));
    }

    /**
     * 测试使用的 {@code ApplicationLifeCycle}，以 {@code Lifecycle} 作为协作契约。
     */
    interface ApplicationLifeCycle extends Lifecycle, ApplicationContext {
        /**
         * 测试服务的 {@code getConfigLocations} 契约。调用方接收 {@code String[]} 类型的结果。
         */
        String[] getConfigLocations();
    }

    // TODO improve GenericWebApplicationContext test scenario
    /**
     * 核对 {@code status.getLevel()} 的结果，预期为 {@code Status.Level.OK}。
     */
    @Test
    void testGenericWebApplicationContext() {
        GenericWebApplicationContext context = mock(GenericWebApplicationContext.class);
        given(context.isRunning()).willReturn(true);

        SpringStatusChecker checker = new SpringStatusChecker(context);
        Status status = checker.check();
        Assertions.assertEquals(Status.Level.OK, status.getLevel());
    }
}
