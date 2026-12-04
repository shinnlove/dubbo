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
package org.apache.dubbo.rpc.protocol.tri.test;

import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpOutputMessage;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2OutputMessage;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 测试使用的 {@code MockH2StreamChannel}，以 {@link org.apache.dubbo.remoting.http12.h2.H2StreamChannel} 作为协作契约。
 */
public class MockH2StreamChannel implements H2StreamChannel {

    /** 保存 {@link #getHttpMetadata} 返回的值。 */
    private HttpMetadata httpMetadata;

    /** 保存 {@link #getBodies} 返回的值。 */
    private final List<OutputStream> bodies = new ArrayList<>();

    /**
     * 写入首部。相关处理委托给 {@code CompletableFuture.completedFuture}。
     *
     * @param httpMetadata HTTP元数据
     * @return 表示后续完成结果的 Future
     */
    @Override
    public CompletableFuture<Void> writeHeader(HttpMetadata httpMetadata) {
        if (this.httpMetadata == null) {
            this.httpMetadata = httpMetadata;
        } else {
            this.httpMetadata.headers().add(httpMetadata.headers());
        }
        return CompletableFuture.completedFuture(null);
    }

    /**
     * 写入消息。通过 {@code bodies} 追加条目。
     *
     * @param httpOutputMessage HTTP输出消息
     * @return 表示后续完成结果的 Future
     */
    @Override
    public CompletableFuture<Void> writeMessage(HttpOutputMessage httpOutputMessage) {
        bodies.add(httpOutputMessage.getBody());
        return CompletableFuture.completedFuture(null);
    }

    /**
     * 结果取自 {@code InetSocketAddress.createUnresolved(TestProtocol.HOST, TestProtocol.PORT + 1)}。
     */
    @Override
    public SocketAddress remoteAddress() {
        return InetSocketAddress.createUnresolved(TestProtocol.HOST, TestProtocol.PORT + 1);
    }

    /**
     * 结果取自 {@code InetSocketAddress.createUnresolved(TestProtocol.HOST, TestProtocol.PORT)}。
     */
    @Override
    public SocketAddress localAddress() {
        return InetSocketAddress.createUnresolved(TestProtocol.HOST, TestProtocol.PORT);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void flush() {}

    /**
     * 结果取自 {@code CompletableFuture.completedFuture(null)}。
     *
     * @param errorCode 错误代码
     * @return 表示后续完成结果的 Future
     */
    @Override
    public CompletableFuture<Void> writeResetFrame(long errorCode) {
        return CompletableFuture.completedFuture(null);
    }

    /**
     * 新建并返回 {@code MockHttp2OutputMessage}。
     */
    @Override
    public Http2OutputMessage newOutputMessage(boolean endStream) {
        return new MockHttp2OutputMessage(endStream);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param numBytes 数量字节数据
     */
    @Override
    public void consumeBytes(int numBytes) {
        // no-op for mock
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isReady() {
        return true;
    }

    /**
     * 读取HTTP元数据。
     *
     * @return HTTP元数据
     */
    public HttpMetadata getHttpMetadata() {
        return httpMetadata;
    }

    /**
     * 返回字段 {@code bodies}。
     */
    public List<OutputStream> getBodies() {
        return bodies;
    }
}
