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

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static org.apache.dubbo.common.constants.MetricsConstants.TAG_APPLICATION_NAME;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_CHANGE_TYPE;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_CONFIG_CENTER;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_GROUP_KEY;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_HOSTNAME;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_IP;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_KEY_KEY;
import static org.apache.dubbo.common.utils.NetUtils.getLocalHost;
import static org.apache.dubbo.common.utils.NetUtils.getLocalHostName;

/**
 * 运行指标采集中的 {@code ConfigCenterMetric}。
 * 承接 {@link org.apache.dubbo.metrics.model.Metric} 的约定。
 */
public class ConfigCenterMetric implements Metric {

    /** 应用名称。 */
    private String applicationName;

    /** 键。 */
    private String key;

    /** 分组。 */
    private String group;

    /** 配置中心。 */
    private String configCenter;

    /** 变更类型。 */
    private String changeType;

    public ConfigCenterMetric() {}

    /**
     * 构造时保存应用名称、键、分组。
     *
     * @param applicationName 应用名称
     * @param key 键
     * @param group 分组
     * @param configCenter 配置中心
     * @param changeType 变更类型
     */
    public ConfigCenterMetric(
            String applicationName, String key, String group, String configCenter, String changeType) {
        this.applicationName = applicationName;
        this.key = key;
        this.group = group;
        this.configCenter = configCenter;
        this.changeType = changeType;
    }

    /**
     * 读取标签集合。通过 {@code tags} 记录键值映射。
     *
     * @see org.apache.dubbo.metrics.model.Metric#getTags
     */
    @Override
    public Map<String, String> getTags() {
        Map<String, String> tags = new HashMap<>();
        tags.put(TAG_IP, getLocalHost());
        tags.put(TAG_HOSTNAME, getLocalHostName());
        tags.put(TAG_APPLICATION_NAME, applicationName);

        tags.put(TAG_KEY_KEY, key);
        tags.put(TAG_GROUP_KEY, group);
        tags.put(TAG_CONFIG_CENTER, configCenter);
        tags.put(TAG_CHANGE_TYPE, changeType.toLowerCase());

        return tags;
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

        ConfigCenterMetric that = (ConfigCenterMetric) o;

        if (!Objects.equals(applicationName, that.applicationName)) return false;
        if (!Objects.equals(key, that.key)) return false;
        if (!Objects.equals(group, that.group)) return false;
        if (!Objects.equals(configCenter, that.configCenter)) return false;
        return Objects.equals(changeType, that.changeType);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(applicationName, key, group, configCenter, changeType)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(applicationName, key, group, configCenter, changeType);
    }
}
