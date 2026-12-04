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
package org.apache.dubbo.tracing;

import org.apache.dubbo.tracing.context.DubboClientContext;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationConvention;

/**
 * 分布式追踪的接口。承接 {@code ObservationConvention} 的约定。
 *
 * {@link ObservationConvention} for a {@link DubboClientContext}.
 */
public interface DubboClientObservationConvention extends ObservationConvention<DubboClientContext> {
    /**
     * 判断是否支持上下文。判定条件为 {@code context instanceof DubboClientContext}。
     *
     * @param context 上下文
     * @return 条件是否成立
     */
    @Override
    default boolean supportsContext(Observation.Context context) {
        return context instanceof DubboClientContext;
    }
}
