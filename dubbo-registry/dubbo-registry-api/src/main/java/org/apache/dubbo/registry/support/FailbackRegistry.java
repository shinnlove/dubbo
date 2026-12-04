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
package org.apache.dubbo.registry.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.timer.HashedWheelTimer;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.ProviderFirstParams;
import org.apache.dubbo.registry.retry.FailedRegisteredTask;
import org.apache.dubbo.registry.retry.FailedSubscribedTask;
import org.apache.dubbo.registry.retry.FailedUnregisteredTask;
import org.apache.dubbo.registry.retry.FailedUnsubscribedTask;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;

import static org.apache.dubbo.common.constants.CommonConstants.IS_EXTRA;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_FAILED_NOTIFY_EVENT;
import static org.apache.dubbo.registry.Constants.DEFAULT_REGISTRY_RETRY_PERIOD;
import static org.apache.dubbo.registry.Constants.REGISTRY_RETRY_PERIOD_KEY;

/**
 * 为注册中心操作管理失败任务与重试。是否启动即报错取决于操作及检查配置。
 * 这里的重试属于注册或订阅操作，业务 RPC 重试见 {@link org.apache.dubbo.rpc.cluster.support.FailoverClusterInvoker}。
 *
 * A template implementation of registry service that provides auto-retry ability.
 * (SPI, Prototype, ThreadSafe)
 */
public abstract class FailbackRegistry extends AbstractRegistry {

    /*  retry task map */

    /** 失败已注册的索引，映射类型为 {@code ConcurrentMap<URL, FailedRegisteredTask>}。 */
    private final ConcurrentMap<URL, FailedRegisteredTask> failedRegistered = new ConcurrentHashMap<>();

    /** {@code failedUnregistered}的索引，映射类型为 {@code ConcurrentMap<URL, FailedUnregisteredTask>}。 */
    private final ConcurrentMap<URL, FailedUnregisteredTask> failedUnregistered = new ConcurrentHashMap<>();

    /** 失败已订阅的索引，映射类型为 {@code ConcurrentMap<Holder, FailedSubscribedTask>}。 */
    private final ConcurrentMap<Holder, FailedSubscribedTask> failedSubscribed = new ConcurrentHashMap<>();

    /** {@code failedUnsubscribed}的索引，映射类型为 {@code ConcurrentMap<Holder, FailedUnsubscribedTask>}。 */
    private final ConcurrentMap<Holder, FailedUnsubscribedTask> failedUnsubscribed = new ConcurrentHashMap<>();

    /**
     * The time in milliseconds the retryExecutor will wait
     */
    private final int retryPeriod;

    // Timer for failure retry, regular check if there is a request for failure, and if there is, an unlimited retry
    /** 重试定时器。 */
    private final HashedWheelTimer retryTimer;

    /**
     * 使用URL 创建 {@code FailbackRegistry}。
     *
     * @param url 本次操作使用的 URL
     */
    public FailbackRegistry(URL url) {
        super(url);
        this.retryPeriod = url.getParameter(REGISTRY_RETRY_PERIOD_KEY, DEFAULT_REGISTRY_RETRY_PERIOD);

        // since the retry task will not be very much. 128 ticks is enough.
        retryTimer = new HashedWheelTimer(
                new NamedThreadFactory("DubboRegistryRetryTimer", true), retryPeriod, TimeUnit.MILLISECONDS, 128);
    }

    /**
     * 移除失败已注册任务。具体调用 {@code failedRegistered.remove(url)}。
     *
     * @param url 本次操作使用的 URL
     */
    public void removeFailedRegisteredTask(URL url) {
        failedRegistered.remove(url);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code failedUnregistered.remove(url)}。
     *
     * @param url 本次操作使用的 URL
     */
    public void removeFailedUnregisteredTask(URL url) {
        failedUnregistered.remove(url);
    }

