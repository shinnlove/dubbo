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
package org.apache.dubbo.metadata.store.nacos;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigChangeType;
import org.apache.dubbo.common.config.configcenter.ConfigChangedEvent;
import org.apache.dubbo.common.config.configcenter.ConfigItem;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.constants.LoggerCodeConstants;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.common.utils.MD5Utils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metadata.MappingChangedEvent;
import org.apache.dubbo.metadata.MappingListener;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.metadata.ServiceNameMapping;
import org.apache.dubbo.metadata.report.identifier.BaseMetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.KeyTypeEnum;
import org.apache.dubbo.metadata.report.identifier.MetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.ServiceMetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.SubscriberMetadataIdentifier;
import org.apache.dubbo.metadata.report.support.AbstractMetadataReport;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executor;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.PropertyKeyConst;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.AbstractSharedListener;
import com.alibaba.nacos.api.exception.NacosException;

import static com.alibaba.nacos.api.PropertyKeyConst.SERVER_ADDR;
import static com.alibaba.nacos.client.constant.Constants.HealthCheck.UP;
import static org.apache.dubbo.common.constants.CommonConstants.GROUP_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_ERROR_NACOS;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_INTERRUPTED;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_NACOS_EXCEPTION;
import static org.apache.dubbo.common.constants.RemotingConstants.BACKUP_KEY;
import static org.apache.dubbo.common.utils.StringConstantFieldValuePredicate.of;
import static org.apache.dubbo.common.utils.StringUtils.HYPHEN_CHAR;
import static org.apache.dubbo.metadata.MetadataConstants.REPORT_CONSUMER_URL_KEY;
import static org.apache.dubbo.metadata.ServiceNameMapping.DEFAULT_MAPPING_GROUP;
import static org.apache.dubbo.metadata.ServiceNameMapping.getAppNames;

/**
 * 服务元数据中的 {@code NacosMetadataReport}。
 * 承接 {@link org.apache.dubbo.metadata.report.support.AbstractMetadataReport} 的约定。
 * 主要处理入口为 {@code buildConfigService}。
 *
 * metadata report impl for nacos
 */
public class NacosMetadataReport extends AbstractMetadataReport {

    /** 配置服务。 */
    private NacosConfigServiceWrapper configService;

    /**
     * 分组。
     *
     * The group used to store metadata in Nacos
     */
    private String group;

    /** {@code watchListenerMap}的索引，映射类型为 {@code ConcurrentHashMap<String, NacosConfigListener>}。 */
    private ConcurrentHashMap<String, NacosConfigListener> watchListenerMap = new ConcurrentHashMap<>();

    /** {@code casListenerMap}的索引，映射类型为 {@code ConcurrentHashMap<String, MappingDataListener>}。 */
    private ConcurrentHashMap<String, MappingDataListener> casListenerMap = new ConcurrentHashMap<>();

    /** 在 {@link #getConfigItem} 中通过 {@code getMd5} 访问的 {@code MD5Utils}。 */
    private MD5Utils md5Utils = new MD5Utils();

    /** 参数键，取值为 {@code "nacos.retry"}。 */
    private static final String NACOS_RETRY_KEY = "nacos.retry";

    /** 参数键，取值为 {@code "nacos.retry-wait"}。 */
    private static final String NACOS_RETRY_WAIT_KEY = "nacos.retry-wait";

    /** 参数键，取值为 {@code "nacos.check"}。 */
    private static final String NACOS_CHECK_KEY = "nacos.check";

    /**
     * 使用URL 创建 {@code NacosMetadataReport}。
     *
     * @param url 本次操作使用的 URL
     */
    public NacosMetadataReport(URL url) {
        super(url);
        this.configService = buildConfigService(url);
        group = url.getParameter(GROUP_KEY, DEFAULT_ROOT);
    }

