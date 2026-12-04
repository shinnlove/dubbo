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
package org.apache.dubbo.registry;

import org.apache.dubbo.common.URL;

import java.util.Collections;

/**
 * 在 Dubbo SPI 配置中以 {@code wrapper} 登记到 {@link org.apache.dubbo.registry.RegistryFactory}。
 * 所在模块负责服务注册与发现。
 */
public class RegistryFactoryWrapper implements RegistryFactory {
    /** 注册中心工厂。 */
    private RegistryFactory registryFactory;

    /**
     * 构造时保存注册中心工厂。
     *
     * @param registryFactory 注册中心工厂
     */
    public RegistryFactoryWrapper(RegistryFactory registryFactory) {
        this.registryFactory = registryFactory;
    }

    /**
     * 读取注册中心。相关处理委托给 {@code registryFactory.getRegistry}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.RegistryFactory#getRegistry
     */
    @Override
    public Registry getRegistry(URL url) {
        return new ListenerRegistryWrapper(
                registryFactory.getRegistry(url),
                Collections.unmodifiableList(url.getOrDefaultApplicationModel()
                        .getExtensionLoader(RegistryServiceListener.class)
                        .getActivateExtension(url, "registry.listeners")));
    }
}
