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
package org.apache.dubbo.remoting.http12.h2;

import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpOutputMessage;

import javax.net.ssl.SSLSession;

import java.net.SocketAddress;
import java.util.concurrent.CompletableFuture;

/**
 * HTTP 消息与传输中的 {@code Http2ChannelDelegate}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h2.H2StreamChannel} 的约定。
 * 主要处理入口为 {@code writeHeader}。
 */
public class Http2ChannelDelegate implements H2StreamChannel {

    /** 保存 {@link #getH2StreamChannel} 返回的值。 */
    private final H2StreamChannel h2StreamChannel;

    /**
     * 构造时保存{@code h2StreamChannel}。
     */
    public Http2ChannelDelegate(H2StreamChannel h2StreamChannel) {
        this.h2StreamChannel = h2StreamChannel;
    }

    /**
     * 返回字段 {@code h2StreamChannel}。
     */
    public H2StreamChannel getH2StreamChannel() {
        return h2StreamChannel;
    }

    /**
     * 写入首部。结果取自 {@code h2StreamChannel.writeHeader(httpMetadata)}。
     *
     * @param httpMetadata HTTP元数据
     * @see org.apache.dubbo.remoting.http12.HttpChannel#writeHeader
     */
    @Override
    public CompletableFuture<Void> writeHeader(HttpMetadata httpMetadata) {
        return h2StreamChannel.writeHeader(httpMetadata);
    }

    /**
     * 写入消息。结果取自 {@code h2StreamChannel.writeMessage(httpOutputMessage)}。
     *
     * @param httpOutputMessage HTTP输出消息
     * @see org.apache.dubbo.remoting.http12.HttpChannel#writeMessage
     */
    @Override
    public CompletableFuture<Void> writeMessage(HttpOutputMessage httpOutputMessage) {
        return h2StreamChannel.writeMessage(httpOutputMessage);
    }

    /**
     * 结果取自 {@code h2StreamChannel.remoteAddress()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#remoteAddress
     */
    @Override
    public SocketAddress remoteAddress() {
        return h2StreamChannel.remoteAddress();
    }

    /**
     * 结果取自 {@code h2StreamChannel.localAddress()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#localAddress
     */
    @Override
    public SocketAddress localAddress() {
        return h2StreamChannel.localAddress();
    }

    /**
     * 结果取自 {@code h2StreamChannel.sslSession()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#sslSession
     */
    @Override
    public SSLSession sslSession() {
        return h2StreamChannel.sslSession();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code h2StreamChannel.flush()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpChannel#flush
     */
    @Override
    public void flush() {
        h2StreamChannel.flush();
    }

    /**
     * 结果取自 {@code h2StreamChannel.writeResetFrame(errorCode)}。
     *
     * @param errorCode 错误代码
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#writeResetFrame
     */
    @Override
    public CompletableFuture<Void> writeResetFrame(long errorCode) {
        return h2StreamChannel.writeResetFrame(errorCode);
    }

    /**
     * 新建输出消息。结果取自 {@code h2StreamChannel.newOutputMessage(endStream)}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#newOutputMessage(boolean)
     */
    @Override
    public Http2OutputMessage newOutputMessage(boolean endStream) {
        return h2StreamChannel.newOutputMessage(endStream);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code h2StreamChannel.consumeBytes(numBytes)}。
     *
     * @param numBytes 数量字节数据
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#consumeBytes
     */
    @Override
    public void consumeBytes(int numBytes) throws Exception {
        h2StreamChannel.consumeBytes(numBytes);
    }

    /**
     * 检查当前状态。判定条件为 {@code h2StreamChannel.isReady()}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.H2StreamChannel#isReady
     */
    @Override
    public boolean isReady() {
        return h2StreamChannel.isReady();
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "Http2ChannelDelegate{" + "h2StreamChannel=" + h2StreamChannel + '}';
    }
}
