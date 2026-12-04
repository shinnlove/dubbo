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
 * REST 接口的 OpenAPI 描述中的 {@code RequestBody}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class RequestBody extends Node<RequestBody> {

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** {@code contents}的索引，映射类型为 {@code Map<String, MediaType>}。 */
    private Map<String, MediaType> contents;

    /** 必填标志。由 {@link #setRequired} 更新，{@link #isRequired} 读取。 */
    private boolean required;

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
    public RequestBody setDescription(String description) {
        this.description = description;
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
     * @param content 内容
     * @return 内容
     */
    public MediaType getContent(String content) {
        return contents == null ? null : contents.get(content);
    }

    /**
     * 相关处理委托给 {@code contents.computeIfAbsent}。
     *
     * @param content 内容
     */
    public MediaType getOrAddContent(String content) {
        if (contents == null) {
            contents = new LinkedHashMap<>();
        }
        return contents.computeIfAbsent(content, k -> new MediaType());
    }

    /**
     * 将 {@code contents} 保存到字段 {@code contents}。返回当前对象以便连续配置。
     */
    public RequestBody setContents(Map<String, MediaType> contents) {
        this.contents = contents;
        return this;
    }

    /**
     * 添加内容。通过 {@code contents} 记录键值映射。
     *
     * @param name 名称
     * @param content 内容
     */
    public RequestBody addContent(String name, MediaType content) {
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
    public RequestBody removeContent(String name) {
        if (contents != null) {
            contents.remove(name);
        }
        return this;
    }

    /**
     * 读取必填标志。
     *
     * @return 条件是否成立
     */
    public boolean isRequired() {
        return required;
    }

    /**
     * 设置必填标志。返回当前对象以便连续配置。
     *
     * @param required 必填标志
     */
    public RequestBody setRequired(boolean required) {
        this.required = required;
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public RequestBody clone() {
        RequestBody clone = super.clone();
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
        write(node, "required", required);
        write(node, "content", contents, context);
        return node;
    }
}
