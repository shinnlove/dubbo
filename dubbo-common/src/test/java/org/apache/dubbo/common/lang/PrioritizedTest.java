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
package org.apache.dubbo.common.lang;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Test;

import static java.util.Arrays.asList;
import static java.util.Collections.sort;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link org.apache.dubbo.common.lang.Prioritized} 的测试。
 * 可从 {@code testConstants} 查看测试输入和断言。
 *
 * {@link Prioritized} Test
 *
 * @since 2.7.5
 */
class PrioritizedTest {

    /**
     * 核对 {@code Prioritized.MAX_PRIORITY} 的结果，预期为 {@code Integer.MIN_VALUE}。
     */
    @Test
    void testConstants() {
        assertEquals(Integer.MAX_VALUE, Prioritized.MIN_PRIORITY);
        assertEquals(Integer.MIN_VALUE, Prioritized.MAX_PRIORITY);
    }

    @Test
    void testGetPriority() {
        assertEquals(Prioritized.NORMAL_PRIORITY, new Prioritized() {}.getPriority());
    }

    /**
     * 核对 {@code list} 的结果，预期为 {@code copy}。
     */
    @Test
    void testComparator() {

        List<Object> list = new LinkedList<>();

        // All Prioritized
        list.add(of(1));
        list.add(of(2));
        list.add(of(3));

        List<Object> copy = new LinkedList<>(list);

        sort(list, Prioritized.COMPARATOR);

        assertEquals(copy, list);

        // MIX non-Prioritized and Prioritized
        list.clear();

        list.add(1);
        list.add(of(2));
        list.add(of(1));

        sort(list, Prioritized.COMPARATOR);

        copy = asList(of(1), of(2), 1);

        assertEquals(copy, list);

        // All non-Prioritized
        list.clear();
        list.add(1);
        list.add(2);
        list.add(3);

        sort(list, Prioritized.COMPARATOR);

        copy = asList(1, 2, 3);

        assertEquals(copy, list);
    }

    /**
     * 新建并返回 {@code PrioritizedValue}。
     *
     * @param value 值
     */
    public static PrioritizedValue of(int value) {
        return new PrioritizedValue(value);
    }

    /**
     * 测试使用的 {@code PrioritizedValue}，以 {@link org.apache.dubbo.common.lang.Prioritized} 作为协作契约。
     */
    static class PrioritizedValue implements Prioritized {

        /** 保存 {@link #getPriority} 返回的值。 */
        private final int value;

        /**
         * 构造时保存值。
         *
         * @param value 值
         */
        private PrioritizedValue(int value) {
            this.value = value;
        }

        /**
         * 读取值。
         *
         * @return 优先级
         */
        @Override
        public int getPriority() {
            return value;
        }

        /**
         * 转换为字符串。结果取自 {@code String.valueOf(value)}。
         */
        @Override
        public String toString() {
            return String.valueOf(value);
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PrioritizedValue)) return false;
            PrioritizedValue that = (PrioritizedValue) o;
            return value == that.value;
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(value)}。
         */
        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }
}
