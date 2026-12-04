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
package org.apache.dubbo.rpc.filter.tps;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.support.MockInvocation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.INTERFACE_KEY;
import static org.apache.dubbo.rpc.Constants.TPS_LIMIT_INTERVAL_KEY;
import static org.apache.dubbo.rpc.Constants.TPS_LIMIT_RATE_KEY;

/**
 * {@link org.apache.dubbo.rpc.filter.tps.DefaultTPSLimiter} 的测试。
 * 可从 {@code testIsAllowable} 查看测试输入和断言。
 */
class DefaultTPSLimiterTest {

    private static final int TEST_LIMIT_RATE = 2;

    /** 测试中创建并持有的 {@code DefaultTPSLimiter} 实例。 */
    private final DefaultTPSLimiter defaultTPSLimiter = new DefaultTPSLimiter();

    /**
     * 本用例执行 {@code defaultTPSLimiter.isAllowable}。同时涉及 {@code url.addParameter}。
     */
    @Test
    void testIsAllowable() {
        Invocation invocation = new MockInvocation();
        URL url = URL.valueOf("test://test");
        url = url.addParameter(INTERFACE_KEY, "org.apache.dubbo.rpc.file.TpsService");
        url = url.addParameter(TPS_LIMIT_RATE_KEY, TEST_LIMIT_RATE);
        url = url.addParameter(TPS_LIMIT_INTERVAL_KEY, 1000);
        for (int i = 1; i <= TEST_LIMIT_RATE; i++) {
            Assertions.assertTrue(defaultTPSLimiter.isAllowable(url, invocation));
        }
    }

    /**
     * 本用例执行 {@code defaultTPSLimiter.isAllowable}。同时涉及 {@code url.addParameter}。
     */
    @Test
    void testIsNotAllowable() {
        Invocation invocation = new MockInvocation();
        URL url = URL.valueOf("test://test");
        url = url.addParameter(INTERFACE_KEY, "org.apache.dubbo.rpc.file.TpsService");
        url = url.addParameter(TPS_LIMIT_RATE_KEY, TEST_LIMIT_RATE);
        url = url.addParameter(TPS_LIMIT_INTERVAL_KEY, 1000);
        for (int i = 1; i <= TEST_LIMIT_RATE + 1; i++) {
            if (i == TEST_LIMIT_RATE + 1) {
                Assertions.assertFalse(defaultTPSLimiter.isAllowable(url, invocation));
            } else {
                Assertions.assertTrue(defaultTPSLimiter.isAllowable(url, invocation));
            }
        }
    }

    /**
     * 本用例执行 {@code defaultTPSLimiter.isAllowable}。同时涉及 {@code url.addParameter}。
     */
    @Test
    void testMethodLevelTpsOverridesServiceLevel() {
        Invocation invocation = new MockInvocation();
        URL url = URL.valueOf("test://test");
        url = url.addParameter(INTERFACE_KEY, "org.apache.dubbo.rpc.file.TpsService");
        url = url.addParameter(TPS_LIMIT_RATE_KEY, TEST_LIMIT_RATE);
        int tpsConfigForMethodLevel = 3;
        url = url.addParameter("tps", 1);
        url = url.addParameter("echo.tps", tpsConfigForMethodLevel);
        url = url.addParameter(TPS_LIMIT_INTERVAL_KEY, 1000);
        for (int i = 1; i <= tpsConfigForMethodLevel + 1; i++) {
            if (i == tpsConfigForMethodLevel + 1) {
                Assertions.assertFalse(defaultTPSLimiter.isAllowable(url, invocation));
            } else {
                Assertions.assertTrue(defaultTPSLimiter.isAllowable(url, invocation));
            }
        }
    }

    /**
     * 本用例执行 {@code defaultTPSLimiter.isAllowable}。同时涉及 {@code url.addParameter}。
     */
    @Test
    void testServiceLevelTpsWhenOtherMethodsHaveTps() {
        Invocation invocation = new MockInvocation();
        URL url = URL.valueOf("test://test");
        url = url.addParameter(INTERFACE_KEY, "org.apache.dubbo.rpc.file.TpsService");
        url = url.addParameter(TPS_LIMIT_RATE_KEY, TEST_LIMIT_RATE);
        int tpsConfigForServiceLevel = 3;
        url = url.addParameter("tps", tpsConfigForServiceLevel);
        url = url.addParameter("otherMethod.tps", 1);
        url = url.addParameter(TPS_LIMIT_INTERVAL_KEY, 1000);
        for (int i = 1; i <= tpsConfigForServiceLevel + 1; i++) {
            if (i == tpsConfigForServiceLevel + 1) {
                Assertions.assertFalse(defaultTPSLimiter.isAllowable(url, invocation));
            } else {
                Assertions.assertTrue(defaultTPSLimiter.isAllowable(url, invocation));
            }
        }
    }

