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
package org.apache.dubbo.rpc.protocol.tri.call;

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.protocol.tri.observer.ClientCallToObserverAdapter;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Triple 协议调用中的适配器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener} 的约定。
 *
 * Adapts a response StreamObserver to a ClientCall.Listener.
 *
 * <p>This follows gRPC's StreamObserverToCallListenerAdapter pattern where
 * the listener holds a reference to the request adapter (ClientCallToObserverAdapter)
 * to access the onReadyHandler.
 */
public class ObserverToClientCallListenerAdapter implements ClientCall.Listener {

    /** 委托对象。 */
    private final StreamObserver<Object> delegate;

    /** 由 {@link #onStart} 更新的状态。 */
    private ClientCall call;

    /** 由 {@link #setOnStartConsumer} 更新的状态。 */
    private Consumer<ClientCall> onStartConsumer = clientCall -> {};

    /** 请求适配器。由 {@link #setRequestAdapter} 更新的状态。 */
    private ClientCallToObserverAdapter<?> requestAdapter;

    /**
     * 构造时保存委托对象。
     *
     * @param delegate 委托对象
     */
    public ObserverToClientCallListenerAdapter(StreamObserver<Object> delegate) {
        this.delegate = delegate;
    }

    /**
     * 将 {@code onStartConsumer} 保存到字段 {@code onStartConsumer}。
     */
    public void setOnStartConsumer(Consumer<ClientCall> onStartConsumer) {
        this.onStartConsumer = onStartConsumer;
    }

    /**
     * 设置请求适配器。
     *
     * Set the request adapter to access onReadyHandler.
     *
     * @param requestAdapter 请求适配器
     */
    public void setRequestAdapter(ClientCallToObserverAdapter<?> requestAdapter) {
        this.requestAdapter = requestAdapter;
    }

    /**
     * 处理消息。相关处理委托给 {@code delegate.onNext}。
     *
     * @param message 消息
     * @param actualContentLength 实际值内容长度
     * @see org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener#onMessage
     */
    @Override
    public void onMessage(Object message, int actualContentLength) {
        delegate.onNext(message);
        if (call.isAutoRequest()) {
            call.request(1);
        }
    }

    /**
     * 处理关闭。相关处理委托给 {@code status.isOk}。
     *
     * @param status 状态
     * @see org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener#onClose
     */
    @Override
    public void onClose(TriRpcStatus status, Map<String, Object> trailers, boolean isReturnTriException) {
        if (status.isOk()) {
            delegate.onCompleted();
        } else {
            delegate.onError(status.asException());
        }
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener#streamingResponse
     */
    @Override
    public boolean streamingResponse() {
        return true;
    }

    /**
     * 将 {@code call} 保存到字段 {@code call}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener#onStart
     */
    @Override
    public void onStart(ClientCall call) {
        this.call = call;
        onStartConsumer.accept(call);
    }

    /**
     * 请求适配器为空时直接结束处理。相关处理委托给 {@code requestAdapter.getOnReadyHandler}。
     *
     * Called when the stream becomes ready for writing.
     *
     * @see org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener#onReady
     */
    @Override
    public void onReady() {
        if (requestAdapter == null) {
            return;
        }
        Runnable handler = requestAdapter.getOnReadyHandler();
        if (handler == null) {
            return;
        }
        handler.run();
    }
}
