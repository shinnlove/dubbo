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
import org.apache.dubbo.common.url.component.ServiceAddressURL;
import org.apache.dubbo.common.url.component.URLAddress;
import org.apache.dubbo.common.url.component.URLParam;
import org.apache.dubbo.common.utils.UrlUtils;
import org.apache.dubbo.registry.support.CacheableFailbackRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;

/**
 * 测试使用的 {@code MockCacheableRegistryImpl}，以 {@link org.apache.dubbo.registry.support.CacheableFailbackRegistry} 作为协作契约。
 */
public class MockCacheableRegistryImpl extends CacheableFailbackRegistry {

    /** 保存 {@link #getChildren} 返回的值。 */
    private final List<String> children = new ArrayList<>();

    /** 由 {@link #doSubscribe} 更新的状态。 */
    NotifyListener listener;

    /**
     * 将 {@code url} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     */
    public MockCacheableRegistryImpl(URL url) {
        super(url);
    }

    /**
     * 读取延迟。该实现固定返回 {@code 0}。
     *
     * @return 延迟
     */
    @Override
    public int getDelay() {
        return 0;
    }

    /**
     * 判断匹配条件是否成立。判定条件为 {@code UrlUtils.isMatch(subscribeUrl, providerUrl)}。
     *
     * @param subscribeUrl 订阅URL
     * @param providerUrl 提供者URL
     * @return 条件是否成立
     */
    @Override
    protected boolean isMatch(URL subscribeUrl, URL providerUrl) {
        return UrlUtils.isMatch(subscribeUrl, providerUrl);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 本次操作使用的 URL
     */
    @Override
    public void doRegister(URL url) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 本次操作使用的 URL
     */
    @Override
    public void doUnregister(URL url) {}

    /**
     * 相关处理委托给 {@code listener.notify}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    @Override
    public void doSubscribe(URL url, NotifyListener listener) {
        List<URL> res = toUrlsWithoutEmpty(url, children);
        Semaphore semaphore = getSemaphore();
        while (semaphore.availablePermits() != 1) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                // ignore
            }
        }
        listener.notify(res);
        this.listener = listener;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code super.doUnsubscribe(url, listener)}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    @Override
    public void doUnsubscribe(URL url, NotifyListener listener) {
        super.doUnsubscribe(url, listener);
    }

    /**
     * 判断可用状态条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isAvailable() {
        return false;
    }

    /**
     * 添加子节点。具体调用 {@code children.add(URL.encode(url.toFullString()))}。
     *
     * @param url 本次操作使用的 URL
     */
    public void addChildren(URL url) {
        children.add(URL.encode(url.toFullString()));
    }

    /**
     * 移除子节点。通过 {@code children} 移除相应条目。
     *
     * @param url 本次操作使用的 URL
     */
    public void removeChildren(URL url) {
        children.remove(URL.encode(url.toFullString()));
        if (listener != null) {
            listener.notify(toUrlsWithEmpty(getUrl(), "providers", children));
        }
    }

    /**
     * 读取子节点。
     *
     * @return 子节点
     */
    public List<String> getChildren() {
        return children;
    }

    /**
     * 清除子节点。执行期间清空 {@code children}。
     */
    public void clearChildren() {
        children.clear();
        if (listener != null) {
            listener.notify(toUrlsWithEmpty(getUrl(), "providers", children));
        }
    }

    /**
     * 读取字符串URL集合。
     *
     * @return 字符串URL集合
     */
    public Map<URL, Map<String, ServiceAddressURL>> getStringUrls() {
        return stringUrls;
    }

    /**
     * 读取字符串地址。
     *
     * @return 字符串地址
     */
    public Map<String, URLAddress> getStringAddress() {
        return stringAddress;
    }

    /**
     * 读取字符串参数。
     *
     * @return 字符串参数
     */
    public Map<String, URLParam> getStringParam() {
        return stringParam;
    }
}
