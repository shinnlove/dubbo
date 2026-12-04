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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.url.component.ServiceConfigURL;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.HashMap;
import java.util.Map;

import static org.apache.dubbo.common.constants.CommonConstants.CYCLE_REPORT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.METADATA;
import static org.apache.dubbo.common.constants.CommonConstants.PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REPORT_DEFINITION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REPORT_METADATA_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.RETRY_PERIOD_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.RETRY_TIMES_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SYNC_REPORT_KEY;
import static org.apache.dubbo.common.constants.RemotingConstants.BACKUP_KEY;
import static org.apache.dubbo.common.utils.PojoUtils.updatePropertyIfAbsent;
import static org.apache.dubbo.common.utils.StringUtils.isEmpty;

/**
 * Dubbo 配置中的 {@code MetadataReportConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractConfig} 的约定。
 *
 * Configuration for the metadata report.
 *
 * @export
 */
public class MetadataReportConfig extends AbstractConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 55233L;

    /**
     * 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。
     *
     * The protocol for the metadata center.
     */
    private String protocol;

    /**
     * 地址。由 {@link #setAddress} 更新，{@link #getAddress} 读取。
     *
     * The address of the metadata center.
     */
    private String address;

    /**
     * 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。
     *
     * The default port for the metadata center.
     */
    private Integer port;

    /**
     * 由 {@link #setUsername} 更新，{@link #getUsername} 读取。
     *
     * The username used to log in to the metadata center.
     */
    private String username;

    /**
     * 由 {@link #setPassword} 更新，{@link #getPassword} 读取。
     *
     * The password used to log in to the metadata center.
     */
    private String password;

    /**
     * 超时时间。由 {@link #setTimeout} 更新，{@link #getTimeout} 读取。
     *
     * The request timeout in milliseconds for the metadata center.
     */
    private Integer timeout;

    /**
     * 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。
     *
     * The group for the metadata center, which is similar to the registry group.
     */
    private String group;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * Customized parameters for the metadata center.
     */
    private Map<String, String> parameters;

    /**
     * 重试次数。由 {@link #setRetryTimes} 更新，{@link #getRetryTimes} 读取。
     *
     * The number of retry times when connecting to the metadata center.
     */
    private Integer retryTimes;

    /**
     * 由 {@link #setRetryPeriod} 更新，{@link #getRetryPeriod} 读取。
     *
     * The retry period in milliseconds when connecting to the metadata center.
     */
    private Integer retryPeriod;

    /**
     * 由 {@link #setCycleReport} 更新，{@link #getCycleReport} 读取。
     *
     * By default, the metadata store will store full metadata repeatedly every day.
     */
    private Boolean cycleReport;

    /**
     * 由 {@link #setSyncReport} 更新，{@link #getSyncReport} 读取。
     *
     * Synchronization report, with the default value as asynchronous.
     */
    private Boolean syncReport;

    /**
     * 集群。由 {@link #setCluster} 更新，{@link #getCluster} 读取。
     *
     * Whether to use a cluster configuration for the metadata center.
     */
    private Boolean cluster;

    /**
     * 注册中心。由 {@link #setRegistry} 更新，{@link #getRegistry} 读取。
     *
     * The registry ID for the metadata center.
     */
    private String registry;

    /**
     * 文件。由 {@link #setFile} 更新，{@link #getFile} 读取。
     *
     * The file path for saving the metadata center's dynamic list.
     */
    private String file;

    /**
     * 由 {@link #setCheck} 更新，{@link #isCheck} 读取。
     *
     * Decide the behavior when the initial connection attempt fails, where 'true' means interrupt the whole process once it fails.
     * The default value is true.
     */
    private Boolean check;

    /**
     * 由 {@link #setReportMetadata} 更新，{@link #getReportMetadata} 读取。
     *
     * Whether to report metadata.
     */
    private Boolean reportMetadata;

    /**
     * 由 {@link #setReportDefinition} 更新，{@link #getReportDefinition} 读取。
     *
     * Whether to report definition.
     */
    private Boolean reportDefinition;

    public MetadataReportConfig() {}

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public MetadataReportConfig(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 使用地址 创建 {@code MetadataReportConfig}。
     *
     * @param address 地址
     */
    public MetadataReportConfig(String address) {
        setAddress(address);
    }

    /**
     * 使用应用作用域模型、地址 创建 {@code MetadataReportConfig}。
     *
     * @param applicationModel 应用作用域模型
     * @param address 地址
     */
    public MetadataReportConfig(ApplicationModel applicationModel, String address) {
        super(applicationModel);
        setAddress(address);
    }

    /**
     * 转换为URL。{@code isEmpty(address)} 成立时抛出 {@code IllegalArgumentException}。
     *
     * @return 本次操作得到的 URL
     */
    public URL toUrl() throws IllegalArgumentException {
        String address = this.getAddress();
        if (isEmpty(address)) {
            throw new IllegalArgumentException("The address of metadata report is invalid.");
        }
        Map<String, String> map = new HashMap<>();
        URL url = URL.valueOf(address, getScopeModel());
        // Issue : https://github.com/apache/dubbo/issues/6491
        // Append the parameters from address
        map.putAll(url.getParameters());
        // Append or overrides the properties as parameters
        appendParameters(map, this);
        // Normalize the parameters
        map.putAll(convert(map, null));
        // put the protocol of URL as the "metadata"
        map.put(METADATA, isEmpty(url.getProtocol()) ? map.get(PROTOCOL_KEY) : url.getProtocol());
        return new ServiceConfigURL(
                        METADATA,
                        StringUtils.isBlank(url.getUsername()) ? this.getUsername() : url.getUsername(),
                        StringUtils.isBlank(url.getPassword()) ? this.getPassword() : url.getPassword(),
                        url.getHost(),
                        url.getPort(),
                        url.getPath(),
                        map)
                .setScopeModel(getScopeModel());
    }

    /**
     * 读取协议。
     *
     * @return 协议
     */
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
        if (address != null) {
            try {
                URL url = URL.valueOf(address);

                // Refactor since 2.7.8
                updatePropertyIfAbsent(this::getUsername, this::setUsername, url.getUsername());
                updatePropertyIfAbsent(this::getPassword, this::setPassword, url.getPassword());
                updatePropertyIfAbsent(this::getProtocol, this::setProtocol, url.getProtocol());
                updatePropertyIfAbsent(this::getPort, this::setPort, url.getPort());

                Map<String, String> params = url.getParameters();
                if (CollectionUtils.isNotEmptyMap(params)) {
                    params.remove(BACKUP_KEY);
                }
                updateParameters(params);
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * 读取端口。
     *
     * @return 端口
     */
    public Integer getPort() {
        return port;
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public void setPort(Integer port) {
        this.port = port;
    }

    /**
     * 返回字段 {@code username}。
     */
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
     * 读取超时时间。
     *
     * @return 超时时间
     */
    public Integer getTimeout() {
        return timeout;
    }

    /**
     * 设置超时时间。
     *
     * @param timeout 超时时间
     */
    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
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
     * 读取重试次数。
     *
     * @return 重试次数
     */
    @Parameter(key = RETRY_TIMES_KEY)
    public Integer getRetryTimes() {
        return retryTimes;
    }

    /**
     * 设置重试次数。
     *
     * @param retryTimes 重试次数
     */
    public void setRetryTimes(Integer retryTimes) {
        this.retryTimes = retryTimes;
    }

    /**
     * 返回字段 {@code retryPeriod}。
     */
    @Parameter(key = RETRY_PERIOD_KEY)
    public Integer getRetryPeriod() {
        return retryPeriod;
    }

    /**
     * 将 {@code retryPeriod} 保存到字段 {@code retryPeriod}。
     */
    public void setRetryPeriod(Integer retryPeriod) {
        this.retryPeriod = retryPeriod;
    }

    /**
     * 返回字段 {@code cycleReport}。
     *
     * @return 布尔结果
     */
    @Parameter(key = CYCLE_REPORT_KEY)
    public Boolean getCycleReport() {
        return cycleReport;
    }

    /**
     * 将 {@code cycleReport} 保存到字段 {@code cycleReport}。
     */
    public void setCycleReport(Boolean cycleReport) {
        this.cycleReport = cycleReport;
    }

    /**
     * 返回字段 {@code syncReport}。
     *
     * @return 布尔结果
     */
    @Parameter(key = SYNC_REPORT_KEY)
    public Boolean getSyncReport() {
        return syncReport;
    }

    /**
     * 将 {@code syncReport} 保存到字段 {@code syncReport}。
     */
    public void setSyncReport(Boolean syncReport) {
        this.syncReport = syncReport;
    }

    /**
     * 判断有效条件是否成立。判定条件为 {@code StringUtils.isNotEmpty(address)}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#isValid
     */
    @Override
    @Parameter(excluded = true, attribute = false)
    public boolean isValid() {
        return StringUtils.isNotEmpty(address);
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
     * 读取集群。
     *
     * @return 集群
     */
    public Boolean getCluster() {
        return cluster;
    }

    /**
     * 设置集群。
     *
     * @param cluster 集群
     */
    public void setCluster(Boolean cluster) {
        this.cluster = cluster;
    }

    /**
     * 读取注册中心。
     *
     * @return 注册中心
     */
    public String getRegistry() {
        return registry;
    }

    /**
     * 设置注册中心。
     *
     * @param registry 注册中心
     */
    public void setRegistry(String registry) {
        this.registry = registry;
    }

    /**
     * 读取文件。
     *
     * @return 文件
     */
    public String getFile() {
        return file;
    }

    /**
     * 设置文件。
     *
     * @param file 文件
     */
    public void setFile(String file) {
        this.file = file;
    }

    /**
     * 更新参数集合。{@code CollectionUtils.isEmptyMap(parameters)} 成立时直接结束处理。
     *
     * @param parameters 参数集合
     */
    public void updateParameters(Map<String, String> parameters) {
        if (CollectionUtils.isEmptyMap(parameters)) {
            return;
        }
        if (this.parameters == null) {
            this.parameters = parameters;
        } else {
            this.parameters.putAll(parameters);
        }
    }

    /**
     * 返回字段 {@code check}。
     *
     * @return 布尔结果
     */
    public Boolean isCheck() {
        return check;
    }

    /**
     * 将 {@code check} 保存到字段 {@code check}。
     */
    public void setCheck(Boolean check) {
        this.check = check;
    }

    /**
     * 返回字段 {@code reportMetadata}。
     *
     * @return 布尔结果
     */
    @Parameter(key = REPORT_METADATA_KEY)
    public Boolean getReportMetadata() {
        return reportMetadata;
    }

    /**
     * 将 {@code reportMetadata} 保存到字段 {@code reportMetadata}。
     */
    public void setReportMetadata(Boolean reportMetadata) {
        this.reportMetadata = reportMetadata;
    }

    /**
     * 返回字段 {@code reportDefinition}。
     *
     * @return 布尔结果
     */
    @Parameter(key = REPORT_DEFINITION_KEY)
    public Boolean getReportDefinition() {
        return reportDefinition;
    }

    /**
     * 将 {@code reportDefinition} 保存到字段 {@code reportDefinition}。
     */
    public void setReportDefinition(Boolean reportDefinition) {
        this.reportDefinition = reportDefinition;
    }
}
