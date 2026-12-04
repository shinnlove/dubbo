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
package org.apache.dubbo.config.mock;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.url.component.ServiceConfigURL;
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.Registry;

import java.util.ArrayList;
import java.util.List;

import static org.apache.dubbo.common.constants.CommonConstants.METHODS_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.CATEGORY_KEY;

/**
 * 测试使用的 {@code MockRegistry}，以 {@link org.apache.dubbo.registry.Registry} 作为协作契约。
 *
 * TODO Comment of MockRegistry
 */
public class MockRegistry implements Registry {

    /** 由 {@link #subscribe} 更新，{@link #getSubscribedUrl} 读取。 */
    static URL subscribedUrl = new ServiceConfigURL("null", "0.0.0.0", 0);

    /**
     * 读取已订阅URL。
     *
     * @return 已订阅URL
     */
    public static URL getSubscribedUrl() {
        return subscribedUrl;
    }

    /*
     * @see org.apache.dubbo.common.Node#getUrl()
     */
    /**
     * 读取URL。该实现固定返回 {@code null}。
     *
     * @return URL
     */
    public URL getUrl() {
        return null;
    }

    /*
     * @see org.apache.dubbo.common.Node#isAvailable()
     */
    /**
     * 判断可用状态条件是否成立。该实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isAvailable() {
        return true;
    }

    /*
     * @see org.apache.dubbo.common.Node#destroy()
     */
    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void destroy() {}

    /*
     * @see org.apache.dubbo.registry.RegistryService#register(org.apache.dubbo.common.URL)
     */
    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 描述本次注册或订阅对象的 URL
     */
    @Override
    public void register(URL url) {}

    /*
     * @see org.apache.dubbo.registry.RegistryService#unregister(org.apache.dubbo.common.URL)
     */
    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 描述本次注册或订阅对象的 URL
     */
    @Override
    public void unregister(URL url) {}

    /*
     * @see org.apache.dubbo.registry.RegistryService#subscribe(org.apache.dubbo.common.URL, org.apache.dubbo.registry.NotifyListener)
     */
    /**
     * 通过 {@code urls} 追加条目。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     */
    @Override
    public void subscribe(URL url, NotifyListener listener) {
        this.subscribedUrl = url;
        List<URL> urls = new ArrayList<URL>();

        urls.add(url.setProtocol("mockprotocol").removeParameter(CATEGORY_KEY).addParameter(METHODS_KEY, "sayHello"));

        listener.notify(urls);
    }

    /*
     * @see org.apache.dubbo.registry.RegistryService#unsubscribe(org.apache.dubbo.common.URL, org.apache.dubbo.registry.NotifyListener)
     */
    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     */
    @Override
    public void unsubscribe(URL url, NotifyListener listener) {}

    /*
     * @see org.apache.dubbo.registry.RegistryService#lookup(org.apache.dubbo.common.URL)
     */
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
