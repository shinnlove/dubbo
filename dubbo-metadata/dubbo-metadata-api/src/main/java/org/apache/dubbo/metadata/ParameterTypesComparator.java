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
package org.apache.dubbo.metadata;

import java.util.Arrays;

/**
 * 保存服务元数据所需的方法的形参类型数组。
 */
public class ParameterTypesComparator {

    /** 方法的形参类型数组。 */
    private Class[] parameterTypes;

    /**
     * 构造时保存方法的形参类型数组。
     *
     * @param parameterTypes 方法的形参类型数组
     */
    public ParameterTypesComparator(Class[] parameterTypes) {
        this.parameterTypes = parameterTypes;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParameterTypesComparator that = (ParameterTypesComparator) o;
        return Arrays.equals(parameterTypes, that.parameterTypes);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Arrays.hashCode(parameterTypes)}。
     */
    @Override
    public int hashCode() {
        return Arrays.hashCode(parameterTypes);
    }

    /**
     * 新建并返回 {@code ParameterTypesComparator}。读取实例。
     *
     * @param parameterTypes 方法的形参类型数组
     * @return 实例
     */
    public static ParameterTypesComparator getInstance(Class[] parameterTypes) {
        return new ParameterTypesComparator(parameterTypes);
    }
}
