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
package org.apache.dubbo.metrics.sample;

import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.sample.MetricSample;

import java.util.Map;

/**
 * 运行指标采集中的 {@code HistogramMetricSample}。
 * 承接 {@link org.apache.dubbo.metrics.model.sample.MetricSample} 的约定。
 */
public class HistogramMetricSample extends MetricSample {

    /**
     * 将 {@code name, description, tags, Type.TIMER, category} 传给父类构造器。
     *
     * @param name 名称
     * @param description 描述
     * @param tags 标签集合
     */
    public HistogramMetricSample(String name, String description, Map<String, String> tags, MetricsCategory category) {
        super(name, description, tags, Type.TIMER, category);
    }

    /**
     * 将 {@code name, description, tags, type, category, baseUnit} 传给父类构造器。
     */
    public HistogramMetricSample(
            String name,
            String description,
            Map<String, String> tags,
            Type type,
            MetricsCategory category,
            String baseUnit) {
        super(name, description, tags, type, category, baseUnit);
    }
}
