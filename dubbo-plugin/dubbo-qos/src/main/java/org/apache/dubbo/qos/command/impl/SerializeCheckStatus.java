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

import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.qos.api.BaseCommand;
import org.apache.dubbo.qos.api.Cmd;
import org.apache.dubbo.qos.api.CommandContext;
import org.apache.dubbo.qos.command.util.SerializeCheckUtils;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 在 Dubbo SPI 配置中以 {@code serializeCheckStatus} 登记到 {@link org.apache.dubbo.qos.api.BaseCommand}。
 * 所在模块负责QoS 管理命令。
 */
@Cmd(name = "serializeCheckStatus", summary = "get serialize check status")
public class SerializeCheckStatus implements BaseCommand {

    /** 在 {@link #execute} 中通过 {@code getStatus} 访问的 {@code SerializeCheckUtils}。 */
    private final SerializeCheckUtils serializeCheckUtils;

    /**
     * 使用框架作用域模型 创建 {@code SerializeCheckStatus}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public SerializeCheckStatus(FrameworkModel frameworkModel) {
        serializeCheckUtils = frameworkModel.getBeanFactory().getBean(SerializeCheckUtils.class);
    }

    /**
     * 通过 {@code result} 记录键值映射。
     *
     * @param commandContext 命令上下文
     * @param args 实参数组
     * @see org.apache.dubbo.qos.api.BaseCommand#execute
     */
    @Override
    public String execute(CommandContext commandContext, String[] args) {
        if (commandContext.isHttp()) {
            Map<String, Object> result = new HashMap<>();
            result.put("checkStatus", serializeCheckUtils.getStatus());
            result.put("checkSerializable", serializeCheckUtils.isCheckSerializable());
            result.put("allowedPrefix", serializeCheckUtils.getAllowedList());
            result.put("disAllowedPrefix", serializeCheckUtils.getDisAllowedList());

            return JsonUtils.toJson(result);
        } else {
            return "CheckStatus: " + serializeCheckUtils.getStatus() + "\n\n" + "CheckSerializable: "
                    + serializeCheckUtils.isCheckSerializable() + "\n\n" + "AllowedPrefix:"
                    + "\n"
                    + serializeCheckUtils.getAllowedList().stream().sorted().collect(Collectors.joining("\n"))
                    + "\n\n"
                    + "DisAllowedPrefix:"
                    + "\n"
                    + serializeCheckUtils.getDisAllowedList().stream().sorted().collect(Collectors.joining("\n"))
                    + "\n\n";
        }
    }
}
