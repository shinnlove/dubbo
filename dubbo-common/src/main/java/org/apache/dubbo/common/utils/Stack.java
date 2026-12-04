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

import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.List;

/**
 * 保存框架公共工具所需的{@code mSize}、{@code mElements}。
 *
 * Stack.
 */
public class Stack<E> {
    /** 由 {@link #clear} 更新，{@link #size} 读取。 */
    private int mSize = 0;

    /** 由 {@link #push} 更新的{@code List<E>}。 */
    private final List<E> mElements = new ArrayList<>();

    public Stack() {}

    /**
     * 相关处理委托给 {@code mElements.set}。
     *
     * push.
     *
     * @param ele
     */
    public void push(E ele) {
        if (mElements.size() > mSize) {
            mElements.set(mSize, ele);
        } else {
            mElements.add(ele);
        }
        mSize++;
    }

    /**
     * {@code mSize == 0} 成立时抛出 {@code EmptyStackException}。
     * 相关处理委托给 {@code mElements.set}。
     *
     * pop.
     *
     * @return the last element.
     */
    public E pop() {
        if (mSize == 0) {
            throw new EmptyStackException();
        }
        return mElements.set(--mSize, null);
    }

    /**
     * {@code mSize == 0} 成立时抛出 {@code EmptyStackException}。
     *
     * peek.
     *
     * @return the last element.
     */
    public E peek() {
        if (mSize == 0) {
            throw new EmptyStackException();
        }
        return mElements.get(mSize - 1);
    }

    /**
     * {@code index >= mSize || index + mSize < 0} 成立时抛出 {@code IndexOutOfBoundsException}。
     *
     * get.
     *
     * @param index index.
     * @return element.
     */
    public E get(int index) {
        if (index >= mSize || index + mSize < 0) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + mSize);
        }

        return index < 0 ? mElements.get(index + mSize) : mElements.get(index);
    }

    /**
     * {@code index >= mSize || index + mSize < 0} 成立时抛出 {@code IndexOutOfBoundsException}。
     * 相关处理委托给 {@code mElements.set}。
     *
     * set.
     *
     * @param index index.
     * @param value element.
     * @return old element.
     */
    public E set(int index, E value) {
        if (index >= mSize || index + mSize < 0) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + mSize);
        }

        return mElements.set(index < 0 ? index + mSize : index, value);
    }

    /**
     * {@code index >= mSize || index + mSize < 0} 成立时抛出 {@code IndexOutOfBoundsException}。
     * 通过 {@code mElements} 移除相应条目。
     *
     * remove.
     *
     * @param index
     * @return element
     */
    public E remove(int index) {
        if (index >= mSize || index + mSize < 0) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + mSize);
        }

        E ret = mElements.remove(index < 0 ? index + mSize : index);
        mSize--;
        return ret;
    }

    /**
     * 返回字段 {@code mSize}。
     *
     * get stack size.
     *
     * @return size.
     */
    public int size() {
        return mSize;
    }

    /**
     * 判断空值条件是否成立。判定条件为 {@code mSize == 0}。
     *
     * is empty.
     *
     * @return empty or not.
     */
    public boolean isEmpty() {
        return mSize == 0;
    }

    /**
     * 将 {@code 0} 保存到字段 {@code mSize}。
     *
     * clear stack.
     */
    public void clear() {
        mSize = 0;
        mElements.clear();
    }
}
