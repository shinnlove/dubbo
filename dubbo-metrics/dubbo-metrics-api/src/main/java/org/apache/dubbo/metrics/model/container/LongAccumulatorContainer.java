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
package org.apache.dubbo.metrics.model.container;

import org.apache.dubbo.metrics.model.key.MetricsKeyWrapper;

import java.util.concurrent.atomic.LongAccumulator;

/**
 * 运行指标采集中的 {@code LongAccumulatorContainer}。
 * 承接 {@link org.apache.dubbo.metrics.model.container.LongContainer} 的约定。
 */
public class LongAccumulatorContainer extends LongContainer<LongAccumulator> {
    /**
     * 使用指标键包装器、{@code accumulator} 创建 {@code LongAccumulatorContainer}。
     *
     * @param metricsKeyWrapper 指标键包装器
     */
    public LongAccumulatorContainer(MetricsKeyWrapper metricsKeyWrapper, LongAccumulator accumulator) {
        super(
                metricsKeyWrapper,
                () -> accumulator,
                (responseTime, longAccumulator) -> longAccumulator.accumulate(responseTime));
    }
}
