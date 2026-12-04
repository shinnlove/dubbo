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
 * REST 接口的 OpenAPI 描述中的 {@code OAuthFlows}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class OAuthFlows extends Node<OAuthFlows> {

    /** 由 {@link #setImplicit} 更新，{@link #getImplicit} 读取。 */
    private OAuthFlow implicit;

    /** 由 {@link #setPassword} 更新，{@link #getPassword} 读取。 */
    private OAuthFlow password;

    /** 由 {@link #setClientCredentials} 更新，{@link #getClientCredentials} 读取。 */
    private OAuthFlow clientCredentials;

    /** 由 {@link #setAuthorizationCode} 更新，{@link #getAuthorizationCode} 读取。 */
    private OAuthFlow authorizationCode;

    /**
     * 返回字段 {@code implicit}。
     */
    public OAuthFlow getImplicit() {
        return implicit;
    }

    /**
     * 将 {@code implicit} 保存到字段 {@code implicit}。返回当前对象以便连续配置。
     */
    public OAuthFlows setImplicit(OAuthFlow implicit) {
        this.implicit = implicit;
        return this;
    }

    /**
     * 返回字段 {@code password}。
     */
    public OAuthFlow getPassword() {
        return password;
    }

    /**
     * 将 {@code password} 保存到字段 {@code password}。返回当前对象以便连续配置。
     */
    public OAuthFlows setPassword(OAuthFlow password) {
        this.password = password;
        return this;
    }

    /**
     * 返回字段 {@code clientCredentials}。
     */
    public OAuthFlow getClientCredentials() {
        return clientCredentials;
    }

    /**
     * 将 {@code clientCredentials} 保存到字段 {@code clientCredentials}。返回当前对象以便连续配置。
     */
    public OAuthFlows setClientCredentials(OAuthFlow clientCredentials) {
        this.clientCredentials = clientCredentials;
        return this;
    }

    /**
     * 返回字段 {@code authorizationCode}。
     */
    public OAuthFlow getAuthorizationCode() {
        return authorizationCode;
    }

    /**
     * 将 {@code authorizationCode} 保存到字段 {@code authorizationCode}。返回当前对象以便连续配置。
     */
    public OAuthFlows setAuthorizationCode(OAuthFlow authorizationCode) {
        this.authorizationCode = authorizationCode;
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public OAuthFlows clone() {
        OAuthFlows clone = super.clone();
        clone.implicit = clone(implicit);
        clone.password = clone(password);
        clone.clientCredentials = clone(clientCredentials);
        clone.authorizationCode = clone(authorizationCode);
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
        write(node, "implicit", implicit);
        write(node, "password", password);
        write(node, "clientCredentials", clientCredentials);
        write(node, "authorizationCode", authorizationCode);
        writeExtensions(node);
        return node;
    }
}
