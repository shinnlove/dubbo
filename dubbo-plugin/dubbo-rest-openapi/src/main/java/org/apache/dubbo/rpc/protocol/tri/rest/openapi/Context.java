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

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.rest.OpenAPIRequest;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.OpenAPI;

/**
 * REST 接口的 OpenAPI 描述的接口。调用方可通过 {@code getRequest} 使用这一契约。
 */
public interface Context {

    /**
     * 读取请求。
     *
     * @return 请求
     */
    OpenAPIRequest getRequest();

    /**
     * 读取HTTP请求。
     *
     * @return HTTP请求
     */
    HttpRequest getHttpRequest();

    /**
     * 读取HTTP响应。
     *
     * @return HTTP响应
     */
    HttpResponse getHttpResponse();

    /**
     * 读取分组。
     *
     * @return 分组
     */
    String getGroup();

    /**
     * 读取打开API。
     *
     * @return 打开API
     */
    OpenAPI getOpenAPI();

    /**
     * 实现 {@code isOpenAPI31} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isOpenAPI31();

    /**
     * 读取模式定义解析器。
     *
     * @return 模式定义解析器
     */
    SchemaResolver getSchemaResolver();

    /**
     * 读取扩展工厂。
     *
     * @return 扩展工厂
     */
    ExtensionFactory getExtensionFactory();

    /**
     * 读取属性。
     *
     * @param name 名称
     * @return 属性
     */
    <T> T getAttribute(String name);

    /**
     * 移除属性。
     *
     * @param name 名称
     */
    <T> T removeAttribute(String name);

    /**
     * 设置属性。
     *
     * @param name 名称
     * @param value 值
     */
    void setAttribute(String name, Object value);
}
