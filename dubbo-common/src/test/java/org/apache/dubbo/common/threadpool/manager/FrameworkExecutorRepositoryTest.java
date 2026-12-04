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
package org.apache.dubbo.common.threadpool.manager;

import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.awaitility.Awaitility.await;

/**
 * {@link org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository} 的测试。
 * 可从 {@code testGetExecutor} 查看测试输入和断言。
 */
class FrameworkExecutorRepositoryTest {
    /** 由 {@link #setup} 更新的状态。 */
    private FrameworkModel frameworkModel;

    /** 测试使用的框架执行器仓库。 */
    private FrameworkExecutorRepository frameworkExecutorRepository;

    /**
     * 执行用例前调用 {@code frameworkModel.getBeanFactory}，准备测试环境。
     */
    @BeforeEach
    public void setup() {
        frameworkModel = new FrameworkModel();
        frameworkExecutorRepository = frameworkModel.getBeanFactory().getBean(FrameworkExecutorRepository.class);
    }

    /**
     * 用例结束后调用 {@code frameworkModel.destroy}，完成测试清理。
     */
    @AfterEach
    public void teardown() {
        frameworkModel.destroy();
    }

    /**
     * 验证 {@code frameworkExecutorRepository.getSharedExecutor()} 有值。
     */
    @Test
    void testGetExecutor() {

        Assertions.assertNotNull(frameworkExecutorRepository.getSharedExecutor());
        frameworkExecutorRepository.nextScheduledExecutor();
    }

    /**
     * 核对 {@code ((ThreadPoolExecutor) sharedExecutor).getCompletedTaskCount()} 的结果，预期为 {@code 3}。
     */
    @Test
    void testSharedExecutor() throws Exception {
        ExecutorService sharedExecutor = frameworkExecutorRepository.getSharedExecutor();
        CountDownLatch latch = new CountDownLatch(3);
        CountDownLatch latch1 = new CountDownLatch(1);
        sharedExecutor.execute(() -> {
            latch.countDown();
            try {
                latch1.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        sharedExecutor.execute(() -> {
            latch.countDown();
            try {
                latch1.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        sharedExecutor.submit(() -> {
            latch.countDown();
            try {
                latch1.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        await().until(() -> latch.getCount() == 0);
        Assertions.assertEquals(3, ((ThreadPoolExecutor) sharedExecutor).getActiveCount());
        latch1.countDown();
        await().until(() -> ((ThreadPoolExecutor) sharedExecutor).getActiveCount() == 0);
        Assertions.assertEquals(3, ((ThreadPoolExecutor) sharedExecutor).getCompletedTaskCount());
    }
}
