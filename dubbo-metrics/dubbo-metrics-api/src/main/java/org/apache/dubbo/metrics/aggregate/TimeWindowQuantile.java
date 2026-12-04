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

import com.tdunning.math.stats.TDigest;

/**
 * 保存运行指标采集所需的{@code compression}、{@code slidingWindow}。
 *
 * Wrapper around TDigest.
 */
public class TimeWindowQuantile {

    private final double compression;

    /** 在 {@link #quantile} 中通过 {@code values} 访问的 {@code DigestSlidingWindow}。 */
    private final DigestSlidingWindow slidingWindow;

    /**
     * 构造时保存{@code compression}。
     */
    public TimeWindowQuantile(double compression, int bucketNum, int timeWindowSeconds) {
        this.compression = compression;
        this.slidingWindow =
                new DigestSlidingWindow(compression, bucketNum, TimeUnit.SECONDS.toMillis(timeWindowSeconds));
    }

    /**
     * 通过 {@code mergeDigest} 追加条目。
     */
    public double quantile(double q) {
        TDigest mergeDigest = new DubboMergingDigest(compression);
        List<TDigest> validWindows = this.slidingWindow.values();
        for (TDigest window : validWindows) {
            mergeDigest.add(window);
        }
        // This may return Double.NaN, and it's correct behavior.
        // see: https://github.com/prometheus/client_golang/issues/85
        return mergeDigest.quantile(q);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.slidingWindow.currentPane().getValue().add(value)}。
     *
     * @param value 值
     */
    public void add(double value) {
        this.slidingWindow.currentPane().getValue().add(value);
    }

    /**
     * 运行指标采集中的 {@code DigestSlidingWindow}。
     * 承接 {@link org.apache.dubbo.metrics.aggregate.SlidingWindow} 的约定。
     *
     * Sliding window of type TDigest.
     */
    private static class DigestSlidingWindow extends SlidingWindow<TDigest> {

        private final double compression;

        /**
         * 构造时保存{@code compression}。
         *
         * @param sampleCount 采样样本数量
         */
        public DigestSlidingWindow(double compression, int sampleCount, long intervalInMs) {
            super(sampleCount, intervalInMs);
            this.compression = compression;
        }

        /**
         * 新建并返回 {@code DubboMergingDigest}。
         *
         * @param timeMillis 时间毫秒
         * @see org.apache.dubbo.metrics.aggregate.SlidingWindow#newEmptyValue
         */
        @Override
        public TDigest newEmptyValue(long timeMillis) {
            return new DubboMergingDigest(compression);
        }

        /**
         * 相关处理委托给 {@code pane.setStartInMs}。
         *
         * @param startTime 启动时间
         * @see org.apache.dubbo.metrics.aggregate.SlidingWindow#resetPaneTo
         */
        @Override
        protected Pane<TDigest> resetPaneTo(final Pane<TDigest> pane, long startTime) {
            pane.setStartInMs(startTime);
            pane.setValue(new DubboMergingDigest(compression));
            return pane;
        }
    }
}
