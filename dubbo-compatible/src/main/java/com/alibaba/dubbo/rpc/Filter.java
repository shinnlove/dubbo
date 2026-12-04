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
package com.alibaba.dubbo.rpc;

import org.apache.dubbo.rpc.AsyncRpcResult;
import org.apache.dubbo.rpc.AttachmentsAdapter;

import java.util.Map;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.Filter}。
 */
@Deprecated
public interface Filter extends org.apache.dubbo.rpc.Filter {

    /**
     * 按当前契约执行调用，并将执行结果交还上层。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException;

    /**
     * {@code invokeResult instanceof Result.CompatibleResult} 成立时返回 {@code ((Result.CompatibleResult) invokeResult).getDelegate()}。
     * 相关处理委托给 {@code asyncRpcResult.setValue}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.BaseFilter#invoke
     */
    @Override
    default org.apache.dubbo.rpc.Result invoke(
            org.apache.dubbo.rpc.Invoker<?> invoker, org.apache.dubbo.rpc.Invocation invocation)
            throws org.apache.dubbo.rpc.RpcException {
        Result invokeResult =
                invoke(new Invoker.CompatibleInvoker<>(invoker), new Invocation.CompatibleInvocation(invocation));

        if (invokeResult instanceof Result.CompatibleResult) {
            return ((Result.CompatibleResult) invokeResult).getDelegate();
        }

        AsyncRpcResult asyncRpcResult = AsyncRpcResult.newDefaultAsyncResult(invocation);
        asyncRpcResult.setValue(invokeResult.getValue());
        asyncRpcResult.setException(invokeResult.getException());
        Map<String, String> attachments = invokeResult.getAttachments();
        if (!(attachments instanceof AttachmentsAdapter.ObjectToStringMap)) {
            asyncRpcResult.setAttachments(attachments);
        }
        asyncRpcResult.setObjectAttachments(invokeResult.getObjectAttachments());

        return asyncRpcResult;
    }
}