    /**
     * 构造配置服务。其中构造Nacos属性集合的步骤交给 {@link #buildNacosProperties}。
     *
     * @param url 本次操作使用的 URL
     */
    private NacosConfigServiceWrapper buildConfigService(URL url) {
        Properties nacosProperties = buildNacosProperties(url);
        int retryTimes = url.getPositiveParameter(NACOS_RETRY_KEY, 10);
        int sleepMsBetweenRetries = url.getPositiveParameter(NACOS_RETRY_WAIT_KEY, 1000);
        boolean check = url.getParameter(NACOS_CHECK_KEY, true);
        ConfigService tmpConfigServices = null;
        try {
            for (int i = 0; i < retryTimes + 1; i++) {
                tmpConfigServices = NacosFactory.createConfigService(nacosProperties);
                if (!check
                        || (UP.equals(tmpConfigServices.getServerStatus()) && testConfigService(tmpConfigServices))) {
                    break;
                } else {
                    logger.warn(
                            LoggerCodeConstants.CONFIG_ERROR_NACOS,
                            "",
                            "",
                            "Failed to connect to nacos config server. "
                                    + (i < retryTimes
                                            ? "Dubbo will try to retry in " + sleepMsBetweenRetries + ". "
                                            : "Exceed retry max times.")
                                    + "Try times: "
                                    + (i + 1));
                }
                tmpConfigServices.shutDown();
                tmpConfigServices = null;
                Thread.sleep(sleepMsBetweenRetries);
            }
        } catch (NacosException e) {
            logger.error(CONFIG_ERROR_NACOS, "", "", e.getErrMsg(), e);
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            logger.error(INTERNAL_INTERRUPTED, "", "", "Interrupted when creating nacos config service client.", e);
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }

        if (tmpConfigServices == null) {
            logger.error(
                    CONFIG_ERROR_NACOS,
                    "",
                    "",
                    "Failed to create nacos config service client. Reason: server status check failed.");
            throw new IllegalStateException(
                    "Failed to create nacos config service client. Reason: server status check failed.");
        }

        return new NacosConfigServiceWrapper(tmpConfigServices);
    }

    /**
     * 相关处理委托给 {@code configService.getConfig}。
     *
     * @param configService 配置服务
     * @return 条件是否成立
     */
    private boolean testConfigService(ConfigService configService) {
        try {
            configService.getConfig("Dubbo-Nacos-Test", "Dubbo-Nacos-Test", 3000L);
            return true;
        } catch (NacosException e) {
            return false;
        }
    }

    /**
     * 构造Nacos属性集合。内部调用 {@link #setServerAddr}。
     *
     * @param url 本次操作使用的 URL
     */
    private Properties buildNacosProperties(URL url) {
        Properties properties = new Properties();
        setServerAddr(url, properties);
        setProperties(url, properties);
        return properties;
    }

    /**
     * 通过 {@code properties} 记录键值映射。
     *
     * @param url 本次操作使用的 URL
     * @param properties 属性集合
     */
    private void setServerAddr(URL url, Properties properties) {
        StringBuilder serverAddrBuilder = new StringBuilder(url.getHost()) // Host
                .append(':')
                .append(url.getPort()); // Port
        // Append backup parameter as other servers
        String backup = url.getParameter(BACKUP_KEY);
        if (backup != null) {
            serverAddrBuilder.append(',').append(backup);
        }
        String serverAddr = serverAddrBuilder.toString();
        properties.put(SERVER_ADDR, serverAddr);
    }

    /**
     * 设置属性集合。相关处理委托给 {@code properties.putAll}。
     *
     * @param url 本次操作使用的 URL
     * @param properties 属性集合
     */
    private static void setProperties(URL url, Properties properties) {
        // Get the parameters from constants
        Map<String, String> parameters = url.getParameters(of(PropertyKeyConst.class));
        // Put all parameters
        properties.putAll(parameters);
    }

