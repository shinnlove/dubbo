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
 * REST 接口的 OpenAPI 描述中的 {@code Encoding}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Encoding extends Node<Encoding> {

    /**
     * REST 接口的 OpenAPI 描述使用的枚举。
     * 可选值包括 {@code FORM}、{@code SPACE_DELIMITED}、{@code PIPE_DELIMITED}、{@code DEEP_OBJECT}。
     */
    public enum Style {
        FORM("form"),
        SPACE_DELIMITED("spaceDelimited"),
        PIPE_DELIMITED("pipeDelimited"),
        DEEP_OBJECT("deepObject");

        /** 值。保存 {@link #toString} 返回的值。 */
        private final String value;

        /**
         * 构造时保存值。
         *
         * @param value 值
         */
        Style(String value) {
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

    /** 内容类型。由 {@link #setContentType} 更新，{@link #getContentType} 读取。 */
    private String contentType;

    /** 首部集合的索引，映射类型为 {@code Map<String, Parameter>}。 */
    private Map<String, Parameter> headers;

    /** 由 {@link #setStyle} 更新，{@link #getStyle} 读取。 */
    private Style style;

    /** 由 {@link #setExplode} 更新，{@link #getExplode} 读取。 */
    private Boolean explode;

    /** 由 {@link #setAllowReserved} 更新，{@link #getAllowReserved} 读取。 */
    private Boolean allowReserved;

    /**
     * 读取内容类型。
     *
     * @return 内容类型
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * 设置内容类型。返回当前对象以便连续配置。
     *
     * @param contentType 内容类型
     */
    public Encoding setContentType(String contentType) {
        this.contentType = contentType;
        return this;
    }

    /**
     * 读取首部集合。
     *
     * @return 首部集合
     */
    public Map<String, Parameter> getHeaders() {
        return headers;
    }

    /**
     * 读取首部。
     *
     * @param name 名称
     * @return 首部
     */
    public Parameter getHeader(String name) {
        return headers == null ? null : headers.get(name);
    }

    /**
     * 设置首部集合。返回当前对象以便连续配置。
     *
     * @param headers 首部集合
     */
    public Encoding setHeaders(Map<String, Parameter> headers) {
        this.headers = headers;
        return this;
    }

    /**
     * 添加首部。通过 {@code headers} 记录键值映射。
     *
     * @param name 名称
     * @param header 首部
     */
    public Encoding addHeader(String name, Parameter header) {
        if (headers == null) {
            headers = new LinkedHashMap<>();
        }
        headers.put(name, header);
        return this;
    }

    /**
     * 移除首部。通过 {@code headers} 移除相应条目。
     *
     * @param name 名称
     */
    public Encoding removeHeader(String name) {
        if (headers != null) {
            headers.remove(name);
        }
        return this;
    }

    /**
     * 返回字段 {@code style}。
     */
    public Style getStyle() {
        return style;
    }

    /**
     * 将 {@code style} 保存到字段 {@code style}。返回当前对象以便连续配置。
     */
    public Encoding setStyle(Style style) {
        this.style = style;
        return this;
    }

    /**
     * 返回字段 {@code explode}。
     *
     * @return 布尔结果
     */
    public Boolean getExplode() {
        return explode;
    }

    /**
     * 将 {@code explode} 保存到字段 {@code explode}。返回当前对象以便连续配置。
     */
    public Encoding setExplode(Boolean explode) {
        this.explode = explode;
        return this;
    }

    /**
     * 返回字段 {@code allowReserved}。
     *
     * @return 布尔结果
     */
    public Boolean getAllowReserved() {
        return allowReserved;
    }

    /**
     * 将 {@code allowReserved} 保存到字段 {@code allowReserved}。返回当前对象以便连续配置。
     */
    public Encoding setAllowReserved(Boolean allowReserved) {
        this.allowReserved = allowReserved;
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public Encoding clone() {
        Encoding clone = super.clone();
        clone.headers = clone(headers);
        return clone;
    }

    /**
     * 返回路径中使用 {@code encoding} 作为结果。
     *
     * @param encoding 编码方式
     * @param context 上下文
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#writeTo
     */
    @Override
    public Map<String, Object> writeTo(Map<String, Object> encoding, Context context) {
        write(encoding, "contentType", contentType);
        write(encoding, "headers", headers, context);
        write(encoding, "style", style);
        write(encoding, "explode", explode);
        write(encoding, "allowReserved", allowReserved);
        writeExtensions(encoding);
        return encoding;
    }
}
