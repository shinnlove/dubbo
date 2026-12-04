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

import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.InvokerListener}。
 */
@Deprecated
public interface InvokerListener extends org.apache.dubbo.rpc.InvokerListener {

    /**
     * 实现 {@code referred} 时以调用器为输入。
     *
     * @param invoker 调用器
     */
    void referred(com.alibaba.dubbo.rpc.Invoker<?> invoker) throws com.alibaba.dubbo.rpc.RpcException;

    /**
     * 实现 {@code destroyed} 时以调用器为输入。
     *
     * @param invoker 调用器
     */
    void destroyed(com.alibaba.dubbo.rpc.Invoker<?> invoker);

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.referred(new com.alibaba.dubbo.rpc.Invoker.CompatibleInvoker<>(invoker))}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.InvokerListener#referred
     */
    @Override
    default void referred(Invoker<?> invoker) throws RpcException {
        this.referred(new com.alibaba.dubbo.rpc.Invoker.CompatibleInvoker<>(invoker));
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.destroyed(new com.alibaba.dubbo.rpc.Invoker.CompatibleInvoker<>(invoker))}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.InvokerListener#destroyed
     */
    @Override
    default void destroyed(Invoker<?> invoker) {
        this.destroyed(new com.alibaba.dubbo.rpc.Invoker.CompatibleInvoker<>(invoker));
    }
}
