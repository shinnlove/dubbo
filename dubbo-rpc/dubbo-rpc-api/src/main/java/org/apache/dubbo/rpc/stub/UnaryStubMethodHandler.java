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
package org.apache.dubbo.rpc.stub;

import org.apache.dubbo.common.stream.StreamObserver;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

/**
 * RPC 调用中的处理器。承接 {@link org.apache.dubbo.rpc.stub.StubMethodHandler} 的约定。
 */
public class UnaryStubMethodHandler<T, R> implements StubMethodHandler<T, R> {
    /** 在 {@link #invoke} 中通过 {@code accept} 访问的 {@code BiConsumer}。 */
    private final BiConsumer<T, StreamObserver<R>> func;

    /**
     * 构造时保存{@code func}。
     */
    public UnaryStubMethodHandler(BiConsumer<T, StreamObserver<R>> func) {
        this.func = func;
    }

    /**
     * 通过 {@code future} 将等待结果以异常结束。
     *
     * @param arguments 实参数组
     * @see org.apache.dubbo.rpc.stub.StubMethodHandler#invoke
     */
    @Override
    public CompletableFuture<R> invoke(Object[] arguments) {
        T request = (T) arguments[0];
        CompletableFuture<R> future = new CompletableFuture<>();
        StreamObserver<R> responseObserver = new FutureToObserverAdaptor<>(future);
        try {
            func.accept(request, responseObserver);
        } catch (Throwable e) {
            future.completeExceptionally(e);
        }
        return future;
    }
}
