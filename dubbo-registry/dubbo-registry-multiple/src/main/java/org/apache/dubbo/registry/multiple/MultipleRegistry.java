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
package org.apache.dubbo.registry.multiple;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.RegistryFactory;
import org.apache.dubbo.registry.support.AbstractRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.CommonConstants.CHECK_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.COMMA_SEPARATOR;
import static org.apache.dubbo.common.constants.RegistryConstants.EMPTY_PROTOCOL;

/**
 * 服务注册与发现中的注册中心。
 * 承接 {@link org.apache.dubbo.registry.support.AbstractRegistry} 的约定。
 */
public class MultipleRegistry extends AbstractRegistry {
    /** 记录 MultipleRegistry 的运行日志。 */
    public static final Logger LOGGER = LoggerFactory.getLogger(MultipleRegistry.class);

    /** 字符串常量，取值为 {@code "service-registry"}。 */
    public static final String REGISTRY_FOR_SERVICE = "service-registry";

    /** 字符串常量，取值为 {@code "reference-registry"}。 */
    public static final String REGISTRY_FOR_REFERENCE = "reference-registry";

    /** 字符串常量，取值为 {@code "separator"}。 */
    public static final String REGISTRY_SEPARATOR = "separator";

    /** {@code serviceRegistries}的索引，映射类型为 {@code Map<String, Registry>}。 */
    private final Map<String, Registry> serviceRegistries = new ConcurrentHashMap<>(4);

    /** {@code referenceRegistries}的索引，映射类型为 {@code Map<String, Registry>}。 */
    private final Map<String, Registry> referenceRegistries = new ConcurrentHashMap<>(4);

    /** {@code multipleNotifyListenerMap}的索引，映射类型为 {@code Map<NotifyListener, MultipleNotifyListenerWrapper>}。 */
    private final Map<NotifyListener, MultipleNotifyListenerWrapper> multipleNotifyListenerMap =
            new ConcurrentHashMap<>(32);

    /** 注册中心URL。保存 {@link #getUrl} 返回的值。 */
    private final URL registryUrl;

    /** 应用名称。保存 {@link #getApplicationName} 返回的值。 */
    private final String applicationName;

    /** 注册中心工厂。 */
    protected RegistryFactory registryFactory;

    /** 由 {@link #initServiceRegistry} 更新，{@link #getOrigServiceRegistryURLs} 读取。 */
    protected List<String> origServiceRegistryURLs;

    /** 由 {@link #initReferenceRegistry} 更新，{@link #getOrigReferenceRegistryURLs} 读取。 */
    protected List<String> origReferenceRegistryURLs;

    /** 由 {@link #initServiceRegistry} 更新，{@link #getEffectServiceRegistryURLs} 读取。 */
    protected List<String> effectServiceRegistryURLs;

    /** 由 {@link #initReferenceRegistry} 更新，{@link #getEffectReferenceRegistryURLs} 读取。 */
    protected List<String> effectReferenceRegistryURLs;

    /**
     * 使用URL 创建 {@code MultipleRegistry}。
     *
     * @param url 本次操作使用的 URL
     */
    public MultipleRegistry(URL url) {
        this(url, true, true);
        boolean defaultRegistry = url.getParameter(CommonConstants.DEFAULT_KEY, true);
        if (defaultRegistry && effectServiceRegistryURLs.isEmpty() && effectReferenceRegistryURLs.isEmpty()) {
            throw new IllegalArgumentException("Illegal registry url. You need to configure parameter "
                    + REGISTRY_FOR_SERVICE + " or " + REGISTRY_FOR_REFERENCE);
        }
    }

