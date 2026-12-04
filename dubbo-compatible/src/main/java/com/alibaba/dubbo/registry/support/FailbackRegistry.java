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

import java.util.List;
import java.util.stream.Collectors;

import com.alibaba.dubbo.common.DelegateURL;
import com.alibaba.dubbo.common.URL;
import com.alibaba.dubbo.registry.NotifyListener;
import com.alibaba.dubbo.registry.Registry;

/**
 * 旧包名下的兼容入口。
 * 对应的新包类型为 {@link org.apache.dubbo.registry.support.FailbackRegistry}。
 *
 * 2019-04-17
 */
@Deprecated
public abstract class FailbackRegistry implements org.apache.dubbo.registry.Registry, Registry {

    /** 由 {@code register} 登记服务的{@code CompatibleFailbackRegistry}。 */
    private CompatibleFailbackRegistry failbackRegistry;

    /**
     * 使用URL 创建 {@code FailbackRegistry}。
     *
     * @param url 本次操作使用的 URL
     */
    public FailbackRegistry(URL url) {
        failbackRegistry = new CompatibleFailbackRegistry(url.getOriginalURL(), this);
    }

    /**
     * 移除失败已注册任务。
     * 具体调用 {@code failbackRegistry.removeFailedRegisteredTask(url.getOriginalURL())}。
     *
     * @param url 本次操作使用的 URL
     */
    public void removeFailedRegisteredTask(URL url) {
        failbackRegistry.removeFailedRegisteredTask(url.getOriginalURL());
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code failbackRegistry.removeFailedUnregisteredTask(url.getOriginalURL())}。
     *
     * @param url 本次操作使用的 URL
     */
    public void removeFailedUnregisteredTask(URL url) {
        failbackRegistry.removeFailedUnregisteredTask(url.getOriginalURL());
    }

    /**
     * 移除失败已订阅任务。相关处理委托给 {@code failbackRegistry.removeFailedSubscribedTask}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    public void removeFailedSubscribedTask(URL url, NotifyListener listener) {
        failbackRegistry.removeFailedSubscribedTask(
                url.getOriginalURL(), new NotifyListener.ReverseCompatibleNotifyListener(listener));
    }

    /**
     * 相关处理委托给 {@code failbackRegistry.removeFailedUnsubscribedTask}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    public void removeFailedUnsubscribedTask(URL url, NotifyListener listener) {
        failbackRegistry.removeFailedUnsubscribedTask(
                url.getOriginalURL(), new NotifyListener.ReverseCompatibleNotifyListener(listener));
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code failbackRegistry.register(url.getOriginalURL())}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see com.alibaba.dubbo.registry.Registry#register(com.alibaba.dubbo.common.URL)
     */
    @Override
    public void register(URL url) {
        failbackRegistry.register(url.getOriginalURL());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code failbackRegistry.unregister(url.getOriginalURL())}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see com.alibaba.dubbo.registry.Registry#unregister(com.alibaba.dubbo.common.URL)
     */
    @Override
    public void unregister(URL url) {
        failbackRegistry.unregister(url.getOriginalURL());
    }

    /**
     * 通过 {@code failbackRegistry} 登记订阅。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see com.alibaba.dubbo.registry.Registry#subscribe(com.alibaba.dubbo.common.URL,com.alibaba.dubbo.registry.NotifyListener)
     */
    @Override
    public void subscribe(URL url, NotifyListener listener) {
        failbackRegistry.subscribe(
                url.getOriginalURL(),
                new com.alibaba.dubbo.registry.NotifyListener.ReverseCompatibleNotifyListener(listener));
    }

    /**
     * 相关处理委托给 {@code failbackRegistry.unsubscribe}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see com.alibaba.dubbo.registry.Registry#unsubscribe(com.alibaba.dubbo.common.URL,com.alibaba.dubbo.registry.NotifyListener)
     */
    @Override
    public void unsubscribe(URL url, NotifyListener listener) {
        failbackRegistry.unsubscribe(
                url.getOriginalURL(),
                new com.alibaba.dubbo.registry.NotifyListener.ReverseCompatibleNotifyListener(listener));
    }

