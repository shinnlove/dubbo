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
package org.apache.dubbo.rpc.protocol.tri.rest.util;

import java.nio.charset.StandardCharsets;

import io.netty.util.internal.MathUtil;
import io.netty.util.internal.PlatformDependent;

/**
 * 保存Triple 协议调用所需的值、偏移量、长度。
 *
 * Zero-copy string as map key.
 */
public final class KeyString implements CharSequence {

    public static final KeyString EMPTY = new KeyString("");

    /** 值。保存 {@link #array} 返回的值。 */
    private final byte[] value;

    /** 偏移量。保存 {@link #offset} 返回的值。 */
    private final int offset;

    /** 长度。保存 {@link #length} 返回的值。 */
    private final int length;

    private final boolean caseSensitive;

    private int hash;

    /**
     * 沿用本类的构造流程，以 {@code value, false} 作为委托参数。
     *
     * @param value 值
     */
    public KeyString(CharSequence value) {
        this(value, false);
    }

    /**
     * 构造时保存{@code caseSensitive}。
     *
     * @param value 值
     */
    public KeyString(CharSequence value, boolean caseSensitive) {
        this.value = toBytes(value);
        offset = 0;
        length = this.value.length;
        this.caseSensitive = caseSensitive;
    }

    /**
     * 构造时保存值、偏移量、{@code caseSensitive}。
     *
     * @param value 值
     * @param start 启动
     */
    private KeyString(byte[] value, int start, int end, boolean caseSensitive) {
        this.value = value;
        offset = start;
        length = end - start;
        this.caseSensitive = caseSensitive;
    }

    /**
     * 读取长度。
     */
    @Override
    public int length() {
        return length;
    }

    /**
     * {@code index < 0 || index >= length} 成立时抛出 {@code IndexOutOfBoundsException}。
     * 相关处理委托给 {@code PlatformDependent.getByte}。
     *
     * @param index 下标
     */
    @Override
    public char charAt(int index) {
        if (index < 0 || index >= length) {
            throw new IndexOutOfBoundsException("index: " + index + " must be in the range [0," + length + ")");
        }
        return (char) (PlatformDependent.getByte(value, index + offset) & 0xFF);
    }

    /**
     * 读取值。
     */
    public byte[] array() {
        return value;
    }

    /**
     * 读取偏移量。
     */
    public int offset() {
        return offset;
    }

    /**
     * 结果取自 {@code subSequence(start, length)}。
     *
     * @param start 启动
     */
    public KeyString subSequence(int start) {
        return subSequence(start, length);
    }

    /**
     * {@code MathUtil.isOutOfBounds(start, end - start, len)} 成立时抛出 {@code IndexOutOfBoundsException}。
     * 相关处理委托给 {@code MathUtil.isOutOfBounds}。
     *
     * @param start 启动
     */
    public KeyString subSequence(int start, int end) {
        int len = length;
        if (end < 0) {
            end = len;
        }
        if (MathUtil.isOutOfBounds(start, end - start, len)) {
            throw new IndexOutOfBoundsException(
                    "expected: 0 <= start(" + start + ") <= end (" + end + ") <= len(" + len + ')');
        }
        if (start == 0 && end == len) {
            return this;
        }
        if (end == start) {
            return EMPTY;
        }
        return new KeyString(value, start + offset, end + offset, caseSensitive);
    }

    public int indexOf(char ch, int start) {
        if (ch < 256) {
            if (start < 0) {
                start = 0;
            }
            byte b = (byte) ch;
            byte[] value = this.value;
            int offset = this.offset;
            for (int i = start + offset, len = length + offset; i < len; i++) {
                if (value[i] == b) {
                    return i - offset;
                }
            }
        }
        return -1;
    }

    public int lastIndexOf(char ch, int start) {
        if (ch < 256) {
            if (start < 0 || start >= length) {
                start = length - 1;
            }
            byte b = (byte) ch;
            byte[] value = this.value;
            int offset = this.offset;
            for (int i = offset + start; i >= offset; i--) {
                if (value[i] == b) {
                    return i - offset;
                }
            }
        }
        return -1;
    }

