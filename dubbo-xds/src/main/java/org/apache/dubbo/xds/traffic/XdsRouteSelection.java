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
package org.apache.dubbo.xds.traffic;

import org.apache.dubbo.xds.client.XdsResourceGraph.ClusterLease;
import org.apache.dubbo.xds.client.XdsResourceGraph.Snapshot;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 保存xDS 配置与流量管理所需的{@code snapshot}、路由、集群。
 *
 * One call's route/cluster choice, also retained for retries without another weighted selection.
 */
public final class XdsRouteSelection implements AutoCloseable {
    /** 字符串常量，取值为 {@code "dubbo.xds.route-selection"}。 */
    public static final String ATTRIBUTE = "dubbo.xds.route-selection";

    /** 保存 {@link #getSnapshot} 返回的值。 */
    private final Snapshot snapshot;

    /** 路由。保存 {@link #getRoute} 返回的值。 */
    private final XdsRouteTable.Match route;

    /** 集群。保存 {@link #getCluster} 返回的值。 */
    private final String cluster;

    /** 首部集合的索引，映射类型为 {@code Map<String, String>}。 */
    private final Map<String, String> headers;

    /** {@code faultHeaders}的索引，映射类型为 {@code Map<String, String>}。 */
    private final Map<String, String> faultHeaders;

    /** 由 {@link #close} 关闭的{@code ClusterLease}。 */
    private final ClusterLease lease;

    /** 保存 {@link #getRequestHash} 返回的值。 */
    private final long requestHash;

    /**
     * 沿用本类的构造流程，以 {@code snapshot, route, cluster, headers, null} 作为委托参数。
     *
     * @param route 路由
     * @param cluster 集群
     * @param headers 首部集合
     */
    XdsRouteSelection(Snapshot snapshot, XdsRouteTable.Match route, String cluster, Map<String, String> headers) {
        this(snapshot, route, cluster, headers, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code snapshot, route, cluster, headers, lease, headers} 作为委托参数。
     *
     * @param route 路由
     * @param cluster 集群
     * @param headers 首部集合
     */
    XdsRouteSelection(
            Snapshot snapshot,
            XdsRouteTable.Match route,
            String cluster,
            Map<String, String> headers,
            ClusterLease lease) {
        this(snapshot, route, cluster, headers, lease, headers);
    }

    /**
     * 将初始化委托给另一构造重载。
     */
    XdsRouteSelection(
            Snapshot snapshot,
            XdsRouteTable.Match route,
            String cluster,
            Map<String, String> headers,
            ClusterLease lease,
            Map<String, String> faultHeaders) {
        this(
                snapshot,
                route,
                cluster,
                headers,
                lease,
                faultHeaders,
                ThreadLocalRandom.current().nextLong());
    }

    /**
     * 构造时保存{@code snapshot}、路由、集群。
     */
    XdsRouteSelection(
            Snapshot snapshot,
            XdsRouteTable.Match route,
            String cluster,
            Map<String, String> headers,
            ClusterLease lease,
            Map<String, String> faultHeaders,
            long requestHash) {
        this.snapshot = snapshot;
        this.route = route;
        this.cluster = cluster;
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(headers));
        this.faultHeaders = Collections.unmodifiableMap(new LinkedHashMap<>(faultHeaders));
        this.lease = lease;
        this.requestHash = requestHash;
    }

    /**
     * 返回字段 {@code snapshot}。
     */
    public Snapshot getSnapshot() {
        return snapshot;
    }

    /**
     * 读取路由。
     *
     * @return 路由
     */
    public XdsRouteTable.Match getRoute() {
        return route;
    }

    /**
     * 读取集群。
     *
     * @return 集群
     */
    public String getCluster() {
        return cluster;
    }

    /**
     * 读取首部集合。
     *
     * @return 首部集合
     */
    public Map<String, String> getHeaders() {
        return headers;
    }

    /**
     * 相关处理委托给 {@code lease.getSnapshot}。
     */
    public Snapshot getCurrentSnapshot() {
        return lease == null ? snapshot : lease.getSnapshot();
    }

    /**
     * 返回字段 {@code faultHeaders}。
     */
    public Map<String, String> getFaultHeaders() {
        return faultHeaders;
    }

    /**
     * 返回字段 {@code requestHash}。
     */
    public long getRequestHash() {
        return requestHash;
    }

    /**
     * 新建并返回 {@code XdsRouteSelection}。
     *
     * @param current 当前
     */
    XdsRouteSelection updated(Snapshot current) {
        return new XdsRouteSelection(current, route, cluster, headers, lease, faultHeaders, requestHash);
    }

    /**
     * 执行期间关闭 {@code lease}。
     */
    public void close() {
        if (lease != null) {
            lease.close();
        }
    }
}
