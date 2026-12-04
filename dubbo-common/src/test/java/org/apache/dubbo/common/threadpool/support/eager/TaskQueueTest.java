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
package org.apache.dubbo.common.threadpool.support.eager;

import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;

/**
 * {@link org.apache.dubbo.common.threadpool.support.eager.TaskQueue} 的测试。
 * 可从 {@code testOffer1} 查看测试输入和断言。
 */
class TaskQueueTest {

    /** 由 {@link #setup} 更新的状态。 */
    private TaskQueue<Runnable> queue;

    /** 由 {@link #setup} 更新的状态。 */
    private EagerThreadPoolExecutor executor;

    /**
     * 执行用例前调用 {@code mock}，准备测试环境。
     */
    @BeforeEach
    void setup() {
        queue = new TaskQueue<Runnable>(1);
        executor = mock(EagerThreadPoolExecutor.class);
        queue.setExecutor(executor);
    }

    /**
     * 验证该场景会抛出 {@code RejectedExecutionException.class} 对应的异常。
     */
    @Test
    void testOffer1() throws Exception {
        Assertions.assertThrows(RejectedExecutionException.class, () -> {
            TaskQueue<Runnable> queue = new TaskQueue<Runnable>(1);
            queue.offer(mock(Runnable.class));
        });
    }

    /**
     * 本用例执行 {@code queue.offer}。同时涉及 {@code executor.getPoolSize}。
     */
    @Test
    void testOffer2() throws Exception {
        Mockito.when(executor.getPoolSize()).thenReturn(2);
        Mockito.when(executor.getActiveCount()).thenReturn(1);
        assertThat(queue.offer(mock(Runnable.class)), is(true));
    }

    /**
     * 本用例执行 {@code queue.offer}。同时涉及 {@code executor.getPoolSize}。
     */
    @Test
    void testOffer3() throws Exception {
        Mockito.when(executor.getPoolSize()).thenReturn(2);
        Mockito.when(executor.getActiveCount()).thenReturn(2);
        Mockito.when(executor.getMaximumPoolSize()).thenReturn(4);
        assertThat(queue.offer(mock(Runnable.class)), is(false));
    }

    /**
     * 本用例执行 {@code queue.offer}。同时涉及 {@code executor.getPoolSize}。
     */
    @Test
    void testOffer4() throws Exception {
        Mockito.when(executor.getPoolSize()).thenReturn(4);
        Mockito.when(executor.getActiveCount()).thenReturn(4);
        Mockito.when(executor.getMaximumPoolSize()).thenReturn(4);
        assertThat(queue.offer(mock(Runnable.class)), is(true));
    }

    /**
     * 验证该场景会抛出 {@code RejectedExecutionException.class} 对应的异常。
     */
    @Test
    void testRetryOffer1() throws Exception {
        Assertions.assertThrows(RejectedExecutionException.class, () -> {
            Mockito.when(executor.isShutdown()).thenReturn(true);
            queue.retryOffer(mock(Runnable.class), 1000, TimeUnit.MILLISECONDS);
        });
    }

    /**
     * 本用例执行 {@code queue.retryOffer}。同时涉及 {@code executor.isShutdown}。
     */
    @Test
    void testRetryOffer2() throws Exception {
        Mockito.when(executor.isShutdown()).thenReturn(false);
        assertThat(queue.retryOffer(mock(Runnable.class), 1000, TimeUnit.MILLISECONDS), is(true));
    }
}
