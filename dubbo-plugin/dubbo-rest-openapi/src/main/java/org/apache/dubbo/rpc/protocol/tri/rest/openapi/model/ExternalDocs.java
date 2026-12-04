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
 * REST 接口的 OpenAPI 描述中的 {@code ExternalDocs}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class ExternalDocs extends Node<ExternalDocs> {

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** URL。由 {@link #setUrl} 更新，{@link #getUrl} 读取。 */
    private String url;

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
    public ExternalDocs setDescription(String description) {
        this.description = description;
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
    public ExternalDocs setUrl(String url) {
        this.url = url;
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
        write(node, "description", description);
        write(node, "url", url);
        writeExtensions(node);
        return node;
    }
}
