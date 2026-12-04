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
package org.apache.dubbo.metrics.filter;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.config.MetricsConfig;
import org.apache.dubbo.metrics.collector.DefaultMetricsCollector;
import org.apache.dubbo.metrics.event.MetricsDispatcher;
import org.apache.dubbo.metrics.event.MetricsEventBus;
import org.apache.dubbo.metrics.event.RequestEvent;
import org.apache.dubbo.metrics.model.MethodMetric;
import org.apache.dubbo.metrics.model.MetricsSupport;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;

import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER;
import static org.apache.dubbo.common.constants.CommonConstants.PROVIDER;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.metrics.DefaultConstants.METRIC_FILTER_EVENT;
import static org.apache.dubbo.metrics.DefaultConstants.METRIC_THROWABLE;

/**
 * 运行指标采集中的过滤器。承接 {@link org.apache.dubbo.rpc.model.ScopeModelAware} 的约定。
 */
public class MetricsFilter implements ScopeModelAware {

    /** 应用作用域模型。由 {@link #setApplicationModel} 更新的状态。 */
    private ApplicationModel applicationModel;

    /** 记录 MetricsFilter 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER = LoggerFactory.getErrorTypeAwareLogger(MetricsFilter.class);

    private boolean rpcMetricsEnable;

    /** 应用名称。由 {@link #setApplicationModel} 更新的状态。 */
    private String appName;

    /** 指标分派器。 */
    private MetricsDispatcher metricsDispatcher;

    /** 默认指标采集器。 */
    private DefaultMetricsCollector defaultMetricsCollector;

    /** 服务级别。由 {@link #setApplicationModel} 更新的状态。 */
    private boolean serviceLevel;

    /**
     * 设置应用作用域模型。相关处理委托给 {@code applicationModel.tryGetApplicationName}。
     *
     * @param applicationModel 应用作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelAware#setApplicationModel
     */
    @Override
    public void setApplicationModel(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        this.rpcMetricsEnable = applicationModel
                .getApplicationConfigManager()
                .getMetrics()
                .map(MetricsConfig::getEnableRpc)
                .orElse(false);
        this.appName = applicationModel.tryGetApplicationName();
        this.metricsDispatcher = applicationModel.getBeanFactory().getBean(MetricsDispatcher.class);
        this.defaultMetricsCollector = applicationModel.getBeanFactory().getBean(DefaultMetricsCollector.class);
        serviceLevel = MethodMetric.isServiceLevel(applicationModel);
    }

    /**
     * 相关处理委托给 {@code MetricsSupport.getSide}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        return invoke(invoker, invocation, PROVIDER.equals(MetricsSupport.getSide(invocation)));
    }

    /**
     * 通过 {@code invocation} 记录键值映射。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    public Result invoke(Invoker<?> invoker, Invocation invocation, boolean isProvider) throws RpcException {
        if (rpcMetricsEnable) {
            try {
                RequestEvent requestEvent = RequestEvent.toRequestEvent(
                        applicationModel,
                        appName,
                        metricsDispatcher,
                        defaultMetricsCollector,
                        invocation,
                        isProvider ? PROVIDER : CONSUMER,
                        serviceLevel);
                MetricsEventBus.before(requestEvent);
                invocation.put(METRIC_FILTER_EVENT, requestEvent);
            } catch (Throwable t) {
                LOGGER.warn(INTERNAL_ERROR, "", "", "Error occurred when invoke.", t);
            }
        }
        return invoker.invoke(invocation);
    }

    /**
     * 处理响应。相关处理委托给 {@code MetricsSupport.getSide}。
     *
     * @param result 结果
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    public void onResponse(Result result, Invoker<?> invoker, Invocation invocation) {
        if (rpcMetricsEnable) {
            onResponse(result, invoker, invocation, PROVIDER.equals(MetricsSupport.getSide(invocation)));
        }
    }

    /**
     * 处理响应。相关处理委托给 {@code MetricsEventBus.after}。
     *
     * @param result 结果
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    public void onResponse(Result result, Invoker<?> invoker, Invocation invocation, boolean isProvider) {
        Object eventObj = invocation.get(METRIC_FILTER_EVENT);
        if (eventObj != null) {
            try {
                MetricsEventBus.after((RequestEvent) eventObj, result);
            } catch (Throwable t) {
                LOGGER.warn(INTERNAL_ERROR, "", "", "Error occurred when onResponse.", t);
            }
        }
    }

    /**
     * 处理错误。相关处理委托给 {@code MetricsSupport.getSide}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    public void onError(Throwable t, Invoker<?> invoker, Invocation invocation) {
        if (rpcMetricsEnable) {
            onError(t, invoker, invocation, PROVIDER.equals(MetricsSupport.getSide(invocation)));
        }
    }

    /**
     * 处理错误。相关处理委托给 {@code requestEvent.putAttachment}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    public void onError(Throwable t, Invoker<?> invoker, Invocation invocation, boolean isProvider) {
        Object eventObj = invocation.get(METRIC_FILTER_EVENT);
        if (eventObj != null) {
            try {
                RequestEvent requestEvent = (RequestEvent) eventObj;
                requestEvent.putAttachment(METRIC_THROWABLE, t);
                MetricsEventBus.error(requestEvent);
            } catch (Throwable throwable) {
                LOGGER.warn(INTERNAL_ERROR, "", "", "Error occurred when onResponse.", throwable);
            }
        }
    }
}
