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
package org.apache.dubbo.metrics.model.sample;

import org.apache.dubbo.metrics.model.MetricsCategory;

import java.util.Map;
import java.util.Objects;

/**
 * 保存运行指标采集所需的名称、描述、标签集合。
 *
 * MetricSample.
 */
public class MetricSample {
    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** 标签集合的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> tags;

    /** 类型。由 {@link #setType} 更新，{@link #getType} 读取。 */
    private Type type;

    /** 由 {@link #setCategory} 更新，{@link #getCategory} 读取。 */
    private MetricsCategory category;

    /** 由 {@link #setBaseUnit} 更新，{@link #getBaseUnit} 读取。 */
    private String baseUnit;

    /**
     * 沿用本类的构造流程，以 {@code name, description, tags, type, category, null} 作为委托参数。
     *
     * @param name 名称
     * @param description 描述
     * @param tags 标签集合
     * @param type 类型
     */
    public MetricSample(
            String name, String description, Map<String, String> tags, Type type, MetricsCategory category) {
        this(name, description, tags, type, category, null);
    }

    /**
     * 构造时保存名称、描述、标签集合。
     */
    public MetricSample(
            String name,
            String description,
            Map<String, String> tags,
            Type type,
            MetricsCategory category,
            String baseUnit) {
        this.name = name;
        this.description = description;
        this.tags = tags;
        this.type = type;
        this.category = category;
        this.baseUnit = baseUnit;
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取描述。
     *
     * @return 描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置描述。
     *
     * @param description 描述
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 读取标签集合。
     *
     * @return 标签集合
     */
    public Map<String, String> getTags() {
        return tags;
    }

    /**
     * 设置标签集合。
     *
     * @param tags 标签集合
     */
    public void setTags(Map<String, String> tags) {
        this.tags = tags;
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public Type getType() {
        return type;
    }

    /**
     * 设置类型。
     *
     * @param type 类型
     */
    public void setType(Type type) {
        this.type = type;
    }

    /**
     * 返回字段 {@code category}。
     */
    public MetricsCategory getCategory() {
        return category;
    }

    /**
     * 将 {@code category} 保存到字段 {@code category}。
     */
    public void setCategory(MetricsCategory category) {
        this.category = category;
    }

    /**
     * 返回字段 {@code baseUnit}。
     */
    public String getBaseUnit() {
        return baseUnit;
    }

    /**
     * 将 {@code baseUnit} 保存到字段 {@code baseUnit}。
     */
    public void setBaseUnit(String baseUnit) {
        this.baseUnit = baseUnit;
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
        MetricSample that = (MetricSample) o;
        return Objects.equals(name, that.name)
                && Objects.equals(description, that.description)
                && Objects.equals(baseUnit, that.baseUnit)
                && type == that.type
                && Objects.equals(category, that.category)
                && Objects.equals(tags, that.tags);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(name, description, baseUnit, type, category, tags)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, description, baseUnit, type, category, tags);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "MetricSample{" + "name='"
                + name + '\'' + ", description='"
                + description + '\'' + ", baseUnit='"
                + baseUnit + '\'' + ", type="
                + type + ", category="
                + category + ", tags="
                + tags + '}';
    }

    /**
     * 运行指标采集使用的枚举。
     * 可选值包括 {@code COUNTER}、{@code GAUGE}、{@code LONG_TASK_TIMER}、{@code TIMER}。
     */
    public enum Type {
        COUNTER,
        GAUGE,
        LONG_TASK_TIMER,
        TIMER,
        DISTRIBUTION_SUMMARY
    }
}
