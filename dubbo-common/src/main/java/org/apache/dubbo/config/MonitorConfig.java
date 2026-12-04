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
package org.apache.dubbo.config;

import org.apache.dubbo.common.constants.RegistryConstants;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Map;

/**
 * Dubbo 配置中的 {@code MonitorConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractConfig} 的约定。
 *
 * Configuration for the monitor.
 *
 * @export
 */
public class MonitorConfig extends AbstractConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -1184681514659198203L;

    /**
     * 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。
     *
     * The protocol of the monitor. If the value is "registry" it will search the monitor address from the registry center.
     * Otherwise, it will directly connect to the monitor center.
     */
    private String protocol;

    /**
     * 地址。由 {@link #setAddress} 更新，{@link #getAddress} 读取。
     *
     * The monitor address
     */
    private String address;

    /**
     * 由 {@link #setUsername} 更新，{@link #getUsername} 读取。
     *
     * The monitor username
     */
    private String username;

    /**
     * 由 {@link #setPassword} 更新，{@link #getPassword} 读取。
     *
     * The monitor password
     */
    private String password;

    /**
     * 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。
     *
     * The monitor group
     */
    private String group;

    /**
     * 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。
     *
     * The monitor version
     */
    private String version;

    /**
     * 间隔。由 {@link #setInterval} 更新，{@link #getInterval} 读取。
     *
     * The monitor reporting interval
     */
    private String interval;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * Customized parameters
     */
    private Map<String, String> parameters;

    public MonitorConfig() {}

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public MonitorConfig(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 构造时保存地址。
     *
     * @param address 地址
     */
    public MonitorConfig(String address) {
        this.address = address;
    }

    /**
     * 构造时保存地址。
     *
     * @param applicationModel 应用作用域模型
     * @param address 地址
     */
    public MonitorConfig(ApplicationModel applicationModel, String address) {
        super(applicationModel);
        this.address = address;
    }

    /**
     * 读取地址。
     *
     * @return 地址
     */
    @Parameter(excluded = true)
    public String getAddress() {
        return address;
    }

    /**
     * 设置地址。
     *
     * @param address 地址
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * 读取协议。
     *
     * @return 协议
     */
    @Parameter(excluded = true)
    public String getProtocol() {
        return protocol;
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    /**
     * 返回字段 {@code username}。
     */
    @Parameter(excluded = true)
    public String getUsername() {
        return username;
    }

    /**
     * 将 {@code username} 保存到字段 {@code username}。
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 返回字段 {@code password}。
     */
    @Parameter(excluded = true)
    public String getPassword() {
        return password;
    }

    /**
     * 将 {@code password} 保存到字段 {@code password}。
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 读取分组。
     *
     * @return 分组
     */
    public String getGroup() {
        return group;
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public void setGroup(String group) {
        this.group = group;
    }

    /**
     * 读取版本。
     *
     * @return 版本
     */
    public String getVersion() {
        return version;
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /**
     * 设置参数集合。
     *
     * @param parameters 参数集合
     */
    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
    }

    /**
     * 读取间隔。
     *
     * @return 间隔
     */
    public String getInterval() {
        return interval;
    }

    /**
     * 设置间隔。
     *
     * @param interval 间隔
     */
    public void setInterval(String interval) {
        this.interval = interval;
    }

    /**
     * 判断有效条件是否成立。
     *
     * @see org.apache.dubbo.config.AbstractConfig#isValid
     */
    @Override
    @Parameter(excluded = true, attribute = false)
    public boolean isValid() {
        return StringUtils.isNotEmpty(address) || RegistryConstants.REGISTRY_PROTOCOL.equals(protocol);
    }
}
