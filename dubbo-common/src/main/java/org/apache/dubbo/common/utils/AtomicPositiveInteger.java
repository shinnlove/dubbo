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
package org.apache.dubbo.common.utils;

import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;

/**
 * 保存框架公共工具所需的下标。
 */
public class AtomicPositiveInteger extends Number {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -3038533876489105940L;

    private static final AtomicIntegerFieldUpdater<AtomicPositiveInteger> INDEX_UPDATER =
            AtomicIntegerFieldUpdater.newUpdater(AtomicPositiveInteger.class, "index");

    /** 下标。 */
    @SuppressWarnings("unused")
    private volatile int index = 0;

    public AtomicPositiveInteger() {}

    /**
     * 使用初始值 创建 {@code AtomicPositiveInteger}。
     *
     * @param initialValue 初始值
     */
    public AtomicPositiveInteger(int initialValue) {
        INDEX_UPDATER.set(this, initialValue);
    }

    /**
     * 执行期间递增 {@code INDEX_UPDATER}。
     */
    public final int getAndIncrement() {
        return INDEX_UPDATER.getAndIncrement(this) & Integer.MAX_VALUE;
    }

    /**
     * 相关处理委托给 {@code INDEX_UPDATER.getAndDecrement}。
     */
    public final int getAndDecrement() {
        return INDEX_UPDATER.getAndDecrement(this) & Integer.MAX_VALUE;
    }

    /**
     * 相关处理委托给 {@code INDEX_UPDATER.incrementAndGet}。
     */
    public final int incrementAndGet() {
        return INDEX_UPDATER.incrementAndGet(this) & Integer.MAX_VALUE;
    }

    /**
     * 相关处理委托给 {@code INDEX_UPDATER.decrementAndGet}。
     */
    public final int decrementAndGet() {
        return INDEX_UPDATER.decrementAndGet(this) & Integer.MAX_VALUE;
    }

    /**
     * 返回路径中使用 {@code INDEX_UPDATER.get(this) & Integer.MAX_VALUE} 作为结果。
     */
    public final int get() {
        return INDEX_UPDATER.get(this) & Integer.MAX_VALUE;
    }

    /**
     * {@code newValue < 0} 成立时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code INDEX_UPDATER.set}。
     */
    public final void set(int newValue) {
        if (newValue < 0) {
            throw new IllegalArgumentException("new value " + newValue + " < 0");
        }
        INDEX_UPDATER.set(this, newValue);
    }

    /**
     * {@code newValue < 0} 成立时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code INDEX_UPDATER.getAndSet}。
     */
    public final int getAndSet(int newValue) {
        if (newValue < 0) {
            throw new IllegalArgumentException("new value " + newValue + " < 0");
        }
        return INDEX_UPDATER.getAndSet(this, newValue) & Integer.MAX_VALUE;
    }

    /**
     * {@code delta < 0} 成立时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code INDEX_UPDATER.getAndAdd}。
     */
    public final int getAndAdd(int delta) {
        if (delta < 0) {
            throw new IllegalArgumentException("delta " + delta + " < 0");
        }
        return INDEX_UPDATER.getAndAdd(this, delta) & Integer.MAX_VALUE;
    }

    /**
     * {@code delta < 0} 成立时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code INDEX_UPDATER.addAndGet}。
     */
    public final int addAndGet(int delta) {
        if (delta < 0) {
            throw new IllegalArgumentException("delta " + delta + " < 0");
        }
        return INDEX_UPDATER.addAndGet(this, delta) & Integer.MAX_VALUE;
    }

    /**
     * {@code update < 0} 成立时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code INDEX_UPDATER.compareAndSet}。
     *
     * @return 条件是否成立
     */
    public final boolean compareAndSet(int expect, int update) {
        if (update < 0) {
            throw new IllegalArgumentException("update value " + update + " < 0");
        }
        return INDEX_UPDATER.compareAndSet(this, expect, update);
    }

    /**
     * {@code update < 0} 成立时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code INDEX_UPDATER.weakCompareAndSet}。
     *
     * @return 条件是否成立
     */
    public final boolean weakCompareAndSet(int expect, int update) {
        if (update < 0) {
            throw new IllegalArgumentException("update value " + update + " < 0");
        }
        return INDEX_UPDATER.weakCompareAndSet(this, expect, update);
    }

    /**
     * 返回路径中使用 {@code (byte) get()} 作为结果。
     */
    @Override
    public byte byteValue() {
        return (byte) get();
    }

    /**
     * 返回路径中使用 {@code (short) get()} 作为结果。
     */
    @Override
    public short shortValue() {
        return (short) get();
    }

    /**
     * 结果取自 {@code get()}。
     */
    @Override
    public int intValue() {
        return get();
    }

    /**
     * 返回路径中使用 {@code (long) get()} 作为结果。
     */
    @Override
    public long longValue() {
        return (long) get();
    }

    /**
     * 返回路径中使用 {@code (float) get()} 作为结果。
     */
    @Override
    public float floatValue() {
        return (float) get();
    }

    /**
     * 返回路径中使用 {@code (double) get()} 作为结果。
     */
    @Override
    public double doubleValue() {
        return (double) get();
    }

    /**
     * 转换为字符串。结果取自 {@code Integer.toString(get())}。
     */
    @Override
    public String toString() {
        return Integer.toString(get());
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + get();
        return result;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AtomicPositiveInteger)) {
            return false;
        }
        AtomicPositiveInteger other = (AtomicPositiveInteger) obj;
        return intValue() == other.intValue();
    }
}
