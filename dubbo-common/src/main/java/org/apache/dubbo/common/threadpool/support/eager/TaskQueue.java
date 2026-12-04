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
package org.apache.dubbo.common.threadpool.support.eager;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * 线程池与任务调度中的 {@code TaskQueue}。承接 {@code LinkedBlockingQueue} 的约定。
 *
 * TaskQueue in the EagerThreadPoolExecutor
 * It offer a task if the executor's submittedTaskCount less than currentPoolThreadSize
 * or the currentPoolThreadSize more than executor's maximumPoolSize.
 * That can make the executor create new worker
 * when the task num is bigger than corePoolSize but less than maximumPoolSize.
 */
public class TaskQueue<R extends Runnable> extends LinkedBlockingQueue<Runnable> {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -2635853580887179627L;

    /** 执行器。由 {@link #setExecutor} 更新的状态。 */
    private EagerThreadPoolExecutor executor;

    /**
     * 将 {@code capacity} 传给父类构造器。
     *
     * @param capacity 容量
     */
    public TaskQueue(int capacity) {
        super(capacity);
    }

    /**
     * 将 {@code exec} 保存到字段 {@code executor}。
     */
    public void setExecutor(EagerThreadPoolExecutor exec) {
        executor = exec;
    }

    /**
     * 执行器为空时抛出 {@code RejectedExecutionException}。
     * 相关处理委托给 {@code executor.getPoolSize}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean offer(Runnable runnable) {
        if (executor == null) {
            throw new RejectedExecutionException("The task queue does not have executor!");
        }

        int currentPoolThreadSize = executor.getPoolSize();
        // have free worker. put task into queue to let the worker deal with task.
        if (executor.getActiveCount() < currentPoolThreadSize) {
            return super.offer(runnable);
        }

        // return false to let executor create new worker.
        if (currentPoolThreadSize < executor.getMaximumPoolSize()) {
            return false;
        }

        // currentPoolThreadSize >= max
        return super.offer(runnable);
    }

    /**
     * {@code executor.isShutdown()} 成立时抛出 {@code RejectedExecutionException}。
     * 相关处理委托给 {@code executor.isShutdown}。
     *
     * retry offer task
     *
     * @param o task
     * @return offer success or not
     * @throws RejectedExecutionException if executor is terminated.
     * @param timeout 超时时间
     */
    public boolean retryOffer(Runnable o, long timeout, TimeUnit unit) throws InterruptedException {
        if (executor.isShutdown()) {
            throw new RejectedExecutionException("Executor is shutdown!");
        }
        return super.offer(o, timeout, unit);
    }
}
