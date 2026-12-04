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

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.MetricsConfig;
import org.apache.dubbo.config.context.ConfigManager;
import org.apache.dubbo.metrics.model.key.MetricsLevel;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.support.RpcUtils;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static org.apache.dubbo.common.constants.MetricsConstants.TAG_GROUP_KEY;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_VERSION_KEY;

/**
 * 运行指标采集中的 {@code MethodMetric}。
 * 承接 {@link org.apache.dubbo.metrics.model.ServiceKeyMetric} 的约定。
 *
 * Metric class for method.
 */
public class MethodMetric extends ServiceKeyMetric {
    /** 由 {@link #setSide} 更新，{@link #getSide} 读取。 */
    private String side;

    /** 方法名。保存 {@link #getMethodName} 返回的值。 */
    private final String methodName;

    /** 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。 */
    private String group;

    /** 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。 */
    private String version;

    /**
     * 使用应用作用域模型、本次调用描述、服务级别 创建 {@code MethodMetric}。
     *
     * @param applicationModel 应用作用域模型
     * @param invocation 本次调用描述
     * @param serviceLevel 服务级别
     */
    public MethodMetric(ApplicationModel applicationModel, Invocation invocation, boolean serviceLevel) {
        super(applicationModel, MetricsSupport.getInterfaceName(invocation));
        this.side = MetricsSupport.getSide(invocation);
        this.group = MetricsSupport.getGroup(invocation);
        this.version = MetricsSupport.getVersion(invocation);
        this.methodName = serviceLevel ? null : RpcUtils.getMethodName(invocation);
    }

    /**
     * 判断服务级别条件是否成立。应用作用域模型为空时返回 {@code false}。
     *
     * @param applicationModel 应用作用域模型
     * @return 条件是否成立
     */
    public static boolean isServiceLevel(ApplicationModel applicationModel) {
        if (applicationModel == null) {
            return false;
        }
        ConfigManager applicationConfigManager = applicationModel.getApplicationConfigManager();
        if (applicationConfigManager == null) {
            return false;
        }
        Optional<MetricsConfig> metrics = applicationConfigManager.getMetrics();
        if (!metrics.isPresent()) {
            return false;
        }
        String rpcLevel = metrics.map(MetricsConfig::getRpcLevel).orElse(MetricsLevel.METHOD.name());
        rpcLevel = StringUtils.isBlank(rpcLevel) ? MetricsLevel.METHOD.name() : rpcLevel;
        return MetricsLevel.SERVICE.name().equalsIgnoreCase(rpcLevel);
    }

    /**
     * 读取分组。
     *
     * @return 分组
     */
    public String getGroup() {
        return group;
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public void setGroup(String group) {
        this.group = group;
    }

    /**
     * 读取版本。
     *
     * @return 版本
     */
    public String getVersion() {
        return version;
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * 读取标签集合。通过 {@code tags} 记录键值映射。
     *
     * @return 标签集合
     */
    public Map<String, String> getTags() {
        Map<String, String> tags = MetricsSupport.methodTags(getApplicationModel(), getServiceKey(), methodName);
        tags.put(TAG_GROUP_KEY, group);
        tags.put(TAG_VERSION_KEY, version);
        return tags;
    }

    /**
     * 读取方法名。
     *
     * @return 方法名
     */
    public String getMethodName() {
        return methodName;
    }

    /**
     * 返回字段 {@code side}。
     */
    public String getSide() {
        return side;
    }

    /**
     * 将 {@code side} 保存到字段 {@code side}。
     */
    public void setSide(String side) {
        this.side = side;
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.metrics.model.ServiceKeyMetric#toString
     */
    @Override
    public String toString() {
        return "MethodMetric{" + "applicationName='"
                + getApplicationName() + '\'' + ", side='"
                + side + '\'' + ", interfaceName='"
                + getServiceKey() + '\'' + ", methodName='"
                + methodName + '\'' + ", group='"
                + group + '\'' + ", version='"
                + version + '\'' + '}';
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @see org.apache.dubbo.metrics.model.ServiceKeyMetric#equals
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MethodMetric that = (MethodMetric) o;
        return Objects.equals(getApplicationModel(), that.getApplicationModel())
                && Objects.equals(side, that.side)
                && Objects.equals(getServiceKey(), that.getServiceKey())
                && Objects.equals(methodName, that.methodName)
                && Objects.equals(group, that.group)
                && Objects.equals(version, that.version);
    }

    /** 保存 {@link #hashCode} 返回的值。 */
    private volatile int hashCode = 0;

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     *
     * @see org.apache.dubbo.metrics.model.ServiceKeyMetric#hashCode
     */
    @Override
    public int hashCode() {
        if (hashCode == 0) {
            hashCode = Objects.hash(getApplicationModel(), side, getServiceKey(), methodName, group, version);
        }
        return hashCode;
    }
}
