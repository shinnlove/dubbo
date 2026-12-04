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
package org.apache.dubbo.remoting.api;

import org.apache.dubbo.remoting.buffer.ChannelBuffer;

import java.util.HashMap;
import java.util.Map;

/**
 * 远程通信的接口。调用方可通过 {@code detect} 使用这一契约。
 *
 * Determine incoming bytes belong to the specific protocol.
 */
public interface ProtocolDetector {

    /**
     * 实现 {@code detect} 时以{@code in}为输入，返回 {@code Result} 类型的结果。
     *
     * @return 此次调用的 Dubbo 结果
     */
    Result detect(ChannelBuffer in);

    /**
     * 保存远程通信所需的标志、{@code detectContext}。
     */
    class Result {

        /** 标志。保存 {@link #flag} 返回的值。 */
        private final Flag flag;

        /** {@code detectContext}的索引，映射类型为 {@code Map<String, String>}。 */
        private final Map<String, String> detectContext = new HashMap<>(4);

        /**
         * 构造时保存标志。
         *
         * @param flag 标志
         */
        private Result(Flag flag) {
            this.flag = flag;
        }

        /**
         * 设置属性。具体调用 {@code this.detectContext.put(key, value)}。
         *
         * @param key 键
         * @param value 值
         */
        public void setAttribute(String key, String value) {
            this.detectContext.put(key, value);
        }

        /**
         * 读取属性。结果取自 {@code this.detectContext.get(key)}。
         *
         * @param key 键
         * @return 属性
         */
        public String getAttribute(String key) {
            return this.detectContext.get(key);
        }

        /**
         * 移除属性。具体调用 {@code this.detectContext.remove(key)}。
         *
         * @param key 键
         */
        public void removeAttribute(String key) {
            this.detectContext.remove(key);
        }

        /**
         * 读取标志。
         */
        public Flag flag() {
            return flag;
        }

        /**
         * 新建并返回 {@code Result}。
         *
         * @return 此次调用的 Dubbo 结果
         */
        public static Result recognized() {
            return new Result(Flag.RECOGNIZED);
        }

        /**
         * 新建并返回 {@code Result}。
         *
         * @return 此次调用的 Dubbo 结果
         */
        public static Result unrecognized() {
            return new Result(Flag.UNRECOGNIZED);
        }

        /**
         * 新建并返回 {@code Result}。
         *
         * @return 此次调用的 Dubbo 结果
         */
        public static Result needMoreData() {
            return new Result(Flag.NEED_MORE_DATA);
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code flag.hashCode()}。
         */
        @Override
        public int hashCode() {
            return flag.hashCode();
        }

        /**
         * 按本类型的相等规则比较两个对象。
         * 判定条件为 {@code obj instanceof Result && flag == ((Result) obj).flag}。
         *
         * @param obj 对象
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object obj) {
            return obj instanceof Result && flag == ((Result) obj).flag;
        }
    }

    /**
     * 远程通信使用的枚举。
     * 可选值包括 {@code RECOGNIZED}、{@code UNRECOGNIZED}、{@code NEED_MORE_DATA}。
     */
    enum Flag {
        RECOGNIZED,
        UNRECOGNIZED,
        NEED_MORE_DATA
    }

    /**
     * 结果取自 {@code buffer.getByte(buffer.readerIndex() + index)}。
     *
     * @param buffer 缓冲区
     * @param index 下标
     */
    default int getByteByIndex(ChannelBuffer buffer, int index) {
        return buffer.getByte(buffer.readerIndex() + index);
    }

    /**
     * 内部调用 {@link #getByteByIndex}。
     *
     * @param buffer 缓冲区
     * @param length 长度
     * @return 条件是否成立
     */
    default boolean prefixMatch(char[][] prefixes, ChannelBuffer buffer, int length) {

        int[] ints = new int[length];
        for (int i = 0; i < length; i++) {
            ints[i] = getByteByIndex(buffer, i);
        }

        // prefix match
        for (char[] prefix : prefixes) {

            boolean matched = true;
            for (int j = 0; j < length; j++) {
                if (prefix[j] != ints[j]) {
                    matched = false;
                    break;
                }
            }

            if (matched) {
                return true;
            }
        }
        return false;
    }
}
