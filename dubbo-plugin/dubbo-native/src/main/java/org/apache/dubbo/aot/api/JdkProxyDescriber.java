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
package org.apache.dubbo.aot.api;

import java.util.List;
import java.util.Objects;

/**
 * 预编译元数据中的 {@code JdkProxyDescriber}。
 * 承接 {@link org.apache.dubbo.aot.api.ConditionalDescriber} 的约定。
 *
 * A describer that describes the need for a JDK interface-based {@link java.lang.reflect.Proxy}.
 */
public class JdkProxyDescriber implements ConditionalDescriber {

    /** 保存 {@link #getProxiedInterfaces} 返回的值。 */
    private final List<String> proxiedInterfaces;

    /** 保存 {@link #getReachableType} 返回的值。 */
    private final String reachableType;

    /**
     * 构造时保存{@code proxiedInterfaces}、{@code reachableType}。
     */
    public JdkProxyDescriber(List<String> proxiedInterfaces, String reachableType) {
        this.proxiedInterfaces = proxiedInterfaces;
        this.reachableType = reachableType;
    }

    /**
     * 返回字段 {@code proxiedInterfaces}。
     */
    public List<String> getProxiedInterfaces() {
        return proxiedInterfaces;
    }

    /**
     * 返回字段 {@code reachableType}。
     *
     * @see org.apache.dubbo.aot.api.ConditionalDescriber#getReachableType
     */
    @Override
    public String getReachableType() {
        return reachableType;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        JdkProxyDescriber that = (JdkProxyDescriber) o;
        return Objects.equals(proxiedInterfaces, that.proxiedInterfaces)
                && Objects.equals(reachableType, that.reachableType);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(proxiedInterfaces, reachableType)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(proxiedInterfaces, reachableType);
    }
}
