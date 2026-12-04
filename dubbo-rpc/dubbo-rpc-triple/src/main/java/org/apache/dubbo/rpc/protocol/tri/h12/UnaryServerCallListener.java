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

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcInvocation;

/**
 * Triple 协议调用中的监听器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerCallListener} 的约定。
 */
public class UnaryServerCallListener extends AbstractServerCallListener {

    /**
     * 将 {@code invocation, invoker, responseObserver} 传给父类构造器。
     *
     * @param invocation 本次调用描述
     * @param invoker 调用器
     */
    public UnaryServerCallListener(
            RpcInvocation invocation, Invoker<?> invoker, StreamObserver<Object> responseObserver) {
        super(invocation, invoker, responseObserver);
    }

    /**
     * 相关处理委托给 {@code responseObserver.onNext}。
     *
     * @param value 值
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerCallListener#onReturn
     */
    @Override
    public void onReturn(Object value) {
        responseObserver.onNext(value);
        responseObserver.onCompleted();
    }

    /**
     * 处理消息。相关处理委托给 {@code invocation.setArguments}。
     *
     * @param message 消息
     * @see org.apache.dubbo.rpc.protocol.tri.h12.ServerCallListener#onMessage
     */
    @Override
    public void onMessage(Object message) {
        if (message instanceof Object[]) {
            invocation.setArguments((Object[]) message);
        } else {
            invocation.setArguments(new Object[] {message});
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param code 代码
     * @see org.apache.dubbo.rpc.protocol.tri.h12.ServerCallListener#onCancel
     */
    @Override
    public void onCancel(long code) {}

    /**
     * 将处理委托给下层对象。具体调用 {@code invoke()}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.ServerCallListener#onComplete
     */
    @Override
    public void onComplete() {
        invoke();
    }
}
