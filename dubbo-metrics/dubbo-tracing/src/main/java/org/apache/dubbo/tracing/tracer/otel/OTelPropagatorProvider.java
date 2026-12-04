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
package org.apache.dubbo.tracing.tracer.otel;

import org.apache.dubbo.tracing.tracer.PropagatorProvider;

import io.micrometer.tracing.otel.bridge.OtelPropagator;
import io.micrometer.tracing.propagation.Propagator;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.propagation.ContextPropagators;

/**
 * 分布式追踪中的 {@code OTelPropagatorProvider}。
 * 承接 {@link org.apache.dubbo.tracing.tracer.PropagatorProvider} 的约定。
 * 主要处理入口为 {@code createMicrometerPropagator}。
 */
public class OTelPropagatorProvider implements PropagatorProvider {

    /** 由 {@link #createMicrometerPropagator} 更新，{@link #getPropagator} 读取。 */
    private static Propagator propagator;

    /**
     * 返回字段 {@code propagator}。
     *
     * @see org.apache.dubbo.tracing.tracer.PropagatorProvider#getPropagator
     */
    @Override
    public Propagator getPropagator() {
        return propagator;
    }

    /**
     * 将 {@code new OtelPropagator(contextPropagators, tracer)} 保存到字段 {@code propagator}。
     */
    protected static void createMicrometerPropagator(ContextPropagators contextPropagators, Tracer tracer) {
        propagator = new OtelPropagator(contextPropagators, tracer);
    }
}
