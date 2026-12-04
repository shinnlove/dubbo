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
package org.apache.dubbo.tracing.filter;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.BaseFilter;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;
import org.apache.dubbo.tracing.DefaultDubboServerObservationConvention;
import org.apache.dubbo.tracing.DubboObservationDocumentation;
import org.apache.dubbo.tracing.DubboServerObservationConvention;
import org.apache.dubbo.tracing.context.DubboServerContext;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;

import static org.apache.dubbo.common.constants.CommonConstants.PROVIDER;

/**
 * 在 Dubbo SPI 配置中以 {@code observationreceiver} 登记到 {@link org.apache.dubbo.rpc.Filter}。
 * 所在模块负责分布式追踪。
 *
 * A {@link Filter} that creates an {@link Observation} around the incoming message.
 */
@Activate(
        group = PROVIDER,
        order = Integer.MIN_VALUE + 50,
        onClass = "io.micrometer.observation.NoopObservationRegistry")
public class ObservationReceiverFilter implements Filter, BaseFilter.Listener, ScopeModelAware {

    private final ObservationRegistry observationRegistry;

    private final DubboServerObservationConvention serverObservationConvention;

    /**
     * 使用应用作用域模型 创建 {@code ObservationReceiverFilter}。
     *
     * @param applicationModel 应用作用域模型
     */
    public ObservationReceiverFilter(ApplicationModel applicationModel) {
        observationRegistry = applicationModel.getBeanFactory().getBean(ObservationRegistry.class);
        serverObservationConvention = applicationModel.getBeanFactory().getBean(DubboServerObservationConvention.class);
    }

    /**
     * {@code observationRegistry}为空时返回 {@code invoker.invoke(invocation)}。
     * 通过 {@code invoker} 委托执行调用。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.BaseFilter#invoke
     */
    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        if (observationRegistry == null) {
            return invoker.invoke(invocation);
        }
        final DubboServerContext receiverContext = new DubboServerContext(invoker, invocation);
        final Observation observation = DubboObservationDocumentation.SERVER.observation(
                this.serverObservationConvention,
                DefaultDubboServerObservationConvention.getInstance(),
                () -> receiverContext,
                observationRegistry);
        invocation.put(Observation.class, observation.start());
        return observation.scoped(() -> invoker.invoke(invocation));
    }

    /**
     * 处理响应。{@code observation}为空时直接结束处理。
     *
     * @param appResponse 应用响应
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onResponse(Result appResponse, Invoker<?> invoker, Invocation invocation) {
        final Observation observation = getObservation(invocation);
        if (observation == null) {
            return;
        }
        if (appResponse != null && appResponse.hasException()) {
            observation.error(appResponse.getException());
        }
        observation.stop();
    }

    /**
     * 处理错误。{@code observation}为空时直接结束处理。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onError(Throwable t, Invoker<?> invoker, Invocation invocation) {
        final Observation observation = getObservation(invocation);
        if (observation == null) {
            return;
        }
        observation.error(t);
        observation.stop();
    }

    /**
     * 返回路径中使用 {@code (Observation) invocation.get(Observation.class)} 作为结果。
     *
     * @param invocation 本次调用描述
     */
    private Observation getObservation(Invocation invocation) {
        return (Observation) invocation.get(Observation.class);
    }
}
