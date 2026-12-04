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

import org.apache.dubbo.common.logger.Level;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.qos.api.BaseCommand;
import org.apache.dubbo.qos.api.Cmd;
import org.apache.dubbo.qos.api.CommandContext;
import org.apache.dubbo.rpc.model.FrameworkModel;

/**
 * 在 Dubbo SPI 配置中以 {@code switchLogger} 登记到 {@link org.apache.dubbo.qos.api.BaseCommand}。
 * 所在模块负责QoS 管理命令。
 */
@Cmd(
        name = "switchLogger",
        summary = "Switch logger",
        example = {"switchLogger slf4j"})
public class SwitchLogger implements BaseCommand {
    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public SwitchLogger(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * {@code args.length != 1} 成立时返回 {@code "Unexpected argument length."}。
     * 相关处理委托给 {@code LoggerFactory.setLoggerAdapter}。
     *
     * @param commandContext 命令上下文
     * @param args 实参数组
     * @see org.apache.dubbo.qos.api.BaseCommand#execute
     */
    @Override
    public String execute(CommandContext commandContext, String[] args) {
        if (args.length != 1) {
            return "Unexpected argument length.";
        }
        Level level = LoggerFactory.getLevel();
        LoggerFactory.setLoggerAdapter(frameworkModel, args[0]);
        LoggerFactory.setLevel(level);
        return "OK";
    }
}
