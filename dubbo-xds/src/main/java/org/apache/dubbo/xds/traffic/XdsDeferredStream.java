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
package org.apache.dubbo.xds.traffic;

import org.apache.dubbo.common.stream.ClientCallStreamObserver;
import org.apache.dubbo.common.stream.ClientResponseObserver;
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.rpc.CancellationContext;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver;
import org.apache.dubbo.rpc.protocol.tri.RequestMetadata;
import org.apache.dubbo.rpc.protocol.tri.call.ClientCall;
import org.apache.dubbo.rpc.protocol.tri.observer.ClientCallToObserverAdapter;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * xDS 配置与流量管理中的 {@code XdsDeferredStream}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver} 的约定。
 * 主要处理入口为 {@code startRequest}。
 *
 * Streaming API available before fault delay ends, with bounded pending writes and unchanged Triple callbacks.
 */
final class XdsDeferredStream extends CancelableStreamObserver<Object>
        implements ClientResponseObserver<Object, Object> {
    /** 响应。 */
    private final StreamObserver<Object> response;

    /** 由 {@link #onError} 取消任务的取消信号上下文。 */
    private final CancellationContext lifecycle;

    /** 由 {@link #startRequest} 查询的{@code AtomicBoolean}。 */
    private final AtomicBoolean terminal = new AtomicBoolean();

    /** 由 {@link #onError} 关闭的{@code Bridge}。 */
    private final Bridge bridge = new Bridge();

    /** 写入器。 */
    final ClientCallToObserverAdapter<Object> writer = new ClientCallToObserverAdapter<>(bridge, true);

    /**
     * 构造时保存{@code lifecycle}。
     *
     * @param response 响应
     */
    @SuppressWarnings("unchecked")
    XdsDeferredStream(StreamObserver<?> response, CancellationContext lifecycle) {
        this.response = (StreamObserver<Object>) response;
        this.lifecycle = lifecycle;
    }

    @SuppressWarnings("unchecked")
    synchronized void prepare() {
        if (response instanceof CancelableStreamObserver) {
            ((CancelableStreamObserver<Object>) response).setCancellationContext(lifecycle);
        }
        if (response instanceof ClientResponseObserver) {
            ((ClientResponseObserver<Object, Object>) response).beforeStart(writer);
        } else if (response instanceof CancelableStreamObserver) {
            ((CancelableStreamObserver<Object>) response).beforeStart(writer);
        }
    }

    /**
     * 在执行前处理启动。相关处理委托给 {@code actual.setOnReadyHandler}。
     *
     * @param actual 实际值
     * @see org.apache.dubbo.common.stream.ClientResponseObserver#beforeStart
     */
    @Override
    public void beforeStart(ClientCallStreamObserver<Object> actual) {
        bridge.bind(actual);
        actual.setOnReadyHandler(() -> {
            bridge.activate();
            Runnable handler = writer.getOnReadyHandler();
            if (!terminal.get() && handler != null) handler.run();
        });
    }

    /**
     * 启动请求。相关处理委托给 {@code bridge.activate}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver#startRequest
     */
    @Override
    public void startRequest() {
        bridge.activate();
        if (!terminal.get() && response instanceof CancelableStreamObserver) {
            ((CancelableStreamObserver<?>) response).startRequest();
        }
    }

    /**
     * 处理下一项。相关处理委托给 {@code response.onNext}。
     *
     * @param value 值
     * @see org.apache.dubbo.common.stream.StreamObserver#onNext
     */
    @Override
    public synchronized void onNext(Object value) {
        if (!terminal.get()) response.onNext(value);
    }

    /**
     * 处理错误。执行期间关闭 {@code bridge}。
     *
     * @param error 错误
     * @see org.apache.dubbo.common.stream.StreamObserver#onError
     */
    @Override
    public synchronized void onError(Throwable error) {
        if (terminal.compareAndSet(false, true)) {
            bridge.close();
            try {
                response.onError(error);
            } finally {
                lifecycle.cancel(error);
            }
        }
    }

    /**
     * 处理完成状态。执行期间关闭 {@code bridge}。
     *
     * @see org.apache.dubbo.common.stream.StreamObserver#onCompleted
     */
    @Override
    public synchronized void onCompleted() {
        if (terminal.compareAndSet(false, true)) {
            bridge.close();
            try {
                response.onCompleted();
            } finally {
                lifecycle.cancel(null);
            }
        }
    }

    /**
     * xDS 配置与流量管理中的 {@code Bridge}。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.call.ClientCall} 的约定。
     * 主要处理入口为 {@code start}。
     */
    private final class Bridge implements ClientCall {
        /** 由 {@link #close} 清空的{@code Deque<Consumer<ClientCallStreamObserver<Object>>>}。 */
        private final Deque<Consumer<ClientCallStreamObserver<Object>>> pending = new ArrayDeque<>();

        /** 实际值。由 {@link #bind} 更新的状态。 */
        private ClientCallStreamObserver<Object> actual;

        /** 已启动。由 {@link #activate} 更新的状态。 */
        private boolean started;

        /** 关闭标志。由 {@link #close} 更新的状态。 */
        private boolean closed;

        /** 由 {@link #setAutoRequestWithInitial} 更新，{@link #isAutoRequest} 读取。 */
        private boolean auto = true;

        /** 初始。由 {@link #setAutoRequestWithInitial} 更新的状态。 */
        private Integer initial;

        /** 由 {@link #setCompression} 更新的状态。 */
        private String compression;

        /**
         * 相关处理委托给 {@code delegate.setCompression}。
         *
         * @param delegate 委托对象
         */
        synchronized void bind(ClientCallStreamObserver<Object> delegate) {
            if (closed || lifecycle.isCancelled()) {
                delegate.onError(TriRpcStatus.CANCELLED.asException());
                return;
            }
            actual = delegate;
            if (compression != null) delegate.setCompression(compression);
            if (initial != null) delegate.disableAutoRequestWithInitial(initial);
            else if (!auto) delegate.disableAutoFlowControl();
        }

        /**
         * {@code closed || actual == null || started} 成立时直接结束处理。
         * 相关处理委托给 {@code pending.removeFirst}。
         */
        synchronized void activate() {
            if (closed || actual == null || started) return;
            started = true;
            while (!pending.isEmpty() && !closed) pending.removeFirst().accept(actual);
        }

        /**
         * 执行期间清空 {@code pending}。
         */
        synchronized void close() {
            closed = true;
            pending.clear();
            actual = null;
        }

        /**
         * {@code closed} 成立时抛出 {@code IllegalStateException}。
         * 内部调用 {@link #cancelByLocal}。
         *
         * @param action 操作
         */
        private synchronized void operation(Consumer<ClientCallStreamObserver<Object>> action) {
            if (closed) throw new IllegalStateException("Deferred Triple stream has terminated");
            if (started) {
                action.accept(actual);
                return;
            }
            if (pending.size() >= 128) {
                cancelByLocal(TriRpcStatus.fromCode(TriRpcStatus.Code.RESOURCE_EXHAUSTED)
                        .withDescription("Fault-delayed stream pending operation limit reached")
                        .asException());
                return;
            }
            pending.addLast(action);
        }

        /**
         * 检查当前状态。
         * 判定条件为 {@code !closed && started && actual != null && actual.isReady()}。
         *
         * @return 条件是否成立
         */
        public synchronized boolean isReady() {
            return !closed && started && actual != null && actual.isReady();
        }

        /**
         * 内部调用 {@link #close}。
         *
         * @param error 错误
         */
        public void cancelByLocal(Throwable error) {
            ClientCallStreamObserver<Object> delegate;
            synchronized (this) {
                delegate = actual;
                close();
            }
            lifecycle.cancel(error == null ? TriRpcStatus.CANCELLED.asException() : error);
            if (delegate != null) delegate.onError(error == null ? TriRpcStatus.CANCELLED.asException() : error);
        }

        /**
         * {@code count <= 0} 成立时抛出 {@code IllegalArgumentException}。
         * 内部调用 {@link #operation}。
         *
         * @param count 数量
         */
        public void request(int count) {
            if (count <= 0) throw new IllegalArgumentException("Request count must be positive");
            operation(delegate -> delegate.request(count));
        }

        /**
         * 发送消息。具体调用 {@code operation(delegate -> delegate.onNext(value))}。
         *
         * @param value 值
         */
        public void sendMessage(Object value) {
            operation(delegate -> delegate.onNext(value));
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code operation(ClientCallStreamObserver::onCompleted)}。
         */
        public void halfClose() {
            operation(ClientCallStreamObserver::onCompleted);
        }

        /**
         * 返回字段 {@code auto}。
         *
         * @return 条件是否成立
         */
        public synchronized boolean isAutoRequest() {
            return auto;
        }

        /**
         * {@code count < 0} 成立时抛出 {@code IllegalArgumentException}。
         * 相关处理委托给 {@code actual.disableAutoRequestWithInitial}。
         *
         * @param count 数量
         */
        public synchronized void setAutoRequestWithInitial(int count) {
            if (count < 0) throw new IllegalArgumentException("Initial request count must be non-negative");
            auto = false;
            initial = count;
            if (actual != null) actual.disableAutoRequestWithInitial(count);
        }

        /**
         * 相关处理委托给 {@code actual.disableAutoFlowControl}。
         *
         * @param enabled 启用标志
         */
        public synchronized void setAutoRequest(boolean enabled) {
            auto = enabled;
            initial = null;
            if (actual != null && !enabled) actual.disableAutoFlowControl();
        }

        /**
         * 将 {@code value} 保存到字段 {@code compression}。
         *
         * @param value 值
         */
        public synchronized void setCompression(String value) {
            compression = value;
            if (actual != null) actual.setCompression(value);
        }

        public void start(RequestMetadata metadata, Listener listener) {
            throw new UnsupportedOperationException("Deferred stream is bound by Triple beforeStart");
        }
    }
}
