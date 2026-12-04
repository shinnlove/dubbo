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

import org.apache.dubbo.common.utils.Holder;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.rest.OpenAPIRequest;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.OpenAPI;

/**
 * REST 接口的 OpenAPI 描述中的 {@code ContextImpl}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.AbstractContext} 的约定。
 */
final class ContextImpl extends AbstractContext implements Context {

    /** 请求。保存 {@link #getRequest} 返回的值。 */
    private final OpenAPIRequest request;

    /** 保存 {@link #isOpenAPI31} 返回的值。 */
    private Boolean openAPI31;

    /** HTTP请求。 */
    private Holder<HttpRequest> httpRequest;

    /** HTTP响应。 */
    private Holder<HttpResponse> httpResponse;

    /**
     * 构造时保存请求。
     *
     * @param openAPI 打开API
     * @param schemaResolver 模式定义解析器
     * @param request 请求
     */
    ContextImpl(OpenAPI openAPI, SchemaResolver schemaResolver, ExtensionFactory extFactory, OpenAPIRequest request) {
        super(openAPI, schemaResolver, extFactory);
        this.request = request;
    }

    /**
     * 相关处理委托给 {@code request.getOpenapi}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context#isOpenAPI31
     */
    @Override
    public boolean isOpenAPI31() {
        if (openAPI31 == null) {
            String v = request.getOpenapi();
            openAPI31 = v != null && v.startsWith("3.1.");
        }
        return openAPI31;
    }

    /**
     * 读取请求。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context#getRequest
     */
    @Override
    public OpenAPIRequest getRequest() {
        return request;
    }

    /**
     * 读取HTTP请求。相关处理委托给 {@code holder.set}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context#getHttpRequest
     */
    @Override
    public HttpRequest getHttpRequest() {
        Holder<HttpRequest> holder = httpRequest;
        if (holder == null) {
            holder = new Holder<>();
            holder.set(RpcContext.getServiceContext().getRequest(HttpRequest.class));
            httpRequest = holder;
        }
        return holder.get();
    }

    /**
     * 读取HTTP响应。相关处理委托给 {@code holder.set}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context#getHttpResponse
     */
    @Override
    public HttpResponse getHttpResponse() {
        Holder<HttpResponse> holder = httpResponse;
        if (holder == null) {
            holder = new Holder<>();
            holder.set(RpcContext.getServiceContext().getResponse(HttpResponse.class));
            httpResponse = holder;
        }
        return holder.get();
    }
}
