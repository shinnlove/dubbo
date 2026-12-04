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
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.UrlUtils;

import java.util.List;
import java.util.function.Consumer;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;

/**
 * 服务注册与发现中的包装器。承接 {@link org.apache.dubbo.registry.Registry} 的约定。
 */
public class ListenerRegistryWrapper implements Registry {
    /** 记录 ListenerRegistryWrapper 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ListenerRegistryWrapper.class);

    /** 注册中心。保存 {@link #getRegistry} 返回的值。 */
    private final Registry registry;

    /** 监听器集合。 */
    private final List<RegistryServiceListener> listeners;

    /**
     * 构造时保存注册中心、监听器集合。
     *
     * @param registry 注册中心
     * @param listeners 监听器集合
     */
    public ListenerRegistryWrapper(Registry registry, List<RegistryServiceListener> listeners) {
        this.registry = registry;
        this.listeners = listeners;
    }

    /**
     * 读取URL。结果取自 {@code registry.getUrl()}。
     *
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    public URL getUrl() {
        return registry.getUrl();
    }

    /**
     * 判断可用状态条件是否成立。判定条件为 {@code registry.isAvailable()}。
     *
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return registry.isAvailable();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code registry.destroy()}。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @Override
    public void destroy() {
        registry.destroy();
    }

    /**
     * 内部调用 {@link #listenerEvent}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see org.apache.dubbo.registry.RegistryService#register
     */
    @Override
    public void register(URL url) {
        try {
            if (registry != null) {
                registry.register(url);
            }
        } finally {
            if (!UrlUtils.isConsumer(url)) {
                listenerEvent(serviceListener -> serviceListener.onRegister(url, registry));
            }
        }
    }

    /**
     * 内部调用 {@link #listenerEvent}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see org.apache.dubbo.registry.RegistryService#unregister
     */
    @Override
    public void unregister(URL url) {
        try {
            if (registry != null) {
                registry.unregister(url);
            }
        } finally {
            if (!UrlUtils.isConsumer(url)) {
                listenerEvent(serviceListener -> serviceListener.onUnregister(url, registry));
            }
        }
    }

    /**
     * 内部调用 {@link #listenerEvent}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.RegistryService#subscribe
     */
    @Override
    public void subscribe(URL url, NotifyListener listener) {
        try {
            if (registry != null) {
                registry.subscribe(url, listener);
            }
        } finally {
            listenerEvent(serviceListener -> serviceListener.onSubscribe(url, registry));
        }
    }

    /**
     * 内部调用 {@link #listenerEvent}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.RegistryService#unsubscribe
     */
    @Override
    public void unsubscribe(URL url, NotifyListener listener) {
        try {
            registry.unsubscribe(url, listener);
        } finally {
            listenerEvent(serviceListener -> serviceListener.onUnsubscribe(url, registry));
        }
    }

    /**
     * 判断服务发现组件条件是否成立。判定条件为 {@code registry.isServiceDiscovery()}。
     *
     * @see org.apache.dubbo.registry.Registry#isServiceDiscovery
     */
    @Override
    public boolean isServiceDiscovery() {
        return registry.isServiceDiscovery();
    }

    /**
     * 结果取自 {@code registry.lookup(url)}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.RegistryService#lookup
     */
    @Override
    public List<URL> lookup(URL url) {
        return registry.lookup(url);
    }

    /**
     * 读取注册中心。
     *
     * @return 注册中心
     */
    public Registry getRegistry() {
        return registry;
    }

    /**
     * 相关处理委托给 {@code consumer.accept}。
     *
     * @param consumer 消费者
     */
    private void listenerEvent(Consumer<RegistryServiceListener> consumer) {
        if (CollectionUtils.isNotEmpty(listeners)) {
            RuntimeException exception = null;
            for (RegistryServiceListener listener : listeners) {
                if (listener != null) {
                    try {
                        consumer.accept(listener);
                    } catch (RuntimeException t) {
                        logger.error(INTERNAL_ERROR, "unknown error in registry module", "", t.getMessage(), t);
                        exception = t;
                    }
                }
            }
            if (exception != null) {
                throw exception;
            }
        }
    }
}
