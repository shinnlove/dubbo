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
package org.apache.dubbo.common.utils;

import org.apache.dubbo.common.logger.Level;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link org.apache.dubbo.common.utils.LogUtil} 的测试。
 * 可从 {@code testStartStop} 查看测试输入和断言。
 */
class LogUtilTest {
    /**
     * 用例结束后调用 {@code DubboAppender.logList.clear}，完成测试清理。
     */
    @AfterEach
    public void tearDown() throws Exception {
        DubboAppender.logList.clear();
    }

    /**
     * 本用例执行 {@code LogUtil.start}。
     */
    @Test
    void testStartStop() {
        LogUtil.start();
        assertThat(DubboAppender.available, is(true));
        LogUtil.stop();
        assertThat(DubboAppender.available, is(false));
    }

    /**
     * 本用例执行 {@code LogUtil.checkNoError}。同时涉及 {@code DubboAppender.logList.add}。
     */
    @Test
    void testCheckNoError() {
        Log log = mock(Log.class);
        DubboAppender.logList.add(log);
        when(log.getLogLevel()).thenReturn(Level.ERROR);
        assertThat(LogUtil.checkNoError(), is(false));
        when(log.getLogLevel()).thenReturn(Level.INFO);
        assertThat(LogUtil.checkNoError(), is(true));
    }

    /**
     * 本用例执行 {@code LogUtil.findName}。同时涉及 {@code DubboAppender.logList.add}。
     */
    @Test
    void testFindName() {
        Log log = mock(Log.class);
        DubboAppender.logList.add(log);
        when(log.getLogName()).thenReturn("a");
        assertThat(LogUtil.findName("a"), equalTo(1));
    }

    /**
     * 本用例执行 {@code LogUtil.findLevel}。同时涉及 {@code DubboAppender.logList.add}。
     */
    @Test
    void testFindLevel() {
        Log log = mock(Log.class);
        DubboAppender.logList.add(log);
        when(log.getLogLevel()).thenReturn(Level.ERROR);
        assertThat(LogUtil.findLevel(Level.ERROR), equalTo(1));
        assertThat(LogUtil.findLevel(Level.INFO), equalTo(0));
    }

    /**
     * 本用例执行 {@code LogUtil.findLevelWithThreadName}。
     * 同时涉及 {@code DubboAppender.logList.add}。
     */
    @Test
    void testFindLevelWithThreadName() {
        Log log = mock(Log.class);
        DubboAppender.logList.add(log);
        when(log.getLogLevel()).thenReturn(Level.ERROR);
        when(log.getLogThread()).thenReturn("thread-1");
        log = mock(Log.class);
        DubboAppender.logList.add(log);
        when(log.getLogLevel()).thenReturn(Level.ERROR);
        when(log.getLogThread()).thenReturn("thread-2");
        assertThat(LogUtil.findLevelWithThreadName(Level.ERROR, "thread-2"), equalTo(1));
    }

    /**
     * 本用例执行 {@code LogUtil.findThread}。同时涉及 {@code DubboAppender.logList.add}。
     */
    @Test
    void testFindThread() {
        Log log = mock(Log.class);
        DubboAppender.logList.add(log);
        when(log.getLogThread()).thenReturn("thread-1");
        assertThat(LogUtil.findThread("thread-1"), equalTo(1));
    }

    /**
     * 本用例执行 {@code LogUtil.findMessage}。同时涉及 {@code DubboAppender.logList.add}。
     */
    @Test
    void testFindMessage1() {
        Log log = mock(Log.class);
        DubboAppender.logList.add(log);
        when(log.getLogMessage()).thenReturn("message");
        assertThat(LogUtil.findMessage("message"), equalTo(1));
    }

    /**
     * 本用例执行 {@code LogUtil.findMessage}。同时涉及 {@code DubboAppender.logList.add}。
     */
    @Test
    void testFindMessage2() {
        Log log = mock(Log.class);
        DubboAppender.logList.add(log);
        when(log.getLogMessage()).thenReturn("message");
        when(log.getLogLevel()).thenReturn(Level.ERROR);
        log = mock(Log.class);
        DubboAppender.logList.add(log);
        when(log.getLogMessage()).thenReturn("message");
        when(log.getLogLevel()).thenReturn(Level.INFO);
        assertThat(LogUtil.findMessage(Level.ERROR, "message"), equalTo(1));
    }
}
