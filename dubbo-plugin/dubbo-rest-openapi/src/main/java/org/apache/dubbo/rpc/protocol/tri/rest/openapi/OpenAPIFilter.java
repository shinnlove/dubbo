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

import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.ApiResponse;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Header;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.OpenAPI;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Operation;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Parameter;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.PathItem;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.RequestBody;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Schema;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.SecurityScheme;

/**
 * REST 接口的 OpenAPI 描述的接口。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.OpenAPIExtension} 的约定。
 */
public interface OpenAPIFilter extends OpenAPIExtension {

    /**
     * 筛选打开API。
     *
     * @param openAPI 打开API
     * @param context 上下文
     */
    default OpenAPI filterOpenAPI(OpenAPI openAPI, Context context) {
        return openAPI;
    }

    /**
     * 返回路径中使用 {@code pathItem} 作为结果。
     *
     * @param key 键
     * @param context 上下文
     */
    default PathItem filterPathItem(String key, PathItem pathItem, Context context) {
        return pathItem;
    }

    /**
     * 返回路径中使用 {@code operation} 作为结果。
     *
     * @param key 键
     * @param context 上下文
     */
    default Operation filterOperation(HttpMethods key, Operation operation, PathItem pathItem, Context context) {
        return operation;
    }

    /**
     * 筛选参数。
     *
     * @param parameter 参数
     * @param context 上下文
     */
    default Parameter filterParameter(Parameter parameter, Operation operation, Context context) {
        return parameter;
    }

    /**
     * 筛选请求消息体。
     *
     * @param body 消息体
     * @param context 上下文
     */
    default RequestBody filterRequestBody(RequestBody body, Operation operation, Context context) {
        return body;
    }

    /**
     * 筛选响应。
     *
     * @param response 响应
     * @param context 上下文
     */
    default ApiResponse filterResponse(ApiResponse response, Operation operation, Context context) {
        return response;
    }

    /**
     * 筛选首部。
     *
     * @param header 首部
     * @param response 响应
     * @param context 上下文
     */
    default Header filterHeader(Header header, ApiResponse response, Operation operation, Context context) {
        return header;
    }

    /**
     * 筛选模式定义。
     *
     * @param schema 模式定义
     * @param node 节点
     * @param context 上下文
     */
    default Schema filterSchema(Schema schema, Node<?> node, Context context) {
        return schema;
    }

    /**
     * 筛选模式定义属性。
     *
     * @param name 名称
     * @param schema 模式定义
     * @param context 上下文
     */
    default Schema filterSchemaProperty(String name, Schema schema, Schema owner, Context context) {
        return schema;
    }

    /**
     * 返回路径中使用 {@code securityScheme} 作为结果。
     *
     * @param context 上下文
     */
    default SecurityScheme filterSecurityScheme(SecurityScheme securityScheme, Context context) {
        return securityScheme;
    }

    /**
     * 返回路径中使用 {@code openAPI} 作为结果。
     *
     * @param openAPI 打开API
     * @param context 上下文
     */
    default OpenAPI filterOpenAPICompletion(OpenAPI openAPI, Context context) {
        return openAPI;
    }
}
