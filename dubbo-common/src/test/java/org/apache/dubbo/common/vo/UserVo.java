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
package org.apache.dubbo.common.vo;

import java.util.Objects;

public class UserVo {
    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 由 {@link #setAddr} 更新，{@link #getAddr} 读取。 */
    private String addr;

    /** 由 {@link #setAge} 更新，{@link #getAge} 读取。 */
    private int age;

    /**
     * 构造时保存名称、{@code addr}、{@code age}。
     *
     * @param name 名称
     */
    public UserVo(String name, String addr, int age) {
        this.name = name;
        this.addr = addr;
        this.age = age;
    }

    public UserVo() {}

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
     * 返回字段 {@code addr}。
     */
    public String getAddr() {
        return addr;
    }

    /**
     * 将 {@code addr} 保存到字段 {@code addr}。
     */
    public void setAddr(String addr) {
        this.addr = addr;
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
     * 新建并返回 {@code UserVo}。读取实例。
     *
     * @return 实例
     */
    public static UserVo getInstance() {
        return new UserVo("dubbo", "hangzhou", 10);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "UserVo{" + "name='" + name + '\'' + ", addr='" + addr + '\'' + ", age=" + age + '}';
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
        UserVo userVo = (UserVo) o;
        return age == userVo.age && Objects.equals(name, userVo.name) && Objects.equals(addr, userVo.addr);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(name, addr, age)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, addr, age);
    }
}
