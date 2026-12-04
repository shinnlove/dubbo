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
package org.apache.dubbo.metrics.aggregate;

import java.util.concurrent.atomic.LongAdder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link org.apache.dubbo.metrics.aggregate.SlidingWindow} 的测试。
 * 可从 {@code testGetPaneData} 查看测试输入和断言。
 */
class SlidingWindowTest {

    static final int paneCount = 10;

    static final long intervalInMs = 2000;

    /** 由 {@link #setup} 更新的状态。 */
    TestSlidingWindow window;

    /**
     * 将 {@code new TestSlidingWindow(paneCount, intervalInMs)} 保存到字段 {@code window}。
     */
    @BeforeEach
    void setup() {
        window = new TestSlidingWindow(paneCount, intervalInMs);
    }

    /**
     * 相关处理委托给 {@code window.currentPane}。
     */
    @RepeatedTest(1000)
    void testCurrentPane() {
        assertNull(window.currentPane(/* invalid time*/ -1L));
        long timeInMs = System.currentTimeMillis();
        Pane<LongAdder> currentPane = window.currentPane(timeInMs);
        assertNotNull(currentPane);
        // reuse test
        assertEquals(currentPane, window.currentPane(timeInMs + window.getPaneIntervalInMs() * paneCount));
    }

    /**
     * 验证 {@code window.getPaneValue(time + window.getPaneIntervalInMs())} 为空。
     */
    @Test
    void testGetPaneData() {
        assertNull(window.getPaneValue(/* invalid time*/ -1L));
        long time = System.currentTimeMillis();
        window.currentPane(time);
        assertNotNull(window.getPaneValue(time));
        assertNull(window.getPaneValue(time + window.getPaneIntervalInMs()));
    }

    /**
     * 核对 {@code window.newEmptyValue(System.currentTimeMillis()).sum()} 的结果，预期为 {@code 0L}。
     */
    @Test
    void testNewEmptyValue() {
        assertEquals(0L, window.newEmptyValue(System.currentTimeMillis()).sum());
    }

    /**
     * 核对 {@code currentPane.getValue().sum()} 的结果，预期为 {@code 1}。
     */
    @Test
    void testResetPaneTo() {
        Pane<LongAdder> currentPane = window.currentPane();
        currentPane.getValue().add(2);
        currentPane.getValue().add(1);
        assertEquals(3, currentPane.getValue().sum());
        window.resetPaneTo(currentPane, System.currentTimeMillis());
        assertEquals(0, currentPane.getValue().sum());
        currentPane.getValue().add(1);
        assertEquals(1, currentPane.getValue().sum());
    }

    /**
     * 验证 {@code time < window.calculatePaneStart(time) + window.getPaneIntervalInMs()} 为真。
     */
    @Test
    void testCalculatePaneStart() {
        long time = System.currentTimeMillis();
        assertTrue(window.calculatePaneStart(time) <= time);
        assertTrue(time < window.calculatePaneStart(time) + window.getPaneIntervalInMs());
    }

    /**
     * 验证 {@code window.isPaneDeprecated(currentPane)} 为真。
     */
    @Test
    void testIsPaneDeprecated() {
        Pane<LongAdder> currentPane = window.currentPane();
        currentPane.setStartInMs(1000000L);
        assertTrue(window.isPaneDeprecated(currentPane));
    }

    /**
     * 验证 {@code 0 < window.list().size()} 为真。
     */
    @Test
    void testList() {
        window.currentPane();
        assertTrue(0 < window.list().size());
    }

    /**
     * 核对 {@code sum} 的结果，预期为 {@code 10}。
     */
    @Test
    void testValues() {
        window.currentPane().getValue().add(10);
        long sum = 0;
        for (LongAdder value : window.values()) {
            sum += value.sum();
        }
        assertEquals(10, sum);
    }

    /**
     * 核对 {@code window.getIntervalInMs()} 的结果，预期为 {@code intervalInMs}。
     */
    @Test
    void testGetIntervalInMs() {
        assertEquals(intervalInMs, window.getIntervalInMs());
    }

    /**
     * 核对 {@code window.getPaneIntervalInMs()} 的结果，预期为 {@code intervalInMs / paneCount}。
     */
    @Test
    void testGetPaneIntervalInMs() {
        assertEquals(intervalInMs / paneCount, window.getPaneIntervalInMs());
    }

    /**
     * 测试使用的 {@code TestSlidingWindow}，以 {@link org.apache.dubbo.metrics.aggregate.SlidingWindow} 作为协作契约。
     */
    private static class TestSlidingWindow extends SlidingWindow<LongAdder> {

        /**
         * 将 {@code paneCount, intervalInMs} 传给父类构造器。
         */
        public TestSlidingWindow(int paneCount, long intervalInMs) {
            super(paneCount, intervalInMs);
        }

        /**
         * 新建并返回 {@code LongAdder}。
         *
         * @param timeMillis 时间毫秒
         */
        @Override
        public LongAdder newEmptyValue(long timeMillis) {
            return new LongAdder();
        }

        /**
         * 相关处理委托给 {@code pane.setStartInMs}。
         */
        @Override
        protected Pane<LongAdder> resetPaneTo(Pane<LongAdder> pane, long startInMs) {
            pane.setStartInMs(startInMs);
            pane.getValue().reset();
            return pane;
        }
    }
}
