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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match;

/**
 * 保存服务网格路由规则所需的下标、类型、{@code str_value}。
 */
public class DubboMethodArg {
    /** 下标。由 {@link #setIndex} 更新，{@link #getIndex} 读取。 */
    private int index;

    /** 类型。由 {@link #setType} 更新，{@link #getType} 读取。 */
    private String type;

    /** 由 {@link #setStr_value} 更新，{@link #getStr_value} 读取。 */
    private ListStringMatch str_value;

    /** 数量值。由 {@link #setNum_value} 更新，{@link #getNum_value} 读取。 */
    private ListDoubleMatch num_value;

    /** 布尔值。由 {@link #setBool_value} 更新，{@link #getBool_value} 读取。 */
    private BoolMatch bool_value;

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

    /**
     * 返回字段 {@code str_value}。
     */
    public ListStringMatch getStr_value() {
        return str_value;
    }

    /**
     * 将 {@code str_value} 保存到字段 {@code str_value}。
     */
    public void setStr_value(ListStringMatch str_value) {
        this.str_value = str_value;
    }

    /**
     * 读取数量值。
     *
     * @return 数量值
     */
    public ListDoubleMatch getNum_value() {
        return num_value;
    }

    /**
     * 设置数量值。
     *
     * @param num_value 数量值
     */
    public void setNum_value(ListDoubleMatch num_value) {
        this.num_value = num_value;
    }

    /**
     * 读取布尔值。
     *
     * @return 布尔值
     */
    public BoolMatch getBool_value() {
        return bool_value;
    }

    /**
     * 设置布尔值。
     *
     * @param bool_value 布尔值
     */
    public void setBool_value(BoolMatch bool_value) {
        this.bool_value = bool_value;
    }

    /**
     * 判断匹配条件是否成立。
     * {@code str_value}有值时返回 {@code input instanceof String && str_value.isMatch((String) input)}。
     *
     * @param input 输入
     * @return 条件是否成立
     */
    public boolean isMatch(Object input) {

        if (str_value != null) {
            return input instanceof String && str_value.isMatch((String) input);
        } else if (num_value != null) {
            return num_value.isMatch(Double.valueOf(input.toString()));
        } else if (bool_value != null) {
            return input instanceof Boolean && bool_value.isMatch((Boolean) input);
        }
        return false;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "DubboMethodArg{" + "index="
                + index + ", type='"
                + type + '\'' + ", str_value="
                + str_value + ", num_value="
                + num_value + ", bool_value="
                + bool_value + '}';
    }
}
