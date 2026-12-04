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
package org.apache.dubbo.rpc.cluster.router.condition;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.cluster.router.state.CacheableStateRouterFactory;
import org.apache.dubbo.rpc.cluster.router.state.StateRouter;

/**
 * 在 Dubbo SPI 配置中以 {@code condition} 登记到 {@link org.apache.dubbo.rpc.cluster.router.state.StateRouterFactory}。
 * 所在模块负责消费者的候选地址路由。
 *
 * ConditionRouterFactory
 * Load when "override://" is configured {@link ConditionStateRouter}
 */
public class ConditionStateRouterFactory extends CacheableStateRouterFactory {

    /** 字符串常量，取值为 {@code "condition"}。 */
    public static final String NAME = "condition";

    /**
     * 新建并返回 {@code ConditionStateRouter}。
     *
     * @param interfaceClass 服务接口类型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.cluster.router.state.CacheableStateRouterFactory#createRouter
     */
    @Override
    protected <T> StateRouter<T> createRouter(Class<T> interfaceClass, URL url) {
        return new ConditionStateRouter<>(url);
    }
}
