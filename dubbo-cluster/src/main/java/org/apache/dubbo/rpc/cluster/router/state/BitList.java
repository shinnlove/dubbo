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
package org.apache.dubbo.rpc.cluster.router.state;

import org.apache.dubbo.common.utils.CollectionUtils;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 消费者的候选地址路由中的 {@code BitList}。承接 {@code AbstractList} 的约定。
 *
 * BitList based on BitMap implementation.
 * BitList is consists of `originList`, `rootSet` and `tailList`.
 * <p>
 * originList: Initial elements of the list. This list will not be changed
 * in modification actions (expect clear all).
 * rootSet: A bitMap to store the indexes of originList are still exist.
 * Most of the modification actions are operated on this bitMap.
 * tailList: An additional list for BitList. Worked when adding totally new
 * elements to list. These elements will be appended to the last
 * of the BitList.
 * <p>
 * An example of BitList:
 * originList:  A  B  C  D  E             (5 elements)
 * rootSet:     x  v  x  v  v
 * 0  1  0  1  1             (5 elements)
 * tailList:                   F  G  H    (3 elements)
 * resultList:     B     D  E  F  G  H    (6 elements)
 *
 * @param <E>
 * @since 3.0
 */
public class BitList<E> extends AbstractList<E> implements Cloneable {
    /** 根节点集合。 */
    private final BitSet rootSet;

    /** 由 {@link #clear} 更新，{@link #getOriginList} 读取。 */
    private volatile List<E> originList;

    /** 空值列表。保存 {@link #emptyList} 返回的值。 */
    private static final BitList emptyList = new BitList(Collections.emptyList());

    /** 保存 {@link #getTailList} 返回的值。 */
    private volatile List<E> tailList = null;

    /**
     * 沿用本类的构造流程，以 {@code originList, false} 作为委托参数。
     */
    public BitList(List<E> originList) {
        this(originList, false);
    }

    /**
     * 使用{@code originList}、空值 创建 {@code BitList}。
     *
     * @param empty 空值
     */
    public BitList(List<E> originList, boolean empty) {
        if (originList instanceof BitList) {
            this.originList = ((BitList<E>) originList).getOriginList();
            this.tailList = ((BitList<E>) originList).getTailList();
        } else {
            this.originList = originList;
        }
        this.rootSet = new BitSet();
        if (!empty) {
            this.rootSet.set(0, originList.size());
        } else {
            this.tailList = null;
        }
    }

    /**
     * 构造时保存{@code originList}、{@code tailList}。
     *
     * @param empty 空值
     */
    public BitList(List<E> originList, boolean empty, List<E> tailList) {
        this.originList = originList;
        this.rootSet = new BitSet();
        if (!empty) {
            this.rootSet.set(0, originList.size());
        }
        this.tailList = tailList;
    }

    /**
     * 构造时保存{@code originList}、根节点集合、{@code tailList}。
     *
     * @param rootSet 根节点集合
     */
    public BitList(List<E> originList, BitSet rootSet, List<E> tailList) {
        this.originList = originList;
        this.rootSet = rootSet;
        this.tailList = tailList;
    }

    // Provided by BitList only
    /**
     * 返回字段 {@code originList}。
     */
    public synchronized List<E> getOriginList() {
        return originList;
    }

    /**
     * 添加下标。具体调用 {@code this.rootSet.set(index)}。
     *
     * @param index 下标
     */
    public synchronized void addIndex(int index) {
        this.rootSet.set(index);
    }

    /**
     * 结果取自 {@code this.originList.size()}。
     */
    public synchronized int totalSetSize() {
        return this.originList.size();
    }

    /**
     * 检查当前状态。判定条件为 {@code this.rootSet.get(index)}。
     *
     * @param index 下标
     * @return 条件是否成立
     */
    public synchronized boolean indexExist(int index) {
        return this.rootSet.get(index);
    }

    /**
     * 结果取自 {@code this.originList.get(index)}。
     *
     * @param index 下标
     */
    public synchronized E getByIndex(int index) {
        return this.originList.get(index);
    }

