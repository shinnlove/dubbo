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
package org.apache.dubbo.rpc.cluster.support.wrapper;

import org.apache.dubbo.common.extension.Wrapper;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.Cluster;
import org.apache.dubbo.rpc.cluster.Directory;

/**
 * 在 Dubbo SPI 配置中以 {@code scope} 登记到 {@link org.apache.dubbo.rpc.cluster.Cluster}。
 * 所在模块负责集群调用与容错。
 *
 * Introducing ScopeClusterInvoker section through Dubbo SPI mechanism
 */
@Wrapper(order = -1)
public class ScopeClusterWrapper implements Cluster {
    /** 集群。保存 {@link #getCluster} 返回的值。 */
    private final Cluster cluster;

    /**
     * 构造时保存集群。
     *
     * @param cluster 集群
     */
    public ScopeClusterWrapper(Cluster cluster) {
        this.cluster = cluster;
    }

    /**
     * 新建并返回 {@code ScopeClusterInvoker}。
     *
     * @param directory 调用目录
     * @see org.apache.dubbo.rpc.cluster.Cluster#join
     */
    @Override
    public <T> Invoker<T> join(Directory<T> directory, boolean buildFilterChain) throws RpcException {
        return new ScopeClusterInvoker<>(directory, this.cluster.join(directory, buildFilterChain));
    }

    /**
     * 读取集群。
     *
     * @return 集群
     */
    public Cluster getCluster() {
        return cluster;
    }
}
