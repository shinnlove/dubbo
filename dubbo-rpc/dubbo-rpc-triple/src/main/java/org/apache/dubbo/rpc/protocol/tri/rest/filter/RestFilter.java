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
package org.apache.dubbo.rpc.protocol.tri.rest.filter;

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.Result;

import java.util.concurrent.CompletableFuture;

/**
 * Triple 协议调用的接口。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtension} 的约定。
 */
public interface RestFilter extends RestExtension {

    /**
     * 将处理委托给下层对象。具体调用 {@code chain.doFilter(request, response)}。
     *
     * @param request 请求
     * @param response 响应
     * @param chain 链
     */
    default void doFilter(HttpRequest request, HttpResponse response, FilterChain chain) throws Exception {
        chain.doFilter(request, response);
    }

    /**
     * Triple 协议调用的接口。调用方可通过 {@code onResponse} 使用这一契约。
     */
    interface Listener {

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param result 结果
         * @param request 请求
         * @param response 响应
         */
        default void onResponse(Result result, HttpRequest request, HttpResponse response) throws Exception {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param request 请求
         * @param response 响应
         */
        default void onError(Throwable t, HttpRequest request, HttpResponse response) throws Exception {}
    }

    /**
     * Triple 协议调用的接口。调用方可通过 {@code doFilter} 使用这一契约。
     */
    interface FilterChain {

        /**
         * 实现 {@code doFilter} 时以请求、响应为输入。
         *
         * @param request 请求
         * @param response 响应
         */
        void doFilter(HttpRequest request, HttpResponse response) throws Exception;

        /**
         * 筛选异步。
         *
         * @param request 请求
         * @param response 响应
         * @return 表示后续完成结果的 Future
         */
        CompletableFuture<Boolean> doFilterAsync(HttpRequest request, HttpResponse response);
    }
}
