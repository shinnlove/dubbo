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
 * 测试使用的 {@code Dgeneric}，以 {@code Serializable} 作为协作契约。
 */
public class Dgeneric<T, Y, Z> implements Serializable {
    public static String NAME = "D";

    /** 保存 {@link #getName} 返回的值。 */
    private String name = NAME;

    /** 由 {@link #setT} 更新，{@link #getT} 读取。 */
    private T t;

    /** 由 {@link #setY} 更新，{@link #getY} 读取。 */
    private Y y;

    /** 由 {@link #setZ} 更新，{@link #getZ} 读取。 */
    private Z z;

    /**
     * 返回字段 {@code t}。
     */
    public T getT() {
        return t;
    }

    /**
     * 将 {@code t} 保存到字段 {@code t}。
     */
    public void setT(T t) {
        this.t = t;
    }

    /**
     * 返回字段 {@code y}。
     */
    public Y getY() {
        return y;
    }

    /**
     * 将 {@code y} 保存到字段 {@code y}。
     */
    public void setY(Y y) {
        this.y = y;
    }

    /**
     * 返回字段 {@code z}。
     */
    public Z getZ() {
        return z;
    }

    /**
     * 将 {@code z} 保存到字段 {@code z}。
     */
    public void setZ(Z z) {
        this.z = z;
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }
}
