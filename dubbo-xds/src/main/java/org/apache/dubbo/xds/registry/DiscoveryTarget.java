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

import java.util.Locale;
import java.util.Objects;

/**
 * 保存服务注册与发现所需的{@code hostname}、服务端口、协议。相关操作从 {@code parse} 进入。
 *
 * A service port is part of the discovery identity; it is not necessarily an endpoint's workload port.
 */
public final class DiscoveryTarget {
    /** 保存 {@link #getHostname} 返回的值。 */
    private final String hostname;

    /** 服务端口。保存 {@link #getServicePort} 返回的值。 */
    private final int servicePort;

    /** 协议。保存 {@link #getProtocol} 返回的值。 */
    private final String protocol;

    /**
     * 构造时保存服务端口、协议。
     *
     * @param servicePort 服务端口
     * @param protocol 协议
     */
    public DiscoveryTarget(String hostname, int servicePort, String protocol) {
        String normalized = Objects.requireNonNull(hostname, "service hostname").toLowerCase(Locale.ROOT);
        if (normalized.endsWith(".")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.isEmpty()
                || normalized.length() > 253
                || !normalized.matches("[a-z0-9][a-z0-9.-]*[a-z0-9]|[a-z0-9]")) {
            throw new IllegalArgumentException("Invalid service hostname");
        }
        for (String label : normalized.split("\\.", -1)) {
            if (label.length() > 63 || !label.matches("[a-z0-9]([a-z0-9-]*[a-z0-9])?")) {
                throw new IllegalArgumentException("Invalid service hostname label");
            }
        }
        if (servicePort < 1 || servicePort > 65535) {
            throw new IllegalArgumentException("An explicit service port is required");
        }
        if (!"tri".equals(protocol) && !"dubbo".equals(protocol)) {
            throw new IllegalArgumentException("xDS supports tri and dubbo discovery targets");
        }
        this.hostname = normalized;
        this.servicePort = servicePort;
        this.protocol = protocol;
    }

    /**
     * 相关处理委托给 {@code service.split}。
     *
     * @param service 服务
     * @param namespace 命名空间
     * @param port 端口
     * @param protocol 协议
     */
    public static DiscoveryTarget kubernetes(
            String service, String namespace, String domain, int port, String protocol) {
        String fqdn;
        String[] labels = service.split("\\.");
        if (labels.length == 1) {
            if (namespace == null || namespace.isEmpty()) {
                throw new IllegalArgumentException("A namespace is required for a short Kubernetes Service name");
            }
            fqdn = service + "." + namespace + ".svc." + domain;
        } else if (labels.length == 2) {
            fqdn = service + ".svc." + domain;
        } else if (labels.length == 3 && "svc".equals(labels[2])) {
            fqdn = service + "." + domain;
        } else {
            fqdn = service;
        }
        return new DiscoveryTarget(fqdn, port, protocol);
    }

    /**
     * {@code scheme < 0 || port <= scheme + 3} 成立时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code key.indexOf}。
     *
     * @param key 键
     */
    public static DiscoveryTarget parse(String key) {
        int scheme = key.indexOf("://");
        int port = key.lastIndexOf(':');
        if (scheme < 0 || port <= scheme + 3) {
            throw new IllegalArgumentException("Invalid discovery target");
        }
        return new DiscoveryTarget(
                key.substring(scheme + 3, port), Integer.parseInt(key.substring(port + 1)), key.substring(0, scheme));
    }

    /**
     * 返回字段 {@code hostname}。
     */
    public String getHostname() {
        return hostname;
    }

    /**
     * 读取服务端口。
     *
     * @return 服务端口
     */
    public int getServicePort() {
        return servicePort;
    }

    /**
     * 读取协议。
     *
     * @return 协议
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * 返回路径中使用 {@code hostname + ":" + servicePort} 作为结果。
     */
    public String authority() {
        return hostname + ":" + servicePort;
    }

    /**
     * 返回路径中使用 {@code "outbound|" + servicePort + "||" + hostname} 作为结果。
     */
    public String defaultCluster() {
        return "outbound|" + servicePort + "||" + hostname;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param other 比较对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof DiscoveryTarget)) {
            return false;
        }
        DiscoveryTarget target = (DiscoveryTarget) other;
        return servicePort == target.servicePort
                && hostname.equals(target.hostname)
                && protocol.equals(target.protocol);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(hostname, servicePort, protocol)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(hostname, servicePort, protocol);
    }

    /**
     * 转换为字符串。内部调用 {@link #authority}。
     */
    @Override
    public String toString() {
        return protocol + "://" + authority();
    }
}
