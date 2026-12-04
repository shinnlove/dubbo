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
package org.apache.dubbo.qos.logging;

import java.util.Map;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * {@link org.apache.dubbo.qos.logging.LoggerLevelManager} 的测试。
 * 可从 {@code invalidCommandsAndStatusDoNotProbeOrStartATimer} 查看测试输入和断言。
 */
class LoggerLevelManagerTest {
    private static final String NAME = "org.apache.dubbo.test";

    /** 测试中创建并持有的 {@code AtomicLong} 实例。 */
    private final AtomicLong clock = new AtomicLong();

    /** 测试替身，用于控制 {@code ScheduledExecutorService} 的返回行为或验证调用。 */
    private final ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);

    /** 测试中创建并持有的 {@code FakeAccess} 实例。 */
    private final FakeAccess access = new FakeAccess();

    /** 测试中创建并持有的 {@code LoggerLevelManager} 实例。 */
    private final LoggerLevelManager manager = new LoggerLevelManager(name -> access, clock::get, () -> scheduler, 2);

    /**
     * 核对 {@code probes.get()} 的结果，预期为 {@code 0}。
     */
    @Test
    void invalidCommandsAndStatusDoNotProbeOrStartATimer() {
        AtomicInteger probes = new AtomicInteger();
        LoggerLevelManager manager = new LoggerLevelManager(
                name -> {
                    probes.incrementAndGet();
                    return access;
                },
                clock::get,
                () -> {
                    throw new AssertionError("timer must stay lazy");
                },
                2);
        assertEquals("OK", manager.execute("status", null, null, 0).get("status"));
        assertEquals(
                "INVALID_ARGUMENT", manager.execute("set", "ROOT", "DEBUG", 60).get("status"));
        assertEquals(
                "INVALID_ARGUMENT",
                manager.execute("set", "org.apache.dubbox", "DEBUG", 60).get("status"));
        assertEquals(
                "INVALID_ARGUMENT", manager.execute("set", NAME, "DEBUG", 601).get("status"));
        assertEquals("INVALID_ARGUMENT", manager.execute("set", NAME, "ALL", 60).get("status"));
        assertEquals(0, probes.get());
    }

    /**
     * 核对 {@code manager.execute("status", null, null, 0).get("pending")} 的结果，预期为 {@code 0}。
     */
    @Test
    void renewedDeadlineCannotBeRestoredByTheEarlierExpiryAndPreservesInheritance() {
        assertEquals("OK", manager.execute("set", NAME, "DEBUG", 10).get("status"));
        clock.set(TimeUnit.SECONDS.toNanos(9));
        assertEquals("OK", manager.execute("set", NAME, "TRACE", 10).get("status"));
        clock.set(TimeUnit.SECONDS.toNanos(11));
        manager.expireDue();
        assertEquals("TRACE", access.level);
        clock.set(TimeUnit.SECONDS.toNanos(20));
        manager.expireDue();
        assertEquals("INHERITED", access.level);
        assertEquals(0, manager.execute("status", null, null, 0).get("pending"));
        verify(scheduler).shutdown();
    }

    /**
     * 验证 {@code manager.execute("status", null, null, 0).toString().contains("CONFLICT")} 为真。
     */
    @Test
    void externalLevelOrContextChangesAreNotOverwritten() {
        manager.execute("set", NAME, "DEBUG", 1);
        access.level = "ERROR";
        assertEquals("CONFLICT", manager.execute("restore", NAME, null, 0).get("status"));
        assertEquals("ERROR", access.level);
        access.level = "INHERITED";
        manager.execute("set", NAME, "DEBUG", 1);
        access.current = false;
        clock.set(TimeUnit.SECONDS.toNanos(2));
        manager.expireDue();
        assertEquals("DEBUG", access.level);
        assertTrue(manager.execute("status", null, null, 0).toString().contains("CONFLICT"));
    }

    /**
     * 核对 {@code access.level} 的结果，预期为 {@code "INHERITED"}。
     */
    @Test
    void partialMutationIsRolledBackAndRollbackFailureIsVisibleAndRetryable() {
        access.failSet = true;
        Map<String, Object> result = manager.execute("set", NAME, "DEBUG", 60);
        assertEquals("ERROR", result.get("status"));
        assertEquals("RESTORED", result.get("rollback"));
        assertEquals("INHERITED", access.level);
        access.failRestore = true;
        result = manager.execute("set", NAME, "DEBUG", 60);
        assertEquals("FAILED", result.get("rollback"));
        assertEquals(1, manager.execute("status", null, null, 0).get("pending"));
        assertTrue(manager.execute("status", null, null, 0).toString().contains("RESTORE_FAILED"));
        access.failRestore = false;
        assertEquals("RESTORED", manager.execute("restore", NAME, null, 0).get("status"));
        assertEquals("INHERITED", access.level);
    }

    /**
     * 核对 {@code manager.execute("restore", NAME, null, 0).get("status")} 的结果，预期为 {@code "RESTORED"}。
     */
    @Test
    void restorationThrowingAfterMutationRetainsTheOriginalStateForRetry() {
        manager.execute("set", NAME, "DEBUG", 60);
        access.failRestoreAfterWrite = true;
        assertEquals("RESTORE_FAILED", manager.execute("restore", NAME, null, 0).get("status"));
        assertEquals("INHERITED", access.level);
        access.failRestoreAfterWrite = false;
        assertEquals("RESTORED", manager.execute("restore", NAME, null, 0).get("status"));
    }

    /**
     * 核对 {@code access.level} 的结果，预期为 {@code "INHERITED"}。
     */
    @Test
    void capacityAndSchedulerRejectionHappenBeforeModification() {
        LoggerLevelManager manager = new LoggerLevelManager(name -> new FakeAccess(), clock::get, () -> scheduler, 1);
        assertEquals("OK", manager.execute("set", NAME, "DEBUG", 60).get("status"));
        assertEquals(
                "CAPACITY_REJECTED",
                manager.execute("set", NAME + ".other", "DEBUG", 60).get("status"));
        when(scheduler.scheduleWithFixedDelay(any(Runnable.class), anyLong(), anyLong(), any(TimeUnit.class)))
                .thenThrow(new RejectedExecutionException());
        LoggerLevelManager rejected = new LoggerLevelManager(name -> access, clock::get, () -> scheduler, 1);
        assertEquals("ERROR", rejected.execute("set", NAME, "DEBUG", 60).get("status"));
        assertEquals("INHERITED", access.level);
    }

    /**
     * 核对 {@code access.level} 的结果，预期为 {@code "WARN"}。
     */
    @Test
    void aChangeDuringInitialInspectionIsRejectedBeforeWriting() {
        access.level = "WARN";
        assertEquals("CONFLICT", manager.execute("set", NAME, "DEBUG", 60).get("status"));
        assertEquals("WARN", access.level);
        verifyNoInteractions(scheduler);
    }

    /**
     * 核对 {@code access.level} 的结果，预期为 {@code "INHERITED"}。
     */
    @Test
    void reflectionAndLinkageFailuresAreIsolated() {
        for (Throwable failure : new Throwable[] {
            new NoSuchMethodException(),
            new IllegalAccessException(),
            new SecurityException(),
            new NoClassDefFoundError(),
            new AbstractMethodError()
        }) {
            LoggerLevelManager unsupported = new LoggerLevelManager(
                    name -> {
                        if (failure instanceof Exception) {
                            throw (Exception) failure;
                        }
                        throw (Error) failure;
                    },
                    clock::get,
                    () -> scheduler,
                    2);
            assertEquals(
                    "UNSUPPORTED", unsupported.execute("set", NAME, "DEBUG", 60).get("status"));
        }
        assertEquals("INHERITED", access.level);
        verifyNoInteractions(scheduler);
    }

    /**
     * 测试使用的 {@code FakeAccess}，以 {@link org.apache.dubbo.qos.logging.LoggerLevelAccess} 作为协作契约。
     */
    private static final class FakeAccess implements LoggerLevelAccess {
        /** 由 {@link #setLevel} 更新，{@link #configuredLevel} 读取。 */
        String level = "INHERITED";

        /** 保存 {@link #isCurrent} 返回的值。 */
        boolean current = true;

        /** 测试使用的失败集合。 */
        boolean failSet, failRestore, failRestoreAfterWrite;

        /**
         * 该实现固定返回 {@code "TEST"}。
         */
        @Override
        public String backend() {
            return "TEST";
        }

        /**
         * 该实现固定返回 {@code "INHERITED"}。
         */
        @Override
        public String originalConfiguredLevel() {
            return "INHERITED";
        }

        /**
         * 读取级别。
         */
        @Override
        public String configuredLevel() {
            return level;
        }

        /**
         * 返回路径中使用 {@code "INHERITED".equals(level) ? "INFO" : level} 作为结果。
         */
        @Override
        public String effectiveLevel() {
            return "INHERITED".equals(level) ? "INFO" : level;
        }

        /**
         * 读取当前。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean isCurrent() {
            return current;
        }

        /**
         * 将 {@code value} 保存到字段 {@code level}。
         *
         * @param value 值
         */
        @Override
        public void setLevel(String value) {
            level = value;
            if (failSet) {
                throw new IllegalStateException("setter failed after writing");
            }
        }

        /**
         * {@code failRestore} 成立时抛出 {@code IllegalStateException}。
         */
        @Override
        public void restore() {
            if (failRestore) {
                throw new IllegalStateException("restore failed");
            }
            level = "INHERITED";
            if (failRestoreAfterWrite) {
                throw new IllegalStateException("update failed after restoring");
            }
        }
    }
}
