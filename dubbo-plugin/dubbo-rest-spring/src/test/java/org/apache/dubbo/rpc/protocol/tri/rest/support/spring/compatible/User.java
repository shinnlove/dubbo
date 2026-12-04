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
package org.apache.dubbo.rpc.protocol.tri.rest.support.spring.compatible;

import java.io.Serializable;
import java.util.Objects;

/**
 * 测试使用的 {@code User}，以 {@code Serializable} 作为协作契约。
 *
 * User Entity
 *
 * @since 2.7.6
 */
public class User implements Serializable {

    /** 由 {@link #setId} 更新，{@link #getId} 读取。 */
    private Long id;

    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 由 {@link #setAge} 更新，{@link #getAge} 读取。 */
    private Integer age;

    /**
     * 读取标识。
     *
     * @return 标识
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置标识。
     *
     * @param id 标识
     */
    public void setId(Long id) {
        this.id = id;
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
     * 返回字段 {@code age}。
     */
    public Integer getAge() {
        return age;
    }

    /**
     * 将 {@code age} 保存到字段 {@code age}。
     */
    public void setAge(Integer age) {
        this.age = age;
    }

    /**
     * 读取实例。相关处理委托给 {@code user.setAge}。
     *
     * @return 实例
     */
    public static User getInstance() {
        User user = new User();
        user.setAge(18);
        user.setName("dubbo");
        user.setId(404l);
        return user;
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
        User user = (User) o;
        return Objects.equals(id, user.id) && Objects.equals(name, user.name) && Objects.equals(age, user.age);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(id, name, age)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, name, age);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "User{" + "id=" + id + ", name='" + name + '\'' + ", age=" + age + '}';
    }
}
