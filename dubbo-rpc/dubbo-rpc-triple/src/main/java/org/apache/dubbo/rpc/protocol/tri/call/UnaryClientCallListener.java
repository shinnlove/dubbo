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

import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.protocol.tri.DeadlineFuture;
import org.apache.dubbo.rpc.protocol.tri.UnaryRetryState;

import java.util.Map;

/**
 * Triple 协议调用中的监听器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener} 的约定。
 */
public class UnaryClientCallListener implements ClientCall.Listener {

    /** 异步结果。 */
    private final DeadlineFuture future;

    /** 在 {@link #onMessage} 中通过 {@code commit} 访问的 {@code UnaryRetryState.Attempt}。 */
    private final UnaryRetryState.Attempt retryAttempt;

    /** 应用响应。由 {@link #onMessage} 更新的状态。 */
    private Object appResponse;

    /** 实际值内容长度。由 {@link #onMessage} 更新的状态。 */
    private int actualContentLength;

    /**
     * 沿用本类的构造流程，以 {@code deadlineFuture, null} 作为委托参数。
     */
    public UnaryClientCallListener(DeadlineFuture deadlineFuture) {
        this(deadlineFuture, null);
    }

    /**
     * 构造时保存异步结果、{@code retryAttempt}。
     */
    public UnaryClientCallListener(DeadlineFuture deadlineFuture, UnaryRetryState.Attempt retryAttempt) {
        this.future = deadlineFuture;
        this.retryAttempt = retryAttempt;
    }

    /**
     * 处理消息。相关处理委托给 {@code retryAttempt.commit}。
     *
     * @param message 消息
     * @param actualContentLength 实际值内容长度
     * @see org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener#onMessage
     */
    @Override
    public void onMessage(Object message, int actualContentLength) {
        if (retryAttempt != null) {
            retryAttempt.commit();
        }
        this.appResponse = message;
        this.actualContentLength = actualContentLength;
    }

    /**
     * 处理关闭。相关处理委托给 {@code retryAttempt.setPushback}。
     *
     * @param status 状态
     * @see org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener#onClose
     */
    @Override
    public void onClose(TriRpcStatus status, Map<String, Object> trailers, boolean isReturnTriException) {
        if (retryAttempt != null) {
            retryAttempt.setPushback(trailers == null ? null : trailers.get("grpc-retry-pushback-ms"));
        }
        AppResponse result = new AppResponse();
        result.setObjectAttachments(trailers);
        if (status.isOk()) {
            if (isReturnTriException) {
                result.setException((Exception) appResponse);
            } else {
                result.setValue(appResponse);
            }
        } else {
            result.setException(status.asException());
        }
        result.setAttribute(Constants.CONTENT_LENGTH_KEY, actualContentLength);
        future.received(status, result);
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener#streamingResponse
     */
    @Override
    public boolean streamingResponse() {
        return false;
    }

    /**
     * 处理启动。相关处理委托给 {@code retryAttempt.commit}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.call.ClientCall.Listener#onStart
     */
    @Override
    public void onStart(ClientCall call) {
        if (retryAttempt != null) {
            retryAttempt.commit();
        }
        // Cancellation is armed by TripleInvoker before dispatch, independently of response headers.
    }
}
