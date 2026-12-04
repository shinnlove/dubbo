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
package org.apache.dubbo.config.nested;

import java.io.Serializable;

/**
 * Dubbo 配置中的 {@code PropagationConfig}。承接 {@code Serializable} 的约定。
 *
 * Configuration for the propagation.
 */
public class PropagationConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -2570106396211532046L;

    /** 字符串常量，取值为 {@code "B3"}。 */
    public static final String B3 = "B3";

    /** 字符串常量，取值为 {@code "W3C"}。 */
    public static final String W3C = "W3C";

    /**
     * 类型。由 {@link #setType} 更新，{@link #getType} 读取。
     *
     * Tracing context propagation type.
     */
    private String type = W3C;

    public PropagationConfig() {}

    /**
     * 构造时保存类型。
     *
     * @param type 类型
     */
    public PropagationConfig(String type) {
        this.type = type;
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public String getType() {
        return type;
    }

    /**
     * 设置类型。
     *
     * @param type 类型
     */
    public void setType(String type) {
        this.type = type;
    }
}
