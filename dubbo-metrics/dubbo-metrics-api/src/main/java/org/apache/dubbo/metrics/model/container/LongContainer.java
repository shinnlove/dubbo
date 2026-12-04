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
package org.apache.dubbo.metrics.model.container;

import org.apache.dubbo.metrics.model.Metric;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.model.key.MetricsKeyWrapper;
import org.apache.dubbo.metrics.model.sample.GaugeMetricSample;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 运行指标采集中的 {@code LongContainer}。承接 {@code ConcurrentHashMap} 的约定。
 *
 * Long type data container
 * @param <N>
 */
public class LongContainer<N extends Number> extends ConcurrentHashMap<Metric, N> {

    /**
     * 指标键包装器。保存 {@link #getMetricsKeyWrapper} 返回的值。
     *
     * Provide the metric type name
     */
    private final transient MetricsKeyWrapper metricsKeyWrapper;

    /**
     * 保存 {@link #getInitFunc} 返回的值。
     *
     * The initial value corresponding to the key is generally 0 of different data types
     */
    private final transient Function<Metric, N> initFunc;

    /**
     * 保存 {@link #getConsumerFunc} 返回的值。
     *
     * Statistical data calculation function, which can be self-increment, self-decrement, or more complex avg function
     */
    private final transient BiConsumer<Long, N> consumerFunc;

    /**
     * 由 {@link #setValueSupplier} 更新，{@link #getValueSupplier} 读取。
     *
     * Data output function required by  {@link GaugeMetricSample GaugeMetricSample}
     */
    private transient Function<Metric, Long> valueSupplier;

    /**
     * 构造时保存指标键包装器、{@code consumerFunc}。
     *
     * @param metricsKeyWrapper 指标键包装器
     */
    public LongContainer(MetricsKeyWrapper metricsKeyWrapper, Supplier<N> initFunc, BiConsumer<Long, N> consumerFunc) {
        super(128, 0.5f);
        this.metricsKeyWrapper = metricsKeyWrapper;
        this.initFunc = s -> initFunc.get();
        this.consumerFunc = consumerFunc;
        this.valueSupplier = k -> this.get(k).longValue();
    }

    /**
     * 检查当前状态。判定条件为 {@code type.equals(getMetricsKeyWrapper().getType())}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    public boolean specifyType(String type) {
        return type.equals(getMetricsKeyWrapper().getType());
    }

    /**
     * 读取指标键包装器。
     *
     * @return 指标键包装器
     */
    public MetricsKeyWrapper getMetricsKeyWrapper() {
        return metricsKeyWrapper;
    }

    /**
     * 判断键包装器条件是否成立。
     * 判定条件为 {@code metricsKeyWrapper.isKey(metricsKey, registryOpType)}。
     *
     * @param metricsKey 指标键
     * @return 条件是否成立
     */
    public boolean isKeyWrapper(MetricsKey metricsKey, String registryOpType) {
        return metricsKeyWrapper.isKey(metricsKey, registryOpType);
    }

    /**
     * 返回字段 {@code initFunc}。
     */
    public Function<Metric, N> getInitFunc() {
        return initFunc;
    }

    /**
     * 返回字段 {@code consumerFunc}。
     */
    public BiConsumer<Long, N> getConsumerFunc() {
        return consumerFunc;
    }

    /**
     * 返回字段 {@code valueSupplier}。
     */
    public Function<Metric, Long> getValueSupplier() {
        return valueSupplier;
    }

    /**
     * 将 {@code valueSupplier} 保存到字段 {@code valueSupplier}。
     */
    public void setValueSupplier(Function<Metric, Long> valueSupplier) {
        this.valueSupplier = valueSupplier;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "LongContainer{" + "metricsKeyWrapper=" + metricsKeyWrapper + '}';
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
        if (!super.equals(o)) return false;

        LongContainer<?> that = (LongContainer<?>) o;

        return metricsKeyWrapper.equals(that.metricsKeyWrapper);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + metricsKeyWrapper.hashCode();
        return result;
    }
}
