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
package org.apache.dubbo.qos.command;

import org.apache.dubbo.qos.api.CommandContext;
import org.apache.dubbo.qos.api.PermissionLevel;
import org.apache.dubbo.qos.api.QosConfiguration;
import org.apache.dubbo.qos.command.exception.NoSuchCommandException;
import org.apache.dubbo.rpc.model.FrameworkModel;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * {@link org.apache.dubbo.qos.command.DefaultCommandExecutor} 的测试。
 * 可从 {@code testExecute1} 查看测试输入和断言。
 */
class DefaultCommandExecutorTest {
    /**
     * 验证该场景会抛出 {@code NoSuchCommandException.class} 对应的异常。
     */
    @Test
    void testExecute1() {
        Assertions.assertThrows(NoSuchCommandException.class, () -> {
            DefaultCommandExecutor executor = new DefaultCommandExecutor(FrameworkModel.defaultModel());
            executor.execute(CommandContextFactory.newInstance("not-exit"));
        });
    }

    /**
     * 本用例执行 {@code executor.execute}。同时涉及 {@code FrameworkModel.defaultModel}。
     */
    @Test
    void testExecute2() throws Exception {
        DefaultCommandExecutor executor = new DefaultCommandExecutor(FrameworkModel.defaultModel());
        final CommandContext commandContext =
                CommandContextFactory.newInstance("greeting", new String[] {"dubbo"}, false);
        commandContext.setQosConfiguration(QosConfiguration.builder()
                .anonymousAccessPermissionLevel(PermissionLevel.PROTECTED.name())
                .build());
        String result = executor.execute(commandContext);
        assertThat(result, equalTo("greeting dubbo"));
    }

    /**
     * 本例涉及 {@code QosConfiguration.builder}，并用 {@code Assertions.assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void shouldNotThrowPermissionDenyException_GivenPermissionConfigAndMatchDefaultPUBLICCmdPermissionLevel() {
        DefaultCommandExecutor executor = new DefaultCommandExecutor(FrameworkModel.defaultModel());
        final CommandContext commandContext = CommandContextFactory.newInstance("live", new String[] {"dubbo"}, false);
        commandContext.setQosConfiguration(QosConfiguration.builder().build());
        Assertions.assertDoesNotThrow(() -> executor.execute(commandContext));
    }

    /**
     * 本例涉及 {@code QosConfiguration.builder}，并用 {@code Assertions.assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void shouldNotThrowPermissionDenyException_GivenPermissionConfigAndNotMatchCmdPermissionLevel() {
        DefaultCommandExecutor executor = new DefaultCommandExecutor(FrameworkModel.defaultModel());
        final CommandContext commandContext = CommandContextFactory.newInstance("live", new String[] {"dubbo"}, false);
        // 1 PROTECTED
        commandContext.setQosConfiguration(
                QosConfiguration.builder().anonymousAccessPermissionLevel("1").build());
        Assertions.assertDoesNotThrow(() -> executor.execute(commandContext));
    }
}
