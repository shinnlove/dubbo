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
package org.apache.dubbo.config.integration.single.exportprovider;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.registry.integration.InterfaceCompatibleRegistryProtocol;
import org.apache.dubbo.registry.integration.RegistryProtocol;
import org.apache.dubbo.registry.integration.RegistryProtocolListener;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;

import static org.apache.dubbo.config.integration.Constants.SINGLE_CONFIG_CENTER_EXPORT_PROVIDER;

/**
 * 测试使用的 {@code SingleRegistryCenterExportProviderRegistryProtocolListener}，以 {@link org.apache.dubbo.registry.integration.RegistryProtocolListener} 作为协作契约。
 *
 * The {@link RegistryProtocolListener} for {@link SingleRegistryCenterExportProviderService}
 */
@Activate(order = 100, value = SINGLE_CONFIG_CENTER_EXPORT_PROVIDER)
public class SingleRegistryCenterExportProviderRegistryProtocolListener implements RegistryProtocolListener {

    /** 保存 {@link #isExported} 返回的值。 */
    private boolean exported = false;

    /**
     * 处理导出。相关处理委托给 {@code exporter.getInvoker}。
     *
     * {@inheritDoc}
     *
     * @param registryProtocol 注册中心协议
     * @param exporter 导出句柄
     */
    @Override
    public void onExport(RegistryProtocol registryProtocol, Exporter<?> exporter) {
        if (registryProtocol instanceof InterfaceCompatibleRegistryProtocol
                && exporter != null
                && exporter.getInvoker() != null
                && exporter.getInvoker().getInterface().equals(SingleRegistryCenterExportProviderService.class)) {
            this.exported = true;
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * {@inheritDoc}
     *
     * @param registryProtocol 注册中心协议
     * @param invoker 调用器
     * @param url 本次操作使用的 URL
     * @param registryURL 注册中心URL
     */
    @Override
    public void onRefer(RegistryProtocol registryProtocol, ClusterInvoker<?> invoker, URL url, URL registryURL) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * {@inheritDoc}
     */
    @Override
    public void onDestroy() {}

    /**
     * 读取导出标志。
     *
     * Returns if this exporter is exported.
     *
     * @return 条件是否成立
     */
    public boolean isExported() {
        return exported;
    }
}
