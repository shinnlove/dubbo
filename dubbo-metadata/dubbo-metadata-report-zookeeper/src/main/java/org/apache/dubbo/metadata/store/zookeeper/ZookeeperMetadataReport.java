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
package org.apache.dubbo.metadata.store.zookeeper;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigItem;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metadata.MappingChangedEvent;
import org.apache.dubbo.metadata.MappingListener;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.metadata.report.identifier.BaseMetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.KeyTypeEnum;
import org.apache.dubbo.metadata.report.identifier.MetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.ServiceMetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.SubscriberMetadataIdentifier;
import org.apache.dubbo.metadata.report.support.AbstractMetadataReport;
import org.apache.dubbo.remoting.zookeeper.curator5.DataListener;
import org.apache.dubbo.remoting.zookeeper.curator5.EventType;
import org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient;
import org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClientManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.apache.zookeeper.data.Stat;

import static org.apache.dubbo.common.constants.CommonConstants.PATH_SEPARATOR;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_ZOOKEEPER_EXCEPTION;
import static org.apache.dubbo.metadata.ServiceNameMapping.DEFAULT_MAPPING_GROUP;
import static org.apache.dubbo.metadata.ServiceNameMapping.getAppNames;

/**
 * 服务元数据中的 {@code ZookeeperMetadataReport}。
 * 承接 {@link org.apache.dubbo.metadata.report.support.AbstractMetadataReport} 的约定。
 * 主要处理入口为 {@code buildPathKey}。
 */
public class ZookeeperMetadataReport extends AbstractMetadataReport {

    /** 记录 ZookeeperMetadataReport 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ZookeeperMetadataReport.class);

    /** 根节点。保存 {@link #toRootDir} 返回的值。 */
    private final String root;

    /** 由 {@link #destroy} 更新的状态。 */
    ZookeeperClient zkClient;

    /** {@code casListenerMap}的索引，映射类型为 {@code ConcurrentMap<String, MappingDataListener>}。 */
    private ConcurrentMap<String, MappingDataListener> casListenerMap = new ConcurrentHashMap<>();

    /**
     * 使用URL、ZooKeeper客户端管理器 创建 {@code ZookeeperMetadataReport}。
     *
     * @param url 本次操作使用的 URL
     * @param zookeeperClientManager ZooKeeper客户端管理器
     */
    public ZookeeperMetadataReport(URL url, ZookeeperClientManager zookeeperClientManager) {
        super(url);
        if (url.isAnyHost()) {
            throw new IllegalStateException("registry address == null");
        }
        String group = url.getGroup(DEFAULT_ROOT);
        if (!group.startsWith(PATH_SEPARATOR)) {
            group = PATH_SEPARATOR + group;
        }
        this.root = group;
        zkClient = zookeeperClientManager.connect(url);
    }

    /**
     * {@code root.equals(PATH_SEPARATOR)} 成立时返回 {@code root}。
     */
    protected String toRootDir() {
        if (root.equals(PATH_SEPARATOR)) {
            return root;
        }
        return root + PATH_SEPARATOR;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code storeMetadata(providerMetadataIdentifier, serviceDefinitions)}。
     *
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doStoreProviderMetadata
     */
    @Override
    protected void doStoreProviderMetadata(MetadataIdentifier providerMetadataIdentifier, String serviceDefinitions) {
        storeMetadata(providerMetadataIdentifier, serviceDefinitions);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code storeMetadata(consumerMetadataIdentifier, value)}。
     *
     * @param value 值
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doStoreConsumerMetadata
     */
    @Override
    protected void doStoreConsumerMetadata(MetadataIdentifier consumerMetadataIdentifier, String value) {
        storeMetadata(consumerMetadataIdentifier, value);
    }

    /**
     * 保存元数据。
     * 具体调用 {@code zkClient.createOrUpdate(getNodePath(metadataIdentifier), URL.encode(url.toFullString()), false)}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doSaveMetadata
     */
    @Override
    protected void doSaveMetadata(ServiceMetadataIdentifier metadataIdentifier, URL url) {
        zkClient.createOrUpdate(getNodePath(metadataIdentifier), URL.encode(url.toFullString()), false);
    }

    /**
     * 移除元数据。具体调用 {@code zkClient.delete(getNodePath(metadataIdentifier))}。
     *
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doRemoveMetadata
     */
    @Override
    protected void doRemoveMetadata(ServiceMetadataIdentifier metadataIdentifier) {
        zkClient.delete(getNodePath(metadataIdentifier));
    }

    /**
     * {@code StringUtils.isEmpty(content)} 成立时返回 {@code Collections.emptyList()}。
     * 其中读取节点路径的步骤交给 {@link #getNodePath}。
     *
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doGetExportedURLs
     */
    @Override
    protected List<String> doGetExportedURLs(ServiceMetadataIdentifier metadataIdentifier) {
        String content = zkClient.getContent(getNodePath(metadataIdentifier));
        if (StringUtils.isEmpty(content)) {
            return Collections.emptyList();
        }
        return new ArrayList<>(Collections.singletonList(URL.decode(content)));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code zkClient.createOrUpdate(getNodePath(subscriberMetadataIdentifier), urls, false)}。
     *
     * @param urls URL集合
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doSaveSubscriberData(org.apache.dubbo.metadata.report.identifier.SubscriberMetadataIdentifier,String)
     */
    @Override
    protected void doSaveSubscriberData(SubscriberMetadataIdentifier subscriberMetadataIdentifier, String urls) {
        zkClient.createOrUpdate(getNodePath(subscriberMetadataIdentifier), urls, false);
    }

