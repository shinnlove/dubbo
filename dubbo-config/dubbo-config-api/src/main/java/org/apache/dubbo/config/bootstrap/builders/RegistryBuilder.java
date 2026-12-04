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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.RegistryConfig;

import java.util.Map;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractBuilder} 的约定。
 *
 * This is a builder for build {@link RegistryConfig}.
 *
 * @since 2.7
 */
public class RegistryBuilder extends AbstractBuilder<RegistryConfig, RegistryBuilder> {
    /**
     * 地址。由 {@link #address} 更新的状态。
     *
     * Register center address
     */
    private String address;

    /**
     * 由 {@link #username} 更新的状态。
     *
     * Username to login register center
     */
    private String username;

    /**
     * 由 {@link #password} 更新的状态。
     *
     * Password to login register center
     */
    private String password;

    /**
     * 端口。由 {@link #port} 更新的状态。
     *
     * Default port for register center
     */
    private Integer port;

    /**
     * 协议。由 {@link #protocol} 更新的状态。
     *
     * Protocol for register center
     */
    private String protocol;

    /**
     * 由 {@link #transporter} 更新的状态。
     *
     * Network transmission type
     */
    private String transporter;

    /** 服务端。由 {@link #server} 更新的状态。 */
    private String server;

    /** 客户端。由 {@link #client} 更新的状态。 */
    private String client;

    /** 集群。由 {@link #cluster} 更新的状态。 */
    private String cluster;

    /**
     * 分组。由 {@link #group} 更新的状态。
     *
     * The group the services registry in
     */
    private String group;

    /** 版本。由 {@link #version} 更新的状态。 */
    private String version;

    /**
     * 超时时间。由 {@link #timeout} 更新的状态。
     *
     * Request timeout in milliseconds for register center
     */
    private Integer timeout;

    /**
     * 由 {@link #session} 更新的状态。
     *
     * Session timeout in milliseconds for register center
     */
    private Integer session;

    /**
     * 文件。由 {@link #file} 更新的状态。
     *
     * File for saving register center dynamic list
     */
    private String file;

    /**
     * 由 {@link #wait} 更新的状态。
     *
     * Wait time before stop
     */
    private Integer wait;

    /**
     * 由 {@link #isCheck} 更新的状态。
     *
     * Whether to check if register center is available when boot up
     */
    private Boolean check;

    /**
     * 动态。由 {@link #isDynamic} 更新的状态。
     *
     * Whether to allow dynamic service to register on the register center
     */
    private Boolean dynamic;

    /**
     * 注册。由 {@link #register} 更新的状态。
     *
     * Whether to export service on the register center
     */
    private Boolean register;

    /**
     * 订阅。由 {@link #subscribe} 更新的状态。
     *
     * Whether allow to subscribe service on the register center
     */
    private Boolean subscribe;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * The customized parameters
     */
    private Map<String, String> parameters;

    /**
     * 由 {@link #isDefault} 更新的状态。
     *
     * Whether it's default
     */
    private Boolean isDefault;

    /**
     * 由 {@link #simplified} 更新的状态。
     *
     * Simple the registry. both useful for provider and consumer
     *
     * @since 2.7.0
     */
    private Boolean simplified;

    /**
     * 由 {@link #extraKeys} 更新的状态。
     *
     * After simplify the registry, should add some parameter individually. just for provider.
     * <p>
     * such as: extra-keys = A,b,c,d
     *
     * @since 2.7.0
     */
    private String extraKeys;

    /**
     * 由 {@link #useAsConfigCenter} 更新的状态。
     *
     * the address work as config center or not
     */
    private Boolean useAsConfigCenter;

    /**
     * 由 {@link #useAsMetadataCenter} 更新的状态。
     *
     * the address work as remote metadata center or not
     */
    private Boolean useAsMetadataCenter;

    /**
     * 由 {@link #accepts} 更新的状态。
     *
     * list of rpc protocols accepted by this registry, for example, "dubbo,rest"
     */
    private String accepts;

