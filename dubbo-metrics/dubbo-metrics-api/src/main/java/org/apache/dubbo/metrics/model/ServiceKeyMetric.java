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
 * 运行指标采集中的 {@code ServiceKeyMetric}。
 * 承接 {@link org.apache.dubbo.metrics.model.ApplicationMetric} 的约定。
 *
 * Metric class for service.
 */
public class ServiceKeyMetric extends ApplicationMetric {
    /** 服务键。保存 {@link #getServiceKey} 返回的值。 */
    private final String serviceKey;

    /**
     * 构造时保存服务键。
     *
     * @param applicationModel 应用作用域模型
     * @param serviceKey 服务键
     */
    public ServiceKeyMetric(ApplicationModel applicationModel, String serviceKey) {
        super(applicationModel);
        this.serviceKey = serviceKey;
    }

    /**
     * 读取标签集合。
     * 结果取自 {@code MetricsSupport.serviceTags(getApplicationModel(), serviceKey, getExtraInfo())}。
     *
     * @see org.apache.dubbo.metrics.model.ApplicationMetric#getTags
     */
    @Override
    public Map<String, String> getTags() {
        return MetricsSupport.serviceTags(getApplicationModel(), serviceKey, getExtraInfo());
    }

    /**
     * 读取服务键。
     *
     * @return 服务键
     */
    public String getServiceKey() {
        return serviceKey;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @see org.apache.dubbo.metrics.model.ApplicationMetric#equals
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServiceKeyMetric)) {
            return false;
        }
        ServiceKeyMetric that = (ServiceKeyMetric) o;
        return serviceKey.equals(that.serviceKey) && Objects.equals(extraInfo, that.extraInfo);
    }

    /** 保存 {@link #hashCode} 返回的值。 */
    private volatile int hashCode = 0;

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     *
     * @see org.apache.dubbo.metrics.model.ApplicationMetric#hashCode
     */
    @Override
    public int hashCode() {
        if (hashCode == 0) {
            hashCode = Objects.hash(getApplicationName(), serviceKey, extraInfo);
        }
        return hashCode;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ServiceKeyMetric{" + "applicationName='"
                + getApplicationName() + '\'' + ", serviceKey='"
                + serviceKey + '\'' + '}';
    }
}
