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
 * REST 接口的 OpenAPI 描述中的 {@code Contact}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Contact extends Node<Contact> {

    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** URL。由 {@link #setUrl} 更新，{@link #getUrl} 读取。 */
    private String url;

    /** 由 {@link #setEmail} 更新，{@link #getEmail} 读取。 */
    private String email;

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置名称。返回当前对象以便连续配置。
     *
     * @param name 名称
     */
    public Contact setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * 读取URL。
     *
     * @return URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * 设置URL。返回当前对象以便连续配置。
     *
     * @param url 本次操作使用的 URL
     */
    public Contact setUrl(String url) {
        this.url = url;
        return this;
    }

    /**
     * 返回字段 {@code email}。
     */
    public String getEmail() {
        return email;
    }

    /**
     * 将 {@code email} 保存到字段 {@code email}。返回当前对象以便连续配置。
     */
    public Contact setEmail(String email) {
        this.email = email;
        return this;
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
        write(node, "name", name);
        write(node, "url", url);
        write(node, "email", email);
        writeExtensions(node);
        return node;
    }
}
