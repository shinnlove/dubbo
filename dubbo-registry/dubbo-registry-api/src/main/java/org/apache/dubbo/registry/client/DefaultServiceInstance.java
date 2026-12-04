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

import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.beans.Transient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils.ENDPOINTS;
import static org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils.EXPORTED_SERVICES_REVISION_PROPERTY_NAME;

/**
 * 应用级服务发现中的 {@code DefaultServiceInstance}。
 * 承接 {@link org.apache.dubbo.registry.client.ServiceInstance} 的约定。
 *
 * The default implementation of {@link ServiceInstance}.
 *
 * @since 2.7.5
 */
public class DefaultServiceInstance implements ServiceInstance {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1149677083747278100L;

    /** 原始内容地址。由 {@link #setRawAddress} 更新的状态。 */
    private String rawAddress;

    /** 服务名。由 {@link #setServiceName} 更新，{@link #getServiceName} 读取。 */
    private String serviceName;

    /** 主机名。由 {@link #setHost} 更新，{@link #getHost} 读取。 */
    private String host;

    /** 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。 */
    private int port;

    /** 启用标志。由 {@link #setEnabled} 更新，{@link #isEnabled} 读取。 */
    private boolean enabled = true;

    /** 由 {@link #setHealthy} 更新，{@link #isHealthy} 读取。 */
    private boolean healthy = true;

    /** 元数据的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> metadata = new HashMap<>();

    /** 地址。保存 {@code getAddress} 返回的值。 */
    private transient String address;

    /** 服务元数据。由 {@link #setServiceMetadata} 更新，{@link #getServiceMetadata} 读取。 */
    private transient MetadataInfo serviceMetadata;

    /**
     * 注册中心集群。由 {@link #setRegistryCluster} 更新，{@link #getRegistryCluster} 读取。
     *
     * used at runtime
     */
    private transient String registryCluster;

    /**
     * {@code extendParams}的索引，映射类型为 {@code Map<String, String>}。
     *
     * extendParams can be more flexible, but one single property uses less space
     */
    private transient Map<String, String> extendParams;

    /** 端点集合。由 {@link #setEndpoints} 更新，{@link #getEndpoints} 读取。 */
    private transient List<Endpoint> endpoints;

    /** 应用作用域模型。由 {@link #setApplicationModel} 更新，{@link #getApplicationModel} 读取。 */
    private transient ApplicationModel applicationModel;

    /** 实例地址URL的索引，映射类型为 {@code ConcurrentHashMap<String, InstanceAddressURL>}。 */
    private transient ConcurrentHashMap<String, InstanceAddressURL> instanceAddressURL = new ConcurrentHashMap<>();

    public DefaultServiceInstance() {}

    /**
     * 使用比较对象 创建 {@code DefaultServiceInstance}。
     *
     * @param other 比较对象
     */
    public DefaultServiceInstance(DefaultServiceInstance other) {
        this.serviceName = other.serviceName;
        this.host = other.host;
        this.port = other.port;
        this.enabled = other.enabled;
        this.healthy = other.healthy;
        this.serviceMetadata = other.serviceMetadata;
        this.registryCluster = other.registryCluster;
        this.address = null;
        this.metadata = new HashMap<>(other.metadata);
        this.applicationModel = other.applicationModel;
        this.extendParams = other.extendParams != null ? new HashMap<>(other.extendParams) : other.extendParams;
        this.endpoints = other.endpoints != null ? new ArrayList<>(other.endpoints) : other.endpoints;
    }

    /**
     * 构造时保存服务名、主机名、端口。
     *
     * @param serviceName 服务名
     * @param host 主机名
     * @param port 端口
     * @param applicationModel 应用作用域模型
     */
    public DefaultServiceInstance(String serviceName, String host, Integer port, ApplicationModel applicationModel) {
        if (port == null || port < 1) {
            throw new IllegalArgumentException("The port value is illegal, the value is " + port);
        }
        this.serviceName = serviceName;
        this.host = host;
        this.port = port;
        setApplicationModel(applicationModel);
    }

    /**
     * 构造时保存服务名。
     *
     * @param serviceName 服务名
     * @param applicationModel 应用作用域模型
     */
    public DefaultServiceInstance(String serviceName, ApplicationModel applicationModel) {
        this.serviceName = serviceName;
        setApplicationModel(applicationModel);
    }

    /**
     * 设置原始内容地址。
     *
     * @param rawAddress 原始内容地址
     */
    public void setRawAddress(String rawAddress) {
        this.rawAddress = rawAddress;
    }

