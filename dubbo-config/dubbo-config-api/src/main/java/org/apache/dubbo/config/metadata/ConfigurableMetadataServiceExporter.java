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
package org.apache.dubbo.config.metadata;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ArgumentConfig;
import org.apache.dubbo.config.MethodConfig;
import org.apache.dubbo.config.ServiceConfig;
import org.apache.dubbo.config.bootstrap.builders.InternalServiceConfigBuilder;
import org.apache.dubbo.metadata.MetadataService;
import org.apache.dubbo.metadata.MetadataServiceV2;
import org.apache.dubbo.metadata.util.MetadataServiceVersionUtils;
import org.apache.dubbo.registry.client.metadata.MetadataServiceDelegation;
import org.apache.dubbo.registry.client.metadata.MetadataServiceDelegationV2;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static org.apache.dubbo.common.constants.CommonConstants.METADATA_SERVICE_PORT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.METADATA_SERVICE_PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TRIPLE;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_METADATA_SERVICE_EXPORTED;
import static org.apache.dubbo.metadata.util.MetadataServiceVersionUtils.V1;
import static org.apache.dubbo.metadata.util.MetadataServiceVersionUtils.V2;

/**
 * 保存Dubbo 配置所需的元数据服务、{@code metadataServiceV2}、服务发布配置。
 * 相关操作从 {@code export} 进入。
 *
 * Export metadata service
 */
public class ConfigurableMetadataServiceExporter {

    /** 记录 ConfigurableMetadataServiceExporter 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /** 元数据服务。 */
    @Deprecated
    private final MetadataServiceDelegation metadataService;

    /** 在 {@link #exportV2} 中通过 {@code setMetadataUrl} 访问的 {@code MetadataServiceDelegationV2}。 */
    private final MetadataServiceDelegationV2 metadataServiceV2;

    /** 服务发布配置。 */
    @Deprecated
    private volatile ServiceConfig<MetadataService> serviceConfig;

    /** 在 {@link #getExportedUrls} 中通过 {@code getExportedUrls} 访问的 {@code ServiceConfig}。 */
    private volatile ServiceConfig<MetadataServiceV2> serviceConfigV2;

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /**
     * 构造时保存应用作用域模型、元数据服务、{@code metadataServiceV2}。
     *
     * @param applicationModel 应用作用域模型
     * @param metadataService 元数据服务
     */
    public ConfigurableMetadataServiceExporter(
            ApplicationModel applicationModel,
            MetadataServiceDelegation metadataService,
            MetadataServiceDelegationV2 metadataServiceV2) {
        this.applicationModel = applicationModel;
        this.metadataService = metadataService;
        this.metadataServiceV2 = metadataServiceV2;
    }

    /**
     * 其中判断导出条件是否成立的步骤交给 {@link #isExported}。
     */
    public synchronized ConfigurableMetadataServiceExporter export() {
        if (!isExported()) {
            if (MetadataServiceVersionUtils.needExportV1(applicationModel)) {
                exportV1();
            }
            if (MetadataServiceVersionUtils.needExportV2(applicationModel)) {
                exportV2();
            }
        } else {
            if (logger.isWarnEnabled()) {
                logger.warn(
                        CONFIG_METADATA_SERVICE_EXPORTED,
                        "",
                        "",
                        "The MetadataService has been exported : " + getExportedUrls());
            }
        }

        return this;
    }

    /**
     * 读取导出标志URL集合。相关处理委托给 {@code urls.addAll}。
     *
     * Get exported urls which include v1 and v2 if existed
     * @return exported urls
     */
    public List<URL> getExportedUrls() {
        List<URL> urls = new ArrayList<>();
        if (serviceConfig != null) {
            urls.addAll(serviceConfig.getExportedUrls());
        }
        if (serviceConfigV2 != null) {
            urls.addAll(serviceConfigV2.getExportedUrls());
        }
        return urls;
    }

    /** 字符串常量，取值为 {@code "internal-metadata-registry"}。 */
    private static final String INTERNAL_METADATA_REGISTRY_ID = "internal-metadata-registry";

