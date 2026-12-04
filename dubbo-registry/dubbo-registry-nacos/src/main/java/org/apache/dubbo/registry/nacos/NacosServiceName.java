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
package org.apache.dubbo.registry.nacos;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.StringUtils;

import java.util.Arrays;
import java.util.Objects;

import static org.apache.dubbo.common.constants.CommonConstants.INTERFACE_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.DEFAULT_CATEGORY;
import static org.apache.dubbo.common.utils.StringUtils.isBlank;

/**
 * 保存Nacos 注册与订阅所需的{@code category}、服务接口、版本。
 *
 * The service name of Nacos
 *
 * @since 2.7.3
 */
public class NacosServiceName {

    public static final String NAME_SEPARATOR = ":";

    public static final String VALUE_SEPARATOR = ",";

    public static final String WILDCARD = "*";

    public static final String DEFAULT_PARAM_VALUE = "";

    private static final int CATEGORY_INDEX = 0;

    private static final int SERVICE_INTERFACE_INDEX = 1;

    private static final int SERVICE_VERSION_INDEX = 2;

    private static final int SERVICE_GROUP_INDEX = 3;

    /** 由 {@link #setCategory} 更新，{@link #getCategory} 读取。 */
    private String category;

    /** 服务接口。由 {@link #setServiceInterface} 更新，{@link #getServiceInterface} 读取。 */
    private String serviceInterface;

    /** 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。 */
    private String version;

    /** 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。 */
    private String group;

    /** 值。保存 {@link #getValue} 返回的值。 */
    private String value;

    public NacosServiceName() {}

    /**
     * 使用URL 创建 {@code NacosServiceName}。
     *
     * @param url 本次操作使用的 URL
     */
    public NacosServiceName(URL url) {
        serviceInterface = url.getParameter(INTERFACE_KEY);
        category = isConcrete(serviceInterface) ? DEFAULT_CATEGORY : url.getCategory();
        version = url.getVersion(DEFAULT_PARAM_VALUE);
        group = url.getGroup(DEFAULT_PARAM_VALUE);
        value = toValue();
    }

    /**
     * 构造时保存值。
     *
     * @param value 值
     */
    public NacosServiceName(String value) {
        this.value = value;
        String[] segments = value.split(NAME_SEPARATOR, -1);
        this.category = segments[CATEGORY_INDEX];
        this.serviceInterface = segments[SERVICE_INTERFACE_INDEX];
        this.version = segments[SERVICE_VERSION_INDEX];
        this.group = segments[SERVICE_GROUP_INDEX];
    }

    /**
     * 新建并返回 {@code NacosServiceName}。
     *
     * Build an instance of {@link NacosServiceName}
     *
     * @param url
     * @return
     */
    public static NacosServiceName valueOf(URL url) {
        return new NacosServiceName(url);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code isConcrete(serviceInterface) && isConcrete(version) && isConcrete(group)}。
     *
     * Is the concrete service name or not
     *
     * @return if concrete , return <code>true</code>, or <code>false</code>
     */
    public boolean isConcrete() {
        return isConcrete(serviceInterface) && isConcrete(version) && isConcrete(group);
    }

    /**
     * {@code !concreteServiceName.isConcrete()} 成立时返回 {@code false}。
     * 内部调用 {@link #matchRange}。
     *
     * @return 条件是否成立
     */
    public boolean isCompatible(NacosServiceName concreteServiceName) {

        if (!concreteServiceName.isConcrete()) { // The argument must be the concrete NacosServiceName
            return false;
        }

        // Not match comparison
        if (!StringUtils.isEquals(this.category, concreteServiceName.category)
                && !matchRange(this.category, concreteServiceName.category)) {
            return false;
        }

        if (!StringUtils.isEquals(this.serviceInterface, concreteServiceName.serviceInterface)) {
            return false;
        }

        // wildcard condition
        if (isWildcard(this.version)) {
            return true;
        }

        if (isWildcard(this.group)) {
            return true;
        }

        // range condition
        if (!StringUtils.isEquals(this.version, concreteServiceName.version)
                && !matchRange(this.version, concreteServiceName.version)) {
            return false;
        }

        if (!StringUtils.isEquals(this.group, concreteServiceName.group)
                && !matchRange(this.group, concreteServiceName.group)) {
            return false;
        }

        return true;
    }

    /**
     * {@code isBlank(range)} 成立时返回 {@code true}。内部调用 {@link #isRange}。
     *
     * @param value 值
     * @return 条件是否成立
     */
    private boolean matchRange(String range, String value) {
        if (isBlank(range)) {
            return true;
        }
        if (!isRange(range)) {
            return false;
        }
        String[] values = range.split(VALUE_SEPARATOR);
        return Arrays.asList(values).contains(value);
    }

    /**
     * 检查当前状态。判定条件为 {@code !isWildcard(value) && !isRange(value)}。
     *
     * @param value 值
     * @return 条件是否成立
     */
    private boolean isConcrete(String value) {
        return !isWildcard(value) && !isRange(value);
    }

    /**
     * 检查当前状态。判定条件为 {@code WILDCARD.equals(value)}。
     *
     * @param value 值
     * @return 条件是否成立
     */
    private boolean isWildcard(String value) {
        return WILDCARD.equals(value);
    }

    /**
     * 相关处理委托给 {@code value.indexOf}。
     *
     * @param value 值
     * @return 条件是否成立
     */
    private boolean isRange(String value) {
        return value != null && value.indexOf(VALUE_SEPARATOR) > -1 && value.split(VALUE_SEPARATOR).length > 1;
    }

    /**
     * 返回字段 {@code category}。
     */
    public String getCategory() {
        return category;
    }

    /**
     * 将 {@code category} 保存到字段 {@code category}。
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * 读取服务接口。
     *
     * @return 服务接口
     */
    public String getServiceInterface() {
        return serviceInterface;
    }

    /**
     * 设置服务接口。
     *
     * @param serviceInterface 服务接口
     */
    public void setServiceInterface(String serviceInterface) {
        this.serviceInterface = serviceInterface;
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
     * 读取值。其中转换为值的步骤交给 {@link #toValue}。
     *
     * @return 值
     */
    public String getValue() {
        if (value == null) {
            value = toValue();
        }
        return value;
    }

    /**
     * 转换为值。
     */
    private String toValue() {
        return new StringBuilder(category)
                .append(NAME_SEPARATOR)
                .append(serviceInterface)
                .append(NAME_SEPARATOR)
                .append(version)
                .append(NAME_SEPARATOR)
                .append(group)
                .toString();
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NacosServiceName)) {
            return false;
        }
        NacosServiceName that = (NacosServiceName) o;
        return Objects.equals(getValue(), that.getValue());
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(getValue())}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(getValue());
    }

    /**
     * 转换为字符串。结果取自 {@code getValue()}。
     */
    @Override
    public String toString() {
        return getValue();
    }
}
