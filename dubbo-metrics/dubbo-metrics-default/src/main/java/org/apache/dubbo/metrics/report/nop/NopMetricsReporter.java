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
package org.apache.dubbo.metrics.report.nop;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.metrics.report.MetricsReporter;

/**
 * 运行指标采集中的报告器。
 * 承接 {@link org.apache.dubbo.metrics.report.MetricsReporter} 的约定。
 *
 * Metrics reporter without any operations.
 */
public class NopMetricsReporter implements MetricsReporter {

    /**
     * 使用URL 创建 {@code NopMetricsReporter}。
     *
     * @param url 本次操作使用的 URL
     */
    public NopMetricsReporter(URL url) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.metrics.report.MetricsReporter#init
     */
    @Override
    public void init() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.metrics.report.MetricsReporter#resetIfSamplesChanged
     */
    @Override
    public void resetIfSamplesChanged() {}

    /**
     * 读取响应。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.metrics.report.MetricsReporter#getResponse
     */
    @Override
    public String getResponse() {
        return null;
    }
}