    /**
     * 相关处理委托给 {@code failbackRegistry.notify}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     * @param urls URL集合
     */
    protected void notify(URL url, NotifyListener listener, List<URL> urls) {
        List<org.apache.dubbo.common.URL> urlResult =
                urls.stream().map(URL::getOriginalURL).collect(Collectors.toList());
        failbackRegistry.notify(
                url.getOriginalURL(),
                new com.alibaba.dubbo.registry.NotifyListener.ReverseCompatibleNotifyListener(listener),
                urlResult);
    }

    /**
     * 相关处理委托给 {@code urls.stream}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     * @param urls URL集合
     */
    protected void doNotify(URL url, NotifyListener listener, List<URL> urls) {
        List<org.apache.dubbo.common.URL> urlResult =
                urls.stream().map(URL::getOriginalURL).collect(Collectors.toList());
        failbackRegistry.doNotify(
                url.getOriginalURL(),
                new com.alibaba.dubbo.registry.NotifyListener.ReverseCompatibleNotifyListener(listener),
                urlResult);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code failbackRegistry.recover()}。
     */
    protected void recover() throws Exception {
        failbackRegistry.recover();
    }

    /**
     * 相关处理委托给 {@code failbackRegistry.lookup}。
     *
     * @param url 本次操作使用的 URL
     * @see com.alibaba.dubbo.registry.Registry#lookup(com.alibaba.dubbo.common.URL)
     */
    @Override
    public List<URL> lookup(URL url) {
        return failbackRegistry.lookup(url.getOriginalURL()).stream()
                .map(e -> new DelegateURL(e))
                .collect(Collectors.toList());
    }

    /**
     * 新建并返回 {@code DelegateURL}。读取URL。
     *
     * @see com.alibaba.dubbo.registry.Registry#getUrl
     */
    @Override
    public URL getUrl() {
        return new DelegateURL(failbackRegistry.getUrl());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code failbackRegistry.destroy()}。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @Override
    public void destroy() {
        failbackRegistry.destroy();
    }

    // ==== Template method ====

    /**
     * 实现 {@code doRegister} 时以URL为输入。
     *
     * @param url 本次操作使用的 URL
     */
    public abstract void doRegister(URL url);

    /**
     * 实现 {@code doUnregister} 时以URL为输入。
     *
     * @param url 本次操作使用的 URL
     */
    public abstract void doUnregister(URL url);

    /**
     * 实现 {@code doSubscribe} 时以URL、监听器为输入。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    public abstract void doSubscribe(URL url, NotifyListener listener);

    /**
     * 实现 {@code doUnsubscribe} 时以URL、监听器为输入。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    public abstract void doUnsubscribe(URL url, NotifyListener listener);

    /**
     * 将处理委托给下层对象。具体调用 {@code this.register(new DelegateURL(url))}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see com.alibaba.dubbo.registry.Registry#register(com.alibaba.dubbo.common.URL)
     */
    @Override
    public void register(org.apache.dubbo.common.URL url) {
        this.register(new DelegateURL(url));
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.unregister(new DelegateURL(url))}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see com.alibaba.dubbo.registry.Registry#unregister(com.alibaba.dubbo.common.URL)
     */
    @Override
    public void unregister(org.apache.dubbo.common.URL url) {
        this.unregister(new DelegateURL(url));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.subscribe(new DelegateURL(url), new NotifyListener.CompatibleNotifyListener(listener))}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see com.alibaba.dubbo.registry.Registry#subscribe(com.alibaba.dubbo.common.URL,com.alibaba.dubbo.registry.NotifyListener)
     */
    @Override
    public void subscribe(org.apache.dubbo.common.URL url, org.apache.dubbo.registry.NotifyListener listener) {
        this.subscribe(new DelegateURL(url), new NotifyListener.CompatibleNotifyListener(listener));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.unsubscribe(new DelegateURL(url), new NotifyListener.CompatibleNotifyListener(listener))}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see com.alibaba.dubbo.registry.Registry#unsubscribe(com.alibaba.dubbo.common.URL,com.alibaba.dubbo.registry.NotifyListener)
     */
    @Override
    public void unsubscribe(org.apache.dubbo.common.URL url, org.apache.dubbo.registry.NotifyListener listener) {
        this.unsubscribe(new DelegateURL(url), new NotifyListener.CompatibleNotifyListener(listener));
    }

