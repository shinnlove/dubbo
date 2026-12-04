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
package org.apache.dubbo.common.concurrent;

import org.apache.dubbo.common.utils.NamedThreadFactory;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * {@code CompletableFutureTask} 的测试。可从 {@code testCreate} 查看测试输入和断言。
 */
class CompletableFutureTaskTest {

    /** 测试使用的执行器。 */
    private static final ExecutorService executor = new ThreadPoolExecutor(
            0,
            10,
            60L,
            TimeUnit.SECONDS,
            new SynchronousQueue<Runnable>(),
            new NamedThreadFactory("DubboMonitorCreator", true));

    /**
     * 本用例执行 {@code countDownLatch.await}。
     * 同时涉及 {@code CompletableFuture.supplyAsync}。
     */
    @Test
    void testCreate() throws InterruptedException {

        final CountDownLatch countDownLatch = new CountDownLatch(1);
        CompletableFuture<Boolean> completableFuture = CompletableFuture.supplyAsync(
                () -> {
                    countDownLatch.countDown();
                    return true;
                },
                executor);
        countDownLatch.await();
    }

    /**
     * 验证 {@code completableFuture.getNow(null)} 为空。
     */
    @Test
    void testRunnableResponse() throws ExecutionException, InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        CompletableFuture<Boolean> completableFuture = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        latch.await();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    return true;
                },
                executor);
        Assertions.assertNull(completableFuture.getNow(null));
        latch.countDown();
        Boolean result = completableFuture.get();
        assertThat(result, is(true));
    }

    /**
     * 验证 {@code run.get()} 为真。
     */
    @Test
    void testListener() throws InterruptedException {
        AtomicBoolean run = new AtomicBoolean(false);
        CompletableFuture<String> completableFuture = CompletableFuture.supplyAsync(
                () -> {
                    run.set(true);
                    return "hello";
                },
                executor);
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        completableFuture.thenRunAsync(countDownLatch::countDown);
        countDownLatch.await();
        Assertions.assertTrue(run.get());
    }

    /**
     * 本用例执行 {@code CompletableFuture.supplyAsync}。
     */
    @Test
    void testCustomExecutor() {
        Executor mockedExecutor = mock(Executor.class);
        CompletableFuture<Integer> completableFuture = CompletableFuture.supplyAsync(() -> {
            return 0;
        });
        completableFuture
                .thenRunAsync(mock(Runnable.class), mockedExecutor)
                .whenComplete((s, e) -> verify(mockedExecutor, times(1)).execute(any(Runnable.class)));
    }
}
