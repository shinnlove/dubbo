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

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.apache.dubbo.remoting.http12.HttpMethods.GET;
import static org.apache.dubbo.remoting.http12.HttpMethods.HEAD;
import static org.apache.dubbo.remoting.http12.HttpMethods.OPTIONS;

/**
 * REST 请求到处理方法的映射中的 {@code MethodsCondition}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition} 的约定。
 */
public final class MethodsCondition implements Condition<MethodsCondition, HttpRequest> {

    /** 方法集合。保存 {@link #getMethods} 返回的值。 */
    private final Set<String> methods;

    /**
     * 使用方法集合 创建 {@code MethodsCondition}。
     *
     * @param methods 方法集合
     */
    public MethodsCondition(String... methods) {
        this.methods = new HashSet<>(Arrays.asList(methods));
    }

    /**
     * 构造时保存方法集合。
     *
     * @param methods 方法集合
     */
    private MethodsCondition(Set<String> methods) {
        this.methods = methods;
    }

    /**
     * 读取方法集合。
     *
     * @return 方法集合
     */
    public Set<String> getMethods() {
        return methods;
    }

    /**
     * 相关处理委托给 {@code set.addAll}。
     *
     * @param other 比较对象
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#combine
     */
    @Override
    public MethodsCondition combine(MethodsCondition other) {
        Set<String> set = new HashSet<>(methods);
        set.addAll(other.methods);
        return new MethodsCondition(set);
    }

    /**
     * {@code methods.contains(method)} 成立时返回 {@code new MethodsCondition(method)}。
     * 相关处理委托给 {@code request.method}。
     *
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#match
     */
    @Override
    public MethodsCondition match(HttpRequest request) {
        String method = request.method();

        if (OPTIONS.is(method)) {
            if (request.hasHeader("origin") && request.hasHeader("access-control-request-method")) {
                return new MethodsCondition(OPTIONS.name());
            } else {
                return this;
            }
        }

        if (methods.contains(method)) {
            return new MethodsCondition(method);
        }

        if (HEAD.is(method) && methods.contains(GET.name())) {
            return new MethodsCondition(GET.name());
        }

        return null;
    }

    /**
     * 按本类型的自然顺序与另一对象比较。
     * {@code other.methods.size() != methods.size()} 成立时返回 {@code other.methods.size() - methods.size()}。
     *
     * @param other 比较对象
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#compareTo
     */
    @Override
    public int compareTo(MethodsCondition other, HttpRequest request) {
        if (other.methods.size() != methods.size()) {
            return other.methods.size() - methods.size();
        }
        if (methods.size() == 1) {
            if (methods.contains(HEAD.name()) && other.methods.contains(GET.name())) {
                return -1;
            }
            if (methods.contains(GET.name()) && other.methods.contains(HEAD.name())) {
                return 1;
            }
        }
        return 0;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code methods.hashCode()}。
     */
    @Override
    public int hashCode() {
        return methods.hashCode();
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
        if (obj == null || obj.getClass() != MethodsCondition.class) {
            return false;
        }
        return methods.equals(((MethodsCondition) obj).methods);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "MethodsCondition{methods=" + methods + '}';
    }
}
