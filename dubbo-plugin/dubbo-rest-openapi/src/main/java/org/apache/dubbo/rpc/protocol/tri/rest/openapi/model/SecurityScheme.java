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
 * REST 接口的 OpenAPI 描述中的 {@code SecurityScheme}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class SecurityScheme extends Node<SecurityScheme> {

    /**
     * REST 接口的 OpenAPI 描述使用的枚举。
     * 可选值包括 {@code APIKEY}、{@code HTTP}、{@code OAUTH2}、{@code MUTUAL_TLS}。
     */
    public enum Type {
        APIKEY("apiKey"),
        HTTP("http"),
        OAUTH2("oauth2"),
        MUTUAL_TLS("mutualTLS"),
        OPEN_ID_CONNECT("openIdConnect");

        /** 值。保存 {@link #toString} 返回的值。 */
        private final String value;

        /**
         * 构造时保存值。
         *
         * @param value 值
         */
        Type(String value) {
            this.value = value;
        }

        /**
         * 读取值。
         */
        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * REST 接口的 OpenAPI 描述使用的枚举。
     * 可选值包括 {@code COOKIE}、{@code HEADER}、{@code QUERY}。
     */
    public enum In {
        COOKIE("cookie"),
        HEADER("header"),
        QUERY("query");

        /** 值。保存 {@link #toString} 返回的值。 */
        private final String value;

        /**
         * 构造时保存值。
         *
         * @param value 值
         */
        In(String value) {
            this.value = value;
        }

        /**
         * 读取值。
         */
        @Override
        public String toString() {
            return value;
        }
    }

    /** 类型。由 {@link #setType} 更新，{@link #getType} 读取。 */
    private Type type;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 由 {@link #setIn} 更新，{@link #getIn} 读取。 */
    private In in;

    /** 协议方案。由 {@link #setScheme} 更新，{@link #getScheme} 读取。 */
    private String scheme;

    /** 由 {@link #setBearerFormat} 更新，{@link #getBearerFormat} 读取。 */
    private String bearerFormat;

    /** 由 {@link #setFlows} 更新，{@link #getFlows} 读取。 */
    private OAuthFlows flows;

    /** 由 {@link #setOpenIdConnectUrl} 更新，{@link #getOpenIdConnectUrl} 读取。 */
    private String openIdConnectUrl;

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public Type getType() {
        return type;
    }

    /**
     * 设置类型。返回当前对象以便连续配置。
     *
     * @param type 类型
     */
    public SecurityScheme setType(Type type) {
        this.type = type;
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
    public SecurityScheme setDescription(String description) {
        this.description = description;
        return this;
    }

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
    public SecurityScheme setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * 返回字段 {@code in}。
     */
    public In getIn() {
        return in;
    }

    /**
     * 将 {@code in} 保存到字段 {@code in}。返回当前对象以便连续配置。
     */
    public SecurityScheme setIn(In in) {
        this.in = in;
        return this;
    }

    /**
     * 读取协议方案。
     *
     * @return 协议方案
     */
    public String getScheme() {
        return scheme;
    }

    /**
     * 设置协议方案。返回当前对象以便连续配置。
     *
     * @param scheme 协议方案
     */
    public SecurityScheme setScheme(String scheme) {
        this.scheme = scheme;
        return this;
    }

    /**
     * 返回字段 {@code bearerFormat}。
     */
    public String getBearerFormat() {
        return bearerFormat;
    }

    /**
     * 将 {@code bearerFormat} 保存到字段 {@code bearerFormat}。返回当前对象以便连续配置。
     */
    public SecurityScheme setBearerFormat(String bearerFormat) {
        this.bearerFormat = bearerFormat;
        return this;
    }

    /**
     * 返回字段 {@code flows}。
     */
    public OAuthFlows getFlows() {
        return flows;
    }

    /**
     * 将 {@code flows} 保存到字段 {@code flows}。返回当前对象以便连续配置。
     */
    public SecurityScheme setFlows(OAuthFlows flows) {
        this.flows = flows;
        return this;
    }

    /**
     * 返回字段 {@code openIdConnectUrl}。
     */
    public String getOpenIdConnectUrl() {
        return openIdConnectUrl;
    }

    /**
     * 将 {@code openIdConnectUrl} 保存到字段 {@code openIdConnectUrl}。返回当前对象以便连续配置。
     */
    public SecurityScheme setOpenIdConnectUrl(String openIdConnectUrl) {
        this.openIdConnectUrl = openIdConnectUrl;
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public SecurityScheme clone() {
        SecurityScheme clone = super.clone();
        clone.flows = clone(flows);
        return clone;
    }

    /**
     * 类型为空时返回 {@code node}。
     *
     * @param node 节点
     * @param context 上下文
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#writeTo
     */
    @Override
    public Map<String, Object> writeTo(Map<String, Object> node, Context context) {
        if (type == null) {
            return node;
        }
        write(node, "type", type.toString());
        write(node, "description", description);
        write(node, "name", name);
        if (in != null) {
            write(node, "in", in.toString());
        }
        write(node, "scheme", scheme);
        write(node, "bearerFormat", bearerFormat);
        write(node, "flows", flows, context);
        write(node, "openIdConnectUrl", openIdConnectUrl);
        writeExtensions(node);
        return node;
    }
}
