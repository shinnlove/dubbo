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
package org.apache.dubbo.spring.boot.actuate.health;

import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.status.StatusChecker;
import org.apache.dubbo.config.ProtocolConfig;
import org.apache.dubbo.config.ProviderConfig;
import org.apache.dubbo.config.context.ConfigManager;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.AbstractHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.util.StringUtils;

/**
 * Spring Boot 集成中的 {@code DubboHealthIndicator}。
 * 承接 {@code AbstractHealthIndicator} 的约定。
 * 主要处理入口为 {@code resolveStatusCheckerNamesMap}。
 *
 * Dubbo {@link HealthIndicator}
 *
 * @see HealthIndicator
 * @since 2.7.0
 */
public class DubboHealthIndicator extends AbstractHealthIndicator {

    /** 在 {@link #resolveStatusCheckerNamesMapFromDubboHealthIndicatorProperties} 中通过 {@code getStatus} 访问的 {@code DubboHealthIndicatorProperties}。 */
    @Autowired
    private DubboHealthIndicatorProperties dubboHealthIndicatorProperties;

    // @Autowired(required = false)
    /** 协议配置集合的索引，映射类型为 {@code Map<String, ProtocolConfig>}。 */
    private Map<String, ProtocolConfig> protocolConfigs = Collections.emptyMap();

    // @Autowired(required = false)
    /** 提供者配置集合的索引，映射类型为 {@code Map<String, ProviderConfig>}。 */
    private Map<String, ProviderConfig> providerConfigs = Collections.emptyMap();

    /** 配置管理器。 */
    @Autowired
    private ConfigManager configManager;

    /** 应用作用域模型。 */
    @Autowired
    private ApplicationModel applicationModel;

    /**
     * 内部调用 {@link #resolveStatusCheckerNamesMap}。
     *
     * @param builder 构建器
     */
    @Override
    protected void doHealthCheck(Health.Builder builder) throws Exception {

        ExtensionLoader<StatusChecker> extensionLoader = applicationModel.getExtensionLoader(StatusChecker.class);

        Map<String, String> statusCheckerNamesMap = resolveStatusCheckerNamesMap();

        boolean hasError = false;

        boolean hasUnknown = false;

        // Up first
        builder.up();

        for (Map.Entry<String, String> entry : statusCheckerNamesMap.entrySet()) {

            String statusCheckerName = entry.getKey();

            String source = entry.getValue();

            StatusChecker checker = extensionLoader.getExtension(statusCheckerName);

            org.apache.dubbo.common.status.Status status = checker.check();

            org.apache.dubbo.common.status.Status.Level level = status.getLevel();

            if (!hasError && level.equals(org.apache.dubbo.common.status.Status.Level.ERROR)) {
                hasError = true;
                builder.down();
            }

            if (!hasError && !hasUnknown && level.equals(org.apache.dubbo.common.status.Status.Level.UNKNOWN)) {
                hasUnknown = true;
                builder.unknown();
            }

            Map<String, Object> detail = new LinkedHashMap<>();

            detail.put("source", source);
            detail.put("status", status);

            builder.withDetail(statusCheckerName, detail);
        }
    }

    /**
     * 内部调用 {@link #resolveStatusCheckerNamesMapFromDubboHealthIndicatorProperties}。
     *
     * Resolves the map of {@link StatusChecker}'s name and its' source.
     *
     * @return non-null {@link Map}
     */
    protected Map<String, String> resolveStatusCheckerNamesMap() {

        Map<String, String> statusCheckerNamesMap = new LinkedHashMap<>();

        statusCheckerNamesMap.putAll(resolveStatusCheckerNamesMapFromDubboHealthIndicatorProperties());

        statusCheckerNamesMap.putAll(resolveStatusCheckerNamesMapFromProtocolConfigs());

        statusCheckerNamesMap.putAll(resolveStatusCheckerNamesMapFromProviderConfig());

        return statusCheckerNamesMap;
    }

    /**
     * 通过 {@code statusCheckerNamesMap} 记录键值映射。
     */
    private Map<String, String> resolveStatusCheckerNamesMapFromDubboHealthIndicatorProperties() {

        DubboHealthIndicatorProperties.Status status = dubboHealthIndicatorProperties.getStatus();

        Map<String, String> statusCheckerNamesMap = new LinkedHashMap<>();

        for (String statusName : status.getDefaults()) {

            statusCheckerNamesMap.put(statusName, DubboHealthIndicatorProperties.PREFIX + ".status.defaults");
        }

        for (String statusName : status.getExtras()) {

            statusCheckerNamesMap.put(statusName, DubboHealthIndicatorProperties.PREFIX + ".status.extras");
        }

        return statusCheckerNamesMap;
    }

    /**
     * 内部调用 {@code getStatusCheckerNames}。
     */
    private Map<String, String> resolveStatusCheckerNamesMapFromProtocolConfigs() {

        if (protocolConfigs.isEmpty()) {
            protocolConfigs = configManager.getConfigsMap(ProtocolConfig.class);
        }

        Map<String, String> statusCheckerNamesMap = new LinkedHashMap<>();

        for (Map.Entry<String, ProtocolConfig> entry : protocolConfigs.entrySet()) {

            String beanName = entry.getKey();

            ProtocolConfig protocolConfig = entry.getValue();

            Set<String> statusCheckerNames = getStatusCheckerNames(protocolConfig);

            for (String statusCheckerName : statusCheckerNames) {

                String source = buildSource(beanName, protocolConfig);

                statusCheckerNamesMap.put(statusCheckerName, source);
            }
        }

        return statusCheckerNamesMap;
    }

    /**
     * 内部调用 {@code getStatusCheckerNames}。
     */
    private Map<String, String> resolveStatusCheckerNamesMapFromProviderConfig() {

        if (providerConfigs.isEmpty()) {
            providerConfigs = new LinkedHashMap<>();
            for (ModuleModel moduleModel : applicationModel.getModuleModels()) {
                providerConfigs.putAll(moduleModel.getConfigManager().getConfigsMap(ProviderConfig.class));
            }
        }

        Map<String, String> statusCheckerNamesMap = new LinkedHashMap<>();

        for (Map.Entry<String, ProviderConfig> entry : providerConfigs.entrySet()) {

            String beanName = entry.getKey();

            ProviderConfig providerConfig = entry.getValue();

            Set<String> statusCheckerNames = getStatusCheckerNames(providerConfig);

            for (String statusCheckerName : statusCheckerNames) {

                String source = buildSource(beanName, providerConfig);

                statusCheckerNamesMap.put(statusCheckerName, source);
            }
        }

        return statusCheckerNamesMap;
    }

    /**
     * 相关处理委托给 {@code protocolConfig.getStatus}。
     *
     * @param protocolConfig 协议配置
     */
    private Set<String> getStatusCheckerNames(ProtocolConfig protocolConfig) {
        String status = protocolConfig.getStatus();
        return StringUtils.commaDelimitedListToSet(status);
    }

    /**
     * 相关处理委托给 {@code providerConfig.getStatus}。
     *
     * @param providerConfig 提供者配置
     */
    private Set<String> getStatusCheckerNames(ProviderConfig providerConfig) {
        String status = providerConfig.getStatus();
        return StringUtils.commaDelimitedListToSet(status);
    }

    /**
     * 构造来源。
     *
     * @param beanName Bean名称
     * @param bean Bean对象
     */
    private String buildSource(String beanName, Object bean) {
        return beanName + "@" + bean.getClass().getSimpleName() + ".getStatus()";
    }
}
