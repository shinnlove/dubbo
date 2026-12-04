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

import javax.net.ssl.SSLSession;

import java.io.InputStream;
import java.net.SocketAddress;

import io.netty.handler.codec.http2.Http2Headers;
import io.netty.util.concurrent.Future;

/**
 * Triple 协议调用的接口。调用方可通过 {@code isReady} 使用这一契约。
 *
 * Stream is a bi-directional channel that manipulates the data flow between peers. Inbound data
 * from remote peer is acquired by {@link Listener}. Outbound data to remote peer is sent directly
 * by {@link Stream}. Backpressure is supported by {@link #request(int)}.
 */
public interface Stream {

    /**
     * Triple 协议调用的接口。调用方可通过 {@code onMessage} 使用这一契约。
     *
     * Register a {@link Listener} to receive inbound data from remote peer.
     */
    interface Listener {

        /**
         * 处理消息。
         *
         * Callback when receive message. Note this method may be called many times if is a
         * streaming .
         *
         * @param message message received from remote peer as InputStream
         * @param messageLength the length of the message in bytes
         * @param isReturnTriException whether the message is a Triple exception
         */
        void onMessage(InputStream message, int messageLength, boolean isReturnTriException);

        /**
         * 实现 {@code onCancelByRemote} 时以状态为输入。
         *
         * Callback when receive cancel signal.
         *
         * @param status the cancel status
         */
        void onCancelByRemote(TriRpcStatus status);
    }

    /**
     * 实现 {@code isReady} 时返回 {@code boolean} 类型的结果。
     *
     * Returns whether the stream is ready for writing.
     * If false, the caller should avoid calling sendMessage to prevent blocking or excessive buffering.
     *
     * @return true if the stream is ready for writing
     */
    boolean isReady();

    /**
     * 发送首部。
     *
     * Send headers to remote peer.
     *
     * @param headers headers to send to remote peer
     * @return future to callback when send headers is done
     */
    Future<?> sendHeader(Http2Headers headers);

    /**
     * 实现 {@code cancelByLocal} 时以状态为输入，返回 {@code Future<?>} 类型的结果。
     *
     * Cancel by this peer.
     *
     * @param status cancel status to send to remote peer
     * @return future to callback when cancel is done
     */
    Future<?> cancelByLocal(TriRpcStatus status);

    /**
     * 实现 {@code remoteAddress} 时返回 {@code SocketAddress} 类型的结果。
     *
     * Get remote peer address.
     *
     * @return socket address of remote peer
     */
    SocketAddress remoteAddress();

    /**
     * 实现 {@code getSslSession} 时返回 {@code SSLSession} 类型的结果。
     *
     * Get ssl session.
     *
     * @return ssl session
     */
    SSLSession getSslSession();

    /**
     * 实现 {@code request} 时以{@code n}为输入。
     *
     * Request n message from remote peer.
     *
     * @param n number of message
     */
    void request(int n);
}
