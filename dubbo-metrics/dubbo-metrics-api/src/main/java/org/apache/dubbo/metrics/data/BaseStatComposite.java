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
package org.apache.dubbo.metrics.data;

import org.apache.dubbo.metrics.collector.MetricsCollector;
import org.apache.dubbo.metrics.model.ApplicationMetric;
import org.apache.dubbo.metrics.model.MethodMetric;
import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.ServiceKeyMetric;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.model.key.MetricsKeyWrapper;
import org.apache.dubbo.metrics.model.sample.MetricSample;
import org.apache.dubbo.metrics.report.MetricsExport;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 运行指标采集中的 {@code BaseStatComposite}。
 * 承接 {@link org.apache.dubbo.metrics.report.MetricsExport} 的约定。
 * 主要处理入口为 {@code export}。
 *
 * As a data aggregator, use internal data containers calculates and classifies
 * the registry data collected by {@link MetricsCollector MetricsCollector}, and
 * provides an {@link MetricsExport MetricsExport} interface for exporting standard output formats.
 */
public abstract class BaseStatComposite implements MetricsExport {

    /** 由 {@code init} 更新，{@link #getApplicationStatComposite} 读取。 */
    private ApplicationStatComposite applicationStatComposite;

    /** 由 {@code init} 更新的状态。 */
    private ServiceStatComposite serviceStatComposite;

    /** 由 {@code init} 更新的状态。 */
    private MethodStatComposite methodStatComposite;

    /** 由 {@code init} 更新，{@link #getRtStatComposite} 读取。 */
    private RtStatComposite rtStatComposite;

    /**
     * 使用应用作用域模型 创建 {@code BaseStatComposite}。
     *
     * @param applicationModel 应用作用域模型
     */
    public BaseStatComposite(ApplicationModel applicationModel) {
        init(new ApplicationStatComposite(applicationModel));
        init(new ServiceStatComposite(applicationModel));
        init(new MethodStatComposite(applicationModel));
        init(new RtStatComposite(applicationModel));
    }

    /**
     * 将 {@code applicationStatComposite} 保存到字段 {@code applicationStatComposite}。
     */
    protected void init(ApplicationStatComposite applicationStatComposite) {
        this.applicationStatComposite = applicationStatComposite;
    }

    /**
     * 将 {@code serviceStatComposite} 保存到字段 {@code serviceStatComposite}。
     */
    protected void init(ServiceStatComposite serviceStatComposite) {
        this.serviceStatComposite = serviceStatComposite;
    }

    /**
     * 将 {@code methodStatComposite} 保存到字段 {@code methodStatComposite}。
     */
    protected void init(MethodStatComposite methodStatComposite) {
        this.methodStatComposite = methodStatComposite;
    }

    /**
     * 将 {@code rtStatComposite} 保存到字段 {@code rtStatComposite}。
     */
    protected void init(RtStatComposite rtStatComposite) {
        this.rtStatComposite = rtStatComposite;
    }

    /**
     * 相关处理委托给 {@code rtStatComposite.calcServiceKeyRt}。
     *
     * @param responseTime 响应时间
     */
    public void calcApplicationRt(String registryOpType, Long responseTime) {
        rtStatComposite.calcServiceKeyRt(
                registryOpType, responseTime, new ApplicationMetric(rtStatComposite.getApplicationModel()));
    }

    /**
     * 相关处理委托给 {@code rtStatComposite.calcServiceKeyRt}。
     *
     * @param serviceKey 服务键
     * @param responseTime 响应时间
     */
    public void calcServiceKeyRt(String serviceKey, String registryOpType, Long responseTime) {
        rtStatComposite.calcServiceKeyRt(
                registryOpType, responseTime, new ServiceKeyMetric(rtStatComposite.getApplicationModel(), serviceKey));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code rtStatComposite.calcServiceKeyRt(invocation, registryOpType, responseTime)}。
     *
     * @param invocation 本次调用描述
     * @param responseTime 响应时间
     */
    public void calcServiceKeyRt(Invocation invocation, String registryOpType, Long responseTime) {
        rtStatComposite.calcServiceKeyRt(invocation, registryOpType, responseTime);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code rtStatComposite.calcMethodKeyRt(invocation, registryOpType, responseTime)}。
     *
     * @param invocation 本次调用描述
     * @param responseTime 响应时间
     */
    public void calcMethodKeyRt(Invocation invocation, String registryOpType, Long responseTime) {
        rtStatComposite.calcMethodKeyRt(invocation, registryOpType, responseTime);
    }

    /**
     * 设置服务键。
     * 具体调用 {@code serviceStatComposite.setServiceKey(metricsKey, serviceKey, num)}。
     *
     * @param metricsKey 指标键
     * @param serviceKey 服务键
     * @param num 数量
     */
    public void setServiceKey(MetricsKeyWrapper metricsKey, String serviceKey, int num) {
        serviceStatComposite.setServiceKey(metricsKey, serviceKey, num);
    }