    /**
     * 结果取自 {@code zkClient.getContent(getNodePath(subscriberMetadataIdentifier))}。
     *
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doGetSubscribedURLs
     */
    @Override
    protected String doGetSubscribedURLs(SubscriberMetadataIdentifier subscriberMetadataIdentifier) {
        return zkClient.getContent(getNodePath(subscriberMetadataIdentifier));
    }

    /**
     * 读取服务定义。结果取自 {@code zkClient.getContent(getNodePath(metadataIdentifier))}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#getServiceDefinition
     */
    @Override
    public String getServiceDefinition(MetadataIdentifier metadataIdentifier) {
        return zkClient.getContent(getNodePath(metadataIdentifier));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code zkClient.createOrUpdate(getNodePath(metadataIdentifier), v, false)}。
     */
    private void storeMetadata(MetadataIdentifier metadataIdentifier, String v) {
        zkClient.createOrUpdate(getNodePath(metadataIdentifier), v, false);
    }

    /**
     * 读取节点路径。
     * 结果取自 {@code toRootDir() + metadataIdentifier.getUniqueKey(KeyTypeEnum.PATH)}。
     *
     * @return 节点路径
     */
    String getNodePath(BaseMetadataIdentifier metadataIdentifier) {
        return toRootDir() + metadataIdentifier.getUniqueKey(KeyTypeEnum.PATH);
    }

    /**
     * 发布应用元数据。其中读取节点路径的步骤交给 {@link #getNodePath}。
     *
     * @param metadataInfo 服务元数据
     * @see org.apache.dubbo.metadata.report.MetadataReport#publishAppMetadata
     */
    @Override
    public void publishAppMetadata(SubscriberMetadataIdentifier identifier, MetadataInfo metadataInfo) {
        String path = getNodePath(identifier);
        if (StringUtils.isBlank(zkClient.getContent(path)) && StringUtils.isNotEmpty(metadataInfo.getContent())) {
            zkClient.createOrUpdate(path, metadataInfo.getContent(), false);
        }
    }

    /**
     * 其中读取节点路径的步骤交给 {@link #getNodePath}。
     *
     * @param metadataInfo 服务元数据
     * @see org.apache.dubbo.metadata.report.MetadataReport#unPublishAppMetadata
     */
    @Override
    public void unPublishAppMetadata(SubscriberMetadataIdentifier identifier, MetadataInfo metadataInfo) {
        String path = getNodePath(identifier);
        if (StringUtils.isNotEmpty(zkClient.getContent(path))) {
            zkClient.delete(path);
        }
    }

    /**
     * 读取应用元数据。其中读取节点路径的步骤交给 {@link #getNodePath}。
     *
     * @param instanceMetadata 实例元数据
     * @see org.apache.dubbo.metadata.report.MetadataReport#getAppMetadata
     */
    @Override
    public MetadataInfo getAppMetadata(SubscriberMetadataIdentifier identifier, Map<String, String> instanceMetadata) {
        String content = zkClient.getContent(getNodePath(identifier));
        return JsonUtils.toJavaObject(content, MetadataInfo.class);
    }

    /**
     * 读取服务应用映射。其中构造路径键的步骤交给 {@link #buildPathKey}。
     *
     * @param serviceKey 服务键
     * @param listener 监听器
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.metadata.report.MetadataReport#getServiceAppMapping(String,org.apache.dubbo.metadata.MappingListener,org.apache.dubbo.common.URL)
     */
    @Override
    public Set<String> getServiceAppMapping(String serviceKey, MappingListener listener, URL url) {
        String path = buildPathKey(DEFAULT_MAPPING_GROUP, serviceKey);
        MappingDataListener mappingDataListener = ConcurrentHashMapUtils.computeIfAbsent(casListenerMap, path, _k -> {
            MappingDataListener newMappingListener = new MappingDataListener(serviceKey, path);
            zkClient.addDataListener(path, newMappingListener);
            return newMappingListener;
        });
        mappingDataListener.addListener(listener);
        return getAppNames(zkClient.getContent(path));
    }

    /**
     * 移除服务应用映射监听器。其中构造路径键的步骤交给 {@link #buildPathKey}。
     *
     * @param serviceKey 服务键
     * @param listener 监听器
     * @see org.apache.dubbo.metadata.report.MetadataReport#removeServiceAppMappingListener
     */
    @Override
    public void removeServiceAppMappingListener(String serviceKey, MappingListener listener) {
        String path = buildPathKey(DEFAULT_MAPPING_GROUP, serviceKey);
        if (null != casListenerMap.get(path)) {
            removeCasServiceMappingListener(path, listener);
        }
    }

