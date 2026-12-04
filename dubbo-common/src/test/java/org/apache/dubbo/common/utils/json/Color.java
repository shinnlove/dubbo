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

public enum Color {
    RED("红色", 1),
    GREEN("绿色", 2),
    BLANK("白色", 3),
    YELLOW("黄色", 4);

    /** 由 {@link #setName} 更新，{@code getName} 读取。 */
    private String name;

    /** 由 {@link #setIndex} 更新，{@link #getIndex} 读取。 */
    private int index;

    /**
     * 构造时保存名称、下标。
     *
     * @param name 名称
     * @param index 下标
     */
    private Color(String name, int index) {
        this.name = name;
        this.index = index;
    }

    /**
     * 读取名称。相关处理委托给 {@code Color.values}。
     *
     * @param index 下标
     * @return 名称
     */
    public static String getName(int index) {
        for (Color c : Color.values()) {
            if (c.getIndex() == index) {
                return c.name;
            }
        }
        return null;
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
     * 读取下标。
     *
     * @return 下标
     */
    public int getIndex() {
        return index;
    }

    /**
     * 设置下标。
     *
     * @param index 下标
     */
    public void setIndex(int index) {
        this.index = index;
    }
}
