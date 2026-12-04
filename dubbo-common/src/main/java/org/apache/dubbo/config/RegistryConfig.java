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
package org.apache.dubbo.config;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Map;

import static org.apache.dubbo.common.constants.CommonConstants.EXTRA_KEYS_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SHUTDOWN_WAIT_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.ENABLE_EMPTY_PROTECTION_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTER_MODE_KEY;
import static org.apache.dubbo.common.constants.RemotingConstants.BACKUP_KEY;
import static org.apache.dubbo.common.utils.PojoUtils.updatePropertyIfAbsent;

/**
 * 描述注册中心地址、实现、认证与订阅/注册行为。部署时会将配置解析成注册 URL，进而选择注册中心实现。
 *
 * Configuration for service registration and discovery.
 *
 * @export
 */
public class RegistryConfig extends AbstractConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 5508512956753757169L;

    /** 字符串常量，取值为 {@code "N/A"}。 */
    public static final String NO_AVAILABLE = "N/A";

    /**
     * 地址。由 {@link #setAddress} 更新，{@link #getAddress} 读取。
     *
     * Register center address.
     */
    private String address;

    /**
     * 由 {@link #setUsername} 更新，{@link #getUsername} 读取。
     *
     * Username to login the register center.
     */
    private String username;

    /**
     * 由 {@link #setPassword} 更新，{@link #getPassword} 读取。
     *
     * Password to login the register center.
     */
    private String password;

    /**
     * 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。
     *
     * Default port for the register center.
     */
    private Integer port;

    /**
     * 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。
     *
     * Protocol used for the register center.
     */
    private String protocol;

    /**
     * 由 {@link #setTransporter} 更新，{@link #getTransporter} 读取。
     *
     * Network transmission type.
     */
    private String transporter;

    /**
     * 服务端。由 {@link #setServer} 更新，{@link #getServer} 读取。
     *
     * Server implementation.
     */
    private String server;

    /**
     * 客户端。由 {@link #setClient} 更新，{@link #getClient} 读取。
     *
     * Client implementation.
     */
    private String client;

    /**
     * 集群。由 {@link #setCluster} 更新，{@link #getCluster} 读取。
     *
     * Affects how traffic distributes among registries, useful when subscribing to multiple registries.
     * Available options:
     * - "zone-aware": A certain type of traffic always goes to one Registry according to where the traffic is originated.
     */
    private String cluster;

    /**
     * 由 {@link #setZone} 更新，{@link #getZone} 读取。
     *
     * The region where the registry belongs, usually used to isolate traffics.
     */
    private String zone;

    /**
     * 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。
     *
     * The group that services registry belongs to.
     */
    private String group;

    /**
     * 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。
     *
     * Version of the registry.
     */
    private String version;

    /**
     * 超时时间。由 {@link #setTimeout} 更新，{@link #getTimeout} 读取。
     *
     * Connect timeout in milliseconds for the register center.
     */
    private Integer timeout;

    /**
     * 由 {@link #setSession} 更新，{@link #getSession} 读取。
     *
     * Session timeout in milliseconds for the register center.
     */
    private Integer session;

    /**
     * 文件。由 {@link #setFile} 更新，{@link #getFile} 读取。
     *
     * File for saving the register center dynamic list.
     */
    private String file;

    /**
     * 由 {@link #setWait} 更新，{@link #getWait} 读取。
     *
     * Wait time before stopping.
     */
    private Integer wait;

    /**
     * 由 {@link #setCheck} 更新，{@link #isCheck} 读取。
     *
     * Whether to check if the register center is available when booting up.
     */
    private Boolean check;

    /**
     * 动态。由 {@link #setDynamic} 更新，{@link #isDynamic} 读取。
     *
     * Whether to allow dynamic service registration on the register center.
     */
    private Boolean dynamic;

    /**
     * 注册。由 {@link #setRegister} 更新，{@link #isRegister} 读取。
     *
     * Whether to allow exporting service on the register center.
     */
    private Boolean register;

    /**
     * 订阅。由 {@link #setSubscribe} 更新，{@link #isSubscribe} 读取。
     *
     * Whether to allow subscribing to services on the register center.
     */
    private Boolean subscribe;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * Customized parameters.
     */
    private Map<String, String> parameters;

    /**
     * 由 {@link #setSimplified} 更新，{@link #getSimplified} 读取。
     *
     * Simplify the registry, useful for both providers and consumers.
     *
     * @since 2.7.0
     */
    private Boolean simplified;

    /**
     * 由 {@link #setExtraKeys} 更新，{@link #getExtraKeys} 读取。
     *
     * After simplifying the registry, add some parameters individually, useful for providers.
     * Example: extra-keys = "A, b, c, d".
     *
     * @since 2.7.0
     */
    private String extraKeys;

    /**
     * 由 {@link #setUseAsConfigCenter} 更新，{@link #getUseAsConfigCenter} 读取。
     *
     * Indicates whether the address works as a configuration center or not.
     */
    private Boolean useAsConfigCenter;

    /**
     * 由 {@link #setUseAsMetadataCenter} 更新，{@link #getUseAsMetadataCenter} 读取。
     *
     * Indicates whether the address works as a remote metadata center or not.
     */
    private Boolean useAsMetadataCenter;

    /**
     * 由 {@link #setAccepts} 更新，{@link #getAccepts} 读取。
     *
     * List of RPC protocols accepted by this registry, e.g., "dubbo,rest".
     */
    private String accepts;

    /**
     * 由 {@link #setPreferred} 更新，{@link #getPreferred} 读取。
     *
     * Always use this registry first if set to true, useful when subscribing to multiple registries.
     */
    private Boolean preferred;

    /**
     * 权重。由 {@link #setWeight} 更新，{@link #getWeight} 读取。
     *
     * Affects traffic distribution among registries, useful when subscribing to multiple registries.
     * Takes effect only when no preferred registry is specified.
     */
    private Integer weight;

    /**
     * 注册模式。由 {@link #setRegisterMode} 更新，{@link #getRegisterMode} 读取。
     *
     * Register mode.
     */
    private String registerMode;

    /**
     * 由 {@link #setEnableEmptyProtection} 更新，{@link #getEnableEmptyProtection} 读取。
     *
     * Enable empty protection.
     */
    private Boolean enableEmptyProtection;

    /**
     * 由 {@link #setSecure} 更新，{@link #getSecure} 读取。
     *
     * Security settings.
     */
    private String secure;

    /**
     * 返回字段 {@code secure}。
     */
    public String getSecure() {
        return secure;
    }

    /**
     * 将 {@code secure} 保存到字段 {@code secure}。
     */
    public void setSecure(String secure) {
        this.secure = secure;
    }

    public RegistryConfig() {}

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public RegistryConfig(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 使用地址 创建 {@code RegistryConfig}。
     *
     * @param address 地址
     */
    public RegistryConfig(String address) {
        setAddress(address);
    }

    /**
     * 使用应用作用域模型、地址 创建 {@code RegistryConfig}。
     *
     * @param applicationModel 应用作用域模型
     * @param address 地址
     */
    public RegistryConfig(ApplicationModel applicationModel, String address) {
        super(applicationModel);
        setAddress(address);
    }

    /**
     * 使用地址、协议 创建 {@code RegistryConfig}。
     *
     * @param address 地址
     * @param protocol 协议
     */
    public RegistryConfig(String address, String protocol) {
        setAddress(address);
        setProtocol(protocol);
    }

    /**
     * 使用应用作用域模型、地址、协议 创建 {@code RegistryConfig}。
     *
     * @param applicationModel 应用作用域模型
     * @param address 地址
     * @param protocol 协议
     */
    public RegistryConfig(ApplicationModel applicationModel, String address, String protocol) {
        super(applicationModel);
        setAddress(address);
        setProtocol(protocol);
    }

    /**
     * 读取标识。结果取自 {@code super.getId()}。
     *
     * @return 标识
     * @see org.apache.dubbo.config.AbstractConfig#getId
     */
    @Override
    public String getId() {
        return super.getId();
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
     * 读取地址。
     *
     * @return 地址
     */
    @Parameter(excluded = true)
    public String getAddress() {
        return address;
    }

    /**
     * 设置地址。
     *
     * @param address 地址
     */
    public void setAddress(String address) {
        this.address = address;
        if (address != null) {
            try {
                URL url = URL.valueOf(address);

                // Refactor since 2.7.8
                updatePropertyIfAbsent(this::getUsername, this::setUsername, url.getUsername());
                updatePropertyIfAbsent(this::getPassword, this::setPassword, url.getPassword());
                updatePropertyIfAbsent(this::getProtocol, this::setProtocol, url.getProtocol());
                updatePropertyIfAbsent(this::getPort, this::setPort, url.getPort());

                Map<String, String> params = url.getParameters();
                if (CollectionUtils.isNotEmptyMap(params)) {
                    params.remove(BACKUP_KEY);
                }
                updateParameters(params);
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * 读取端口。
     *
     * @return 端口
     */
    public Integer getPort() {
        return port;
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public void setPort(Integer port) {
        this.port = port;
    }

    /**
     * 返回字段 {@code username}。
     */
    public String getUsername() {
        return username;
    }

    /**
     * 将 {@code username} 保存到字段 {@code username}。
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 返回字段 {@code password}。
     */
    public String getPassword() {
        return password;
    }

    /**
     * 将 {@code password} 保存到字段 {@code password}。
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 返回字段 {@code wait}。
     *
     * @return wait
     * @see org.apache.dubbo.config.ProviderConfig#getWait()
     * @deprecated
     */
    @Deprecated
    public Integer getWait() {
        return wait;
    }

    /**
     * 将 {@code wait} 保存到字段 {@code wait}。
     *
     * @param wait
     * @see org.apache.dubbo.config.ProviderConfig#setWait(Integer)
     * @deprecated
     */
    @Deprecated
    public void setWait(Integer wait) {
        this.wait = wait;
        if (wait != null && wait > 0) {
            System.setProperty(SHUTDOWN_WAIT_KEY, String.valueOf(wait));
        }
    }

    /**
     * 返回字段 {@code check}。
     *
     * @return 布尔结果
     */
    public Boolean isCheck() {
        return check;
    }

    /**
     * 将 {@code check} 保存到字段 {@code check}。
     */
    public void setCheck(Boolean check) {
        this.check = check;
    }

    /**
     * 读取文件。
     *
     * @return 文件
     */
    public String getFile() {
        return file;
    }

    /**
     * 设置文件。
     *
     * @param file 文件
     */
    public void setFile(String file) {
        this.file = file;
    }

    /**
     * 读取传输。结果取自 {@code getTransporter()}。
     *
     * @return transport
     * @see #getTransporter()
     * @deprecated
     */
    @Deprecated
    @Parameter(excluded = true, attribute = false)
    public String getTransport() {
        return getTransporter();
    }

    /**
     * 设置传输。具体调用 {@code setTransporter(transport)}。
     *
     * @param transport
     * @see #setTransporter(String)
     * @deprecated
     */
    @Deprecated
    public void setTransport(String transport) {
        setTransporter(transport);
    }

    /**
     * 返回字段 {@code transporter}。
     */
    public String getTransporter() {
        return transporter;
    }

    /**
     * 将 {@code transporter} 保存到字段 {@code transporter}。
     */
    public void setTransporter(String transporter) {
        /*if(transporter != null && transporter.length() > 0 && ! this.getExtensionLoader(Transporter.class).hasExtension(transporter)){
            throw new IllegalStateException("No such transporter type : " + transporter);
        }*/
        this.transporter = transporter;
    }

    /**
     * 读取服务端。
     *
     * @return 服务端
     */
    public String getServer() {
        return server;
    }

    /**
     * 设置服务端。
     *
     * @param server 服务端
     */
    public void setServer(String server) {
        /*if(server != null && server.length() > 0 && ! this.getExtensionLoader(Transporter.class).hasExtension(server)){
            throw new IllegalStateException("No such server type : " + server);
        }*/
        this.server = server;
    }

    /**
     * 读取客户端。
     *
     * @return 客户端
     */
    public String getClient() {
        return client;
    }

    /**
     * 设置客户端。
     *
     * @param client 客户端
     */
    public void setClient(String client) {
        /*if(client != null && client.length() > 0 && ! this.getExtensionLoader(Transporter.class).hasExtension(client)){
            throw new IllegalStateException("No such client type : " + client);
        }*/
        this.client = client;
    }

    /**
     * 读取超时时间。
     *
     * @return 超时时间
     */
    public Integer getTimeout() {
        return timeout;
    }

    /**
     * 设置超时时间。
     *
     * @param timeout 超时时间
     */
    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }

    /**
     * 返回字段 {@code session}。
     */
    public Integer getSession() {
        return session;
    }

    /**
     * 将 {@code session} 保存到字段 {@code session}。
     */
    public void setSession(Integer session) {
        this.session = session;
    }

    /**
     * 读取动态。
     *
     * @return 布尔结果
     */
    public Boolean isDynamic() {
        return dynamic;
    }

    /**
     * 设置动态。
     *
     * @param dynamic 动态
     */
    public void setDynamic(Boolean dynamic) {
        this.dynamic = dynamic;
    }

    /**
     * 读取注册。
     *
     * @return 布尔结果
     */
    public Boolean isRegister() {
        return register;
    }

    /**
     * 设置注册。
     *
     * @param register 注册
     */
    public void setRegister(Boolean register) {
        this.register = register;
    }

    /**
     * 读取订阅。
     *
     * @return 布尔结果
     */
    public Boolean isSubscribe() {
        return subscribe;
    }

    /**
     * 设置订阅。
     *
     * @param subscribe 订阅
     */
    public void setSubscribe(Boolean subscribe) {
        this.subscribe = subscribe;
    }

    /**
     * 读取集群。
     *
     * @return 集群
     */
    public String getCluster() {
        return cluster;
    }

    /**
     * 设置集群。
     *
     * @param cluster 集群
     */
    public void setCluster(String cluster) {
        this.cluster = cluster;
    }

    /**
     * 返回字段 {@code zone}。
     */
    public String getZone() {
        return zone;
    }

    /**
     * 将 {@code zone} 保存到字段 {@code zone}。
     */
    public void setZone(String zone) {
        this.zone = zone;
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
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /**
     * 设置参数集合。
     *
     * @param parameters 参数集合
     */
    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
    }

    /**
     * 更新参数集合。{@code CollectionUtils.isEmptyMap(parameters)} 成立时直接结束处理。
     *
     * @param parameters 参数集合
     */
    public void updateParameters(Map<String, String> parameters) {
        if (CollectionUtils.isEmptyMap(parameters)) {
            return;
        }
        if (this.parameters == null) {
            this.parameters = parameters;
        } else {
            this.parameters.putAll(parameters);
        }
    }

    /**
     * 返回字段 {@code simplified}。
     *
     * @return 布尔结果
     */
    public Boolean getSimplified() {
        return simplified;
    }

    /**
     * 将 {@code simplified} 保存到字段 {@code simplified}。
     */
    public void setSimplified(Boolean simplified) {
        this.simplified = simplified;
    }

    /**
     * 返回字段 {@code extraKeys}。
     */
    @Parameter(key = EXTRA_KEYS_KEY)
    public String getExtraKeys() {
        return extraKeys;
    }

    /**
     * 将 {@code extraKeys} 保存到字段 {@code extraKeys}。
     */
    public void setExtraKeys(String extraKeys) {
        this.extraKeys = extraKeys;
    }

    /**
     * 返回字段 {@code useAsConfigCenter}。
     *
     * @return 布尔结果
     */
    @Parameter(excluded = true)
    public Boolean getUseAsConfigCenter() {
        return useAsConfigCenter;
    }

    /**
     * 将 {@code useAsConfigCenter} 保存到字段 {@code useAsConfigCenter}。
     */
    public void setUseAsConfigCenter(Boolean useAsConfigCenter) {
        this.useAsConfigCenter = useAsConfigCenter;
    }

    /**
     * 返回字段 {@code useAsMetadataCenter}。
     *
     * @return 布尔结果
     */
    @Parameter(excluded = true)
    public Boolean getUseAsMetadataCenter() {
        return useAsMetadataCenter;
    }

    /**
     * 将 {@code useAsMetadataCenter} 保存到字段 {@code useAsMetadataCenter}。
     */
    public void setUseAsMetadataCenter(Boolean useAsMetadataCenter) {
        this.useAsMetadataCenter = useAsMetadataCenter;
    }

    /**
     * 返回字段 {@code accepts}。
     */
    public String getAccepts() {
        return accepts;
    }

    /**
     * 将 {@code accepts} 保存到字段 {@code accepts}。
     */
    public void setAccepts(String accepts) {
        this.accepts = accepts;
    }

    /**
     * 返回字段 {@code preferred}。
     *
     * @return 布尔结果
     */
    public Boolean getPreferred() {
        return preferred;
    }

    /**
     * 将 {@code preferred} 保存到字段 {@code preferred}。
     */
    public void setPreferred(Boolean preferred) {
        this.preferred = preferred;
    }

    /**
     * 读取权重。
     *
     * @return 权重
     */
    public Integer getWeight() {
        return weight;
    }

    /**
     * 设置权重。
     *
     * @param weight 权重
     */
    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    /**
     * 读取注册模式。
     *
     * @return 注册模式
     */
    @Parameter(key = REGISTER_MODE_KEY)
    public String getRegisterMode() {
        return registerMode;
    }

    /**
     * 设置注册模式。
     *
     * @param registerMode 注册模式
     */
    public void setRegisterMode(String registerMode) {
        this.registerMode = registerMode;
    }

    /**
     * 返回字段 {@code enableEmptyProtection}。
     *
     * @return 布尔结果
     */
    @Parameter(key = ENABLE_EMPTY_PROTECTION_KEY)
    public Boolean getEnableEmptyProtection() {
        return enableEmptyProtection;
    }

    /**
     * 将 {@code enableEmptyProtection} 保存到字段 {@code enableEmptyProtection}。
     */
    public void setEnableEmptyProtection(Boolean enableEmptyProtection) {
        this.enableEmptyProtection = enableEmptyProtection;
    }

    /**
     * 判断有效条件是否成立。
     * 判定条件为 {@code !StringUtils.isEmpty(address) || !StringUtils.isEmpty(protocol)}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.config.AbstractConfig#isValid
     */
    @Override
    @Parameter(excluded = true, attribute = false)
    public boolean isValid() {
        // empty protocol will default to 'dubbo'
        return !StringUtils.isEmpty(address) || !StringUtils.isEmpty(protocol);
    }

    /**
     * 判断默认条件是否成立。判定条件为 {@code isDefault}。
     *
     * @return 布尔结果
     * @see org.apache.dubbo.config.AbstractConfig#isDefault
     */
    @Override
    @Parameter(excluded = true)
    public Boolean isDefault() {
        return isDefault;
    }
}
