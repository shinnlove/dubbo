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
package org.apache.dubbo.metrics.metrics.model.sample;

import org.apache.dubbo.metrics.model.MetricsCategory;
import org.apache.dubbo.metrics.model.sample.GaugeMetricSample;
import org.apache.dubbo.metrics.model.sample.MetricSample;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.ToDoubleFunction;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.metrics.model.sample.GaugeMetricSample} 的测试。
 * 可从 {@code test} 查看测试输入和断言。
 */
class GaugeMetricSampleTest {

    /** 由 {@link #setup} 更新的状态。 */
    private static String name;

    /** 由 {@link #setup} 更新的状态。 */
    private static String description;

    /** 由 {@link #setup} 更新的状态。 */
    private static Map<String, String> tags;

    /** 由 {@link #setup} 更新的状态。 */
    private static MetricsCategory category;

    /** 由 {@link #setup} 更新的状态。 */
    private static String baseUnit;

    /** 由 {@link #setup} 更新的状态。 */
    private static AtomicLong value;

    /** 由 {@link #setup} 更新的状态。 */
    private static ToDoubleFunction<AtomicLong> apply;

    @BeforeAll
    public static void setup() {
        name = "test";
        description = "test";
        tags = new HashMap<>();
        category = MetricsCategory.REQUESTS;
        baseUnit = "byte";
        value = new AtomicLong(1);
        apply = AtomicLong::longValue;
    }

    /**
     * 核对 {@code sample.applyAsLong()} 的结果，预期为 {@code 2}。
     */
    @Test
    void test() {
        GaugeMetricSample<?> sample =
                new GaugeMetricSample<>(name, description, tags, category, baseUnit, value, apply);
        Assertions.assertEquals(sample.getName(), name);
        Assertions.assertEquals(sample.getDescription(), description);
        Assertions.assertEquals(sample.getTags(), tags);
        Assertions.assertEquals(sample.getType(), MetricSample.Type.GAUGE);
        Assertions.assertEquals(sample.getCategory(), category);
        Assertions.assertEquals(sample.getBaseUnit(), baseUnit);
        Assertions.assertEquals(1, sample.applyAsLong());
        value.set(2);
        Assertions.assertEquals(2, sample.applyAsLong());
    }
}
