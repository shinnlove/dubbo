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
import java.util.Collection;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * 线程池与任务调度中的 {@code MemoryLimitedLinkedBlockingQueue}。
 * 承接 {@code LinkedBlockingQueue} 的约定。
 *
 * Can completely solve the OOM problem caused by {@link java.util.concurrent.LinkedBlockingQueue}.
 */
public class MemoryLimitedLinkedBlockingQueue<E> extends LinkedBlockingQueue<E> {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1374792064759926198L;

    /** 由 {@link #clear} 清空的{@code MemoryLimiter}。 */
    private final MemoryLimiter memoryLimiter;

    /**
     * 沿用本类的构造流程，以 {@code Integer.MAX_VALUE, inst} 作为委托参数。
     */
    public MemoryLimitedLinkedBlockingQueue(Instrumentation inst) {
        this(Integer.MAX_VALUE, inst);
    }

    /**
     * 使用{@code memoryLimit}、{@code inst} 创建 {@code MemoryLimitedLinkedBlockingQueue}。
     */
    public MemoryLimitedLinkedBlockingQueue(long memoryLimit, Instrumentation inst) {
        super(Integer.MAX_VALUE);
        this.memoryLimiter = new MemoryLimiter(memoryLimit, inst);
    }

    /**
     * 使用{@code c}、{@code memoryLimit}、{@code inst} 创建 {@code MemoryLimitedLinkedBlockingQueue}。
     */
    public MemoryLimitedLinkedBlockingQueue(Collection<? extends E> c, long memoryLimit, Instrumentation inst) {
        super(c);
        this.memoryLimiter = new MemoryLimiter(memoryLimit, inst);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code memoryLimiter.setMemoryLimit(memoryLimit)}。
     */
    public void setMemoryLimit(long memoryLimit) {
        memoryLimiter.setMemoryLimit(memoryLimit);
    }

    /**
     * 结果取自 {@code memoryLimiter.getMemoryLimit()}。
     */
    public long getMemoryLimit() {
        return memoryLimiter.getMemoryLimit();
    }

    /**
     * 结果取自 {@code memoryLimiter.getCurrentMemory()}。
     */
    public long getCurrentMemory() {
        return memoryLimiter.getCurrentMemory();
    }

    /**
     * 结果取自 {@code memoryLimiter.getCurrentRemainMemory()}。
     */
    public long getCurrentRemainMemory() {
        return memoryLimiter.getCurrentRemainMemory();
    }

    /**
     * 通过 {@code super} 记录键值映射。
     */
    @Override
    public void put(E e) throws InterruptedException {
        memoryLimiter.acquireInterruptibly(e);
        super.put(e);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code memoryLimiter.acquire(e, timeout, unit) && super.offer(e, timeout, unit)}。
     *
     * @param timeout 超时时间
     * @return 条件是否成立
     */
    @Override
    public boolean offer(E e, long timeout, TimeUnit unit) throws InterruptedException {
        return memoryLimiter.acquire(e, timeout, unit) && super.offer(e, timeout, unit);
    }

    /**
     * 检查当前状态。判定条件为 {@code memoryLimiter.acquire(e) && super.offer(e)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean offer(E e) {
        return memoryLimiter.acquire(e) && super.offer(e);
    }

    /**
     * 相关处理委托给 {@code memoryLimiter.releaseInterruptibly}。
     */
    @Override
    public E take() throws InterruptedException {
        final E e = super.take();
        memoryLimiter.releaseInterruptibly(e);
        return e;
    }

    /**
     * 相关处理委托给 {@code memoryLimiter.releaseInterruptibly}。
     *
     * @param timeout 超时时间
     */
    @Override
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        final E e = super.poll(timeout, unit);
        memoryLimiter.releaseInterruptibly(e, timeout, unit);
        return e;
    }

    /**
     * 相关处理委托给 {@code memoryLimiter.release}。
     */
    @Override
    public E poll() {
        final E e = super.poll();
        memoryLimiter.release(e);
        return e;
    }

    /**
     * 通过 {@code super} 移除相应条目。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean remove(Object o) {
        final boolean success = super.remove(o);
        if (success) {
            memoryLimiter.release(o);
        }
        return success;
    }

    /**
     * 执行期间清空 {@code super}。
     */
    @Override
    public void clear() {
        super.clear();
        memoryLimiter.clear();
    }
}
