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

import java.lang.instrument.Instrumentation;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 保存线程池与任务调度所需的{@code inst}、{@code memoryLimit}、{@code memory}。
 *
 * memory limiter.
 */
public class MemoryLimiter {

    /** 在 {@code acquire} 中通过 {@code getObjectSize} 访问的 {@code Instrumentation}。 */
    private final Instrumentation inst;

    /** 由 {@link #setMemoryLimit} 更新，{@link #getMemoryLimit} 读取。 */
    private long memoryLimit;

    /** 由 {@code acquire} 添加元素的{@code LongAdder}。 */
    private final LongAdder memory = new LongAdder();

    /** 由 {@link #signalNotLimited} 加锁的{@code ReentrantLock}。 */
    private final ReentrantLock acquireLock = new ReentrantLock();

    /** 在 {@link #signalNotLimited} 中通过 {@code signal} 访问的 {@code Condition}。 */
    private final Condition notLimited = acquireLock.newCondition();

    /** 由 {@link #signalNotEmpty} 加锁的{@code ReentrantLock}。 */
    private final ReentrantLock releaseLock = new ReentrantLock();

    /** 在 {@link #signalNotEmpty} 中通过 {@code signal} 访问的 {@code Condition}。 */
    private final Condition notEmpty = releaseLock.newCondition();

    /**
     * 沿用本类的构造流程，以 {@code Integer.MAX_VALUE, inst} 作为委托参数。
     */
    public MemoryLimiter(Instrumentation inst) {
        this(Integer.MAX_VALUE, inst);
    }

    /**
     * 构造时保存{@code memoryLimit}、{@code inst}。
     */
    public MemoryLimiter(long memoryLimit, Instrumentation inst) {
        if (memoryLimit <= 0) {
            throw new IllegalArgumentException();
        }
        this.memoryLimit = memoryLimit;
        this.inst = inst;
    }

    /**
     * 将 {@code memoryLimit} 保存到字段 {@code memoryLimit}。
     */
    public void setMemoryLimit(long memoryLimit) {
        if (memoryLimit <= 0) {
            throw new IllegalArgumentException();
        }
        this.memoryLimit = memoryLimit;
    }

    /**
     * 返回字段 {@code memoryLimit}。
     */
    public long getMemoryLimit() {
        return memoryLimit;
    }

    /**
     * 结果取自 {@code memory.sum()}。
     */
    public long getCurrentMemory() {
        return memory.sum();
    }

    /**
     * 结果取自 {@code getMemoryLimit() - getCurrentMemory()}。
     */
    public long getCurrentRemainMemory() {
        return getMemoryLimit() - getCurrentMemory();
    }

    /**
     * 相关处理委托给 {@code releaseLock.lock}。
     */
    private void signalNotEmpty() {
        releaseLock.lock();
        try {
            notEmpty.signal();
        } finally {
            releaseLock.unlock();
        }
    }

    /**
     * 相关处理委托给 {@code acquireLock.lock}。
     */
    private void signalNotLimited() {
        acquireLock.lock();
        try {
            notLimited.signal();
        } finally {
            acquireLock.unlock();
        }
    }

    /**
     * 相关处理委托给 {@code acquireLock.lock}。
     *
     * Locks to prevent both acquires and releases.
     */
    private void fullyLock() {
        acquireLock.lock();
        releaseLock.lock();
    }

    /**
     * 相关处理委托给 {@code releaseLock.unlock}。
     *
     * Unlocks to allow both acquires and releases.
     */
    private void fullyUnlock() {
        releaseLock.unlock();
        acquireLock.unlock();
    }

    /**
     * {@code e}为空时抛出 {@code NullPointerException}。内部调用 {@link #signalNotEmpty}。
     *
     * @return 条件是否成立
     */
    public boolean acquire(Object e) {
        if (e == null) {
            throw new NullPointerException();
        }
        if (memory.sum() >= memoryLimit) {
            return false;
        }
        acquireLock.lock();
        try {
            final long sum = memory.sum();
            final long objectSize = inst.getObjectSize(e);
            if (sum + objectSize >= memoryLimit) {
                return false;
            }
            memory.add(objectSize);
            // see https://github.com/apache/incubator-shenyu/pull/3356
            if (memory.sum() < memoryLimit) {
                notLimited.signal();
            }
        } finally {
            acquireLock.unlock();
        }
        if (memory.sum() > 0) {
            signalNotEmpty();
        }
        return true;
    }

