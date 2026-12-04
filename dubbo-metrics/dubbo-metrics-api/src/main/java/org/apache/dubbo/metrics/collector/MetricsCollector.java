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
package org.apache.dubbo.metrics.collector;

import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.metrics.event.MetricsEvent;
import org.apache.dubbo.metrics.event.TimeCounterEvent;
import org.apache.dubbo.metrics.listener.MetricsLifeListener;
import org.apache.dubbo.metrics.model.sample.MetricSample;

import java.util.List;

/**
 * 运行指标采集的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 *
 * Metrics Collector.
 * An interface of collector to collect framework internal metrics.
 */
@SPI
public interface MetricsCollector<E extends TimeCounterEvent> extends MetricsLifeListener<E> {

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    default boolean isCollectEnabled() {
        return false;
    }

    /**
     * 实现 {@code collect} 时返回 {@code List<MetricSample>} 类型的结果。
     *
     * Collect metrics as {@link MetricSample}
     *
     * @return List of MetricSample
     */
    List<MetricSample> collect();

    /**
     * 实现 {@code calSamplesChanged} 时返回 {@code boolean} 类型的结果。
     *
     * Check if samples have been changed.
     * Note that this method will reset the changed flag to false using CAS.
     *
     * @return true if samples have been changed
     */
    boolean calSamplesChanged();

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param event 事件
     */
    default void initMetrics(MetricsEvent event) {}
    ;
}
