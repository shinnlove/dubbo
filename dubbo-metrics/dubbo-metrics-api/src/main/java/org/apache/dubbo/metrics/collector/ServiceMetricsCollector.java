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
import org.apache.dubbo.metrics.model.key.MetricsKeyWrapper;
import org.apache.dubbo.rpc.Invocation;

/**
 * 运行指标采集的接口。
 * 承接 {@link org.apache.dubbo.metrics.collector.MetricsCollector} 的约定。
 *
 * Service-level collector.
 * registration center, configuration center and other scenarios
 */
public interface ServiceMetricsCollector<E extends TimeCounterEvent> extends MetricsCollector<E> {

    /**
     * 实现 {@code increment} 时以服务键、包装器为输入。
     *
     * @param serviceKey 服务键
     * @param wrapper 包装器
     * @param size 大小
     */
    void increment(String serviceKey, MetricsKeyWrapper wrapper, int size);

    /**
     * 设置数量。
     *
     * @param metricsKey 指标键
     * @param serviceKey 服务键
     * @param num 数量
     */
    void setNum(MetricsKeyWrapper metricsKey, String serviceKey, int num);

    /**
     * 实现 {@code addServiceRt} 时以服务键、{@code registryOpType}为输入。
     *
     * @param serviceKey 服务键
     * @param responseTime 响应时间
     */
    void addServiceRt(String serviceKey, String registryOpType, Long responseTime);

    /**
     * 实现 {@code addServiceRt} 时以本次调用描述、{@code registryOpType}为输入。
     *
     * @param invocation 本次调用描述
     * @param responseTime 响应时间
     */
    void addServiceRt(Invocation invocation, String registryOpType, Long responseTime);
}
