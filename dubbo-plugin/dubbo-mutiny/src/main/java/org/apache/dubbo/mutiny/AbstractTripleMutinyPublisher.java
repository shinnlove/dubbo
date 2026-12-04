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
package org.apache.dubbo.mutiny;

import org.apache.dubbo.common.stream.CallStreamObserver;
import org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver;

import java.util.concurrent.Flow;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * org.apache.dubbo.mutiny中的 {@code AbstractTripleMutinyPublisher}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver} 的约定。
 * 主要处理入口为 {@code startRequest}。
 *
 * The middle layer between {@link org.apache.dubbo.common.stream.CallStreamObserver} and Mutiny API. <p>
 * 1. passing the data received by CallStreamObserver to Mutiny consumer <br>
 * 2. passing the request of Mutiny API to CallStreamObserver
 */
public abstract class AbstractTripleMutinyPublisher<T> extends CancelableStreamObserver<T>
        implements Flow.Publisher<T>, Flow.Subscription {

    private boolean canRequest;

    private long requested;

    // whether publisher has been subscribed
    /** 已订阅。 */
    private final AtomicBoolean subscribed = new AtomicBoolean();

    /** 在 {@link #onNext} 中通过 {@code onNext} 访问的 {@code Flow.Subscriber}。 */
    private volatile Flow.Subscriber<? super T> downstream;

    /** 订阅。 */
    protected volatile CallStreamObserver<?> subscription;

    /** 由 {@link #onSubscribe} 原子更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean hasSub = new AtomicBoolean();

    // cancel status
    /** 保存 {@link #isCancelled} 返回的值。 */
    private volatile boolean cancelled;

    // complete status
    /** 由 {@link #onError} 更新的状态。 */
    private volatile boolean done;

    // to help bind TripleSubscriber
    /** 在 {@link #onSubscribe} 中通过 {@code accept} 访问的 {@code Consumer}。 */
    private volatile Consumer<CallStreamObserver<?>> onSubscribe;

    private volatile Runnable shutdownHook;

    /** 由 {@link #doShutdown} 原子更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean calledShutdown = new AtomicBoolean();

    public AbstractTripleMutinyPublisher() {}

    /**
     * 构造时保存{@code onSubscribe}、{@code shutdownHook}。
     */
    public AbstractTripleMutinyPublisher(Consumer<CallStreamObserver<?>> onSubscribe, Runnable shutdownHook) {
        this.onSubscribe = onSubscribe;
        this.shutdownHook = shutdownHook;
    }

    /**
     * 处理订阅。相关处理委托给 {@code hasSub.compareAndSet}。
     *
     * @param subscription 订阅
     */
    protected void onSubscribe(CallStreamObserver<?> subscription) {
        if (subscription != null && this.subscription == null && hasSub.compareAndSet(false, true)) {
            this.subscription = subscription;
            subscription.disableAutoFlowControl();
            if (onSubscribe != null) {
                onSubscribe.accept(subscription);
            }
            return;
        }
        throw new IllegalStateException(getClass().getSimpleName() + " supports only a single subscription");
    }

    /**
     * {@code s}为空时抛出 {@code NullPointerException}。
     * 相关处理委托给 {@code subscribed.compareAndSet}。
     */
    @Override
    public void subscribe(Flow.Subscriber<? super T> s) {
        if (s == null) {
            throw new NullPointerException();
        }
        if (subscribed.compareAndSet(false, true)) {
            this.downstream = s;
            s.onSubscribe(this);
            if (cancelled) this.downstream = null;
        }
    }

    /**
     * 相关处理委托给 {@code subscription.request}。
     */
    @Override
    public void request(long n) {
        synchronized (this) {
            if (subscribed.get() && canRequest) {
                subscription.request(n >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) n);
            } else {
                requested += n;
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
                long n = requested;
                subscription.request(n >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) n);
            }
        }
    }

    /**
     * 内部调用 {@link #doShutdown}。
     */
    @Override
    public void cancel() {
        if (!cancelled) {
            cancelled = true;
            doShutdown();
        }
    }

    /**
     * 处理下一项。{@code done || cancelled} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.stream.StreamObserver#onNext
     */
    @Override
    public void onNext(T item) {
        if (done || cancelled) {
            return;
        }
        downstream.onNext(item);
    }

    /**
     * 处理错误。{@code done || cancelled} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.stream.StreamObserver#onError
     */
    @Override
    public void onError(Throwable t) {
        if (done || cancelled) {
            return;
        }
        done = true;
        downstream.onError(t);
        doShutdown();
    }

    /**
     * 处理完成状态。{@code done || cancelled} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.stream.StreamObserver#onCompleted
     */
    @Override
    public void onCompleted() {
        if (done || cancelled) {
            return;
        }
        done = true;
        downstream.onComplete();
        doShutdown();
    }

    /**
     * 相关处理委托给 {@code calledShutdown.compareAndSet}。
     */
    private void doShutdown() {
        Runnable r = shutdownHook;
        // CAS to confirm shutdownHook will be run only once.
        if (r != null && calledShutdown.compareAndSet(false, true)) {
            shutdownHook = null;
            r.run();
        }
    }

    /**
     * 返回字段 {@code cancelled}。
     *
     * @return 条件是否成立
     */
    public boolean isCancelled() {
        return cancelled;
    }
}