    /**
     * 设置服务名。
     *
     * @param serviceName 服务名
     */
    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    /**
     * 设置主机名。
     *
     * @param host 主机名
     */
    public void setHost(String host) {
        this.host = host;
    }

    /**
     * 读取服务名。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getServiceName
     */
    @Override
    public String getServiceName() {
        return serviceName;
    }

    /**
     * 读取主机名。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getHost
     */
    @Override
    public String getHost() {
        return host;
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
     * 读取端口。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getPort
     */
    @Override
    public int getPort() {
        return port;
    }

    /**
     * 读取地址。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getAddress
     */
    @Override
    public String getAddress() {
        if (address == null) {
            address = getAddress(host, port);
        }
        return address;
    }

    /**
     * 读取地址。
     *
     * @param host 主机名
     * @param port 端口
     * @return 地址
     */
    private static String getAddress(String host, Integer port) {
        return port != null && port <= 0 ? host : host + ':' + port;
    }

    /**
     * 读取启用标志。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#isEnabled
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 设置启用标志。
     *
     * @param enabled 启用标志
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回字段 {@code healthy}。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#isHealthy
     */
    @Override
    public boolean isHealthy() {
        return healthy;
    }

    /**
     * 将 {@code healthy} 保存到字段 {@code healthy}。
     */
    public void setHealthy(boolean healthy) {
        this.healthy = healthy;
    }

    /**
     * 读取元数据。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getMetadata()
     */
    @Override
    public Map<String, String> getMetadata() {
        return metadata;
    }

    /**
     * 新建并返回 {@code TreeMap}。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getSortedMetadata
     */
    @Override
    public SortedMap<String, String> getSortedMetadata() {
        return new TreeMap<>(getMetadata());
    }

    /**
     * 读取注册中心集群。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getRegistryCluster
     */
    @Override
    public String getRegistryCluster() {
        return registryCluster;
    }

    /**
     * 设置注册中心集群。
     *
     * @param registryCluster 注册中心集群
     * @see org.apache.dubbo.registry.client.ServiceInstance#setRegistryCluster
     */
    @Override
    public void setRegistryCluster(String registryCluster) {
        this.registryCluster = registryCluster;
    }

    /**
     * {@code extendParams}为空时返回 {@code Collections.emptyMap()}。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getExtendParams
     */
    @Override
    public Map<String, String> getExtendParams() {
        if (extendParams == null) {
            return Collections.emptyMap();
        }
        return extendParams;
    }

    /**
     * {@code extendParams}为空时返回 {@code null}。
     *
     * @param key 键
     * @see org.apache.dubbo.registry.client.ServiceInstance#getExtendParam
     */
    @Override
    public String getExtendParam(String key) {
        if (extendParams == null) {
            return null;
        }
        return extendParams.get(key);
    }

    /**
     * 通过 {@code extendParams} 记录键值映射。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.registry.client.ServiceInstance#putExtendParam
     */
    @Override
    public String putExtendParam(String key, String value) {
        if (extendParams == null) {
            extendParams = new HashMap<>();
        }
        return extendParams.put(key, value);
    }

    /**
     * 通过 {@code extendParams} 保留先前已登记的值。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.registry.client.ServiceInstance#putExtendParamIfAbsent
     */
    @Override
    public String putExtendParamIfAbsent(String key, String value) {
        if (extendParams == null) {
            extendParams = new HashMap<>();
        }
        return extendParams.putIfAbsent(key, value);
    }

    /**
     * {@code extendParams}为空时返回 {@code null}。通过 {@code extendParams} 移除相应条目。
     *
     * @param key 键
     * @see org.apache.dubbo.registry.client.ServiceInstance#removeExtendParam
     */
    @Override
    public String removeExtendParam(String key) {
        if (extendParams == null) {
            return null;
        }
        return extendParams.remove(key);
    }

    /**
     * 设置端点集合。
     *
     * @param endpoints 端点集合
     */
    public void setEndpoints(List<Endpoint> endpoints) {
        this.endpoints = endpoints;
    }

    /**
     * 读取端点集合。相关处理委托给 {@code JsonUtils.toJavaList}。
     *
     * @return 端点集合
     */
    public List<Endpoint> getEndpoints() {
        if (endpoints == null) {
            endpoints = new LinkedList<>(JsonUtils.toJavaList(metadata.get(ENDPOINTS), Endpoint.class));
        }
        return endpoints;
    }

    /**
     * 相关处理委托给 {@code copyOfInstance.setPort}。
     *
     * @param endpoint 端点
     */
    public DefaultServiceInstance copyFrom(Endpoint endpoint) {
        DefaultServiceInstance copyOfInstance = new DefaultServiceInstance(this);
        copyOfInstance.setPort(endpoint.getPort());
        return copyOfInstance;
    }

    /**
     * 相关处理委托给 {@code copyOfInstance.setPort}。
     *
     * @param port 端口
     */
    public DefaultServiceInstance copyFrom(int port) {
        DefaultServiceInstance copyOfInstance = new DefaultServiceInstance(this);
        copyOfInstance.setPort(port);
        return copyOfInstance;
    }

    /**
     * {@code extendParams}为空时返回 {@code metadata}。
     * 相关处理委托给 {@code allParams.putAll}。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getAllParams
     */
    @Override
    public Map<String, String> getAllParams() {
        if (extendParams == null) {
            return metadata;
        } else {
            Map<String, String> allParams = new HashMap<>((int) ((metadata.size() + extendParams.size()) / 0.75f + 1));
            allParams.putAll(metadata);
            allParams.putAll(extendParams);
            return allParams;
        }
    }

    /**
     * 设置应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     * @see org.apache.dubbo.registry.client.ServiceInstance#setApplicationModel
     */
    @Override
    public void setApplicationModel(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 读取应用作用域模型。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getApplicationModel
     */
    @Override
    @Transient
    public ApplicationModel getApplicationModel() {
        return applicationModel;
    }

    /**
     * 设置元数据。
     *
     * @param metadata 元数据
     */
    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    /**
     * 读取服务元数据。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getServiceMetadata
     */
    @Override
    public MetadataInfo getServiceMetadata() {
        return serviceMetadata;
    }

    /**
     * 设置服务元数据。
     *
     * @param serviceMetadata 服务元数据
     * @see org.apache.dubbo.registry.client.ServiceInstance#setServiceMetadata
     */
    @Override
    public void setServiceMetadata(MetadataInfo serviceMetadata) {
        this.serviceMetadata = serviceMetadata;
        this.instanceAddressURL.clear();
    }

    /**
     * 转换为URL。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param protocol 协议
     * @see org.apache.dubbo.registry.client.ServiceInstance#toURL
     */
    @Override
    public InstanceAddressURL toURL(String protocol) {
        return ConcurrentHashMapUtils.computeIfAbsent(
                instanceAddressURL, protocol, key -> new InstanceAddressURL(this, serviceMetadata, protocol));
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DefaultServiceInstance)) {
            return false;
        }
        DefaultServiceInstance that = (DefaultServiceInstance) o;
        boolean equals = Objects.equals(getServiceName(), that.getServiceName())
                && Objects.equals(getHost(), that.getHost())
                && Objects.equals(getPort(), that.getPort());
        for (Map.Entry<String, String> entry : this.getMetadata().entrySet()) {
            if (entry.getKey().equals(EXPORTED_SERVICES_REVISION_PROPERTY_NAME)) {
                continue;
            }
            if (entry.getValue() == null) {
                equals = equals && (entry.getValue() == that.getMetadata().get(entry.getKey()));
            } else {
                equals = equals && entry.getValue().equals(that.getMetadata().get(entry.getKey()));
            }
        }

        return equals;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。其中读取服务名的步骤交给 {@link #getServiceName}。
     */
    @Override
    public int hashCode() {
        int result = Objects.hash(getServiceName(), getHost(), getPort());
        for (Map.Entry<String, String> entry : this.getMetadata().entrySet()) {
            if (entry.getKey().equals(EXPORTED_SERVICES_REVISION_PROPERTY_NAME)) {
                continue;
            }
            result = 31 * result
                    + (entry.getValue() == null ? 0 : entry.getValue().hashCode());
        }
        return result;
    }

    /**
     * 转换为字符串。其中转换为完整字符串的步骤交给 {@link #toFullString}。
     */
    @Override
    public String toString() {
        return rawAddress == null ? toFullString() : rawAddress;
    }

    /**
     * 转换为完整字符串。
     */
    public String toFullString() {
        return "DefaultServiceInstance{" + "serviceName='"
                + serviceName + '\'' + ", host='"
                + host + '\'' + ", port="
                + port + ", enabled="
                + enabled + ", healthy="
                + healthy + ", metadata="
                + metadata + '}';
    }

    /**
     * 保存应用级服务发现所需的端口、协议。
     */
    public static class Endpoint {
        /** 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。 */
        int port;

        /** 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。 */
        String protocol;

        public Endpoint() {}

        /**
         * 构造时保存端口、协议。
         *
         * @param port 端口
         * @param protocol 协议
         */
        public Endpoint(int port, String protocol) {
            this.port = port;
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
    }
}
