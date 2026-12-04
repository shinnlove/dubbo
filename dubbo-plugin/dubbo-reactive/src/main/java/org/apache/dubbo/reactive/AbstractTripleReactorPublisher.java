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
import org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

/**
 * org.apache.dubbo.reactive中的 {@code AbstractTripleReactorPublisher}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver} 的约定。
 * 主要处理入口为 {@code startRequest}。
 *
 * The middle layer between {@link CallStreamObserver} and Reactive API. <p>
 * 1. passing the data received by CallStreamObserver to Reactive consumer <br>
 * 2. passing the request of Reactive API to CallStreamObserver
 */
public abstract class AbstractTripleReactorPublisher<T> extends CancelableStreamObserver<T>
        implements Publisher<T>, Subscription {

    private boolean canRequest;

    private long requested;

    // weather publisher has been subscribed
    private final AtomicBoolean SUBSCRIBED = new AtomicBoolean();

    /** 在 {@link #onNext} 中通过 {@code onNext} 访问的 {@code Subscriber}。 */
    private volatile Subscriber<? super T> downstream;

    /** 订阅。 */
    protected volatile CallStreamObserver<?> subscription;

    private final AtomicBoolean HAS_SUBSCRIPTION = new AtomicBoolean();

    // cancel status
    /** 由 {@link #cancel} 更新，{@link #isCancelled} 读取。 */
    private volatile boolean isCancelled;

    // complete status
    /** 由 {@link #onError} 更新的状态。 */
    private volatile boolean isDone;

    // to help bind TripleSubscriber
    private volatile Consumer<CallStreamObserver<?>> onSubscribe;

    private volatile Runnable shutdownHook;

    private final AtomicBoolean CALLED_SHUT_DOWN_HOOK = new AtomicBoolean();

    public AbstractTripleReactorPublisher() {}

    /**
     * 构造时保存{@code onSubscribe}、{@code shutdownHook}。
     */
    public AbstractTripleReactorPublisher(Consumer<CallStreamObserver<?>> onSubscribe, Runnable shutdownHook) {
        this.onSubscribe = onSubscribe;
        this.shutdownHook = shutdownHook;
    }

    /**
     * 处理订阅。相关处理委托给 {@code subscription.setOnReadyHandler}。
     *
     * @param subscription 订阅
     */
    protected void onSubscribe(final CallStreamObserver<?> subscription) {
        if (subscription != null && this.subscription == null && HAS_SUBSCRIPTION.compareAndSet(false, true)) {
            this.subscription = subscription;
            subscription.disableAutoFlowControl();

            // Set up onReadyHandler to trigger onSubscribe callback when stream becomes ready.
            // This is called AFTER call.start() via InitOnReadyQueueCommand, ensuring the stream
            // is created before any data is sent
            // is triggered by onReady, not by onStart (which requires server headers).
            if (onSubscribe != null) {
                subscription.setOnReadyHandler(() -> {
                    // Only execute the callback once (on first onReady)
                    Consumer<CallStreamObserver<?>> callback = onSubscribe;
                    if (callback != null && subscription.isReady()) {
                        onSubscribe = null; // Clear to prevent re-execution
                        callback.accept(subscription);
                    }
                });
            }
            return;
        }

        throw new IllegalStateException(getClass().getSimpleName() + " supports only a single subscription");
    }

    /**
     * 处理下一项。{@code isDone || isCancelled} 成立时直接结束处理。
     *
     * @param data 数据
     * @see org.apache.dubbo.common.stream.StreamObserver#onNext
     */
    @Override
    public void onNext(T data) {
        if (isDone || isCancelled) {
            return;
        }
        downstream.onNext(data);
    }

    /**
     * 处理错误。{@code isDone || isCancelled} 成立时直接结束处理。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.common.stream.StreamObserver#onError
     */
    @Override
    public void onError(Throwable throwable) {
        if (isDone || isCancelled) {
            return;
        }
        isDone = true;
        downstream.onError(throwable);
        doPostShutdown();
    }

    /**
     * 处理完成状态。{@code isDone || isCancelled} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.stream.StreamObserver#onCompleted
     */
    @Override
    public void onCompleted() {
        if (isDone || isCancelled) {
            return;
        }
        isDone = true;
        downstream.onComplete();
        doPostShutdown();
    }

    /**
     * 相关处理委托给 {@code CALLED_SHUT_DOWN_HOOK.compareAndSet}。
     */
    private void doPostShutdown() {
        Runnable r = shutdownHook;
        // CAS to confirm shutdownHook will be run only once.
        if (r != null && CALLED_SHUT_DOWN_HOOK.compareAndSet(false, true)) {
            shutdownHook = null;
            r.run();
        }
    }

    /**
     * {@code subscriber}为空时抛出 {@code NullPointerException}。
     * 相关处理委托给 {@code SUBSCRIBED.compareAndSet}。
     */
    @Override
    public void subscribe(Subscriber<? super T> subscriber) {
        if (subscriber == null) {
            throw new NullPointerException();
        }

        if (SUBSCRIBED.compareAndSet(false, true)) {
            subscriber.onSubscribe(this);
            this.downstream = subscriber;
            if (isCancelled) {
                this.downstream = null;
            }
        }
    }

    /**
     * 相关处理委托给 {@code subscription.request}。
     */
    @Override
    public void request(long l) {
        synchronized (this) {
            if (SUBSCRIBED.get() && canRequest) {
                subscription.request(l >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) l);
            } else {
                requested += l;
            }
        }
    }

    /**
     * 启动请求。相关处理委托给 {@code subscription.request}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver#startRequest
     */
    @Override
    public void startRequest() {
        synchronized (this) {
            if (!canRequest) {
                canRequest = true;
                // Request buffered messages from the server.
                // Note: onSubscribe callback is now triggered by onReadyHandler (set in onSubscribe()),
                // not here, because onReady is triggered earlier than onStart.
                long count = requested;
                subscription.request(count >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) count);
            }
        }
    }

    /**
     * {@code isCancelled} 成立时直接结束处理。内部调用 {@link #doPostShutdown}。
     */
    @Override
    public void cancel() {
        if (isCancelled) {
            return;
        }
        isCancelled = true;
        doPostShutdown();
    }

    /**
     * 返回字段 {@code isCancelled}。
     *
     * @return 条件是否成立
     */
    public boolean isCancelled() {
        return isCancelled;
    }
}
