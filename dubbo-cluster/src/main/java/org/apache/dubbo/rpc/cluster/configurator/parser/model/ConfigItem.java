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
package org.apache.dubbo.rpc.cluster.configurator.parser.model;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.PojoUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_RECEIVE_RULE;

/**
 * 保存消费端集群调用所需的类型、启用标志、地址集合。相关操作从 {@code parseFromMap} 进入。
 */
public class ConfigItem {
    /** 记录 ConfigItem 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(ConfigItem.class);

    /** 字符串常量，取值为 {@code "general"}。 */
    public static final String GENERAL_TYPE = "general";

    /** 字符串常量，取值为 {@code "weight"}。 */
    public static final String WEIGHT_TYPE = "weight";

    /** 字符串常量，取值为 {@code "balancing"}。 */
    public static final String BALANCING_TYPE = "balancing";

    /** 字符串常量，取值为 {@code "disabled"}。 */
    public static final String DISABLED_TYPE = "disabled";

    /** 字符串常量，取值为 {@code "type"}。 */
    public static final String CONFIG_ITEM_TYPE = "type";

    /** 参数键，取值为 {@code "enabled"}。 */
    public static final String ENABLED_KEY = "enabled";

    /** 参数键，取值为 {@code "addresses"}。 */
    public static final String ADDRESSES_KEY = "addresses";

    /** 参数键，取值为 {@code "providerAddresses"}。 */
    public static final String PROVIDER_ADDRESSES_KEY = "providerAddresses";

    /** 参数键，取值为 {@code "services"}。 */
    public static final String SERVICES_KEY = "services";

    /** 参数键，取值为 {@code "applications"}。 */
    public static final String APPLICATIONS_KEY = "applications";

    /** 参数键，取值为 {@code "parameters"}。 */
    public static final String PARAMETERS_KEY = "parameters";

    /** 参数键，取值为 {@code "match"}。 */
    public static final String MATCH_KEY = "match";

    /** 参数键，取值为 {@code "side"}。 */
    public static final String SIDE_KEY = "side";

    /** 类型。由 {@link #setType} 更新，{@link #getType} 读取。 */
    private String type;

    /** 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。 */
    private Boolean enabled;

    /** 地址集合。由 {@link #setAddresses} 更新，{@link #getAddresses} 读取。 */
    private List<String> addresses;

    /** 提供者地址集合。由 {@link #setProviderAddresses} 更新，{@link #getProviderAddresses} 读取。 */
    private List<String> providerAddresses;

    /** 服务集合。由 {@link #setServices} 更新，{@link #getServices} 读取。 */
    private List<String> services;

    /** 由 {@link #setApplications} 更新，{@link #getApplications} 读取。 */
    private List<String> applications;

    /** 参数集合的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> parameters;

    /** 匹配。由 {@link #setMatch} 更新，{@link #getMatch} 读取。 */
    private ConditionMatch match;

    /** 由 {@link #setSide} 更新，{@link #getSide} 读取。 */
    private String side;

    /**
     * 相关处理委托给 {@code configItem.setType}。
     *
     * @param map 映射表
     */
    @SuppressWarnings("unchecked")
    public static ConfigItem parseFromMap(Map<String, Object> map) {
        ConfigItem configItem = new ConfigItem();
        configItem.setType((String) map.get(CONFIG_ITEM_TYPE));

        Object enabled = map.get(ENABLED_KEY);
        if (enabled != null) {
            configItem.setEnabled(Boolean.parseBoolean(enabled.toString()));
        }

        Object addresses = map.get(ADDRESSES_KEY);
        if (addresses != null && List.class.isAssignableFrom(addresses.getClass())) {
            configItem.setAddresses(
                    ((List<Object>) addresses).stream().map(String::valueOf).collect(Collectors.toList()));
        }

        Object providerAddresses = map.get(PROVIDER_ADDRESSES_KEY);
        if (providerAddresses != null && List.class.isAssignableFrom(providerAddresses.getClass())) {
            configItem.setProviderAddresses(((List<Object>) providerAddresses)
                    .stream().map(String::valueOf).collect(Collectors.toList()));
        }

        Object services = map.get(SERVICES_KEY);
        if (services != null && List.class.isAssignableFrom(services.getClass())) {
            configItem.setServices(
                    ((List<Object>) services).stream().map(String::valueOf).collect(Collectors.toList()));
        }

        Object applications = map.get(APPLICATIONS_KEY);
        if (applications != null && List.class.isAssignableFrom(applications.getClass())) {
            configItem.setApplications(
                    ((List<Object>) applications).stream().map(String::valueOf).collect(Collectors.toList()));
        }

        Object parameters = map.get(PARAMETERS_KEY);
        if (parameters != null && Map.class.isAssignableFrom(parameters.getClass())) {
            configItem.setParameters(((Map<String, Object>) parameters)
                    .entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue()
                            .toString())));
        }

        try {
            Object match = map.get(MATCH_KEY);
            if (match != null && Map.class.isAssignableFrom(match.getClass())) {
                configItem.setMatch(PojoUtils.mapToPojo((Map<String, Object>) match, ConditionMatch.class));
            }
        } catch (Throwable t) {
            logger.error(
                    CLUSTER_FAILED_RECEIVE_RULE,
                    " Failed to parse dynamic configuration rule",
                    String.valueOf(map.get(MATCH_KEY)),
                    "Error occurred when parsing rule component.",
                    t);
        }

        configItem.setSide((String) map.get(SIDE_KEY));
        return configItem;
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
     * 设置类型。
     *
     * @param type 类型
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 读取启用标志。
     *
     * @return 启用标志
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启用标志。
     *
     * @param enabled 启用标志
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 读取地址集合。
     *
     * @return 地址集合
     */
    public List<String> getAddresses() {
        return addresses;
    }

    /**
     * 设置地址集合。
     *
     * @param addresses 地址集合
     */
    public void setAddresses(List<String> addresses) {
        this.addresses = addresses;
    }

    /**
     * 读取服务集合。
     *
     * @return 服务集合
     */
    public List<String> getServices() {
        return services;
    }

    /**
     * 设置服务集合。
     *
     * @param services 服务集合
     */
    public void setServices(List<String> services) {
        this.services = services;
    }

    /**
     * 返回字段 {@code applications}。
     */
    public List<String> getApplications() {
        return applications;
    }

    /**
     * 将 {@code applications} 保存到字段 {@code applications}。
     */
    public void setApplications(List<String> applications) {
        this.applications = applications;
    }

    /**
     * 读取提供者地址集合。
     *
     * @return 提供者地址集合
     */
    public List<String> getProviderAddresses() {
        return providerAddresses;
    }

    /**
     * 设置提供者地址集合。
     *
     * @param providerAddresses 提供者地址集合
     */
    public void setProviderAddresses(List<String> providerAddresses) {
        this.providerAddresses = providerAddresses;
    }

    /**
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /**
     * 设置参数集合。
     *
     * @param parameters 参数集合
     */
    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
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
     * 读取匹配。
     *
     * @return 匹配
     */
    public ConditionMatch getMatch() {
        return match;
    }

    /**
     * 设置匹配。
     *
     * @param match 匹配
     */
    public void setMatch(ConditionMatch match) {
        this.match = match;
    }
}
