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
package org.apache.dubbo.common.model.person;

import java.io.Serializable;

/**
 * 测试使用的 {@code Cgeneric}，以 {@code Serializable} 作为协作契约。
 */
public class Cgeneric<T> implements Serializable {
    public static String NAME = "C";

    /** 保存 {@link #getName} 返回的值。 */
    private String name = NAME;

    /** 由 {@link #setData} 更新，{@link #getData} 读取。 */
    private T data;

    /** 由 {@link #setA} 更新，{@link #getA} 读取。 */
    private Ageneric<T> a;

    /** 由 {@link #setB} 更新，{@link #getB} 读取。 */
    private Bgeneric<PersonInfo> b;

    /**
     * 读取数据。
     *
     * @return 数据
     */
    public T getData() {
        return data;
    }

    /**
     * 设置数据。
     *
     * @param data 数据
     */
    public void setData(T data) {
        this.data = data;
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
     * 返回字段 {@code a}。
     */
    public Ageneric<T> getA() {
        return a;
    }

    /**
     * 将 {@code a} 保存到字段 {@code a}。
     */
    public void setA(Ageneric<T> a) {
        this.a = a;
    }

    /**
     * 返回字段 {@code b}。
     */
    public Bgeneric<PersonInfo> getB() {
        return b;
    }

    /**
     * 将 {@code b} 保存到字段 {@code b}。
     */
    public void setB(Bgeneric<PersonInfo> b) {
        this.b = b;
    }
}
