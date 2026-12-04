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
package org.apache.dubbo.registry.multicast;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.registry.client.AbstractServiceDiscovery;
import org.apache.dubbo.registry.client.ServiceInstance;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 服务注册与发现中的 {@code MulticastServiceDiscovery}。
 * 承接 {@link org.apache.dubbo.registry.client.AbstractServiceDiscovery} 的约定。
 * 主要处理入口为 {@code doRegister}。
 *
 * TODO: make multicast protocol support Service Discovery
 */
public class MulticastServiceDiscovery extends AbstractServiceDiscovery {
    /**
     * 将 {@code applicationModel, registryURL} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     * @param registryURL 注册中心URL
     */
    public MulticastServiceDiscovery(ApplicationModel applicationModel, URL registryURL) {
        super(applicationModel, registryURL);
    }

    /**
     * 将 {@code serviceName, registryURL} 传给父类构造器。
     *
     * @param serviceName 服务名
     * @param registryURL 注册中心URL
     */
    public MulticastServiceDiscovery(String serviceName, URL registryURL) {
        super(serviceName, registryURL);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doDestroy
     */
    @Override
    public void doDestroy() throws Exception {}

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
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#doUpdate
     */
    @Override
    public void doUpdate(ServiceInstance oldServiceInstance, ServiceInstance newServiceInstance)
            throws RuntimeException {}

    @Override
    public void doUnregister(ServiceInstance serviceInstance) throws RuntimeException {
        this.serviceInstance = null;
    }

    /**
     * 读取服务集合。结果取自 {@code Collections.singleton("Unsupported Operation")}。
     *
     * @see org.apache.dubbo.registry.client.ServiceDiscovery#getServices
     */
    @Override
    public Set<String> getServices() {
        return Collections.singleton("Unsupported Operation");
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
     * 读取URL。
     *
     * @see org.apache.dubbo.registry.client.AbstractServiceDiscovery#getUrl
     */
    @Override
    public URL getUrl() {
        return registryURL;
    }
}
