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
package org.apache.dubbo.metrics.model.key;

/**
 * 保存运行指标采集所需的类型、指标级别。
 *
 * The value corresponding to the placeholder in {@link MetricsKey}
 */
public class MetricsPlaceValue {

    /** 类型。保存 {@link #getType} 返回的值。 */
    private final String type;

    /** 指标级别。保存 {@link #getMetricsLevel} 返回的值。 */
    private final MetricsLevel metricsLevel;

    /**
     * 构造时保存类型、指标级别。
     *
     * @param type 类型
     * @param metricsLevel 指标级别
     */
    private MetricsPlaceValue(String type, MetricsLevel metricsLevel) {
        this.type = type;
        this.metricsLevel = metricsLevel;
    }

    /**
     * 新建并返回 {@code MetricsPlaceValue}。
     *
     * @param type 类型
     * @param metricsLevel 指标级别
     */
    public static MetricsPlaceValue of(String type, MetricsLevel metricsLevel) {
        return new MetricsPlaceValue(type, metricsLevel);
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public String getType() {
        return type;
    }

    /**
     * 读取指标级别。
     *
     * @return 指标级别
     */
    public MetricsLevel getMetricsLevel() {
        return metricsLevel;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        MetricsPlaceValue that = (MetricsPlaceValue) o;

        if (!type.equals(that.type)) return false;
        return metricsLevel == that.metricsLevel;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        int result = type.hashCode();
        result = 31 * result + metricsLevel.hashCode();
        return result;
    }
}
