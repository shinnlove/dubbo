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
package org.apache.dubbo.rpc.protocol.tri.rest.openapi;

import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.OpenAPI;

import java.util.HashMap;
import java.util.Map;

/**
 * 保存REST 接口的 OpenAPI 描述所需的打开API、模式定义解析器、扩展工厂。
 */
public abstract class AbstractContext {

    /** 打开API。保存 {@link #getOpenAPI} 返回的值。 */
    private final OpenAPI openAPI;

    /** 模式定义解析器。保存 {@link #getSchemaResolver} 返回的值。 */
    private final SchemaResolver schemaResolver;

    /** 扩展工厂。保存 {@link #getExtensionFactory} 返回的值。 */
    private final ExtensionFactory extensionFactory;

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private Map<String, Object> attributes;

    /**
     * 构造时保存打开API、模式定义解析器、扩展工厂。
     *
     * @param openAPI 打开API
     * @param schemaResolver 模式定义解析器
     * @param extensionFactory 扩展工厂
     */
    AbstractContext(OpenAPI openAPI, SchemaResolver schemaResolver, ExtensionFactory extensionFactory) {
        this.openAPI = openAPI;
        this.schemaResolver = schemaResolver;
        this.extensionFactory = extensionFactory;
    }

    /**
     * 读取分组。结果取自 {@code openAPI.getGroup()}。
     *
     * @return 分组
     */
    public final String getGroup() {
        return openAPI.getGroup();
    }

    /**
     * 读取打开API。
     *
     * @return 打开API
     */
    public final OpenAPI getOpenAPI() {
        return openAPI;
    }

    /**
     * 读取模式定义解析器。
     *
     * @return 模式定义解析器
     */
    public final SchemaResolver getSchemaResolver() {
        return schemaResolver;
    }

    /**
     * 读取扩展工厂。
     *
     * @return 扩展工厂
     */
    public final ExtensionFactory getExtensionFactory() {
        return extensionFactory;
    }

    /**
     * 读取属性。
     *
     * @param name 名称
     * @return 属性
     */
    @SuppressWarnings("unchecked")
    public final <T> T getAttribute(String name) {
        return attributes == null ? null : (T) attributes.get(name);
    }

    /**
     * 移除属性。通过 {@code attributes} 移除相应条目。
     *
     * @param name 名称
     */
    @SuppressWarnings("unchecked")
    public final <T> T removeAttribute(String name) {
        return attributes == null ? null : (T) attributes.remove(name);
    }

    /**
     * 设置属性。通过 {@code attributes} 记录键值映射。
     *
     * @param name 名称
     * @param value 值
     */
    public final void setAttribute(String name, Object value) {
        if (attributes == null) {
            attributes = new HashMap<>();
        }
        attributes.put(name, value);
    }
}
