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
package org.apache.dubbo.common.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * 测试使用的 {@code User}，以 {@code Serializable} 作为协作契约。
 *
 * this class has no nullary constructor and some field is primitive
 */
public class User implements Serializable {
    /** 由 {@link #setAge} 更新，{@link #getAge} 读取。 */
    private int age;

    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /**
     * 构造时保存{@code age}、名称。
     *
     * @param name 名称
     */
    public User(int age, String name) {
        this.age = age;
        this.name = name;
    }

    /**
     * 返回字段 {@code age}。
     */
    public int getAge() {
        return age;
    }

    /**
     * 将 {@code age} 保存到字段 {@code age}。
     */
    public void setAge(int age) {
        this.age = age;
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
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 转换为字符串。结果取自 {@code String.format("User name(%s) age(%d) ", name, age)}。
     */
    @Override
    public String toString() {
        return String.format("User name(%s) age(%d) ", name, age);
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
        User user = (User) o;
        if (name == null) {
            if (user.name != null) {
                return false;
            }
        } else if (!name.equals(user.name)) {
            return false;
        }
        return Objects.equals(age, user.age);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(age, name)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(age, name);
    }
}
