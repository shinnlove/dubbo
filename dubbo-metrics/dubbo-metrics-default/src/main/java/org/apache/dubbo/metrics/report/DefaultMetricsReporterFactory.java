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
package org.apache.dubbo.metrics.report;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.model.ApplicationModel;

/**
 * 在 Dubbo SPI 配置中以 {@code default} 登记到 {@link org.apache.dubbo.metrics.report.MetricsReporterFactory}。
 * 所在模块负责运行指标采集。
 */
public class DefaultMetricsReporterFactory extends AbstractMetricsReporterFactory {
    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public DefaultMetricsReporterFactory(ApplicationModel applicationModel) {
        super(applicationModel);
        this.applicationModel = applicationModel;
    }

    /**
     * 新建并返回 {@code DefaultMetricsReporter}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.metrics.report.MetricsReporterFactory#createMetricsReporter
     */
    @Override
    public MetricsReporter createMetricsReporter(URL url) {
        return new DefaultMetricsReporter(url, applicationModel);
    }
}
