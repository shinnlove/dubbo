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
import org.apache.dubbo.remoting.http12.FlowControlStreamObserver;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcInvocation;

/**
 * Triple 协议调用中的监听器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerCallListener} 的约定。
 */
public class BiStreamServerCallListener extends AbstractServerCallListener {

    /** 由 {@link #onReturn} 更新的状态。 */
    private StreamObserver<Object> requestObserver;

    /**
     * 使用本次调用描述、调用器、{@code responseObserver} 创建 {@code BiStreamServerCallListener}。
     *
     * @param invocation 本次调用描述
     * @param invoker 调用器
     */
    public BiStreamServerCallListener(
            RpcInvocation invocation, Invoker<?> invoker, FlowControlStreamObserver<Object> responseObserver) {
        super(invocation, invoker, responseObserver);
        invocation.setArguments(new Object[] {responseObserver});
        invoke();
    }

    /**
     * 将 {@code (StreamObserver<Object>) value} 保存到字段 {@code requestObserver}。
     *
     * @param value 值
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerCallListener#onReturn
     */
    @Override
    @SuppressWarnings("unchecked")
    public void onReturn(Object value) {
        requestObserver = (StreamObserver<Object>) value;
    }

    /**
     * 处理消息。相关处理委托给 {@code requestObserver.onNext}。
     *
     * @param message 消息
     * @see org.apache.dubbo.rpc.protocol.tri.h12.ServerCallListener#onMessage
     */
    @Override
    public void onMessage(Object message) {
        if (message instanceof Object[]) {
            message = ((Object[]) message)[0];
        }
        requestObserver.onNext(message);
        if (((FlowControlStreamObserver<Object>) responseObserver).isAutoRequestN()) {
            ((FlowControlStreamObserver<Object>) responseObserver).request(1);
        }
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code requestObserver.onError(new HttpStatusException((int) code))}。
     *
     * @param code 代码
     * @see org.apache.dubbo.rpc.protocol.tri.h12.ServerCallListener#onCancel
     */
    @Override
    public void onCancel(long code) {
        requestObserver.onError(new HttpStatusException((int) code));
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code requestObserver.onCompleted()}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.ServerCallListener#onComplete
     */
    @Override
    public void onComplete() {
        requestObserver.onCompleted();
    }
}
