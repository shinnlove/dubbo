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

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.HttpResult;

/**
 * REST 接口的 OpenAPI 描述的接口。实现者通过 {@code handle} 参与处理。
 */
public interface OpenAPIRequestHandler extends OpenAPIExtension {

    /**
     * 返回路径中使用 {@code StringUtils.EMPTY_STRING_ARRAY} 作为结果。
     */
    default String[] getPaths() {
        return StringUtils.EMPTY_STRING_ARRAY;
    }

    /**
     * 实现 {@code handle} 时以路径、请求为输入，返回 {@code HttpResult<?>} 类型的结果。
     *
     * @param path 路径
     * @param request 请求
     * @param response 响应
     */
    HttpResult<?> handle(String path, HttpRequest request, HttpResponse response);
}
