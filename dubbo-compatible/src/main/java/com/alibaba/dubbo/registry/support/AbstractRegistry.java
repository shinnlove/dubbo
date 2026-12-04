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
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.Registry;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 旧包名下的兼容入口。
 * 对应的新包类型为 {@link org.apache.dubbo.registry.support.AbstractRegistry}。
 *
 * 2019-04-16
 */
@Deprecated
public abstract class AbstractRegistry implements Registry {

    /** 抽象注册中心。 */
    private CompatibleAbstractRegistry abstractRegistry;

    /**
     * 使用URL 创建 {@code AbstractRegistry}。
     *
     * @param url 本次操作使用的 URL
     */
    public AbstractRegistry(com.alibaba.dubbo.common.URL url) {
        abstractRegistry = new CompatibleAbstractRegistry(url.getOriginalURL());
    }

    /**
     * 新建并返回 {@code com.alibaba.dubbo.common.DelegateURL}。读取URL。
     *
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    public com.alibaba.dubbo.common.URL getUrl() {
        return new com.alibaba.dubbo.common.DelegateURL(abstractRegistry.getUrl());
    }

    /**
     * 设置URL。具体调用 {@code abstractRegistry.setUrl(url.getOriginalURL())}。
     *
     * @param url 本次操作使用的 URL
     */
    protected void setUrl(com.alibaba.dubbo.common.URL url) {
        abstractRegistry.setUrl(url.getOriginalURL());
    }

    /**
     * 读取已注册。相关处理委托给 {@code abstractRegistry.getRegistered}。
     *
     * @return 已注册
     */
    public Set<com.alibaba.dubbo.common.URL> getRegistered() {
        return abstractRegistry.getRegistered().stream()
                .map(url -> new com.alibaba.dubbo.common.DelegateURL(url))
                .collect(Collectors.toSet());
    }

