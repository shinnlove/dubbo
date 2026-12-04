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

import org.apache.dubbo.common.threadpool.event.ThreadPoolExhaustedEvent;
import org.apache.dubbo.common.threadpool.event.ThreadPoolExhaustedListener;
import org.apache.dubbo.metrics.collector.DefaultMetricsCollector;

/**
 * 运行指标采集中的监听器。
 * 承接 {@link org.apache.dubbo.common.threadpool.event.ThreadPoolExhaustedListener} 的约定。
 */
public class MetricThreadPoolExhaustedListener implements ThreadPoolExhaustedListener {

    /** 在 构造函数 中通过 {@code addMetricName} 访问的 {@code ThreadRejectMetricsCountSampler}。 */
    private final ThreadRejectMetricsCountSampler threadRejectMetricsCountSampler;

    /** 线程池执行器名称。 */
    private final String threadPoolExecutorName;

    /**
     * 构造时保存线程池执行器名称。
     *
     * @param threadPoolExecutorName 线程池执行器名称
     * @param collector 采集器
     */
    public MetricThreadPoolExhaustedListener(String threadPoolExecutorName, DefaultMetricsCollector collector) {
        this.threadPoolExecutorName = threadPoolExecutorName;
        this.threadRejectMetricsCountSampler = new ThreadRejectMetricsCountSampler(collector);
    }

    /**
     * 构造时保存线程池执行器名称、{@code threadRejectMetricsCountSampler}。
     *
     * @param threadPoolExecutorName 线程池执行器名称
     */
    public MetricThreadPoolExhaustedListener(String threadPoolExecutorName, ThreadRejectMetricsCountSampler sampler) {
        this.threadPoolExecutorName = threadPoolExecutorName;
        this.threadRejectMetricsCountSampler = sampler;
        this.threadRejectMetricsCountSampler.addMetricName(threadPoolExecutorName);
    }

    /**
     * 处理事件。
     * 具体调用 {@code threadRejectMetricsCountSampler.inc(threadPoolExecutorName, threadPoolExecutorName)}。
     *
     * @param event 事件
     * @see org.apache.dubbo.common.threadpool.event.ThreadPoolExhaustedListener#onEvent
     */
    @Override
    public void onEvent(ThreadPoolExhaustedEvent event) {
        threadRejectMetricsCountSampler.inc(threadPoolExecutorName, threadPoolExecutorName);
    }
}