    /**
     * 构造时保存注册中心URL。
     *
     * @param url 本次操作使用的 URL
     * @param initServiceRegistry 初始化服务注册中心
     * @param initReferenceRegistry 初始化服务引用注册中心
     */
    public MultipleRegistry(URL url, boolean initServiceRegistry, boolean initReferenceRegistry) {
        super(url);
        this.registryUrl = url;
        this.applicationName = url.getApplication();
        this.registryFactory = url.getOrDefaultApplicationModel()
                .getExtensionLoader(RegistryFactory.class)
                .getAdaptiveExtension();

        init();
        checkApplicationName(this.applicationName);
        // This urls contain parameter, and it does not inherit from the parameter of url in MultipleRegistry

        Map<String, Registry> registryMap = new HashMap<>();
        if (initServiceRegistry) {
            initServiceRegistry(url, registryMap);
        }
        if (initReferenceRegistry) {
            initReferenceRegistry(url, registryMap);
        }
    }

    /**
     * 初始化服务注册中心。其中筛选服务注册中心的步骤交给 {@link #filterServiceRegistry}。
     *
     * @param url 本次操作使用的 URL
     * @param registryMap 注册中心映射表
     */
    protected void initServiceRegistry(URL url, Map<String, Registry> registryMap) {
        String serviceRegistryString = url.getParameter(REGISTRY_FOR_SERVICE);
        char separator = url.getParameter(REGISTRY_SEPARATOR, COMMA_SEPARATOR).charAt(0);
        origServiceRegistryURLs = StringUtils.splitToList(serviceRegistryString, separator);
        effectServiceRegistryURLs = this.filterServiceRegistry(origServiceRegistryURLs);
        for (String tmpUrl : effectServiceRegistryURLs) {
            if (registryMap.get(tmpUrl) != null) {
                serviceRegistries.put(tmpUrl, registryMap.get(tmpUrl));
                continue;
            }
            final URL registryUrl = URL.valueOf(tmpUrl)
                    .addParametersIfAbsent(url.getParameters())
                    .addParameterIfAbsent(CHECK_KEY, url.getParameter(CHECK_KEY, "true"));
            Registry registry = registryFactory.getRegistry(registryUrl);
            registryMap.put(tmpUrl, registry);
            serviceRegistries.put(tmpUrl, registry);
        }
    }

    /**
     * 初始化服务引用注册中心。其中筛选服务引用注册中心的步骤交给 {@link #filterReferenceRegistry}。
     *
     * @param url 本次操作使用的 URL
     * @param registryMap 注册中心映射表
     */
    protected void initReferenceRegistry(URL url, Map<String, Registry> registryMap) {
        String serviceRegistryString = url.getParameter(REGISTRY_FOR_REFERENCE);
        char separator = url.getParameter(REGISTRY_SEPARATOR, COMMA_SEPARATOR).charAt(0);
        origReferenceRegistryURLs = StringUtils.splitToList(serviceRegistryString, separator);
        effectReferenceRegistryURLs = this.filterReferenceRegistry(origReferenceRegistryURLs);
        for (String tmpUrl : effectReferenceRegistryURLs) {
            if (registryMap.get(tmpUrl) != null) {
                referenceRegistries.put(tmpUrl, registryMap.get(tmpUrl));
                continue;
            }
            final URL registryUrl = URL.valueOf(tmpUrl)
                    .addParametersIfAbsent(url.getParameters())
                    .addParameterIfAbsent(CHECK_KEY, url.getParameter(CHECK_KEY, "true"));
            Registry registry = registryFactory.getRegistry(registryUrl);
            registryMap.put(tmpUrl, registry);
            referenceRegistries.put(tmpUrl, registry);
        }
    }

    /**
     * 读取注册中心URL。
     *
     * @see org.apache.dubbo.registry.support.AbstractRegistry#getUrl
     */
    @Override
    public URL getUrl() {
        return registryUrl;
    }

