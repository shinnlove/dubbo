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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.MetadataReportConfig;

import java.util.Map;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractBuilder} 的约定。
 *
 * This is a builder for build {@link MetadataReportConfig}.
 *
 * @since 2.7
 */
public class MetadataReportBuilder extends AbstractBuilder<MetadataReportConfig, MetadataReportBuilder> {

    /**
     * 地址。由 {@link #address} 更新的状态。
     *
     * Register center address
     */
    private String address;

    /**
     * 由 {@link #username} 更新的状态。
     *
     * Username to login register center
     */
    private String username;

    /**
     * 由 {@link #password} 更新的状态。
     *
     * Password to login register center
     */
    private String password;

    /**
     * 超时时间。由 {@link #timeout} 更新的状态。
     *
     * Request timeout in milliseconds for register center
     */
    private Integer timeout;

    /**
     * 分组。由 {@link #group} 更新的状态。
     *
     * The group the metadata in . It is the same as registry
     */
    private String group;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * Customized parameters
     */
    private Map<String, String> parameters;

    /** 重试次数。由 {@link #retryTimes} 更新的状态。 */
    private Integer retryTimes;

    /** 由 {@link #retryPeriod} 更新的状态。 */
    private Integer retryPeriod;

    /**
     * 由 {@link #cycleReport} 更新的状态。
     *
     * By default the metadata store will store full metadata repeatedly every day .
     */
    private Boolean cycleReport;

    /**
     * 由 {@link #syncReport} 更新的状态。
     *
     * Sync report, default async
     */
    private Boolean syncReport;

    /**
     * 由 {@link #check} 更新的状态。
     *
     * Decide the behaviour when initial connection try fails,
     * 'true' means interrupt the whole process once fail.
     * The default value is true
     */
    private Boolean check;

    /**
     * 新建并返回 {@code MetadataReportBuilder}。
     */
    public static MetadataReportBuilder newBuilder() {
        return new MetadataReportBuilder();
    }

    /**
     * 设置地址。
     *
     * @param address 地址
     */
    public MetadataReportBuilder address(String address) {
        this.address = address;
        return getThis();
    }

    /**
     * 将 {@code username} 保存到字段 {@code username}。
     */
    public MetadataReportBuilder username(String username) {
        this.username = username;
        return getThis();
    }

    /**
     * 将 {@code password} 保存到字段 {@code password}。
     */
    public MetadataReportBuilder password(String password) {
        this.password = password;
        return getThis();
    }

    /**
     * 设置超时时间。
     *
     * @param timeout 超时时间
     */
    public MetadataReportBuilder timeout(Integer timeout) {
        this.timeout = timeout;
        return getThis();
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public MetadataReportBuilder group(String group) {
        this.group = group;
        return getThis();
    }

    /**
     * 将 {@code appendParameters(this.parameters, appendParameters)} 保存到字段 {@code parameters}。
     */
    public MetadataReportBuilder appendParameters(Map<String, String> appendParameters) {
        this.parameters = appendParameters(this.parameters, appendParameters);
        return getThis();
    }

    /**
     * 将 {@code appendParameter(this.parameters, key, value)} 保存到字段 {@code parameters}。
     *
     * @param key 键
     * @param value 值
     */
    public MetadataReportBuilder appendParameter(String key, String value) {
        this.parameters = appendParameter(this.parameters, key, value);
        return getThis();
    }

    /**
     * 设置重试次数。
     *
     * @param retryTimes 重试次数
     */
    public MetadataReportBuilder retryTimes(Integer retryTimes) {
        this.retryTimes = retryTimes;
        return getThis();
    }

    /**
     * 将 {@code retryPeriod} 保存到字段 {@code retryPeriod}。
     */
    public MetadataReportBuilder retryPeriod(Integer retryPeriod) {
        this.retryPeriod = retryPeriod;
        return getThis();
    }

    /**
     * 将 {@code cycleReport} 保存到字段 {@code cycleReport}。
     */
    public MetadataReportBuilder cycleReport(Boolean cycleReport) {
        this.cycleReport = cycleReport;
        return getThis();
    }

    /**
     * 将 {@code syncReport} 保存到字段 {@code syncReport}。
     */
    public MetadataReportBuilder syncReport(Boolean syncReport) {
        this.syncReport = syncReport;
        return getThis();
    }

    /**
     * 将 {@code check} 保存到字段 {@code check}。
     */
    public MetadataReportBuilder check(Boolean check) {
        this.check = check;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code metadataReport.setAddress}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public MetadataReportConfig build() {
        MetadataReportConfig metadataReport = new MetadataReportConfig();
        super.build(metadataReport);

        metadataReport.setAddress(address);
        metadataReport.setUsername(username);
        metadataReport.setPassword(password);
        metadataReport.setTimeout(timeout);
        metadataReport.setGroup(group);
        metadataReport.setParameters(parameters);
        metadataReport.setRetryTimes(retryTimes);
        metadataReport.setRetryPeriod(retryPeriod);
        metadataReport.setCycleReport(cycleReport);
        metadataReport.setSyncReport(syncReport);
        metadataReport.setCheck(check);

        return metadataReport;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected MetadataReportBuilder getThis() {
        return this;
    }
}
