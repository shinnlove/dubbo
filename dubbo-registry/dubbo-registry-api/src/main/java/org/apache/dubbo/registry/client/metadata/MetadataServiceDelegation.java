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
package org.apache.dubbo.registry.client.metadata;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.resource.Disposable;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metadata.InstanceMetadataChangedListener;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.metadata.MetadataService;
import org.apache.dubbo.registry.client.ServiceDiscovery;
import org.apache.dubbo.registry.support.RegistryManager;
import org.apache.dubbo.remoting.http12.HttpStatus;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.rest.OpenAPIRequest;
import org.apache.dubbo.remoting.http12.rest.OpenAPIService;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.protocol.tri.TripleProtocol;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static java.util.Collections.emptySortedSet;
import static java.util.Collections.unmodifiableSortedSet;
import static org.apache.dubbo.common.URL.buildKey;
import static org.apache.dubbo.common.constants.CommonConstants.PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_FAILED_LOAD_METADATA;
import static org.apache.dubbo.common.utils.CollectionUtils.isEmpty;

/**
 * 应用实例元数据中的 {@code MetadataServiceDelegation}。
 * 承接 {@link org.apache.dubbo.metadata.MetadataService} 的约定。
 * 主要处理入口为 {@code exportInstanceMetadata}。
 *
 * Implementation providing remote RPC service to facilitate the query of metadata information.
 */
public class MetadataServiceDelegation implements MetadataService, Disposable {
    /** 记录 MetadataServiceDelegation 的运行日志。 */
    ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /** 注册中心管理器。 */
    private final RegistryManager registryManager;

    /** 实例元数据变化监听器映射表的索引，映射类型为 {@code ConcurrentMap<String, InstanceMetadataChangedListener>}。 */
    private final ConcurrentMap<String, InstanceMetadataChangedListener> instanceMetadataChangedListenerMap =
            new ConcurrentHashMap<>();

    /** URL。由 {@link #setMetadataURL} 更新，{@link #getMetadataURL} 读取。 */
    private URL url;
    // works only for DNS service discovery
    /** 实例元数据。由 {@link #exportInstanceMetadata} 更新，{@link #getAndListenInstanceMetadata} 读取。 */
    private String instanceMetadata;

    public static final String VERSION = "1.0.0";

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public MetadataServiceDelegation(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        registryManager = RegistryManager.getInstance(applicationModel);
    }

    /**
     * 结果取自 {@code ApplicationModel.ofNullable(applicationModel).getApplicationName()}。
     *
     * Gets the current Dubbo Service name
     *
     * @return non-null
     * @see org.apache.dubbo.metadata.MetadataService#serviceName
     */
    @Override
    public String serviceName() {
        return ApplicationModel.ofNullable(applicationModel).getApplicationName();
    }

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.metadata.MetadataService#getMetadataURL
     */
    @Override
    public URL getMetadataURL() {
        return url;
    }

    /**
     * 设置URL。
     *
     * @param url 本次操作使用的 URL
     */
    public void setMetadataURL(URL url) {
        this.url = url;
    }

    /**
     * 结果取自 {@code getAllUnmodifiableSubscribedURLs()}。
     *
     * @see org.apache.dubbo.metadata.MetadataService#getSubscribedURLs
     */
    @Override
    public SortedSet<String> getSubscribedURLs() {
        return getAllUnmodifiableSubscribedURLs();
    }

    /**
     * 内部调用 {@link #joinNonMetadataServiceUrls}。
     */
    private SortedSet<String> getAllUnmodifiableServiceURLs() {
        SortedSet<URL> bizURLs = new TreeSet<>(URLComparator.INSTANCE);
        List<ServiceDiscovery> serviceDiscoveries = registryManager.getServiceDiscoveries();
        for (ServiceDiscovery sd : serviceDiscoveries) {
            MetadataInfo metadataInfo = sd.getLocalMetadata();
            Map<String, SortedSet<URL>> serviceURLs = metadataInfo.getExportedServiceURLs();
            joinNonMetadataServiceUrls(bizURLs, serviceURLs);
        }
        return MetadataService.toSortedStrings(bizURLs);
    }

