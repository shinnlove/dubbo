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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.HttpUtils;
import org.apache.dubbo.remoting.http12.message.MediaType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * 保存REST 请求到处理方法的映射所需的类型、{@code subType}、{@code negated}。
 * 相关操作从 {@code parse} 进入。
 */
public final class MediaTypeExpression implements Comparable<MediaTypeExpression> {

    public static final MediaTypeExpression ALL = new MediaTypeExpression(MediaType.WILDCARD, MediaType.WILDCARD);
    public static final List<MediaTypeExpression> ALL_LIST = Collections.singletonList(ALL);

    public static final Comparator<MediaTypeExpression> COMPARATOR = (m1, m2) -> {
        int comparison = compareQuality(m1, m2);
        if (comparison != 0) {
            return comparison;
        }

        comparison = compareType(m1.type, m2.type);
        if (comparison != Integer.MIN_VALUE) {
            return comparison;
        }

        comparison = compareType(m1.subType, m2.subType);
        return comparison == Integer.MIN_VALUE ? 0 : comparison;
    };

    public static final Comparator<MediaTypeExpression> QUALITY_COMPARATOR = MediaTypeExpression::compareQuality;

    /** 类型。保存 {@link #getType} 返回的值。 */
    private final String type;

    /** 保存 {@link #getSubType} 返回的值。 */
    private final String subType;

    private final boolean negated;

    /** 保存 {@link #getQuality} 返回的值。 */
    private final float quality;

    /**
     * 构造时保存类型、{@code subType}、{@code quality}。
     *
     * @param type 类型
     */
    private MediaTypeExpression(String type, String subType, float quality, boolean negated) {
        this.type = type;
        this.subType = subType;
        this.quality = quality;
        this.negated = negated;
    }

    /**
     * 构造时保存类型、{@code subType}。
     *
     * @param type 类型
     */
    public MediaTypeExpression(String type, String subType) {
        this.type = type;
        this.subType = subType;
        quality = 1.0F;
        negated = false;
    }

