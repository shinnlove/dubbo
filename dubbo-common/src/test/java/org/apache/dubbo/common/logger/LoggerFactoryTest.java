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
package org.apache.dubbo.common.logger;

import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.File;

import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * {@link org.apache.dubbo.common.logger.LoggerFactory} 的测试。
 * 可从 {@code testLoggerLevel} 查看测试输入和断言。
 */
class LoggerFactoryTest {
    /**
     * 本用例执行 {@code LoggerFactory.getLevel}。同时涉及 {@code LoggerFactory.setLevel}。
     */
    @Test
    void testLoggerLevel() {
        LoggerFactory.setLevel(Level.INFO);
        Level level = LoggerFactory.getLevel();

        assertThat(level, is(Level.INFO));
    }

    /**
     * 本用例执行 {@code LoggerFactory.getFile}。
     * 同时涉及 {@code LoggerFactory.setLoggerAdapter}。
     */
    @Test
    void testGetLogFile() {
        LoggerFactory.setLoggerAdapter(FrameworkModel.defaultModel(), "slf4j");
        File file = LoggerFactory.getFile();

        assertThat(file, is(nullValue()));
    }

    /**
     * 本用例执行 {@code LoggerFactory.getLevel}。同时涉及 {@code Level.values}。
     */
    @Test
    void testAllLogLevel() {
        for (Level targetLevel : Level.values()) {
            LoggerFactory.setLevel(targetLevel);
            Level level = LoggerFactory.getLevel();

            assertThat(level, is(targetLevel));
        }
    }

    /**
     * 本用例执行 {@code this.getClass}。同时涉及 {@code LoggerFactory.getLogger}。
     */
    @Test
    void testGetLogger() {
        Logger logger1 = LoggerFactory.getLogger(this.getClass());
        Logger logger2 = LoggerFactory.getLogger(this.getClass());

        assertThat(logger1, is(logger2));
    }

    /**
     * 本用例执行 {@code this.getClass}。同时涉及 {@code LoggerFactory.getLogger}。
     */
    @Test
    void shouldReturnSameLogger() {
        Logger logger1 = LoggerFactory.getLogger(this.getClass().getName());
        Logger logger2 = LoggerFactory.getLogger(this.getClass().getName());

        assertThat(logger1, is(logger2));
    }

    /**
     * 本用例执行 {@code this.getClass}。
     * 同时涉及 {@code LoggerFactory.getErrorTypeAwareLogger}。
     */
    @Test
    void shouldReturnSameErrorTypeAwareLogger() {
        ErrorTypeAwareLogger logger1 =
                LoggerFactory.getErrorTypeAwareLogger(this.getClass().getName());
        ErrorTypeAwareLogger logger2 =
                LoggerFactory.getErrorTypeAwareLogger(this.getClass().getName());

        assertThat(logger1, is(logger2));
    }
}
