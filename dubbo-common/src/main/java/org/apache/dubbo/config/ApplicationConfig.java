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

import org.apache.dubbo.common.aot.NativeDetector;
import org.apache.dubbo.common.compiler.support.AdaptiveCompiler;
import org.apache.dubbo.common.infra.InfraAdapter;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.apache.dubbo.common.constants.CommonConstants.APPLICATION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.APPLICATION_PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.APPLICATION_VERSION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.DUBBO;
import static org.apache.dubbo.common.constants.CommonConstants.DUMP_DIRECTORY;
import static org.apache.dubbo.common.constants.CommonConstants.DUMP_ENABLE;
import static org.apache.dubbo.common.constants.CommonConstants.EXECUTOR_MANAGEMENT_MODE;
import static org.apache.dubbo.common.constants.CommonConstants.EXECUTOR_MANAGEMENT_MODE_ISOLATION;
import static org.apache.dubbo.common.constants.CommonConstants.HOST_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.LIVENESS_PROBE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.METADATA_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.METADATA_SERVICE_PORT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.METADATA_SERVICE_PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.READINESS_PROBE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REGISTRY_LOCAL_FILE_CACHE_ENABLED;
import static org.apache.dubbo.common.constants.CommonConstants.SHUTDOWN_WAIT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.STARTUP_PROBE;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_UNEXPECTED_EXCEPTION;
import static org.apache.dubbo.common.constants.QosConstants.ACCEPT_FOREIGN_IP;
import static org.apache.dubbo.common.constants.QosConstants.ACCEPT_FOREIGN_IP_COMPATIBLE;
import static org.apache.dubbo.common.constants.QosConstants.ACCEPT_FOREIGN_IP_WHITELIST;
import static org.apache.dubbo.common.constants.QosConstants.ACCEPT_FOREIGN_IP_WHITELIST_COMPATIBLE;
import static org.apache.dubbo.common.constants.QosConstants.ANONYMOUS_ACCESS_ALLOW_COMMANDS;
import static org.apache.dubbo.common.constants.QosConstants.ANONYMOUS_ACCESS_PERMISSION_LEVEL;
import static org.apache.dubbo.common.constants.QosConstants.ANONYMOUS_ACCESS_PERMISSION_LEVEL_COMPATIBLE;
import static org.apache.dubbo.common.constants.QosConstants.QOS_CHECK;
import static org.apache.dubbo.common.constants.QosConstants.QOS_ENABLE;
import static org.apache.dubbo.common.constants.QosConstants.QOS_ENABLE_COMPATIBLE;
import static org.apache.dubbo.common.constants.QosConstants.QOS_HOST;
import static org.apache.dubbo.common.constants.QosConstants.QOS_HOST_COMPATIBLE;
import static org.apache.dubbo.common.constants.QosConstants.QOS_PORT;
import static org.apache.dubbo.common.constants.QosConstants.QOS_PORT_COMPATIBLE;
import static org.apache.dubbo.common.constants.RegistryConstants.ENABLE_EMPTY_PROTECTION_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTER_MODE_KEY;
import static org.apache.dubbo.config.Constants.DEFAULT_APP_NAME;
import static org.apache.dubbo.config.Constants.DEFAULT_NATIVE_COMPILER;
import static org.apache.dubbo.config.Constants.DEVELOPMENT_ENVIRONMENT;
import static org.apache.dubbo.config.Constants.PRODUCTION_ENVIRONMENT;
import static org.apache.dubbo.config.Constants.TEST_ENVIRONMENT;

/**
 * 应用级配置。应用名称参与实例注册和可观测性标识，QoS、序列化、元数据及服务发现等选项影响同一应用内的服务。
 *
 * Configuration for the dubbo application.
 *
 * @export
 */
