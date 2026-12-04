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
package org.apache.dubbo.rpc;

/**
 * RPC 调用的接口。实现者通过 {@code invoke} 参与处理。
 */
public interface BaseFilter {
    /**
     * 按当前契约执行调用，并将执行结果交还上层。
     *
     * Always call invoker.invoke() in the implementation to hand over the request to the next filter node.
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException;

    /**
     * RPC 调用的接口。调用方可通过 {@code onResponse} 使用这一契约。
     *
     * This callback listener applies to both synchronous and asynchronous calls, please put logics that need to be executed
     * on return of rpc result in onResponse or onError respectively based on it is normal return or exception return.
     * <p>
     * There's something that needs to pay attention on legacy synchronous style filer refactor, the thing is, try to move logics
     * previously defined in the 'finally block' to both onResponse and onError.
     */
    interface Listener {

        /**
         * 处理响应。
         *
         * This method will only be called on successful remote rpc execution, that means, the service in on remote received
         * the request and the result (normal or exceptional) returned successfully.
         *
         * @param appResponse, the rpc call result, it can represent both normal result and exceptional result
         * @param invoker,     context
         * @param invocation,  context
         */
        void onResponse(Result appResponse, Invoker<?> invoker, Invocation invocation);

        /**
         * 处理错误。
         *
         * This method will be called on detection of framework exceptions, for example, TimeoutException, NetworkException
         * Exception raised in Filters, etc.
         *
         * @param t,          framework exception
         * @param invoker,    context
         * @param invocation, context
         */
        void onError(Throwable t, Invoker<?> invoker, Invocation invocation);
    }
}
