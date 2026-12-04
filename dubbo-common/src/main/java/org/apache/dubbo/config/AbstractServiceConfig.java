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

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.beans.Transient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

import static org.apache.dubbo.common.constants.CommonConstants.EXPORTER_LISTENER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.EXPORT_ASYNC_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SERVICE_EXECUTOR;
import static org.apache.dubbo.common.constants.CommonConstants.SERVICE_FILTER_KEY;

/**
 * Dubbo 配置中的 {@code AbstractServiceConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractInterfaceConfig} 的约定。
 *
 * Abstract configuration for the service.
 *
 * @export
 */
public abstract class AbstractServiceConfig extends AbstractInterfaceConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -9026290350363878309L;

    /**
     * 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。
     *
     * The service version.
     */
    protected String version;

    /**
     * 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。
     *
     * The service group.
     */
    protected String group;

    /**
     * 由 {@link #setDeprecated} 更新，{@link #isDeprecated} 读取。
     *
     * Whether the service is deprecated.
     */
    protected Boolean deprecated;

    /**
     * 延迟。由 {@link #setDelay} 更新，{@link #getDelay} 读取。
     *
     * The time delay to register the service (in milliseconds).
     */
    protected Integer delay;

    /**
     * 导出。由 {@link #setExport} 更新，{@link #getExport} 读取。
     *
     * Whether to export the service.
     */
    protected Boolean export;

    /**
     * 权重。由 {@link #setWeight} 更新，{@link #getWeight} 读取。
     *
     * The service weight.
     */
    protected Integer weight;

    /**
     * 由 {@link #setDocument} 更新，{@link #getDocument} 读取。
     *
     * Document center for the service.
     */
    protected String document;

    /**
     * 动态。由 {@link #setDynamic} 更新，{@link #isDynamic} 读取。
     *
     * Whether to register the service as a dynamic service on the registry. If true, the service
     * will be enabled automatically after registration, and manual disabling is required to stop it.
     */
    protected Boolean dynamic;

    /**
     * 令牌。由 {@code setToken} 更新，{@link #getToken} 读取。
     *
     * Whether to use a token for authentication.
     */
    protected String token;

    /**
     * 由 {@code setAccesslog} 更新，{@link #getAccesslog} 读取。
     *
     * Whether to export access logs to logs.
     */
    protected String accesslog;

    /**
     * 协议集合。由 {@link #setProtocols} 更新，{@link #getProtocols} 读取。
     *
     * List of protocols the service will export with (use this or protocolIds, not both).
     */
    protected List<ProtocolConfig> protocols;

    /**
     * 由 {@link #setProtocolIds} 更新，{@link #getProtocolIds} 读取。
     *
     * Id list of protocols the service will export with (use this or protocols, not both).
     */
    protected String protocolIds;

    /**
     * 由 {@link #setExecutes} 更新，{@link #getExecutes} 读取。
     *
     * Max allowed executing times.
     */
    private Integer executes;

    /**
     * 注册。由 {@link #setRegister} 更新，{@link #isRegister} 读取。
     *
     * Whether to register the service.
     */
    private Boolean register;

    /**
     * 由 {@link #setWarmup} 更新，{@link #getWarmup} 读取。
     *
     * Warm-up period for the service.
     */
    private Integer warmup;

    /**
     * 序列化方式。由 {@link #setSerialization} 更新，{@link #getSerialization} 读取。
     *
     * Serialization type for service communication.
     */
    private String serialization;

    /**
     * 由 {@link #setPreferSerialization} 更新，{@link #getPreferSerialization} 读取。
     *
     * Specifies the preferred serialization method for the consumer.
     *  If specified, the consumer will use this parameter first.
     * If the Dubbo Sdk you are using contains the serialization type, the serialization method specified by the argument is used.
     * <p>
     * When this parameter is null or the serialization type specified by this parameter does not exist in the Dubbo SDK, the serialization type specified by serialization is used.
     * If the Dubbo SDK if still does not exist, the default type of the Dubbo SDK is used.
     * For Dubbo SDK >= 3.2, <code>preferSerialization</code> takes precedence over <code>serialization</code>
     * <p>
     * Supports multiple values separated by commas, e.g., "fastjson2,fastjson,hessian2".
     */
    private String preferSerialization; // Default: fastjson2, hessian2

    /**
     * 导出异步。由 {@link #setExportAsync} 更新，{@link #getExportAsync} 读取。
     *
     * Weather the service is export asynchronously
     * @deprecated
     * @see ModuleConfig#exportAsync
     */
    @Deprecated
    private Boolean exportAsync;

    /**
     * 执行器。由 {@link #setExecutor} 更新，{@link #getExecutor} 读取。
     *
     * used for thread pool isolation between services
     */
    private Executor executor;

    /**
     * 由 {@link #setPayload} 更新，{@link #getPayload} 读取。
     *
     * Payload max length.
     */
    private Integer payload;

    /**
     * 由 {@link #setUseJavaPackageAsPath} 更新，{@link #getUseJavaPackageAsPath} 读取。
     *
     * Whether to use java_package in IDL as path. Default use package.
     * This param only available when service using native stub.
     */
    private Boolean useJavaPackageAsPath;

    public AbstractServiceConfig() {}

    /**
     * 将 {@code moduleModel} 传给父类构造器。
     *
     * @param moduleModel 模块作用域模型
     */
    public AbstractServiceConfig(ModuleModel moduleModel) {
        super(moduleModel);
    }

    /**
     * 检查默认。相关处理委托给 {@code super.checkDefault}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#checkDefault
     */
    @Override
    protected void checkDefault() {
        super.checkDefault();
        if (deprecated == null) {
            deprecated = false;
        }
        if (dynamic == null) {
            dynamic = true;
        }
        if (useJavaPackageAsPath == null) {
            useJavaPackageAsPath = false;
        }
        if (StringUtils.isBlank(preferSerialization)) {
            preferSerialization = serialization;
        }
    }

    /**
     * 读取版本。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#getVersion()
     */
    @Override
    public String getVersion() {
        return version;
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#setVersion
     */
    @Override
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * 读取分组。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#getGroup()
     */
    @Override
    public String getGroup() {
        return group;
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#setGroup
     */
    @Override
    public void setGroup(String group) {
        this.group = group;
    }

    /**
     * 读取延迟。
     *
     * @return 延迟
     */
    public Integer getDelay() {
        return delay;
    }

    /**
     * 设置延迟。
     *
     * @param delay 延迟
     */
    public void setDelay(Integer delay) {
        this.delay = delay;
    }

    /**
     * 读取导出。
     *
     * @return 导出
     */
    public Boolean getExport() {
        return export;
    }

    /**
     * 设置导出。
     *
     * @param export 导出
     */
    public void setExport(Boolean export) {
        this.export = export;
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
     * 返回字段 {@code document}。
     */
    @Parameter(escaped = true)
    public String getDocument() {
        return document;
    }

    /**
     * 将 {@code document} 保存到字段 {@code document}。
     */
    public void setDocument(String document) {
        this.document = document;
    }

    /**
     * 读取令牌。
     *
     * @return 令牌
     */
    public String getToken() {
        return token;
    }

    /**
     * 设置令牌。
     *
     * @param token 令牌
     */
    public void setToken(Boolean token) {
        if (token == null) {
            setToken((String) null);
        } else {
            setToken(String.valueOf(token));
        }
    }

    /**
     * 设置令牌。
     *
     * @param token 令牌
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * 返回字段 {@code deprecated}。
     *
     * @return 布尔结果
     */
    public Boolean isDeprecated() {
        return deprecated;
    }

    /**
     * 将 {@code deprecated} 保存到字段 {@code deprecated}。
     */
    public void setDeprecated(Boolean deprecated) {
        this.deprecated = deprecated;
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
     * 读取协议集合。
     *
     * @return 协议集合
     */
    public List<ProtocolConfig> getProtocols() {
        return protocols;
    }

    /**
     * 将 {@code (List<ProtocolConfig>) protocols} 保存到字段 {@code protocols}。
     *
     * @param protocols 协议集合
     */
    @SuppressWarnings({"unchecked"})
    public void setProtocols(List<? extends ProtocolConfig> protocols) {
        this.protocols = (List<ProtocolConfig>) protocols;
    }

    /**
     * 读取协议。
     * 结果取自 {@code CollectionUtils.isEmpty(protocols) ? null : protocols.get(0)}。
     *
     * @return 协议
     */
    public ProtocolConfig getProtocol() {
        return CollectionUtils.isEmpty(protocols) ? null : protocols.get(0);
    }

    /**
     * 设置协议。
     * 具体调用 {@code setProtocols(new ArrayList<>(Collections.singletonList(protocol)))}。
     *
     * @param protocol 协议
     */
    public void setProtocol(ProtocolConfig protocol) {
        setProtocols(new ArrayList<>(Collections.singletonList(protocol)));
    }

    /**
     * 返回字段 {@code protocolIds}。
     */
    @Parameter(excluded = true)
    public String getProtocolIds() {
        return protocolIds;
    }

    /**
     * 将 {@code protocolIds} 保存到字段 {@code protocolIds}。
     */
    public void setProtocolIds(String protocolIds) {
        this.protocolIds = protocolIds;
    }

    /**
     * 返回字段 {@code accesslog}。
     */
    public String getAccesslog() {
        return accesslog;
    }

    public void setAccesslog(Boolean accesslog) {
        if (accesslog == null) {
            setAccesslog((String) null);
        } else {
            setAccesslog(String.valueOf(accesslog));
        }
    }

    /**
     * 将 {@code accesslog} 保存到字段 {@code accesslog}。
     */
    public void setAccesslog(String accesslog) {
        this.accesslog = accesslog;
    }

    /**
     * 返回字段 {@code executes}。
     */
    public Integer getExecutes() {
        return executes;
    }

    /**
     * 将 {@code executes} 保存到字段 {@code executes}。
     */
    public void setExecutes(Integer executes) {
        this.executes = executes;
    }

    /**
     * 读取过滤器。结果取自 {@code super.getFilter()}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#getFilter
     */
    @Override
    @Parameter(key = SERVICE_FILTER_KEY, append = true)
    public String getFilter() {
        return super.getFilter();
    }

    /**
     * 读取监听器。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#getListener
     */
    @Override
    @Parameter(key = EXPORTER_LISTENER_KEY, append = true)
    public String getListener() {
        return listener;
    }

    /**
     * 设置监听器。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#setListener
     */
    @Override
    public void setListener(String listener) {
        this.listener = listener;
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
     * 返回字段 {@code warmup}。
     */
    public Integer getWarmup() {
        return warmup;
    }

    /**
     * 将 {@code warmup} 保存到字段 {@code warmup}。
     */
    public void setWarmup(Integer warmup) {
        this.warmup = warmup;
    }

    /**
     * 读取序列化方式。
     *
     * @return 序列化方式
     */
    public String getSerialization() {
        return serialization;
    }

    /**
     * 设置序列化方式。
     *
     * @param serialization 序列化方式
     */
    public void setSerialization(String serialization) {
        this.serialization = serialization;
    }

    /**
     * 返回字段 {@code preferSerialization}。
     */
    public String getPreferSerialization() {
        return preferSerialization;
    }

    /**
     * 将 {@code preferSerialization} 保存到字段 {@code preferSerialization}。
     */
    public void setPreferSerialization(String preferSerialization) {
        this.preferSerialization = preferSerialization;
    }

    /**
     * 读取导出异步。
     *
     * @return 导出异步
     */
    @Deprecated
    @Parameter(key = EXPORT_ASYNC_KEY)
    public Boolean getExportAsync() {
        return exportAsync;
    }

    /**
     * 设置导出异步。
     *
     * @param exportAsync 导出异步
     */
    @Deprecated
    public void setExportAsync(Boolean exportAsync) {
        this.exportAsync = exportAsync;
    }

    /**
     * 设置执行器。
     *
     * @param executor 执行器
     */
    public void setExecutor(Executor executor) {
        this.executor = executor;
    }

    /**
     * 读取执行器。
     *
     * @return 执行器
     */
    @Parameter(key = SERVICE_EXECUTOR)
    @Transient
    public Executor getExecutor() {
        return executor;
    }

    /**
     * 返回字段 {@code payload}。
     */
    public Integer getPayload() {
        return payload;
    }

    /**
     * 将 {@code payload} 保存到字段 {@code payload}。
     */
    public void setPayload(Integer payload) {
        this.payload = payload;
    }

    /**
     * 返回字段 {@code useJavaPackageAsPath}。
     *
     * @return 布尔结果
     */
    @Parameter(excluded = true, attribute = false)
    public Boolean getUseJavaPackageAsPath() {
        return useJavaPackageAsPath;
    }

    /**
     * 将 {@code useJavaPackageAsPath} 保存到字段 {@code useJavaPackageAsPath}。
     */
    public void setUseJavaPackageAsPath(Boolean useJavaPackageAsPath) {
        this.useJavaPackageAsPath = useJavaPackageAsPath;
    }
}
