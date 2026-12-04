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
package org.apache.dubbo.registry.client;

import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;

import java.beans.Transient;
import java.io.Serializable;
import java.util.Map;
import java.util.SortedMap;

/**
 * 应用级服务发现的接口。承接 {@code Serializable} 的约定。
 *
 * The model class of an instance of a service, which is used for service registration and discovery.
 * <p>
 *
 * @since 2.7.5
 */
public interface ServiceInstance extends Serializable {

    /**
     * 读取服务名。
     *
     * The name of service that current instance belongs to.
     *
     * @return non-null
     */
    String getServiceName();

    /**
     * 读取主机名。
     *
     * The hostname of the registered service instance.
     *
     * @return non-null
     */
    String getHost();

    /**
     * 读取端口。
     *
     * The port of the registered service instance.
     *
     * @return the positive integer if present
     */
    int getPort();

    /**
     * 读取地址。
     *
     * @return 地址
     */
    String getAddress();

    /**
     * 结果取自 {@code getAddress()}。
     *
     * Logical identity for discovery adapters that distinguish cluster/security contexts at one socket.
     */
    default String getAddressIdentity() {
        return getAddress();
    }

    /**
     * 判断启用条件是否成立。该实现固定返回 {@code true}。
     *
     * The enabled status of the registered service instance.
     *
     * @return if <code>true</code>, indicates current instance is enabled, or disable, the client should remove this one.
     * The default value is <code>true</code>
     */
    default boolean isEnabled() {
        return true;
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * The registered service instance is health or not.
     *
     * @return if <code>true</code>, indicates current instance is healthy, or unhealthy, the client may ignore this one.
     * The default value is <code>true</code>
     */
    default boolean isHealthy() {
        return true;
    }

    /**
     * 读取元数据。
     *
     * The key / value pair metadata associated with the service instance.
     *
     * @return non-null, mutable and unsorted {@link Map}
     */
    Map<String, String> getMetadata();

    /**
     * 实现 {@code getSortedMetadata} 时返回 {@code SortedMap<String, String>} 类型的结果。
     */
    SortedMap<String, String> getSortedMetadata();

    /**
     * 读取注册中心集群。
     *
     * @return 注册中心集群
     */
    String getRegistryCluster();

    /**
     * 设置注册中心集群。
     *
     * @param registryCluster 注册中心集群
     */
    void setRegistryCluster(String registryCluster);

    /**
     * 实现 {@code getExtendParams} 时返回 {@code Map<String, String>} 类型的结果。
     */
    Map<String, String> getExtendParams();

    /**
     * 实现 {@code getExtendParam} 时以键为输入，返回 {@code String} 类型的结果。
     *
     * @param key 键
     */
    String getExtendParam(String key);

    /**
     * 实现 {@code putExtendParam} 时以键、值为输入，返回 {@code String} 类型的结果。
     *
     * @param key 键
     * @param value 值
     */
    String putExtendParam(String key, String value);

    /**
     * 实现 {@code putExtendParamIfAbsent} 时以键、值为输入，返回 {@code String} 类型的结果。
     *
     * @param key 键
     * @param value 值
     */
    String putExtendParamIfAbsent(String key, String value);

    /**
     * 实现 {@code removeExtendParam} 时以键为输入，返回 {@code String} 类型的结果。
     *
     * @param key 键
     */
    String removeExtendParam(String key);

    /**
     * 实现 {@code getAllParams} 时返回 {@code Map<String, String>} 类型的结果。
     */
    Map<String, String> getAllParams();

    /**
     * 设置应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    void setApplicationModel(ApplicationModel applicationModel);

    /**
     * 读取应用作用域模型。
     *
     * @return 应用作用域模型
     */
    @Transient
    ApplicationModel getApplicationModel();

    /**
     * 结果取自 {@code ScopeModelUtil.getApplicationModel(getApplicationModel())}。
     */
    @Transient
    default ApplicationModel getOrDefaultApplicationModel() {
        return ScopeModelUtil.getApplicationModel(getApplicationModel());
    }

    /**
     * 读取元数据。结果取自 {@code getMetadata(name, null)}。
     *
     * Get the value of metadata by the specified name
     *
     * @param name the specified name
     * @return the value of metadata if found, or <code>null</code>
     * @since 2.7.8
     */
    default String getMetadata(String name) {
        return getMetadata(name, null);
    }

    /**
     * 读取元数据。结果取自 {@code getMetadata().getOrDefault(name, defaultValue)}。
     *
     * Get the value of metadata by the specified name
     *
     * @param name the specified name
     * @return the value of metadata if found, or <code>defaultValue</code>
     * @since 2.7.8
     * @param defaultValue 缺省值
     */
    default String getMetadata(String name, String defaultValue) {
        return getMetadata().getOrDefault(name, defaultValue);
    }

    /**
     * 读取服务元数据。
     *
     * @return 服务元数据
     */
    MetadataInfo getServiceMetadata();

    /**
     * 设置服务元数据。
     *
     * @param serviceMetadata 服务元数据
     */
    void setServiceMetadata(MetadataInfo serviceMetadata);

    /**
     * 转换为URL。
     *
     * @param protocol 协议
     */
    InstanceAddressURL toURL(String protocol);
}
