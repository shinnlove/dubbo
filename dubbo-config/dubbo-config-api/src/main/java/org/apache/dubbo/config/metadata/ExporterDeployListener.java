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

import org.apache.dubbo.common.deploy.ApplicationDeployListener;
import org.apache.dubbo.common.lang.Prioritized;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.registry.client.metadata.MetadataServiceDelegation;
import org.apache.dubbo.registry.client.metadata.MetadataServiceDelegationV2;
import org.apache.dubbo.rpc.model.ApplicationModel;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_METADATA_STORAGE_TYPE;
import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_REGISTER_MODE;
import static org.apache.dubbo.common.constants.CommonConstants.INTERFACE_REGISTER_MODE;
import static org.apache.dubbo.common.constants.CommonConstants.REMOTE_METADATA_STORAGE_TYPE;

/**
 * 在 Dubbo SPI 配置中以 {@code exporter} 登记到 {@link org.apache.dubbo.common.deploy.ApplicationDeployListener}。
 * 所在模块负责Dubbo 配置。
 */
public class ExporterDeployListener implements ApplicationDeployListener, Prioritized {
    /** 元数据服务导出句柄。由 {@link #setMetadataServiceExporter} 更新，{@link #getMetadataServiceExporter} 读取。 */
    protected volatile ConfigurableMetadataServiceExporter metadataServiceExporter;

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onInitialize
     */
    @Override
    public void onInitialize(ApplicationModel scopeModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStarting
     */
    @Override
    public void onStarting(ApplicationModel scopeModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param applicationModel 应用作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStarted
     */
    @Override
    public synchronized void onStarted(ApplicationModel applicationModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onCompletion
     */
    @Override
    public void onCompletion(ApplicationModel scopeModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStopping
     */
    @Override
    public synchronized void onStopping(ApplicationModel scopeModel) {}

    /**
     * 读取元数据存储类型。
     *
     * @param applicationModel 应用作用域模型
     * @return 元数据存储类型
     */
    private String getMetadataType(ApplicationModel applicationModel) {
        String type = applicationModel
                .getApplicationConfigManager()
                .getApplicationOrElseThrow()
                .getMetadataType();
        if (StringUtils.isEmpty(type)) {
            type = DEFAULT_METADATA_STORAGE_TYPE;
        }
        return type;
    }

    /**
     * 读取注册模式。
     *
     * @param applicationModel 应用作用域模型
     * @return 注册模式
     */
    private String getRegisterMode(ApplicationModel applicationModel) {
        String type = applicationModel
                .getApplicationConfigManager()
                .getApplicationOrElseThrow()
                .getRegisterMode();
        if (StringUtils.isEmpty(type)) {
            type = DEFAULT_REGISTER_MODE;
        }
        return type;
    }

    /**
     * 读取元数据服务导出句柄。
     *
     * @return 元数据服务导出句柄
     */
    public ConfigurableMetadataServiceExporter getMetadataServiceExporter() {
        return metadataServiceExporter;
    }

    /**
     * 设置元数据服务导出句柄。
     *
     * @param metadataServiceExporter 元数据服务导出句柄
     */
    public void setMetadataServiceExporter(ConfigurableMetadataServiceExporter metadataServiceExporter) {
        this.metadataServiceExporter = metadataServiceExporter;
    }

    /**
     * 处理模块已启动。其中读取元数据存储类型的步骤交给 {@link #getMetadataType}。
     *
     * @param applicationModel 应用作用域模型
     * @see org.apache.dubbo.common.deploy.ApplicationDeployListener#onModuleStarted
     */
    @Override
    public synchronized void onModuleStarted(ApplicationModel applicationModel) {
        // start metadata service exporter
        @Deprecated
        MetadataServiceDelegation metadataService =
                applicationModel.getBeanFactory().getOrRegisterBean(MetadataServiceDelegation.class);

        MetadataServiceDelegationV2 metadataServiceV2 =
                applicationModel.getBeanFactory().getOrRegisterBean(MetadataServiceDelegationV2.class);

        if (metadataServiceExporter == null) {
            metadataServiceExporter =
                    new ConfigurableMetadataServiceExporter(applicationModel, metadataService, metadataServiceV2);
            // fixme, let's disable local metadata service export at this moment
            if (!REMOTE_METADATA_STORAGE_TYPE.equals(getMetadataType(applicationModel))
                    && !INTERFACE_REGISTER_MODE.equals(getRegisterMode(applicationModel))) {
                metadataServiceExporter.export();
            }
        }
    }

    /**
     * 处理已停止。相关处理委托给 {@code metadataServiceExporter.isExported}。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStopped
     */
    @Override
    public synchronized void onStopped(ApplicationModel scopeModel) {
        if (metadataServiceExporter != null && metadataServiceExporter.isExported()) {
            try {
                metadataServiceExporter.unexport();
            } catch (Exception ignored) {
                // ignored
            }
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @param cause 异常原因
     * @see org.apache.dubbo.common.deploy.DeployListener#onFailure
     */
    @Override
    public void onFailure(ApplicationModel scopeModel, Throwable cause) {}

    /**
     * 读取优先级。
     *
     * @see org.apache.dubbo.common.lang.Prioritized#getPriority
     */
    @Override
    public int getPriority() {
        return MAX_PRIORITY;
    }
}
