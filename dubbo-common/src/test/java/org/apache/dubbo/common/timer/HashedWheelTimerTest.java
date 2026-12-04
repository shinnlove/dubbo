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
package org.apache.dubbo.common.timer;

import org.apache.dubbo.common.utils.NamedThreadFactory;

import java.lang.ref.WeakReference;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.awaitility.Awaitility.await;

/**
 * {@link org.apache.dubbo.common.timer.HashedWheelTimer} 的测试。
 * 可从 {@code constructorTest} 查看测试输入和断言。
 */
class HashedWheelTimerTest {
    /** 测试中创建并持有的 {@code CountDownLatch} 实例。 */
    private CountDownLatch tryStopTaskCountDownLatch = new CountDownLatch(1);

    /** 测试中创建并持有的 {@code CountDownLatch} 实例。 */
    private CountDownLatch errorTaskCountDownLatch = new CountDownLatch(1);

    /**
     * 测试使用的 {@code EmptyTask}，以 {@link org.apache.dubbo.common.timer.TimerTask} 作为协作契约。
     */
    private static class EmptyTask implements TimerTask {
        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param timeout 超时时间
         */
        @Override
        public void run(Timeout timeout) {}
    }

    /**
     * 测试使用的 {@code BlockTask}，以 {@link org.apache.dubbo.common.timer.TimerTask} 作为协作契约。
     */
    private static class BlockTask implements TimerTask {
        /**
         * 将处理委托给下层对象。具体调用 {@code this.wait()}。
         *
         * @param timeout 超时时间
         */
        @Override
        public void run(Timeout timeout) throws InterruptedException {
            this.wait();
        }
    }

    /**
     * 测试使用的 {@code ErrorTask}，以 {@link org.apache.dubbo.common.timer.TimerTask} 作为协作契约。
     */
    private class ErrorTask implements TimerTask {
        /**
         * 相关处理委托给 {@code errorTaskCountDownLatch.countDown}。
         *
         * @param timeout 超时时间
         */
        @Override
        public void run(Timeout timeout) {
            errorTaskCountDownLatch.countDown();
            throw new RuntimeException("Test");
        }
    }

    /**
     * 测试使用的 {@code TryStopTask}，以 {@link org.apache.dubbo.common.timer.TimerTask} 作为协作契约。
     */
    private class TryStopTask implements TimerTask {
        /** 测试使用的定时器。 */
        private Timer timer;

        /**
         * 构造时保存定时器。
         *
         * @param timer 定时器
         */
        public TryStopTask(Timer timer) {
            this.timer = timer;
        }

        /**
         * 相关处理委托给 {@code Assertions.assertThrows}。
         *
         * @param timeout 超时时间
         */
        @Override
        public void run(Timeout timeout) {
            Assertions.assertThrows(RuntimeException.class, () -> timer.stop());
            tryStopTaskCountDownLatch.countDown();
        }
    }