public class ApplicationConfig extends AbstractConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 5508512956753757169L;

    /** 记录 ApplicationConfig 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER = LoggerFactory.getErrorTypeAwareLogger(ApplicationConfig.class);

    /**
     * 名称。由 {@link #setName} 更新，{@link #getName} 读取。
     *
     * The Application name.
     */
    private String name;

    /**
     * 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。
     *
     * The application version.
     */
    private String version;

    /**
     * 由 {@link #setOwner} 更新，{@link #getOwner} 读取。
     *
     * The application owner.
     */
    private String owner;

    /**
     * 由 {@link #setOrganization} 更新，{@link #getOrganization} 读取。
     *
     * The application's organization (BU).
     */
    private String organization;

    /**
     * 由 {@link #setArchitecture} 更新，{@link #getArchitecture} 读取。
     *
     * Architecture layer.
     */
    private String architecture;

    /**
     * 配置环境。由 {@link #setEnvironment} 更新，{@link #getEnvironment} 读取。
     *
     * Environment, e.g., dev, test, or production.
     */
    private String environment;

    /**
     * 保存 {@link #getCompiler} 返回的值。
     *
     * Java compiler.
     */
    private String compiler;

    /**
     * 日志记录器。由 {@link #setLogger} 更新，{@link #getLogger} 读取。
     *
     * The type of log access.
     */
    private String logger;

    /**
     * 由 {@link #setRegistry} 更新，{@link #getRegistries} 读取。
     *
     * Registry centers.
     */
    private List<RegistryConfig> registries;

    /**
     * 由 {@link #setRegistryIds} 更新，{@link #getRegistryIds} 读取。
     *
     * The comma-separated list of registry IDs to which the service will be registered.
     */
    private String registryIds;

    /**
     * 监控器。由 {@code setMonitor} 更新，{@link #getMonitor} 读取。
     *
     * Monitor center.
     */
    private MonitorConfig monitor;

    /**
     * 由 {@link #setDumpDirectory} 更新，{@link #getDumpDirectory} 读取。
     *
     * Directory for saving thread dump.
     */
    private String dumpDirectory;

    /**
     * 由 {@link #setDumpEnable} 更新，{@link #getDumpEnable} 读取。
     *
     * Whether to enable saving thread dump or not.
     */
    private Boolean dumpEnable;

    /**
     * 由 {@link #setQosEnable} 更新，{@link #getQosEnable} 读取。
     *
     * Whether to enable Quality of Service (QoS) or not.
     */
    private Boolean qosEnable;

    /**
     * 由 {@link #setQosCheck} 更新，{@link #getQosCheck} 读取。
     *
     * Whether QoS should start successfully or not, will check qosEnable first.
     */
    private Boolean qosCheck;

    /**
     * 由 {@link #setQosHost} 更新，{@link #getQosHost} 读取。
     *
     * The QoS host to listen.
     */
    private String qosHost;

    /**
     * 由 {@link #setQosPort} 更新，{@link #getQosPort} 读取。
     *
     * The QoS port to listen.
     */
    private Integer qosPort;

    /**
     * 由 {@link #setQosAcceptForeignIp} 更新，{@link #getQosAcceptForeignIp} 读取。
     *
     * Should we accept foreign IP or not?
     */
    private Boolean qosAcceptForeignIp;

    /**
     * 由 {@link #setQosAcceptForeignIpWhitelist} 更新，{@link #getQosAcceptForeignIpWhitelist} 读取。
     *
     * When we disable accepting foreign IP, support specifying foreign IPs in the whitelist.
     */
    private String qosAcceptForeignIpWhitelist;

    /**
     * 由 {@link #setQosAnonymousAccessPermissionLevel} 更新，{@link #getQosAnonymousAccessPermissionLevel} 读取。
     *
     * The anonymous (any foreign IP) access permission level, default is NONE, which means no access to any command.
     */
    private String qosAnonymousAccessPermissionLevel;

    /**
     * 由 {@link #setQosAnonymousAllowCommands} 更新，{@link #getQosAnonymousAllowCommands} 读取。
     *
     * The anonymous (any foreign IP) allowed commands, default is empty, which means no access to any command.
     */
    private String qosAnonymousAllowCommands;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * Customized parameters.
     */
    private Map<String, String> parameters;

    /**
     * 由 {@link #setShutwait} 更新，{@link #getShutwait} 读取。
     *
     * Config the shutdown wait.
     */
    private String shutwait;

    /**
     * 保存 {@link #getHostname} 返回的值。
     *
     * Hostname.
     */
    private String hostname;

    /**
     * 元数据存储类型。由 {@link #setMetadataType} 更新，{@link #getMetadataType} 读取。
     *
     * Metadata type, local or remote. If 'remote' is chosen, you need to specify a metadata center further.
     */
    private String metadataType;

    /**
     * 注册消费者。由 {@link #setRegisterConsumer} 更新，{@link #getRegisterConsumer} 读取。
     *
     * Used to control whether to register the instance with the registry or not. Set to 'false' only when the instance is a pure consumer.
     */
    private Boolean registerConsumer;

    /**
     * 仓库。由 {@link #setRepository} 更新，{@link #getRepository} 读取。
     *
     * Repository.
     */
    private String repository;

    /**
     * 启用开关文件缓存。由 {@link #setEnableFileCache} 更新，{@link #getEnableFileCache} 读取。
     *
     * Whether to enable file caching.
     */
    private Boolean enableFileCache;

    /**
     * 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。
     *
     * The preferred protocol (name) of this application, convenient for places where it's hard to determine the preferred protocol.
     */
    private String protocol;

    /**
     * 元数据服务协议。
     * 由 {@link #setMetadataServiceProtocol} 更新，{@link #getMetadataServiceProtocol} 读取。
     *
     * The protocol used for peer-to-peer metadata transmission.
     */
    private String metadataServiceProtocol;

    /**
     * 元数据服务端口。
     * 由 {@link #setMetadataServicePort} 更新，{@link #getMetadataServicePort} 读取。
     *
     * Metadata Service, used in Service Discovery.
     */
    private Integer metadataServicePort;

    /**
     * 映射重试间隔。
     * 由 {@link #setMappingRetryInterval} 更新，{@link #getMappingRetryInterval} 读取。
     *
     * The retry interval of service name mapping.
     */
    private Integer mappingRetryInterval;

    /**
     * 由 {@link #setLivenessProbe} 更新，{@link #getLivenessProbe} 读取。
     *
     * Used to set extensions of the probe in QoS.
     */
    private String livenessProbe;

    /**
     * 由 {@link #setReadinessProbe} 更新，{@link #getReadinessProbe} 读取。
     *
     * The probe for checking the readiness of the application.
     */
    private String readinessProbe;

    /**
     * 由 {@link #setStartupProbe} 更新，{@link #getStartupProbe} 读取。
     *
     * The probe for checking the startup of the application.
     */
    private String startupProbe;

    /**
     * 注册模式。由 {@link #setRegisterMode} 更新，{@link #getRegisterMode} 读取。
     *
     * Register mode.
     */
    private String registerMode;

    /**
     * 由 {@link #setEnableEmptyProtection} 更新，{@link #getEnableEmptyProtection} 读取。
     *
     * Whether to enable protection against empty objects.
     */
    private Boolean enableEmptyProtection;

    /**
     * 由 {@link #setSerializeCheckStatus} 更新，{@link #getSerializeCheckStatus} 读取。
     *
     * The status of class serialization checking.
     */
    private String serializeCheckStatus;

    /**
     * 由 {@link #setAutoTrustSerializeClass} 更新，{@link #getAutoTrustSerializeClass} 读取。
     *
     * Whether to automatically trust serialized classes.
     */
    private Boolean autoTrustSerializeClass;

    /**
     * 由 {@link #setTrustSerializeClassLevel} 更新，{@link #getTrustSerializeClassLevel} 读取。
     *
     * The trust level for serialized classes.
     */
    private Integer trustSerializeClassLevel;

    /**
     * 由 {@link #setCheckSerializable} 更新，{@link #getCheckSerializable} 读取。
     *
     * Whether to check serializable.
     */
    private Boolean checkSerializable;

    /**
     * 由 {@link #setExecutorManagementMode} 更新，{@link #getExecutorManagementMode} 读取。
     *
     * Thread pool management mode: 'default' or 'isolation'.
     */
    private String executorManagementMode;

    /**
     * 由 {@link #setOnlyUseMetadataV2} 更新，{@link #getOnlyUseMetadataV2} 读取。
     *
     * Only use the new version of metadataService (MetadataServiceV2).
     * <br> MetadataServiceV2 have better compatibility with other language's dubbo implement (dubbo-go).
     * <br> If set to false (default):
     * <br>  1. If your services are using triple protocol and {@link #metadataServiceProtocol} is not set
     * <br>     - Dubbo will export both MetadataService and MetadataServiceV2 with triple
     * <br>  2. Set {@link #metadataServiceProtocol} = tri
     * <br>     - Dubbo will export both MetadataService and MetadataServiceV2 with triple
     * <br>  3. Set {@link #metadataServiceProtocol} != tri
     * <br>     - Dubbo will only export MetadataService
     * <br>  4. Your services are not using triple protocol, and {@link #metadataServiceProtocol} is not set
     * <br>     - Dubbo will only export MetadataService
     * <br>
     * <br>  If set to true, dubbo will try to only use MetadataServiceV2.
     * <br>  It only activates when meet at least one of the following cases:
     * <br>     1. Manually set {@link #metadataServiceProtocol} = tri
     * <br>     2. Your services are using triple protocol
     * <br>
     */
    private Boolean onlyUseMetadataV2;

    public ApplicationConfig() {}

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public ApplicationConfig(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 使用名称 创建 {@code ApplicationConfig}。
     *
     * @param name 名称
     */
    public ApplicationConfig(String name) {
        setName(name);
    }

    /**
     * 使用应用作用域模型、名称 创建 {@code ApplicationConfig}。
     *
     * @param applicationModel 应用作用域模型
     * @param name 名称
     */
    public ApplicationConfig(ApplicationModel applicationModel, String name) {
        super(applicationModel);
        setName(name);
    }

    /**
     * 检查默认。相关处理委托给 {@code super.checkDefault}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#checkDefault
     */
    @Override
    protected void checkDefault() {
        super.checkDefault();
        if (protocol == null) {
            protocol = DUBBO;
        }
        if (hostname == null) {
            try {
                hostname = InetAddress.getLocalHost().getHostName();
            } catch (UnknownHostException e) {
                LOGGER.warn(COMMON_UNEXPECTED_EXCEPTION, "", "", "Failed to get the hostname of current instance.", e);
                hostname = "UNKNOWN";
            }
        }
        if (executorManagementMode == null) {
            executorManagementMode = EXECUTOR_MANAGEMENT_MODE_ISOLATION;
        }
        if (enableFileCache == null) {
            enableFileCache = Boolean.TRUE;
        }
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    @Parameter(key = APPLICATION_KEY, required = true)
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取版本。
     *
     * @return 版本
     */
    @Parameter(key = APPLICATION_VERSION_KEY)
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
     * 返回字段 {@code owner}。
     */
    public String getOwner() {
        return owner;
    }

    /**
     * 将 {@code owner} 保存到字段 {@code owner}。
     */
    public void setOwner(String owner) {
        this.owner = owner;
    }

    /**
     * 返回字段 {@code organization}。
     */
    public String getOrganization() {
        return organization;
    }

    /**
     * 将 {@code organization} 保存到字段 {@code organization}。
     */
    public void setOrganization(String organization) {
        this.organization = organization;
    }

    /**
     * 返回字段 {@code architecture}。
     */
    public String getArchitecture() {
        return architecture;
    }

    /**
     * 将 {@code architecture} 保存到字段 {@code architecture}。
     */
    public void setArchitecture(String architecture) {
        this.architecture = architecture;
    }

    /**
     * 读取配置环境。
     *
     * @return 配置环境
     */
    public String getEnvironment() {
        return environment;
    }

    /**
     * 设置配置环境。
     *
     * @param environment 配置环境
     */
    public void setEnvironment(String environment) {
        if (environment != null
                && !(DEVELOPMENT_ENVIRONMENT.equals(environment)
                        || TEST_ENVIRONMENT.equals(environment)
                        || PRODUCTION_ENVIRONMENT.equals(environment))) {

            throw new IllegalStateException(String.format(
                    "Unsupported environment: %s, only support %s/%s/%s, default is %s.",
                    environment,
                    DEVELOPMENT_ENVIRONMENT,
                    TEST_ENVIRONMENT,
                    PRODUCTION_ENVIRONMENT,
                    PRODUCTION_ENVIRONMENT));
        }
        this.environment = environment;
    }

    /**
     * 读取注册中心。
     * 结果取自 {@code CollectionUtils.isEmpty(registries) ? null : registries.get(0)}。
     *
     * @return 注册中心
     */
    public RegistryConfig getRegistry() {
        return CollectionUtils.isEmpty(registries) ? null : registries.get(0);
    }

    /**
     * 设置注册中心。通过 {@code registries} 追加条目。
     *
     * @param registry 注册中心
     */
    public void setRegistry(RegistryConfig registry) {
        List<RegistryConfig> registries = new ArrayList<>(1);
        registries.add(registry);
        this.registries = registries;
    }

    /**
     * 返回字段 {@code registries}。
     */
    public List<RegistryConfig> getRegistries() {
        return registries;
    }

    /**
     * 将 {@code (List<RegistryConfig>) registries} 保存到字段 {@code registries}。
     */
    @SuppressWarnings({"unchecked"})
    public void setRegistries(List<? extends RegistryConfig> registries) {
        this.registries = (List<RegistryConfig>) registries;
    }

    /**
     * 返回字段 {@code registryIds}。
     */
    @Parameter(excluded = true)
    public String getRegistryIds() {
        return registryIds;
    }

    /**
     * 将 {@code registryIds} 保存到字段 {@code registryIds}。
     */
    public void setRegistryIds(String registryIds) {
        this.registryIds = registryIds;
    }

    /**
     * 读取监控器。
     *
     * @return 监控器
     */
    public MonitorConfig getMonitor() {
        return monitor;
    }

    /**
     * 将 {@code new MonitorConfig(monitor)} 保存到字段 {@code monitor}。
     *
     * @param monitor 监控器
     */
    public void setMonitor(String monitor) {
        this.monitor = new MonitorConfig(monitor);
    }

    /**
     * 设置监控器。
     *
     * @param monitor 监控器
     */
    public void setMonitor(MonitorConfig monitor) {
        this.monitor = monitor;
    }

    /**
     * {@code NativeDetector.inNativeImage()} 成立时返回 {@code DEFAULT_NATIVE_COMPILER}。
     * 相关处理委托给 {@code NativeDetector.inNativeImage}。
     */
    public String getCompiler() {
        if (NativeDetector.inNativeImage()) {
            return DEFAULT_NATIVE_COMPILER;
        } else {
            return compiler;
        }
    }

    /**
     * 相关处理委托给 {@code AdaptiveCompiler.setDefaultCompiler}。
     */
    public void setCompiler(String compiler) {

        if (NativeDetector.inNativeImage()) {
            this.compiler = DEFAULT_NATIVE_COMPILER;
            AdaptiveCompiler.setDefaultCompiler(DEFAULT_NATIVE_COMPILER);
        } else {
            this.compiler = compiler;
            AdaptiveCompiler.setDefaultCompiler(compiler);
        }
    }

    /**
     * 读取日志记录器。
     *
     * @return 日志记录器
     */
    public String getLogger() {
        return logger;
    }

    /**
     * 设置日志记录器。
     *
     * @param logger 日志记录器
     */
    public void setLogger(String logger) {
        this.logger = logger;
        LoggerFactory.setLoggerAdapter(getApplicationModel().getFrameworkModel(), logger);
    }

    /**
     * 返回字段 {@code dumpDirectory}。
     */
    @Parameter(key = DUMP_DIRECTORY)
    public String getDumpDirectory() {
        return dumpDirectory;
    }

    /**
     * 将 {@code dumpDirectory} 保存到字段 {@code dumpDirectory}。
     */
    public void setDumpDirectory(String dumpDirectory) {
        this.dumpDirectory = dumpDirectory;
    }

    /**
     * 返回字段 {@code dumpEnable}。
     *
     * @return 布尔结果
     */
    @Parameter(key = DUMP_ENABLE)
    public Boolean getDumpEnable() {
        return dumpEnable;
    }

    /**
     * 将 {@code dumpEnable} 保存到字段 {@code dumpEnable}。
     */
    public void setDumpEnable(Boolean dumpEnable) {
        this.dumpEnable = dumpEnable;
    }

    /**
     * 返回字段 {@code qosEnable}。
     *
     * @return 布尔结果
     */
    @Parameter(key = QOS_ENABLE)
    public Boolean getQosEnable() {
        return qosEnable;
    }

    /**
     * 将 {@code qosEnable} 保存到字段 {@code qosEnable}。
     */
    public void setQosEnable(Boolean qosEnable) {
        this.qosEnable = qosEnable;
    }

    /**
     * 返回字段 {@code qosCheck}。
     *
     * @return 布尔结果
     */
    @Parameter(key = QOS_CHECK)
    public Boolean getQosCheck() {
        return qosCheck;
    }

    /**
     * 将 {@code qosCheck} 保存到字段 {@code qosCheck}。
     */
    public void setQosCheck(Boolean qosCheck) {
        this.qosCheck = qosCheck;
    }

    /**
     * 返回字段 {@code qosHost}。
     */
    @Parameter(key = QOS_HOST)
    public String getQosHost() {
        return qosHost;
    }

    /**
     * 将 {@code qosHost} 保存到字段 {@code qosHost}。
     */
    public void setQosHost(String qosHost) {
        this.qosHost = qosHost;
    }

    /**
     * 返回字段 {@code qosPort}。
     */
    @Parameter(key = QOS_PORT)
    public Integer getQosPort() {
        return qosPort;
    }

    /**
     * 将 {@code qosPort} 保存到字段 {@code qosPort}。
     */
    public void setQosPort(Integer qosPort) {
        this.qosPort = qosPort;
    }

    /**
     * 返回字段 {@code qosAcceptForeignIp}。
     *
     * @return 布尔结果
     */
    @Parameter(key = ACCEPT_FOREIGN_IP)
    public Boolean getQosAcceptForeignIp() {
        return qosAcceptForeignIp;
    }

    /**
     * 将 {@code qosAcceptForeignIp} 保存到字段 {@code qosAcceptForeignIp}。
     */
    public void setQosAcceptForeignIp(Boolean qosAcceptForeignIp) {
        this.qosAcceptForeignIp = qosAcceptForeignIp;
    }

    /**
     * 返回字段 {@code qosAcceptForeignIpWhitelist}。
     */
    @Parameter(key = ACCEPT_FOREIGN_IP_WHITELIST)
    public String getQosAcceptForeignIpWhitelist() {
        return qosAcceptForeignIpWhitelist;
    }

    /**
     * 将 {@code qosAcceptForeignIpWhitelist} 保存到字段 {@code qosAcceptForeignIpWhitelist}。
     */
    public void setQosAcceptForeignIpWhitelist(String qosAcceptForeignIpWhitelist) {
        this.qosAcceptForeignIpWhitelist = qosAcceptForeignIpWhitelist;
    }

    /**
     * 返回字段 {@code qosAnonymousAccessPermissionLevel}。
     */
    @Parameter(key = ANONYMOUS_ACCESS_PERMISSION_LEVEL)
    public String getQosAnonymousAccessPermissionLevel() {
        return qosAnonymousAccessPermissionLevel;
    }

    /**
     * 将 {@code qosAnonymousAccessPermissionLevel} 保存到字段 {@code qosAnonymousAccessPermissionLevel}。
     */
    public void setQosAnonymousAccessPermissionLevel(String qosAnonymousAccessPermissionLevel) {
        this.qosAnonymousAccessPermissionLevel = qosAnonymousAccessPermissionLevel;
    }

    /**
     * 返回字段 {@code qosAnonymousAllowCommands}。
     */
    @Parameter(key = ANONYMOUS_ACCESS_ALLOW_COMMANDS)
    public String getQosAnonymousAllowCommands() {
        return qosAnonymousAllowCommands;
    }

    /**
     * 将 {@code qosAnonymousAllowCommands} 保存到字段 {@code qosAnonymousAllowCommands}。
     */
    public void setQosAnonymousAllowCommands(String qosAnonymousAllowCommands) {
        this.qosAnonymousAllowCommands = qosAnonymousAllowCommands;
    }

    /**
     * 检查当前状态。判定条件为 {@code getQosEnable()}。
     *
     * The format is the same as the springboot, including: getQosEnableCompatible(), getQosPortCompatible(), getQosAcceptForeignIpCompatible().
     *
     *
     * @return 布尔结果
     */
    @Parameter(key = QOS_ENABLE_COMPATIBLE, excluded = true, attribute = false)
    public Boolean getQosEnableCompatible() {
        return getQosEnable();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code setQosEnable(qosEnable)}。
     */
    public void setQosEnableCompatible(Boolean qosEnable) {
        setQosEnable(qosEnable);
    }

    /**
     * 结果取自 {@code getQosHost()}。
     */
    @Parameter(key = QOS_HOST_COMPATIBLE, excluded = true, attribute = false)
    public String getQosHostCompatible() {
        return getQosHost();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.setQosHost(qosHost)}。
     */
    public void setQosHostCompatible(String qosHost) {
        this.setQosHost(qosHost);
    }

    /**
     * 结果取自 {@code getQosPort()}。
     */
    @Parameter(key = QOS_PORT_COMPATIBLE, excluded = true, attribute = false)
    public Integer getQosPortCompatible() {
        return getQosPort();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.setQosPort(qosPort)}。
     */
    public void setQosPortCompatible(Integer qosPort) {
        this.setQosPort(qosPort);
    }

    /**
     * 检查当前状态。判定条件为 {@code this.getQosAcceptForeignIp()}。
     *
     * @return 布尔结果
     */
    @Parameter(key = ACCEPT_FOREIGN_IP_COMPATIBLE, excluded = true, attribute = false)
    public Boolean getQosAcceptForeignIpCompatible() {
        return this.getQosAcceptForeignIp();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.setQosAcceptForeignIp(qosAcceptForeignIp)}。
     */
    public void setQosAcceptForeignIpCompatible(Boolean qosAcceptForeignIp) {
        this.setQosAcceptForeignIp(qosAcceptForeignIp);
    }

    /**
     * 结果取自 {@code this.getQosAcceptForeignIpWhitelist()}。
     */
    @Parameter(key = ACCEPT_FOREIGN_IP_WHITELIST_COMPATIBLE, excluded = true, attribute = false)
    public String getQosAcceptForeignIpWhitelistCompatible() {
        return this.getQosAcceptForeignIpWhitelist();
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.setQosAcceptForeignIpWhitelist(qosAcceptForeignIpWhitelist)}。
     */
    public void setQosAcceptForeignIpWhitelistCompatible(String qosAcceptForeignIpWhitelist) {
        this.setQosAcceptForeignIpWhitelist(qosAcceptForeignIpWhitelist);
    }

    /**
     * 结果取自 {@code this.getQosAnonymousAccessPermissionLevel()}。
     */
    @Parameter(key = ANONYMOUS_ACCESS_PERMISSION_LEVEL_COMPATIBLE, excluded = true, attribute = false)
    public String getQosAnonymousAccessPermissionLevelCompatible() {
        return this.getQosAnonymousAccessPermissionLevel();
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.setQosAnonymousAccessPermissionLevel(qosAnonymousAccessPermissionLevel)}。
     */
    public void setQosAnonymousAccessPermissionLevelCompatible(String qosAnonymousAccessPermissionLevel) {
        this.setQosAnonymousAccessPermissionLevel(qosAnonymousAccessPermissionLevel);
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
     * 返回字段 {@code shutwait}。
     */
    public String getShutwait() {
        return shutwait;
    }

    /**
     * 将 {@code shutwait} 保存到字段 {@code shutwait}。
     */
    public void setShutwait(String shutwait) {
        System.setProperty(SHUTDOWN_WAIT_KEY, shutwait);
        this.shutwait = shutwait;
    }

    /**
     * 返回字段 {@code hostname}。
     */
    @Parameter(excluded = true)
    public String getHostname() {
        return hostname;
    }

    /**
     * 判断有效条件是否成立。判定条件为 {@code !StringUtils.isEmpty(name)}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.config.AbstractConfig#isValid
     */
    @Override
    @Parameter(excluded = true, attribute = false)
    public boolean isValid() {
        return !StringUtils.isEmpty(name);
    }

    /**
     * 读取元数据存储类型。
     *
     * @return 元数据存储类型
     */
    @Parameter(key = METADATA_KEY)
    public String getMetadataType() {
        return metadataType;
    }

    /**
     * 设置元数据存储类型。
     *
     * @param metadataType 元数据存储类型
     */
    public void setMetadataType(String metadataType) {
        this.metadataType = metadataType;
    }

    /**
     * 读取注册消费者。
     *
     * @return 注册消费者
     */
    public Boolean getRegisterConsumer() {
        return registerConsumer;
    }

    /**
     * 设置注册消费者。
     *
     * @param registerConsumer 注册消费者
     */
    public void setRegisterConsumer(Boolean registerConsumer) {
        this.registerConsumer = registerConsumer;
    }

    /**
     * 读取仓库。
     *
     * @return 仓库
     */
    public String getRepository() {
        return repository;
    }

    /**
     * 设置仓库。
     *
     * @param repository 仓库
     */
    public void setRepository(String repository) {
        this.repository = repository;
    }

    /**
     * 读取启用开关文件缓存。
     *
     * @return 启用开关文件缓存
     */
    @Parameter(key = REGISTRY_LOCAL_FILE_CACHE_ENABLED)
    public Boolean getEnableFileCache() {
        return enableFileCache;
    }

    /**
     * 设置启用开关文件缓存。
     *
     * @param enableFileCache 启用开关文件缓存
     */
    public void setEnableFileCache(Boolean enableFileCache) {
        this.enableFileCache = enableFileCache;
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
     * 读取协议。
     *
     * @return 协议
     */
    @Parameter(excluded = true, key = APPLICATION_PROTOCOL_KEY)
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
     * 读取元数据服务端口。
     *
     * @return 元数据服务端口
     */
    @Parameter(key = METADATA_SERVICE_PORT_KEY)
    public Integer getMetadataServicePort() {
        return metadataServicePort;
    }

    /**
     * 设置元数据服务端口。
     *
     * @param metadataServicePort 元数据服务端口
     */
    public void setMetadataServicePort(Integer metadataServicePort) {
        this.metadataServicePort = metadataServicePort;
    }

    /**
     * 读取映射重试间隔。
     *
     * @return 映射重试间隔
     */
    public Integer getMappingRetryInterval() {
        return mappingRetryInterval;
    }

    /**
     * 设置映射重试间隔。
     *
     * @param mappingRetryInterval 映射重试间隔
     */
    public void setMappingRetryInterval(Integer mappingRetryInterval) {
        this.mappingRetryInterval = mappingRetryInterval;
    }

    /**
     * 读取元数据服务协议。
     *
     * @return 元数据服务协议
     */
    @Parameter(key = METADATA_SERVICE_PROTOCOL_KEY)
    public String getMetadataServiceProtocol() {
        return metadataServiceProtocol;
    }

    /**
     * 设置元数据服务协议。
     *
     * @param metadataServiceProtocol 元数据服务协议
     */
    public void setMetadataServiceProtocol(String metadataServiceProtocol) {
        this.metadataServiceProtocol = metadataServiceProtocol;
    }

    /**
     * 返回字段 {@code livenessProbe}。
     */
    @Parameter(key = LIVENESS_PROBE_KEY)
    public String getLivenessProbe() {
        return livenessProbe;
    }

    /**
     * 将 {@code livenessProbe} 保存到字段 {@code livenessProbe}。
     */
    public void setLivenessProbe(String livenessProbe) {
        this.livenessProbe = livenessProbe;
    }

    /**
     * 返回字段 {@code readinessProbe}。
     */
    @Parameter(key = READINESS_PROBE_KEY)
    public String getReadinessProbe() {
        return readinessProbe;
    }

    /**
     * 将 {@code readinessProbe} 保存到字段 {@code readinessProbe}。
     */
    public void setReadinessProbe(String readinessProbe) {
        this.readinessProbe = readinessProbe;
    }

    /**
     * 返回字段 {@code startupProbe}。
     */
    @Parameter(key = STARTUP_PROBE)
    public String getStartupProbe() {
        return startupProbe;
    }

    /**
     * 将 {@code startupProbe} 保存到字段 {@code startupProbe}。
     */
    public void setStartupProbe(String startupProbe) {
        this.startupProbe = startupProbe;
    }

    /**
     * 返回字段 {@code serializeCheckStatus}。
     */
    public String getSerializeCheckStatus() {
        return serializeCheckStatus;
    }

    /**
     * 将 {@code serializeCheckStatus} 保存到字段 {@code serializeCheckStatus}。
     */
    public void setSerializeCheckStatus(String serializeCheckStatus) {
        this.serializeCheckStatus = serializeCheckStatus;
    }

    /**
     * 返回字段 {@code autoTrustSerializeClass}。
     *
     * @return 布尔结果
     */
    public Boolean getAutoTrustSerializeClass() {
        return autoTrustSerializeClass;
    }

    /**
     * 将 {@code autoTrustSerializeClass} 保存到字段 {@code autoTrustSerializeClass}。
     */
    public void setAutoTrustSerializeClass(Boolean autoTrustSerializeClass) {
        this.autoTrustSerializeClass = autoTrustSerializeClass;
    }

    /**
     * 返回字段 {@code trustSerializeClassLevel}。
     */
    public Integer getTrustSerializeClassLevel() {
        return trustSerializeClassLevel;
    }

    /**
     * 将 {@code trustSerializeClassLevel} 保存到字段 {@code trustSerializeClassLevel}。
     */
    public void setTrustSerializeClassLevel(Integer trustSerializeClassLevel) {
        this.trustSerializeClassLevel = trustSerializeClassLevel;
    }

    /**
     * 返回字段 {@code checkSerializable}。
     *
     * @return 布尔结果
     */
    public Boolean getCheckSerializable() {
        return checkSerializable;
    }

    /**
     * 将 {@code checkSerializable} 保存到字段 {@code checkSerializable}。
     */
    public void setCheckSerializable(Boolean checkSerializable) {
        this.checkSerializable = checkSerializable;
    }

    /**
     * 将 {@code executorManagementMode} 保存到字段 {@code executorManagementMode}。
     */
    public void setExecutorManagementMode(String executorManagementMode) {
        this.executorManagementMode = executorManagementMode;
    }

    /**
     * 返回字段 {@code executorManagementMode}。
     */
    @Parameter(key = EXECUTOR_MANAGEMENT_MODE)
    public String getExecutorManagementMode() {
        return executorManagementMode;
    }

    /**
     * 返回字段 {@code onlyUseMetadataV2}。
     *
     * @return 布尔结果
     */
    @Parameter(excluded = true)
    public Boolean getOnlyUseMetadataV2() {
        return onlyUseMetadataV2;
    }

    /**
     * 将 {@code onlyUseMetadataV2} 保存到字段 {@code onlyUseMetadataV2}。
     */
    public void setOnlyUseMetadataV2(Boolean onlyUseMetadataV2) {
        this.onlyUseMetadataV2 = onlyUseMetadataV2;
    }

    /**
     * 其中追加配置环境属性集合的步骤交给 {@link #appendEnvironmentProperties}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#refresh
     */
    @Override
    public void refresh() {
        super.refresh();
        appendEnvironmentProperties();
        if (StringUtils.isEmpty(getName())) {
            this.setName(DEFAULT_APP_NAME);
            LOGGER.warn(
                    COMMON_UNEXPECTED_EXCEPTION,
                    "",
                    "",
                    "No application name was set, '" + DEFAULT_APP_NAME
                            + "' will be used as the default application name,"
                            + " it's highly recommended to set a unique and customized name for it can be critical for some service governance features.");
        }
    }

    /**
     * 追加配置环境属性集合。内部调用 {@link #getHostname}。
     */
    private void appendEnvironmentProperties() {
        if (parameters == null) {
            parameters = new HashMap<>();
        }

        Set<InfraAdapter> adapters = this.getExtensionLoader(InfraAdapter.class).getSupportedExtensionInstances();
        if (CollectionUtils.isNotEmpty(adapters)) {
            Map<String, String> inputParameters = new HashMap<>();
            inputParameters.put(APPLICATION_KEY, getName());
            inputParameters.put(HOST_KEY, getHostname());
            for (InfraAdapter adapter : adapters) {
                Map<String, String> extraParameters = adapter.getExtraAttributes(inputParameters);
                if (CollectionUtils.isNotEmptyMap(extraParameters)) {
                    extraParameters.forEach((key, value) -> {
                        for (String prefix : this.getPrefixes()) {
                            prefix += ".";
                            if (key.startsWith(prefix)) {
                                key = key.substring(prefix.length());
                            }
                            parameters.put(key, value);
                            break;
                        }
                    });
                }
            }
        }
    }
}
