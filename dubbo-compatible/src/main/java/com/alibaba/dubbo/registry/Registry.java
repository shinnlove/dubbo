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
import org.apache.dubbo.registry.NotifyListener;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.registry.Registry}。
 */
@Deprecated
public interface Registry extends org.apache.dubbo.registry.Registry {

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    com.alibaba.dubbo.common.URL getUrl();

    /**
     * 实现 {@code register} 时以URL为输入。
     *
     * @param url 描述本次注册或订阅对象的 URL
     */
    void register(com.alibaba.dubbo.common.URL url);

    /**
     * 实现 {@code unregister} 时以URL为输入。
     *
     * @param url 描述本次注册或订阅对象的 URL
     */
    void unregister(com.alibaba.dubbo.common.URL url);

    /**
     * 实现 {@code subscribe} 时以URL、监听器为输入。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     */
    void subscribe(com.alibaba.dubbo.common.URL url, com.alibaba.dubbo.registry.NotifyListener listener);

    /**
     * 实现 {@code unsubscribe} 时以URL、监听器为输入。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     */
    void unsubscribe(com.alibaba.dubbo.common.URL url, com.alibaba.dubbo.registry.NotifyListener listener);

    /**
     * 实现 {@code lookup} 时以URL为输入，返回 {@code List<com.alibaba.dubbo.common.URL>} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     */
    List<com.alibaba.dubbo.common.URL> lookup(com.alibaba.dubbo.common.URL url);

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.register(new com.alibaba.dubbo.common.DelegateURL(url))}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see org.apache.dubbo.registry.RegistryService#register
     */
    @Override
    default void register(URL url) {
        this.register(new com.alibaba.dubbo.common.DelegateURL(url));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.unregister(new com.alibaba.dubbo.common.DelegateURL(url))}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see org.apache.dubbo.registry.RegistryService#unregister
     */
    @Override
    default void unregister(URL url) {
        this.unregister(new com.alibaba.dubbo.common.DelegateURL(url));
    }

    /**
     * 通过 {@code this} 登记订阅。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.RegistryService#subscribe
     */
    @Override
    default void subscribe(URL url, NotifyListener listener) {
        this.subscribe(
                new com.alibaba.dubbo.common.DelegateURL(url),
                new com.alibaba.dubbo.registry.NotifyListener.CompatibleNotifyListener(listener));
    }

    /**
     * 相关处理委托给 {@code this.unsubscribe}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.RegistryService#unsubscribe
     */
    @Override
    default void unsubscribe(URL url, NotifyListener listener) {
        this.unsubscribe(
                new com.alibaba.dubbo.common.DelegateURL(url),
                new com.alibaba.dubbo.registry.NotifyListener.CompatibleNotifyListener(listener));
    }

    /**
     * 相关处理委托给 {@code this.lookup}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.RegistryService#lookup
     */
    @Override
    default List<URL> lookup(URL url) {
        return this.lookup(new com.alibaba.dubbo.common.DelegateURL(url)).stream()
                .map(u -> u.getOriginalURL())
                .collect(Collectors.toList());
    }
}
