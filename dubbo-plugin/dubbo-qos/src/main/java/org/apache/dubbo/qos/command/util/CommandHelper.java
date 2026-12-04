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
package org.apache.dubbo.qos.command.util;

import org.apache.dubbo.qos.api.BaseCommand;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 保存QoS 管理命令所需的框架作用域模型。
 */
public class CommandHelper {

    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public CommandHelper(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * 检查当前对象是否包含命令。相关处理委托给 {@code frameworkModel.getExtensionLoader}。
     *
     * @param commandName 命令名称
     * @return 条件是否成立
     */
    public boolean hasCommand(String commandName) {

        BaseCommand command;
        try {
            command = frameworkModel.getExtensionLoader(BaseCommand.class).getExtension(commandName);
        } catch (Throwable throwable) {
            return false;
        }

        return command != null;
    }

    /**
     * 通过 {@code classes} 追加条目。
     */
    public List<Class<?>> getAllCommandClass() {
        final Set<String> commandList =
                frameworkModel.getExtensionLoader(BaseCommand.class).getSupportedExtensions();
        final List<Class<?>> classes = new ArrayList<>();

        for (String commandName : commandList) {
            BaseCommand command =
                    frameworkModel.getExtensionLoader(BaseCommand.class).getExtension(commandName);
            classes.add(command.getClass());
        }

        return classes;
    }

    /**
     * 读取命令类。其中检查当前对象是否包含命令的步骤交给 {@link #hasCommand}。
     *
     * @param commandName 命令名称
     * @return 命令类
     */
    public Class<?> getCommandClass(String commandName) {
        if (hasCommand(commandName)) {
            return frameworkModel
                    .getExtensionLoader(BaseCommand.class)
                    .getExtension(commandName)
                    .getClass();
        } else {
            return null;
        }
    }
}
