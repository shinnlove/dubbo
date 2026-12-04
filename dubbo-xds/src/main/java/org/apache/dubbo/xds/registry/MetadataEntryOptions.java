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
package org.apache.dubbo.xds.registry;

import org.apache.dubbo.common.URL;

import java.util.Objects;

/**
 * 保存服务注册与发现所需的应用、分组、协议。
 *
 * An explicit metadata application is independent of the Kubernetes Service name.
 */
final class MetadataEntryOptions {
    /** 应用。 */
    final String application;

    /** 分组。 */
    final String group;

    /** 协议。 */
    final String protocol;

    /** 超时毫秒数。 */
    final int timeoutMillis;

    /** 目标。 */
    final DiscoveryTarget target;

    /**
     * 沿用本类的构造流程，以 {@code new MetadataEntryConfig(reference, registry), target} 作为委托参数。
     *
     * @param reference 服务引用
     * @param registry 注册中心
     * @param target 目标
     */
    MetadataEntryOptions(URL reference, URL registry, DiscoveryTarget target) {
        this(new MetadataEntryConfig(reference, registry), target);
    }

    /**
     * 使用配置、目标 创建 {@code MetadataEntryOptions}。
     *
     * @param config 配置
     * @param target 目标
     */
    MetadataEntryOptions(MetadataEntryConfig config, DiscoveryTarget target) {
        application =
                config.parameter(target, "application", target.getHostname().split("\\.")[0]);
        group = config.parameter(target, "group", application);
        protocol = config.parameter(target, "protocol", target.getProtocol());
        timeoutMillis = Integer.parseInt(config.parameter(target, "timeout", "3000"));
        String port = config.parameter(target, "service-port", null);
        if (!protocol.equals(target.getProtocol()) && port == null) {
            throw new IllegalArgumentException(
                    "A different metadata protocol requires explicit xds.metadata.service-port");
        }
        String[] labels = target.getHostname().split("\\.");
        String namespace = labels.length > 2 && "svc".equals(labels[2]) ? labels[1] : config.namespace;
        this.target = DiscoveryTarget.kubernetes(
                config.parameter(target, "service", target.getHostname()),
                namespace,
                config.domain,
                port == null ? target.getServicePort() : Integer.parseInt(port),
                protocol);
        if (application.trim().isEmpty() || group.trim().isEmpty() || timeoutMillis < 1) {
            throw new IllegalArgumentException("Metadata requires an application, group and a positive timeout");
        }
    }

    /**
     * 结果取自 {@code reference.getParameter(key, registry.getParameter(key, fallback))}。
     *
     * @param reference 服务引用
     * @param registry 注册中心
     * @param key 键
     * @param fallback 回退
     */
    static String parameter(URL reference, URL registry, String key, String fallback) {
        return reference.getParameter(key, registry.getParameter(key, fallback));
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param other 比较对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof MetadataEntryOptions)) {
            return false;
        }
        MetadataEntryOptions value = (MetadataEntryOptions) other;
        return application.equals(value.application)
                && group.equals(value.group)
                && protocol.equals(value.protocol)
                && target.equals(value.target)
                && timeoutMillis == value.timeoutMillis;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(application, group, protocol, target, timeoutMillis)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(application, group, protocol, target, timeoutMillis);
    }
}
