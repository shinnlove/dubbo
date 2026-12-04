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
 * REST 接口的 OpenAPI 描述中的 {@code Tag}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Tag extends Node<Tag> {

    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** 由 {@link #setExternalDocs} 更新，{@link #getExternalDocs} 读取。 */
    private ExternalDocs externalDocs;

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
    public Tag setName(String name) {
        this.name = name;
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
    public Tag setDescription(String description) {
        this.description = description;
        return this;
    }

    /**
     * 返回字段 {@code externalDocs}。
     */
    public ExternalDocs getExternalDocs() {
        return externalDocs;
    }

    /**
     * 将 {@code externalDocs} 保存到字段 {@code externalDocs}。返回当前对象以便连续配置。
     */
    public Tag setExternalDocs(ExternalDocs externalDocs) {
        this.externalDocs = externalDocs;
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public Tag clone() {
        Tag clone = super.clone();
        clone.externalDocs = clone(externalDocs);
        return clone;
    }

    /**
     * 通过 {@code node} 记录键值映射。
     *
     * @param node 节点
     * @param context 上下文
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#writeTo
     */
    @Override
    public Map<String, Object> writeTo(Map<String, Object> node, Context context) {
        node.put("name", name);
        node.put("description", description);
        write(node, "externalDocs", externalDocs, context);
        writeExtensions(node);
        return node;
    }
}
