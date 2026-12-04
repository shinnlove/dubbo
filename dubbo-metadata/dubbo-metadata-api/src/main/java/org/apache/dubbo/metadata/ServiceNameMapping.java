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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.RegistryConstants;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;
import org.apache.dubbo.rpc.service.Destroyable;

import java.util.Set;
import java.util.TreeSet;

import static java.util.Collections.emptySet;
import static java.util.stream.Collectors.toSet;
import static java.util.stream.Stream.of;
import static org.apache.dubbo.common.constants.CommonConstants.COMMA_SEPARATOR;
import static org.apache.dubbo.common.extension.ExtensionScope.APPLICATION;

/**
 * 维护业务接口到提供者应用名集合的映射。消费者先定位哪些应用实现接口，再向服务发现后端订阅这些应用的实例。
 *
 * This will interact with remote metadata center to find the interface-app mapping and will cache the data locally.
 *
 * Call variants of getCachedMapping() methods whenever need to use the mapping data.
 */
@SPI(value = "metadata", scope = APPLICATION)
public interface ServiceNameMapping extends Destroyable {

    /** 字符串常量，取值为 {@code "mapping"}。 */
    String DEFAULT_MAPPING_GROUP = "mapping";

    /**
     * 实现 {@code map} 时以URL为输入，返回 {@code boolean} 类型的结果。
     *
     * Map the specified Dubbo service interface, group, version and protocol to current Dubbo service name
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    boolean map(URL url);

    /**
     * 实现 {@code hasValidMetadataCenter} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean hasValidMetadataCenter();

    /**
     * 读取默认扩展。相关处理委托给 {@code ScopeModelUtil.getApplicationModel}。
     *
     * Get the default extension of {@link ServiceNameMapping}
     *
     * @return non-null {@link ServiceNameMapping}
     * @param scopeModel 当前作用域模型
     */
    static ServiceNameMapping getDefaultExtension(ScopeModel scopeModel) {
        return ScopeModelUtil.getApplicationModel(scopeModel).getDefaultExtension(ServiceNameMapping.class);
    }

    /**
     * 构造映射键。结果取自 {@code buildGroup(url.getServiceInterface())}。
     *
     * @param url 本次操作使用的 URL
     */
    static String buildMappingKey(URL url) {
        return buildGroup(url.getServiceInterface());
    }

    /**
     * 构造分组。
     *
     * @param serviceInterface 服务接口
     */
    static String buildGroup(String serviceInterface) {
        // the issue : https://github.com/apache/dubbo/issues/4671
        //        return DEFAULT_MAPPING_GROUP + SLASH + serviceInterface;
        return serviceInterface;
    }

    /**
     * 转换为字符串键集合。{@code CollectionUtils.isEmpty(serviceNames)} 成立时返回 {@code ""}。
     *
     * @param serviceNames 应用服务名集合
     */
    static String toStringKeys(Set<String> serviceNames) {
        if (CollectionUtils.isEmpty(serviceNames)) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        for (String n : serviceNames) {
            builder.append(n);
            builder.append(COMMA_SEPARATOR);
        }

        builder.deleteCharAt(builder.length() - 1);
        return builder.toString();
    }

    /**
     * 读取应用名称集合。{@code StringUtils.isBlank(content)} 成立时返回 {@code emptySet()}。
     *
     * @param content 内容
     * @return 应用名称集合
     */
    static Set<String> getAppNames(String content) {
        if (StringUtils.isBlank(content)) {
            return emptySet();
        }
        return new TreeSet<>(of(content.split(COMMA_SEPARATOR))
                .map(String::trim)
                .filter(StringUtils::isNotEmpty)
                .collect(toSet()));
    }

    /**
     * {@code StringUtils.isBlank(providedBy)} 成立时返回 {@code null}。
     * 相关处理委托给 {@code consumerURL.getParameter}。
     *
     * @param consumerURL 消费者URL
     */
    static Set<String> getMappingByUrl(URL consumerURL) {
        String providedBy = consumerURL.getParameter(RegistryConstants.PROVIDED_BY);
        if (StringUtils.isBlank(providedBy)) {
            return null;
        }
        return AbstractServiceNameMapping.parseServices(providedBy);
    }

    /**
     * 实现 {@code getAndListen} 时以注册中心URL、订阅URL为输入，返回 {@code Set<String>} 类型的结果。
     *
     * Get the latest mapping result from remote center and register listener at the same time to get notified once mapping changes.
     *
     * @param listener listener that will be notified on mapping change
     * @return the latest mapping result from remote center
     * @param registryURL 注册中心URL
     * @param subscribedURL 订阅URL
     */
    Set<String> getAndListen(URL registryURL, URL subscribedURL, MappingListener listener);

    /**
     * 实现 {@code stopListen} 时以订阅URL、监听器为输入，返回 {@code MappingListener} 类型的结果。
     *
     * @param subscribeURL 订阅URL
     * @param listener 监听器
     */
    MappingListener stopListen(URL subscribeURL, MappingListener listener);

    /**
     * 写入缓存的映射。
     *
     * @param serviceKey 服务键
     */
    void putCachedMapping(String serviceKey, Set<String> apps);

    /**
     * 读取映射。
     *
     * @param consumerURL 消费者URL
     * @return 映射
     */
    Set<String> getMapping(URL consumerURL);

    /**
     * 读取远端映射。
     *
     * @param consumerURL 消费者URL
     * @return 远端映射
     */
    Set<String> getRemoteMapping(URL consumerURL);

    /**
     * 移除缓存的映射。
     *
     * @param serviceKey 服务键
     */
    Set<String> removeCachedMapping(String serviceKey);
}
