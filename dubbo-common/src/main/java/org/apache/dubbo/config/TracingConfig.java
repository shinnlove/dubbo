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
package org.apache.dubbo.config;

import org.apache.dubbo.config.nested.BaggageConfig;
import org.apache.dubbo.config.nested.ExporterConfig;
import org.apache.dubbo.config.nested.PropagationConfig;
import org.apache.dubbo.config.nested.SamplingConfig;
import org.apache.dubbo.config.support.Nested;
import org.apache.dubbo.rpc.model.ApplicationModel;

/**
 * Dubbo 配置中的 {@code TracingConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractConfig} 的约定。
 *
 * Configuration for tracing.
 */
public class TracingConfig extends AbstractConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -9089919311611546383L;

    /**
     * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
     *
     * Indicates whether the feature is enabled (default is false).
     */
    private Boolean enabled = false;

    /**
     * 由 {@link #setSampling} 更新，{@link #getSampling} 读取。
     *
     * Configuration for sampling.
     */
    @Nested
    private SamplingConfig sampling = new SamplingConfig();

    /**
     * 由 {@link #setBaggage} 更新，{@link #getBaggage} 读取。
     *
     * Configuration for baggage.
     */
    @Nested
    private BaggageConfig baggage = new BaggageConfig();

    /**
     * 由 {@link #setPropagation} 更新，{@link #getPropagation} 读取。
     *
     * Configuration for propagation.
     */
    @Nested
    private PropagationConfig propagation = new PropagationConfig();

    /**
     * 由 {@link #setTracingExporter} 更新，{@link #getTracingExporter} 读取。
     *
     * Configuration for the tracing exporter.
     */
    @Nested
    private ExporterConfig tracingExporter = new ExporterConfig();

    public TracingConfig() {}

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public TracingConfig(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 读取启用标志。
     *
     * @return 启用标志
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启用标志。
     *
     * @param enabled 启用标志
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回字段 {@code sampling}。
     */
    public SamplingConfig getSampling() {
        return sampling;
    }

    /**
     * 将 {@code sampling} 保存到字段 {@code sampling}。
     */
    public void setSampling(SamplingConfig sampling) {
        this.sampling = sampling;
    }

    /**
     * 返回字段 {@code baggage}。
     */
    public BaggageConfig getBaggage() {
        return baggage;
    }

    /**
     * 将 {@code baggage} 保存到字段 {@code baggage}。
     */
    public void setBaggage(BaggageConfig baggage) {
        this.baggage = baggage;
    }

    /**
     * 返回字段 {@code propagation}。
     */
    public PropagationConfig getPropagation() {
        return propagation;
    }

    /**
     * 将 {@code propagation} 保存到字段 {@code propagation}。
     */
    public void setPropagation(PropagationConfig propagation) {
        this.propagation = propagation;
    }

    /**
     * 返回字段 {@code tracingExporter}。
     */
    public ExporterConfig getTracingExporter() {
        return tracingExporter;
    }

    /**
     * 将 {@code tracingExporter} 保存到字段 {@code tracingExporter}。
     */
    public void setTracingExporter(ExporterConfig tracingExporter) {
        this.tracingExporter = tracingExporter;
    }
}
