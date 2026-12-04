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
package org.apache.dubbo.metadata.definition.model;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.apache.dubbo.common.utils.StringUtils.replace;

/**
 * 服务元数据中的 {@code TypeDefinition}。承接 {@code Serializable} 的约定。
 *
 * 2015/1/27.
 */
public class TypeDefinition implements Serializable {

    /**
     * 类型。由 {@link #setType} 更新，{@link #formatType} 读取。
     *
     * the name of type
     *
     * @see Class#getCanonicalName()
     * @see org.apache.dubbo.metadata.definition.util.ClassUtils#getCanonicalNameForParameterizedType(ParameterizedType)
     */
    private String type;

    /**
     * 由 {@link #setItems} 更新，{@link #getItems} 读取。
     *
     * the items(generic parameter) of Map/List(ParameterizedType)
     * <p>
     * if this type is not ParameterizedType, the items is null or empty
     */
    private List<String> items;

    /**
     * 由 {@link #setEnums} 更新，{@link #getEnums} 读取。
     *
     * the enum's value
     * <p>
     * If this type is not enum, enums is null or empty
     */
    private List<String> enums;

    /**
     * 属性集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * the key is property name,
     * the value is property's type name
     */
    private Map<String, String> properties;

    public TypeDefinition() {}

    /**
     * 使用类型 创建 {@code TypeDefinition}。
     *
     * @param type 类型
     */
    public TypeDefinition(String type) {
        this.setType(type);
    }

    /**
     * 内部调用 {@link #formatType}。
     *
     * Format the {@link String} array presenting Java types
     *
     * @param types the strings presenting Java types
     * @return new String array of Java types after be formatted
     * @since 2.7.9
     */
    public static String[] formatTypes(String[] types) {
        String[] newTypes = new String[types.length];
        for (int i = 0; i < types.length; i++) {
            newTypes[i] = formatType(types[i]);
        }
        return newTypes;
    }

    /**
     * {@code isGenericType(type)} 成立时返回 {@code formatGenericType(type)}。
     * 其中判断泛化调用标记类型条件是否成立的步骤交给 {@link #isGenericType}。
     *
     * Format the {@link String} presenting Java type
     *
     * @param type the String presenting type
     * @return new String presenting Java type after be formatted
     * @since 2.7.9
     */
    public static String formatType(String type) {
        if (isGenericType(type)) {
            return formatGenericType(type);
        }
        return type;
    }

    /**
     * 结果取自 {@code replace(type, ", ", ",")}。
     *
     * Replacing <code>", "</code> to <code>","</code> will not change the semantic of
     * {@link ParameterizedType#toString()}
     *
     * @param type
     * @return formatted type
     * @see sun.reflect.generics.reflectiveObjects.ParameterizedTypeImpl
     */
    private static String formatGenericType(String type) {
        return replace(type, ", ", ",");
    }

    /**
     * 判断泛化调用标记类型条件是否成立。判定条件为 {@code type.contains("<") && type.contains(">")}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    private static boolean isGenericType(String type) {
        return type.contains("<") && type.contains(">");
    }

    /**
     * 返回路径中使用 {@code enums} 作为结果。
     */
    public List<String> getEnums() {
        if (enums == null) {
            enums = new ArrayList<>();
        }
        return enums;
    }

    /**
     * 返回路径中使用 {@code items} 作为结果。
     */
    public List<String> getItems() {
        if (items == null) {
            items = new ArrayList<>();
        }
        return items;
    }

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    public Map<String, String> getProperties() {
        if (properties == null) {
            properties = new HashMap<>();
        }
        return properties;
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
     * 将 {@code enums} 保存到字段 {@code enums}。
     */
    public void setEnums(List<String> enums) {
        this.enums = enums;
    }

    /**
     * 将 {@code items} 保存到字段 {@code items}。
     */
    public void setItems(List<String> items) {
        this.items = items;
    }

    /**
     * 设置属性集合。
     *
     * @param properties 属性集合
     */
    public void setProperties(Map<String, String> properties) {
        this.properties = properties;
    }

    /**
     * 将 {@code formatType(type)} 保存到字段 {@code type}。
     *
     * @param type 类型
     */
    public void setType(String type) {
        this.type = formatType(type);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "TypeDefinition [type=" + type + ", properties=" + properties + "]";
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TypeDefinition)) {
            return false;
        }
        TypeDefinition that = (TypeDefinition) o;
        return Objects.equals(getType(), that.getType())
                && Objects.equals(getItems(), that.getItems())
                && Objects.equals(getEnums(), that.getEnums())
                && Objects.equals(getProperties(), that.getProperties());
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(getType(), getItems(), getEnums(), getProperties())}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(getType(), getItems(), getEnums(), getProperties());
    }
}
