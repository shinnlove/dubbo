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
package org.apache.dubbo.rpc.protocol.tri.observer;

import org.apache.dubbo.common.stream.ClientCallStreamObserver;
import org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver;
import org.apache.dubbo.rpc.protocol.tri.ClientStreamObserver;
import org.apache.dubbo.rpc.protocol.tri.call.ClientCall;

/**
 * Triple 协议调用中的适配器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver} 的约定。
 */
public class ClientCallToObserverAdapter<T> extends CancelableStreamObserver<T>
        implements ClientStreamObserver<T>, ClientCallStreamObserver<T> {

    /** 在 {@link #isAutoRequestEnabled} 中通过 {@code isAutoRequest} 访问的 {@code ClientCall}。 */
    private final ClientCall call;

    private final boolean streamingResponse;

    /** 由 {@link #onError} 更新的状态。 */
    private boolean terminated;

    /** 由 {@link #setOnReadyHandler} 更新，{@link #getOnReadyHandler} 读取。 */
    private Runnable onReadyHandler;

    /**
     * 构造时保存{@code call}、{@code streamingResponse}。
     */
    public ClientCallToObserverAdapter(ClientCall call, boolean streamingResponse) {
        this.call = call;
        this.streamingResponse = streamingResponse;
    }

    /**
     * 检查当前状态。判定条件为 {@code call.isAutoRequest()}。
     *
     * @return 条件是否成立
     */
    public boolean isAutoRequestEnabled() {
        return call.isAutoRequest();
    }

    /**
     * 处理下一项。{@code terminated} 成立时抛出 {@code IllegalStateException}。
     *
     * @param data 数据
     * @see org.apache.dubbo.common.stream.StreamObserver#onNext
     */
    @Override
    public void onNext(Object data) {
        if (terminated) {
            throw new IllegalStateException("Stream observer has been terminated, no more data is allowed");
        }
        call.sendMessage(data);
    }

    /**
     * 将 {@code true} 保存到字段 {@code terminated}。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.common.stream.StreamObserver#onError
     */
    @Override
    public void onError(Throwable throwable) {
        call.cancelByLocal(throwable);
        this.terminated = true;
    }

    /**
     * 处理完成状态。{@code terminated} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.stream.StreamObserver#onCompleted
     */
    @Override
    public void onCompleted() {
        if (terminated) {
            return;
        }
        call.halfClose();
        this.terminated = true;
    }

    /**
     * 将 {@code true} 保存到字段 {@code terminated}。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.rpc.protocol.tri.CancelableStreamObserver#cancel
     */
    @Override
    public void cancel(Throwable throwable) {
        call.cancelByLocal(throwable);
        this.terminated = true;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code call.setCompression(compression)}。
     *
     * @see org.apache.dubbo.common.stream.CallStreamObserver#setCompression
     */
    @Override
    public void setCompression(String compression) {
        call.setCompression(compression);
    }

    /**
     * 检查当前状态。判定条件为 {@code call.isReady()}。
     *
     * @see org.apache.dubbo.common.stream.CallStreamObserver#isReady
     */
    @Override
    public boolean isReady() {
        return call.isReady();
    }

    /**
     * 将 {@code onReadyHandler} 保存到字段 {@code onReadyHandler}。
     *
     * @see org.apache.dubbo.common.stream.CallStreamObserver#setOnReadyHandler
     */
    @Override
    public void setOnReadyHandler(Runnable onReadyHandler) {
        // Store locally, to be triggered by ObserverToClientCallListenerAdapter.onReady()
        this.onReadyHandler = onReadyHandler;
    }

    /**
     * 返回字段 {@code onReadyHandler}。
     *
     * Get the onReadyHandler for use by ClientCall.Listener.onReady().
     */
    public Runnable getOnReadyHandler() {
        return onReadyHandler;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code call.request(count)}。
     *
     * @param count 数量
     * @see org.apache.dubbo.common.stream.CallStreamObserver#request
     */
    @Override
    public void request(int count) {
        call.request(count);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code call.setAutoRequest(false)}。
     *
     * @see org.apache.dubbo.common.stream.CallStreamObserver#disableAutoFlowControl
     */
    @Override
    public void disableAutoFlowControl() {
        call.setAutoRequest(false);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code call.setAutoRequestWithInitial(request)}。
     *
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.ClientStreamObserver#disableAutoRequestWithInitial
     */
    @Override
    public void disableAutoRequestWithInitial(int request) {
        call.setAutoRequestWithInitial(request);
    }
}