    /**
     * 结果取自 {@code failbackRegistry.lookup(url)}。
     *
     * @param url 本次操作使用的 URL
     * @see com.alibaba.dubbo.registry.Registry#lookup(com.alibaba.dubbo.common.URL)
     */
    @Override
    public List<org.apache.dubbo.common.URL> lookup(org.apache.dubbo.common.URL url) {
        return failbackRegistry.lookup(url);
    }

    /**
     * 服务注册与发现中的注册中心。
     * 承接 {@link org.apache.dubbo.registry.support.FailbackRegistry} 的约定。
     */
    static class CompatibleFailbackRegistry extends org.apache.dubbo.registry.support.FailbackRegistry {

        /** 在 {@link #doRegister} 中通过 {@code doRegister} 访问的 {@code FailbackRegistry}。 */
        private FailbackRegistry compatibleFailbackRegistry;

        /**
         * 构造时保存{@code compatibleFailbackRegistry}。
         *
         * @param url 本次操作使用的 URL
         */
        public CompatibleFailbackRegistry(
                org.apache.dubbo.common.URL url, FailbackRegistry compatibleFailbackRegistry) {
            super(url);
            this.compatibleFailbackRegistry = compatibleFailbackRegistry;
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code this.compatibleFailbackRegistry.doRegister(new DelegateURL(url))}。
         *
         * @param url 本次操作使用的 URL
         * @see org.apache.dubbo.registry.support.FailbackRegistry#doRegister
         */
        @Override
        public void doRegister(org.apache.dubbo.common.URL url) {
            this.compatibleFailbackRegistry.doRegister(new DelegateURL(url));
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code this.compatibleFailbackRegistry.doUnregister(new DelegateURL(url))}。
         *
         * @param url 本次操作使用的 URL
         * @see org.apache.dubbo.registry.support.FailbackRegistry#doUnregister
         */
        @Override
        public void doUnregister(org.apache.dubbo.common.URL url) {
            this.compatibleFailbackRegistry.doUnregister(new DelegateURL(url));
        }

        /**
         * 相关处理委托给 {@code this.compatibleFailbackRegistry.doSubscribe}。
         *
         * @param url 本次操作使用的 URL
         * @param listener 监听器
         * @see org.apache.dubbo.registry.support.FailbackRegistry#doSubscribe
         */
        @Override
        public void doSubscribe(org.apache.dubbo.common.URL url, org.apache.dubbo.registry.NotifyListener listener) {
            this.compatibleFailbackRegistry.doSubscribe(
                    new DelegateURL(url), new NotifyListener.CompatibleNotifyListener(listener));
        }

        /**
         * 相关处理委托给 {@code this.compatibleFailbackRegistry.doUnsubscribe}。
         *
         * @param url 本次操作使用的 URL
         * @param listener 监听器
         * @see org.apache.dubbo.registry.support.FailbackRegistry#doUnsubscribe
         */
        @Override
        public void doUnsubscribe(org.apache.dubbo.common.URL url, org.apache.dubbo.registry.NotifyListener listener) {
            this.compatibleFailbackRegistry.doUnsubscribe(
                    new DelegateURL(url), new NotifyListener.CompatibleNotifyListener(listener));
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code super.notify(url, listener, urls)}。
         *
         * @param url 本次操作使用的 URL
         * @param listener 监听器
         * @param urls URL集合
         * @see org.apache.dubbo.registry.support.FailbackRegistry#notify
         */
        @Override
        public void notify(
                org.apache.dubbo.common.URL url,
                org.apache.dubbo.registry.NotifyListener listener,
                List<org.apache.dubbo.common.URL> urls) {
            super.notify(url, listener, urls);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code super.doNotify(url, listener, urls)}。
         *
         * @param url 本次操作使用的 URL
         * @param listener 监听器
         * @param urls URL集合
         * @see org.apache.dubbo.registry.support.FailbackRegistry#doNotify
         */
        @Override
        public void doNotify(
                org.apache.dubbo.common.URL url,
                org.apache.dubbo.registry.NotifyListener listener,
                List<org.apache.dubbo.common.URL> urls) {
            super.doNotify(url, listener, urls);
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
         * 将处理委托给下层对象。具体调用 {@code super.recover()}。
         *
         * @see org.apache.dubbo.registry.support.FailbackRegistry#recover
         */
        @Override
        public void recover() throws Exception {
            super.recover();
        }
    }
}
