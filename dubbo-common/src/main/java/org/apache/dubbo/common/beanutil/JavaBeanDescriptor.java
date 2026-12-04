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
package org.apache.dubbo.common.beanutil;

import java.io.Serializable;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dubbo 公共组件中的 {@code JavaBeanDescriptor}。承接 {@code Serializable} 的约定。
 */
public final class JavaBeanDescriptor implements Serializable, Iterable<Map.Entry<Object, Object>> {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -8505586483570518029L;

    public static final int TYPE_CLASS = 1;
    public static final int TYPE_ENUM = 2;
    public static final int TYPE_COLLECTION = 3;
    public static final int TYPE_MAP = 4;
    public static final int TYPE_ARRAY = 5;
    /**
     * @see org.apache.dubbo.common.utils.ReflectUtils#isPrimitive(Class)
     */
    public static final int TYPE_PRIMITIVE = 6;

    public static final int TYPE_BEAN = 7;

    /** 字符串常量，取值为 {@code "name"}。 */
    private static final String ENUM_PROPERTY_NAME = "name";

    /** 字符串常量，取值为 {@code "name"}。 */
    private static final String CLASS_PROPERTY_NAME = "name";

    /** 字符串常量，取值为 {@code "value"}。 */
    private static final String PRIMITIVE_PROPERTY_VALUE = "value";

    /**
     * Used to define a type is valid.
     *
     * @see #isValidType(int)
     */
    private static final int TYPE_MAX = TYPE_BEAN;
    /**
     * Used to define a type is valid.
     *
     * @see #isValidType(int)
     */
    private static final int TYPE_MIN = TYPE_CLASS;

    /** 类名。由 {@link #setClassName} 更新，{@link #getClassName} 读取。 */
    private String className;

    /** 类型。由 {@link #setType} 更新，{@link #getType} 读取。 */
    private int type;

    /** 属性集合的索引，映射类型为 {@code Map<Object, Object>}。 */
    private final Map<Object, Object> properties = new LinkedHashMap<>();

    public JavaBeanDescriptor() {}

    /**
     * 构造时保存类名、类型。
     *
     * @param className 类名
     * @param type 类型
     */
    public JavaBeanDescriptor(String className, int type) {
        notEmpty(className, "class name is empty");
        if (!isValidType(type)) {
            throw new IllegalArgumentException("type [ " + type + " ] is unsupported");
        }

        this.className = className;
        this.type = type;
    }

    /**
     * 判断类类型条件是否成立。判定条件为 {@code TYPE_CLASS == type}。
     *
     * @return 条件是否成立
     */
    public boolean isClassType() {
        return TYPE_CLASS == type;
    }

    /**
     * 判断枚举类型条件是否成立。判定条件为 {@code TYPE_ENUM == type}。
     *
     * @return 条件是否成立
     */
    public boolean isEnumType() {
        return TYPE_ENUM == type;
    }

    /**
     * 判断集合类型条件是否成立。判定条件为 {@code TYPE_COLLECTION == type}。
     *
     * @return 条件是否成立
     */
    public boolean isCollectionType() {
        return TYPE_COLLECTION == type;
    }

    /**
     * 判断映射表类型条件是否成立。判定条件为 {@code TYPE_MAP == type}。
     *
     * @return 条件是否成立
     */
    public boolean isMapType() {
        return TYPE_MAP == type;
    }

    /**
     * 判断数组类型条件是否成立。判定条件为 {@code TYPE_ARRAY == type}。
     *
     * @return 条件是否成立
     */
    public boolean isArrayType() {
        return TYPE_ARRAY == type;
    }

    /**
     * 判断基本类型类型条件是否成立。判定条件为 {@code TYPE_PRIMITIVE == type}。
     *
     * @return 条件是否成立
     */
    public boolean isPrimitiveType() {
        return TYPE_PRIMITIVE == type;
    }

