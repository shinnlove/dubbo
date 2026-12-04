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
package org.apache.dubbo.common;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 保存Dubbo 公共组件所需的队列、定时调度、{@code chunkSize}。
 */
public class BatchExecutorQueue<T> {

    /** 默认队列大小的取值为 {@code 128}。 */
    static final int DEFAULT_QUEUE_SIZE = 128;

    /** 队列。 */
    private final Queue<T> queue;

    /** 定时调度。 */
    private final AtomicBoolean scheduled;

    private final int chunkSize;

    /**
     * 沿用本类的构造流程，以 {@code DEFAULT_QUEUE_SIZE} 作为委托参数。
     */
    public BatchExecutorQueue() {
        this(DEFAULT_QUEUE_SIZE);
    }

    /**
     * 构造时保存{@code chunkSize}。
     */
    public BatchExecutorQueue(int chunkSize) {
        this.queue = new ConcurrentLinkedQueue<>();
        this.scheduled = new AtomicBoolean(false);
        this.chunkSize = chunkSize;
    }

    /**
     * 内部调用 {@link #scheduleFlush}。
     *
     * @param message 消息
     * @param executor 执行器
     */
    public void enqueue(T message, Executor executor) {
        queue.add(message);
        scheduleFlush(executor);
    }

    /**
     * 相关处理委托给 {@code executor.execute}。
     *
     * @param executor 执行器
     */
    protected void scheduleFlush(Executor executor) {
        if (scheduled.compareAndSet(false, true)) {
            executor.execute(() -> this.run(executor));
        }
    }

    /**
     * 内部调用 {@link #flush}。
     *
     * @param executor 执行器
     */
    private void run(Executor executor) {
        try {
            Queue<T> snapshot = new LinkedList<>();
            T item;
            while ((item = queue.poll()) != null) {
                snapshot.add(item);
            }
            int i = 0;
            boolean flushedOnce = false;
            while ((item = snapshot.poll()) != null) {
                if (snapshot.size() == 0) {
                    flushedOnce = false;
                    break;
                }
                if (i == chunkSize) {
                    i = 0;
                    flush(item);
                    flushedOnce = true;
                } else {
                    prepare(item);
                    i++;
                }
            }
            if (!flushedOnce && item != null) {
                flush(item);
            }
        } finally {
            scheduled.set(false);
            if (!queue.isEmpty()) {
                scheduleFlush(executor);
            }
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    protected void prepare(T item) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    protected void flush(T item) {}
}
