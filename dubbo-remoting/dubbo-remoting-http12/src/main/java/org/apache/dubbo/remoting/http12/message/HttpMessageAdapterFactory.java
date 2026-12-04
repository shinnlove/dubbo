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
package org.apache.dubbo.remoting.http12.message;

import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.remoting.http12.HttpChannel;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;

/**
 * HTTP 消息与传输的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface HttpMessageAdapterFactory<HR extends HttpRequest, REQUEST, RESPONSE> {

    /**
     * 实现 {@code adaptRequest} 时以原始内容请求、通道为输入，返回 {@code HR} 类型的结果。
     *
     * @param rawRequest 原始内容请求
     * @param channel 通道
     */
    HR adaptRequest(REQUEST rawRequest, HttpChannel channel);

    /**
     * 实现 {@code adaptResponse} 时以请求、原始内容请求为输入，返回 {@code HttpResponse} 类型的结果。
     *
     * @param request 请求
     * @param rawRequest 原始内容请求
     * @param rawResponse 原始内容响应
     */
    HttpResponse adaptResponse(HR request, REQUEST rawRequest, RESPONSE rawResponse);

    /**
     * 结果取自 {@code adaptResponse(request, rawRequest, null)}。
     *
     * @param request 请求
     * @param rawRequest 原始内容请求
     */
    default HttpResponse adaptResponse(HR request, REQUEST rawRequest) {
        return adaptResponse(request, rawRequest, null);
    }
}
