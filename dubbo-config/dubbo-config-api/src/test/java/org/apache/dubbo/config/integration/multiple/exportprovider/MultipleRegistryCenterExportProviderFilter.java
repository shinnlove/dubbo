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
package org.apache.dubbo.config.integration.multiple.exportprovider;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;

/**
 * 测试使用的 {@code MultipleRegistryCenterExportProviderFilter}，以 {@link org.apache.dubbo.rpc.Filter} 作为协作契约。
 */
@Activate(group = CommonConstants.PROVIDER, order = 10001)
public class MultipleRegistryCenterExportProviderFilter implements Filter, Filter.Listener {

    /**
     * 由 {@link #invoke} 更新，{@link #hasCalled} 读取。
     *
     * The filter is called or not
     */
    private boolean called = false;

    /**
     * 由 {@link #onError} 更新，{@link #hasError} 读取。
     *
     * There has error after invoked
     */
    private boolean error = false;

    /**
     * 由 {@link #onResponse} 更新，{@link #getResponse} 读取。
     *
     * The returned result
     */
    private String response;
    /**
     * 将 {@code true} 保存到字段 {@code called}。
     *
     * Always call invoker.invoke() in the implementation to hand over the request to the next filter node.
     *
     * @param invoker
     * @param invocation
     * @return 此次调用的 Dubbo 结果
     */
    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        called = true;
        return invoker.invoke(invocation);
    }

    /**
     * 将 {@code String.valueOf(appResponse.getValue())} 保存到字段 {@code response}。
     *
     * @param appResponse 应用响应
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onResponse(Result appResponse, Invoker<?> invoker, Invocation invocation) {
        response = String.valueOf(appResponse.getValue());
    }

    /**
     * 将 {@code true} 保存到字段 {@code error}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    @Override
    public void onError(Throwable t, Invoker<?> invoker, Invocation invocation) {
        error = true;
    }

    /**
     * 返回字段 {@code called}。
     *
     * Returns if the filter has called.
     *
     * @return 条件是否成立
     */
    public boolean hasCalled() {
        return called;
    }

    /**
     * 读取错误。
     *
     * Returns if there exists error.
     *
     * @return 条件是否成立
     */
    public boolean hasError() {
        return error;
    }

    /**
     * 读取响应。
     *
     * Returns the response.
     *
     * @return 响应
     */
    public String getResponse() {
        return response;
    }
}
