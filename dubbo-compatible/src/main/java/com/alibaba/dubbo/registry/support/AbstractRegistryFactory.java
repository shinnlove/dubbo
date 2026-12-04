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
package com.alibaba.dubbo.registry.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.registry.Registry;

import com.alibaba.dubbo.registry.RegistryFactory;

/**
 * 旧包名下的兼容入口。
 * 对应的新包类型为 {@link org.apache.dubbo.registry.support.AbstractRegistryFactory}。
 *
 * 2019-04-16
 */
@Deprecated
public abstract class AbstractRegistryFactory extends org.apache.dubbo.registry.support.AbstractRegistryFactory
        implements RegistryFactory {

    /**
     * 读取注册中心。相关处理委托给 {@code super.getRegistry}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.support.AbstractRegistryFactory#getRegistry
     */
    @Override
    public com.alibaba.dubbo.registry.Registry getRegistry(com.alibaba.dubbo.common.URL url) {
        return (com.alibaba.dubbo.registry.Registry) super.getRegistry(url.getOriginalURL());
    }

    /**
     * 创建注册中心。
     *
     * @param url 本次操作使用的 URL
     */
    protected abstract com.alibaba.dubbo.registry.Registry createRegistry(com.alibaba.dubbo.common.URL url);

    /**
     * 创建注册中心。
     * 结果取自 {@code createRegistry(new com.alibaba.dubbo.common.DelegateURL(url))}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.support.AbstractRegistryFactory#createRegistry
     */
    @Override
    protected Registry createRegistry(URL url) {
        return createRegistry(new com.alibaba.dubbo.common.DelegateURL(url));
    }
}
