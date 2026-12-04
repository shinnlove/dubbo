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
import java.util.ResourceBundle;

/**
 * 预编译元数据中的 {@code ResourceBundleDescriber}。
 * 承接 {@link org.apache.dubbo.aot.api.ConditionalDescriber} 的约定。
 *
 * A describer that describes the need to access a {@link ResourceBundle}.
 */
public class ResourceBundleDescriber implements ConditionalDescriber {

    /** 名称。保存 {@link #getName} 返回的值。 */
    private final String name;

    /** 保存 {@link #getLocales} 返回的值。 */
    private final List<String> locales;

    /** 保存 {@link #getReachableType} 返回的值。 */
    private final String reachableType;

    /**
     * 构造时保存名称、{@code locales}、{@code reachableType}。
     *
     * @param name 名称
     */
    public ResourceBundleDescriber(String name, List<String> locales, String reachableType) {
        this.name = name;
        this.locales = locales;
        this.reachableType = reachableType;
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
     * 返回字段 {@code locales}。
     */
    public List<String> getLocales() {
        return locales;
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
        ResourceBundleDescriber that = (ResourceBundleDescriber) o;
        return name.equals(that.name) && locales.equals(that.locales) && reachableType.equals(that.reachableType);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(name, locales, reachableType)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, locales, reachableType);
    }
}
