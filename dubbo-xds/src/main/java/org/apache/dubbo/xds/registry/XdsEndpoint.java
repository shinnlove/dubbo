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

import org.apache.dubbo.xds.client.XdsResourceGraph.Snapshot;
import org.apache.dubbo.xds.security.NativeCertificate;
import org.apache.dubbo.xds.security.TlsPolicy;
import org.apache.dubbo.xds.security.XdsSecurityRuntime;

import java.util.Objects;
import java.util.function.Supplier;

import io.grpc.xds.shaded.io.envoyproxy.envoy.config.cluster.v3.Cluster;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.endpoint.v3.LbEndpoint;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.endpoint.v3.LocalityLbEndpoints;

/**
 * 保存服务注册与发现所需的{@code snapshot}、{@code routingSnapshot}、集群。
 *
 * Keeps the cluster/security/locality identity attached to the address throughout Dubbo adaptation.
 */
public final class XdsEndpoint {
    /** 字符串常量，取值为 {@code "dubbo.xds.endpoint"}。 */
    public static final String ATTRIBUTE = "dubbo.xds.endpoint";

    /** 在 {@link #getTarget} 中通过 {@code getTarget} 访问的 {@code Snapshot}。 */
    private final Snapshot snapshot;

    /** 由 {@link #getSnapshot} 查询的{@code Supplier<Snapshot>}。 */
    private final Supplier<Snapshot> routingSnapshot;

    /** 集群。保存 {@link #getCluster} 返回的值。 */
    private final Cluster cluster;

    /** 保存 {@link #getLocality} 返回的值。 */
    private final LocalityLbEndpoints locality;

    /** 端点。保存 {@link #getEndpoint} 返回的值。 */
    private final LbEndpoint endpoint;

    /** 保存 {@link #getSecurity} 返回的值。 */
    private final XdsSecurityRuntime security;

    private final long securityEpoch;

    /** 保存 {@link #getCertificate} 返回的值。 */
    private volatile NativeCertificate certificate;

    /**
     * 沿用本类的构造流程，以 {@code snapshot, cluster, locality, endpoint, null} 作为委托参数。
     *
     * @param cluster 集群
     * @param endpoint 端点
     */
    public XdsEndpoint(Snapshot snapshot, Cluster cluster, LocalityLbEndpoints locality, LbEndpoint endpoint) {
        this(snapshot, cluster, locality, endpoint, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code snapshot, cluster, locality, endpoint, security, () -> snapshot} 作为委托参数。
     *
     * @param cluster 集群
     * @param endpoint 端点
     */
    public XdsEndpoint(
            Snapshot snapshot,
            Cluster cluster,
            LocalityLbEndpoints locality,
            LbEndpoint endpoint,
            XdsSecurityRuntime security) {
        this(snapshot, cluster, locality, endpoint, security, () -> snapshot);
    }

    /**
     * 构造时保存{@code security}。
     */
    public XdsEndpoint(
            Snapshot snapshot,
            Cluster cluster,
            LocalityLbEndpoints locality,
            LbEndpoint endpoint,
            XdsSecurityRuntime security,
            Supplier<Snapshot> routingSnapshot) {
        this.snapshot = Objects.requireNonNull(snapshot);
        this.routingSnapshot = Objects.requireNonNull(routingSnapshot);
        this.cluster = Objects.requireNonNull(cluster);
        this.locality = Objects.requireNonNull(locality);
        this.endpoint = Objects.requireNonNull(endpoint);
        this.security = security;
        securityEpoch = security == null ? 0 : security.getEpoch();
    }

    /**
     * 返回字段 {@code security}。
     */
    public XdsSecurityRuntime getSecurity() {
        return security;
    }

    /**
     * {@code security}为空时抛出 {@code IllegalStateException}。
     * 其中读取目标的步骤交给 {@link #getTarget}。
     */
    public synchronized NativeCertificate getCertificate() {
        if (security == null) {
            throw new IllegalStateException("Endpoint has no native xDS security runtime");
        }
        if (certificate == null) {
            TlsPolicy policy = TlsPolicy.client(cluster, security.getBootstrap());
            if (policy.isTls() && !"tri".equals(getTarget().getProtocol())) {
                throw new IllegalStateException("Native xDS TLS requires Triple; binary Dubbo supports discovery only");
            }
            certificate = security.certificate(policy);
        }
        certificate.checkValidity();
        return certificate;
    }

    /**
     * 读取目标。结果取自 {@code snapshot.getTarget()}。
     *
     * @return 目标
     */
    public DiscoveryTarget getTarget() {
        return snapshot.getTarget();
    }

    /**
     * 结果取自 {@code routingSnapshot.get()}。
     */
    public Snapshot getSnapshot() {
        return routingSnapshot.get();
    }

    /**
     * 读取集群。
     *
     * @return 集群
     */
    public Cluster getCluster() {
        return cluster;
    }

    /**
     * 返回字段 {@code locality}。
     */
    public LocalityLbEndpoints getLocality() {
        return locality;
    }

    /**
     * 读取端点。
     *
     * @return 端点
     */
    public LbEndpoint getEndpoint() {
        return endpoint;
    }

    /**
     * 读取主机名。
     * 结果取自 {@code endpoint.getEndpoint().getAddress().getSocketAddress().getAddress()}。
     *
     * @return 主机名
     */
    public String getHost() {
        return endpoint.getEndpoint().getAddress().getSocketAddress().getAddress();
    }

    /**
     * 读取端口。
     * 结果取自 {@code endpoint.getEndpoint().getAddress().getSocketAddress().getPortValue()}。
     *
     * @return 端口
     */
    public int getPort() {
        return endpoint.getEndpoint().getAddress().getSocketAddress().getPortValue();
    }

    /**
     * 其中读取目标的步骤交给 {@link #getTarget}。
     */
    public String identity() {
        return getTarget() + "/" + cluster.getName() + "/" + locality.getPriority() + "/" + locality.getLocality() + "/"
                + getHost() + ":" + getPort() + "/security-" + securityEpoch;
    }

    /**
     * 内部调用 {@link #identity}。
     *
     * Traffic-only CDS changes do not change the point-to-point metadata identity or its credentials.
     *
     * @param other 比较对象
     * @return 条件是否成立
     */
    public boolean hasSameMetadataContext(XdsEndpoint other) {
        return other != null
                && identity().equals(other.identity())
                && cluster.getType() == other.cluster.getType()
                && cluster.getEdsClusterConfig()
                        .getServiceName()
                        .equals(other.cluster.getEdsClusterConfig().getServiceName())
                && cluster.getTransportSocket().equals(other.cluster.getTransportSocket())
                && cluster.getTransportSocketMatchesList().equals(other.cluster.getTransportSocketMatchesList());
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param value 值
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object value) {
        if (!(value instanceof XdsEndpoint)) {
            return false;
        }
        XdsEndpoint other = (XdsEndpoint) value;
        return getTarget().equals(other.getTarget())
                && securityEpoch == other.securityEpoch
                && cluster.equals(other.cluster)
                && endpoint.equals(other.endpoint)
                && locality.getPriority() == other.locality.getPriority()
                && locality.getLocality().equals(other.locality.getLocality())
                && locality.getLoadBalancingWeight().equals(other.locality.getLoadBalancingWeight());
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。其中读取目标的步骤交给 {@link #getTarget}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(
                getTarget(),
                cluster,
                endpoint,
                securityEpoch,
                locality.getPriority(),
                locality.getLocality(),
                locality.getLoadBalancingWeight());
    }
}