    /**
     * 设置服务键。
     * 具体调用 {@code serviceStatComposite.setExtraServiceKey(metricsKey, serviceKey, num, extra)}。
     *
     * @param metricsKey 指标键
     * @param serviceKey 服务键
     * @param num 数量
     */
    public void setServiceKey(MetricsKeyWrapper metricsKey, String serviceKey, int num, Map<String, String> extra) {
        serviceStatComposite.setExtraServiceKey(metricsKey, serviceKey, num, extra);
    }

    /**
     * 递增应用。
     * 具体调用 {@code applicationStatComposite.incrementSize(metricsKey, size)}。
     *
     * @param metricsKey 指标键
     * @param size 大小
     */
    public void incrementApp(MetricsKey metricsKey, int size) {
        applicationStatComposite.incrementSize(metricsKey, size);
    }

    /**
     * 递增服务键。
     * 具体调用 {@code serviceStatComposite.incrementServiceKey(metricsKeyWrapper, attServiceKey, size)}。
     *
     * @param metricsKeyWrapper 指标键包装器
     * @param size 大小
     */
    public void incrementServiceKey(MetricsKeyWrapper metricsKeyWrapper, String attServiceKey, int size) {
        serviceStatComposite.incrementServiceKey(metricsKeyWrapper, attServiceKey, size);
    }

    /**
     * 递增服务键。
     * 具体调用 {@code serviceStatComposite.incrementExtraServiceKey(metricsKeyWrapper, attServiceKey, extra, size)}。
     *
     * @param metricsKeyWrapper 指标键包装器
     * @param size 大小
     */
    public void incrementServiceKey(
            MetricsKeyWrapper metricsKeyWrapper, String attServiceKey, Map<String, String> extra, int size) {
        serviceStatComposite.incrementExtraServiceKey(metricsKeyWrapper, attServiceKey, extra, size);
    }

    /**
     * 递增方法键。
     * 具体调用 {@code methodStatComposite.incrementMethodKey(metricsKeyWrapper, methodMetric, size)}。
     *
     * @param metricsKeyWrapper 指标键包装器
     * @param methodMetric 方法指标
     * @param size 大小
     */
    public void incrementMethodKey(MetricsKeyWrapper metricsKeyWrapper, MethodMetric methodMetric, int size) {
        methodStatComposite.incrementMethodKey(metricsKeyWrapper, methodMetric, size);
    }

    /**
     * 初始化方法键。
     * 具体调用 {@code methodStatComposite.initMethodKey(metricsKeyWrapper, invocation)}。
     *
     * @param metricsKeyWrapper 指标键包装器
     * @param invocation 本次调用描述
     */
    public void initMethodKey(MetricsKeyWrapper metricsKeyWrapper, Invocation invocation) {
        methodStatComposite.initMethodKey(metricsKeyWrapper, invocation);
    }

    /**
     * 相关处理委托给 {@code list.addAll}。
     *
     * @see org.apache.dubbo.metrics.report.MetricsExport#export
     */
    @Override
    public List<MetricSample> export(MetricsCategory category) {
        List<MetricSample> list = new ArrayList<>();
        list.addAll(applicationStatComposite.export(category));
        list.addAll(rtStatComposite.export(category));
        list.addAll(serviceStatComposite.export(category));
        list.addAll(methodStatComposite.export(category));
        return list;
    }

    /**
     * 返回字段 {@code applicationStatComposite}。
     */
    public ApplicationStatComposite getApplicationStatComposite() {
        return applicationStatComposite;
    }

    /**
     * 返回字段 {@code rtStatComposite}。
     */
    public RtStatComposite getRtStatComposite() {
        return rtStatComposite;
    }

    /**
     * 设置应用键。具体调用 {@code applicationStatComposite.setAppKey(metricsKey, num)}。
     *
     * @param metricsKey 指标键
     * @param num 数量
     */
    public void setAppKey(MetricsKey metricsKey, Long num) {
        applicationStatComposite.setAppKey(metricsKey, num);
    }

    /**
     * 相关处理委托给 {@code applicationStatComposite.calSamplesChanged}。
     *
     * @see org.apache.dubbo.metrics.report.MetricsExport#calSamplesChanged
     */
    @Override
    public boolean calSamplesChanged() {
        // Should ensure that all the composite's samplesChanged have been compareAndSet, and cannot flip the `or` logic
        boolean changed = applicationStatComposite.calSamplesChanged();
        changed = rtStatComposite.calSamplesChanged() || changed;
        changed = serviceStatComposite.calSamplesChanged() || changed;
        changed = methodStatComposite.calSamplesChanged() || changed;
        return changed;
    }
}
