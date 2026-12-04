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
package org.apache.dubbo.metrics.report;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

/**
 * 运行指标采集中的报告器。
 * 承接 {@link org.apache.dubbo.metrics.report.AbstractMetricsReporter} 的约定。
 */
public class DefaultMetricsReporter extends AbstractMetricsReporter {

    /** 在 {@link #getResponseWithName} 中通过 {@code getMeters} 访问的 {@code SimpleMeterRegistry}。 */
    SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

    /**
     * 将 {@code url, applicationModel} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param applicationModel 应用作用域模型
     */
    protected DefaultMetricsReporter(URL url, ApplicationModel applicationModel) {
        super(url, applicationModel);
    }

    /**
     * 读取响应。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.metrics.report.MetricsReporter#getResponse
     */
    @Override
    public String getResponse() {
        return null;
    }

    /**
     * 相关处理委托给 {@code meterRegistry.getMeters}。
     *
     * @param metricsName 指标名称
     * @see org.apache.dubbo.metrics.report.MetricsReporter#getResponseWithName
     */
    @Override
    public String getResponseWithName(String metricsName) {
        Map<String, List<Tag>> metricsTags = new HashMap<>();
        Map<String, Object> metricsValue = new HashMap<>();
        StringBuilder sb = new StringBuilder();
        meterRegistry.getMeters().stream()
                .filter(meter -> {
                    if (meter == null || meter.getId() == null || meter.getId().getName() == null) {
                        return false;
                    }
                    if (metricsName != null) {
                        return meter.getId().getName().contains(metricsName);
                    }
                    return true;
                })
                .forEach(meter -> {
                    Object value = null;
                    if (meter instanceof Counter) {
                        Counter counter = (Counter) meter;
                        value = counter.count();
                    }
                    if (meter instanceof Gauge) {
                        Gauge gauge = (Gauge) meter;
                        value = gauge.value();
                    }
                    if (meter instanceof Timer) {
                        Timer timer = (Timer) meter;
                        value = timer.totalTime(TimeUnit.MILLISECONDS);
                    }
                    metricsTags.put(meter.getId().getName(), meter.getId().getTags());
                    metricsValue.put(meter.getId().getName(), value);
                });
        metricsValue.forEach((key, value) -> {
            sb.append(key).append("{");
            List<Tag> tags = metricsTags.get(key);
            if (tags != null && tags.size() > 0) {
                tags.forEach(tag -> {
                    sb.append(tag.getKey()).append("=").append(tag.getValue()).append(",");
                });
            }
            sb.append("} ").append(value).append(System.lineSeparator());
        });
        return sb.toString();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code addMeterRegistry(meterRegistry)}。
     *
     * @see org.apache.dubbo.metrics.report.AbstractMetricsReporter#doInit
     */
    @Override
    protected void doInit() {
        addMeterRegistry(meterRegistry);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.metrics.report.AbstractMetricsReporter#doDestroy
     */
    @Override
    protected void doDestroy() {}
}
