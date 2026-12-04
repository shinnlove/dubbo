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
package org.apache.dubbo.remoting.http12.command;

import org.apache.dubbo.common.BatchExecutorQueue;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * HTTP 消息与传输中的 {@code HttpWriteQueue}。
 * 承接 {@link org.apache.dubbo.common.BatchExecutorQueue} 的约定。
 */
public class HttpWriteQueue extends BatchExecutorQueue<HttpChannelQueueCommand> {

    /** 执行器。 */
    private final Executor executor;

    /** 在 {@link #flush} 中通过 {@code run} 访问的 {@code Runnable}。 */
    private final Runnable batchFlush;

    /**
     * 沿用本类的构造流程，以 {@code executor, null} 作为委托参数。
     *
     * @param executor 执行器
     */
    public HttpWriteQueue(Executor executor) {
        this(executor, null);
    }

    /**
     * 构造时保存执行器、{@code batchFlush}。
     *
     * @param executor 执行器
     */
    public HttpWriteQueue(Executor executor, Runnable batchFlush) {
        this.executor = executor;
        this.batchFlush = batchFlush;
    }

    /**
     * 相关处理委托给 {@code this.enqueue}。
     *
     * @return 表示后续完成结果的 Future
     */
    public CompletableFuture<Void> enqueue(HttpChannelQueueCommand cmd) {
        this.enqueue(cmd, this.executor);
        return cmd;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code item.run()}。
     *
     * @see org.apache.dubbo.common.BatchExecutorQueue#prepare
     */
    @Override
    protected void prepare(HttpChannelQueueCommand item) {
        item.run();
    }

    /**
     * 相关处理委托给 {@code item.run}。
     *
     * @see org.apache.dubbo.common.BatchExecutorQueue#flush
     */
    @Override
    protected void flush(HttpChannelQueueCommand item) {
        item.run();
        if (batchFlush != null) {
            // Flush the channel that owns the queue: the last command may target a closed
            // HTTP/2 stream, whose flush would leave earlier sibling writes buffered.
            batchFlush.run();
        } else {
            item.getHttpChannel().flush();
        }
    }
}