    /**
     * 相关处理委托给 {@code resultSet.set}。
     *
     * And operation between two bitList.
     *
     * @param target target bitList
     * @return this bitList only contains elements contained in both lists
     */
    public synchronized BitList<E> and(BitList<E> target) {
        if (originList == target.originList) {
            rootSet.and(target.rootSet);
        } else {
            BitSet resultSet = new BitSet();
            for (int bitIndex = rootSet.nextSetBit(0); bitIndex >= 0; bitIndex = rootSet.nextSetBit(bitIndex + 1)) {
                if (target.contains(originList.get(bitIndex))) {
                    resultSet.set(bitIndex);
                }
            }
            rootSet.clear();
            rootSet.or(resultSet);
        }
        if (CollectionUtils.isNotEmpty(tailList)) {
            tailList.removeIf(e -> !target.contains(e));
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code rootSet.clone}。
     *
     * @param target 目标
     */
    public synchronized BitList<E> or(BitList<E> target) {
        BitSet resultSet = (BitSet) rootSet.clone();
        resultSet.or(target.rootSet);
        return new BitList<>(originList, resultSet, tailList);
    }

    /**
     * 检查当前状态。判定条件为 {@code CollectionUtils.isNotEmpty(tailList)}。
     *
     * @return 条件是否成立
     */
    public synchronized boolean hasMoreElementInTailList() {
        return CollectionUtils.isNotEmpty(tailList);
    }

    /**
     * 返回字段 {@code tailList}。
     */
    public synchronized List<E> getTailList() {
        return tailList;
    }

    /**
     * 通过 {@code tailList} 追加条目。
     */
    public synchronized void addToTailList(E e) {
        if (tailList == null) {
            tailList = new LinkedList<>();
        }
        tailList.add(e);
    }

    /**
     * 相关处理委托给 {@code rootSet.cardinality}。
     */
    public synchronized E randomSelectOne() {
        int originSize = originList.size();
        int tailSize = tailList != null ? tailList.size() : 0;
        int totalSize = originSize + tailSize;
        int cardinality = rootSet.cardinality();

        // example 1 : origin size is 1000, cardinality is 50, rate is 1/20. 20 * 2 = 40 < 50, try random select
        // example 2 : origin size is 1000, cardinality is 25, rate is 1/40. 40 * 2 = 80 > 50, directly use iterator
        int rate = originSize / cardinality;
        if (rate <= cardinality * 2) {
            int count = rate * 5;
            for (int i = 0; i < count; i++) {
                int random = ThreadLocalRandom.current().nextInt(totalSize);
                if (random < originSize) {
                    if (rootSet.get(random)) {
                        return originList.get(random);
                    }
                } else {
                    return tailList.get(random - originSize);
                }
            }
        }
        return get(ThreadLocalRandom.current().nextInt(cardinality + tailSize));
    }

    /**
     * 读取空值列表。
     */
    @SuppressWarnings("unchecked")
    public static <T> BitList<T> emptyList() {
        return emptyList;
    }

    // Provided by JDK List interface
    /**
     * 相关处理委托给 {@code rootSet.cardinality}。
     */
    @Override
    public synchronized int size() {
        return rootSet.cardinality() + (CollectionUtils.isNotEmpty(tailList) ? tailList.size() : 0);
    }

    /**
     * 相关处理委托给 {@code originList.indexOf}。
     *
     * @return 条件是否成立
     */
    @Override
    public synchronized boolean contains(Object o) {
        int idx = originList.indexOf(o);
        return (idx >= 0 && rootSet.get(idx)) || (CollectionUtils.isNotEmpty(tailList) && tailList.contains(o));
    }

    /**
     * 新建并返回 {@code BitListIterator}。返回用于遍历当前集合的迭代器。
     */
    @Override
    public synchronized Iterator<E> iterator() {
        return new BitListIterator<>(this, 0);
    }

    /**
     * 相关处理委托给 {@code rootSet.set}。
     *
     * If the element to added is appeared in originList even if it is not in rootSet,
     * directly set its index in rootSet to true. (This may change the order of elements.)
     * <p>
     * If the element is not contained in originList, allocate tailList and add to tailList.
     * <p>
     * Notice: It is not recommended adding duplicated element.
     *
     * @return 条件是否成立
     */
    @Override
    public synchronized boolean add(E e) {
        int index = originList.indexOf(e);
        if (index > -1) {
            rootSet.set(index);
            return true;
        } else {
            if (tailList == null) {
                tailList = new LinkedList<>();
            }
            return tailList.add(e);
        }
    }

    /**
     * {@code CollectionUtils.isNotEmpty(tailList)} 成立时返回 {@code tailList.remove(o)}。
     * 相关处理委托给 {@code rootSet.set}。
     *
     * If the element to added is appeared in originList,
     * directly set its index in rootSet to false. (This may change the order of elements.)
     * <p>
     * If the element is not contained in originList, try to remove from tailList.
     *
     * @return 条件是否成立
     */
    @Override
    public synchronized boolean remove(Object o) {
        int idx = originList.indexOf(o);
        if (idx > -1 && rootSet.get(idx)) {
            rootSet.set(idx, false);
            return true;
        }
        if (CollectionUtils.isNotEmpty(tailList)) {
            return tailList.remove(o);
        }
        return false;
    }

    /**
     * 执行期间清空 {@code rootSet}。
     *
     * Caution: This operation will clear originList for removing references purpose.
     * This may change the default behaviour when adding new element later.
     */
    @Override
    public synchronized void clear() {
        rootSet.clear();
        // to remove references
        originList = Collections.emptyList();
        if (CollectionUtils.isNotEmpty(tailList)) {
            tailList = null;
        }
    }

    /**
     * {@code index < 0} 成立时抛出 {@code IndexOutOfBoundsException}。
     * 相关处理委托给 {@code rootSet.cardinality}。
     *
     * @param index 下标
     */
    @Override
    public synchronized E get(int index) {
        int bitIndex = -1;
        if (index < 0) {
            throw new IndexOutOfBoundsException();
        }
        if (index >= rootSet.cardinality()) {
            if (CollectionUtils.isNotEmpty(tailList)) {
                return tailList.get(index - rootSet.cardinality());
            } else {
                throw new IndexOutOfBoundsException();
            }
        } else {
            for (int i = 0; i <= index; i++) {
                bitIndex = rootSet.nextSetBit(bitIndex + 1);
            }
            return originList.get(bitIndex);
        }
    }

    /**
     * 通过 {@code tailList} 移除相应条目。
     *
     * @param index 下标
     */
    @Override
    public synchronized E remove(int index) {
        int bitIndex = -1;
        if (index >= rootSet.cardinality()) {
            if (CollectionUtils.isNotEmpty(tailList)) {
                return tailList.remove(index - rootSet.cardinality());
            } else {
                throw new IndexOutOfBoundsException();
            }
        } else {
            for (int i = 0; i <= index; i++) {
                bitIndex = rootSet.nextSetBit(bitIndex + 1);
            }
            rootSet.set(bitIndex, false);
            return originList.get(bitIndex);
        }
    }

    /**
     * 相关处理委托给 {@code rootSet.cardinality}。
     */
    @Override
    public synchronized int indexOf(Object o) {
        int bitIndex = -1;
        for (int i = 0; i < rootSet.cardinality(); i++) {
            bitIndex = rootSet.nextSetBit(bitIndex + 1);
            if (originList.get(bitIndex).equals(o)) {
                return i;
            }
        }
        if (CollectionUtils.isNotEmpty(tailList)) {
            int indexInTailList = tailList.indexOf(o);
            if (indexInTailList != -1) {
                return indexInTailList + rootSet.cardinality();
            } else {
                return -1;
            }
        }
        return -1;
    }

    /**
     * 内部调用 {@link #addToTailList}。
     *
     * @return 条件是否成立
     */
    @Override
    @SuppressWarnings("unchecked")
    public synchronized boolean addAll(Collection<? extends E> c) {
        if (c instanceof BitList) {
            rootSet.or(((BitList<? extends E>) c).rootSet);
            if (((BitList<? extends E>) c).hasMoreElementInTailList()) {
                for (E e : ((BitList<? extends E>) c).tailList) {
                    addToTailList(e);
                }
            }
            return true;
        }
        return super.addAll(c);
    }

    /**
     * 相关处理委托给 {@code tailList.lastIndexOf}。
     */
    @Override
    public synchronized int lastIndexOf(Object o) {
        int bitIndex = -1;
        int index = -1;
        if (CollectionUtils.isNotEmpty(tailList)) {
            int indexInTailList = tailList.lastIndexOf(o);
            if (indexInTailList > -1) {
                return indexInTailList + rootSet.cardinality();
            }
        }
        for (int i = 0; i < rootSet.cardinality(); i++) {
            bitIndex = rootSet.nextSetBit(bitIndex + 1);
            if (originList.get(bitIndex).equals(o)) {
                index = i;
            }
        }
        return index;
    }

    /**
     * 判断空值条件是否成立。
     * 判定条件为 {@code this.rootSet.isEmpty() && CollectionUtils.isEmpty(tailList)}。
     *
     * @return 条件是否成立
     */
    @Override
    public synchronized boolean isEmpty() {
        return this.rootSet.isEmpty() && CollectionUtils.isEmpty(tailList);
    }

    /**
     * 新建并返回 {@code BitListIterator}。
     */
    @Override
    public synchronized ListIterator<E> listIterator() {
        return new BitListIterator<>(this, 0);
    }

    /**
     * 新建并返回 {@code BitListIterator}。
     *
     * @param index 下标
     */
    @Override
    public synchronized ListIterator<E> listIterator(int index) {
        return new BitListIterator<>(this, index);
    }

    /**
     * 内部调用 {@link #size}。
     */
    @Override
    public synchronized BitList<E> subList(int fromIndex, int toIndex) {
        BitSet resultSet = (BitSet) rootSet.clone();
        List<E> copiedTailList = tailList == null ? null : new LinkedList<>(tailList);
        if (toIndex < size()) {
            if (toIndex < rootSet.cardinality()) {
                copiedTailList = null;
                resultSet.set(toIndex, resultSet.length(), false);
            } else {
                copiedTailList =
                        copiedTailList == null ? null : copiedTailList.subList(0, toIndex - rootSet.cardinality());
            }
        }
        if (fromIndex > 0) {
            if (fromIndex < rootSet.cardinality()) {
                resultSet.set(0, fromIndex, false);
            } else {
                resultSet.clear();
                copiedTailList = copiedTailList == null
                        ? null
                        : copiedTailList.subList(fromIndex - rootSet.cardinality(), copiedTailList.size());
            }
        }
        return new BitList<>(originList, resultSet, copiedTailList);
    }

    /**
     * 消费者的候选地址路由中的 {@code BitListIterator}。承接 {@code ListIterator} 的约定。
     */
    public static class BitListIterator<E> implements ListIterator<E> {
        /** 在 {@link #hasNext} 中通过 {@code hasMoreElementInTailList} 访问的 {@code BitList}。 */
        private BitList<E> bitList;

        /** 下标。保存 {@link #previousIndex} 返回的值。 */
        private int index;

        /** 由 {@link #remove} 移除条目的{@code ListIterator<E>}。 */
        private ListIterator<E> tailListIterator;

        private int curBitIndex = -1;
        private boolean isInTailList = false;
        private int lastReturnedIndex = -1;

        /**
         * 构造时保存{@code bitList}。
         *
         * @param index 下标
         */
        public BitListIterator(BitList<E> bitList, int index) {
            this.bitList = bitList;
            this.index = index - 1;
            for (int i = 0; i < index; i++) {
                if (!isInTailList) {
                    curBitIndex = bitList.rootSet.nextSetBit(curBitIndex + 1);
                    if (curBitIndex == -1) {
                        if (CollectionUtils.isNotEmpty(bitList.tailList)) {
                            isInTailList = true;
                            tailListIterator = bitList.tailList.listIterator();
                            tailListIterator.next();
                        } else {
                            break;
                        }
                    }
                } else {
                    tailListIterator.next();
                }
            }
        }

        /**
         * 检查当前对象是否包含下一项。
         * {@code isInTailList} 成立时返回 {@code tailListIterator.hasNext()}。
         *
         * @return 条件是否成立
         */
        @Override
        public synchronized boolean hasNext() {
            if (isInTailList) {
                return tailListIterator.hasNext();
            } else {
                int nextBit = bitList.rootSet.nextSetBit(curBitIndex + 1);
                if (nextBit == -1) {
                    return bitList.hasMoreElementInTailList();
                } else {
                    return true;
                }
            }
        }

        /**
         * 相关处理委托给 {@code tailListIterator.hasNext}。
         */
        @Override
        public synchronized E next() {
            if (isInTailList) {
                if (tailListIterator.hasNext()) {
                    index += 1;
                    lastReturnedIndex = index;
                }
                return tailListIterator.next();
            } else {
                int nextBitIndex = bitList.rootSet.nextSetBit(curBitIndex + 1);
                if (nextBitIndex == -1) {
                    if (bitList.hasMoreElementInTailList()) {
                        tailListIterator = bitList.tailList.listIterator();
                        isInTailList = true;
                        index += 1;
                        lastReturnedIndex = index;
                        return tailListIterator.next();
                    } else {
                        throw new NoSuchElementException();
                    }
                } else {
                    index += 1;
                    lastReturnedIndex = index;
                    curBitIndex = nextBitIndex;
                    return bitList.originList.get(nextBitIndex);
                }
            }
        }

        /**
         * 检查当前对象是否包含上一个。相关处理委托给 {@code tailListIterator.hasPrevious}。
         *
         * @return 条件是否成立
         */
        @Override
        public synchronized boolean hasPrevious() {
            if (isInTailList) {
                boolean hasPreviousInTailList = tailListIterator.hasPrevious();
                if (hasPreviousInTailList) {
                    return true;
                } else {
                    return bitList.rootSet.previousSetBit(bitList.rootSet.size()) != -1;
                }
            } else {
                return curBitIndex != -1;
            }
        }

        /**
         * 相关处理委托给 {@code tailListIterator.hasPrevious}。
         */
        @Override
        public synchronized E previous() {
            if (isInTailList) {
                boolean hasPreviousInTailList = tailListIterator.hasPrevious();
                if (hasPreviousInTailList) {
                    lastReturnedIndex = index;
                    index -= 1;
                    return tailListIterator.previous();
                } else {
                    int lastIndexInBit = bitList.rootSet.previousSetBit(bitList.rootSet.size());
                    if (lastIndexInBit == -1) {
                        throw new NoSuchElementException();
                    } else {
                        isInTailList = false;
                        curBitIndex = bitList.rootSet.previousSetBit(lastIndexInBit - 1);
                        lastReturnedIndex = index;
                        index -= 1;
                        return bitList.originList.get(lastIndexInBit);
                    }
                }
            } else {
                if (curBitIndex == -1) {
                    throw new NoSuchElementException();
                }
                int nextBitIndex = curBitIndex;
                curBitIndex = bitList.rootSet.previousSetBit(curBitIndex - 1);
                lastReturnedIndex = index;
                index -= 1;
                return bitList.originList.get(nextBitIndex);
            }
        }

        /**
         * 其中检查当前对象是否包含下一项的步骤交给 {@link #hasNext}。
         */
        @Override
        public synchronized int nextIndex() {
            return hasNext() ? index + 1 : index;
        }

        /**
         * 读取下标。
         */
        @Override
        public synchronized int previousIndex() {
            return index;
        }

        /**
         * {@code lastReturnedIndex == -1} 成立时抛出 {@code IllegalStateException}。
         * 通过 {@code tailListIterator} 移除相应条目。
         */
        @Override
        public synchronized void remove() {
            if (lastReturnedIndex == -1) {
                throw new IllegalStateException();
            } else {
                if (lastReturnedIndex >= bitList.rootSet.cardinality()) {
                    tailListIterator.remove();
                } else {
                    int bitIndex = -1;
                    for (int i = 0; i <= lastReturnedIndex; i++) {
                        bitIndex = bitList.rootSet.nextSetBit(bitIndex + 1);
                    }
                    bitList.rootSet.set(bitIndex, false);
                }
            }
            if (lastReturnedIndex <= index) {
                index -= 1;
            }
        }

        @Override
        public synchronized void set(E e) {
            throw new UnsupportedOperationException("Set method is not supported in BitListIterator!");
        }

        @Override
        public synchronized void add(E e) {
            throw new UnsupportedOperationException("Add method is not supported in BitListIterator!");
        }
    }

    /**
     * 内部调用 {@link #size}。
     */
    public synchronized ArrayList<E> cloneToArrayList() {
        if (rootSet.cardinality() == originList.size() && (CollectionUtils.isEmpty(tailList))) {
            return new ArrayList<>(originList);
        }
        ArrayList<E> arrayList = new ArrayList<>(size());
        arrayList.addAll(this);
        return arrayList;
    }

    /**
     * 新建并返回 {@code BitList}。建立此对象的副本。
     */
    @Override
    public synchronized BitList<E> clone() {
        return new BitList<>(
                originList, (BitSet) rootSet.clone(), tailList == null ? null : new LinkedList<>(tailList));
    }
}
