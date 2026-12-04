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
package org.apache.dubbo.registry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.diagnostics.RegistryPushTrace;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link org.apache.dubbo.registry.RegistryNotifier} 的测试。
 * 可从 {@code deliversTheTraceFromTheSamePushAndRestoresTheWorkerContext} 查看测试输入和断言。
 *
 * Tests registry push coalescing and payload ownership.
 *
 * @date 2026/11/29
 */
class RegistryNotifierTest {
    /**
     * 验证 {@code RegistryPushTrace.current()} 为空。
     */
    @Test
    void deliversTheTraceFromTheSamePushAndRestoresTheWorkerContext() {
        URL registry = URL.valueOf("nacos://127.0.0.1:8848");
        RegistryPushTrace older = RegistryPushTrace.start(registry, "interface", 1);
        RegistryPushTrace newer = RegistryPushTrace.start(registry, "interface", 1);
        List<RegistryPushTrace> observed = new ArrayList<>();
        RegistryNotifier notifier = newNotifier(addresses -> observed.add(RegistryPushTrace.current()));

        RegistryPushTrace.run(older, () -> notifier.notify("older"));
        RegistryPushTrace.run(newer, () -> notifier.notify("newer"));
        tasks.forEach(Runnable::run);

        assertEquals(Collections.singletonList(newer), observed);
        assertNull(RegistryPushTrace.current());
    }

    private final List<Runnable> tasks = new ArrayList<>();
    private final List<Object> delivered = new ArrayList<>();

    /**
     * 核对 {@code delivered} 的结果，预期为 {@code Collections.singletonList("newer")}。
     */
    @Test
    void runsOnlyLatestPushWhenNotificationsAreQueued() {
        RegistryNotifier notifier = newNotifier(delivered::add);
        notifier.notify("older");
        notifier.notify("newer");

        tasks.get(0).run();
        tasks.get(1).run();

        assertEquals(Collections.singletonList("newer"), delivered);
    }

    /**
     * 核对 {@code delivered} 的结果，预期为 {@code Arrays.asList("older", "newer")}。
     */
    @Test
    void finishingAnInFlightRefreshLeavesNewerPushPending() {
        List<Runnable> whileRefreshing = new ArrayList<>();
        RegistryNotifier notifier = newNotifier(addresses -> {
            delivered.add(addresses);
            if (!whileRefreshing.isEmpty()) {
                whileRefreshing.remove(0).run();
            }
        });
        notifier.notify("older");
        whileRefreshing.add(() -> notifier.notify("newer"));

        tasks.get(0).run();
        tasks.get(1).run();

        assertEquals(Arrays.asList("older", "newer"), delivered);
    }

    /**
     * 相关处理委托给 {@code scheduler.submit}。
     */
    private RegistryNotifier newNotifier(Consumer<Object> onNotify) {
        ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
        when(scheduler.submit(any(Runnable.class))).thenAnswer(invocation -> {
            tasks.add(invocation.getArgument(0));
            return CompletableFuture.completedFuture(null);
        });
        return new RegistryNotifier(URL.valueOf("nacos://127.0.0.1:8848"), 0, scheduler) {
            @Override
            protected void doNotify(Object addresses) {
                onNotify.accept(addresses);
            }
        };
    }
}
