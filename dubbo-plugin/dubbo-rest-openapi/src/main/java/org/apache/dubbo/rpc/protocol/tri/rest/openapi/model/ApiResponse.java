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
 * REST 接口的 OpenAPI 描述中的 {@code ApiResponse}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class ApiResponse extends Node<ApiResponse> {

    /** 业务实现的引用。由 {@link #setRef} 更新，{@link #getRef} 读取。 */
    private String ref;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** 首部集合的索引，映射类型为 {@code Map<String, Header>}。 */
    private Map<String, Header> headers;

    /** {@code contents}的索引，映射类型为 {@code Map<String, MediaType>}。 */
    private Map<String, MediaType> contents;

    /**
     * 读取业务实现的引用。
     *
     * @return 业务实现的引用
     */
    public String getRef() {
        return ref;
    }

    /**
     * 设置业务实现的引用。返回当前对象以便连续配置。
     *
     * @param ref 业务实现的引用
     */
    public ApiResponse setRef(String ref) {
        this.ref = ref;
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
    public ApiResponse setDescription(String description) {
        this.description = description;
        return this;
    }

    /**
     * 读取首部集合。
     *
     * @return 首部集合
     */
    public Map<String, Header> getHeaders() {
        return headers;
    }

    /**
     * 读取首部。
     *
     * @param name 名称
     * @return 首部
     */
    public Header getHeader(String name) {
        return headers == null ? null : headers.get(name);
    }

    /**
     * 设置首部集合。返回当前对象以便连续配置。
     *
     * @param headers 首部集合
     */
    public ApiResponse setHeaders(Map<String, Header> headers) {
        this.headers = headers;
        return this;
    }

    /**
     * 添加首部。通过 {@code headers} 记录键值映射。
     *
     * @param name 名称
     * @param header 首部
     */
    public ApiResponse addHeader(String name, Header header) {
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
    public ApiResponse removeHeader(String name) {
        if (headers != null) {
            headers.remove(name);
        }
        return this;
    }

    /**
     * 返回字段 {@code contents}。
     */
    public Map<String, MediaType> getContents() {
        return contents;
    }

    /**
     * 读取内容。
     *
     * @param name 名称
     * @return 内容
     */
    public MediaType getContent(String name) {
        return contents == null ? null : contents.get(name);
    }

    /**
     * 相关处理委托给 {@code contents.computeIfAbsent}。
     *
     * @param name 名称
     */
    public MediaType getOrAddContent(String name) {
        if (contents == null) {
            contents = new LinkedHashMap<>();
        }
        return contents.computeIfAbsent(name, k -> new MediaType());
    }

    /**
     * 将 {@code contents} 保存到字段 {@code contents}。返回当前对象以便连续配置。
     */
    public ApiResponse setContents(Map<String, MediaType> contents) {
        this.contents = contents;
        return this;
    }

    /**
     * 添加内容。通过 {@code contents} 记录键值映射。
     *
     * @param name 名称
     * @param content 内容
     */
    public ApiResponse addContent(String name, MediaType content) {
        if (contents == null) {
            contents = new LinkedHashMap<>();
        }
        contents.put(name, content);
        return this;
    }

    /**
     * 移除内容。通过 {@code contents} 移除相应条目。
     *
     * @param name 名称
     */
    public ApiResponse removeContent(String name) {
        if (contents != null) {
            contents.remove(name);
        }
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public ApiResponse clone() {
        ApiResponse clone = super.clone();
        clone.contents = clone(contents);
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
        write(node, "description", description);
        write(node, "content", contents, context);
        writeExtensions(node);
        return node;
    }
}