    /**
     * {@code serviceURLs}为空时直接结束处理。通过 {@code bizURLs} 追加条目。
     */
    private void joinNonMetadataServiceUrls(SortedSet<URL> bizURLs, Map<String, SortedSet<URL>> serviceURLs) {
        if (serviceURLs == null) {
            return;
        }
        for (Map.Entry<String, SortedSet<URL>> entry : serviceURLs.entrySet()) {
            SortedSet<URL> urls = entry.getValue();
            if (urls != null) {
                for (URL url : urls) {
                    if (!MetadataService.class.getName().equals(url.getServiceInterface())) {
                        bizURLs.add(url);
                    }
                }
            }
        }
    }

    /**
     * 内部调用 {@link #joinNonMetadataServiceUrls}。
     */
    private SortedSet<String> getAllUnmodifiableSubscribedURLs() {
        SortedSet<URL> bizURLs = new TreeSet<>(URLComparator.INSTANCE);
        List<ServiceDiscovery> serviceDiscoveries = registryManager.getServiceDiscoveries();
        for (ServiceDiscovery sd : serviceDiscoveries) {
            MetadataInfo metadataInfo = sd.getLocalMetadata();
            Map<String, SortedSet<URL>> serviceURLs = metadataInfo.getSubscribedServiceURLs();
            joinNonMetadataServiceUrls(bizURLs, serviceURLs);
        }
        return MetadataService.toSortedStrings(bizURLs);
    }

    /**
     * {@code ALL_SERVICE_INTERFACES.equals(serviceInterface)} 成立时返回 {@code getAllUnmodifiableServiceURLs()}。
     * 内部调用 {@link #getAllUnmodifiableServiceURLs}。
     *
     * @param serviceInterface 服务接口
     * @param group 分组
     * @param version 版本
     * @param protocol 协议
     * @see org.apache.dubbo.metadata.MetadataService#getExportedURLs(String,String,String,String)
     */
    @Override
    public SortedSet<String> getExportedURLs(String serviceInterface, String group, String version, String protocol) {
        if (ALL_SERVICE_INTERFACES.equals(serviceInterface)) {
            return getAllUnmodifiableServiceURLs();
        }
        String serviceKey = buildKey(serviceInterface, group, version);
        return unmodifiableSortedSet(getServiceURLs(getAllServiceURLs(), serviceKey, protocol));
    }

    /**
     * 相关处理委托给 {@code allServiceURLs.putAll}。
     */
    private Map<String, SortedSet<URL>> getAllServiceURLs() {
        List<ServiceDiscovery> serviceDiscoveries = registryManager.getServiceDiscoveries();
        Map<String, SortedSet<URL>> allServiceURLs = new HashMap<>();
        for (ServiceDiscovery sd : serviceDiscoveries) {
            MetadataInfo metadataInfo = sd.getLocalMetadata();
            Map<String, SortedSet<URL>> serviceURLs = metadataInfo.getExportedServiceURLs();
            allServiceURLs.putAll(serviceURLs);
        }
        return allServiceURLs;
    }

    /**
     * 内部调用 {@link #getAllServiceURLs}。
     *
     * @see org.apache.dubbo.metadata.MetadataService#getExportedServiceURLs
     */
    @Override
    public Set<URL> getExportedServiceURLs() {
        Set<URL> set = new HashSet<>();
        registryManager.getRegistries();
        for (Map.Entry<String, SortedSet<URL>> entry : getAllServiceURLs().entrySet()) {
            set.addAll(entry.getValue());
        }
        return set;
    }

    /**
     * 读取服务定义。该实现固定返回 {@code ""}。
     *
     * @param interfaceName 接口全名
     * @param version 版本
     * @param group 分组
     * @see org.apache.dubbo.metadata.MetadataService#getServiceDefinition(String,String,String)
     */
    @Override
    public String getServiceDefinition(String interfaceName, String version, String group) {
        return "";
    }

    /**
     * 读取服务定义。该实现固定返回 {@code ""}。
     *
     * @param serviceKey 服务键
     * @see org.apache.dubbo.metadata.MetadataService#getServiceDefinition(String)
     */
    @Override
    public String getServiceDefinition(String serviceKey) {
        return "";
    }

