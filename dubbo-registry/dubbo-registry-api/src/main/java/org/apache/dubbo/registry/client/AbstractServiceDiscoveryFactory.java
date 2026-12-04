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
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 应用级服务发现中的工厂。
 * 承接 {@link org.apache.dubbo.registry.client.ServiceDiscoveryFactory} 的约定。
 *
 * Abstract {@link ServiceDiscoveryFactory} implementation with cache, the subclass
 * should implement {@link #createDiscovery(URL)} method to create an instance of {@link ServiceDiscovery}
 *
 * @see ServiceDiscoveryFactory
 * @since 2.7.5
 */
public abstract class AbstractServiceDiscoveryFactory implements ServiceDiscoveryFactory, ScopeModelAware {

    /** 应用作用域模型。由 {@link #setApplicationModel} 更新的状态。 */
    protected ApplicationModel applicationModel;

    /** {@code discoveries}的索引，映射类型为 {@code ConcurrentMap<String, ServiceDiscovery>}。 */
    private final ConcurrentMap<String, ServiceDiscovery> discoveries = new ConcurrentHashMap<>();

    /**
     * 设置应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelAware#setApplicationModel
     */
    @Override
    public void setApplicationModel(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 结果取自 {@code Collections.unmodifiableList(new LinkedList<>(discoveries.values()))}。
     */
    public List<ServiceDiscovery> getAllServiceDiscoveries() {
        return Collections.unmodifiableList(new LinkedList<>(discoveries.values()));
    }

    /**
     * 读取服务发现组件。其中创建注册中心缓存键的步骤交给 {@link #createRegistryCacheKey}。
     *
     * @param registryURL 注册中心URL
     * @see org.apache.dubbo.registry.client.ServiceDiscoveryFactory#getServiceDiscovery
     */
    @Override
    public ServiceDiscovery getServiceDiscovery(URL registryURL) {
        String key = createRegistryCacheKey(registryURL);
        return ConcurrentHashMapUtils.computeIfAbsent(discoveries, key, k -> createDiscovery(registryURL));
    }

    /**
     * 创建注册中心缓存键。结果取自 {@code url.toServiceStringWithoutResolving()}。
     *
     * @param url 本次操作使用的 URL
     */
    protected String createRegistryCacheKey(URL url) {
        return url.toServiceStringWithoutResolving();
    }

    /**
     * 创建发现。
     *
     * @param registryURL 注册中心URL
     */
    protected abstract ServiceDiscovery createDiscovery(URL registryURL);
}
