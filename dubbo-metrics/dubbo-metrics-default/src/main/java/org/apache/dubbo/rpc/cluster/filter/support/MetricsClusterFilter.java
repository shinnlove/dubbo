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
package org.apache.dubbo.rpc.cluster.filter.support;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.metrics.collector.DefaultMetricsCollector;
import org.apache.dubbo.metrics.event.MetricsDispatcher;
import org.apache.dubbo.metrics.event.MetricsEventBus;
import org.apache.dubbo.metrics.event.RequestEvent;
import org.apache.dubbo.metrics.model.MethodMetric;
import org.apache.dubbo.rpc.BaseFilter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.filter.ClusterFilter;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;

import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER;
import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER_SIDE;

/**
 * 在 Dubbo SPI 配置中以 {@code metricsClusterFilter} 登记到 {@link org.apache.dubbo.rpc.cluster.filter.ClusterFilter}。
 * 所在模块负责过滤器链组装。
 */
@Activate(group = CONSUMER, onClass = "org.apache.dubbo.metrics.collector.DefaultMetricsCollector")
public class MetricsClusterFilter implements ClusterFilter, BaseFilter.Listener, ScopeModelAware {

    /** 应用作用域模型。由 {@link #setApplicationModel} 更新的状态。 */
    private ApplicationModel applicationModel;

    /** 采集器。 */
    private DefaultMetricsCollector collector;

    /** 应用名称。由 {@link #setApplicationModel} 更新的状态。 */
    private String appName;

    /** 指标分派器。 */
    private MetricsDispatcher metricsDispatcher;

    /** 服务级别。由 {@link #setApplicationModel} 更新的状态。 */
    private boolean serviceLevel;

    /**
     * 设置应用作用域模型。相关处理委托给 {@code applicationModel.getBeanFactory}。
     *
     * @param applicationModel 应用作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelAware#setApplicationModel
     */
    @Override
    public void setApplicationModel(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        this.collector = applicationModel.getBeanFactory().getBean(DefaultMetricsCollector.class);
        this.appName = applicationModel.tryGetApplicationName();
        this.metricsDispatcher = applicationModel.getBeanFactory().getBean(MetricsDispatcher.class);
        this.serviceLevel = MethodMetric.isServiceLevel(applicationModel);
    }

    /**
     * 结果取自 {@code invoker.invoke(invocation)}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.BaseFilter#invoke
     */
    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        return invoker.invoke(invocation);
    }

    /**
     * 处理响应。
     * 具体调用 {@code handleMethodException(result.getException(), invocation)}。
     *
     * @param result 结果
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onResponse(Result result, Invoker<?> invoker, Invocation invocation) {
        handleMethodException(result.getException(), invocation);
    }

    /**
     * 处理错误。具体调用 {@code handleMethodException(t, invocation)}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onError(Throwable t, Invoker<?> invoker, Invocation invocation) {
        handleMethodException(t, invocation);
    }

    /**
     * 处理方法异常。
     * {@code collector == null || !collector.isCollectEnabled()} 成立时直接结束处理。
     *
     * @param invocation 本次调用描述
     */
    private void handleMethodException(Throwable t, Invocation invocation) {
        if (collector == null || !collector.isCollectEnabled()) {
            return;
        }
        if (t instanceof RpcException) {
            RpcException e = (RpcException) t;
            if (e.isForbidden()) {
                MetricsEventBus.publish(RequestEvent.toRequestErrorEvent(
                        applicationModel,
                        appName,
                        metricsDispatcher,
                        invocation,
                        CONSUMER_SIDE,
                        e.getCode(),
                        serviceLevel));
            }
        }
    }
}
