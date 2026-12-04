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
package org.apache.dubbo.metadata.report.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.metadata.definition.model.ServiceDefinition;
import org.apache.dubbo.metadata.report.MetadataReport;
import org.apache.dubbo.metadata.report.identifier.MetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.ServiceMetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.SubscriberMetadataIdentifier;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 服务元数据中的 {@code NopMetadataReport}。
 * 承接 {@link org.apache.dubbo.metadata.report.MetadataReport} 的约定。
 */
public class NopMetadataReport implements MetadataReport {
    public NopMetadataReport() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceDefinition 服务定义
     * @see org.apache.dubbo.metadata.report.MetadataReport#storeProviderMetadata
     */
    @Override
    public void storeProviderMetadata(
            MetadataIdentifier providerMetadataIdentifier, ServiceDefinition serviceDefinition) {}

    /**
     * 读取服务定义。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#getServiceDefinition
     */
    @Override
    public String getServiceDefinition(MetadataIdentifier metadataIdentifier) {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceParameterMap 服务参数映射表
     * @see org.apache.dubbo.metadata.report.MetadataReport#storeConsumerMetadata
     */
    @Override
    public void storeConsumerMetadata(
            MetadataIdentifier consumerMetadataIdentifier, Map<String, String> serviceParameterMap) {}

    /**
     * 此实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#getExportedURLs
     */
    @Override
    public List<String> getExportedURLs(ServiceMetadataIdentifier metadataIdentifier) {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#destroy
     */
    @Override
    public void destroy() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.metadata.report.MetadataReport#saveServiceMetadata
     */
    @Override
    public void saveServiceMetadata(ServiceMetadataIdentifier metadataIdentifier, URL url) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#removeServiceMetadata
     */
    @Override
    public void removeServiceMetadata(ServiceMetadataIdentifier metadataIdentifier) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param urls URL集合
     * @see org.apache.dubbo.metadata.report.MetadataReport#saveSubscribedData
     */
    @Override
    public void saveSubscribedData(SubscriberMetadataIdentifier subscriberMetadataIdentifier, Set<String> urls) {}

    /**
     * 此实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#getSubscribedURLs
     */
    @Override
    public List<String> getSubscribedURLs(SubscriberMetadataIdentifier subscriberMetadataIdentifier) {
        return null;
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#shouldReportDefinition
     */
    @Override
    public boolean shouldReportDefinition() {
        return true;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#shouldReportMetadata
     */
    @Override
    public boolean shouldReportMetadata() {
        return false;
    }
}
