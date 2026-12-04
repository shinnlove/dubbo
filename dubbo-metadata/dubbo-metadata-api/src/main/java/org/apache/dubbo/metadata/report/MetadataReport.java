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
package org.apache.dubbo.metadata.report;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigItem;
import org.apache.dubbo.metadata.MappingListener;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.metadata.definition.model.ServiceDefinition;
import org.apache.dubbo.metadata.report.identifier.MetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.ServiceMetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.SubscriberMetadataIdentifier;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 服务元数据的接口。调用方可通过 {@code storeProviderMetadata} 使用这一契约。
 */
public interface MetadataReport {
    /**
     * 实现 {@code storeProviderMetadata} 时以{@code providerMetadataIdentifier}、服务定义为输入。
     *
     * Service Definition -- START
     *
     *
     * @param serviceDefinition 服务定义
     */
    void storeProviderMetadata(MetadataIdentifier providerMetadataIdentifier, ServiceDefinition serviceDefinition);

    /**
     * 读取服务定义。
     *
     * @return 服务定义
     */
    String getServiceDefinition(MetadataIdentifier metadataIdentifier);

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * Application Metadata -- START
     *
     *
     * @param metadataInfo 服务元数据
     */
    default void publishAppMetadata(SubscriberMetadataIdentifier identifier, MetadataInfo metadataInfo) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param metadataInfo 服务元数据
     */
    default void unPublishAppMetadata(SubscriberMetadataIdentifier identifier, MetadataInfo metadataInfo) {}

    /**
     * 读取应用元数据。该实现固定返回 {@code null}。
     *
     * @param instanceMetadata 实例元数据
     * @return 应用元数据
     */
    default MetadataInfo getAppMetadata(SubscriberMetadataIdentifier identifier, Map<String, String> instanceMetadata) {
        return null;
    }

    /**
     * 实现 {@code storeConsumerMetadata} 时以{@code consumerMetadataIdentifier}、服务参数映射表为输入。
     *
     * deprecated or need triage
     *
     *
     * @param serviceParameterMap 服务参数映射表
     */
    void storeConsumerMetadata(MetadataIdentifier consumerMetadataIdentifier, Map<String, String> serviceParameterMap);

    /**
     * 实现 {@code getExportedURLs} 时以{@code metadataIdentifier}为输入，返回 {@code List<String>} 类型的结果。
     */
    List<String> getExportedURLs(ServiceMetadataIdentifier metadataIdentifier);

    void destroy();

    /**
     * 保存服务元数据。
     *
     * @param url 本次操作使用的 URL
     */
    void saveServiceMetadata(ServiceMetadataIdentifier metadataIdentifier, URL url);

    /**
     * 移除服务元数据。
     */
    void removeServiceMetadata(ServiceMetadataIdentifier metadataIdentifier);

    /**
     * 保存已订阅数据。
     *
     * @param urls URL集合
     */
    void saveSubscribedData(SubscriberMetadataIdentifier subscriberMetadataIdentifier, Set<String> urls);

    /**
     * 实现 {@code getSubscribedURLs} 时以{@code subscriberMetadataIdentifier}为输入，返回 {@code List<String>} 类型的结果。
     */
    List<String> getSubscribedURLs(SubscriberMetadataIdentifier subscriberMetadataIdentifier);

    /**
     * 新建并返回 {@code ConfigItem}。
     *
     * @param key 键
     * @param group 分组
     */
    default ConfigItem getConfigItem(String key, String group) {
        return new ConfigItem();
    }

    /**
     * 注册服务应用映射。该实现固定返回 {@code false}。
     *
     * @param serviceInterface 服务接口
     * @param defaultMappingGroup 默认映射分组
     * @return 条件是否成立
     */
    default boolean registerServiceAppMapping(
            String serviceInterface, String defaultMappingGroup, String newConfigContent, Object ticket) {
        return false;
    }

    /**
     * 注册服务应用映射。该实现固定返回 {@code false}。
     *
     * @param serviceKey 服务键
     * @param application 应用
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    default boolean registerServiceAppMapping(String serviceKey, String application, URL url) {
        return false;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceKey 服务键
     * @param listener 监听器
     */
    default void removeServiceAppMappingListener(String serviceKey, MappingListener listener) {}

    /**
     * 读取服务应用映射。结果取自 {@code Collections.emptySet()}。
     *
     * Service<-->Application Mapping -- START
     *
     *
     * @param serviceKey 服务键
     * @param listener 监听器
     * @param url 本次操作使用的 URL
     * @return 服务应用映射
     */
    default Set<String> getServiceAppMapping(String serviceKey, MappingListener listener, URL url) {
        return Collections.emptySet();
    }

    /**
     * 读取服务应用映射。结果取自 {@code Collections.emptySet()}。
     *
     * @param serviceKey 服务键
     * @param url 本次操作使用的 URL
     * @return 服务应用映射
     */
    default Set<String> getServiceAppMapping(String serviceKey, URL url) {
        return Collections.emptySet();
    }

    /**
     * 实现 {@code shouldReportDefinition} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean shouldReportDefinition();

    /**
     * 实现 {@code shouldReportMetadata} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean shouldReportMetadata();
}
