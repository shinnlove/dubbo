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
package com.alibaba.dubbo.qos.command;

/**
 * QoS 管理命令中的 {@code CommandContext}。
 * 承接 {@link org.apache.dubbo.qos.api.CommandContext} 的约定。
 */
@Deprecated
public class CommandContext extends org.apache.dubbo.qos.api.CommandContext {

    /**
     * 使用上下文 创建 {@code CommandContext}。
     *
     * @param context 上下文
     */
    public CommandContext(org.apache.dubbo.qos.api.CommandContext context) {
        super(context.getCommandName(), context.getArgs(), context.isHttp());
        setRemote(context.getRemote());
        setOriginRequest(context.getOriginRequest());
    }

    /**
     * 将 {@code commandName} 传给父类构造器。
     *
     * @param commandName 命令名称
     */
    public CommandContext(String commandName) {
        super(commandName);
    }

    /**
     * 将 {@code commandName, args, isHttp} 传给父类构造器。
     *
     * @param commandName 命令名称
     * @param args 实参数组
     */
    public CommandContext(String commandName, String[] args, boolean isHttp) {
        super(commandName, args, isHttp);
    }
}