    /**
     * 本用例执行 {@code defaultTPSLimiter.isAllowable}。同时涉及 {@code url.addParameter}。
     */
    @Test
    void testMethodLevelTpsIsolation() {
        Invocation invocation = new MockInvocation();
        URL url = URL.valueOf("test://test");
        url = url.addParameter(INTERFACE_KEY, "org.apache.dubbo.rpc.file.TpsService");
        url = url.addParameter(TPS_LIMIT_RATE_KEY, TEST_LIMIT_RATE);
        int tpsConfigForMethodLevel = 3;
        url = url.addParameter("tps", 1);
        url = url.addParameter("otherMethod.tps", 2);
        url = url.addParameter("echo.tps", tpsConfigForMethodLevel);
        url = url.addParameter(TPS_LIMIT_INTERVAL_KEY, 1000);
        for (int i = 1; i <= tpsConfigForMethodLevel + 1; i++) {
            if (i == tpsConfigForMethodLevel + 1) {
                Assertions.assertFalse(defaultTPSLimiter.isAllowable(url, invocation));
            } else {
                Assertions.assertTrue(defaultTPSLimiter.isAllowable(url, invocation));
            }
        }
    }

    /**
     * 验证 {@code defaultTPSLimiter.isAllowable(url, invocation)} 为假。
     */
    @Test
    void testConfigChange() {
        Invocation invocation = new MockInvocation();
        URL url = URL.valueOf("test://test");
        url = url.addParameter(INTERFACE_KEY, "org.apache.dubbo.rpc.file.TpsService");
        url = url.addParameter(TPS_LIMIT_RATE_KEY, TEST_LIMIT_RATE);
        url = url.addParameter(TPS_LIMIT_INTERVAL_KEY, 1000);
        for (int i = 1; i <= TEST_LIMIT_RATE; i++) {
            Assertions.assertTrue(defaultTPSLimiter.isAllowable(url, invocation));
        }
        final int tenTimesLimitRate = TEST_LIMIT_RATE * 10;
        url = url.addParameter(TPS_LIMIT_RATE_KEY, tenTimesLimitRate);
        for (int i = 1; i <= tenTimesLimitRate; i++) {
            Assertions.assertTrue(defaultTPSLimiter.isAllowable(url, invocation));
        }

        Assertions.assertFalse(defaultTPSLimiter.isAllowable(url, invocation));
    }

    /**
     * 核对 {@code 100} 的结果，预期为 {@code taskList.stream().map(Task::getCount).reduce(Integer::sum).get()}。
     */
    @Test
    void testMultiThread() throws InterruptedException {
        Invocation invocation = new MockInvocation();
        URL url = URL.valueOf("test://test");
        url = url.addParameter(INTERFACE_KEY, "org.apache.dubbo.rpc.file.TpsService");
        url = url.addParameter(TPS_LIMIT_RATE_KEY, 100);
        url = url.addParameter(TPS_LIMIT_INTERVAL_KEY, 100000);

        List<Task> taskList = new ArrayList<>();
        int threadNum = 50;
        CountDownLatch stopLatch = new CountDownLatch(threadNum);
        CountDownLatch startLatch = new CountDownLatch(1);
        for (int i = 0; i < threadNum; i++) {
            taskList.add(new Task(defaultTPSLimiter, url, invocation, startLatch, stopLatch));
        }
        startLatch.countDown();
        stopLatch.await();

        Assertions.assertEquals(
                taskList.stream().map(Task::getCount).reduce(Integer::sum).get(), 100);
    }

    /**
     * 测试使用的 {@code Task}，以 {@code Runnable} 作为协作契约。
     */
    static class Task implements Runnable {
        private final DefaultTPSLimiter defaultTPSLimiter;

        /** 测试场景使用的端点及参数。 */
        private final URL url;

        /** 测试使用的本次调用描述。 */
        private final Invocation invocation;

        private final CountDownLatch startLatch;
        private final CountDownLatch stopLatch;

        /** 保存 {@link #getCount} 返回的值。 */
        private int count;

        /**
         * 构造时保存{@code defaultTPSLimiter}、URL、本次调用描述。
         *
         * @param url 本次操作使用的 URL
         * @param invocation 本次调用描述
         */
        public Task(
                DefaultTPSLimiter defaultTPSLimiter,
                URL url,
                Invocation invocation,
                CountDownLatch startLatch,
                CountDownLatch stopLatch) {
            this.defaultTPSLimiter = defaultTPSLimiter;
            this.url = url;
            this.invocation = invocation;
            this.startLatch = startLatch;
            this.stopLatch = stopLatch;
            new Thread(this).start();
        }

        /**
         * 相关处理委托给 {@code startLatch.await}。
         */
        @Override
        public void run() {
            try {
                startLatch.await();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            for (int j = 0; j < 10000; j++) {
                count = defaultTPSLimiter.isAllowable(url, invocation) ? count + 1 : count;
            }
            stopLatch.countDown();
        }

        /**
         * 读取数量。
         *
         * @return 数量
         */
        public int getCount() {
            return count;
        }
    }
}