    /**
     * 由 {@link #preferred} 更新的状态。
     *
     * Always use this registry first if set to true, useful when subscribe to multiple registries
     */
    private Boolean preferred;

    /**
     * 权重。由 {@link #weight} 更新的状态。
     *
     * Affects traffic distribution among registries, useful when subscribe to multiple registries
     * Take effect only when no preferred registry is specified.
     */
    private Integer weight;

    /**
     * 新建并返回 {@code RegistryBuilder}。
     */
    public static RegistryBuilder newBuilder() {
        return new RegistryBuilder();
    }

    /**
     * 结果取自 {@code super.id(id)}。
     *
     * @param id 标识
     */
    public RegistryBuilder id(String id) {
        return super.id(id);
    }

    /**
     * 设置地址。
     *
     * @param address 地址
     */
    public RegistryBuilder address(String address) {
        this.address = address;
        return getThis();
    }

    /**
     * 将 {@code username} 保存到字段 {@code username}。
     */
    public RegistryBuilder username(String username) {
        this.username = username;
        return getThis();
    }

    /**
     * 将 {@code password} 保存到字段 {@code password}。
     */
    public RegistryBuilder password(String password) {
        this.password = password;
        return getThis();
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public RegistryBuilder port(Integer port) {
        this.port = port;
        return getThis();
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public RegistryBuilder protocol(String protocol) {
        this.protocol = protocol;
        return getThis();
    }

    /**
     * 将 {@code transporter} 保存到字段 {@code transporter}。
     */
    public RegistryBuilder transporter(String transporter) {
        this.transporter = transporter;
        return getThis();
    }

    /**
     * 将 {@code transport} 保存到字段 {@code transporter}。
     *
     * @param transport
     * @see #transporter(String)
     * @deprecated
     */
    @Deprecated
    public RegistryBuilder transport(String transport) {
        this.transporter = transport;
        return getThis();
    }

    /**
     * 设置服务端。
     *
     * @param server 服务端
     */
    public RegistryBuilder server(String server) {
        this.server = server;
        return getThis();
    }

    /**
     * 设置客户端。
     *
     * @param client 客户端
     */
    public RegistryBuilder client(String client) {
        this.client = client;
        return getThis();
    }

    /**
     * 设置集群。
     *
     * @param cluster 集群
     */
    public RegistryBuilder cluster(String cluster) {
        this.cluster = cluster;
        return getThis();
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public RegistryBuilder group(String group) {
        this.group = group;
        return getThis();
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public RegistryBuilder version(String version) {
        this.version = version;
        return getThis();
    }

    /**
     * 设置超时时间。
     *
     * @param timeout 超时时间
     */
    public RegistryBuilder timeout(Integer timeout) {
        this.timeout = timeout;
        return getThis();
    }

    /**
     * 将 {@code session} 保存到字段 {@code session}。
     */
    public RegistryBuilder session(Integer session) {
        this.session = session;
        return getThis();
    }

    /**
     * 设置文件。
     *
     * @param file 文件
     */
    public RegistryBuilder file(String file) {
        this.file = file;
        return getThis();
    }

    /**
     * 将 {@code wait} 保存到字段 {@code wait}。
     *
     * @param wait
     * @see ProviderBuilder#wait(Integer)
     * @deprecated
     */
    @Deprecated
    public RegistryBuilder wait(Integer wait) {
        this.wait = wait;
        return getThis();
    }

    /**
     * 将 {@code check} 保存到字段 {@code check}。
     */
    public RegistryBuilder isCheck(Boolean check) {
        this.check = check;
        return getThis();
    }

    /**
     * 设置动态。
     *
     * @param dynamic 动态
     */
    public RegistryBuilder isDynamic(Boolean dynamic) {
        this.dynamic = dynamic;
        return getThis();
    }

    /**
     * 设置注册。
     *
     * @param register 注册
     */
    public RegistryBuilder register(Boolean register) {
        this.register = register;
        return getThis();
    }

    /**
     * 设置订阅。
     *
     * @param subscribe 订阅
     */
    public RegistryBuilder subscribe(Boolean subscribe) {
        this.subscribe = subscribe;
        return getThis();
    }

    /**
     * 将 {@code appendParameter(parameters, key, value)} 保存到字段 {@code parameters}。
     *
     * @param key 键
     * @param value 值
     */
    public RegistryBuilder appendParameter(String key, String value) {
        this.parameters = appendParameter(parameters, key, value);
        return getThis();
    }

    /**
     * 结果取自 {@code appendParameter(name, value)}。
     *
     * @param name   the parameter name
     * @param value the parameter value
     * @return {@link RegistryBuilder}
     * @since 2.7.8
     */
    public RegistryBuilder parameter(String name, String value) {
        return appendParameter(name, value);
    }

    /**
     * 将 {@code appendParameters(parameters, appendParameters)} 保存到字段 {@code parameters}。
     */
    public RegistryBuilder appendParameters(Map<String, String> appendParameters) {
        this.parameters = appendParameters(parameters, appendParameters);
        return getThis();
    }

    /**
     * 将 {@code isDefault} 保存到字段 {@code isDefault}。
     */
    public RegistryBuilder isDefault(Boolean isDefault) {
        this.isDefault = isDefault;
        return getThis();
    }

    /**
     * 将 {@code simplified} 保存到字段 {@code simplified}。
     */
    public RegistryBuilder simplified(Boolean simplified) {
        this.simplified = simplified;
        return getThis();
    }

    /**
     * 将 {@code extraKeys} 保存到字段 {@code extraKeys}。
     */
    public RegistryBuilder extraKeys(String extraKeys) {
        this.extraKeys = extraKeys;
        return getThis();
    }

    /**
     * 将 {@code useAsConfigCenter} 保存到字段 {@code useAsConfigCenter}。
     */
    public RegistryBuilder useAsConfigCenter(Boolean useAsConfigCenter) {
        this.useAsConfigCenter = useAsConfigCenter;
        return getThis();
    }

    /**
     * 将 {@code useAsMetadataCenter} 保存到字段 {@code useAsMetadataCenter}。
     */
    public RegistryBuilder useAsMetadataCenter(Boolean useAsMetadataCenter) {
        this.useAsMetadataCenter = useAsMetadataCenter;
        return getThis();
    }

    /**
     * 将 {@code preferred} 保存到字段 {@code preferred}。
     */
    public RegistryBuilder preferred(Boolean preferred) {
        this.preferred = preferred;
        return getThis();
    }

    /**
     * 将 {@code accepts} 保存到字段 {@code accepts}。
     */
    public RegistryBuilder accepts(String accepts) {
        this.accepts = accepts;
        return getThis();
    }

    /**
     * 设置权重。
     *
     * @param weight 权重
     */
    public RegistryBuilder weight(Integer weight) {
        this.weight = weight;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code registry.setCheck}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public RegistryConfig build() {
        RegistryConfig registry = new RegistryConfig();
        super.build(registry);

        registry.setCheck(check);
        registry.setClient(client);
        registry.setCluster(cluster);
        registry.setDefault(isDefault);
        registry.setDynamic(dynamic);
        registry.setExtraKeys(extraKeys);
        registry.setFile(file);
        registry.setGroup(group);
        registry.setParameters(parameters);
        registry.setPassword(password);
        registry.setPort(port);
        registry.setProtocol(protocol);
        registry.setRegister(register);
        registry.setServer(server);
        registry.setSession(session);
        registry.setSimplified(simplified);
        registry.setSubscribe(subscribe);
        registry.setTimeout(timeout);
        registry.setTransporter(transporter);
        registry.setUsername(username);
        registry.setVersion(version);
        registry.setWait(wait);
        registry.setUseAsConfigCenter(useAsConfigCenter);
        registry.setUseAsMetadataCenter(useAsMetadataCenter);
        registry.setAccepts(accepts);
        registry.setPreferred(preferred);
        registry.setWeight(weight);
        registry.setAddress(address);

        return registry;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected RegistryBuilder getThis() {
        return this;
    }
}
