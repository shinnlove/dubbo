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
import java.util.Arrays;

/**
 * 测试使用的 {@code SerializablePerson}，以 {@code Serializable} 作为协作契约。
 */
public class SerializablePerson implements Serializable {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /** 由 {@link #setOneByte} 更新，{@link #getOneByte} 读取。 */
    byte oneByte = 123;

    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name = "name1";

    /** 由 {@link #setAge} 更新，{@link #getAge} 读取。 */
    private int age = 11;

    /** 由 {@link #setValue} 更新，{@link #getValue} 读取。 */
    private String[] value = {"value1", "value2"};

    /**
     * 使用描述、{@code adult} 创建 {@code SerializablePerson}。
     *
     * @param description 描述
     */
    public SerializablePerson(char description, boolean adult) {}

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
     * 返回字段 {@code oneByte}。
     */
    public byte getOneByte() {
        return oneByte;
    }

    /**
     * 将 {@code b} 保存到字段 {@code oneByte}。
     */
    public void setOneByte(byte b) {
        this.oneByte = b;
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
     * 读取值。
     *
     * @return 值
     */
    public String[] getValue() {
        return value;
    }

    /**
     * 设置值。
     *
     * @param value 值
     */
    public void setValue(String[] value) {
        this.value = value;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return String.format("Person name(%s) age(%d) byte(%s) [value=%s]", name, age, oneByte, Arrays.toString(value));
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + age;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + Arrays.hashCode(value);
        return result;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;
        SerializablePerson other = (SerializablePerson) obj;
        if (age != other.age) return false;
        if (name == null) {
            if (other.name != null) return false;
        } else if (!name.equals(other.name)) return false;
        if (!Arrays.equals(value, other.value)) return false;
        return true;
    }
}
