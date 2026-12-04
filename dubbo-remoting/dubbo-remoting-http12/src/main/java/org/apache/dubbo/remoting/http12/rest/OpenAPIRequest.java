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
package org.apache.dubbo.remoting.http12.rest;

import org.apache.dubbo.common.utils.ToStringUtils;

import java.io.Serializable;

/**
 * HTTP 消息与传输中的 {@code OpenAPIRequest}。承接 {@code Serializable} 的约定。
 *
 * OpenAPI request model.
 */
public class OpenAPIRequest implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /**
     * 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。
     *
     * The openAPI group.
     */
    private String group;

    /**
     * 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。
     *
     * The openAPI version, using a major.minor.patch versioning scheme
     * e.g. 1.0.1
     */
    private String version;

    /**
     * 标签。由 {@link #setTag} 更新，{@link #getTag} 读取。
     *
     * The openAPI tags. Each tag is an or condition.
     */
    private String[] tag;

    /**
     * 服务。由 {@link #setService} 更新，{@link #getService} 读取。
     *
     * The openAPI services. Each service is an or condition.
     */
    private String[] service;

    /**
     * OpenAPI。由 {@link #setOpenapi} 更新，{@link #getOpenapi} 读取。
     *
     * The openAPI specification version, using a major.minor.patch versioning scheme
     * e.g. 3.0.1, 3.1.0
     * <p>The default value is '3.0.1'.
     */
    @Schema(enumeration = {"3.0.1", "3.1.0"})
    private String openapi;

    /**
     * 由 {@link #setFormat} 更新，{@link #getFormat} 读取。
     *
     * The format of the response.
     * <p>The default value is 'json'.
     */
    @Schema(enumeration = {"json", "yaml", "proto"})
    private String format;

    /**
     * 由 {@link #setPretty} 更新，{@link #getPretty} 读取。
     *
     * Whether to pretty print for json.
     * <p>The default value is {@code false}.
     */
    private Boolean pretty;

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
     * 读取标签。
     *
     * @return 标签
     */
    public String[] getTag() {
        return tag;
    }

    /**
     * 设置标签。
     *
     * @param tag 标签
     */
    public void setTag(String[] tag) {
        this.tag = tag;
    }

    /**
     * 读取服务。
     *
     * @return 服务
     */
    public String[] getService() {
        return service;
    }

    /**
     * 设置服务。
     *
     * @param service 服务
     */
    public void setService(String[] service) {
        this.service = service;
    }

    /**
     * 读取OpenAPI。
     *
     * @return OpenAPI
     */
    public String getOpenapi() {
        return openapi;
    }

    /**
     * 设置OpenAPI。
     *
     * @param openapi OpenAPI
     */
    public void setOpenapi(String openapi) {
        this.openapi = openapi;
    }

    /**
     * 返回字段 {@code format}。
     */
    public String getFormat() {
        return format;
    }

    /**
     * 将 {@code format} 保存到字段 {@code format}。
     */
    public void setFormat(String format) {
        this.format = format;
    }

    /**
     * 返回字段 {@code pretty}。
     *
     * @return 布尔结果
     */
    public Boolean getPretty() {
        return pretty;
    }

    /**
     * 将 {@code pretty} 保存到字段 {@code pretty}。
     */
    public void setPretty(Boolean pretty) {
        this.pretty = pretty;
    }

    /**
     * 转换为字符串。结果取自 {@code ToStringUtils.printToString(this)}。
     */
    @Override
    public String toString() {
        return ToStringUtils.printToString(this);
    }
}
