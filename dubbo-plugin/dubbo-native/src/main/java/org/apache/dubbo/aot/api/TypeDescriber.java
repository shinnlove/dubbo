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

import java.util.Set;

/**
 * 预编译元数据中的 {@code TypeDescriber}。
 * 承接 {@link org.apache.dubbo.aot.api.ConditionalDescriber} 的约定。
 *
 * A describer that describes the need for reflection on a type.
 */
public class TypeDescriber implements ConditionalDescriber {

    /** 名称。保存 {@link #getName} 返回的值。 */
    private final String name;

    /** 保存 {@link #getReachableType} 返回的值。 */
    private final String reachableType;

    /** 字段集合。保存 {@link #getFields} 返回的值。 */
    private final Set<FieldDescriber> fields;

    /** 保存 {@link #getConstructors} 返回的值。 */
    private final Set<ExecutableDescriber> constructors;

    /** 方法集合。保存 {@link #getMethods} 返回的值。 */
    private final Set<ExecutableDescriber> methods;

    /** 保存 {@link #getMemberCategories} 返回的值。 */
    private final Set<MemberCategory> memberCategories;

    /**
     * 构造时保存名称、{@code reachableType}、字段集合。
     */
    public TypeDescriber(
            String name,
            String reachableType,
            Set<FieldDescriber> fields,
            Set<ExecutableDescriber> constructors,
            Set<ExecutableDescriber> methods,
            Set<MemberCategory> memberCategories) {
        this.name = name;
        this.reachableType = reachableType;
        this.fields = fields;
        this.constructors = constructors;
        this.methods = methods;
        this.memberCategories = memberCategories;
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
     * 返回字段 {@code memberCategories}。
     */
    public Set<MemberCategory> getMemberCategories() {
        return memberCategories;
    }

    /**
     * 读取字段集合。
     *
     * @return 字段集合
     */
    public Set<FieldDescriber> getFields() {
        return fields;
    }

    /**
     * 返回字段 {@code constructors}。
     */
    public Set<ExecutableDescriber> getConstructors() {
        return constructors;
    }

    /**
     * 读取方法集合。
     *
     * @return 方法集合
     */
    public Set<ExecutableDescriber> getMethods() {
        return methods;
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
}
