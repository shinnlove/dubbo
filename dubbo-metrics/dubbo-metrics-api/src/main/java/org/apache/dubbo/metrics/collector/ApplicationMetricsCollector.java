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

import org.apache.dubbo.metrics.event.TimeCounterEvent;
import org.apache.dubbo.metrics.model.key.MetricsKey;

/**
 * 运行指标采集的接口。
 * 承接 {@link org.apache.dubbo.metrics.collector.MetricsCollector} 的约定。
 *
 * Application-level collector.
 * registration center, configuration center and other scenarios
 *
 * @Params <T>  metrics type
 */
public interface ApplicationMetricsCollector<E extends TimeCounterEvent> extends MetricsCollector<E> {

    /**
     * 实现 {@code increment} 时以指标键为输入。
     *
     * @param metricsKey 指标键
     */
    void increment(MetricsKey metricsKey);

    /**
     * 实现 {@code addApplicationRt} 时以{@code registryOpType}、响应时间为输入。
     *
     * @param responseTime 响应时间
     */
    void addApplicationRt(String registryOpType, Long responseTime);
}
