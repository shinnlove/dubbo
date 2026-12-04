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

import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.common.utils.CollectionUtils;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 保存REST 请求到处理方法的映射所需的名称、值、{@code negated}。相关操作从 {@code parse} 进入。
 */
public final class NameValueExpression {

    /** 名称。保存 {@link #getName} 返回的值。 */
    private final String name;

    /** 值。保存 {@link #getValue} 返回的值。 */
    private final String value;

    private final boolean negated;

    /**
     * 构造时保存名称、值、{@code negated}。
     *
     * @param name 名称
     * @param value 值
     */
    private NameValueExpression(String name, String value, boolean negated) {
        this.name = name;
        this.value = value;
        this.negated = negated;
    }

    /**
     * 构造时保存名称、值。
     *
     * @param name 名称
     * @param value 值
     */
    public NameValueExpression(String name, String value) {
        this.name = name;
        this.value = value;
        negated = false;
    }

    /**
     * {@code ArrayUtils.isEmpty(params)} 成立时返回 {@code Collections.emptySet()}。
     * 通过 {@code expressions} 追加条目。
     *
     * @param params 参数集合
     */
    public static Set<NameValueExpression> parse(String... params) {
        if (ArrayUtils.isEmpty(params)) {
            return Collections.emptySet();
        }
        int len = params.length;
        Set<NameValueExpression> expressions = CollectionUtils.newHashSet(len);
        for (String param : params) {
            expressions.add(parse(param));
        }
        return expressions;
    }

    /**
     * 相关处理委托给 {@code expr.indexOf}。
     */
    public static NameValueExpression parse(String expr) {
        int index = expr.indexOf('=');
        if (index == -1) {
            boolean negated = expr.indexOf('!') == 0;
            return new NameValueExpression(negated ? expr.substring(1) : expr, null, negated);
        } else {
            boolean negated = index > 0 && expr.charAt(index - 1) == '!';
            return new NameValueExpression(
                    negated ? expr.substring(0, index - 1) : expr.substring(0, index),
                    expr.substring(index + 1),
                    negated);
        }
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 读取值。
     *
     * @return 值
     */
    public String getValue() {
        return value;
    }

    /**
     * 相关处理委托给 {@code nameFn.test}。
     *
     * @return 条件是否成立
     */
    public boolean match(Predicate<String> nameFn, Function<String, String> valueFn) {
        boolean matched;
        if (value == null) {
            matched = nameFn.test(name);
        } else {
            matched = Objects.equals(valueFn.apply(name), value);
        }
        return matched != negated;
    }

    /**
     * 检查当前状态。判定条件为 {@code match(n -> valueFn.apply(n) != null, valueFn)}。
     *
     * @return 条件是否成立
     */
    public boolean match(Function<String, String> valueFn) {
        return match(n -> valueFn.apply(n) != null, valueFn);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(name, value, negated)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, value, negated);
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
        if (obj == null || obj.getClass() != NameValueExpression.class) {
            return false;
        }
        NameValueExpression other = (NameValueExpression) obj;
        return negated == other.negated && Objects.equals(name, other.name) && Objects.equals(value, other.value);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return name + (negated ? "!=" : "=") + value;
    }
}
