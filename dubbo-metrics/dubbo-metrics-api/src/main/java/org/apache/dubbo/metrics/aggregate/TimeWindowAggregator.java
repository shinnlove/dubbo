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

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.DoubleAccumulator;
import java.util.concurrent.atomic.LongAdder;

/**
 * 保存运行指标采集所需的{@code slidingWindow}。
 */
public class TimeWindowAggregator {

    /** 保存 {@link #getSlidingWindow} 返回的值。 */
    private final SnapshotSlidingWindow slidingWindow;

    /**
     * 使用{@code bucketNum}、{@code timeWindowSeconds} 创建 {@code TimeWindowAggregator}。
     */
    public TimeWindowAggregator(int bucketNum, int timeWindowSeconds) {
        this.slidingWindow = new SnapshotSlidingWindow(bucketNum, TimeUnit.SECONDS.toMillis(timeWindowSeconds));
    }

    /**
     * 返回字段 {@code slidingWindow}。
     */
    public SnapshotSlidingWindow getSlidingWindow() {
        return slidingWindow;
    }

    /**
     * 通过 {@code sample} 追加条目。
     *
     * @param value 值
     */
    public void add(double value) {
        SnapshotObservation sample = this.slidingWindow.currentPane().getValue();
        sample.add(value);
    }

    /**
     * 相关处理委托给 {@code aggregatedEntry.setAvg}。
     */
    public SampleAggregatedEntry get() {
        SampleAggregatedEntry aggregatedEntry = new SampleAggregatedEntry();

        double total = 0L;
        long count = 0;
        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;

        List<SnapshotObservation> windows = this.slidingWindow.values();

        for (SnapshotObservation window : windows) {
            total += window.getTotal();
            count += window.getCount();

            max = Math.max(max, window.getMax());
            min = Math.min(min, window.getMin());
        }

        if (count > 0) {
            double avg = total / count;
            aggregatedEntry.setAvg(Math.round(avg * 100.0) / 100.0);
        } else {
            aggregatedEntry.setAvg(0);
        }

        aggregatedEntry.setMax(max == Double.MIN_VALUE ? 0 : max);
        aggregatedEntry.setMin(min == Double.MAX_VALUE ? 0 : min);
        aggregatedEntry.setTotal(total);
        aggregatedEntry.setCount(count);

        return aggregatedEntry;
    }

    /**
     * 运行指标采集中的 {@code SnapshotSlidingWindow}。
     * 承接 {@link org.apache.dubbo.metrics.aggregate.SlidingWindow} 的约定。
     */
    public static class SnapshotSlidingWindow extends SlidingWindow<SnapshotObservation> {

        /**
         * 将 {@code sampleCount, intervalInMs} 传给父类构造器。
         *
         * @param sampleCount 采样样本数量
         */
        public SnapshotSlidingWindow(int sampleCount, long intervalInMs) {
            super(sampleCount, intervalInMs);
        }

        /**
         * 新建并返回 {@code SnapshotObservation}。
         *
         * @param timeMillis 时间毫秒
         * @see org.apache.dubbo.metrics.aggregate.SlidingWindow#newEmptyValue
         */
        @Override
        public SnapshotObservation newEmptyValue(long timeMillis) {
            return new SnapshotObservation();
        }

        /**
         * 相关处理委托给 {@code pane.setStartInMs}。
         *
         * @param startTime 启动时间
         * @see org.apache.dubbo.metrics.aggregate.SlidingWindow#resetPaneTo
         */
        @Override
        protected Pane<SnapshotObservation> resetPaneTo(final Pane<SnapshotObservation> pane, long startTime) {
            pane.setStartInMs(startTime);
            pane.getValue().reset();
            return pane;
        }
    }

    /**
     * 保存运行指标采集所需的最小值、最大值、总数。
     */
    public static class SnapshotObservation {

        /** 最小值。 */
        private final AtomicReference<Double> min = new AtomicReference<>(Double.MAX_VALUE);

        /** 最大值。 */
        private final AtomicReference<Double> max = new AtomicReference<>(0d);

        /** 总数。 */
        private final DoubleAccumulator total = new DoubleAccumulator((x, y) -> x + y, 0);

        /** 数量。 */
        private final LongAdder count = new LongAdder();

        /**
         * 其中更新最小值的步骤交给 {@link #updateMin}。
         *
         * @param sample 采样样本
         */
        public void add(double sample) {
            total.accumulate(sample);
            count.increment();
            updateMin(sample);
            updateMax(sample);
        }

        /**
         * 更新最小值。相关处理委托给 {@code min.compareAndSet}。
         *
         * @param sample 采样样本
         */
        private void updateMin(double sample) {
            Double curMin;
            do {
                curMin = min.get();
            } while (sample < curMin && !min.compareAndSet(curMin, sample));
        }

        /**
         * 更新最大值。相关处理委托给 {@code max.compareAndSet}。
         *
         * @param sample 采样样本
         */
        private void updateMax(double sample) {
            Double curMax;
            do {
                curMax = max.get();
                if (sample <= curMax) {
                    return;
                }

            } while (!max.compareAndSet(curMax, sample));
        }

        /**
         * 相关处理委托给 {@code min.set}。
         */
        public void reset() {
            min.set(Double.MAX_VALUE);
            max.set(0d);
            count.reset();
            total.reset();
        }

        /**
         * 读取最小值。结果取自 {@code min.get()}。
         *
         * @return 最小值
         */
        public double getMin() {
            return min.get();
        }

        /**
         * 读取最大值。结果取自 {@code max.get()}。
         *
         * @return 最大值
         */
        public double getMax() {
            return max.get();
        }

        /**
         * 读取总数。结果取自 {@code total.get()}。
         *
         * @return 总数
         */
        public Double getTotal() {
            return total.get();
        }

        /**
         * 读取数量。结果取自 {@code count.sum()}。
         *
         * @return 数量
         */
        public long getCount() {
            return count.sum();
        }
    }
}
