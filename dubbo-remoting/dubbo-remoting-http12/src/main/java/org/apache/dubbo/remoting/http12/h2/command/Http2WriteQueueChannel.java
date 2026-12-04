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
package org.apache.dubbo.remoting.http12.h2.command;

import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpOutputMessage;
import org.apache.dubbo.remoting.http12.command.DataQueueCommand;
import org.apache.dubbo.remoting.http12.command.HeaderQueueCommand;
import org.apache.dubbo.remoting.http12.command.HttpWriteQueue;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2ChannelDelegate;

import java.util.concurrent.CompletableFuture;

/**
 * HTTP 消息与传输中的 {@code Http2WriteQueueChannel}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h2.Http2ChannelDelegate} 的约定。
 * 主要处理入口为 {@code writeHeader}。
 */
public class Http2WriteQueueChannel extends Http2ChannelDelegate {

    /** HTTP写队列。 */
    private final HttpWriteQueue httpWriteQueue;

    /**
     * 构造时保存HTTP写队列。
     *
     * @param httpWriteQueue HTTP写队列
     */
    public Http2WriteQueueChannel(H2StreamChannel h2StreamChannel, HttpWriteQueue httpWriteQueue) {
        super(h2StreamChannel);
        this.httpWriteQueue = httpWriteQueue;
    }

    /**
     * 写入首部。相关处理委托给 {@code cmd.setHttpChannel}。
     *
     * @param httpMetadata HTTP元数据
     * @see org.apache.dubbo.remoting.http12.h2.Http2ChannelDelegate#writeHeader
     */
    @Override
    public CompletableFuture<Void> writeHeader(HttpMetadata httpMetadata) {
        HeaderQueueCommand cmd = new HeaderQueueCommand(httpMetadata);
        cmd.setHttpChannel(this::getH2StreamChannel);
        return httpWriteQueue.enqueue(cmd);
    }

    /**
     * 写入消息。相关处理委托给 {@code cmd.setHttpChannel}。
     *
     * @param httpOutputMessage HTTP输出消息
     * @see org.apache.dubbo.remoting.http12.h2.Http2ChannelDelegate#writeMessage
     */
    @Override
    public CompletableFuture<Void> writeMessage(HttpOutputMessage httpOutputMessage) {
        DataQueueCommand cmd = new DataQueueCommand(httpOutputMessage);
        cmd.setHttpChannel(this::getH2StreamChannel);
        return httpWriteQueue.enqueue(cmd);
    }

    /**
     * 相关处理委托给 {@code cmd.setHttpChannel}。
     *
     * @param errorCode 错误代码
     * @see org.apache.dubbo.remoting.http12.h2.Http2ChannelDelegate#writeResetFrame
     */
    @Override
    public CompletableFuture<Void> writeResetFrame(long errorCode) {
        ResetQueueCommand cmd = new ResetQueueCommand(errorCode);
        cmd.setHttpChannel(this::getH2StreamChannel);
        return this.httpWriteQueue.enqueue(cmd);
    }
}
