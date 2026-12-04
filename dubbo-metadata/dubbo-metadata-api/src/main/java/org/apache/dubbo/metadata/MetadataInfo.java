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
package org.apache.dubbo.metadata;

import org.apache.dubbo.common.ProtocolServiceKey;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.url.component.URLParam;
import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.common.utils.StringUtils;

import java.beans.Transient;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.CommonConstants.DOT_SEPARATOR;
import static org.apache.dubbo.common.constants.CommonConstants.GROUP_CHAR_SEPARATOR;
import static org.apache.dubbo.common.constants.CommonConstants.IS_EXTRA;
import static org.apache.dubbo.common.constants.CommonConstants.METHODS_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TIMESTAMP_KEY;
import static org.apache.dubbo.metadata.RevisionResolver.EMPTY_REVISION;

/**
 * 汇总某应用导出的接口、协议和参数。revision 用于标识这一批元数据。多个实例使用相同 revision 时，消费者可复用已解析的服务信息。
 */
public class MetadataInfo implements Serializable {
    public static final MetadataInfo EMPTY = new MetadataInfo();

    /** 记录 MetadataInfo 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(MetadataInfo.class);

    /** 应用。由 {@link #setApp} 更新，{@link #getApp} 读取。 */
    private String app;
    // revision that will report to registry or remote meta center, must always update together with rawMetadataInfo,
    // check {@link this#calAndGetRevision}

    /** 元数据版本标识。由 {@link #setRevision} 更新，{@link #getRevision} 读取。 */
    private volatile String revision;
    // key format is '{group}/{interface name}:{version}:{protocol}'
    /** 服务集合的索引，映射类型为 {@code Map<String, ServiceInfo>}。 */
    private final Map<String, ServiceInfo> services;

    /* used at runtime */
    /** 由 构造函数 查询的{@code AtomicBoolean}。 */
    private transient AtomicBoolean initiated = new AtomicBoolean(false);
    // Json formatted metadata that will report to remote meta center, must always update together with revision, check
    // {@link this#calAndGetRevision}

    /** 原始内容元数据信息。保存 {@link #getContent} 返回的值。 */
    private transient volatile String rawMetadataInfo;
    // key format is '{group}/{interface name}:{version}'
    /** 已订阅服务集合的索引，映射类型为 {@code Map<String, Set<ServiceInfo>>}。 */
    private transient Map<String, Set<ServiceInfo>> subscribedServices;

    /** {@code extendParams}的索引，映射类型为 {@code Map<String, String>}。 */
    private final transient Map<String, String> extendParams;

    /** 实例参数集合的索引，映射类型为 {@code Map<String, String>}。 */
    private final transient Map<String, String> instanceParams;

    /** 由 {@link #addService} 更新的状态。 */
    protected transient volatile boolean updated = false;

    /** 保存 {@link #getSubscribedServiceURLs} 返回的值。 */
    private transient ConcurrentNavigableMap<String, SortedSet<URL>> subscribedServiceURLs;

    /** 保存 {@link #getExportedServiceURLs} 返回的值。 */
    private transient ConcurrentNavigableMap<String, SortedSet<URL>> exportedServiceURLs;

    /** 加载器。 */
    private transient ExtensionLoader<MetadataParamsFilter> loader;

    /**
     * 沿用本类的构造流程，以 {@code null} 作为委托参数。
     */
    public MetadataInfo() {
        this(null);
    }

    /**
     * 沿用本类的构造流程，以 {@code app, null, null} 作为委托参数。
     *
     * @param app 应用
     */
    public MetadataInfo(String app) {
        this(app, null, null);
    }

    /**
     * 构造时保存应用、元数据版本标识。
     *
     * @param app 应用
     * @param revision 元数据版本标识
     * @param services 服务集合
     */
    public MetadataInfo(String app, String revision, Map<String, ServiceInfo> services) {
        this.app = app;
        this.revision = revision;
        this.services = services == null ? new ConcurrentHashMap<>() : services;
        this.extendParams = new ConcurrentHashMap<>();
        this.instanceParams = new ConcurrentHashMap<>();
    }

