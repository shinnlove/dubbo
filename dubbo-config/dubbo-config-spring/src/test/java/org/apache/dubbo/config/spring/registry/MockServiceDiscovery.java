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
package org.apache.dubbo.config.spring.registry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.registry.client.AbstractServiceDiscovery;
import org.apache.dubbo.registry.client.ServiceInstance;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 测试使用的 {@code MockServiceDiscovery}，以 {@link org.apache.dubbo.registry.client.AbstractServiceDiscovery} 作为协作契约。
 */
public class MockServiceDiscovery extends AbstractServiceDiscovery {
    /** 保存 {@link #getUrl} 返回的值。 */
    private URL registryURL;

    /**
     * 将 {@code applicationModel, registryURL} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     * @param registryURL 注册中心URL
     */
    public MockServiceDiscovery(ApplicationModel applicationModel, URL registryURL) {
        super(applicationModel, registryURL);
    }

    /**
     * 将 {@code serviceName, registryURL} 传给父类构造器。
     *
     * @param serviceName 服务名
     * @param registryURL 注册中心URL
     */
    public MockServiceDiscovery(String serviceName, URL registryURL) {
        super(serviceName, registryURL);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void doDestroy() throws Exception {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceInstance 服务实例
     */
    @Override
    public void doRegister(ServiceInstance serviceInstance) throws RuntimeException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void doUpdate(ServiceInstance oldServiceInstance, ServiceInstance newServiceInstance)
            throws RuntimeException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceInstance 服务实例
     */
    @Override
    public void doUnregister(ServiceInstance serviceInstance) throws RuntimeException {}

    /**
     * 新建并返回 {@code HashSet}。读取服务集合。
     *
     * @return 服务集合
     */
    @Override
    public Set<String> getServices() {
        return new HashSet<>();
    }

    /**
     * 读取实例集合。结果取自 {@code Collections.emptyList()}。
     *
     * @param serviceName 服务名
     * @return 实例集合
     */
    @Override
    public List<ServiceInstance> getInstances(String serviceName) throws NullPointerException {
        return Collections.emptyList();
    }

    /**
     * 读取注册中心URL。
     *
     * @return URL
     */
    @Override
    public URL getUrl() {
        return registryURL;
    }
}
