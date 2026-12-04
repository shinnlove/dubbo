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
package org.apache.dubbo.metadata.annotation.processing.model;

/**
 * Color enumeration
 *
 * @since 2.7.6
 */
public enum Color {
    RED(1),
    YELLOW(2),
    BLUE(3);

    /** 保存 {@code getValue} 返回的值。 */
    private final int value;

    /**
     * 构造时保存值。
     *
     * @param value 值
     */
    Color(int value) {
        this.value = value;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "Color{" + "value=" + value + "} " + super.toString();
    }

    /**
     * 读取值。
     *
     * @return 值
     */
    public int getValue() {
        return value;
    }
}
