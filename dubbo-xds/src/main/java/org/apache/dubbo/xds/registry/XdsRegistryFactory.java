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
package org.apache.dubbo.xds.registry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.client.ServiceDiscoveryRegistryFactory;

/**
 * 在 Dubbo SPI 配置中以 {@code xds} 登记到 {@link org.apache.dubbo.registry.RegistryFactory}。
 * 所在模块负责服务注册与发现。
 */
public final class XdsRegistryFactory extends ServiceDiscoveryRegistryFactory {
    /**
     * 创建注册中心缓存键。结果取自 {@code url.toFullString()}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.client.ServiceDiscoveryRegistryFactory#createRegistryCacheKey
     */
    @Override
    protected String createRegistryCacheKey(URL url) {
        return url.toFullString();
    }

    /**
     * 新建并返回 {@code XdsRegistry}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.client.ServiceDiscoveryRegistryFactory#createRegistry
     */
    @Override
    protected Registry createRegistry(URL url) {
        return new XdsRegistry(url, applicationModel);
    }
}