    /**
     * 相关处理委托给 {@code properties.setProperty}。
     *
     * @param url 本次操作使用的 URL
     * @param properties 属性集合
     * @param propertyName 属性名称
     */
    private static void putPropertyIfAbsent(URL url, Properties properties, String propertyName) {
        String propertyValue = url.getParameter(propertyName);
        if (StringUtils.isNotEmpty(propertyValue)) {
            properties.setProperty(propertyName, propertyValue);
        }
    }

    /**
     * 相关处理委托给 {@code properties.setProperty}。
     *
     * @param url 本次操作使用的 URL
     * @param properties 属性集合
     * @param propertyName 属性名称
     * @param defaultValue 缺省值
     */
    private static void putPropertyIfAbsent(URL url, Properties properties, String propertyName, String defaultValue) {
        String propertyValue = url.getParameter(propertyName);
        if (StringUtils.isNotEmpty(propertyValue)) {
            properties.setProperty(propertyName, propertyValue);
        } else {
            properties.setProperty(propertyName, defaultValue);
        }
    }

    /**
     * 发布应用元数据。相关处理委托给 {@code configService.publishConfig}。
     *
     * @param metadataInfo 服务元数据
     * @see org.apache.dubbo.metadata.report.MetadataReport#publishAppMetadata
     */
    @Override
    public void publishAppMetadata(SubscriberMetadataIdentifier identifier, MetadataInfo metadataInfo) {
        try {
            if (metadataInfo.getContent() != null) {
                configService.publishConfig(
                        identifier.getApplication(), identifier.getRevision(), metadataInfo.getContent());
            }
        } catch (NacosException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    /**
     * 相关处理委托给 {@code configService.removeConfig}。
     *
     * @param metadataInfo 服务元数据
     * @see org.apache.dubbo.metadata.report.MetadataReport#unPublishAppMetadata
     */
    @Override
    public void unPublishAppMetadata(SubscriberMetadataIdentifier identifier, MetadataInfo metadataInfo) {
        try {
            configService.removeConfig(identifier.getApplication(), identifier.getRevision());
        } catch (NacosException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    /**
     * 读取应用元数据。相关处理委托给 {@code configService.getConfig}。
     *
     * @param instanceMetadata 实例元数据
     * @see org.apache.dubbo.metadata.report.MetadataReport#getAppMetadata
     */
    @Override
    public MetadataInfo getAppMetadata(SubscriberMetadataIdentifier identifier, Map<String, String> instanceMetadata) {
        try {
            String content = configService.getConfig(identifier.getApplication(), identifier.getRevision(), 3000L);
            return JsonUtils.toJavaObject(content, MetadataInfo.class);
        } catch (NacosException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.storeMetadata(providerMetadataIdentifier, serviceDefinitions)}。
     *
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doStoreProviderMetadata
     */
    @Override
    protected void doStoreProviderMetadata(MetadataIdentifier providerMetadataIdentifier, String serviceDefinitions) {
        this.storeMetadata(providerMetadataIdentifier, serviceDefinitions);
    }

    /**
     * 内部调用 {@link #storeMetadata}。
     *
     * @param value 值
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doStoreConsumerMetadata
     */
    @Override
    protected void doStoreConsumerMetadata(MetadataIdentifier consumerMetadataIdentifier, String value) {
        if (getUrl().getParameter(REPORT_CONSUMER_URL_KEY, false)) {
            this.storeMetadata(consumerMetadataIdentifier, value);
        }
    }

    /**
     * 保存元数据。
     * 具体调用 {@code storeMetadata(serviceMetadataIdentifier, URL.encode(url.toFullString()))}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doSaveMetadata
     */
    @Override
    protected void doSaveMetadata(ServiceMetadataIdentifier serviceMetadataIdentifier, URL url) {
        storeMetadata(serviceMetadataIdentifier, URL.encode(url.toFullString()));
    }

    /**
     * 移除元数据。具体调用 {@code deleteMetadata(serviceMetadataIdentifier)}。
     *
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doRemoveMetadata
     */
    @Override
    protected void doRemoveMetadata(ServiceMetadataIdentifier serviceMetadataIdentifier) {
        deleteMetadata(serviceMetadataIdentifier);
    }

    /**
     * {@code StringUtils.isEmpty(content)} 成立时返回 {@code Collections.emptyList()}。
     * 其中读取配置的步骤交给 {@code getConfig}。
     *
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doGetExportedURLs
     */
    @Override
    protected List<String> doGetExportedURLs(ServiceMetadataIdentifier metadataIdentifier) {
        String content = getConfig(metadataIdentifier);
        if (StringUtils.isEmpty(content)) {
            return Collections.emptyList();
        }
        return new ArrayList<>(Arrays.asList(URL.decode(content)));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code storeMetadata(subscriberMetadataIdentifier, urlListStr)}。
     *
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doSaveSubscriberData(org.apache.dubbo.metadata.report.identifier.SubscriberMetadataIdentifier,String)
     */
    @Override
    protected void doSaveSubscriberData(SubscriberMetadataIdentifier subscriberMetadataIdentifier, String urlListStr) {
        storeMetadata(subscriberMetadataIdentifier, urlListStr);
    }

    /**
     * 结果取自 {@code getConfig(subscriberMetadataIdentifier)}。
     *
     * @see org.apache.dubbo.metadata.report.support.AbstractMetadataReport#doGetSubscribedURLs
     */
    @Override
    protected String doGetSubscribedURLs(SubscriberMetadataIdentifier subscriberMetadataIdentifier) {
        return getConfig(subscriberMetadataIdentifier);
    }

    /**
     * 读取服务定义。结果取自 {@code getConfig(metadataIdentifier)}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#getServiceDefinition
     */
    @Override
    public String getServiceDefinition(MetadataIdentifier metadataIdentifier) {
        return getConfig(metadataIdentifier);
    }

    /**
     * 注册服务应用映射。相关处理委托给 {@code configService.publishConfigCas}。
     *
     * @param key 键
     * @param group 分组
     * @param content 内容
     * @see org.apache.dubbo.metadata.report.MetadataReport#registerServiceAppMapping(String,String,String,Object)
     */
    @Override
    public boolean registerServiceAppMapping(String key, String group, String content, Object ticket) {
        try {
            if (!(ticket instanceof String)) {
                throw new IllegalArgumentException("nacos publishConfigCas requires string type ticket");
            }
            return configService.publishConfigCas(key, group, content, (String) ticket);
        } catch (NacosException e) {
            logger.warn(REGISTRY_NACOS_EXCEPTION, "", "", "nacos publishConfigCas failed.", e);
            return false;
        }
    }

    /**
     * 其中读取配置的步骤交给 {@code getConfig}。
     *
     * @param key 键
     * @param group 分组
     * @see org.apache.dubbo.metadata.report.MetadataReport#getConfigItem
     */
    @Override
    public ConfigItem getConfigItem(String key, String group) {
        String content = getConfig(key, group);
        String casMd5 = "0";
        if (StringUtils.isNotEmpty(content)) {
            casMd5 = md5Utils.getMd5(content);
        }
        return new ConfigItem(content, casMd5);
    }

    /**
     * 读取服务应用映射。内部调用 {@link #addCasServiceMappingListener}。
     *
     * allow adding listener without checking if the serviceKey is existed in the map.
     * there are multiple references which have the same serviceKey but might have multiple listeners,
     * because the extra parameters of their subscribed URLs might be different.
     *
     * @param serviceKey 服务键
     * @param listener 监听器
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.metadata.report.MetadataReport#getServiceAppMapping(String,org.apache.dubbo.metadata.MappingListener,org.apache.dubbo.common.URL)
     */
    @Override
    public Set<String> getServiceAppMapping(String serviceKey, MappingListener listener, URL url) {
        String group = DEFAULT_MAPPING_GROUP;

        addCasServiceMappingListener(serviceKey, group, listener);
        String content = getConfig(serviceKey, group);
        return ServiceNameMapping.getAppNames(content);
    }

    /**
     * 移除服务应用映射监听器。其中构造监听器键的步骤交给 {@link #buildListenerKey}。
     *
     * @param serviceKey 服务键
     * @param listener 监听器
     * @see org.apache.dubbo.metadata.report.MetadataReport#removeServiceAppMappingListener
     */
    @Override
    public void removeServiceAppMappingListener(String serviceKey, MappingListener listener) {
        String group = DEFAULT_MAPPING_GROUP;

        MappingDataListener mappingDataListener = casListenerMap.get(buildListenerKey(serviceKey, group));
        if (null != mappingDataListener) {
            removeCasServiceMappingListener(serviceKey, group, listener);
        }
    }

    /**
     * 读取服务应用映射。其中读取配置的步骤交给 {@code getConfig}。
     *
     * @param serviceKey 服务键
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.metadata.report.MetadataReport#getServiceAppMapping(String,org.apache.dubbo.common.URL)
     */
    @Override
    public Set<String> getServiceAppMapping(String serviceKey, URL url) {
        String content = getConfig(serviceKey, DEFAULT_MAPPING_GROUP);
        return ServiceNameMapping.getAppNames(content);
    }

    /**
     * 读取配置。相关处理委托给 {@code configService.getConfig}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @return 配置
     */
    private String getConfig(String dataId, String group) {
        try {
            return configService.getConfig(dataId, group);
        } catch (NacosException e) {
            logger.error(REGISTRY_NACOS_EXCEPTION, "", "", e.getMessage());
        }
        return null;
    }

    /**
     * 其中构造监听器键的步骤交给 {@link #buildListenerKey}。
     *
     * @param serviceKey 服务键
     * @param group 分组
     * @param listener 监听器
     */
    private void addCasServiceMappingListener(String serviceKey, String group, MappingListener listener) {
        MappingDataListener mappingDataListener = ConcurrentHashMapUtils.computeIfAbsent(
                casListenerMap, buildListenerKey(serviceKey, group), k -> new MappingDataListener(serviceKey, group));
        mappingDataListener.addListeners(listener);
        addListener(serviceKey, DEFAULT_MAPPING_GROUP, mappingDataListener);
    }

    /**
     * 其中构造监听器键的步骤交给 {@link #buildListenerKey}。
     *
     * @param serviceKey 服务键
     * @param group 分组
     * @param listener 监听器
     */
    private void removeCasServiceMappingListener(String serviceKey, String group, MappingListener listener) {
        MappingDataListener mappingDataListener = casListenerMap.get(buildListenerKey(serviceKey, group));
        if (mappingDataListener != null) {
            mappingDataListener.removeListeners(listener);
            if (mappingDataListener.isEmpty()) {
                removeListener(serviceKey, DEFAULT_MAPPING_GROUP, mappingDataListener);
                casListenerMap.remove(buildListenerKey(serviceKey, group), mappingDataListener);
            }
        }
    }

    /**
     * 添加监听器。其中构造监听器键的步骤交给 {@link #buildListenerKey}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     */
    public void addListener(String key, String group, ConfigurationListener listener) {
        String listenerKey = buildListenerKey(key, group);
        NacosConfigListener nacosConfigListener = ConcurrentHashMapUtils.computeIfAbsent(
                watchListenerMap, listenerKey, k -> createTargetListener(key, group));
        nacosConfigListener.addListener(listener);
        try {
            configService.addListener(key, group, nacosConfigListener);
        } catch (NacosException e) {
            logger.error(REGISTRY_NACOS_EXCEPTION, "", "", e.getMessage());
        }
    }

    /**
     * 移除监听器。其中构造监听器键的步骤交给 {@link #buildListenerKey}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     */
    public void removeListener(String key, String group, ConfigurationListener listener) {
        String listenerKey = buildListenerKey(key, group);
        NacosConfigListener nacosConfigListener = watchListenerMap.get(listenerKey);
        try {
            if (nacosConfigListener != null) {
                nacosConfigListener.removeListener(listener);
                if (nacosConfigListener.isEmpty()) {
                    configService.removeListener(key, group, nacosConfigListener);
                    watchListenerMap.remove(listenerKey);
                }
            }
        } catch (NacosException e) {
            logger.error(REGISTRY_NACOS_EXCEPTION, "", "", e.getMessage());
        }
    }

    /**
     * 创建目标监听器。相关处理委托给 {@code configListener.fillContext}。
     *
     * @param key 键
     * @param group 分组
     */
    private NacosConfigListener createTargetListener(String key, String group) {
        NacosConfigListener configListener = new NacosConfigListener();
        configListener.fillContext(key, group);
        return configListener;
    }

    /**
     * 构造监听器键。
     *
     * @param key 键
     * @param group 分组
     */
    private String buildListenerKey(String key, String group) {
        return key + HYPHEN_CHAR + group;
    }

    /**
     * 相关处理委托给 {@code configService.publishConfig}。
     *
     * @param value 值
     */
    private void storeMetadata(BaseMetadataIdentifier identifier, String value) {
        try {
            boolean publishResult =
                    configService.publishConfig(identifier.getUniqueKey(KeyTypeEnum.UNIQUE_KEY), group, value);
            if (!publishResult) {
                throw new RuntimeException("publish nacos metadata failed");
            }
        } catch (Throwable t) {
            logger.error(
                    REGISTRY_NACOS_EXCEPTION,
                    "",
                    "",
                    "Failed to put " + identifier + " to nacos " + value + ", cause: " + t.getMessage(),
                    t);
            throw new RuntimeException(
                    "Failed to put " + identifier + " to nacos " + value + ", cause: " + t.getMessage(), t);
        }
    }

    /**
     * 删除元数据。相关处理委托给 {@code configService.removeConfig}。
     */
    private void deleteMetadata(BaseMetadataIdentifier identifier) {
        try {
            boolean publishResult = configService.removeConfig(identifier.getUniqueKey(KeyTypeEnum.UNIQUE_KEY), group);
            if (!publishResult) {
                throw new RuntimeException("remove nacos metadata failed");
            }
        } catch (Throwable t) {
            logger.error(
                    REGISTRY_NACOS_EXCEPTION,
                    "",
                    "",
                    "Failed to remove " + identifier + " from nacos , cause: " + t.getMessage(),
                    t);
            throw new RuntimeException("Failed to remove " + identifier + " from nacos , cause: " + t.getMessage(), t);
        }
    }

    /**
     * 读取配置。相关处理委托给 {@code configService.getConfig}。
     *
     * @return 配置
     */
    private String getConfig(BaseMetadataIdentifier identifier) {
        try {
            return configService.getConfig(identifier.getUniqueKey(KeyTypeEnum.UNIQUE_KEY), group, 3000L);
        } catch (Throwable t) {
            logger.error(
                    REGISTRY_NACOS_EXCEPTION,
                    "",
                    "",
                    "Failed to get " + identifier + " from nacos , cause: " + t.getMessage(),
                    t);
            throw new RuntimeException("Failed to get " + identifier + " from nacos , cause: " + t.getMessage(), t);
        }
    }

    /**
     * 服务元数据中的监听器。承接 {@code AbstractSharedListener} 的约定。
     */
    public class NacosConfigListener extends AbstractSharedListener {

        /** 监听器集合。 */
        private Set<ConfigurationListener> listeners = new CopyOnWriteArraySet<>();

        /**
         * 缓存数据的索引，映射类型为 {@code Map<String, String>}。
         *
         * cache data to store old value
         */
        private Map<String, String> cacheData = new ConcurrentHashMap<>();

        /**
         * 读取执行器。该实现固定返回 {@code null}。
         *
         * @return 执行器
         */
        @Override
        public Executor getExecutor() {
            return null;
        }

        /**
         * 其中读取变更类型的步骤交给 {@link #getChangeType}。
         *
         * receive
         *
         * @param dataId     data ID
         * @param group      group
         * @param configInfo content
         */
        @Override
        public void innerReceive(String dataId, String group, String configInfo) {
            String oldValue = cacheData.get(dataId);
            ConfigChangedEvent event =
                    new ConfigChangedEvent(dataId, group, configInfo, getChangeType(configInfo, oldValue));
            if (configInfo == null) {
                cacheData.remove(dataId);
            } else {
                cacheData.put(dataId, configInfo);
            }
            listeners.forEach(listener -> listener.process(event));
        }

        /**
         * 添加监听器。具体调用 {@code this.listeners.add(configurationListener)}。
         *
         * @param configurationListener 配置监听器
         */
        void addListener(ConfigurationListener configurationListener) {

            this.listeners.add(configurationListener);
        }

        /**
         * 移除监听器。具体调用 {@code this.listeners.remove(configurationListener)}。
         *
         * @param configurationListener 配置监听器
         */
        void removeListener(ConfigurationListener configurationListener) {
            this.listeners.remove(configurationListener);
        }

        /**
         * 判断空值条件是否成立。判定条件为 {@code this.listeners.isEmpty()}。
         *
         * @return 条件是否成立
         */
        boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        /**
         * 读取变更类型。
         * {@code StringUtils.isBlank(configInfo)} 成立时返回 {@code ConfigChangeType.DELETED}。
         *
         * @param configInfo 配置信息
         * @return 变更类型
         */
        private ConfigChangeType getChangeType(String configInfo, String oldValue) {
            if (StringUtils.isBlank(configInfo)) {
                return ConfigChangeType.DELETED;
            }
            if (StringUtils.isBlank(oldValue)) {
                return ConfigChangeType.ADDED;
            }
            return ConfigChangeType.MODIFIED;
        }
    }

    /**
     * 服务元数据中的监听器。
     * 承接 {@link org.apache.dubbo.common.config.configcenter.ConfigurationListener} 的约定。
     */
    static class MappingDataListener implements ConfigurationListener {

        /** 数据标识。 */
        private String dataId;

        /** 分组标识。 */
        private String groupId;

        /** 服务键。 */
        private String serviceKey;

        /** 监听器集合。 */
        private Set<MappingListener> listeners;

        /**
         * 构造时保存服务键、数据标识、分组标识。
         *
         * @param dataId 数据标识
         * @param groupId 分组标识
         */
        public MappingDataListener(String dataId, String groupId) {
            this.serviceKey = dataId;
            this.dataId = dataId;
            this.groupId = groupId;
            this.listeners = new HashSet<>();
        }

        /**
         * 添加监听器集合。具体调用 {@code listeners.add(mappingListener)}。
         *
         * @param mappingListener 映射监听器
         */
        public void addListeners(MappingListener mappingListener) {
            listeners.add(mappingListener);
        }

        /**
         * 移除监听器集合。具体调用 {@code listeners.remove(mappingListener)}。
         *
         * @param mappingListener 映射监听器
         */
        public void removeListeners(MappingListener mappingListener) {
            listeners.remove(mappingListener);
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
         * {@code ConfigChangeType.DELETED == event.getChangeType()} 成立时直接结束处理。
         * 相关处理委托给 {@code event.getChangeType}。
         *
         * @param event 事件
         * @see org.apache.dubbo.common.config.configcenter.ConfigurationListener#process
         */
        @Override
        public void process(ConfigChangedEvent event) {
            if (ConfigChangeType.DELETED == event.getChangeType()) {
                return;
            }
            if (!dataId.equals(event.getKey()) || !groupId.equals(event.getGroup())) {
                return;
            }

            Set<String> apps = getAppNames(event.getContent());

            MappingChangedEvent mappingChangedEvent = new MappingChangedEvent(serviceKey, apps);

            listeners.forEach(listener -> listener.onEvent(mappingChangedEvent));
        }
    }
}