    /**
     * 检查当前状态。判定条件为 {@code regionMatches(start, other, 0, other.length())}。
     *
     * @param start 启动
     * @param other 比较对象
     * @return 条件是否成立
     */
    public boolean regionMatches(int start, KeyString other) {
        return regionMatches(start, other, 0, other.length());
    }

    /**
     * 比较对象为空时抛出 {@code NullPointerException}。内部调用 {@link #length}。
     *
     * @param start 启动
     * @param other 比较对象
     * @param otherStart 比较对象启动
     * @param length 长度
     * @return 条件是否成立
     */
    public boolean regionMatches(int start, KeyString other, int otherStart, int length) {
        if (other == null) {
            throw new NullPointerException("other");
        }
        if (otherStart < 0 || length > other.length() - otherStart) {
            return false;
        }
        if (start < 0 || length > length() - start) {
            return false;
        }
        if (caseSensitive) {
            return PlatformDependent.equals(value, offset, other.value, other.offset, length);
        }
        byte[] value = this.value, otherValue = other.value;
        byte a, b;
        for (int i = start + offset, j = otherStart + other.offset, end = i + length; i < end; i++, j++) {
            a = value[i];
            b = otherValue[j];
            if (a == b || toLowerCase(a) == toLowerCase(b)) {
                continue;
            }
            return false;
        }
        return true;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。相关处理委托给 {@code PlatformDependent.hashCodeAscii}。
     */
    @Override
    public int hashCode() {
        int h = hash;
        if (h == 0) {
            h = PlatformDependent.hashCodeAscii(value, offset, length);
            hash = h;
        }
        return h;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     * {@code obj == null || obj.getClass() != KeyString.class} 成立时返回 {@code false}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj.getClass() != KeyString.class) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        KeyString other = (KeyString) obj;
        int len = length;
        if (len != other.length) {
            return false;
        }
        if (caseSensitive) {
            return PlatformDependent.equals(value, offset, other.value, other.offset, len);
        }
        byte[] value = this.value, otherValue = other.value;
        byte a, b;
        for (int i = offset, j = other.offset, end = i + len; i < end; i++, j++) {
            a = value[i];
            b = otherValue[j];
            if (a == b || toLowerCase(a) == toLowerCase(b)) {
                continue;
            }
            return false;
        }
        return true;
    }

    /**
     * 转换为字符串。结果取自 {@code toString(0, length)}。
     */
    @Override
    public String toString() {
        return toString(0, length);
    }

    /**
     * 转换为字符串。结果取自 {@code toString(start, length)}。
     *
     * @param start 启动
     */
    public String toString(int start) {
        return toString(start, length);
    }

    /**
     * 转换为字符串。{@code count == 0} 成立时返回 {@code ""}。
     *
     * @param start 启动
     */
    @SuppressWarnings("deprecation")
    public String toString(int start, int end) {
        int len = length;
        if (end == -1) {
            end = len;
        }
        int count = end - start;
        if (count == 0) {
            return "";
        }
        if (MathUtil.isOutOfBounds(start, count, len)) {
            throw new IndexOutOfBoundsException(
                    "expected: " + "0 <= start(" + start + ") <= srcIdx + count(" + count + ") <= srcLen(" + len + ')');
        }
        return new String(value, 0, start + offset, count);
    }

    /**
     * 转换为字节数据。
     * {@code value.getClass() == String.class} 成立时返回 {@code ((String) value).getBytes(StandardCharsets.ISO_8859_1)}。
     *
     * @param value 值
     */
    private static byte[] toBytes(CharSequence value) {
        if (value.getClass() == String.class) {
            return ((String) value).getBytes(StandardCharsets.ISO_8859_1);
        }
        int len = value.length();
        byte[] array = PlatformDependent.allocateUninitializedArray(len);
        for (int i = 0; i < len; i++) {
            char c = value.charAt(i);
            array[i] = (byte) (c > 255 ? '?' : c);
        }
        return array;
    }

    /**
     * 返回路径中使用 {@code value >= 'A' && value <= 'Z' ? (byte) (value + 32) : value} 作为结果。
     *
     * @param value 值
     */
    private static byte toLowerCase(byte value) {
        return value >= 'A' && value <= 'Z' ? (byte) (value + 32) : value;
    }
}
