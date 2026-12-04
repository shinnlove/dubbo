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
package org.apache.dubbo.qos.api;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import io.netty.channel.Channel;

/**
 * 保存QoS 管理命令所需的命令名称、实参数组、远端。
 */
public class CommandContext {

    /** 命令名称。由 {@link #setCommandName} 更新，{@link #getCommandName} 读取。 */
    private String commandName;

    /** 实参数组。由 {@link #setArgs} 更新，{@link #getArgs} 读取。 */
    private String[] args;

    /** 远端。由 {@link #setRemote} 更新，{@link #getRemote} 读取。 */
    private Channel remote;

    /** 由 {@link #setHttp} 更新，{@link #isHttp} 读取。 */
    private boolean isHttp;

    /** 由 {@link #setOriginRequest} 更新，{@link #getOriginRequest} 读取。 */
    private Object originRequest;

    /** HTTP代码。由 {@link #setHttpCode} 更新，{@link #getHttpCode} 读取。 */
    private int httpCode = 200;

    /** 由 {@link #setQosConfiguration} 更新，{@link #getQosConfiguration} 读取。 */
    private QosConfiguration qosConfiguration;

    /**
     * 构造时保存命令名称。
     *
     * @param commandName 命令名称
     */
    public CommandContext(String commandName) {
        this.commandName = commandName;
    }

    /**
     * 构造时保存命令名称、实参数组、{@code isHttp}。
     *
     * @param commandName 命令名称
     * @param args 实参数组
     */
    public CommandContext(String commandName, String[] args, boolean isHttp) {
        this.commandName = commandName;
        this.args = args;
        this.isHttp = isHttp;
    }

    /**
     * 读取命令名称。
     *
     * @return 命令名称
     */
    public String getCommandName() {
        return commandName;
    }

    /**
     * 设置命令名称。
     *
     * @param commandName 命令名称
     */
    public void setCommandName(String commandName) {
        this.commandName = commandName;
    }

    /**
     * 读取实参数组。
     *
     * @return 实参数组
     */
    public String[] getArgs() {
        return args;
    }

    /**
     * 设置实参数组。
     *
     * @param args 实参数组
     */
    public void setArgs(String[] args) {
        this.args = args;
    }

    /**
     * 读取远端。
     *
     * @return 远端
     */
    public Channel getRemote() {
        return remote;
    }

    /**
     * 设置远端。
     *
     * @param remote 远端
     */
    public void setRemote(Channel remote) {
        this.remote = remote;
    }

    /**
     * 返回字段 {@code isHttp}。
     *
     * @return 条件是否成立
     */
    public boolean isHttp() {
        return isHttp;
    }

    /**
     * 将 {@code http} 保存到字段 {@code isHttp}。
     *
     * @param http HTTP
     */
    public void setHttp(boolean http) {
        isHttp = http;
    }

    /**
     * 返回字段 {@code originRequest}。
     */
    public Object getOriginRequest() {
        return originRequest;
    }

    /**
     * 将 {@code originRequest} 保存到字段 {@code originRequest}。
     */
    public void setOriginRequest(Object originRequest) {
        this.originRequest = originRequest;
    }

    /**
     * 读取HTTP代码。
     *
     * @return HTTP代码
     */
    public int getHttpCode() {
        return httpCode;
    }

    /**
     * 设置HTTP代码。
     *
     * @param httpCode HTTP代码
     */
    public void setHttpCode(int httpCode) {
        this.httpCode = httpCode;
    }

    /**
     * 将 {@code qosConfiguration} 保存到字段 {@code qosConfiguration}。
     */
    public void setQosConfiguration(QosConfiguration qosConfiguration) {
        this.qosConfiguration = qosConfiguration;
    }

    /**
     * 返回字段 {@code qosConfiguration}。
     */
    public QosConfiguration getQosConfiguration() {
        return qosConfiguration;
    }

    /**
     * 检查当前状态。判定条件为 {@code this.qosConfiguration.isAllowAnonymousAccess()}。
     *
     * @return 条件是否成立
     */
    public boolean isAllowAnonymousAccess() {
        return this.qosConfiguration.isAllowAnonymousAccess();
    }

    /**
     * 转换为字符串。相关处理委托给 {@code Optional.ofNullable}。
     */
    @Override
    public String toString() {
        return "CommandContext{" + "commandName='"
                + commandName + '\'' + ", args="
                + Arrays.toString(args) + ", remote="
                + Optional.ofNullable(remote)
                        .map(Channel::remoteAddress)
                        .map(Objects::toString)
                        .orElse("unknown") + ", local="
                + Optional.ofNullable(remote)
                        .map(Channel::localAddress)
                        .map(Objects::toString)
                        .orElse("unknown") + ", isHttp="
                + isHttp + ", httpCode="
                + httpCode + ", qosConfiguration="
                + qosConfiguration + '}';
    }
}
