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

import java.io.Serializable;
import java.util.List;

/**
 * 测试使用的 {@code Student}，以 {@code Serializable} 作为协作契约。
 */
public class Student<W> implements Serializable {
    /** 测试使用的类型。 */
    private Integer type;

    /** 测试使用的名称集合。 */
    private List<String> names;

    private List<W> namesT;

    private W age;

    /** 测试使用的名称。 */
    private String name;

    /**
     * 构造时保存类型、名称。
     *
     * @param type 类型
     * @param name 名称
     */
    public Student(Integer type, String name) {
        this.type = type;
        this.name = name;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "Student{" + "type=" + type + ", name='" + name + '\'' + '}';
    }
}