    /**
     * 通过 {@code mediaTypes} 追加条目。
     */
    public static List<MediaType> toMediaTypes(List<MediaTypeExpression> expressions) {
        int size = expressions.size();
        List<MediaType> mediaTypes = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            MediaTypeExpression expr = expressions.get(i);
            mediaTypes.add(new MediaType(expr.getType(), expr.getSubType()));
        }
        return mediaTypes;
    }

    /**
     * {@code StringUtils.isEmpty(expr)} 成立时返回 {@code null}。
     * 相关处理委托给 {@code expr.indexOf}。
     */
    public static MediaTypeExpression parse(String expr) {
        boolean negated;
        if (expr.indexOf('!') == 0) {
            negated = true;
            expr = expr.substring(1);
        } else {
            negated = false;
        }
        if (StringUtils.isEmpty(expr)) {
            return null;
        }

        int index = expr.indexOf(';');
        String mimeType = (index == -1 ? expr : expr.substring(0, index)).trim();
        if (MediaType.WILDCARD.equals(mimeType)) {
            mimeType = "*/*";
        }
        int subIndex = mimeType.indexOf('/');
        if (subIndex == -1 || subIndex == mimeType.length() - 1) {
            return null;
        }
        String type = mimeType.substring(0, subIndex);
        String subType = mimeType.substring(subIndex + 1);
        if (MediaType.WILDCARD.equals(type) && !MediaType.WILDCARD.equals(subType)) {
            return null;
        }

        return new MediaTypeExpression(type, subType, HttpUtils.parseQuality(expr, index), negated);
    }

    /**
     * 比较类型。{@code type1IsWildcard && !type2IsWildcard} 成立时返回 {@code 1}。
     */
    private static int compareType(String type1, String type2) {
        boolean type1IsWildcard = MediaType.WILDCARD.equals(type1);
        boolean type2IsWildcard = MediaType.WILDCARD.equals(type2);
        if (type1IsWildcard && !type2IsWildcard) {
            return 1;
        }
        if (type2IsWildcard && !type1IsWildcard) {
            return -1;
        }
        if (!type1.equals(type2)) {
            return 0;
        }
        return Integer.MIN_VALUE;
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public String getType() {
        return type;
    }

    /**
     * 返回字段 {@code subType}。
     */
    public String getSubType() {
        return subType;
    }

    /**
     * 返回字段 {@code quality}。
     */
    public float getQuality() {
        return quality;
    }

    /**
     * 结果取自 {@code Float.compare(m2.quality, m1.quality)}。
     */
    private static int compareQuality(MediaTypeExpression m1, MediaTypeExpression m2) {
        return Float.compare(m2.quality, m1.quality);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code type.equalsIgnoreCase(other.type) && subType.equalsIgnoreCase(other.subType)}。
     *
     * @param other 比较对象
     * @return 条件是否成立
     */
    public boolean typesEquals(MediaTypeExpression other) {
        return type.equalsIgnoreCase(other.type) && subType.equalsIgnoreCase(other.subType);
    }

    /**
     * 检查当前状态。判定条件为 {@code matchMediaType(other) != negated}。
     *
     * @param other 比较对象
     * @return 条件是否成立
     */
    public boolean match(MediaTypeExpression other) {
        return matchMediaType(other) != negated;
    }

    /**
     * 匹配媒体类型。比较对象为空时返回 {@code false}。
     *
     * @param other 比较对象
     * @return 条件是否成立
     */
    private boolean matchMediaType(MediaTypeExpression other) {
        if (other == null) {
            return false;
        }
        if (isWildcardType()) {
            return true;
        }
        if (type.equals(other.type)) {
            if (subType.equals(other.subType)) {
                return true;
            }
            if (isWildcardSubtype()) {
                int plusIdx = subType.lastIndexOf('+');
                if (plusIdx == -1) {
                    return true;
                }
                int otherPlusIdx = other.subType.indexOf('+');
                if (otherPlusIdx != -1) {
                    String subTypeNoSuffix = subType.substring(0, plusIdx);
                    String subTypeSuffix = subType.substring(plusIdx + 1);
                    String otherSubtypeSuffix = other.subType.substring(otherPlusIdx + 1);
                    return subTypeSuffix.equals(otherSubtypeSuffix) && MediaType.WILDCARD.equals(subTypeNoSuffix);
                }
            }
        }
        return false;
    }

    /**
     * 检查当前状态。判定条件为 {@code compatibleWithMediaType(other) != negated}。
     *
     * @param other 比较对象
     * @return 条件是否成立
     */
    public boolean compatibleWith(MediaTypeExpression other) {
        return compatibleWithMediaType(other) != negated;
    }

    /**
     * 比较对象为空时返回 {@code false}。内部调用 {@link #isWildcardType}。
     *
     * @param other 比较对象
     * @return 条件是否成立
     */
    private boolean compatibleWithMediaType(MediaTypeExpression other) {
        if (other == null) {
            return false;
        }
        if (isWildcardType() || other.isWildcardType()) {
            return true;
        }
        if (type.equals(other.type)) {
            if (subType.equalsIgnoreCase(other.subType)) {
                return true;
            }
            if (isWildcardSubtype() || other.isWildcardSubtype()) {
                if (subType.equals(MediaType.WILDCARD) || other.subType.equals(MediaType.WILDCARD)) {
                    return true;
                }
                String thisSuffix = getSubtypeSuffix();
                String otherSuffix = other.getSubtypeSuffix();
                if (isWildcardSubtype() && thisSuffix != null) {
                    return (thisSuffix.equals(other.subType) || thisSuffix.equals(otherSuffix));
                }
                if (other.isWildcardSubtype() && otherSuffix != null) {
                    return (subType.equals(otherSuffix) || otherSuffix.equals(thisSuffix));
                }
            }
        }
        return false;
    }

    /**
     * 检查当前状态。判定条件为 {@code MediaType.WILDCARD.equals(type)}。
     *
     * @return 条件是否成立
     */
    private boolean isWildcardType() {
        return MediaType.WILDCARD.equals(type);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code MediaType.WILDCARD.equals(subType) || subType.startsWith("*+")}。
     *
     * @return 条件是否成立
     */
    private boolean isWildcardSubtype() {
        return MediaType.WILDCARD.equals(subType) || subType.startsWith("*+");
    }

    /**
     * {@code suffixIndex != -1} 成立时返回 {@code subType.substring(suffixIndex + 1)}。
     * 相关处理委托给 {@code subType.lastIndexOf}。
     */
    private String getSubtypeSuffix() {
        int suffixIndex = subType.lastIndexOf('+');
        if (suffixIndex != -1) {
            return subType.substring(suffixIndex + 1);
        }
        return null;
    }

    /**
     * 按本类型的自然顺序与另一对象比较。结果取自 {@code COMPARATOR.compare(this, other)}。
     *
     * @param other 比较对象
     */
    @Override
    public int compareTo(MediaTypeExpression other) {
        return COMPARATOR.compare(this, other);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(type, subType, negated, quality)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(type, subType, negated, quality);
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || obj.getClass() != MediaTypeExpression.class) {
            return false;
        }
        MediaTypeExpression other = (MediaTypeExpression) obj;
        return negated == other.negated
                && Float.compare(quality, other.quality) == 0
                && Objects.equals(type, other.type)
                && Objects.equals(subType, other.subType);
    }

    /**
     * 转换为字符串。相关处理委托给 {@code sb.append}。
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (negated) {
            sb.append('!');
        }
        sb.append(type).append('/').append(subType);
        if (quality != 1.0F) {
            sb.append(";q=").append(quality);
        }
        return sb.toString();
    }
}
