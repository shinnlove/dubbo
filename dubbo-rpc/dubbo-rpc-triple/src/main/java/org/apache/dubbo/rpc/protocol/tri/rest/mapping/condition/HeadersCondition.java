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

import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpRequest;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * REST 请求到处理方法的映射中的 {@code HeadersCondition}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition} 的约定。
 */
public final class HeadersCondition implements Condition<HeadersCondition, HttpRequest> {

    /** 由 构造函数 添加元素的{@code Set<NameValueExpression>}。 */
    private final Set<NameValueExpression> expressions;

    /**
     * 使用首部集合 创建 {@code HeadersCondition}。
     *
     * @param headers 首部集合
     */
    public HeadersCondition(String... headers) {
        Set<NameValueExpression> expressions = null;
        if (headers != null) {
            for (String header : headers) {
                NameValueExpression expr = NameValueExpression.parse(header);
                String name = expr.getName();
                if (HttpHeaderNames.ACCEPT.getName().equalsIgnoreCase(name)
                        || HttpHeaderNames.CONTENT_TYPE.getName().equalsIgnoreCase(name)) {
                    continue;
                }
                if (expressions == null) {
                    expressions = new LinkedHashSet<>();
                }
                expressions.add(expr);
            }
        }
        this.expressions = expressions == null ? Collections.emptySet() : expressions;
    }

    /**
     * 构造时保存{@code expressions}。
     */
    private HeadersCondition(Set<NameValueExpression> expressions) {
        this.expressions = expressions;
    }

    /**
     * 相关处理委托给 {@code set.addAll}。
     *
     * @param other 比较对象
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#combine
     */
    @Override
    public HeadersCondition combine(HeadersCondition other) {
        Set<NameValueExpression> set = new LinkedHashSet<>(expressions);
        set.addAll(other.expressions);
        return new HeadersCondition(set);
    }

    /**
     * 相关处理委托给 {@code expression.match}。
     *
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#match
     */
    @Override
    public HeadersCondition match(HttpRequest request) {
        for (NameValueExpression expression : expressions) {
            if (!expression.match(request::hasHeader, request::header)) {
                return null;
            }
        }
        return this;
    }

    /**
     * 按本类型的自然顺序与另一对象比较。
     * 结果取自 {@code other.expressions.size() - expressions.size()}。
     *
     * @param other 比较对象
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#compareTo
     */
    @Override
    public int compareTo(HeadersCondition other, HttpRequest request) {
        return other.expressions.size() - expressions.size();
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code expressions.hashCode()}。
     */
    @Override
    public int hashCode() {
        return expressions.hashCode();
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
        if (obj == null || obj.getClass() != HeadersCondition.class) {
            return false;
        }
        return expressions.equals(((HeadersCondition) obj).expressions);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "HeadersCondition{headers=" + expressions + '}';
    }
}
