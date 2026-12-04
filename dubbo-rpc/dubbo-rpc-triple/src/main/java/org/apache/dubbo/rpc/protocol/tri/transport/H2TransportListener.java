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
package org.apache.dubbo.rpc.protocol.tri.transport;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.http2.Http2Headers;

/**
 * Triple 协议调用的接口。调用方可通过 {@code onHeader} 使用这一契约。
 *
 * An observer used for transport messaging which provides full streaming support. A
 * TransportObserver receives raw data or control messages from local/remote.
 */
public interface H2TransportListener {

    /**
     * 处理首部。
     *
     * Transport metadata
     *
     * @param headers   metadata KV paris
     * @param endStream whether this data should terminate the stream
     */
    void onHeader(Http2Headers headers, boolean endStream);

    /**
     * 处理数据。
     *
     * Transport data
     *
     * @param data      raw byte array
     * @param endStream whether this data should terminate the stream
     */
    void onData(ByteBuf data, boolean endStream);

    /**
     * 实现 {@code cancelByRemote} 时以错误代码为输入。
     *
     * @param errorCode 错误代码
     */
    void cancelByRemote(long errorCode);

    /**
     * 处理关闭。
     */
    void onClose();

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * Called when the channel writability changes.
     * This is used for backpressure support via isReady/setOnReadyHandler.
     */
    default void onWritabilityChanged() {}
}
