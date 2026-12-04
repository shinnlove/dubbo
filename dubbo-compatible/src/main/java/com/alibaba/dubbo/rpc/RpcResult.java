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

import org.apache.dubbo.rpc.AppResponse;

/**
 * RPC 调用中的 {@code RpcResult}。
 * 承接 {@link org.apache.dubbo.rpc.AppResponse} 的约定。
 */
@Deprecated
public class RpcResult extends AppResponse implements com.alibaba.dubbo.rpc.Result {

    public RpcResult() {}

    /**
     * 将 {@code result} 传给父类构造器。
     *
     * @param result 结果
     */
    public RpcResult(Object result) {
        super(result);
    }

    /**
     * 将 {@code exception} 传给父类构造器。
     *
     * @param exception 异常
     */
    public RpcResult(Throwable exception) {
        super(exception);
    }
}
