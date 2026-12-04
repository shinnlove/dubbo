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
 * REST 接口的 OpenAPI 描述中的 {@code Server}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Server extends Node<Server> {

    /** URL。由 {@link #setUrl} 更新，{@link #getUrl} 读取。 */
    private String url;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** {@code variables}的索引，映射类型为 {@code Map<String, ServerVariable>}。 */
    private Map<String, ServerVariable> variables;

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
    public Server setUrl(String url) {
        this.url = url;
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
    public Server setDescription(String description) {
        this.description = description;
        return this;
    }

    /**
     * 返回字段 {@code variables}。
     */
    public Map<String, ServerVariable> getVariables() {
        return variables;
    }

    /**
     * 将 {@code variables} 保存到字段 {@code variables}。返回当前对象以便连续配置。
     */
    public Server setVariables(Map<String, ServerVariable> variables) {
        this.variables = variables;
        return this;
    }

    /**
     * 通过 {@code variables} 记录键值映射。
     *
     * @param name 名称
     */
    public Server addVariable(String name, ServerVariable variable) {
        if (variables == null) {
            variables = new LinkedHashMap<>();
        }
        variables.put(name, variable);
        return this;
    }

    /**
     * 通过 {@code variables} 移除相应条目。
     *
     * @param name 名称
     */
    public Server removeVariable(String name) {
        if (variables != null) {
            variables.remove(name);
        }
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public Server clone() {
        Server clone = super.clone();
        clone.variables = clone(variables);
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
        write(node, "url", url);
        write(node, "description", description);
        write(node, "variables", variables, context);
        writeExtensions(node);
        return node;
    }
}
