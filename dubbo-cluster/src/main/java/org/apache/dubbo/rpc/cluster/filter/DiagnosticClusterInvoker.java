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
package org.apache.dubbo.rpc.cluster.filter;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.diagnostics.DiagnosticInvoker;

/**
 * 过滤器链组装中的 {@code DiagnosticClusterInvoker}。
 * 承接 {@link org.apache.dubbo.rpc.diagnostics.DiagnosticInvoker} 的约定。
 * 主要处理入口为 {@code createAttempt}。
 *
 * Owns the logical call outside the cluster Filters; nested clusters reuse it.
 */
final class DiagnosticClusterInvoker<T> extends DiagnosticInvoker<T> implements ClusterInvoker<T> {
    /** 集群。 */
    private final ClusterInvoker<T> cluster;

    /**
     * 构造时保存集群。
     *
     * @param cluster 集群
     */
    DiagnosticClusterInvoker(ClusterInvoker<T> cluster) {
        super(cluster, "consumer");
        this.cluster = cluster;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.rpc.diagnostics.DiagnosticInvoker#createAttempt
     */
    @Override
    protected boolean createAttempt() {
        return false;
    }

    /**
     * 读取注册中心URL。结果取自 {@code cluster.getRegistryUrl()}。
     *
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getRegistryUrl
     */
    @Override
    public URL getRegistryUrl() {
        return cluster.getRegistryUrl();
    }

    /**
     * 读取调用目录。结果取自 {@code cluster.getDirectory()}。
     *
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getDirectory
     */
    @Override
    public Directory<T> getDirectory() {
        return cluster.getDirectory();
    }

    /**
     * 判断销毁条件是否成立。判定条件为 {@code cluster.isDestroyed()}。
     *
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#isDestroyed
     */
    @Override
    public boolean isDestroyed() {
        return cluster.isDestroyed();
    }
}
