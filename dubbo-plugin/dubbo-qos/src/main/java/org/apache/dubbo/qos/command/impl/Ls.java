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

import org.apache.dubbo.qos.api.BaseCommand;
import org.apache.dubbo.qos.api.Cmd;
import org.apache.dubbo.qos.api.CommandContext;
import org.apache.dubbo.qos.command.util.ServiceCheckUtils;
import org.apache.dubbo.qos.textui.TTable;
import org.apache.dubbo.rpc.model.ConsumerModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ProviderModel;

import java.util.Collection;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * 在 Dubbo SPI 配置中以 {@code ls} 登记到 {@link org.apache.dubbo.qos.api.BaseCommand}。
 * 所在模块负责QoS 管理命令。
 */
@Cmd(
        name = "ls",
        summary = "ls service",
        example = {"ls"})
public class Ls implements BaseCommand {
    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public Ls(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * 其中列出提供者的步骤交给 {@link #listProvider}。
     *
     * @param commandContext 命令上下文
     * @param args 实参数组
     * @see org.apache.dubbo.qos.api.BaseCommand#execute
     */
    @Override
    public String execute(CommandContext commandContext, String[] args) {
        StringBuilder result = new StringBuilder();
        result.append(listProvider());
        result.append(listConsumer());

        return result.toString();
    }

    /**
     * 列出提供者。相关处理委托给 {@code tTable.addRow}。
     */
    public String listProvider() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("As Provider side:" + System.lineSeparator());
        Collection<ProviderModel> providerModelList =
                frameworkModel.getServiceRepository().allProviderModels();

        // Fix: Originally, providers were stored in ConcurrentHashMap, Disordered display of servicekey list
        providerModelList = providerModelList.stream()
                .sorted(Comparator.comparing(ProviderModel::getServiceKey))
                .collect(Collectors.toList());

        TTable tTable = new TTable(new TTable.ColumnDefine[] {
            new TTable.ColumnDefine(TTable.Align.MIDDLE), new TTable.ColumnDefine(TTable.Align.MIDDLE)
        });

        // Header
        tTable.addRow("Provider Service Name", "PUB");

        // Content
        for (ProviderModel providerModel : providerModelList) {
            if (providerModel.getModuleModel().isInternal()) {
                tTable.addRow(
                        "DubboInternal - " + providerModel.getServiceKey(),
                        ServiceCheckUtils.getRegisterStatus(providerModel));
            } else {
                tTable.addRow(providerModel.getServiceKey(), ServiceCheckUtils.getRegisterStatus(providerModel));
            }
        }
        stringBuilder.append(tTable.rendering());

        return stringBuilder.toString();
    }

    /**
     * 列出消费者。相关处理委托给 {@code tTable.addRow}。
     */
    public String listConsumer() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("As Consumer side:" + System.lineSeparator());
        Collection<ConsumerModel> consumerModelList =
                frameworkModel.getServiceRepository().allConsumerModels();

        // Fix: Originally, consumers were stored in ConcurrentHashMap, Disordered display of servicekey list
        consumerModelList = consumerModelList.stream()
                .sorted(Comparator.comparing(ConsumerModel::getServiceKey))
                .collect(Collectors.toList());

        TTable tTable = new TTable(new TTable.ColumnDefine[] {
            new TTable.ColumnDefine(TTable.Align.MIDDLE), new TTable.ColumnDefine(TTable.Align.MIDDLE)
        });

        // Header
        tTable.addRow("Consumer Service Name", "NUM");

        // Content
        // TODO to calculate consumerAddressNum
        for (ConsumerModel consumerModel : consumerModelList) {
            tTable.addRow(consumerModel.getServiceKey(), ServiceCheckUtils.getConsumerAddressNum(consumerModel));
        }

        stringBuilder.append(tTable.rendering());

        return stringBuilder.toString();
    }
}
