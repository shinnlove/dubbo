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

import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 预编译元数据中的 {@code ExecutableDescriber}。
 * 承接 {@link org.apache.dubbo.aot.api.MemberDescriber} 的约定。
 *
 * A describer that describes the need for reflection on a {@link Executable}.
 */
public class ExecutableDescriber extends MemberDescriber {

    /** 方法的形参类型数组。保存 {@link #getParameterTypes} 返回的值。 */
    private final List<String> parameterTypes;

    /** 模式。保存 {@link #getMode} 返回的值。 */
    private final ExecutableMode mode;

    /**
     * 将初始化委托给另一构造重载。
     *
     * @param mode 模式
     */
    public ExecutableDescriber(Constructor<?> constructor, ExecutableMode mode) {
        this(
                "<init>",
                Arrays.stream(constructor.getParameterTypes())
                        .map(Class::getName)
                        .collect(Collectors.toList()),
                mode);
    }

    /**
     * 构造时保存方法的形参类型数组、模式。
     *
     * @param name 名称
     * @param parameterTypes 方法的形参类型数组
     * @param mode 模式
     */
    public ExecutableDescriber(String name, List<String> parameterTypes, ExecutableMode mode) {
        super(name);
        this.parameterTypes = parameterTypes;
        this.mode = mode;
    }

    /**
     * 读取方法的形参类型数组。
     *
     * @return 方法的形参类型数组
     */
    public List<String> getParameterTypes() {
        return parameterTypes;
    }

    /**
     * 读取模式。
     *
     * @return 模式
     */
    public ExecutableMode getMode() {
        return mode;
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
        ExecutableDescriber that = (ExecutableDescriber) o;
        return Objects.equals(parameterTypes, that.parameterTypes) && mode == that.mode;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(parameterTypes, mode)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(parameterTypes, mode);
    }
}