    /**
     * 读取已订阅。相关处理委托给 {@code abstractRegistry.getSubscribed}。
     *
     * @return 已订阅
     */
    public Map<com.alibaba.dubbo.common.URL, Set<com.alibaba.dubbo.registry.NotifyListener>> getSubscribed() {
        return abstractRegistry.getSubscribed().entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> new com.alibaba.dubbo.common.DelegateURL(entry.getKey()),
                        entry -> convertToNotifyListeners(entry.getValue())));
    }

    /**
     * 相关处理委托给 {@code abstractRegistry.getNotified}。
     */
    public Map<com.alibaba.dubbo.common.URL, Map<String, List<com.alibaba.dubbo.common.URL>>> getNotified() {
        return abstractRegistry.getNotified().entrySet().stream()
                .collect(Collectors.toMap(entry -> new com.alibaba.dubbo.common.DelegateURL(entry.getKey()), entry -> {
                    return entry.getValue().entrySet().stream().collect(Collectors.toMap(e -> e.getKey(), e -> {
                        return e.getValue().stream()
                                .map(url -> new com.alibaba.dubbo.common.DelegateURL(url))
                                .collect(Collectors.toList());
                    }));
                }));
    }

    /**
     * 读取缓存URL集合。相关处理委托给 {@code abstractRegistry.lookup}。
     *
     * @param url 本次操作使用的 URL
     * @return 缓存URL集合
     */
    public List<com.alibaba.dubbo.common.URL> getCacheUrls(com.alibaba.dubbo.common.URL url) {
        return abstractRegistry.lookup(url.getOriginalURL()).stream()
                .map(tmpUrl -> new com.alibaba.dubbo.common.DelegateURL(tmpUrl))
                .collect(Collectors.toList());
    }

    /**
     * 相关处理委托给 {@code abstractRegistry.lookup}。
     *
     * @param url 本次操作使用的 URL
     */
    public List<com.alibaba.dubbo.common.URL> lookup(com.alibaba.dubbo.common.URL url) {
        return abstractRegistry.lookup(url.getOriginalURL()).stream()
                .map(tmpUrl -> new com.alibaba.dubbo.common.DelegateURL(tmpUrl))
                .collect(Collectors.toList());
    }

    /**
     * 相关处理委托给 {@code abstractRegistry.notify}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     * @param urls URL集合
     */
    protected void notify(
            com.alibaba.dubbo.common.URL url,
            com.alibaba.dubbo.registry.NotifyListener listener,
            List<com.alibaba.dubbo.common.URL> urls) {
        abstractRegistry.notify(
                url.getOriginalURL(),
                new com.alibaba.dubbo.registry.NotifyListener.ReverseCompatibleNotifyListener(listener),
                urls.stream().map(tmpUrl -> tmpUrl.getOriginalURL()).collect(Collectors.toList()));
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code abstractRegistry.register(url.getOriginalURL())}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     */
    public void register(com.alibaba.dubbo.common.URL url) {
        abstractRegistry.register(url.getOriginalURL());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code abstractRegistry.unregister(url.getOriginalURL())}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     */
    public void unregister(com.alibaba.dubbo.common.URL url) {
        abstractRegistry.unregister(url.getOriginalURL());
    }

    /**
     * 通过 {@code abstractRegistry} 登记订阅。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     */
    public void subscribe(com.alibaba.dubbo.common.URL url, com.alibaba.dubbo.registry.NotifyListener listener) {
        abstractRegistry.subscribe(
                url.getOriginalURL(),
                new com.alibaba.dubbo.registry.NotifyListener.ReverseCompatibleNotifyListener(listener));
    }

    /**
     * 相关处理委托给 {@code abstractRegistry.unsubscribe}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     */
    public void unsubscribe(com.alibaba.dubbo.common.URL url, com.alibaba.dubbo.registry.NotifyListener listener) {
        abstractRegistry.unsubscribe(
                url.getOriginalURL(),
                new com.alibaba.dubbo.registry.NotifyListener.ReverseCompatibleNotifyListener(listener));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.register(new com.alibaba.dubbo.common.DelegateURL(url))}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see org.apache.dubbo.registry.RegistryService#register
     */
    @Override
    public void register(URL url) {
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
    public void unregister(URL url) {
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
    public void subscribe(URL url, NotifyListener listener) {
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
    public void unsubscribe(URL url, NotifyListener listener) {
        this.unsubscribe(
                new com.alibaba.dubbo.common.DelegateURL(url),
                new com.alibaba.dubbo.registry.NotifyListener.CompatibleNotifyListener(listener));
    }

    /**
     * 相关处理委托给 {@code notifyListeners.stream}。
     */
    final Set<com.alibaba.dubbo.registry.NotifyListener> convertToNotifyListeners(Set<NotifyListener> notifyListeners) {
        return notifyListeners.stream()
                .map(listener -> new com.alibaba.dubbo.registry.NotifyListener.CompatibleNotifyListener(listener))
                .collect(Collectors.toSet());
    }

    /**
     * 服务注册与发现中的注册中心。
     * 承接 {@link org.apache.dubbo.registry.support.AbstractRegistry} 的约定。
     */
    static class CompatibleAbstractRegistry extends org.apache.dubbo.registry.support.AbstractRegistry {
        /**
         * 将 {@code url} 传给父类构造器。
         *
         * @param url 本次操作使用的 URL
         */
        public CompatibleAbstractRegistry(URL url) {
            super(url);
        }

        /**
         * 判断可用状态条件是否成立。该实现固定返回 {@code false}。
         *
         * @see org.apache.dubbo.common.Node#isAvailable
         */
        @Override
        public boolean isAvailable() {
            return false;
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code super.notify(url, listener, urls)}。
         *
         * @param url 本次操作使用的 URL
         * @param listener 监听器
         * @param urls URL集合
         * @see org.apache.dubbo.registry.support.AbstractRegistry#notify(org.apache.dubbo.common.URL,org.apache.dubbo.registry.NotifyListener,java.util.List)
         */
        @Override
        public void notify(URL url, NotifyListener listener, List<URL> urls) {
            super.notify(url, listener, urls);
        }

        /**
         * 设置URL。具体调用 {@code super.setUrl(url)}。
         *
         * @param url 本次操作使用的 URL
         * @see org.apache.dubbo.registry.support.AbstractRegistry#setUrl
         */
        @Override
        public void setUrl(URL url) {
            super.setUrl(url);
        }
    }
}
