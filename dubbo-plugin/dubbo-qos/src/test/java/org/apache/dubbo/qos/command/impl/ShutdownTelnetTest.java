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
package org.apache.dubbo.qos.command.impl;

import org.apache.dubbo.qos.api.BaseCommand;
import org.apache.dubbo.qos.api.CommandContext;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.rpc.model.FrameworkModel;

import io.netty.channel.Channel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;

/**
 * {@link org.apache.dubbo.qos.command.impl.ShutdownTelnet} 的测试。
 * 可从 {@code testInvoke} 查看测试输入和断言。
 */
class ShutdownTelnetTest {

    /** 由 {@link #setUp} 更新的状态。 */
    private BaseCommand shutdown;

    /** 由 {@link #setUp} 更新的状态。 */
    private Channel mockChannel;

    /** 由 {@link #setUp} 更新的状态。 */
    private CommandContext mockCommandContext;

    /**
     * 执行用例前调用 {@code FrameworkModel.defaultModel}，准备测试环境。
     */
    @BeforeEach
    public void setUp() {
        shutdown = new ShutdownTelnet(FrameworkModel.defaultModel());
        mockCommandContext = mock(CommandContext.class);
        mockChannel = mock(Channel.class);
        given(mockCommandContext.getRemote()).willReturn(mockChannel);
    }

    /**
     * 用例结束后调用 {@code FrameworkModel.destroyAll}，完成测试清理。
     */
    @AfterEach
    public void after() {
        FrameworkModel.destroyAll();
        reset(mockChannel, mockCommandContext);
    }

    /**
     * 验证 {@code result.contains("Application has shutdown successfully")} 为真。
     */
    @Test
    void testInvoke() throws RemotingException {
        String result = shutdown.execute(mockCommandContext, new String[0]);
        assertTrue(result.contains("Application has shutdown successfully"));
    }

    /**
     * 验证 {@code (end - start) >= sleepTime} 为真。
     */
    @Test
    void testInvokeWithTimeParameter() throws RemotingException {
        int sleepTime = 2000;
        long start = System.currentTimeMillis();
        String result = shutdown.execute(mockCommandContext, new String[] {"-t", "" + sleepTime});
        long end = System.currentTimeMillis();
        assertTrue(result.contains("Application has shutdown successfully"), result);
        assertTrue((end - start) >= sleepTime, "sleepTime: " + sleepTime + ", execTime: " + (end - start));
    }
}
