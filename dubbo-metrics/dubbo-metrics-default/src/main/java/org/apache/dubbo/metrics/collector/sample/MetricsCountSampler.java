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
package org.apache.dubbo.metrics.collector.sample;

import org.apache.dubbo.metrics.model.Metric;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 运行指标采集的接口。
 * 承接 {@link org.apache.dubbo.metrics.collector.sample.MetricsSampler} 的约定。
 */
public interface MetricsCountSampler<S, K, M extends Metric> extends MetricsSampler {

    /**
     * 实现 {@code inc} 时以来源、指标名称为输入。
     *
     * @param source 来源
     * @param metricName 指标名称
     */
    void inc(S source, K metricName);

    /**
     * 读取数量。
     *
     * @param metricName 指标名称
     * @return 数量
     */
    Optional<ConcurrentHashMap<M, AtomicLong>> getCount(K metricName);
}
