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
package org.apache.dubbo.remoting.http12.netty4;

import java.util.Iterator;
import java.util.Map.Entry;

/**
 * HTTP 消息与传输中的 {@code StringValueIterator}。承接 {@code Iterator} 的约定。
 */
public final class StringValueIterator implements Iterator<Entry<CharSequence, String>> {

    /** 由 {@link #remove} 移除条目的{@code Iterator<Entry<CharSequence, CharSequence>>}。 */
    private final Iterator<Entry<CharSequence, CharSequence>> iterator;

    /**
     * 构造时保存{@code iterator}。
     */
    public StringValueIterator(Iterator<Entry<CharSequence, CharSequence>> iterator) {
        this.iterator = iterator;
    }

    /**
     * 检查当前对象是否包含下一项。判定条件为 {@code iterator.hasNext()}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean hasNext() {
        return iterator.hasNext();
    }

    /**
     * 新建并返回 {@code ValueEntry}。
     */
    @Override
    public Entry<CharSequence, String> next() {
        return new ValueEntry(iterator.next());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code iterator.remove()}。
     */
    @Override
    public void remove() {
        iterator.remove();
    }

    /**
     * HTTP 消息与传输中的 {@code ValueEntry}。承接 {@code Entry} 的约定。
     */
    private static final class ValueEntry implements Entry<CharSequence, String> {

        /** 条目。 */
        private final Entry<CharSequence, CharSequence> entry;

        /** 值。保存 {@link #getValue} 返回的值。 */
        private String value;

        /**
         * 构造时保存条目。
         *
         * @param entry 条目
         */
        ValueEntry(Entry<CharSequence, CharSequence> entry) {
            this.entry = entry;
        }

        /**
         * 读取键。结果取自 {@code entry.getKey()}。
         *
         * @return 键
         */
        @Override
        public CharSequence getKey() {
            return entry.getKey();
        }

        /**
         * 读取值。相关处理委托给 {@code entry.getValue}。
         *
         * @return 值
         */
        @Override
        public String getValue() {
            if (value == null) {
                CharSequence cs = entry.getValue();
                if (cs != null) {
                    value = cs.toString();
                }
            }
            return value;
        }

        /**
         * 设置值。其中读取值的步骤交给 {@link #getValue}。
         *
         * @param value 值
         */
        @Override
        public String setValue(String value) {
            String old = getValue();
            entry.setValue(value);
            return old;
        }

        /**
         * 转换为字符串。结果取自 {@code entry.toString()}。
         */
        @Override
        public String toString() {
            return entry.toString();
        }
    }
}
