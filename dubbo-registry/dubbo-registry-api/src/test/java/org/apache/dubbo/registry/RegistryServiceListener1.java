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
import org.apache.dubbo.common.extension.Activate;

/**
 * 测试使用的 {@code RegistryServiceListener1}，以 {@link org.apache.dubbo.registry.RegistryServiceListener} 作为协作契约。
 */
@Activate(order = 1, value = "listener-one")
public class RegistryServiceListener1 implements RegistryServiceListener {
    /** 测试使用的委托对象。 */
    static RegistryServiceListener delegate;

    /**
     * 处理注册。具体调用 {@code delegate.onRegister(url, registry)}。
     *
     * @param url 本次操作使用的 URL
     * @param registry 注册中心
     */
    @Override
    public void onRegister(URL url, Registry registry) {
        delegate.onRegister(url, registry);
    }

    /**
     * 处理撤销注册。具体调用 {@code delegate.onUnregister(url, registry)}。
     *
     * @param url 本次操作使用的 URL
     * @param registry 注册中心
     */
    @Override
    public void onUnregister(URL url, Registry registry) {
        delegate.onUnregister(url, registry);
    }

    /**
     * 处理订阅。具体调用 {@code delegate.onSubscribe(url, registry)}。
     *
     * @param url 本次操作使用的 URL
     * @param registry 注册中心
     */
    @Override
    public void onSubscribe(URL url, Registry registry) {
        delegate.onSubscribe(url, registry);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code delegate.onUnsubscribe(url, registry)}。
     *
     * @param url 本次操作使用的 URL
     * @param registry 注册中心
     */
    @Override
    public void onUnsubscribe(URL url, Registry registry) {
        delegate.onUnsubscribe(url, registry);
    }
}
