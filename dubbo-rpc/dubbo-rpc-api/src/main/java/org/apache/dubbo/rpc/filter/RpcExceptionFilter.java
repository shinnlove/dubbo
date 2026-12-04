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
package org.apache.dubbo.rpc.filter;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;

/**
 * 在 Dubbo SPI 配置中以 {@code rpc-exception} 登记到 {@link org.apache.dubbo.rpc.Filter}。
 * 所在模块负责RPC 调用过滤。
 *
 * RpcExceptionFilter
 * <p>
 * Functions:
 * <ol>
 * <li> The RpcException will be rethrown on consumer side.</li>
 * </ol>
 */
@Activate(group = CommonConstants.CONSUMER)
public class RpcExceptionFilter implements Filter, Filter.Listener {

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
     * 处理响应。相关处理委托给 {@code appResponse.hasException}。
     *
     * @param appResponse 应用响应
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onResponse(Result appResponse, Invoker<?> invoker, Invocation invocation) {
        if (appResponse.hasException()) {
            Throwable exception = appResponse.getException();
            // directly throw if it's RpcException
            if ((exception instanceof RpcException)) {
                throw (RpcException) exception;
            }
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onError(Throwable e, Invoker<?> invoker, Invocation invocation) {}
}