    /**
     * 读取服务元数据。{@code StringUtils.isEmpty(revision)} 成立时返回 {@code null}。
     *
     * @param revision 元数据版本标识
     * @see org.apache.dubbo.metadata.MetadataService#getMetadataInfo
     */
    @Override
    public MetadataInfo getMetadataInfo(String revision) {
        if (StringUtils.isEmpty(revision)) {
            return null;
        }

        for (ServiceDiscovery sd : registryManager.getServiceDiscoveries()) {
            MetadataInfo metadataInfo = sd.getLocalMetadata(revision);
            if (metadataInfo != null && revision.equals(metadataInfo.getRevision())) {
                return metadataInfo;
            }
        }

        if (logger.isWarnEnabled()) {
            logger.warn(REGISTRY_FAILED_LOAD_METADATA, "", "", "metadata not found for revision: " + revision);
        }
        return null;
    }

    /**
     * 通过 {@code metadataInfos} 追加条目。
     *
     * @see org.apache.dubbo.metadata.MetadataService#getMetadataInfos
     */
    @Override
    public List<MetadataInfo> getMetadataInfos() {
        List<MetadataInfo> metadataInfos = new ArrayList<>();
        for (ServiceDiscovery sd : registryManager.getServiceDiscoveries()) {
            metadataInfos.add(sd.getLocalMetadata());
        }
        return metadataInfos;
    }

    /**
     * 设置实例元数据。
     *
     * @param instanceMetadata 实例元数据
     * @see org.apache.dubbo.metadata.MetadataService#exportInstanceMetadata
     */
    @Override
    public void exportInstanceMetadata(String instanceMetadata) {
        this.instanceMetadata = instanceMetadata;
    }

    /**
     * 读取实例元数据变化监听器映射表。
     *
     * @see org.apache.dubbo.metadata.MetadataService#getInstanceMetadataChangedListenerMap
     */
    @Override
    public Map<String, InstanceMetadataChangedListener> getInstanceMetadataChangedListenerMap() {
        return instanceMetadataChangedListenerMap;
    }

    /**
     * 通过 {@code instanceMetadataChangedListenerMap} 记录键值映射。
     *
     * @param consumerId 消费者标识
     * @param listener 监听器
     * @see org.apache.dubbo.metadata.MetadataService#getAndListenInstanceMetadata
     */
    @Override
    public String getAndListenInstanceMetadata(String consumerId, InstanceMetadataChangedListener listener) {
        instanceMetadataChangedListenerMap.put(consumerId, listener);
        return instanceMetadata;
    }

    /**
     * 读取打开API。相关处理委托给 {@code applicationModel.getBean}。
     *
     * @param request 请求
     * @see org.apache.dubbo.metadata.MetadataService#getOpenAPI
     */
    @Override
    public String getOpenAPI(OpenAPIRequest request) {
        if (TripleProtocol.OPENAPI_ENABLED) {
            OpenAPIService openAPIService = applicationModel.getBean(OpenAPIService.class);
            if (openAPIService != null) {
                return openAPIService.getDocument(request);
            }
        }

        throw new HttpStatusException(HttpStatus.NOT_FOUND.getCode(), "OpenAPI is not available");
    }

    /**
     * {@code isEmpty(serviceURLs)} 成立时返回 {@code emptySortedSet()}。
     * 相关处理委托给 {@code MetadataService.toSortedStrings}。
     *
     * @param serviceKey 服务键
     * @param protocol 协议
     */
    private SortedSet<String> getServiceURLs(
            Map<String, SortedSet<URL>> exportedServiceURLs, String serviceKey, String protocol) {

        SortedSet<URL> serviceURLs = exportedServiceURLs.get(serviceKey);

        if (isEmpty(serviceURLs)) {
            return emptySortedSet();
        }

        return MetadataService.toSortedStrings(serviceURLs.stream().filter(url -> isAcceptableProtocol(protocol, url)));
    }

    /**
     * 相关处理委托给 {@code url.getParameter}。
     *
     * @param protocol 协议
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    private boolean isAcceptableProtocol(String protocol, URL url) {
        return protocol == null
                || protocol.equals(url.getParameter(PROTOCOL_KEY))
                || protocol.equals(url.getProtocol());
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.common.resource.Disposable#destroy
     */
    @Override
    public void destroy() {}

    /**
     * 应用实例元数据中的 {@code URLComparator}。承接 {@code Comparator} 的约定。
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