    /**
     * 判断可用状态条件是否成立。{@code !available} 成立时返回 {@code false}。
     *
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        boolean available = serviceRegistries.isEmpty();
        for (Registry serviceRegistry : serviceRegistries.values()) {
            if (serviceRegistry.isAvailable()) {
                available = true;
            }
        }
        if (!available) {
            return false;
        }

        available = referenceRegistries.isEmpty();
        for (Registry referenceRegistry : referenceRegistries.values()) {
            if (referenceRegistry.isAvailable()) {
                available = true;
            }
        }
        if (!available) {
            return false;
        }
        return true;
    }

    /**
     * 相关处理委托给 {@code registries.addAll}。
     *
     * @see org.apache.dubbo.registry.support.AbstractRegistry#destroy
     */
    @Override
    public void destroy() {
        Set<Registry> registries = new HashSet<>(serviceRegistries.values());
        registries.addAll(referenceRegistries.values());
        for (Registry registry : registries) {
            registry.destroy();
        }
    }

    /**
     * 通过 {@code super} 登记目标。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see org.apache.dubbo.registry.support.AbstractRegistry#register
     */
    @Override
    public void register(URL url) {
        super.register(url);
        for (Registry registry : serviceRegistries.values()) {
            registry.register(url);
        }
    }

    /**
     * 相关处理委托给 {@code super.unregister}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see org.apache.dubbo.registry.support.AbstractRegistry#unregister
     */
    @Override
    public void unregister(URL url) {
        super.unregister(url);
        for (Registry registry : serviceRegistries.values()) {
            registry.unregister(url);
        }
    }

    /**
     * 通过 {@code multipleNotifyListenerMap} 记录键值映射。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.support.AbstractRegistry#subscribe
     */
    @Override
    public void subscribe(URL url, NotifyListener listener) {
        MultipleNotifyListenerWrapper multipleNotifyListenerWrapper = new MultipleNotifyListenerWrapper(listener);
        multipleNotifyListenerMap.put(listener, multipleNotifyListenerWrapper);
        for (Registry registry : referenceRegistries.values()) {
            SingleNotifyListener singleNotifyListener =
                    new SingleNotifyListener(multipleNotifyListenerWrapper, registry);
            multipleNotifyListenerWrapper.putRegistryMap(registry.getUrl(), singleNotifyListener);
            registry.subscribe(url, singleNotifyListener);
        }
        super.subscribe(url, multipleNotifyListenerWrapper);
    }

    /**
     * 通过 {@code multipleNotifyListenerMap} 移除相应条目。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @param listener 监听器
     * @see org.apache.dubbo.registry.support.AbstractRegistry#unsubscribe
     */
    @Override
    public void unsubscribe(URL url, NotifyListener listener) {
        MultipleNotifyListenerWrapper notifyListener = multipleNotifyListenerMap.remove(listener);
        for (Registry registry : referenceRegistries.values()) {
            SingleNotifyListener singleNotifyListener = notifyListener.registryMap.get(registry.getUrl());
            registry.unsubscribe(url, singleNotifyListener);
        }

        if (notifyListener != null) {
            super.unsubscribe(url, notifyListener);
            notifyListener.destroy();
        }
    }

