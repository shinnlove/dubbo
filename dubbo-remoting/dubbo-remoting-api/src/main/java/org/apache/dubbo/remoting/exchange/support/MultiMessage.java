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
package org.apache.dubbo.remoting.exchange.support;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * 保存请求与应答的关联所需的{@code messages}。相关操作从 {@code createFromCollection} 进入。
 *
 * @see org.apache.dubbo.remoting.transport.MultiMessageHandler
 */
public final class MultiMessage implements Iterable {

    /** 由 {@link #addMessage} 添加元素的列表。 */
    private final List messages = new ArrayList();

    private MultiMessage() {}

    /**
     * 相关处理委托给 {@code result.addMessages}。
     *
     * @param collection 集合
     */
    public static MultiMessage createFromCollection(Collection collection) {
        MultiMessage result = new MultiMessage();
        result.addMessages(collection);
        return result;
    }

    /**
     * 结果取自 {@code createFromCollection(Arrays.asList(args))}。
     *
     * @param args 实参数组
     */
    public static MultiMessage createFromArray(Object... args) {
        return createFromCollection(Arrays.asList(args));
    }

    /**
     * 新建并返回 {@code MultiMessage}。
     */
    public static MultiMessage create() {
        return new MultiMessage();
    }

    /**
     * 添加消息。具体调用 {@code messages.add(msg)}。
     *
     * @param msg 消息
     */
    public void addMessage(Object msg) {
        messages.add(msg);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code messages.addAll(collection)}。
     *
     * @param collection 集合
     */
    public void addMessages(Collection collection) {
        messages.addAll(collection);
    }

    /**
     * 结果取自 {@code Collections.unmodifiableCollection(messages)}。
     */
    public Collection getMessages() {
        return Collections.unmodifiableCollection(messages);
    }

    /**
     * 结果取自 {@code messages.size()}。
     */
    public int size() {
        return messages.size();
    }

    /**
     * 结果取自 {@code messages.get(index)}。
     *
     * @param index 下标
     */
    public Object get(int index) {
        return messages.get(index);
    }

    /**
     * 判断空值条件是否成立。判定条件为 {@code messages.isEmpty()}。
     *
     * @return 条件是否成立
     */
    public boolean isEmpty() {
        return messages.isEmpty();
    }

    /**
     * 执行期间清空 {@code messages}。
     */
    public Collection removeMessages() {
        Collection result = Collections.unmodifiableCollection(messages);
        messages.clear();
        return result;
    }

    /**
     * 返回用于遍历当前集合的迭代器。结果取自 {@code messages.iterator()}。
     */
    @Override
    public Iterator iterator() {
        return messages.iterator();
    }
}
