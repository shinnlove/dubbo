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

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST 接口的 OpenAPI 描述中的 {@code OAuthFlow}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class OAuthFlow extends Node<OAuthFlow> {

    /** 由 {@link #setAuthorizationUrl} 更新，{@link #getAuthorizationUrl} 读取。 */
    private String authorizationUrl;

    /** 令牌URL。由 {@link #setTokenUrl} 更新，{@link #getTokenUrl} 读取。 */
    private String tokenUrl;

    /** 刷新URL。由 {@link #setRefreshUrl} 更新，{@link #getRefreshUrl} 读取。 */
    private String refreshUrl;

    /** {@code scopes}的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> scopes;

    /**
     * 返回字段 {@code authorizationUrl}。
     */
    public String getAuthorizationUrl() {
        return authorizationUrl;
    }

    /**
     * 将 {@code authorizationUrl} 保存到字段 {@code authorizationUrl}。返回当前对象以便连续配置。
     */
    public OAuthFlow setAuthorizationUrl(String authorizationUrl) {
        this.authorizationUrl = authorizationUrl;
        return this;
    }

    /**
     * 读取令牌URL。
     *
     * @return 令牌URL
     */
    public String getTokenUrl() {
        return tokenUrl;
    }

    /**
     * 设置令牌URL。返回当前对象以便连续配置。
     *
     * @param tokenUrl 令牌URL
     */
    public OAuthFlow setTokenUrl(String tokenUrl) {
        this.tokenUrl = tokenUrl;
        return this;
    }

    /**
     * 读取刷新URL。
     *
     * @return 刷新URL
     */
    public String getRefreshUrl() {
        return refreshUrl;
    }

    /**
     * 设置刷新URL。返回当前对象以便连续配置。
     *
     * @param refreshUrl 刷新URL
     */
    public OAuthFlow setRefreshUrl(String refreshUrl) {
        this.refreshUrl = refreshUrl;
        return this;
    }

    /**
     * 返回字段 {@code scopes}。
     */
    public Map<String, String> getScopes() {
        return scopes;
    }

    /**
     * 将 {@code scopes} 保存到字段 {@code scopes}。返回当前对象以便连续配置。
     */
    public OAuthFlow setScopes(Map<String, String> scopes) {
        this.scopes = scopes;
        return this;
    }

    /**
     * 添加作用域。通过 {@code scopes} 记录键值映射。
     *
     * @param name 名称
     * @param description 描述
     */
    public OAuthFlow addScope(String name, String description) {
        if (scopes == null) {
            scopes = new LinkedHashMap<>();
        }
        scopes.put(name, description);
        return this;
    }

    /**
     * 移除作用域。通过 {@code scopes} 移除相应条目。
     *
     * @param name 名称
     */
    public void removeScope(String name) {
        if (scopes != null) {
            scopes.remove(name);
        }
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public OAuthFlow clone() {
        OAuthFlow clone = super.clone();
        if (scopes != null) {
            clone.scopes = new LinkedHashMap<>(scopes);
        }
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
        write(node, "authorizationUrl", authorizationUrl);
        write(node, "tokenUrl", tokenUrl);
        write(node, "refreshUrl", refreshUrl);
        write(node, "scopes", scopes);
        writeExtensions(node);
        return node;
    }
}
