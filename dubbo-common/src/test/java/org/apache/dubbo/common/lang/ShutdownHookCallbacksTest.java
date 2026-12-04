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
package org.apache.dubbo.common.lang;

import org.apache.dubbo.rpc.model.ApplicationModel;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link org.apache.dubbo.common.lang.ShutdownHookCallbacks} 的测试。
 * 可从 {@code testSingleton} 查看测试输入和断言。
 *
 * {@link ShutdownHookCallbacks}
 *
 * @since 2.7.5
 */
class ShutdownHookCallbacksTest {

    /** 由 {@link #init} 更新的状态。 */
    private ShutdownHookCallbacks callbacks;

    /**
     * 执行用例前调用 {@code ApplicationModel.defaultModel}，准备测试环境。
     */
    @BeforeEach
    public void init() {
        callbacks = new ShutdownHookCallbacks(ApplicationModel.defaultModel());
    }

    /**
     * 验证 {@code callbacks} 有值。
     */
    @Test
    void testSingleton() {
        assertNotNull(callbacks);
    }

    /**
     * 验证 {@code callback.isExecuted()} 为真。
     */
    @Test
    void testCallback() {
        callbacks.callback();
        DefaultShutdownHookCallback callback = (DefaultShutdownHookCallback)
                callbacks.getCallbacks().iterator().next();
        assertTrue(callback.isExecuted());
    }

    /**
     * 用例结束后调用 {@code callbacks.destroy}，完成测试清理。
     */
    @AfterEach
    public void destroy() {
        callbacks.destroy();
        assertTrue(callbacks.getCallbacks().isEmpty());
    }
}