    /**
     * 构造时保存应用、元数据版本标识、{@code updated}。
     *
     * @param app 应用
     * @param revision 元数据版本标识
     * @param services 服务集合
     * @param instanceParams 实例参数集合
     * @param loader 加载器
     */
    private MetadataInfo(
            String app,
            String revision,
            Map<String, ServiceInfo> services,
            AtomicBoolean initiated,
            Map<String, String> extendParams,
            Map<String, String> instanceParams,
            boolean updated,
            ConcurrentNavigableMap<String, SortedSet<URL>> subscribedServiceURLs,
            ConcurrentNavigableMap<String, SortedSet<URL>> exportedServiceURLs,
            ExtensionLoader<MetadataParamsFilter> loader) {
        this.app = app;
        this.revision = revision;
        this.services = new ConcurrentHashMap<>(services);
        this.initiated = new AtomicBoolean(initiated.get());
        this.extendParams = new ConcurrentHashMap<>(extendParams);
        this.instanceParams = new ConcurrentHashMap<>(instanceParams);
        this.updated = updated;
        this.subscribedServiceURLs =
                subscribedServiceURLs == null ? null : new ConcurrentSkipListMap<>(subscribedServiceURLs);
        this.exportedServiceURLs =
                exportedServiceURLs == null ? null : new ConcurrentSkipListMap<>(exportedServiceURLs);
        this.loader = loader;
    }

    /**
     * {@code !initiated.compareAndSet(false, true)} 成立时直接结束处理。
     * 相关处理委托给 {@code initiated.compareAndSet}。
     *
     * Initialize is needed when MetadataInfo is created from deserialization on the consumer side before being used for RPC call.
     */
    public void init() {
        if (!initiated.compareAndSet(false, true)) {
            return;
        }
        if (CollectionUtils.isNotEmptyMap(services)) {
            services.forEach((_k, serviceInfo) -> {
                serviceInfo.init();
                // create duplicate serviceKey(without protocol)->serviceInfo mapping to support metadata search when
                // protocol is not specified on consumer side.
                if (subscribedServices == null) {
                    subscribedServices = new HashMap<>();
                }
                Set<ServiceInfo> serviceInfos =
                        subscribedServices.computeIfAbsent(serviceInfo.getServiceKey(), _key -> new HashSet<>());
                serviceInfos.add(serviceInfo);
            });
        }
    }

    /**
     * 添加服务。其中提取实例参数集合的步骤交给 {@link #extractInstanceParams}。
     *
     * @param url 本次操作使用的 URL
     */
    public synchronized void addService(URL url) {
        // fixme, pass in application mode context during initialization of MetadataInfo.
        if (this.loader == null) {
            this.loader = url.getOrDefaultApplicationModel().getExtensionLoader(MetadataParamsFilter.class);
        }
        List<MetadataParamsFilter> filters = loader.getActivateExtension(url, "params-filter");
        // generate service level metadata
        ServiceInfo serviceInfo = new ServiceInfo(url, filters);
        this.services.put(serviceInfo.getMatchKey(), serviceInfo);
        // extract common instance level params
        extractInstanceParams(url, filters);

        if (exportedServiceURLs == null) {
            exportedServiceURLs = new ConcurrentSkipListMap<>();
        }
        addURL(exportedServiceURLs, url);
        updated = true;
    }

    /**
     * 移除服务。URL为空时直接结束处理。
     *
     * @param url 本次操作使用的 URL
     */
    public synchronized void removeService(URL url) {
        if (url == null) {
            return;
        }
        this.services.remove(url.getProtocolServiceKey());
        if (exportedServiceURLs != null) {
            removeURL(exportedServiceURLs, url);
        }

        updated = true;
    }

    /**
     * 读取元数据版本标识。
     *
     * @return 元数据版本标识
     */
    public String getRevision() {
        return revision;
    }

    /**
     * {@code revision != null && !updated} 成立时返回 {@code revision}。
     * 内部调用 {@link #calRevision}。
     *
     * Calculation of this instance's status like revision and modification of the same instance must be synchronized among different threads.
     * <p>
     * Usage of this method is strictly restricted to certain points such as when during registration. Always try to use {@link this#getRevision()} instead.
     */
    public synchronized String calAndGetRevision() {
        if (revision != null && !updated) {
            return revision;
        }

        updated = false;

        if (CollectionUtils.isEmptyMap(services)) {
            this.revision = EMPTY_REVISION;
        } else {
            String tempRevision = calRevision();
            if (!StringUtils.isEquals(this.revision, tempRevision)) {
                if (logger.isInfoEnabled()) {
                    logger.info(String.format(
                            "[METADATA_REGISTER] metadata revision changed: %s -> %s, app: %s, services: %d",
                            this.revision, tempRevision, this.app, this.services.size()));
                }
                this.revision = tempRevision;
                this.rawMetadataInfo = JsonUtils.toJson(this);
            }
        }
        return revision;
    }

    /**
     * 相关处理委托给 {@code sb.append}。
     */
    public synchronized String calRevision() {
        StringBuilder sb = new StringBuilder();
        sb.append(app);
        for (Map.Entry<String, ServiceInfo> entry : new TreeMap<>(services).entrySet()) {
            sb.append(entry.getValue().toDescString());
        }
        return RevisionResolver.calRevision(sb.toString());
    }

    /**
     * 设置元数据版本标识。
     *
     * @param revision 元数据版本标识
     */
    public void setRevision(String revision) {
        this.revision = revision;
    }