    /**
     * 读取服务应用映射。其中构造路径键的步骤交给 {@link #buildPathKey}。
     *
     * @param serviceKey 服务键
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.metadata.report.MetadataReport#getServiceAppMapping(String,org.apache.dubbo.common.URL)
     */
    @Override
    public Set<String> getServiceAppMapping(String serviceKey, URL url) {
        String path = buildPathKey(DEFAULT_MAPPING_GROUP, serviceKey);
        return getAppNames(zkClient.getContent(path));
    }

    /**
     * 其中构造路径键的步骤交给 {@link #buildPathKey}。
     *
     * @param serviceKey 服务键
     * @param group 分组
     * @see org.apache.dubbo.metadata.report.MetadataReport#getConfigItem
     */
    @Override
    public ConfigItem getConfigItem(String serviceKey, String group) {
        String path = buildPathKey(group, serviceKey);
        return zkClient.getConfigItem(path);
    }

    /**
     * 注册服务应用映射。其中构造路径键的步骤交给 {@link #buildPathKey}。
     *
     * @param key 键
     * @param group 分组
     * @param content 内容
     * @see org.apache.dubbo.metadata.report.MetadataReport#registerServiceAppMapping(String,String,String,Object)
     */
    @Override
    public boolean registerServiceAppMapping(String key, String group, String content, Object ticket) {
        try {
            if (ticket != null && !(ticket instanceof Stat)) {
                throw new IllegalArgumentException("zookeeper publishConfigCas requires stat type ticket");
            }
            String pathKey = buildPathKey(group, key);
            zkClient.createOrUpdate(pathKey, content, false, ticket == null ? null : ((Stat) ticket).getVersion());
            return true;
        } catch (Exception e) {
            logger.warn(REGISTRY_ZOOKEEPER_EXCEPTION, "", "", "zookeeper publishConfigCas failed.", e);
            return false;
        }
    }

    /**
     * 将 {@code null} 保存到字段 {@code zkClient}。
     *
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#destroy
     */
    @Override
    public void destroy() {
        super.destroy();
        // release zk client reference, but should not close it
        zkClient = null;
    }

    /**
     * 构造路径键。内部调用 {@link #toRootDir}。
     *
     * @param group 分组
     * @param serviceKey 服务键
     */
    private String buildPathKey(String group, String serviceKey) {
        return toRootDir() + group + PATH_SEPARATOR + serviceKey;
    }

    /**
     * 相关处理委托给 {@code mappingDataListener.removeListener}。
     *
     * @param path 路径
     * @param listener 监听器
     */
    private void removeCasServiceMappingListener(String path, MappingListener listener) {
        MappingDataListener mappingDataListener = casListenerMap.get(path);
        mappingDataListener.removeListener(listener);
        if (mappingDataListener.isEmpty()) {
            zkClient.removeDataListener(path, mappingDataListener);
            casListenerMap.remove(path, mappingDataListener);
        }
    }

    /**
     * 服务元数据中的监听器。
     * 承接 {@link org.apache.dubbo.remoting.zookeeper.curator5.DataListener} 的约定。
     */
    private static class MappingDataListener implements DataListener {

        /** 服务键。 */
        private String serviceKey;

        /** 路径。 */
        private String path;

        /** 监听器集合。 */
        private Set<MappingListener> listeners;

        /**
         * 构造时保存服务键、路径。
         *
         * @param serviceKey 服务键
         * @param path 路径
         */
        public MappingDataListener(String serviceKey, String path) {
            this.serviceKey = serviceKey;
            this.path = path;
            this.listeners = new HashSet<>();
        }

        /**
         * 添加监听器。具体调用 {@code this.listeners.add(listener)}。
         *
         * @param listener 监听器
         */
        public void addListener(MappingListener listener) {
            this.listeners.add(listener);
        }

        /**
         * 移除监听器。具体调用 {@code this.listeners.remove(listener)}。
         *
         * @param listener 监听器
         */
        public void removeListener(MappingListener listener) {
            this.listeners.remove(listener);
        }

        /**
         * 判断空值条件是否成立。判定条件为 {@code listeners.isEmpty()}。
         *
         * @return 条件是否成立
         */
        public boolean isEmpty() {
            return listeners.isEmpty();
        }

        /**
         * {@code !this.path.equals(path)} 成立时直接结束处理。
         * 相关处理委托给 {@code listeners.forEach}。
         *
         * @param path 路径
         * @param value 值
         * @param eventType 事件类型
         * @see org.apache.dubbo.remoting.zookeeper.curator5.DataListener#dataChanged
         */
        @Override
        public void dataChanged(String path, Object value, EventType eventType) {
            if (!this.path.equals(path)) {
                return;
            }
            if (EventType.NodeCreated != eventType && EventType.NodeDataChanged != eventType) {
                return;
            }

            Set<String> apps = getAppNames((String) value);

            MappingChangedEvent event = new MappingChangedEvent(serviceKey, apps);

            listeners.forEach(mappingListener -> mappingListener.onEvent(event));
        }
    }
}
