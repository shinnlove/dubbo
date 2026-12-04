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
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.Registry;

import java.util.ArrayList;
import java.util.List;

/**
 * 测试使用的 {@code MockRegistry}，以 {@link org.apache.dubbo.registry.Registry} 作为协作契约。
 */
public class MockRegistry implements Registry {

    /** 保存 {@link #getUrl} 返回的值。 */
    private URL url;

    /** 保存 {@link #getRegistered} 返回的值。 */
    private List<URL> registered = new ArrayList<URL>();

    /** 保存 {@link #getSubscribered} 返回的值。 */
    private List<URL> subscribered = new ArrayList<URL>();

    /**
     * 构造时保存URL。
     *
     * @param url 本次操作使用的 URL
     */
    public MockRegistry(URL url) {
        if (url == null) {
            throw new NullPointerException();
        }
        this.url = url;
    }

    /**
     * 读取已注册。
     *
     * @return 已注册
     */
    public List<URL> getRegistered() {
        return registered;
    }

    /**
     * 返回字段 {@code subscribered}。
     */
    public List<URL> getSubscribered() {
        return subscribered;
    }

    /**
     * 读取URL。
     *
     * @return URL
     */
    public URL getUrl() {
        return url;
    }

    /**
     * 判断可用状态条件是否成立。该实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isAvailable() {
        return true;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void destroy() {}

    /**
     * 将处理委托给下层对象。具体调用 {@code registered.add(url)}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     */
    @Override
    public void register(URL url) {
        registered.add(url);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code registered.remove(url)}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     */
    @Override
    public void unregister(URL url) {
        registered.remove(url);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code subscribered.add(url)}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     */
    @Override
    public void subscribe(URL url, NotifyListener listener) {
        subscribered.add(url);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code subscribered.remove(url)}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     */
    @Override
    public void unsubscribe(URL url, NotifyListener listener) {
        subscribered.remove(url);
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param url 本次操作使用的 URL
     */
    @Override
    public List<URL> lookup(URL url) {
        return null;
    }
}
