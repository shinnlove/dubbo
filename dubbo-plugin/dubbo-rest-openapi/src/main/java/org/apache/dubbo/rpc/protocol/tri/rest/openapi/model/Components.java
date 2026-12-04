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
import java.util.TreeMap;

/**
 * REST 接口的 OpenAPI 描述中的 {@code Components}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Components extends Node<Components> {

    /** {@code schemas}的索引，映射类型为 {@code Map<String, Schema>}。 */
    private Map<String, Schema> schemas;

    /** {@code securitySchemes}的索引，映射类型为 {@code Map<String, SecurityScheme>}。 */
    private Map<String, SecurityScheme> securitySchemes;

    /**
     * 返回字段 {@code schemas}。
     */
    public Map<String, Schema> getSchemas() {
        return schemas;
    }

    /**
     * 将 {@code schemas} 保存到字段 {@code schemas}。返回当前对象以便连续配置。
     */
    public Components setSchemas(Map<String, Schema> schemas) {
        this.schemas = schemas;
        return this;
    }

    /**
     * 添加模式定义。通过 {@code schemas} 记录键值映射。
     *
     * @param name 名称
     * @param schema 模式定义
     */
    public Components addSchema(String name, Schema schema) {
        if (schemas == null) {
            schemas = new TreeMap<>();
        }
        schemas.put(name, schema);
        return this;
    }

    /**
     * 移除模式定义。通过 {@code schemas} 移除相应条目。
     *
     * @param name 名称
     */
    public Components removeSchema(String name) {
        if (schemas != null) {
            schemas.remove(name);
        }
        return this;
    }

    /**
     * 返回字段 {@code securitySchemes}。
     */
    public Map<String, SecurityScheme> getSecuritySchemes() {
        return securitySchemes;
    }

    /**
     * 将 {@code securitySchemes} 保存到字段 {@code securitySchemes}。返回当前对象以便连续配置。
     */
    public Components setSecuritySchemes(Map<String, SecurityScheme> securitySchemes) {
        this.securitySchemes = securitySchemes;
        return this;
    }

    /**
     * 通过 {@code securitySchemes} 记录键值映射。
     *
     * @param name 名称
     */
    public Components addSecurityScheme(String name, SecurityScheme securityScheme) {
        if (securitySchemes == null) {
            securitySchemes = new LinkedHashMap<>();
        }
        securitySchemes.put(name, securityScheme);
        return this;
    }

    /**
     * 通过 {@code securitySchemes} 移除相应条目。
     *
     * @param name 名称
     */
    public Components removeSecurityScheme(String name) {
        if (securitySchemes != null) {
            securitySchemes.remove(name);
        }
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public Components clone() {
        Components clone = super.clone();
        clone.schemas = clone(schemas);
        clone.securitySchemes = clone(securitySchemes);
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
        write(node, "schemas", schemas, context);
        write(node, "securitySchemes", securitySchemes, context);
        writeExtensions(node);
        return node;
    }
}
