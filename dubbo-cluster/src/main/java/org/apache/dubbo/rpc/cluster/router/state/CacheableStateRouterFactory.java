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
package org.apache.dubbo.rpc.cluster.router.state;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 消费者的候选地址路由中的工厂。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.state.StateRouterFactory} 的约定。
 *
 * If you want to provide a router implementation based on design of v2.7.0, please extend from this abstract class.
 * For 2.6.x style router, please implement and use RouterFactory directly.
 */
public abstract class CacheableStateRouterFactory implements StateRouterFactory {
    // TODO reuse StateRouter for all routerChain
    /** 路由器映射表的索引，映射类型为 {@code ConcurrentMap<String, StateRouter>}。 */
    private final ConcurrentMap<String, StateRouter> routerMap = new ConcurrentHashMap<>();

    /**
     * 读取路由器。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param interfaceClass 服务接口类型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouterFactory#getRouter
     */
    @Override
    public <T> StateRouter<T> getRouter(Class<T> interfaceClass, URL url) {
        return ConcurrentHashMapUtils.computeIfAbsent(
                routerMap, url.getServiceKey(), k -> createRouter(interfaceClass, url));
    }

    /**
     * 创建路由器。
     *
     * @param interfaceClass 服务接口类型
     * @param url 本次操作使用的 URL
     */
    protected abstract <T> StateRouter<T> createRouter(Class<T> interfaceClass, URL url);
}
