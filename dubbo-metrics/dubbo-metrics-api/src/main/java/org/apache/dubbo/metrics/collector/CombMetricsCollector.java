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

import org.apache.dubbo.metrics.data.BaseStatComposite;
import org.apache.dubbo.metrics.event.MetricsEventMulticaster;
import org.apache.dubbo.metrics.event.TimeCounterEvent;
import org.apache.dubbo.metrics.listener.AbstractMetricsListener;
import org.apache.dubbo.metrics.model.MethodMetric;
import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.model.key.MetricsKeyWrapper;
import org.apache.dubbo.metrics.model.sample.MetricSample;
import org.apache.dubbo.rpc.Invocation;

import java.util.List;

import static org.apache.dubbo.metrics.MetricsConstants.SELF_INCREMENT_SIZE;

/**
 * 运行指标采集中的采集器。
 * 承接 {@link org.apache.dubbo.metrics.listener.AbstractMetricsListener} 的约定。
 */
public abstract class CombMetricsCollector<E extends TimeCounterEvent> extends AbstractMetricsListener<E>
        implements ApplicationMetricsCollector<E>, ServiceMetricsCollector<E>, MethodMetricsCollector<E> {

    /** 保存 {@link #getStats} 返回的值。 */
    protected final BaseStatComposite stats;

    /** 由 {@link #setEventMulticaster} 更新，{@link #getEventMulticaster} 读取。 */
    private MetricsEventMulticaster eventMulticaster;

    /**
     * 构造时保存{@code stats}。
     */
    public CombMetricsCollector(BaseStatComposite stats) {
        this.stats = stats;
    }

    /**
     * 将 {@code eventMulticaster} 保存到字段 {@code eventMulticaster}。
     */
    protected void setEventMulticaster(MetricsEventMulticaster eventMulticaster) {
        this.eventMulticaster = eventMulticaster;
    }

    /**
     * 设置数量。具体调用 {@code this.stats.setServiceKey(metricsKey, serviceKey, num)}。
     *
     * @param metricsKey 指标键
     * @param serviceKey 服务键
     * @param num 数量
     * @see org.apache.dubbo.metrics.collector.ServiceMetricsCollector#setNum
     */
    @Override
    public void setNum(MetricsKeyWrapper metricsKey, String serviceKey, int num) {
        this.stats.setServiceKey(metricsKey, serviceKey, num);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.stats.incrementApp(metricsKey, SELF_INCREMENT_SIZE)}。
     *
     * @param metricsKey 指标键
     * @see org.apache.dubbo.metrics.collector.ApplicationMetricsCollector#increment
     */
    @Override
    public void increment(MetricsKey metricsKey) {
        this.stats.incrementApp(metricsKey, SELF_INCREMENT_SIZE);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.stats.incrementServiceKey(metricsKeyWrapper, serviceKey, size)}。
     *
     * @param serviceKey 服务键
     * @param metricsKeyWrapper 指标键包装器
     * @param size 大小
     */
    public void increment(String serviceKey, MetricsKeyWrapper metricsKeyWrapper, int size) {
        this.stats.incrementServiceKey(metricsKeyWrapper, serviceKey, size);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code stats.calcApplicationRt(registryOpType, responseTime)}。
     *
     * @param responseTime 响应时间
     * @see org.apache.dubbo.metrics.collector.ApplicationMetricsCollector#addApplicationRt
     */
    @Override
    public void addApplicationRt(String registryOpType, Long responseTime) {
        stats.calcApplicationRt(registryOpType, responseTime);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code stats.calcServiceKeyRt(serviceKey, registryOpType, responseTime)}。
     *
     * @param serviceKey 服务键
     * @param responseTime 响应时间
     * @see org.apache.dubbo.metrics.collector.ServiceMetricsCollector
     */
    @Override
    public void addServiceRt(String serviceKey, String registryOpType, Long responseTime) {
        stats.calcServiceKeyRt(serviceKey, registryOpType, responseTime);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code stats.calcServiceKeyRt(invocation, registryOpType, responseTime)}。
     *
     * @param invocation 本次调用描述
     * @param responseTime 响应时间
     * @see org.apache.dubbo.metrics.collector.ServiceMetricsCollector
     */
    @Override
    public void addServiceRt(Invocation invocation, String registryOpType, Long responseTime) {
        stats.calcServiceKeyRt(invocation, registryOpType, responseTime);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code stats.calcMethodKeyRt(invocation, registryOpType, responseTime)}。
     *
     * @param invocation 本次调用描述
     * @param responseTime 响应时间
     * @see org.apache.dubbo.metrics.collector.MethodMetricsCollector#addMethodRt
     */
    @Override
    public void addMethodRt(Invocation invocation, String registryOpType, Long responseTime) {
        stats.calcMethodKeyRt(invocation, registryOpType, responseTime);
    }

    /**
     * 设置应用数量。具体调用 {@code stats.setAppKey(metricsKey, num)}。
     *
     * @param metricsKey 指标键
     * @param num 数量
     */
    public void setAppNum(MetricsKey metricsKey, Long num) {
        stats.setAppKey(metricsKey, num);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.stats.incrementMethodKey(wrapper, methodMetric, size)}。
     *
     * @param methodMetric 方法指标
     * @param wrapper 包装器
     * @param size 大小
     * @see org.apache.dubbo.metrics.collector.MethodMetricsCollector#increment
     */
    @Override
    public void increment(MethodMetric methodMetric, MetricsKeyWrapper wrapper, int size) {
        this.stats.incrementMethodKey(wrapper, methodMetric, size);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.stats.initMethodKey(wrapper, invocation)}。
     *
     * @param invocation 本次调用描述
     * @param wrapper 包装器
     * @see org.apache.dubbo.metrics.collector.MethodMetricsCollector#init
     */
    @Override
    public void init(Invocation invocation, MetricsKeyWrapper wrapper) {
        this.stats.initMethodKey(wrapper, invocation);
    }

    /**
     * 结果取自 {@code stats.export(category)}。
     */
    protected List<MetricSample> export(MetricsCategory category) {
        return stats.export(category);
    }

    /**
     * 返回字段 {@code eventMulticaster}。
     */
    public MetricsEventMulticaster getEventMulticaster() {
        return eventMulticaster;
    }

    /**
     * 处理事件。具体调用 {@code eventMulticaster.publishEvent(event)}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsListener#onEvent
     */
    @Override
    public void onEvent(TimeCounterEvent event) {
        eventMulticaster.publishEvent(event);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code eventMulticaster.publishFinishEvent(event)}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsLifeListener#onEventFinish
     */
    @Override
    public void onEventFinish(TimeCounterEvent event) {
        eventMulticaster.publishFinishEvent(event);
    }

    /**
     * 处理事件错误。具体调用 {@code eventMulticaster.publishErrorEvent(event)}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsLifeListener#onEventError
     */
    @Override
    public void onEventError(TimeCounterEvent event) {
        eventMulticaster.publishErrorEvent(event);
    }

    /**
     * 返回字段 {@code stats}。
     */
    protected BaseStatComposite getStats() {
        return stats;
    }
}
