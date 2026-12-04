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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository;
import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.qos.api.BaseCommand;
import org.apache.dubbo.qos.api.Cmd;
import org.apache.dubbo.qos.api.CommandContext;
import org.apache.dubbo.registry.client.metadata.ServiceInstanceMetadataUtils;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_PARAMETER_FORMAT_ERROR;

/**
 * 在 Dubbo SPI 配置中以 {@code publishMetadata} 登记到 {@link org.apache.dubbo.qos.api.BaseCommand}。
 * 所在模块负责QoS 管理命令。
 */
@Cmd(
        name = "publishMetadata",
        summary = "update service metadata and service instance",
        example = {"publishMetadata", "publishMetadata 5"})
public class PublishMetadata implements BaseCommand {
    /** 记录 PublishMetadata 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(PublishMetadata.class);

    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public PublishMetadata(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * 相关处理委托给 {@code ServiceInstanceMetadataUtils.refreshMetadataAndInstance}。
     *
     * @param commandContext 命令上下文
     * @param args 实参数组
     * @see org.apache.dubbo.qos.api.BaseCommand#execute
     */
    @Override
    public String execute(CommandContext commandContext, String[] args) {
        logger.info("received publishMetadata command.");

        StringBuilder stringBuilder = new StringBuilder();
        List<ApplicationModel> applicationModels = frameworkModel.getApplicationModels();

        for (ApplicationModel applicationModel : applicationModels) {
            if (ArrayUtils.isEmpty(args)) {
                ServiceInstanceMetadataUtils.refreshMetadataAndInstance(applicationModel);
                stringBuilder
                        .append("publish metadata succeeded. App:")
                        .append(applicationModel.getApplicationName())
                        .append("\n");
            } else {
                try {
                    int delay = Integer.parseInt(args[0]);
                    FrameworkExecutorRepository frameworkExecutorRepository = applicationModel
                            .getFrameworkModel()
                            .getBeanFactory()
                            .getBean(FrameworkExecutorRepository.class);
                    frameworkExecutorRepository
                            .nextScheduledExecutor()
                            .schedule(
                                    () -> ServiceInstanceMetadataUtils.refreshMetadataAndInstance(applicationModel),
                                    delay,
                                    TimeUnit.SECONDS);
                } catch (NumberFormatException e) {
                    logger.error(CONFIG_PARAMETER_FORMAT_ERROR, "", "", "Wrong delay param", e);
                    return "publishMetadata failed! Wrong delay param!";
                }
                stringBuilder
                        .append("publish task submitted, will publish in ")
                        .append(args[0])
                        .append(" seconds. App:")
                        .append(applicationModel.getApplicationName())
                        .append("\n");
            }
        }
        return stringBuilder.toString();
    }
}
