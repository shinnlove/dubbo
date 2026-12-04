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
package org.apache.dubbo.qos.command.impl;

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.qos.api.BaseCommand;
import org.apache.dubbo.qos.api.CommandContext;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.RegistryFactory;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.FrameworkServiceRepository;
import org.apache.dubbo.rpc.model.ProviderModel;
import org.apache.dubbo.rpc.model.ServiceMetadata;

import java.util.Collection;
import java.util.List;

/**
 * QoS 管理命令中的 {@code BaseOnline}。
 * 承接 {@link org.apache.dubbo.qos.api.BaseCommand} 的约定。
 * 主要处理入口为 {@code execute}。
 */
public class BaseOnline implements BaseCommand {
    /** 记录 BaseOnline 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(BaseOnline.class);

    /** 服务仓库。 */
    public FrameworkServiceRepository serviceRepository;

    /**
     * 使用框架作用域模型 创建 {@code BaseOnline}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public BaseOnline(FrameworkModel frameworkModel) {
        this.serviceRepository = frameworkModel.getServiceRepository();
    }

    /**
     * {@code hasService} 成立时返回 {@code "OK"}。内部调用 {@link #doExecute}。
     *
     * @param commandContext 命令上下文
     * @param args 实参数组
     * @see org.apache.dubbo.qos.api.BaseCommand#execute
     */
    @Override
    public String execute(CommandContext commandContext, String[] args) {
        logger.info("receive online command");
        String servicePattern = ".*";
        if (ArrayUtils.isNotEmpty(args)) {
            servicePattern = "" + args[0];
        }

        boolean hasService = doExecute(servicePattern);
        if (hasService) {
            return "OK";
        } else {
            return "service not found";
        }
    }

    /**
     * 内部调用 {@link #doExport}。
     *
     * @param servicePattern 服务模式
     * @return 条件是否成立
     */
    public boolean online(String servicePattern) {
        boolean hasService = false;

        Collection<ProviderModel> providerModelList = serviceRepository.allProviderModels();
        for (ProviderModel providerModel : providerModelList) {
            ServiceMetadata metadata = providerModel.getServiceMetadata();
            if (metadata.getServiceKey().matches(servicePattern)
                    || metadata.getDisplayServiceKey().matches(servicePattern)) {
                hasService = true;
                List<ProviderModel.RegisterStatedURL> statedUrls = providerModel.getStatedUrl();
                for (ProviderModel.RegisterStatedURL statedURL : statedUrls) {
                    if (!statedURL.isRegistered()) {
                        doExport(statedURL);
                    }
                }
            }
        }

        return hasService;
    }

    /**
     * 检查当前状态。判定条件为 {@code this.online(servicePattern)}。
     *
     * @param servicePattern 服务模式
     * @return 条件是否成立
     */
    protected boolean doExecute(String servicePattern) {
        return this.online(servicePattern);
    }

    /**
     * 通过 {@code registry} 登记目标。
     */
    protected void doExport(ProviderModel.RegisterStatedURL statedURL) {
        RegistryFactory registryFactory = statedURL
                .getRegistryUrl()
                .getOrDefaultApplicationModel()
                .getExtensionLoader(RegistryFactory.class)
                .getAdaptiveExtension();
        Registry registry = registryFactory.getRegistry(statedURL.getRegistryUrl());
        registry.register(statedURL.getProviderUrl());
        statedURL.setRegistered(true);
    }
}