    /**
     * 相关处理委托给 {@code urls.addAll}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.support.AbstractRegistry#lookup
     */
    @Override
    public List<URL> lookup(URL url) {
        List<URL> urls = new ArrayList<>();
        for (Registry registry : referenceRegistries.values()) {
            List<URL> tmpUrls = registry.lookup(url);
            if (!CollectionUtils.isEmpty(tmpUrls)) {
                urls.addAll(tmpUrls);
            }
        }
        return urls.stream().distinct().collect(Collectors.toList());
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    protected void init() {}

    /**
     * 筛选服务注册中心。
     */
    protected List<String> filterServiceRegistry(List<String> serviceRegistryURLs) {
        return serviceRegistryURLs;
    }

    /**
     * 筛选服务引用注册中心。
     */
    protected List<String> filterReferenceRegistry(List<String> referenceRegistryURLs) {
        return referenceRegistryURLs;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param applicationName 应用名称
     */
    protected void checkApplicationName(String applicationName) {}

    /**
     * 读取应用名称。
     *
     * @return 应用名称
     */
    protected String getApplicationName() {
        return applicationName;
    }

    /**
     * 返回字段 {@code serviceRegistries}。
     */
    public Map<String, Registry> getServiceRegistries() {
        return serviceRegistries;
    }

    /**
     * 返回字段 {@code referenceRegistries}。
     */
    public Map<String, Registry> getReferenceRegistries() {
        return referenceRegistries;
    }

    /**
     * 返回字段 {@code origServiceRegistryURLs}。
     */
    public List<String> getOrigServiceRegistryURLs() {
        return origServiceRegistryURLs;
    }

    /**
     * 返回字段 {@code origReferenceRegistryURLs}。
     */
    public List<String> getOrigReferenceRegistryURLs() {
        return origReferenceRegistryURLs;
    }

    /**
     * 返回字段 {@code effectServiceRegistryURLs}。
     */
    public List<String> getEffectServiceRegistryURLs() {
        return effectServiceRegistryURLs;
    }

    /**
     * 返回字段 {@code effectReferenceRegistryURLs}。
     */
    public List<String> getEffectReferenceRegistryURLs() {
        return effectReferenceRegistryURLs;
    }

    /**
     * 服务注册与发现中的包装器。承接 {@link org.apache.dubbo.registry.NotifyListener} 的约定。
     */
    protected static class MultipleNotifyListenerWrapper implements NotifyListener {

        /** 注册中心映射表的索引，映射类型为 {@code Map<URL, SingleNotifyListener>}。 */
        Map<URL, SingleNotifyListener> registryMap = new ConcurrentHashMap<>(4);

        /** 由 {@link #destroy} 更新的状态。 */
        NotifyListener sourceNotifyListener;

        /**
         * 构造时保存{@code sourceNotifyListener}。
         */
        public MultipleNotifyListenerWrapper(NotifyListener sourceNotifyListener) {
            this.sourceNotifyListener = sourceNotifyListener;
        }

        /**
         * 写入注册中心映射表。
         * 具体调用 {@code this.registryMap.put(registryURL, singleNotifyListener)}。
         *
         * @param registryURL 注册中心URL
         */
        public void putRegistryMap(URL registryURL, SingleNotifyListener singleNotifyListener) {
            this.registryMap.put(registryURL, singleNotifyListener);
        }

        /**
         * 执行期间释放 {@code singleNotifyListener}。
         */
        public void destroy() {
            for (SingleNotifyListener singleNotifyListener : registryMap.values()) {
                if (singleNotifyListener != null) {
                    singleNotifyListener.destroy();
                }
            }
            registryMap.clear();
            sourceNotifyListener = null;
        }

        /**
         * 通知来源监听器。内部调用 {@link #aggregateRegistryUrls}。
         */
        public synchronized void notifySourceListener() {
            List<URL> notifyURLs = new ArrayList<>();
            URL emptyURL = null;
            for (SingleNotifyListener singleNotifyListener : registryMap.values()) {
                List<URL> tmpUrls = singleNotifyListener.getUrlList();
                if (CollectionUtils.isEmpty(tmpUrls)) {
                    continue;
                }
                // empty protocol
                if (tmpUrls.size() == 1
                        && tmpUrls.get(0) != null
                        && EMPTY_PROTOCOL.equals(tmpUrls.get(0).getProtocol())) {
                    // if only one empty
                    if (emptyURL == null) {
                        emptyURL = tmpUrls.get(0);
                    }
                    continue;
                }
                URL registryURL = singleNotifyListener.getRegistry().getUrl();
                aggregateRegistryUrls(notifyURLs, tmpUrls, registryURL);
            }
            // if no notify URL, add empty protocol URL
            if (emptyURL != null && notifyURLs.isEmpty()) {
                notifyURLs.add(emptyURL);
                LOGGER.info("No provider after aggregation, notify url with EMPTY protocol.");
            } else {
                LOGGER.info("Aggregated provider url size " + notifyURLs.size());
            }

            this.notify(notifyURLs);
        }

        /**
         * 通过 {@code attachments} 记录键值映射。
         *
         * Aggregate urls from different registries into one unified list while appending registry specific 'attachments' into each url.
         *
         * These 'attachments' can be very useful for traffic management among registries.
         *
         * @param notifyURLs unified url list
         * @param singleURLs single registry url list
         * @param registryURL single registry configuration url
         */
        public static void aggregateRegistryUrls(List<URL> notifyURLs, List<URL> singleURLs, URL registryURL) {
            String registryAttachments = registryURL.getParameter("attachments");
            if (StringUtils.isNotBlank(registryAttachments)) {
                LOGGER.info("Registry attachments " + registryAttachments
                        + " found, will append to provider urls, urls size " + singleURLs.size());
                String[] pairs = registryAttachments.split(COMMA_SEPARATOR);
                Map<String, String> attachments = new HashMap<>(pairs.length);
                for (String rawPair : pairs) {
                    String[] keyValuePair = rawPair.split("=");
                    if (keyValuePair.length == 2) {
                        String key = keyValuePair[0];
                        String value = keyValuePair[1];
                        attachments.put(key, value);
                    }
                }

                for (URL tmpUrl : singleURLs) {
                    for (Map.Entry<String, String> entry : attachments.entrySet()) {
                        tmpUrl = tmpUrl.addParameterIfAbsent(entry.getKey(), entry.getValue());
                    }
                    notifyURLs.add(tmpUrl);
                }
            } else {
                LOGGER.info("Single registry " + registryURL + " has url size " + singleURLs.size());
                notifyURLs.addAll(singleURLs);
            }
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code sourceNotifyListener.notify(urls)}。
         *
         * @param urls URL集合
         * @see org.apache.dubbo.registry.NotifyListener#notify
         */
        @Override
        public void notify(List<URL> urls) {
            sourceNotifyListener.notify(urls);
        }

        /**
         * 读取注册中心映射表。
         *
         * @return 注册中心映射表
         */
        public Map<URL, SingleNotifyListener> getRegistryMap() {
            return registryMap;
        }
    }

    /**
     * 服务注册与发现中的监听器。承接 {@link org.apache.dubbo.registry.NotifyListener} 的约定。
     */
    protected static class SingleNotifyListener implements NotifyListener {

        /** 由 {@link #destroy} 更新的状态。 */
        MultipleNotifyListenerWrapper multipleNotifyListenerWrapper;

        /** 注册中心。由 {@link #destroy} 更新，{@link #getRegistry} 读取。 */
        Registry registry;

        /** URL列表。由 {@link #notify} 更新，{@link #getUrlList} 读取。 */
        volatile List<URL> urlList;

        /**
         * 构造时保存注册中心、{@code multipleNotifyListenerWrapper}。
         *
         * @param registry 注册中心
         */
        public SingleNotifyListener(MultipleNotifyListenerWrapper multipleNotifyListenerWrapper, Registry registry) {
            this.registry = registry;
            this.multipleNotifyListenerWrapper = multipleNotifyListenerWrapper;
        }

        /**
         * 将 {@code urls} 保存到字段 {@code urlList}。
         *
         * @param urls URL集合
         * @see org.apache.dubbo.registry.NotifyListener#notify
         */
        @Override
        public synchronized void notify(List<URL> urls) {
            this.urlList = urls;
            if (multipleNotifyListenerWrapper != null) {
                this.multipleNotifyListenerWrapper.notifySourceListener();
            }
        }

        public void destroy() {
            this.multipleNotifyListenerWrapper = null;
            this.registry = null;
        }

        /**
         * 读取URL列表。
         *
         * @return URL列表
         */
        public List<URL> getUrlList() {
            return urlList;
        }

        /**
         * 读取注册中心。
         *
         * @return 注册中心
         */
        public Registry getRegistry() {
            return registry;
        }
    }
}
