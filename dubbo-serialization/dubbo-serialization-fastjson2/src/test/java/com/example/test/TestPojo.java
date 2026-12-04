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
package com.example.test;

import java.io.Serializable;
import java.util.Objects;

/**
 * 测试使用的 {@code TestPojo}，以 {@code Serializable} 作为协作契约。
 */
public class TestPojo implements Serializable {
    /** 测试使用的数据。 */
    private final String data;

    /**
     * 构造时保存数据。
     *
     * @param data 数据
     */
    public TestPojo(String data) {
        this.data = data;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        throw new IllegalAccessError();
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
        TestPojo testPojo = (TestPojo) o;
        return Objects.equals(data, testPojo.data);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(data)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(data);
    }
}
