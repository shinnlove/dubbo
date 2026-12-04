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
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.RegistryFactory;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试使用的 {@code MockRegistryFactory}，以 {@link org.apache.dubbo.registry.RegistryFactory} 作为协作契约。
 */
public class MockRegistryFactory implements RegistryFactory {

    private static final Map<URL, Registry> REGISTRIES = new HashMap<URL, Registry>();

    /**
     * 读取缓存的注册中心。结果取自 {@code REGISTRIES.values()}。
     *
     * @return 缓存的注册中心
     */
    public static Collection<Registry> getCachedRegistry() {
        return REGISTRIES.values();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code REGISTRIES.clear()}。
     */
    public static void cleanCachedRegistry() {
        REGISTRIES.clear();
    }

    /**
     * 读取注册中心。通过 {@code REGISTRIES} 记录键值映射。
     *
     * @param url 本次操作使用的 URL
     * @return 注册中心
     */
    @Override
    public Registry getRegistry(URL url) {
        MockRegistry registry = new MockRegistry(url);
        REGISTRIES.put(url, registry);
        return registry;
    }
}
