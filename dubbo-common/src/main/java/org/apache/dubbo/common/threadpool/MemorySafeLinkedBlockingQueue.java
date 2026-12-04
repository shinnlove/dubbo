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

import org.apache.dubbo.common.concurrent.DiscardPolicy;
import org.apache.dubbo.common.concurrent.Rejector;

import java.util.Collection;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * 线程池与任务调度中的 {@code MemorySafeLinkedBlockingQueue}。
 * 承接 {@code LinkedBlockingQueue} 的约定。
 *
 * Can completely solve the OOM problem caused by {@link java.util.concurrent.LinkedBlockingQueue},
 * does not depend on {@link java.lang.instrument.Instrumentation} and is easier to use than
 * {@link MemoryLimitedLinkedBlockingQueue}.
 *
 * @see <a href="https://github.com/apache/incubator-shenyu/blob/master/shenyu-common/src/main/java/org/apache/shenyu/common/concurrent/MemorySafeLinkedBlockingQueue.java">MemorySafeLinkedBlockingQueue</a>
 */
public class MemorySafeLinkedBlockingQueue<E> extends LinkedBlockingQueue<E> {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 8032578371739960142L;

    public static int THE_256_MB = 256 * 1024 * 1024;

    /** 由 {@link #setMaxFreeMemory} 更新，{@link #getMaxFreeMemory} 读取。 */
    private long maxFreeMemory;

    /** 由 {@link #setRejector} 更新的状态。 */
    private Rejector<E> rejector;

    /**
     * 沿用本类的构造流程，以 {@code THE_256_MB} 作为委托参数。
     */
    public MemorySafeLinkedBlockingQueue() {
        this(THE_256_MB);
    }

    /**
     * 构造时保存{@code maxFreeMemory}。
     */
    public MemorySafeLinkedBlockingQueue(final long maxFreeMemory) {
        super(Integer.MAX_VALUE);
        this.maxFreeMemory = maxFreeMemory;
        // default as DiscardPolicy to ensure compatibility with the old version
        this.rejector = new DiscardPolicy<>();
    }

    /**
     * 构造时保存{@code maxFreeMemory}。
     */
    public MemorySafeLinkedBlockingQueue(final Collection<? extends E> c, final int maxFreeMemory) {
        super(c);
        this.maxFreeMemory = maxFreeMemory;
        // default as DiscardPolicy to ensure compatibility with the old version
        this.rejector = new DiscardPolicy<>();
    }

    /**
     * 将 {@code maxFreeMemory} 保存到字段 {@code maxFreeMemory}。
     *
     * set the max free memory.
     *
     * @param maxFreeMemory the max free memory
     */
    public void setMaxFreeMemory(final int maxFreeMemory) {
        this.maxFreeMemory = maxFreeMemory;
    }

    /**
     * 返回字段 {@code maxFreeMemory}。
     *
     * get the max free memory.
     *
     * @return the max free memory limit
     */
    public long getMaxFreeMemory() {
        return maxFreeMemory;
    }

    /**
     * 将 {@code rejector} 保存到字段 {@code rejector}。
     *
     * set the rejector.
     *
     * @param rejector the rejector
     */
    public void setRejector(final Rejector<E> rejector) {
        this.rejector = rejector;
    }

    /**
     * 检查当前状态。判定条件为 {@code MemoryLimitCalculator.maxAvailable() > maxFreeMemory}。
     *
     * determine if there is any remaining free memory.
     *
     * @return true if has free memory
     */
    public boolean hasRemainedMemory() {
        return MemoryLimitCalculator.maxAvailable() > maxFreeMemory;
    }

    /**
     * 内部调用 {@link #hasRemainedMemory}。
     */
    @Override
    public void put(final E e) throws InterruptedException {
        if (hasRemainedMemory()) {
            super.put(e);
        } else {
            rejector.reject(e, this);
        }
    }

    /**
     * 内部调用 {@link #hasRemainedMemory}。
     *
     * @param timeout 超时时间
     * @return 条件是否成立
     */
    @Override
    public boolean offer(final E e, final long timeout, final TimeUnit unit) throws InterruptedException {
        if (!hasRemainedMemory()) {
            rejector.reject(e, this);
            return false;
        }
        return super.offer(e, timeout, unit);
    }

    /**
     * 内部调用 {@link #hasRemainedMemory}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean offer(final E e) {
        if (!hasRemainedMemory()) {
            rejector.reject(e, this);
            return false;
        }
        return super.offer(e);
    }
}