    /**
     * 判断Bean类型条件是否成立。判定条件为 {@code TYPE_BEAN == type}。
     *
     * @return 条件是否成立
     */
    public boolean isBeanType() {
        return TYPE_BEAN == type;
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public int getType() {
        return type;
    }

    /**
     * 设置类型。
     *
     * @param type 类型
     */
    public void setType(int type) {
        this.type = type;
    }

    /**
     * 读取类名。
     *
     * @return 类名
     */
    public String getClassName() {
        return className;
    }

    /**
     * 设置类名。
     *
     * @param className 类名
     */
    public void setClassName(String className) {
        this.className = className;
    }

    /**
     * 设置属性。内部调用 {@link #notNull}。
     *
     * @param propertyName 属性名称
     * @param propertyValue 属性值
     */
    public Object setProperty(Object propertyName, Object propertyValue) {
        notNull(propertyName, "Property name is null");
        return properties.put(propertyName, propertyValue);
    }

    /**
     * 设置枚举名称属性。其中判断枚举类型条件是否成立的步骤交给 {@link #isEnumType}。
     *
     * @param name 名称
     */
    public String setEnumNameProperty(String name) {
        if (isEnumType()) {
            Object result = setProperty(ENUM_PROPERTY_NAME, name);
            return result == null ? null : result.toString();
        }
        throw new IllegalStateException("The instance is not a enum wrapper");
    }

    /**
     * 读取枚举属性名称。其中判断枚举类型条件是否成立的步骤交给 {@link #isEnumType}。
     *
     * @return 枚举属性名称
     */
    public String getEnumPropertyName() {
        if (isEnumType()) {
            Object result = getProperty(ENUM_PROPERTY_NAME);
            return result == null ? null : result.toString();
        }
        throw new IllegalStateException("The instance is not a enum wrapper");
    }

    /**
     * 设置类名称属性。其中判断类类型条件是否成立的步骤交给 {@link #isClassType}。
     *
     * @param name 名称
     */
    public String setClassNameProperty(String name) {
        if (isClassType()) {
            Object result = setProperty(CLASS_PROPERTY_NAME, name);
            return result == null ? null : result.toString();
        }
        throw new IllegalStateException("The instance is not a class wrapper");
    }

    /**
     * 读取类名称属性。其中判断类类型条件是否成立的步骤交给 {@link #isClassType}。
     *
     * @return 类名称属性
     */
    public String getClassNameProperty() {
        if (isClassType()) {
            Object result = getProperty(CLASS_PROPERTY_NAME);
            return result == null ? null : result.toString();
        }
        throw new IllegalStateException("The instance is not a class wrapper");
    }

    /**
     * 设置基本类型属性。
     * {@code isPrimitiveType()} 成立时返回 {@code setProperty(PRIMITIVE_PROPERTY_VALUE, primitiveValue)}。
     *
     * @param primitiveValue 基本类型值
     */
    public Object setPrimitiveProperty(Object primitiveValue) {
        if (isPrimitiveType()) {
            return setProperty(PRIMITIVE_PROPERTY_VALUE, primitiveValue);
        }
        throw new IllegalStateException("The instance is not a primitive type wrapper");
    }

    /**
     * 读取基本类型属性。
     * {@code isPrimitiveType()} 成立时返回 {@code getProperty(PRIMITIVE_PROPERTY_VALUE)}。
     *
     * @return 基本类型属性
     */
    public Object getPrimitiveProperty() {
        if (isPrimitiveType()) {
            return getProperty(PRIMITIVE_PROPERTY_VALUE);
        }
        throw new IllegalStateException("The instance is not a primitive type wrapper");
    }

    /**
     * 读取属性。内部调用 {@link #notNull}。
     *
     * @param propertyName 属性名称
     * @return 属性
     */
    public Object getProperty(Object propertyName) {
        notNull(propertyName, "Property name is null");
        return properties.get(propertyName);
    }

    /**
     * 检查是否包含属性。内部调用 {@link #notNull}。
     *
     * @param propertyName 属性名称
     * @return 条件是否成立
     */
    public boolean containsProperty(Object propertyName) {
        notNull(propertyName, "Property name is null");
        return properties.containsKey(propertyName);
    }

    /**
     * 返回用于遍历当前集合的迭代器。结果取自 {@code properties.entrySet().iterator()}。
     */
    @Override
    public Iterator<Map.Entry<Object, Object>> iterator() {
        return properties.entrySet().iterator();
    }

    /**
     * 结果取自 {@code properties.size()}。
     */
    public int propertySize() {
        return properties.size();
    }

    /**
     * 判断有效类型条件是否成立。判定条件为 {@code TYPE_MIN <= type && type <= TYPE_MAX}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    private boolean isValidType(int type) {
        return TYPE_MIN <= type && type <= TYPE_MAX;
    }

    /**
     * 对象为空时抛出 {@code IllegalArgumentException}。
     *
     * @param obj 对象
     * @param message 消息
     */
    private void notNull(Object obj, String message) {
        if (obj == null) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * {@code isEmpty(string)} 成立时抛出 {@code IllegalArgumentException}。
     * 其中判断空值条件是否成立的步骤交给 {@link #isEmpty}。
     *
     * @param string 字符串
     * @param message 消息
     */
    private void notEmpty(String string, String message) {
        if (isEmpty(string)) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 判断空值条件是否成立。判定条件为 {@code string == null || "".equals(string.trim())}。
     *
     * @param string 字符串
     * @return 条件是否成立
     */
    private boolean isEmpty(String string) {
        return string == null || "".equals(string.trim());
    }
}
