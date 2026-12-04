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

import org.apache.dubbo.common.diagnostics.DiagnosticRecorder;
import org.apache.dubbo.qos.api.BaseCommand;
import org.apache.dubbo.qos.api.Cmd;
import org.apache.dubbo.qos.api.CommandContext;
import org.apache.dubbo.qos.api.PermissionLevel;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;

/**
 * 在 Dubbo SPI 配置中以 {@code enableDiagnostics} 登记到 {@link org.apache.dubbo.qos.api.BaseCommand}。
 * 所在模块负责QoS 管理命令。
 */
@Cmd(
        name = "enableDiagnostics",
        summary = "Enable detailed capture for a service and optional method for a bounded duration.",
        example = {
            "enableDiagnostics com.example.DemoService 60 sayHello",
            "enableDiagnostics --app 1.1 com.example.DemoService 60 sayHello"
        },
        requiredPermissionLevel = PermissionLevel.PRIVATE)
public class EnableDiagnostics implements BaseCommand {
    /** 框架。 */
    private final FrameworkModel framework;

    /**
     * 构造时保存框架。
     *
     * @param framework 框架
     */
    public EnableDiagnostics(FrameworkModel framework) {
        this.framework = framework;
    }

    /**
     * 相关处理委托给 {@code selection.select}。
     *
     * @param context 上下文
     * @param args 实参数组
     * @see org.apache.dubbo.qos.api.BaseCommand#execute
     */
    @Override
    public String execute(CommandContext context, String[] args) {
        try {
            DiagnosticCommandArguments selection = DiagnosticCommandArguments.parse(args);
            args = selection.values();
            if (args.length < 2 || args.length > 3) {
                throw new IllegalArgumentException(
                        "Usage: enableDiagnostics [--app applicationId] service seconds [method]");
            }
            int seconds = Integer.parseInt(args[1]);
            ApplicationModel application = selection.select(framework);
            if (application == null) {
                context.setHttpCode(404);
                return selection.notFoundMessage();
            }
            DiagnosticRecorder recorder = DiagnosticRecorder.get(application);
            if (!recorder.isEnabled()) {
                context.setHttpCode(409);
                return "Diagnostics are disabled for this application";
            }
            recorder.enableDetailed(args[0], args.length == 3 ? args[2] : null, seconds);
            return "OK. Detailed capture expires automatically after " + seconds + " seconds.";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            context.setHttpCode(400);
            return exception.getMessage();
        }
    }
}
