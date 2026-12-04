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
package org.apache.dubbo.rpc.cluster;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invoker;

/**
 * 消费端集群调用的接口。承接 {@link org.apache.dubbo.rpc.Invoker} 的约定。
 *
 * This is the final Invoker type referenced by the RPC proxy on Consumer side.
 * <p>
 * A ClusterInvoker holds a group of normal invokers, stored in a Directory, mapping to one Registry.
 * The ClusterInvoker implementation usually provides LB or HA policies, like FailoverClusterInvoker.
 * <p>
 * In multi-registry subscription scenario, the final ClusterInvoker will refer to several sub ClusterInvokers, with each
 * sub ClusterInvoker representing one Registry. Take ZoneAwareClusterInvoker as an example, it is specially customized for
 * multi-registry use cases: first, pick up one ClusterInvoker, then do LB inside the chose ClusterInvoker.
 *
 * @param <T>
 */
public interface ClusterInvoker<T> extends Invoker<T> {

    /**
     * 读取注册中心URL。
     *
     * @return 注册中心URL
     */
    URL getRegistryUrl();

    /**
     * 读取调用目录。
     *
     * @return 调用目录
     */
    Directory<T> getDirectory();

    /**
     * 判断销毁条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isDestroyed();

    /**
     * 判断服务发现组件条件是否成立。调用目录为空时返回 {@code false}。
     *
     * @return 条件是否成立
     */
    default boolean isServiceDiscovery() {
        Directory<T> directory = getDirectory();
        if (directory == null) {
            return false;
        }
        return directory.isServiceDiscovery();
    }

    /**
     * 检查当前对象是否包含代理对象候选调用器集合。调用目录为空时返回 {@code false}。
     *
     * @return 条件是否成立
     */
    default boolean hasProxyInvokers() {
        Directory<T> directory = getDirectory();
        if (directory == null) {
            return false;
        }
        return !directory.isEmpty();
    }
}
