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
package org.apache.dubbo.registry.client;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.List;
import java.util.Set;

/**
 * 应用级服务发现中的 {@code NopServiceDiscovery}。
 * 承接 {@link org.apache.dubbo.registry.client.AbstractServiceDiscovery} 的约定。
 * 主要处理入口为 {@code doRegister}。
 */
public class NopServiceDiscovery extends AbstractServiceDiscovery {
    /**
     * 将 {@code serviceName, registryURL} 传给父类构造器。
     *
     * @param serviceName 服务名
     * @param registryURL 注册中心URL
     */
    public NopServiceDiscovery(String serviceName, URL registryURL) {
        super(serviceName, registryURL);
    }

    /**
     * 将 {@code applicationModel, registryURL} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     * @param registryURL 注册中心URL
     */
    public NopServiceDiscovery(ApplicationModel applicationModel, URL registryURL) {
        super(applicationModel, registryURL);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceInstance 服务实例
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doRegister
     */
    @Override
    public void doRegister(ServiceInstance serviceInstance) throws RuntimeException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceInstance 服务实例
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doUnregister
     */
    @Override
    public void doUnregister(ServiceInstance serviceInstance) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doDestroy
     */
    @Override
    public void doDestroy() throws Exception {}

    /**
     * 读取服务集合。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getServices
     */
    @Override
    public Set<String> getServices() {
        return null;
    }

    /**
     * 读取实例集合。该实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getInstances
     */
    @Override
    public List<ServiceInstance> getInstances(String serviceName) throws NullPointerException {
        return null;
    }

    /**
     * 判断可用状态条件是否成立。该实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#isAvailable
     */
    @Override
    public boolean isAvailable() {
        // NopServiceDiscovery is designed for compatibility, check availability is meaningless, just return true
        return true;
    }
}