    /**
     * 其中读取应用配置的步骤交给 {@link #getApplicationConfig}。
     */
    private void exportV1() {
        ExecutorService internalServiceExecutor = applicationModel
                .getFrameworkModel()
                .getBeanFactory()
                .getBean(FrameworkExecutorRepository.class)
                .getInternalServiceExecutor();
        this.serviceConfig = InternalServiceConfigBuilder.<MetadataService>newBuilder(applicationModel)
                .interfaceClass(MetadataService.class)
                .protocol(getApplicationConfig().getMetadataServiceProtocol(), METADATA_SERVICE_PROTOCOL_KEY)
                .port(getApplicationConfig().getMetadataServicePort(), METADATA_SERVICE_PORT_KEY)
                .registryId(INTERNAL_METADATA_REGISTRY_ID)
                .executor(internalServiceExecutor)
                .ref(metadataService)
                .version(V1)
                .build(configConsumer -> configConsumer.setMethods(generateMethodConfig()));

        serviceConfig.export();
        metadataService.setMetadataURL(serviceConfig.getExportedUrls().get(0));

        if (logger.isInfoEnabled()) {
            logger.info("[SERVICE_PUBLISH] [METADATA_REGISTER] The MetadataService exports urls : "
                    + serviceConfig.getExportedUrls());
        }
    }

    /**
     * 其中读取应用配置的步骤交给 {@link #getApplicationConfig}。
     */
    private void exportV2() {
        ExecutorService internalServiceExecutor = applicationModel
                .getFrameworkModel()
                .getBeanFactory()
                .getBean(FrameworkExecutorRepository.class)
                .getInternalServiceExecutor();
        this.serviceConfigV2 = InternalServiceConfigBuilder.<MetadataServiceV2>newBuilder(applicationModel)
                .interfaceClass(MetadataServiceV2.class)
                .protocol(TRIPLE, METADATA_SERVICE_PROTOCOL_KEY)
                .port(getApplicationConfig().getMetadataServicePort(), METADATA_SERVICE_PORT_KEY)
                .registryId(INTERNAL_METADATA_REGISTRY_ID)
                .executor(internalServiceExecutor)
                .ref(metadataServiceV2)
                .version(V2)
                .build();

        serviceConfigV2.export();
        metadataServiceV2.setMetadataUrl(serviceConfigV2.getExportedUrls().get(0));

        if (logger.isInfoEnabled()) {
            logger.info("[SERVICE_PUBLISH][METADATA_REGISTER] The MetadataServiceV2 exports urls : "
                    + serviceConfigV2.getExportedUrls());
        }
    }

    /**
     * 其中判断导出条件是否成立的步骤交给 {@link #isExported}。
     */
    public ConfigurableMetadataServiceExporter unexport() {
        if (isExported()) {
            serviceConfig.unexport();
            serviceConfigV2.unexport();
            metadataService.setMetadataURL(null);
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code serviceConfig.isExported}。
     *
     * @return 条件是否成立
     */
    private boolean v1Exported() {
        return serviceConfig != null && serviceConfig.isExported() && !serviceConfig.isUnexported();
    }

    /**
     * 相关处理委托给 {@code serviceConfigV2.isExported}。
     *
     * @return 条件是否成立
     */
    private boolean v2Exported() {
        return serviceConfigV2 != null && serviceConfigV2.isExported() && !serviceConfigV2.isUnexported();
    }

    /**
     * 判断导出条件是否成立。判定条件为 {@code v1Exported() || v2Exported()}。
     *
     * @return 条件是否成立
     */
    public boolean isExported() {
        return v1Exported() || v2Exported();
    }

    /**
     * 读取应用配置。
     * 结果取自 {@code applicationModel.getApplicationConfigManager().getApplication().get()}。
     *
     * @return 应用配置
     */
    private ApplicationConfig getApplicationConfig() {
        return applicationModel.getApplicationConfigManager().getApplication().get();
    }

    /**
     * 生成方法配置。相关处理委托给 {@code methodConfig.setName}。
     *
     * Generate Method Config for Service Discovery Metadata <p/>
     * <p>
     * Make {@link MetadataService} support argument callback,
     * used to notify {@link org.apache.dubbo.registry.client.ServiceInstance}'s
     * metadata change event
     *
     * @since 3.0
     */
    private List<MethodConfig> generateMethodConfig() {
        MethodConfig methodConfig = new MethodConfig();
        methodConfig.setName("getAndListenInstanceMetadata");

        ArgumentConfig argumentConfig = new ArgumentConfig();
        argumentConfig.setIndex(1);
        argumentConfig.setCallback(true);

        methodConfig.setArguments(Collections.singletonList(argumentConfig));

        return Collections.singletonList(methodConfig);
    }
}
