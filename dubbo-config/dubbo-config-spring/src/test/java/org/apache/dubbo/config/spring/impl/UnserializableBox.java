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
package org.apache.dubbo.config.spring.impl;

import org.apache.dubbo.config.spring.api.Box;

/**
 * 测试使用的 {@code UnserializableBox}，以 {@link org.apache.dubbo.config.spring.api.Box} 作为协作契约。
 */
public class UnserializableBox implements Box {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -4141012025649711421L;

    /** 由 {@link #setCount} 更新，{@link #getCount} 读取。 */
    private int count = 3;

    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name = "Jerry";

    /**
     * 读取数量。
     *
     * @return 数量
     */
    public int getCount() {
        return count;
    }

    /**
     * 设置数量。
     *
     * @param count 数量
     */
    public void setCount(int count) {
        this.count = count;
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
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "Box [count=" + count + ", name=" + name + "]";
    }
}
