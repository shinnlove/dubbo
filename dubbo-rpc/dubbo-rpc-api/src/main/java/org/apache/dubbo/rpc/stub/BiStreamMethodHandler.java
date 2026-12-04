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
import java.util.function.Function;

/**
 * RPC 调用中的处理器。承接 {@link org.apache.dubbo.rpc.stub.StubMethodHandler} 的约定。
 */
public class BiStreamMethodHandler<T, R> implements StubMethodHandler<T, R> {
    /** 在 {@link #invoke} 中通过 {@code apply} 访问的 {@code Function}。 */
    private final Function<StreamObserver<R>, StreamObserver<T>> func;

    /**
     * 构造时保存{@code func}。
     */
    public BiStreamMethodHandler(Function<StreamObserver<R>, StreamObserver<T>> func) {
        this.func = func;
    }

    /**
     * 相关处理委托给 {@code CompletableFuture.completedFuture}。
     *
     * @param arguments 实参数组
     * @see org.apache.dubbo.rpc.stub.StubMethodHandler#invoke
     */
    @Override
    public CompletableFuture<StreamObserver<T>> invoke(Object[] arguments) {
        StreamObserver<R> responseObserver = (StreamObserver<R>) arguments[0];
        StreamObserver<T> requestObserver = func.apply(responseObserver);
        return CompletableFuture.completedFuture(requestObserver);
    }
}
