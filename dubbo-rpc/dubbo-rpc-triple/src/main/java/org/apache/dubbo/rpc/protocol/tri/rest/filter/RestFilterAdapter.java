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
import org.apache.dubbo.rpc.BaseFilter;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.protocol.tri.TripleConstants;

/**
 * Triple 协议调用中的适配器。承接 {@link org.apache.dubbo.rpc.Filter} 的约定。
 */
public abstract class RestFilterAdapter implements Filter, BaseFilter.Listener {

    /**
     * 通过 {@code invoker} 委托执行调用。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.BaseFilter#invoke
     */
    @Override
    public final Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        if (TripleConstants.TRIPLE_HANDLER_TYPE_REST.equals(invocation.get(TripleConstants.HANDLER_TYPE_KEY))) {
            HttpRequest request = (HttpRequest) invocation.get(TripleConstants.HTTP_REQUEST_KEY);
            HttpResponse response = (HttpResponse) invocation.get(TripleConstants.HTTP_RESPONSE_KEY);
            return invoke(invoker, invocation, request, response);
        }
        return invoker.invoke(invocation);
    }

    /**
     * 处理响应。
     *
     * @param appResponse 应用响应
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public final void onResponse(Result appResponse, Invoker<?> invoker, Invocation invocation) {
        if (TripleConstants.TRIPLE_HANDLER_TYPE_REST.equals(invocation.get(TripleConstants.HANDLER_TYPE_KEY))) {
            HttpRequest request = (HttpRequest) invocation.get(TripleConstants.HTTP_REQUEST_KEY);
            HttpResponse response = (HttpResponse) invocation.get(TripleConstants.HTTP_RESPONSE_KEY);
            onResponse(appResponse, invoker, invocation, request, response);
        }
    }

    /**
     * 处理错误。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public final void onError(Throwable t, Invoker<?> invoker, Invocation invocation) {
        if (TripleConstants.TRIPLE_HANDLER_TYPE_REST.equals(invocation.get(TripleConstants.HANDLER_TYPE_KEY))) {
            HttpRequest request = (HttpRequest) invocation.get(TripleConstants.HTTP_REQUEST_KEY);
            HttpResponse response = (HttpResponse) invocation.get(TripleConstants.HTTP_RESPONSE_KEY);
            onError(t, invoker, invocation, request, response);
        }
    }

    /**
     * 按当前契约执行调用，并将执行结果交还上层。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @param request 请求
     * @param response 响应
     * @return 此次调用的 Dubbo 结果
     */
    protected abstract Result invoke(
            Invoker<?> invoker, Invocation invocation, HttpRequest request, HttpResponse response) throws RpcException;

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param result 结果
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @param request 请求
     * @param response 响应
     */
    protected void onResponse(
            Result result, Invoker<?> invoker, Invocation invocation, HttpRequest request, HttpResponse response) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @param request 请求
     * @param response 响应
     */
    protected void onError(
            Throwable t, Invoker<?> invoker, Invocation invocation, HttpRequest request, HttpResponse response) {}
}
