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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ConsumerConfig;
import org.apache.dubbo.config.ProtocolConfig;
import org.apache.dubbo.config.ProviderConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.ServiceConfig;
import org.apache.dubbo.config.context.ModuleConfigManager;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.ProtocolServer;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.apache.dubbo.common.constants.CommonConstants.APPLICATION_PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.DUBBO_PROTOCOL;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.remoting.Constants.BIND_PORT_KEY;

/**
 * Dubbo 启动配置中的构建器。处理入口为 {@code build}。
 */
public class InternalServiceConfigBuilder<T> {

    /** 记录 InternalServiceConfigBuilder 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    private static final Set<String> ACCEPTABLE_PROTOCOL =
            Stream.of("dubbo", "tri", "injvm").collect(Collectors.toSet());

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /** 协议。 */
    private String protocol;

    /** 端口。 */
    private Integer port;

    /** 注册中心标识。由 {@link #registryId} 更新的状态。 */
    private String registryId;

    /** 服务接口类型。由 {@link #interfaceClass} 更新的状态。 */
    private Class<T> interfaceClass;

    /** 执行器。由 {@link #executor} 更新的状态。 */
    private Executor executor;

    /** 业务实现的引用。由 {@link #ref} 更新的状态。 */
    private T ref;

    /** 版本。由 {@link #version} 更新的状态。 */
    private String version;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    private InternalServiceConfigBuilder(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 新建并返回 {@code InternalServiceConfigBuilder}。
     *
     * @param applicationModel 应用作用域模型
     */
    public static <T> InternalServiceConfigBuilder<T> newBuilder(ApplicationModel applicationModel) {
        return new InternalServiceConfigBuilder<>(applicationModel);
    }

    /**
     * 设置服务接口类型。
     *
     * @param interfaceClass 服务接口类型
     */
    public InternalServiceConfigBuilder<T> interfaceClass(Class<T> interfaceClass) {
        this.interfaceClass = interfaceClass;
        return getThis();
    }

    /**
     * 设置执行器。
     *
     * @param executor 执行器
     */
    public InternalServiceConfigBuilder<T> executor(Executor executor) {
        this.executor = executor;
        return getThis();
    }

    /**
     * 设置业务实现的引用。
     *
     * @param ref 业务实现的引用
     */
    public InternalServiceConfigBuilder<T> ref(T ref) {
        this.ref = ref;
        return getThis();
    }

    /**
     * 设置注册中心标识。
     *
     * @param registryId 注册中心标识
     */
    public InternalServiceConfigBuilder<T> registryId(String registryId) {
        this.registryId = registryId;
        return getThis();
    }

    /**
     * 其中读取应用配置的步骤交给 {@link #getApplicationConfig}。
     *
     * @param protocol 协议
     * @param key 键
     */
    public InternalServiceConfigBuilder<T> protocol(String protocol, String key) {
        if (StringUtils.isEmpty(protocol) && StringUtils.isNotBlank(key)) {
            Map<String, String> params = getApplicationConfig().getParameters();

            if (CollectionUtils.isNotEmptyMap(params)) {
                protocol = params.get(key);
            }
        }
        this.protocol = StringUtils.isNotEmpty(protocol) ? protocol : getRelatedOrDefaultProtocol();

        return getThis();
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public InternalServiceConfigBuilder<T> version(String version) {
        this.version = version;
        return getThis();
    }

    /**
     * 其中读取应用配置的步骤交给 {@link #getApplicationConfig}。
     *
     * Get other configured protocol from environment in priority order. If get nothing, use default dubbo.
     *
     * @return
     */
    private String getRelatedOrDefaultProtocol() {
        String protocol = "";
        // <dubbo:protocol/>
        if (StringUtils.isEmpty(protocol)) {
            Collection<ProtocolConfig> protocols =
                    applicationModel.getApplicationConfigManager().getProtocols();
            if (CollectionUtils.isNotEmpty(protocols)) {
                protocol = protocols.stream()
                        .map(ProtocolConfig::getName)
                        .filter(StringUtils::isNotEmpty)
                        .filter(p -> ACCEPTABLE_PROTOCOL.contains(p))
                        .findFirst()
                        .orElse("");
            }
        }
        // <dubbo:provider/>
        List<ModuleModel> moduleModels = applicationModel.getPubModuleModels();
        if (StringUtils.isEmpty(protocol)) {
            Stream<ProviderConfig> providerConfigStream = moduleModels.stream()
                    .map(ModuleModel::getConfigManager)
                    .map(ModuleConfigManager::getProviders)
                    .filter(CollectionUtils::isNotEmpty)
                    .flatMap(Collection::stream);
            protocol = providerConfigStream
                    .filter((providerConfig) -> providerConfig.getProtocol() != null
                            || CollectionUtils.isNotEmpty(providerConfig.getProtocols()))
                    .map(providerConfig -> {
                        if (providerConfig.getProtocol() != null
                                && StringUtils.isNotEmpty(
                                        providerConfig.getProtocol().getName())) {
                            return providerConfig.getProtocol().getName();
                        } else {
                            return providerConfig.getProtocols().stream()
                                    .map(ProtocolConfig::getName)
                                    .filter(StringUtils::isNotEmpty)
                                    .findFirst()
                                    .orElse("");
                        }
                    })
                    .filter(StringUtils::isNotEmpty)
                    .filter(p -> ACCEPTABLE_PROTOCOL.contains(p))
                    .findFirst()
                    .orElse("");
        }
        // <dubbo:application/>
        if (StringUtils.isEmpty(protocol)) {
            protocol = getApplicationConfig().getProtocol();
            if (StringUtils.isEmpty(protocol)) {
                Map<String, String> params = getApplicationConfig().getParameters();
                if (CollectionUtils.isNotEmptyMap(params)) {
                    protocol = params.get(APPLICATION_PROTOCOL_KEY);
                }
            }
        }
        // <dubbo:consumer/>
        if (StringUtils.isEmpty(protocol)) {
            protocol = moduleModels.stream()
                    .map(ModuleModel::getConfigManager)
                    .map(ModuleConfigManager::getConsumers)
                    .filter(CollectionUtils::isNotEmpty)
                    .flatMap(Collection::stream)
                    .map(ConsumerConfig::getProtocol)
                    .filter(StringUtils::isNotEmpty)
                    .filter(p -> ACCEPTABLE_PROTOCOL.contains(p))
                    .findFirst()
                    .orElse("");
        }
        return StringUtils.isNotEmpty(protocol) && ACCEPTABLE_PROTOCOL.contains(protocol) ? protocol : DUBBO_PROTOCOL;
    }

    /**
     * 内部调用 {@link #getThis}。
     *
     * @param protocol 协议
     */
    public InternalServiceConfigBuilder<T> protocol(String protocol) {
        this.protocol(protocol, null);
        return getThis();
    }

    /**
     * 结果取自 {@code port(specPort, null)}。
     */
    public InternalServiceConfigBuilder<T> port(Integer specPort) {
        return port(specPort, null);
    }

    /**
     * 内部调用 {@link #getThis}。
     *
     * @param key 键
     */
    public InternalServiceConfigBuilder<T> port(Integer specPort, String key) {
        Assert.notEmptyString(this.protocol, "export protocol is null");
        Assert.notNull(this.interfaceClass, "export interfaceClass is null");

        if (specPort != null) {
            this.port = specPort;
            return getThis();
        }
        Map<String, String> params = getApplicationConfig().getParameters();
        if (CollectionUtils.isNotEmptyMap(params) && StringUtils.isNotBlank(key)) {
            String rawPort = getApplicationConfig().getParameters().get(key);
            if (StringUtils.isNotEmpty(rawPort)) {
                specPort = Integer.parseInt(rawPort);
            }
        }

        if (specPort == null || specPort < -1) {
            try {
                if (logger.isInfoEnabled()) {
                    logger.info(interfaceClass.getName()
                            + "Service Port hasn't been set will use default protocol defined in protocols.");
                }

                Protocol protocol =
                        applicationModel.getExtensionLoader(Protocol.class).getExtension(this.protocol);
                if (protocol != null && protocol.getServers() != null) {
                    Iterator<ProtocolServer> it = protocol.getServers().iterator();
                    // export service may export before normal service export, it.hasNext() will return false.
                    // so need use specified protocol port.
                    if (it.hasNext()) {
                        ProtocolServer server = it.next();
                        String rawPort = server.getUrl().getParameter(BIND_PORT_KEY);
                        if (rawPort == null) {
                            String addr = server.getAddress();
                            rawPort = addr.substring(addr.indexOf(":") + 1);
                        }
                        this.port = Integer.parseInt(rawPort);
                    } else {
                        ProtocolConfig specifiedProtocolConfig = getProtocolConfig();
                        if (specifiedProtocolConfig != null) {
                            Integer protocolPort = specifiedProtocolConfig.getPort();
                            if (null != protocolPort && protocolPort != -1) {
                                this.port = protocolPort;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                logger.error(
                        INTERNAL_ERROR,
                        "invalid specified " + port + "  port, error " + e.getMessage(),
                        "",
                        "Failed to find any valid protocol, will use random port to export  service.",
                        e);
            }
        }
        if (this.port == null) {
            this.port = -1;
        }
        return getThis();
    }

    /**
     * 读取协议配置。
     *
     * @return 协议配置
     */
    private ProtocolConfig getProtocolConfig() {
        return applicationModel
                .getApplicationConfigManager()
                .getProtocol(protocol)
                .orElse(null);
    }

    /**
     * 内部调用 {@link #nullAssert}。
     *
     * @param configConsumer 配置消费者
     */
    public ServiceConfig<T> build(Consumer<ServiceConfig<T>> configConsumer) {
        ProtocolConfig protocolConfig = new ProtocolConfig();
        protocolConfig.setName(this.protocol);
        protocolConfig.setPort(this.port);

        this.nullAssert();

        logger.info("[SERVICE_PUBLISH] [METADATA_REGISTER] Using " + this.protocol + " protocol to export "
                + interfaceClass.getName() + " service on port " + protocolConfig.getPort());

        applicationModel
                .getApplicationConfigManager()
                .getProtocol(this.protocol)
                .ifPresent(p -> {
                    protocolConfig.mergeProtocol(p);
                    // clear extra protocols possibly merged from global ProtocolConfig
                    protocolConfig.setExtProtocol(null);
                });

        ApplicationConfig applicationConfig = getApplicationConfig();

        ServiceConfig<T> serviceConfig = new ServiceConfig<>();
        serviceConfig.setScopeModel(applicationModel.getInternalModule());
        serviceConfig.setApplication(applicationConfig);

        RegistryConfig registryConfig = new RegistryConfig();
        registryConfig.refresh();
        registryConfig.setNeedRefresh(false);
        registryConfig.setId(this.registryId);
        registryConfig.setAddress("N/A");
        registryConfig.setScopeModel(this.applicationModel);

        serviceConfig.setRegistry(registryConfig);

        serviceConfig.setRegister(false);
        serviceConfig.setProtocol(protocolConfig);
        serviceConfig.setDelay(0);
        serviceConfig.setInterface(interfaceClass);
        serviceConfig.setRef(this.ref);
        serviceConfig.setGroup(applicationConfig.getName());

        if (StringUtils.isNotEmpty(version)) {
            serviceConfig.setVersion(version);
        } else {
            serviceConfig.setVersion("1.0.0");
        }
        serviceConfig.setFilter("-default");

        serviceConfig.setExecutor(executor);

        if (null != configConsumer) {
            configConsumer.accept(serviceConfig);
        }

        return serviceConfig;
    }

    /**
     * 结果取自 {@code build(null)}。
     */
    public ServiceConfig<T> build() {
        return build(null);
    }

    private void nullAssert() {
        Assert.notNull(port, "export service port is null");
        Assert.notNull(protocol, "export service protocol is null");
        Assert.notNull(interfaceClass, "export service interfaceClass is null");
        Assert.notNull(ref, "export service ref is null");
        Assert.notNull(registryId, "export service registryId is null");
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     */
    protected InternalServiceConfigBuilder<T> getThis() {
        return this;
    }

    /**
     * 读取应用配置。
     * 结果取自 {@code applicationModel.getApplicationConfigManager().getApplicationOrElseThrow()}。
     *
     * @return 应用配置
     */
    private ApplicationConfig getApplicationConfig() {
        return applicationModel.getApplicationConfigManager().getApplicationOrElseThrow();
    }
}
