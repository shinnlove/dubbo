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

import java.lang.reflect.Field;

/**
 * 预编译元数据中的 {@code FieldDescriber}。
 * 承接 {@link org.apache.dubbo.aot.api.MemberDescriber} 的约定。
 *
 * A describer that describes the need for reflection on a {@link Field}.
 */
public class FieldDescriber extends MemberDescriber {
    /**
     * 将 {@code name} 传给父类构造器。
     *
     * @param name 名称
     */
    protected FieldDescriber(String name) {
        super(name);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code super.hashCode()}。
     */
    @Override
    public int hashCode() {
        return super.hashCode();
    }

    /**
     * 按本类型的相等规则比较两个对象。判定条件为 {@code super.equals(obj)}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }
}
