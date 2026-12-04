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
package org.apache.dubbo.remoting.http12;

import javax.net.ssl.SSLSession;

import java.net.SocketAddress;
import java.util.concurrent.CompletableFuture;

/**
 * HTTP 消息与传输的接口。实现者通过 {@code writeHeader} 参与处理。
 */
public interface HttpChannel {

    /**
     * 写入首部。
     *
     * @param httpMetadata HTTP元数据
     * @return 表示后续完成结果的 Future
     */
    CompletableFuture<Void> writeHeader(HttpMetadata httpMetadata);

    /**
     * 写入消息。
     *
     * @param httpOutputMessage HTTP输出消息
     * @return 表示后续完成结果的 Future
     */
    CompletableFuture<Void> writeMessage(HttpOutputMessage httpOutputMessage);

    /**
     * 新建输出消息。
     */
    HttpOutputMessage newOutputMessage();

    /**
     * 实现 {@code remoteAddress} 时返回 {@code SocketAddress} 类型的结果。
     */
    SocketAddress remoteAddress();

    /**
     * 实现 {@code localAddress} 时返回 {@code SocketAddress} 类型的结果。
     */
    SocketAddress localAddress();

    /**
     * 此实现固定返回 {@code null}。
     *
     * Authenticated transport session, when available; implementations must never populate it from request headers.
     */
    default SSLSession sslSession() {
        return null;
    }

    void flush();
}