    /**
     * 读取原始内容元数据信息。
     *
     * @return 内容
     */
    @Transient
    public String getContent() {
        return this.rawMetadataInfo;
    }

    /**
     * 读取应用。
     *
     * @return 应用
     */
    public String getApp() {
        return app;
    }

    /**
     * 设置应用。
     *
     * @param app 应用
     */
    public void setApp(String app) {
        this.app = app;
    }

    /**
     * 读取服务集合。
     *
     * @return 服务集合
     */
    public Map<String, ServiceInfo> getServices() {
        return services;
    }

    /**
     * 读取服务信息。结果取自 {@code services.get(protocolServiceKey)}。
     *
     * Get service info of an interface with specified group, version and protocol
     * @param protocolServiceKey key is of format '{group}/{interface name}:{version}:{protocol}'
     * @return the specific service info related to protocolServiceKey
     */
    public ServiceInfo getServiceInfo(String protocolServiceKey) {
        return services.get(protocolServiceKey);
    }

    /**
     * {@code CollectionUtils.isEmptyMap(subscribedServices)} 成立时返回 {@code null}。
     * 相关处理委托给 {@code subServices.stream}。
     *
     * Get service infos of an interface with specified group, version.
     * There may have several service infos of different protocols, this method will simply pick the first one.
     *
     * @param serviceKeyWithoutProtocol key is of format '{group}/{interface name}:{version}'
     * @return the first service info related to serviceKey
     */
    public ServiceInfo getNoProtocolServiceInfo(String serviceKeyWithoutProtocol) {
        if (CollectionUtils.isEmptyMap(subscribedServices)) {
            return null;
        }
        Set<ServiceInfo> subServices = subscribedServices.get(serviceKeyWithoutProtocol);
        if (CollectionUtils.isNotEmpty(subServices)) {
            List<ServiceInfo> validServices = subServices.stream()
                    .filter(serviceInfo -> StringUtils.isEmpty(serviceInfo.getParameter(IS_EXTRA)))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(validServices)) {
                return validServices.iterator().next();
            } else {
                return subServices.iterator().next();
            }
        }
        return null;
    }

    /**
     * 读取有效服务信息。其中读取服务信息的步骤交给 {@link #getServiceInfo}。
     *
     * @param serviceKey 服务键
     * @return 有效服务信息
     */
    public ServiceInfo getValidServiceInfo(String serviceKey) {
        ServiceInfo serviceInfo = getServiceInfo(serviceKey);
        if (serviceInfo == null) {
            serviceInfo = getNoProtocolServiceInfo(serviceKey);
            if (serviceInfo == null) {
                return null;
            }
        }
        return serviceInfo;
    }

    /**
     * 其中读取服务集合的步骤交给 {@link #getServices}。
     *
     * @param consumerProtocolServiceKey 消费者协议服务键
     */
    public List<ServiceInfo> getMatchedServiceInfos(ProtocolServiceKey consumerProtocolServiceKey) {
        return getServices().values().stream()
                .filter(serviceInfo -> serviceInfo.matchProtocolServiceKey(consumerProtocolServiceKey))
                .collect(Collectors.toList());
    }

    /**
     * 返回字段 {@code extendParams}。
     */
    public Map<String, String> getExtendParams() {
        return extendParams;
    }

    /**
     * 读取实例参数集合。
     *
     * @return 实例参数集合
     */
    public Map<String, String> getInstanceParams() {
        return instanceParams;
    }

    /**
     * 读取参数。服务信息为空时返回 {@code null}。
     *
     * @param key 键
     * @param serviceKey 服务键
     * @return 参数
     */
    public String getParameter(String key, String serviceKey) {
        ServiceInfo serviceInfo = getValidServiceInfo(serviceKey);
        if (serviceInfo == null) {
            return null;
        }
        return serviceInfo.getParameter(key);
    }

    /**
     * 读取参数集合。服务信息为空时返回 {@code Collections.emptyMap()}。
     *
     * @param serviceKey 服务键
     * @return 参数集合
     */
    public Map<String, String> getParameters(String serviceKey) {
        ServiceInfo serviceInfo = getValidServiceInfo(serviceKey);
        if (serviceInfo == null) {
            return Collections.emptyMap();
        }
        return serviceInfo.getAllParams();
    }

    /**
     * 读取服务字符串。带协议的服务键为空时返回 {@code null}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @return 服务字符串
     */
    public String getServiceString(String protocolServiceKey) {
        if (protocolServiceKey == null) {
            return null;
        }

        ServiceInfo serviceInfo = getValidServiceInfo(protocolServiceKey);
        if (serviceInfo == null) {
            return null;
        }
        return serviceInfo.toFullString();
    }

    /**
     * 添加订阅URL。其中添加URL的步骤交给 {@link #addURL}。
     *
     * @param url 本次操作使用的 URL
     */
    public synchronized void addSubscribedURL(URL url) {
        if (subscribedServiceURLs == null) {
            subscribedServiceURLs = new ConcurrentSkipListMap<>();
        }
        addURL(subscribedServiceURLs, url);
    }

    /**
     * 移除订阅URL。{@code subscribedServiceURLs}为空时返回 {@code true}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    public boolean removeSubscribedURL(URL url) {
        if (subscribedServiceURLs == null) {
            return true;
        }
        return removeURL(subscribedServiceURLs, url);
    }

    /**
     * 返回字段 {@code subscribedServiceURLs}。
     */
    public ConcurrentNavigableMap<String, SortedSet<URL>> getSubscribedServiceURLs() {
        return subscribedServiceURLs;
    }

    /**
     * 返回字段 {@code exportedServiceURLs}。
     */
    public ConcurrentNavigableMap<String, SortedSet<URL>> getExportedServiceURLs() {
        return exportedServiceURLs;
    }

    /**
     * 收集导出标志URL集合。
     * {@code exportedServiceURLs}为空时返回 {@code Collections.emptySet()}。
     */
    public Set<URL> collectExportedURLSet() {
        if (exportedServiceURLs == null) {
            return Collections.emptySet();
        }
        return exportedServiceURLs.values().stream()
                .filter(CollectionUtils::isNotEmpty)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
    }

    /**
     * 添加URL。通过 {@code urls} 追加条目。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    private boolean addURL(Map<String, SortedSet<URL>> serviceURLs, URL url) {
        SortedSet<URL> urls = serviceURLs.computeIfAbsent(url.getServiceKey(), this::newSortedURLs);
        // make sure the parameters of tmpUrl is variable
        return urls.add(url);
    }

    /**
     * 移除URL。URL集合为空时返回 {@code true}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    boolean removeURL(Map<String, SortedSet<URL>> serviceURLs, URL url) {
        String key = url.getServiceKey();
        SortedSet<URL> urls = serviceURLs.getOrDefault(key, null);
        if (urls == null) {
            return true;
        }
        boolean r = urls.remove(url);
        // if it is empty
        if (urls.isEmpty()) {
            serviceURLs.remove(key);
        }
        return r;
    }

    /**
     * 新建并返回 {@code TreeSet}。
     *
     * @param serviceKey 服务键
     */
    private SortedSet<URL> newSortedURLs(String serviceKey) {
        return new TreeSet<>(URLComparator.INSTANCE);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(app, services)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(app, services);
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }

        if (!(obj instanceof MetadataInfo)) {
            return false;
        }

        MetadataInfo other = (MetadataInfo) obj;

        return Objects.equals(app, other.getApp())
                && ((services == null && other.services == null)
                        || (services != null && services.equals(other.services)));
    }

    /**
     * 提取实例参数集合。{@code CollectionUtils.isEmpty(filters)} 成立时直接结束处理。
     *
     * @param url 本次操作使用的 URL
     */
    private void extractInstanceParams(URL url, List<MetadataParamsFilter> filters) {
        if (CollectionUtils.isEmpty(filters)) {
            return;
        }

        String[] included, excluded;
        if (filters.size() == 1) {
            MetadataParamsFilter filter = filters.get(0);
            included = filter.instanceParamsIncluded();
            excluded = filter.instanceParamsExcluded();
        } else {
            Set<String> includedList = new HashSet<>();
            Set<String> excludedList = new HashSet<>();
            filters.forEach(filter -> {
                if (ArrayUtils.isNotEmpty(filter.instanceParamsIncluded())) {
                    includedList.addAll(Arrays.asList(filter.instanceParamsIncluded()));
                }
                if (ArrayUtils.isNotEmpty(filter.instanceParamsExcluded())) {
                    excludedList.addAll(Arrays.asList(filter.instanceParamsExcluded()));
                }
            });
            included = includedList.toArray(new String[0]);
            excluded = excludedList.toArray(new String[0]);
        }

        Map<String, String> tmpInstanceParams = new HashMap<>();
        if (ArrayUtils.isNotEmpty(included)) {
            for (String p : included) {
                String value = url.getParameter(p);
                if (value != null) {
                    tmpInstanceParams.put(p, value);
                }
            }
        } else if (ArrayUtils.isNotEmpty(excluded)) {
            tmpInstanceParams.putAll(url.getParameters());
            for (String p : excluded) {
                tmpInstanceParams.remove(p);
            }
        }

        tmpInstanceParams.forEach((key, value) -> {
            String oldValue = instanceParams.put(key, value);
            if (!TIMESTAMP_KEY.equals(key) && oldValue != null && !oldValue.equals(value)) {
                throw new IllegalStateException(String.format(
                        "Inconsistent instance metadata found in different services: %s, %s", oldValue, value));
            }
        });
    }

    /**
     * 转换为字符串。内部调用 {@link #getSimplifiedServices}。
     */
    @Override
    public String toString() {
        return "metadata{" + "app='"
                + app + "'," + "revision='"
                + revision + "'," + "size="
                + (services == null ? 0 : services.size()) + "," + "services="
                + getSimplifiedServices(services) + "}";
    }

    /**
     * 转换为完整字符串。
     */
    public String toFullString() {
        return "metadata{" + "app='" + app + "'," + "revision='" + revision + "'," + "services=" + services + "}";
    }

    /**
     * 服务集合为空时返回 {@code "[]"}。相关处理委托给 {@code services.keySet}。
     *
     * @param services 服务集合
     */
    private String getSimplifiedServices(Map<String, ServiceInfo> services) {
        if (services == null) {
            return "[]";
        }

        return services.keySet().toString();
    }

    /**
     * 建立此对象的副本。
     *
     * @return 服务元数据
     */
    @Override
    public synchronized MetadataInfo clone() {
        return new MetadataInfo(
                app,
                revision,
                services,
                initiated,
                extendParams,
                instanceParams,
                updated,
                subscribedServiceURLs,
                exportedServiceURLs,
                loader);
    }

    /**
     * 新建并返回 {@code MetadataInfo}。
     */
    private Object readResolve() {
        // create a new object from the deserialized one, in order to call constructor
        return new MetadataInfo(this.app, this.revision, this.services);
    }

    /**
     * 服务元数据中的 {@code ServiceInfo}。承接 {@code Serializable} 的约定。
     * 主要处理入口为 {@code buildMatchKey}。
     */
    public static class ServiceInfo implements Serializable {
        /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
        private String name;

        /** 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。 */
        private String group;

        /** 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。 */
        private String version;

        /** 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。 */
        private String protocol;

        /** 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。 */
        private int port = -1;

        /** 路径。由 {@link #setPath} 更新，{@link #getPath} 读取。 */
        private String path; // most of the time, path is the same with the interface name.
        /** 参数集合的索引，映射类型为 {@code Map<String, String>}。 */
        private Map<String, String> params;

        // params configured on consumer side,
        /** 消费者参数集合的索引，映射类型为 {@code Map<String, String>}。 */
        private transient volatile Map<String, String> consumerParams;
        // cached method params
        /** 方法参数集合的索引，映射类型为 {@code Map<String, Map<String, String>>}。 */
        private transient volatile Map<String, Map<String, String>> methodParams;

        /** 消费者方法参数集合的索引，映射类型为 {@code Map<String, Map<String, String>>}。 */
        private transient volatile Map<String, Map<String, String>> consumerMethodParams;
        // cached numbers
        /** {@code numbers}的索引，映射类型为 {@code Map<String, Number>}。 */
        private transient volatile Map<String, Number> numbers;

        /** {@code methodNumbers}的索引，映射类型为 {@code Map<String, Map<String, Number>>}。 */
        private transient volatile Map<String, Map<String, Number>> methodNumbers;
        // service + group + version
        /** 服务键。由 {@link #buildServiceKey} 更新，{@link #buildServiceKey} 读取。 */
        private transient volatile String serviceKey;
        // service + group + version + protocol
        /** 匹配键。由 {@link #buildMatchKey} 更新，{@link #getMatchKey} 读取。 */
        private transient volatile String matchKey;

        /** 带协议的服务键。由 {@link #getProtocolServiceKey} 更新，{@link #getProtocolServiceKey} 读取。 */
        private transient volatile ProtocolServiceKey protocolServiceKey;

        /** URL。保存 {@link #getUrl} 返回的值。 */
        private transient URL url;

        public ServiceInfo() {}

        /**
         * 构造时保存URL。
         *
         * @param url 本次操作使用的 URL
         */
        public ServiceInfo(URL url, List<MetadataParamsFilter> filters) {
            this(
                    url.getServiceInterface(),
                    url.getGroup(),
                    url.getVersion(),
                    url.getProtocol(),
                    url.getPort(),
                    url.getPath(),
                    null);
            this.url = url;
            Map<String, String> params = extractServiceParams(url, filters);
            // initialize method params caches.
            this.methodParams = URLParam.initMethodParameters(params);
            this.consumerMethodParams = URLParam.initMethodParameters(consumerParams);
        }

        /**
         * 构造时保存名称、分组、版本。
         */
        public ServiceInfo(
                String name,
                String group,
                String version,
                String protocol,
                int port,
                String path,
                Map<String, String> params) {
            this.name = name;
            this.group = group;
            this.version = version;
            this.protocol = protocol;
            this.port = port;
            this.path = path;
            this.params = params == null ? new ConcurrentHashMap<>() : params;

            this.serviceKey = buildServiceKey(name, group, version);
            this.matchKey = buildMatchKey();
        }

        /**
         * 提取服务参数集合。其中追加方法参数集合的步骤交给 {@link #appendMethodParams}。
         *
         * @param url 本次操作使用的 URL
         */
        private Map<String, String> extractServiceParams(URL url, List<MetadataParamsFilter> filters) {
            Map<String, String> params = new HashMap<>();

            if (CollectionUtils.isEmpty(filters)) {
                params.putAll(url.getParameters());
                this.params = params;
                return params;
            }

            String[] included, excluded;
            if (filters.size() == 1) {
                included = filters.get(0).serviceParamsIncluded();
                excluded = filters.get(0).serviceParamsExcluded();
            } else {
                Set<String> includedList = new HashSet<>();
                Set<String> excludedList = new HashSet<>();
                for (MetadataParamsFilter filter : filters) {
                    if (ArrayUtils.isNotEmpty(filter.serviceParamsIncluded())) {
                        includedList.addAll(Arrays.asList(filter.serviceParamsIncluded()));
                    }
                    if (ArrayUtils.isNotEmpty(filter.serviceParamsExcluded())) {
                        excludedList.addAll(Arrays.asList(filter.serviceParamsExcluded()));
                    }
                }
                included = includedList.toArray(new String[0]);
                excluded = excludedList.toArray(new String[0]);
            }

            if (ArrayUtils.isNotEmpty(included)) {
                String[] methods = url.getParameter(METHODS_KEY, (String[]) null);
                for (String p : included) {
                    String value = url.getParameter(p);
                    if (StringUtils.isNotEmpty(value) && params.get(p) == null) {
                        params.put(p, value);
                    }
                    appendMethodParams(url, params, methods, p);
                }
            } else if (ArrayUtils.isNotEmpty(excluded)) {
                for (Map.Entry<String, String> entry : url.getParameters().entrySet()) {
                    String key = entry.getKey();
                    String value = entry.getValue();
                    boolean shouldAdd = true;
                    for (String excludeKey : excluded) {
                        if (key.equalsIgnoreCase(excludeKey) || key.contains("." + excludeKey)) {
                            shouldAdd = false;
                            break;
                        }
                    }
                    if (shouldAdd) {
                        params.put(key, value);
                    }
                }
            }

            this.params = params;
            return params;
        }

        /**
         * 追加方法参数集合。通过 {@code params} 记录键值映射。
         *
         * @param url 本次操作使用的 URL
         * @param params 参数集合
         * @param methods 方法集合
         */
        private void appendMethodParams(URL url, Map<String, String> params, String[] methods, String p) {
            if (methods != null) {
                for (String method : methods) {
                    String mValue = url.getMethodParameterStrict(method, p);
                    if (StringUtils.isNotEmpty(mValue)) {
                        params.put(method + DOT_SEPARATOR + p, mValue);
                    }
                }
            }
        }

        /**
         * 其中构造匹配键的步骤交给 {@link #buildMatchKey}。
         *
         * Initialize necessary caches right after deserialization on the consumer side
         */
        protected void init() {
            buildMatchKey();
            buildServiceKey(name, group, version);
            // init method params
            this.methodParams = URLParam.initMethodParameters(params);
            // Actually, consumer params is empty after deserialized on the consumer side, so no need to initialize.
            // Check how InstanceAddressURL operates on consumer url for more detail.
            //            this.consumerMethodParams = URLParam.initMethodParameters(consumerParams);
            // no need to init numbers for it's only for cache purpose
        }

        /**
         * 读取匹配键。匹配键有值时返回 {@code matchKey}。
         *
         * @return 匹配键
         */
        public String getMatchKey() {
            if (matchKey != null) {
                return matchKey;
            }
            buildMatchKey();
            return matchKey;
        }

        /**
         * 构造匹配键。其中读取服务键的步骤交给 {@link #getServiceKey}。
         */
        private String buildMatchKey() {
            matchKey = getServiceKey();
            if (StringUtils.isNotEmpty(protocol)) {
                matchKey = getServiceKey() + GROUP_CHAR_SEPARATOR + protocol;
            }
            return matchKey;
        }

        /**
         * 匹配带协议的服务键。
         * 判定条件为 {@code ProtocolServiceKey.Matcher.isMatch(protocolServiceKey, getProtocolServiceKey())}。
         *
         * @param protocolServiceKey 带协议的服务键
         * @return 条件是否成立
         */
        public boolean matchProtocolServiceKey(ProtocolServiceKey protocolServiceKey) {
            return ProtocolServiceKey.Matcher.isMatch(protocolServiceKey, getProtocolServiceKey());
        }

        /**
         * 读取带协议的服务键。带协议的服务键有值时返回 {@code protocolServiceKey}。
         *
         * @return 带协议的服务键
         */
        public ProtocolServiceKey getProtocolServiceKey() {
            if (protocolServiceKey != null) {
                return protocolServiceKey;
            }
            protocolServiceKey = new ProtocolServiceKey(name, version, group, protocol);
            return protocolServiceKey;
        }

        /**
         * 将 {@code URL.buildKey(name, group, version)} 保存到字段 {@code serviceKey}。
         *
         * @param name 名称
         * @param group 分组
         * @param version 版本
         */
        private String buildServiceKey(String name, String group, String version) {
            this.serviceKey = URL.buildKey(name, group, version);
            return this.serviceKey;
        }

        /**
         * 读取服务键。服务键有值时返回 {@code serviceKey}。
         *
         * @return 服务键
         */
        public String getServiceKey() {
            if (serviceKey != null) {
                return serviceKey;
            }
            buildServiceKey(name, group, version);
            return serviceKey;
        }

        /**
         * 读取名称。
         *
         * @return 名称
         */
        public String getName() {
            return name;
        }

        /**
         * 设置名称。
         *
         * @param name 名称
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * 读取分组。
         *
         * @return 分组
         */
        public String getGroup() {
            return group;
        }

        /**
         * 设置分组。
         *
         * @param group 分组
         */
        public void setGroup(String group) {
            this.group = group;
        }

        /**
         * 读取版本。
         *
         * @return 版本
         */
        public String getVersion() {
            return version;
        }

        /**
         * 设置版本。
         *
         * @param version 版本
         */
        public void setVersion(String version) {
            this.version = version;
        }

        /**
         * 读取路径。
         *
         * @return 路径
         */
        public String getPath() {
            return path;
        }

        /**
         * 设置路径。
         *
         * @param path 路径
         */
        public void setPath(String path) {
            this.path = path;
        }

        /**
         * 读取协议。
         *
         * @return 协议
         */
        public String getProtocol() {
            return protocol;
        }

        /**
         * 设置协议。
         *
         * @param protocol 协议
         */
        public void setProtocol(String protocol) {
            this.protocol = protocol;
        }

        /**
         * 读取端口。
         *
         * @return 端口
         */
        public int getPort() {
            return port;
        }

        /**
         * 设置端口。
         *
         * @param port 端口
         */
        public void setPort(int port) {
            this.port = port;
        }

        /**
         * 读取参数集合。参数集合为空时返回 {@code Collections.emptyMap()}。
         *
         * @return 参数集合
         */
        public Map<String, String> getParams() {
            if (params == null) {
                return Collections.emptyMap();
            }
            return params;
        }

        /**
         * 设置参数集合。
         *
         * @param params 参数集合
         */
        public void setParams(Map<String, String> params) {
            this.params = params;
        }

        /**
         * 相关处理委托给 {@code allParams.putAll}。
         */
        @Transient
        public Map<String, String> getAllParams() {
            if (consumerParams != null) {
                Map<String, String> allParams =
                        new HashMap<>((int) ((params.size() + consumerParams.size()) / 0.75f + 1));
                allParams.putAll(params);
                allParams.putAll(consumerParams);
                return allParams;
            }
            return params;
        }

        /**
         * 读取参数。
         *
         * @param key 键
         * @return 参数
         */
        public String getParameter(String key) {
            if (consumerParams != null) {
                String value = consumerParams.get(key);
                if (value != null) {
                    return value;
                }
            }
            return params.get(key);
        }

        /**
         * 读取方法参数。值有值时返回 {@code value}。
         *
         * @param method 方法
         * @param key 键
         * @param defaultValue 缺省值
         * @return 方法参数
         */
        public String getMethodParameter(String method, String key, String defaultValue) {
            String value = getMethodParameter(method, key, consumerMethodParams);
            if (value != null) {
                return value;
            }
            value = getMethodParameter(method, key, methodParams);
            return value == null ? defaultValue : value;
        }

        /**
         * 读取方法参数。映射表为空时返回 {@code value}。
         *
         * @param method 方法
         * @param key 键
         * @param map 映射表
         * @return 方法参数
         */
        private String getMethodParameter(String method, String key, Map<String, Map<String, String>> map) {
            String value = null;
            if (map == null) {
                return value;
            }

            Map<String, String> keyMap = map.get(method);
            if (keyMap != null) {
                value = keyMap.get(key);
            }
            return value;
        }

        /**
         * 检查当前对象是否包含方法参数。其中读取方法参数的步骤交给 {@code getMethodParameter}。
         *
         * @param method 方法
         * @param key 键
         * @return 条件是否成立
         */
        public boolean hasMethodParameter(String method, String key) {
            String value = this.getMethodParameter(method, key, (String) null);
            return StringUtils.isNotEmpty(value);
        }

        /**
         * 检查当前对象是否包含方法参数。相关处理委托给 {@code consumerMethodParams.containsKey}。
         *
         * @param method 方法
         * @return 条件是否成立
         */
        public boolean hasMethodParameter(String method) {
            return (consumerMethodParams != null && consumerMethodParams.containsKey(method))
                    || (methodParams != null && methodParams.containsKey(method));
        }

        /**
         * 结果取自 {@code this.getMatchKey() + port + path + new TreeMap<>(getParams())}。
         */
        public String toDescString() {
            return this.getMatchKey() + port + path + new TreeMap<>(getParams());
        }

        /**
         * 将 {@code URLParam.initMethodParameters(consumerParams)} 保存到字段 {@code consumerMethodParams}。
         *
         * @param key 键
         * @param value 值
         */
        public void addParameter(String key, String value) {
            if (consumerParams != null) {
                this.consumerParams.put(key, value);
            }
            // refresh method params
            consumerMethodParams = URLParam.initMethodParameters(consumerParams);
        }

        /**
         * 将 {@code URLParam.initMethodParameters(consumerParams)} 保存到字段 {@code consumerMethodParams}。
         *
         * @param key 键
         * @param value 值
         */
        public void addParameterIfAbsent(String key, String value) {
            if (consumerParams != null) {
                this.consumerParams.putIfAbsent(key, value);
            }
            // refresh method params
            consumerMethodParams = URLParam.initMethodParameters(consumerParams);
        }

        /**
         * 添加消费者参数集合。相关处理委托给 {@code URLParam.initMethodParameters}。
         *
         * @param params 参数集合
         */
        public void addConsumerParams(Map<String, String> params) {
            // copy once for one service subscription
            if (consumerParams == null) {
                consumerParams = new ConcurrentHashMap<>(params);
                // init method params
                consumerMethodParams = URLParam.initMethodParameters(consumerParams);
            }
        }

        /**
         * 返回路径中使用 {@code numbers} 作为结果。
         */
        public Map<String, Number> getNumbers() {
            // concurrent initialization is tolerant
            if (numbers == null) {
                numbers = new ConcurrentHashMap<>();
            }
            return numbers;
        }

        /**
         * 返回路径中使用 {@code methodNumbers} 作为结果。
         */
        public Map<String, Map<String, Number>> getMethodNumbers() {
            if (methodNumbers == null) { // concurrent initialization is tolerant
                methodNumbers = new ConcurrentHashMap<>();
            }
            return methodNumbers;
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
         * 按本类型的相等规则比较两个对象。
         *
         * @param obj 对象
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object obj) {
            if (obj == null) {
                return false;
            }
            if (!(obj instanceof ServiceInfo)) {
                return false;
            }

            ServiceInfo serviceInfo = (ServiceInfo) obj;
            /**
             * Equals to Objects.equals(this.getMatchKey(), serviceInfo.getMatchKey()), but match key will not get initialized
             * on json deserialization.
             */
            return Objects.equals(this.getVersion(), serviceInfo.getVersion())
                    && Objects.equals(this.getGroup(), serviceInfo.getGroup())
                    && Objects.equals(this.getName(), serviceInfo.getName())
                    && Objects.equals(this.getProtocol(), serviceInfo.getProtocol())
                    && Objects.equals(this.getPort(), serviceInfo.getPort())
                    && this.getParams().equals(serviceInfo.getParams());
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。其中读取版本的步骤交给 {@link #getVersion}。
         */
        @Override
        public int hashCode() {
            return Objects.hash(getVersion(), getGroup(), getName(), getProtocol(), getPort(), getParams());
        }

        /**
         * 转换为字符串。结果取自 {@code getMatchKey()}。
         */
        @Override
        public String toString() {
            return getMatchKey();
        }

        /**
         * 转换为完整字符串。
         */
        public String toFullString() {
            return "service{" + "name='"
                    + name + "'," + "group='"
                    + group + "'," + "version='"
                    + version + "'," + "protocol='"
                    + protocol + "'," + "port='"
                    + port + "'," + "params="
                    + params + "," + "}";
        }
    }

    /**
     * 服务元数据中的 {@code URLComparator}。承接 {@code Comparator} 的约定。
     */
    static class URLComparator implements Comparator<URL> {

        public static final URLComparator INSTANCE = new URLComparator();

        /**
         * 结果取自 {@code o1.toFullString().compareTo(o2.toFullString())}。
         */
        @Override
        public int compare(URL o1, URL o2) {
            return o1.toFullString().compareTo(o2.toFullString());
        }
    }
}