    /**
     * {@code e}为空时抛出 {@code NullPointerException}。内部调用 {@link #signalNotEmpty}。
     */
    public void acquireInterruptibly(Object e) throws InterruptedException {
        if (e == null) {
            throw new NullPointerException();
        }
        acquireLock.lockInterruptibly();
        try {
            final long objectSize = inst.getObjectSize(e);
            // see https://github.com/apache/incubator-shenyu/pull/3335
            while (memory.sum() + objectSize >= memoryLimit) {
                notLimited.await();
            }
            memory.add(objectSize);
            if (memory.sum() < memoryLimit) {
                notLimited.signal();
            }
        } finally {
            acquireLock.unlock();
        }
        if (memory.sum() > 0) {
            signalNotEmpty();
        }
    }

    /**
     * {@code e}为空时抛出 {@code NullPointerException}。内部调用 {@link #signalNotEmpty}。
     *
     * @param timeout 超时时间
     * @return 条件是否成立
     */
    public boolean acquire(Object e, long timeout, TimeUnit unit) throws InterruptedException {
        if (e == null) {
            throw new NullPointerException();
        }
        long nanos = unit.toNanos(timeout);
        acquireLock.lockInterruptibly();
        try {
            final long objectSize = inst.getObjectSize(e);
            while (memory.sum() + objectSize >= memoryLimit) {
                if (nanos <= 0) {
                    return false;
                }
                nanos = notLimited.awaitNanos(nanos);
            }
            memory.add(objectSize);
            if (memory.sum() < memoryLimit) {
                notLimited.signal();
            }
        } finally {
            acquireLock.unlock();
        }
        if (memory.sum() > 0) {
            signalNotEmpty();
        }
        return true;
    }

    /**
     * {@code null == e} 成立时直接结束处理。内部调用 {@link #signalNotLimited}。
     */
    public void release(Object e) {
        if (null == e) {
            return;
        }
        if (memory.sum() == 0) {
            return;
        }
        releaseLock.lock();
        try {
            final long objectSize = inst.getObjectSize(e);
            if (memory.sum() > 0) {
                memory.add(-objectSize);
                if (memory.sum() > 0) {
                    notEmpty.signal();
                }
            }
        } finally {
            releaseLock.unlock();
        }
        if (memory.sum() < memoryLimit) {
            signalNotLimited();
        }
    }

    /**
     * {@code null == e} 成立时直接结束处理。内部调用 {@link #signalNotLimited}。
     */
    public void releaseInterruptibly(Object e) throws InterruptedException {
        if (null == e) {
            return;
        }
        releaseLock.lockInterruptibly();
        try {
            final long objectSize = inst.getObjectSize(e);
            while (memory.sum() == 0) {
                notEmpty.await();
            }
            memory.add(-objectSize);
            if (memory.sum() > 0) {
                notEmpty.signal();
            }
        } finally {
            releaseLock.unlock();
        }
        if (memory.sum() < memoryLimit) {
            signalNotLimited();
        }
    }

    /**
     * {@code null == e} 成立时直接结束处理。内部调用 {@link #signalNotLimited}。
     *
     * @param timeout 超时时间
     */
    public void releaseInterruptibly(Object e, long timeout, TimeUnit unit) throws InterruptedException {
        if (null == e) {
            return;
        }
        long nanos = unit.toNanos(timeout);
        releaseLock.lockInterruptibly();
        try {
            final long objectSize = inst.getObjectSize(e);
            while (memory.sum() == 0) {
                if (nanos <= 0) {
                    return;
                }
                nanos = notEmpty.awaitNanos(nanos);
            }
            memory.add(-objectSize);
            if (memory.sum() > 0) {
                notEmpty.signal();
            }
        } finally {
            releaseLock.unlock();
        }
        if (memory.sum() < memoryLimit) {
            signalNotLimited();
        }
    }

    /**
     * 内部调用 {@link #fullyLock}。
     */
    public void clear() {
        fullyLock();
        try {
            if (memory.sumThenReset() < memoryLimit) {
                notLimited.signal();
            }
        } finally {
            fullyUnlock();
        }
    }
}
