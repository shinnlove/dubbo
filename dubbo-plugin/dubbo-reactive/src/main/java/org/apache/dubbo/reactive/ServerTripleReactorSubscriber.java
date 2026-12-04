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
package org.apache.dubbo.reactive;

import org.apache.dubbo.common.stream.CallStreamObserver;
import org.apache.dubbo.rpc.CancellationContext;
import org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * org.apache.dubbo.reactive中的 {@code ServerTripleReactorSubscriber}。
 * 承接 {@link org.apache.dubbo.reactive.AbstractTripleReactorSubscriber} 的约定。
 *
 * The Subscriber in server to passing the data produced by user publisher to responseStream.
 */
public class ServerTripleReactorSubscriber<T> extends AbstractTripleReactorSubscriber<T> {

    /**
     * 保存 {@link #getExecutionFuture} 返回的值。
     *
     * The execution future of the current task, in order to be returned to stubInvoker
     */
    private final CompletableFuture<List<T>> executionFuture = new CompletableFuture<>();

    /**
     * 由 {@link #onNext} 添加元素的{@code List<T>}。
     *
     * The result elements collected by the current task.
     * This class is a flux subscriber, which usually means there will be multiple elements, so it is declared as a list type.
     */
    private final List<T> collectedData = new ArrayList<>();

    public ServerTripleReactorSubscriber() {}

    /**
     * 使用{@code streamObserver} 创建 {@code ServerTripleReactorSubscriber}。
     */
    public ServerTripleReactorSubscriber(CallStreamObserver<T> streamObserver) {
        this.downstream = streamObserver;
    }

    /**
     * 通过 {@code super} 登记订阅。
     *
     * @see org.apache.dubbo.reactive.AbstractTripleReactorSubscriber#subscribe
     */
    @Override
    public void subscribe(CallStreamObserver<T> downstream) {
        super.subscribe(downstream);
        if (downstream instanceof CancelableStreamObserver) {
            CancelableStreamObserver<?> observer = (CancelableStreamObserver<?>) downstream;
            final CancellationContext context;
            if (observer.getCancellationContext() == null) {
                context = new CancellationContext();
                observer.setCancellationContext(context);
            } else {
                context = observer.getCancellationContext();
            }
            context.addListener(ctx -> super.cancel());
        }
    }

    /**
     * 处理下一项。通过 {@code collectedData} 追加条目。
     *
     * @see org.apache.dubbo.reactive.AbstractTripleReactorSubscriber#onNext
     */
    @Override
    public void onNext(T t) {
        super.onNext(t);
        collectedData.add(t);
    }

    /**
     * 处理错误。通过 {@code executionFuture} 将等待结果以异常结束。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.reactive.AbstractTripleReactorSubscriber#onError
     */
    @Override
    public void onError(Throwable throwable) {
        super.onError(throwable);
        executionFuture.completeExceptionally(throwable);
    }

    /**
     * 通过 {@code executionFuture} 完成等待结果。
     *
     * @see org.apache.dubbo.reactive.AbstractTripleReactorSubscriber#onComplete
     */
    @Override
    public void onComplete() {
        super.onComplete();
        executionFuture.complete(this.collectedData);
    }

    /**
     * 返回字段 {@code executionFuture}。
     *
     * @return 表示后续完成结果的 Future
     */
    public CompletableFuture<List<T>> getExecutionFuture() {
        return executionFuture;
    }
}
