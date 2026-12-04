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
 * REST 接口的 OpenAPI 描述中的 {@code XML}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class XML extends Node<XML> {

    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 命名空间。由 {@link #setNamespace} 更新，{@link #getNamespace} 读取。 */
    private String namespace;

    /** 前缀。由 {@link #setPrefix} 更新，{@link #getPrefix} 读取。 */
    private String prefix;

    /** 属性。由 {@link #setAttribute} 更新，{@link #getAttribute} 读取。 */
    private Boolean attribute;

    /** 由 {@link #setWrapped} 更新，{@link #getWrapped} 读取。 */
    private Boolean wrapped;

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
    public XML setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * 读取命名空间。
     *
     * @return 命名空间
     */
    public String getNamespace() {
        return namespace;
    }

    /**
     * 设置命名空间。返回当前对象以便连续配置。
     *
     * @param namespace 命名空间
     */
    public XML setNamespace(String namespace) {
        this.namespace = namespace;
        return this;
    }

    /**
     * 读取前缀。
     *
     * @return 前缀
     */
    public String getPrefix() {
        return prefix;
    }

    /**
     * 设置前缀。返回当前对象以便连续配置。
     *
     * @param prefix 前缀
     */
    public XML setPrefix(String prefix) {
        this.prefix = prefix;
        return this;
    }

    /**
     * 读取属性。
     *
     * @return 属性
     */
    public Boolean getAttribute() {
        return attribute;
    }

    /**
     * 设置属性。返回当前对象以便连续配置。
     *
     * @param attribute 属性
     */
    public XML setAttribute(Boolean attribute) {
        this.attribute = attribute;
        return this;
    }

    /**
     * 返回字段 {@code wrapped}。
     *
     * @return 布尔结果
     */
    public Boolean getWrapped() {
        return wrapped;
    }

    /**
     * 将 {@code wrapped} 保存到字段 {@code wrapped}。返回当前对象以便连续配置。
     */
    public XML setWrapped(Boolean wrapped) {
        this.wrapped = wrapped;
        return this;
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
        writeExtensions(node);
        return node;
    }
}
