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
package org.apache.dubbo.tracing.handler;

import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.tracing.context.DubboServerContext;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationHandler;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;

/**
 * 分布式追踪中的处理器。承接 {@code ObservationHandler} 的约定。
 */
public class DubboServerTracingObservationHandler<T extends DubboServerContext> implements ObservationHandler<T> {

    /** 参数键，取值为 {@code "traceId"}。 */
    private static final String DEFAULT_TRACE_ID_KEY = "traceId";

    /** 在 {@link #onScopeOpened} 中通过 {@code currentTraceContext} 访问的 {@code Tracer}。 */
    private final Tracer tracer;

    /**
     * 构造时保存{@code tracer}。
     */
    public DubboServerTracingObservationHandler(Tracer tracer) {
        this.tracer = tracer;
    }

    /**
     * 跟踪上下文为空时直接结束处理。相关处理委托给 {@code tracer.currentTraceContext}。
     *
     * @param context 上下文
     */
    @Override
    public void onScopeOpened(T context) {
        TraceContext traceContext = tracer.currentTraceContext().context();
        if (traceContext == null) {
            return;
        }
        RpcContext.getServerContext().setAttachment(DEFAULT_TRACE_ID_KEY, traceContext.traceId());
    }

    /**
     * 判断是否支持上下文。判定条件为 {@code context instanceof DubboServerContext}。
     *
     * @param context 上下文
     * @return 条件是否成立
     */
    @Override
    public boolean supportsContext(Observation.Context context) {
        return context instanceof DubboServerContext;
    }
}
