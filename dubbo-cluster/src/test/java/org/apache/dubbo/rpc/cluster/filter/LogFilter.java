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
package org.apache.dubbo.rpc.cluster.filter;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;

import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER;

/**
 * 测试使用的 {@code LogFilter}，以 {@link org.apache.dubbo.rpc.Filter} 作为协作契约。
 */
@Activate(group = CONSUMER, value = "log")
public class LogFilter implements Filter, Filter.Listener {

    /**
     * 结果取自 {@code invoker.invoke(invocation)}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        return invoker.invoke(invocation);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param appResponse 应用响应
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onResponse(Result appResponse, Invoker<?> invoker, Invocation invocation) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onError(Throwable t, Invoker<?> invoker, Invocation invocation) {}
}
