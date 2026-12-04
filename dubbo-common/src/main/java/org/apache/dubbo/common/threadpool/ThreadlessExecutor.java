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
package org.apache.dubbo.common.threadpool;

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;

/**
 * 线程池与任务调度中的 {@code ThreadlessExecutor}。
 * 承接 {@code AbstractExecutorService} 的约定。主要处理入口为 {@code execute}。
 *
 * The most important difference between this Executor and other normal Executor is that this one doesn't manage
 * any thread.
 * <p>
 * Tasks submitted to this executor through {@link #execute(Runnable)} will not get scheduled to a specific thread, though normal executors always do the schedule.
 * Those tasks are stored in a blocking queue and will only be executed when a thread calls {@link #waitAndDrain()}, the thread executing the task
 * is exactly the same as the one calling waitAndDrain.
 */
public class ThreadlessExecutor extends AbstractExecutorService {
    /** 记录 ThreadlessExecutor 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(ThreadlessExecutor.class.getName());

    private static final Object SHUTDOWN = new Object();

    /** 队列。 */
    private final Queue<Runnable> queue = new ConcurrentLinkedQueue<>();

    /** 由 {@link #addShutdownHook} 添加元素的{@code Queue<RunnableWrapper>}。 */
    private final Queue<RunnableWrapper> shutdownHooks = new ConcurrentLinkedQueue<>();

    /** 由 {@link #shutdownNow} 更新的状态。 */
    private volatile boolean shutdownHooksExecuted;

    /**
     * 由 {@link #waitAndDrain} 原子更新的{@code AtomicReference<Object>}。
     *
     * Wait thread. It must be visible to other threads and does not need to be thread-safe
     */
    private final AtomicReference<Object> waiter = new AtomicReference<>();

    /**
     * 内部调用 {@link #throwIfInterrupted}。
     *
     * Waits until there is a task, executes the task and all queued tasks (if there're any). The task is either a normal
     * response or a timeout response.
     */
    public void waitAndDrain(long deadline) throws InterruptedException {
        throwIfInterrupted();
        Runnable runnable = queue.poll();
        if (runnable == null) {
            if (waiter.compareAndSet(null, Thread.currentThread())) {
                try {
                    while ((runnable = queue.poll()) == null && waiter.get() == Thread.currentThread()) {
                        long restTime = deadline - System.nanoTime();
                        if (restTime <= 0) {
                            return;
                        }
                        LockSupport.parkNanos(this, restTime);
                        throwIfInterrupted();
                    }
                } finally {
                    waiter.compareAndSet(Thread.currentThread(), null);
                }
            }
        }
        do {
            if (runnable != null) {
                runnable.run();
            }
        } while ((runnable = queue.poll()) != null);
    }

    /**
     * {@code Thread.interrupted()} 成立时抛出 {@code InterruptedException}。
     * 相关处理委托给 {@code Thread.interrupted}。
     */
    private static void throwIfInterrupted() throws InterruptedException {
        if (Thread.interrupted()) {
            throw new InterruptedException();
        }
    }

    /**
     * 通过 {@code queue} 追加条目。
     *
     * If the calling thread is still waiting for a callback task, add the task into the blocking queue to wait for schedule.
     * Otherwise, submit to shared callback executor directly.
     *
     * @param runnable
     */
    @Override
    public void execute(Runnable runnable) {
        RunnableWrapper run = new RunnableWrapper(runnable);
        queue.add(run);
        Object waiter = this.waiter.get();
        if (waiter != SHUTDOWN) {
            LockSupport.unpark((Thread) waiter);
        } else if (queue.remove(run)) {
            throw new RejectedExecutionException();
        }
    }

    /**
     * 通过 {@code shutdownHooks} 追加条目。
     *
     * Registers cleanup to run once after shutdown drains the queued tasks.
     * If shutdown has already drained the queue, runs the cleanup immediately.
     */
    public void addShutdownHook(Runnable hook) {
        RunnableWrapper wrapped = new RunnableWrapper(Objects.requireNonNull(hook, "hook"));
        if (shutdownHooksExecuted) {
            wrapped.run();
            return;
        }
        shutdownHooks.add(wrapped);
        if (shutdownHooksExecuted && shutdownHooks.remove(wrapped)) {
            wrapped.run();
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code shutdownNow()}。
     *
     * The following methods are still not supported
     */
    @Override
    public void shutdown() {
        shutdownNow();
    }

    /**
     * {@code previousWaiter == SHUTDOWN} 成立时返回 {@code Collections.emptyList()}。
     * 相关处理委托给 {@code waiter.getAndSet}。
     */
    @Override
    public List<Runnable> shutdownNow() {
        Object previousWaiter = waiter.getAndSet(SHUTDOWN);
        if (previousWaiter == SHUTDOWN) {
            return Collections.emptyList();
        }
        LockSupport.unpark((Thread) previousWaiter);
        Runnable runnable;
        while ((runnable = queue.poll()) != null) {
            runnable.run();
        }
        shutdownHooksExecuted = true;
        while ((runnable = shutdownHooks.poll()) != null) {
            runnable.run();
        }
        return Collections.emptyList();
    }

    /**
     * 检查当前状态。判定条件为 {@code waiter.get() == SHUTDOWN}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isShutdown() {
        return waiter.get() == SHUTDOWN;
    }

    /**
     * 检查当前状态。判定条件为 {@code isShutdown()}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isTerminated() {
        return isShutdown();
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @param timeout 超时时间
     * @return 条件是否成立
     */
    @Override
    public boolean awaitTermination(long timeout, TimeUnit unit) {
        return false;
    }

    /**
     * 线程池与任务调度中的包装器。内部持有 {@code runnable}。
     */
    private static class RunnableWrapper implements Runnable {
        /** 在 {@link #run} 中通过 {@code run} 访问的 {@code Runnable}。 */
        private final Runnable runnable;

        /**
         * 构造时保存{@code runnable}。
         */
        public RunnableWrapper(Runnable runnable) {
            this.runnable = runnable;
        }

        /**
         * 相关处理委托给 {@code runnable.run}。
         */
        @Override
        public void run() {
            try {
                runnable.run();
            } catch (Throwable t) {
                logger.info(t);
            }
        }
    }
}