    /**
     * 移除失败已订阅任务。通过 {@code failedSubscribed} 移除相应条目。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    public void removeFailedSubscribedTask(URL url, NotifyListener listener) {
        Holder h = new Holder(url, listener);
        failedSubscribed.remove(h);
    }

    /**
     * 通过 {@code failedUnsubscribed} 移除相应条目。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    public void removeFailedUnsubscribedTask(URL url, NotifyListener listener) {
        Holder h = new Holder(url, listener);
        failedUnsubscribed.remove(h);
    }

    /**
     * 添加失败已注册。{@code oldOne}有值时直接结束处理。
     *
     * @param url 本次操作使用的 URL
     */
    private void addFailedRegistered(URL url) {
        FailedRegisteredTask oldOne = failedRegistered.get(url);
        if (oldOne != null) {
            return;
        }
        FailedRegisteredTask newTask = new FailedRegisteredTask(url, this);
        oldOne = failedRegistered.putIfAbsent(url, newTask);
        if (oldOne == null) {
            // never has a retry task. then start a new task for retry.
            retryTimer.newTimeout(newTask, retryPeriod, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 移除失败已注册。通过 {@code failedRegistered} 移除相应条目。
     *
     * @param url 本次操作使用的 URL
     */
    private void removeFailedRegistered(URL url) {
        FailedRegisteredTask f = failedRegistered.remove(url);
        if (f != null) {
            f.cancel();
        }
    }

    /**
     * {@code oldOne}有值时直接结束处理。通过 {@code failedUnregistered} 保留先前已登记的值。
     *
     * @param url 本次操作使用的 URL
     */
    private void addFailedUnregistered(URL url) {
        FailedUnregisteredTask oldOne = failedUnregistered.get(url);
        if (oldOne != null) {
            return;
        }
        FailedUnregisteredTask newTask = new FailedUnregisteredTask(url, this);
        oldOne = failedUnregistered.putIfAbsent(url, newTask);
        if (oldOne == null) {
            // never has a retry task. then start a new task for retry.
            retryTimer.newTimeout(newTask, retryPeriod, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 通过 {@code failedUnregistered} 移除相应条目。
     *
     * @param url 本次操作使用的 URL
     */
    private void removeFailedUnregistered(URL url) {
        FailedUnregisteredTask f = failedUnregistered.remove(url);
        if (f != null) {
            f.cancel();
        }
    }

    /**
     * 添加失败已订阅。{@code oldOne}有值时直接结束处理。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    protected void addFailedSubscribed(URL url, NotifyListener listener) {
        Holder h = new Holder(url, listener);
        FailedSubscribedTask oldOne = failedSubscribed.get(h);
        if (oldOne != null) {
            return;
        }
        FailedSubscribedTask newTask = new FailedSubscribedTask(url, this, listener);
        oldOne = failedSubscribed.putIfAbsent(h, newTask);
        if (oldOne == null) {
            // never has a retry task. then start a new task for retry.
            retryTimer.newTimeout(newTask, retryPeriod, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 移除失败已订阅。内部调用 {@link #removeFailedUnsubscribed}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    public void removeFailedSubscribed(URL url, NotifyListener listener) {
        Holder h = new Holder(url, listener);
        FailedSubscribedTask f = failedSubscribed.remove(h);
        if (f != null) {
            f.cancel();
        }
        removeFailedUnsubscribed(url, listener);
    }

    /**
     * {@code oldOne}有值时直接结束处理。通过 {@code failedUnsubscribed} 保留先前已登记的值。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    private void addFailedUnsubscribed(URL url, NotifyListener listener) {
        Holder h = new Holder(url, listener);
        FailedUnsubscribedTask oldOne = failedUnsubscribed.get(h);
        if (oldOne != null) {
            return;
        }
        FailedUnsubscribedTask newTask = new FailedUnsubscribedTask(url, this, listener);
        oldOne = failedUnsubscribed.putIfAbsent(h, newTask);
        if (oldOne == null) {
            // never has a retry task. then start a new task for retry.
            retryTimer.newTimeout(newTask, retryPeriod, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 通过 {@code failedUnsubscribed} 移除相应条目。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     */
    private void removeFailedUnsubscribed(URL url, NotifyListener listener) {
        Holder h = new Holder(url, listener);
        FailedUnsubscribedTask f = failedUnsubscribed.remove(h);
        if (f != null) {
            f.cancel();
        }
    }

    /**
     * {@code CollectionUtils.isEmpty(providerFirstParams)} 成立时返回 {@code consumer}。
     * 相关处理委托给 {@code consumer.removeParameters}。
     *
     * @param consumer 消费者
     * @return 本次操作得到的 URL
     */
    protected URL removeParamsFromConsumer(URL consumer) {
        Set<ProviderFirstParams> providerFirstParams = consumer.getOrDefaultApplicationModel()
                .getExtensionLoader(ProviderFirstParams.class)
                .getSupportedExtensionInstances();
        if (CollectionUtils.isEmpty(providerFirstParams)) {
            return consumer;
        }

        for (ProviderFirstParams paramsFilter : providerFirstParams) {
            consumer = consumer.removeParameters(paramsFilter.params());
        }
        return consumer;
    }

    /**
     * 读取失败已注册。
     *
     * @return 失败已注册
     */
    ConcurrentMap<URL, FailedRegisteredTask> getFailedRegistered() {
        return failedRegistered;
    }

    /**
     * 返回字段 {@code failedUnregistered}。
     */
    ConcurrentMap<URL, FailedUnregisteredTask> getFailedUnregistered() {
        return failedUnregistered;
    }

    /**
     * 读取失败已订阅。
     *
     * @return 失败已订阅
     */
    ConcurrentMap<Holder, FailedSubscribedTask> getFailedSubscribed() {
        return failedSubscribed;
    }

    /**
     * 返回字段 {@code failedUnsubscribed}。
     */
    ConcurrentMap<Holder, FailedUnsubscribedTask> getFailedUnsubscribed() {
        return failedUnsubscribed;
    }

    /**
     * {@code !shouldRegister(url)} 成立时直接结束处理。
     * 其中判断是否应注册的步骤交给 {@link #shouldRegister}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see org.apache.dubbo.registry.support.AbstractRegistry#register
     */
    @Override
    public void register(URL url) {
        if (!shouldRegister(url)) {
            return;
        }
        super.register(url);
        removeFailedRegistered(url);
        removeFailedUnregistered(url);
        try {
            // Sending a registration request to the server side
            doRegister(url);
            RegistryDiagnostics.record(
                    getUrl(), url, "registry.register", "success", "", RpcDiagnostics.fields("remoteAccepted", true));
        } catch (Exception e) {
            RegistryDiagnostics.record(
                    getUrl(),
                    url,
                    "registry.register",
                    "failure",
                    "REGISTRY_UNAVAILABLE",
                    RpcDiagnostics.fields(
                            "remoteAccepted",
                            false,
                            "exceptionType",
                            e.getClass().getName()));
            Throwable t = e;

            // If the startup detection is opened, the Exception is thrown directly.
            boolean check = getUrl().getParameter(Constants.CHECK_KEY, true)
                    && url.getParameter(Constants.CHECK_KEY, true)
                    && (url.getPort() != 0);
            boolean skipFailback = t instanceof SkipFailbackWrapperException;
            if (check || skipFailback) {
                if (skipFailback) {
                    t = t.getCause();
                }
                throw new IllegalStateException(
                        "Failed to register " + url + " to registry " + getUrl().getAddress() + ", cause: "
                                + t.getMessage(),
                        t);
            } else {
                logger.error(
                        INTERNAL_ERROR,
                        "unknown error in registry module",
                        "",
                        "Failed to register " + url + ", waiting for retry, cause: " + t.getMessage(),
                        t);
            }

            // Record a failed registration request to a failed list, retry regularly
            addFailedRegistered(url);
        }
    }

    /**
     * 判断是否应注册。
     * {@code providerURL.getParameter(IS_EXTRA, false)} 成立时返回 {@code false}。
     *
     * @param providerURL 提供者URL
     * @return 条件是否成立
     */
    protected boolean shouldRegister(URL providerURL) {
        // extra protocol url must not be registered for interface based service discovery
        if (providerURL.getParameter(IS_EXTRA, false)) {
            return false;
        }
        if (!acceptable(providerURL)) {
            logger.info("URL " + providerURL + " will not be registered to Registry. Registry " + this.getUrl()
                    + " does not accept service of this protocol type.");
            return false;
        }
        return true;
    }

    /**
     * 其中移除失败已注册的步骤交给 {@link #removeFailedRegistered}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.Registry#reExportRegister
     */
    @Override
    public void reExportRegister(URL url) {
        if (!acceptable(url)) {
            logger.info("URL " + url + " will not be registered to Registry. Registry " + url
                    + " does not accept service of this protocol type.");
            return;
        }
        super.register(url);
        removeFailedRegistered(url);
        removeFailedUnregistered(url);
        try {
            // Sending a registration request to the server side
            doRegister(url);
        } catch (Exception e) {
            if (!(e instanceof SkipFailbackWrapperException)) {
                throw new IllegalStateException(
                        "Failed to register (re-export) " + url + " to registry " + getUrl().getAddress() + ", cause: "
                                + e.getMessage(),
                        e);
            }
        }
    }

    /**
     * 其中移除失败已注册的步骤交给 {@link #removeFailedRegistered}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see org.apache.dubbo.registry.support.AbstractRegistry#unregister
     */
    @Override
    public void unregister(URL url) {
        super.unregister(url);
        removeFailedRegistered(url);
        removeFailedUnregistered(url);
        try {
            // Sending a cancellation request to the server side
            doUnregister(url);
        } catch (Exception e) {
            Throwable t = e;

            // If the startup detection is opened, the Exception is thrown directly.
            boolean check = getUrl().getParameter(Constants.CHECK_KEY, true)
                    && url.getParameter(Constants.CHECK_KEY, true)
                    && (url.getPort() != 0);
            boolean skipFailback = t instanceof SkipFailbackWrapperException;
            if (check || skipFailback) {
                if (skipFailback) {
                    t = t.getCause();
                }
                throw new IllegalStateException(
                        "Failed to unregister " + url + " to registry " + getUrl().getAddress() + ", cause: "
                                + t.getMessage(),
                        t);
            } else {
                logger.error(
                        INTERNAL_ERROR,
                        "unknown error in registry module",
                        "",
                        "Failed to unregister " + url + ", waiting for retry, cause: " + t.getMessage(),
                        t);
            }

            // Record a failed registration request to a failed list, retry regularly
            addFailedUnregistered(url);
        }
    }

    /**
     * 其中移除失败已注册的步骤交给 {@link #removeFailedRegistered}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.Registry#reExportUnregister
     */
    @Override
    public void reExportUnregister(URL url) {
        super.unregister(url);
        removeFailedRegistered(url);
        removeFailedUnregistered(url);
        try {
            // Sending a cancellation request to the server side
            doUnregister(url);
        } catch (Exception e) {
            if (!(e instanceof SkipFailbackWrapperException)) {
                throw new IllegalStateException(
                        "Failed to unregister(re-export) " + url + " to registry " + getUrl().getAddress() + ", cause: "
                                + e.getMessage(),
                        e);
            }
        }
    }

    /**
     * 其中移除失败已订阅的步骤交给 {@link #removeFailedSubscribed}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.support.AbstractRegistry#subscribe
     */
    @Override
    public void subscribe(URL url, NotifyListener listener) {
        super.subscribe(url, listener);
        removeFailedSubscribed(url, listener);
        try {
            // Sending a subscription request to the server side
            doSubscribe(url, listener);
            RegistryDiagnostics.record(
                    getUrl(), url, "registry.subscribe", "success", "", RpcDiagnostics.fields("remoteAccepted", true));
        } catch (Exception e) {
            RegistryDiagnostics.record(
                    getUrl(),
                    url,
                    "registry.subscribe",
                    "failure",
                    "REGISTRY_UNAVAILABLE",
                    RpcDiagnostics.fields(
                            "remoteAccepted",
                            false,
                            "exceptionType",
                            e.getClass().getName()));
            Throwable t = e;

            List<URL> urls = getCacheUrls(url);
            if (CollectionUtils.isNotEmpty(urls)) {
                notify(url, listener, urls);
                RegistryDiagnostics.record(
                        getUrl(),
                        url,
                        "registry.cache",
                        "fallback",
                        "REGISTRY_UNAVAILABLE",
                        RpcDiagnostics.fields("cachedAddresses", urls.size(), "source", "local-cache"));
                logger.error(
                        REGISTRY_FAILED_NOTIFY_EVENT,
                        "",
                        "",
                        "Failed to subscribe " + url + ", Using cached list: " + urls + " from cache file: "
                                + getCacheFile().getName() + ", cause: " + t.getMessage(),
                        t);
            } else {
                // If the startup detection is opened, the Exception is thrown directly.
                boolean check =
                        getUrl().getParameter(Constants.CHECK_KEY, true) && url.getParameter(Constants.CHECK_KEY, true);
                boolean skipFailback = t instanceof SkipFailbackWrapperException;
                if (check || skipFailback) {
                    if (skipFailback) {
                        t = t.getCause();
                    }
                    throw new IllegalStateException("Failed to subscribe " + url + ", cause: " + t.getMessage(), t);
                } else {
                    logger.error(
                            REGISTRY_FAILED_NOTIFY_EVENT,
                            "",
                            "",
                            "Failed to subscribe " + url + ", waiting for retry, cause: " + t.getMessage(),
                            t);
                }
            }

            // Record a failed registration request to a failed list, retry regularly
            addFailedSubscribed(url, listener);
        }
    }

    /**
     * 其中移除失败已订阅的步骤交给 {@link #removeFailedSubscribed}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.support.AbstractRegistry#unsubscribe
     */
    @Override
    public void unsubscribe(URL url, NotifyListener listener) {
        super.unsubscribe(url, listener);
        removeFailedSubscribed(url, listener);
        try {
            // Sending a canceling subscription request to the server side
            doUnsubscribe(url, listener);
        } catch (Exception e) {
            Throwable t = e;

            // If the startup detection is opened, the Exception is thrown directly.
            boolean check =
                    getUrl().getParameter(Constants.CHECK_KEY, true) && url.getParameter(Constants.CHECK_KEY, true);
            boolean skipFailback = t instanceof SkipFailbackWrapperException;
            if (check || skipFailback) {
                if (skipFailback) {
                    t = t.getCause();
                }
                throw new IllegalStateException(
                        "Failed to unsubscribe " + url + " to registry " + getUrl().getAddress() + ", cause: "
                                + t.getMessage(),
                        t);
            } else {
                logger.error(
                        REGISTRY_FAILED_NOTIFY_EVENT,
                        "",
                        "",
                        "Failed to unsubscribe " + url + ", waiting for retry, cause: " + t.getMessage(),
                        t);
            }

            // Record a failed registration request to a failed list, retry regularly
            addFailedUnsubscribed(url, listener);
        }
    }

    /**
     * URL为空时抛出 {@code IllegalArgumentException}。内部调用 {@link #doNotify}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     * @param urls URL集合
     * @see org.apache.dubbo.registry.support.AbstractRegistry#notify(org.apache.dubbo.common.URL,org.apache.dubbo.registry.NotifyListener,java.util.List)
     */
    @Override
    protected void notify(URL url, NotifyListener listener, List<URL> urls) {
        if (url == null) {
            throw new IllegalArgumentException("notify url == null");
        }
        if (listener == null) {
            throw new IllegalArgumentException("notify listener == null");
        }
        try {
            doNotify(url, listener, urls);
        } catch (Exception t) {
            // Record a failed registration request to a failed list
            logger.error(
                    REGISTRY_FAILED_NOTIFY_EVENT,
                    "",
                    "",
                    "Failed to notify addresses for subscribe " + url + ", cause: " + t.getMessage(),
                    t);
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code super.notify(url, listener, urls)}。
     *
     * @param url 本次操作使用的 URL
     * @param listener 监听器
     * @param urls URL集合
     */
    protected void doNotify(URL url, NotifyListener listener, List<URL> urls) {
        super.notify(url, listener, urls);
    }

    /**
     * 其中移除失败已注册的步骤交给 {@link #removeFailedRegistered}。
     *
     * @see org.apache.dubbo.registry.support.AbstractRegistry#recover
     */
    @Override
    protected void recover() throws Exception {
        // register
        Set<URL> recoverRegistered = new HashSet<>(getRegistered());
        if (!recoverRegistered.isEmpty()) {
            if (logger.isInfoEnabled()) {
                logger.info("Recover register url " + recoverRegistered);
            }
            for (URL url : recoverRegistered) {
                // remove fail registry or unRegistry task first.
                removeFailedRegistered(url);
                removeFailedUnregistered(url);
                addFailedRegistered(url);
            }
        }
        // subscribe
        Map<URL, Set<NotifyListener>> recoverSubscribed = new HashMap<>(getSubscribed());
        if (!recoverSubscribed.isEmpty()) {
            if (logger.isInfoEnabled()) {
                logger.info("Recover subscribe url " + recoverSubscribed.keySet());
            }
            for (Map.Entry<URL, Set<NotifyListener>> entry : recoverSubscribed.entrySet()) {
                URL url = entry.getKey();
                for (NotifyListener listener : entry.getValue()) {
                    // First remove other tasks to ensure that addFailedSubscribed can succeed.
                    removeFailedSubscribed(url, listener);
                    addFailedSubscribed(url, listener);
                }
            }
        }
    }

    /**
     * 执行期间释放 {@code super}。
     *
     * @see org.apache.dubbo.registry.support.AbstractRegistry#destroy
     */
    @Override
    public void destroy() {
        super.destroy();
        retryTimer.stop();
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
     * 保存服务注册与发现所需的URL、地址通知监听器。
     */
    static class Holder {

        private final URL url;

        /** 地址通知监听器。 */
        private final NotifyListener notifyListener;

        /**
         * 构造时保存URL、地址通知监听器。
         *
         * @param url 本次操作使用的 URL
         * @param notifyListener 地址通知监听器
         */
        Holder(URL url, NotifyListener notifyListener) {
            if (url == null || notifyListener == null) {
                throw new IllegalArgumentException();
            }
            this.url = url;
            this.notifyListener = notifyListener;
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。
         * 结果取自 {@code url.hashCode() + notifyListener.hashCode()}。
         */
        @Override
        public int hashCode() {
            return url.hashCode() + notifyListener.hashCode();
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @param obj 对象
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object obj) {
            if (obj instanceof Holder) {
                Holder h = (Holder) obj;
                return this.url.equals(h.url) && this.notifyListener.equals(h.notifyListener);
            } else {
                return false;
            }
        }
    }
}
