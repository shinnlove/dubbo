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
package org.apache.dubbo.rpc.cluster.support.registry;

import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker;
import org.apache.dubbo.rpc.cluster.support.wrapper.AbstractCluster;

/**
 * 在 Dubbo SPI 配置中以 {@code zone-aware} 登记到 {@link org.apache.dubbo.rpc.cluster.Cluster}。
 * 所在模块负责集群调用与容错。
 */
public class ZoneAwareCluster extends AbstractCluster {

    /** 字符串常量，取值为 {@code "zone-aware"}。 */
    public static final String NAME = "zone-aware";

    /**
     * 新建并返回 {@code ZoneAwareClusterInvoker}。
     *
     * @param directory 调用目录
     * @see org.apache.dubbo.rpc.cluster.support.wrapper.AbstractCluster#doJoin
     */
    @Override
    protected <T> AbstractClusterInvoker<T> doJoin(Directory<T> directory) throws RpcException {
        return new ZoneAwareClusterInvoker<>(directory);
    }
}
