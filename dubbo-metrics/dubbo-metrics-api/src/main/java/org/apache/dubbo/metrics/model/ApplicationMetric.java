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
package org.apache.dubbo.metrics.model;

import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Map;
import java.util.Objects;

/**
 * 运行指标采集中的 {@code ApplicationMetric}。
 * 承接 {@link org.apache.dubbo.metrics.model.Metric} 的约定。
 */
public class ApplicationMetric implements Metric {
    /** 应用作用域模型。保存 {@link #getApplicationModel} 返回的值。 */
    private final ApplicationModel applicationModel;

    /** {@code extraInfo}的索引，映射类型为 {@code Map<String, String>}。 */
    protected Map<String, String> extraInfo;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public ApplicationMetric(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 读取应用作用域模型。
     *
     * @return 应用作用域模型
     */
    public ApplicationModel getApplicationModel() {
        return applicationModel;
    }

    /**
     * 读取应用名称。结果取自 {@code getApplicationModel().getApplicationName()}。
     *
     * @return 应用名称
     */
    public String getApplicationName() {
        return getApplicationModel().getApplicationName();
    }

    /**
     * 读取标签集合。内部调用 {@link #hostTags}。
     *
     * @see org.apache.dubbo.metrics.model.Metric#getTags
     */
    @Override
    public Map<String, String> getTags() {
        return hostTags(gitTags(MetricsSupport.applicationTags(applicationModel, getExtraInfo())));
    }

    /**
     * 结果取自 {@code MetricsSupport.gitTags(tags)}。
     *
     * @param tags 标签集合
     */
    public Map<String, String> gitTags(Map<String, String> tags) {
        return MetricsSupport.gitTags(tags);
    }

    /**
     * 结果取自 {@code MetricsSupport.hostTags(tags)}。
     *
     * @param tags 标签集合
     */
    public Map<String, String> hostTags(Map<String, String> tags) {
        return MetricsSupport.hostTags(tags);
    }

    /**
     * 返回字段 {@code extraInfo}。
     */
    public Map<String, String> getExtraInfo() {
        return extraInfo;
    }

    /**
     * 将 {@code extraInfo} 保存到字段 {@code extraInfo}。
     */
    public void setExtraInfo(Map<String, String> extraInfo) {
        this.extraInfo = extraInfo;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ApplicationMetric that = (ApplicationMetric) o;
        return getApplicationName().equals(that.applicationModel.getApplicationName())
                && Objects.equals(extraInfo, that.extraInfo);
    }

    /** 保存 {@link #hashCode} 返回的值。 */
    private volatile int hashCode;

    /**
     * 返回对象的散列值，供哈希集合定位条目。其中读取应用名称的步骤交给 {@link #getApplicationName}。
     */
    @Override
    public int hashCode() {
        if (hashCode == 0) {
            hashCode = Objects.hash(getApplicationName(), extraInfo);
        }
        return hashCode;
    }
}