    /**
     * 验证该场景会抛出 {@code RuntimeException.class} 对应的异常。
     */
    @Test
    void constructorTest() {
        // use weak reference to let gc work every time
        // which can check finalize method and reduce memory usage in time
        WeakReference<Timer> timer = new WeakReference<>(new HashedWheelTimer());
        timer = new WeakReference<>(new HashedWheelTimer(100, TimeUnit.MILLISECONDS));
        timer = new WeakReference<>(new HashedWheelTimer(100, TimeUnit.MILLISECONDS, 8));

        // to cover arg check branches
        Assertions.assertThrows(RuntimeException.class, () -> {
            new HashedWheelTimer(null, 100, TimeUnit.MILLISECONDS, 8, -1);
        });

        Assertions.assertThrows(RuntimeException.class, () -> {
            new HashedWheelTimer(new NamedThreadFactory("dubbo-future-timeout", true), 0, TimeUnit.MILLISECONDS, 8, -1);
        });

        Assertions.assertThrows(RuntimeException.class, () -> {
            new HashedWheelTimer(new NamedThreadFactory("dubbo-future-timeout", true), 100, null, 8, -1);
        });

        Assertions.assertThrows(RuntimeException.class, () -> {
            new HashedWheelTimer(
                    new NamedThreadFactory("dubbo-future-timeout", true), 100, TimeUnit.MILLISECONDS, 0, -1);
        });

        Assertions.assertThrows(RuntimeException.class, () -> {
            new HashedWheelTimer(
                    new NamedThreadFactory("dubbo-future-timeout", true), Long.MAX_VALUE, TimeUnit.MILLISECONDS, 8, -1);
        });

        Assertions.assertThrows(RuntimeException.class, () -> {
            new HashedWheelTimer(
                    new NamedThreadFactory("dubbo-future-timeout", true),
                    100,
                    TimeUnit.MILLISECONDS,
                    Integer.MAX_VALUE,
                    -1);
        });

        for (int i = 0; i < 128; i++) {
            // to trigger INSTANCE_COUNT_LIMIT
            timer = new WeakReference<>(new HashedWheelTimer());
        }

        System.gc();
    }

    /**
     * 验证该场景会抛出 {@code RuntimeException.class} 对应的异常。
     */
    @Test
    void createTaskTest() throws InterruptedException {
        HashedWheelTimer timer = new HashedWheelTimer(
                new NamedThreadFactory("dubbo-future-timeout", true), 10, TimeUnit.MILLISECONDS, 8, 8);

        EmptyTask emptyTask = new EmptyTask();
        Assertions.assertThrows(RuntimeException.class, () -> timer.newTimeout(null, 5, TimeUnit.SECONDS));
        Assertions.assertThrows(RuntimeException.class, () -> timer.newTimeout(emptyTask, 5, null));

        Timeout timeout = timer.newTimeout(new ErrorTask(), 10, TimeUnit.MILLISECONDS);
        errorTaskCountDownLatch.await();
        Assertions.assertFalse(timeout.cancel());
        Assertions.assertFalse(timeout.isCancelled());
        Assertions.assertNotNull(timeout.toString());
        Assertions.assertEquals(timeout.timer(), timer);

        timeout = timer.newTimeout(emptyTask, 1000, TimeUnit.SECONDS);
        timeout.cancel();
        Assertions.assertTrue(timeout.isCancelled());

        List<Timeout> timeouts = new LinkedList<>();
        BlockTask blockTask = new BlockTask();
        while (timer.pendingTimeouts() < 8) {
            // to trigger maxPendingTimeouts
            timeout = timer.newTimeout(blockTask, -1, TimeUnit.MILLISECONDS);
            timeouts.add(timeout);
            Assertions.assertNotNull(timeout.toString());
        }
        Assertions.assertEquals(8, timer.pendingTimeouts());

        // this will throw an exception because of maxPendingTimeouts
        Assertions.assertThrows(RuntimeException.class, () -> timer.newTimeout(blockTask, 1, TimeUnit.MILLISECONDS));

        Timeout secondTimeout = timeouts.get(2);
        // wait until the task expired
        await().until(secondTimeout::isExpired);

        timer.stop();
    }

    /**
     * 验证该场景会抛出 {@code RuntimeException.class} 对应的异常。
     */
    @Test
    void stopTaskTest() throws InterruptedException {
        Timer timer = new HashedWheelTimer(new NamedThreadFactory("dubbo-future-timeout", true));
        timer.newTimeout(new TryStopTask(timer), 10, TimeUnit.MILLISECONDS);
        tryStopTaskCountDownLatch.await();

        for (int i = 0; i < 8; i++) {
            timer.newTimeout(new EmptyTask(), 0, TimeUnit.SECONDS);
        }
        // stop timer
        timer.stop();
        Assertions.assertTrue(timer.isStop());

        // this will throw an exception
        Assertions.assertThrows(RuntimeException.class, () -> timer.newTimeout(new EmptyTask(), 5, TimeUnit.SECONDS));
    }
}
