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

import org.apache.dubbo.remoting.http12.HttpRequest;

import java.util.Objects;

/**
 * REST 请求到处理方法的映射中的包装器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition} 的约定。
 */
@SuppressWarnings("unchecked")
public final class ConditionWrapper implements Condition<ConditionWrapper, HttpRequest> {

    /** 保存 {@link #getCondition} 返回的值。 */
    private final Condition<Object, HttpRequest> condition;

    /**
     * 使用{@code condition} 创建 {@code ConditionWrapper}。
     */
    private ConditionWrapper(Condition<?, HttpRequest> condition) {
        this.condition = (Condition<Object, HttpRequest>) Objects.requireNonNull(condition);
    }

    public static ConditionWrapper wrap(Condition<?, HttpRequest> condition) {
        return condition instanceof ConditionWrapper ? (ConditionWrapper) condition : new ConditionWrapper(condition);
    }

    /**
     * 新建并返回 {@code ConditionWrapper}。
     *
     * @param other 比较对象
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#combine
     */
    @Override
    public ConditionWrapper combine(ConditionWrapper other) {
        return new ConditionWrapper((Condition<?, HttpRequest>) condition.combine(other.condition));
    }

    /**
     * 相关处理委托给 {@code condition.match}。
     *
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#match
     */
    @Override
    public ConditionWrapper match(HttpRequest request) {
        Condition<?, HttpRequest> match = (Condition<?, HttpRequest>) condition.match(request);
        return match == null ? null : new ConditionWrapper(match);
    }

    /**
     * 按本类型的自然顺序与另一对象比较。比较对象为空时返回 {@code -1}。
     *
     * @param other 比较对象
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#compareTo
     */
    @Override
    public int compareTo(ConditionWrapper other, HttpRequest request) {
        if (other == null) {
            return -1;
        }
        return condition.compareTo(other.condition, request);
    }

    /**
     * 返回字段 {@code condition}。
     */
    public Condition<Object, HttpRequest> getCondition() {
        return condition;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code condition.hashCode()}。
     */
    @Override
    public int hashCode() {
        return condition.hashCode();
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
        if (obj == null || obj.getClass() != ConditionWrapper.class) {
            return false;
        }
        return condition.equals(((ConditionWrapper) obj).condition);
    }

    /**
     * 转换为字符串。结果取自 {@code condition.toString()}。
     */
    @Override
    public String toString() {
        return condition.toString();
    }
}
