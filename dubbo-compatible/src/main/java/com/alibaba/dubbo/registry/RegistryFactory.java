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
package com.alibaba.dubbo.registry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.registry.Registry;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.registry.RegistryFactory}。
 */
@Deprecated
public interface RegistryFactory extends org.apache.dubbo.registry.RegistryFactory {

    /**
     * 读取注册中心。
     *
     * @param url 本次操作使用的 URL
     * @return 注册中心
     */
    com.alibaba.dubbo.registry.Registry getRegistry(com.alibaba.dubbo.common.URL url);

    /**
     * 读取注册中心。
     * 结果取自 {@code this.getRegistry(new com.alibaba.dubbo.common.DelegateURL(url))}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.RegistryFactory#getRegistry
     */
    @Override
    default Registry getRegistry(URL url) {
        return this.getRegistry(new com.alibaba.dubbo.common.DelegateURL(url));
    }
}
