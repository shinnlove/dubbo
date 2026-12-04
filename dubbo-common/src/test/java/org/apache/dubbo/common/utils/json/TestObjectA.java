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
package org.apache.dubbo.common.utils.json;

public class TestObjectA {
    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 由 {@link #setAge} 更新，{@link #getAge} 读取。 */
    private int age;

    /** 由 {@link #setTestEnum} 更新，{@link #getTestEnum} 读取。 */
    private TestEnum testEnum;

    public TestObjectA() {}

    /**
     * 构造时保存名称、{@code age}、{@code testEnum}。
     *
     * @param name 名称
     */
    public TestObjectA(String name, int age, TestEnum testEnum) {
        this.name = name;
        this.age = age;
        this.testEnum = testEnum;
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
     * 返回字段 {@code testEnum}。
     */
    public TestEnum getTestEnum() {
        return testEnum;
    }

    /**
     * 将 {@code testEnum} 保存到字段 {@code testEnum}。
     */
    public void setTestEnum(TestEnum testEnum) {
        this.testEnum = testEnum;
    }
}
