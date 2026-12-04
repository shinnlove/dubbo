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
package org.apache.dubbo.rpc.protocol.tri.rest.openapi.model;

import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context;

import java.util.Map;

/**
 * REST 接口的 OpenAPI 描述中的 {@code Info}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Info extends Node<Info> {

    /** 由 {@link #setTitle} 更新，{@link #getTitle} 读取。 */
    private String title;

    /** 由 {@link #setSummary} 更新，{@link #getSummary} 读取。 */
    private String summary;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** 由 {@link #setTermsOfService} 更新，{@link #getTermsOfService} 读取。 */
    private String termsOfService;

    /** 由 {@link #setContact} 更新，{@link #getContact} 读取。 */
    private Contact contact;

    /** 由 {@link #setLicense} 更新，{@link #getLicense} 读取。 */
    private License license;

    /** 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。 */
    private String version;

    /**
     * 返回字段 {@code title}。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 将 {@code title} 保存到字段 {@code title}。返回当前对象以便连续配置。
     */
    public Info setTitle(String title) {
        this.title = title;
        return this;
    }

    /**
     * 返回字段 {@code summary}。
     */
    public String getSummary() {
        return summary;
    }

    /**
     * 将 {@code summary} 保存到字段 {@code summary}。返回当前对象以便连续配置。
     */
    public Info setSummary(String summary) {
        this.summary = summary;
        return this;
    }

    /**
     * 读取描述。
     *
     * @return 描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置描述。返回当前对象以便连续配置。
     *
     * @param description 描述
     */
    public Info setDescription(String description) {
        this.description = description;
        return this;
    }

    /**
     * 返回字段 {@code termsOfService}。
     */
    public String getTermsOfService() {
        return termsOfService;
    }

    /**
     * 将 {@code termsOfService} 保存到字段 {@code termsOfService}。返回当前对象以便连续配置。
     */
    public Info setTermsOfService(String termsOfService) {
        this.termsOfService = termsOfService;
        return this;
    }

    /**
     * 返回字段 {@code contact}。
     */
    public Contact getContact() {
        return contact;
    }

    /**
     * 将 {@code contact} 保存到字段 {@code contact}。返回当前对象以便连续配置。
     */
    public Info setContact(Contact contact) {
        this.contact = contact;
        return this;
    }

    /**
     * 返回字段 {@code license}。
     */
    public License getLicense() {
        return license;
    }

    /**
     * 将 {@code license} 保存到字段 {@code license}。返回当前对象以便连续配置。
     */
    public Info setLicense(License license) {
        this.license = license;
        return this;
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
     * 设置版本。返回当前对象以便连续配置。
     *
     * @param version 版本
     */
    public Info setVersion(String version) {
        this.version = version;
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public Info clone() {
        Info clone = super.clone();
        clone.contact = clone(contact);
        clone.license = clone(license);
        return clone;
    }

    /**
     * 返回路径中使用 {@code node} 作为结果。
     *
     * @param node 节点
     * @param context 上下文
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#writeTo
     */
    @Override
    public Map<String, Object> writeTo(Map<String, Object> node, Context context) {
        write(node, "title", title);
        write(node, "summary", summary);
        write(node, "description", description);
        write(node, "termsOfService", termsOfService);
        write(node, "contact", contact, context);
        write(node, "license", license, context);
        write(node, "version", version);
        writeExtensions(node);
        return node;
    }
}
