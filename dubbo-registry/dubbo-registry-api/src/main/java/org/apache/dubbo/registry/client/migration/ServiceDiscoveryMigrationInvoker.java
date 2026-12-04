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
package org.apache.dubbo.registry.client.migration;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.client.migration.model.MigrationRule;
import org.apache.dubbo.registry.integration.RegistryProtocol;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.Cluster;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;

import java.util.concurrent.CountDownLatch;

/**
 * 服务发现模式迁移中的 {@code ServiceDiscoveryMigrationInvoker}。
 * 承接 {@link org.apache.dubbo.registry.client.migration.MigrationInvoker} 的约定。
 * 主要处理入口为 {@code invoke}。
 */
public class ServiceDiscoveryMigrationInvoker<T> extends MigrationInvoker<T> {
    /** 记录 ServiceDiscoveryMigrationInvoker 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ServiceDiscoveryMigrationInvoker.class);

    /**
     * 将 {@code registryProtocol, cluster, registry, type, url, consumerUrl} 传给父类构造器。
     */
    public ServiceDiscoveryMigrationInvoker(
            RegistryProtocol registryProtocol,
            Cluster cluster,
            Registry registry,
            Class<T> type,
            URL url,
            URL consumerUrl) {
        super(registryProtocol, cluster, registry, type, url, consumerUrl);
    }

    /**
     * 判断服务发现组件条件是否成立。该实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.registry.client.migration.MigrationInvoker#isServiceDiscovery
     */
    @Override
    public boolean isServiceDiscovery() {
        return true;
    }

    /**
     * 返回路径中使用 {@code true} 作为结果。
     *
     * @see org.apache.dubbo.registry.client.migration.MigrationInvoker#migrateToForceInterfaceInvoker
     */
    @Override
    public boolean migrateToForceInterfaceInvoker(MigrationRule newRule) {
        CountDownLatch latch = new CountDownLatch(0);
        refreshServiceDiscoveryInvoker(latch);

        setCurrentAvailableInvoker(getServiceDiscoveryInvoker());
        return true;
    }

    @Override
    public void migrateToApplicationFirstInvoker(MigrationRule newRule) {
        CountDownLatch latch = new CountDownLatch(0);
        refreshServiceDiscoveryInvoker(latch);

        setCurrentAvailableInvoker(getServiceDiscoveryInvoker());
    }

    /**
     * 调用器为空时抛出 {@code IllegalStateException}。通过 {@code invoker} 委托执行调用。
     *
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.registry.client.migration.MigrationInvoker#invoke
     */
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        ClusterInvoker<T> invoker = getServiceDiscoveryInvoker();
        if (invoker == null) {
            throw new IllegalStateException(
                    "There's no service discovery invoker available for service " + invocation.getServiceName());
        }
        return invoker.invoke(invocation);
    }
}
