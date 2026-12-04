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

import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.MethodMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.OpenAPI;

/**
 * REST 接口的 OpenAPI 描述的接口。实现者通过 {@code resolveOperationIdConflict} 参与处理。
 */
public interface OpenAPINamingStrategy extends OpenAPIExtension {

    /**
     * 实现 {@code generateOperationId} 时以{@code methodMeta}、打开API为输入，返回 {@code String} 类型的结果。
     *
     * @param openAPI 打开API
     */
    String generateOperationId(MethodMeta methodMeta, OpenAPI openAPI);

    /**
     * 实现 {@code resolveOperationIdConflict} 时以{@code attempt}、{@code operationId}为输入，返回 {@code String} 类型的结果。
     *
     * @param openAPI 打开API
     */
    String resolveOperationIdConflict(int attempt, String operationId, MethodMeta methodMeta, OpenAPI openAPI);

    /**
     * 生成模式定义名称。
     *
     * @param clazz Java类型
     * @param openAPI 打开API
     */
    String generateSchemaName(Class<?> clazz, OpenAPI openAPI);

    /**
     * 实现 {@code resolveSchemaNameConflict} 时以{@code attempt}、模式定义名称为输入，返回 {@code String} 类型的结果。
     *
     * @param schemaName 模式定义名称
     * @param clazz Java类型
     * @param openAPI 打开API
     */
    String resolveSchemaNameConflict(int attempt, String schemaName, Class<?> clazz, OpenAPI openAPI);
}
