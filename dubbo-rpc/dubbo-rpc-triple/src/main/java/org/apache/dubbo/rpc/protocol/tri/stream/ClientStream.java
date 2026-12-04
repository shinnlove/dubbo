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
package org.apache.dubbo.rpc.protocol.tri.stream;

import org.apache.dubbo.rpc.TriRpcStatus;

import java.util.Map;

import io.netty.util.concurrent.Future;

/**
 * Triple 协议调用的接口。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.stream.Stream} 的约定。
 *
 * ClientStream is used to send request to server and receive response from server. Response is
 * received by {@link ClientStream.Listener} Requests are sent by {@link ClientStream} directly.
 */
public interface ClientStream extends Stream {

    /**
     * Triple 协议调用的接口。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.stream.Stream.Listener} 的约定。
     */
    interface Listener extends Stream.Listener {

        /**
         * 处理启动。
         *
         * Callback when stream started.
         */
        void onStart();

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * Callback when stream completed.
         *
         * @param attachments received from remote peer
         * @param status 状态
         */
        default void onComplete(TriRpcStatus status, Map<String, Object> attachments) {}

        /**
         * 将处理委托给下层对象。具体调用 {@code onComplete(status, attachments)}。
         *
         * Callback when request completed.
         *
         * @param status      response status
         * @param attachments attachments received from remote peer
         * @param reserved    triple protocol reserved data
         */
        default void onComplete(
                TriRpcStatus status,
                Map<String, Object> attachments,
                Map<CharSequence, String> reserved,
                boolean isReturnTriException) {
            onComplete(status, attachments);
        }

        /**
         * 处理关闭。
         */
        void onClose();

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * Called when the stream becomes ready for writing after previously returning false from
         * {@link Stream#isReady()}. This callback is invoked by the transport layer when
         * backpressure is relieved and more messages can be sent.
         */
        default void onReady() {}
    }

    /**
     * 初始化流。
     *
     * Initialize the stream
     */
    void initStream();

    /**
     * 发送消息。
     *
     * Send message to remote peer.
     *
     * @param message message to send to remote peer
     * @return future to callback when send message is done
     * @param compressFlag 压缩标志
     */
    Future<?> sendMessage(byte[] message, int compressFlag);

    /**
     * 实现 {@code halfClose} 时返回 {@code Future<?>} 类型的结果。
     *
     * No more data will be sent, half close this stream to wait server response.
     *
     * @return a future of send result
     */
    Future<?> halfClose();
}
