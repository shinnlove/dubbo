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
package org.apache.dubbo.rpc.protocol.tri.h12;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.HttpResult;
import org.apache.dubbo.remoting.http12.exception.HttpResultPayloadException;
import org.apache.dubbo.rpc.BaseFilter;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.protocol.tri.TripleConstants;

/**
 * 在 Dubbo SPI 配置中以 {@code http-context-callback} 登记到 {@link org.apache.dubbo.rpc.Filter}。
 * 所在模块负责Triple 协议调用。
 */
@Activate(group = CommonConstants.PROVIDER, order = 10)
public class HttpContextCallbackFilter implements Filter, BaseFilter.Listener {

    /**
     * 结果取自 {@code invoker.invoke(invocation)}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.BaseFilter#invoke
     */
    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        return invoker.invoke(invocation);
    }

    /**
     * 处理响应。处理器类型为空时直接结束处理。
     *
     * @param appResponse 应用响应
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onResponse(Result appResponse, Invoker<?> invoker, Invocation invocation) {
        Object handlerType = invocation.get(TripleConstants.HANDLER_TYPE_KEY);
        if (handlerType == null) {
            return;
        }

        Throwable exception = appResponse.getException();
        if (exception instanceof HttpResultPayloadException) {
            Object value = TripleConstants.TRIPLE_HANDLER_TYPE_GRPC.equals(handlerType)
                    ? HttpResult.of(exception)
                    : ((HttpResultPayloadException) exception).getResult();
            appResponse.setValue(value);
            appResponse.setException(null);
            return;
        }

        HttpResponse response = (HttpResponse) invocation.get(TripleConstants.HTTP_RESPONSE_KEY);
        if (response.isEmpty()) {
            return;
        }
        if (!response.isCommitted()) {
            if (response.isContentEmpty()) {
                response.setBody(appResponse.hasException() ? appResponse.getException() : appResponse.getValue());
            }
            response.commit();
        }
        HttpResult<Object> result = response.toHttpResult();
        if (result.getBody() instanceof Throwable) {
            appResponse.setException((Throwable) result.getBody());
        } else {
            appResponse.setValue(result);
            appResponse.setException(null);
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onError(Throwable t, Invoker<?> invoker, Invocation invocation) {}
}
