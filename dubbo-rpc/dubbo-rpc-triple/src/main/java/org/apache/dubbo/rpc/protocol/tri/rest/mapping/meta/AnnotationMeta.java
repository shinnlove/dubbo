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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Array;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * 保存REST 请求到处理方法的映射所需的缓存、{@code element}、注解。
 */
@SuppressWarnings("unchecked")
public final class AnnotationMeta<A extends Annotation> {

    /** 缓存的索引，映射类型为 {@code Map<String, Optional<Object>>}。 */
    private final Map<String, Optional<Object>> cache = CollectionUtils.newConcurrentHashMap();

    /** 在 {@link #hashCode} 中通过 {@code hashCode} 访问的 {@code AnnotatedElement}。 */
    private final AnnotatedElement element;

    /** 注解。保存 {@code getAnnotation} 返回的值。 */
    private final A annotation;

    /** 在 {@link #getAttributes} 中通过 {@code getAttributes} 访问的 {@code RestToolKit}。 */
    private final RestToolKit toolKit;

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private Map<String, Object> attributes;

    /**
     * 构造时保存{@code element}、注解、{@code toolKit}。
     *
     * @param annotation 注解
     */
    public AnnotationMeta(AnnotatedElement element, A annotation, RestToolKit toolKit) {
        this.element = element;
        this.annotation = annotation;
        this.toolKit = toolKit;
    }

    /**
     * 读取注解。
     *
     * @return 注解
     */
    public A getAnnotation() {
        return annotation;
    }

    /**
     * 读取注解类型。结果取自 {@code annotation.annotationType()}。
     *
     * @return 注解类型
     */
    public Class<? extends Annotation> getAnnotationType() {
        return annotation.annotationType();
    }

    /**
     * 读取属性集合。通过 {@code attributes} 记录键值映射。
     *
     * @return 属性集合
     */
    public Map<String, Object> getAttributes() {
        Map<String, Object> attributes = this.attributes;
        if (attributes == null) {
            Map<String, Object> map = toolKit.getAttributes(element, annotation);
            if (CollectionUtils.isEmptyMap(map)) {
                attributes = Collections.emptyMap();
            } else {
                attributes = CollectionUtils.newHashMap(map.size());
                for (Map.Entry<String, Object> entry : map.entrySet()) {
                    Object value = entry.getValue();
                    if (value instanceof String) {
                        value = toolKit.resolvePlaceholders((String) value);
                    } else if (value instanceof String[]) {
                        String[] array = (String[]) value;
                        for (int i = 0, len = array.length; i < len; i++) {
                            array[i] = toolKit.resolvePlaceholders(array[i]);
                        }
                    }
                    attributes.put(entry.getKey(), value);
                }
            }
            this.attributes = attributes;
        }
        return attributes;
    }

    /**
     * 检查当前对象是否包含属性。判定条件为 {@code getAttributes().containsKey(attributeName)}。
     *
     * @param attributeName 属性名称
     * @return 条件是否成立
     */
    public boolean hasAttribute(String attributeName) {
        return getAttributes().containsKey(attributeName);
    }

    /**
     * 读取值。结果取自 {@code getString("value")}。
     *
     * @return 值
     */
    public String getValue() {
        return getString("value");
    }

    /**
     * 读取值数组。结果取自 {@code getStringArray("value")}。
     *
     * @return 值数组
     */
    public String[] getValueArray() {
        return getStringArray("value");
    }

    /**
     * 读取字符串。结果取自 {@code getRequiredAttribute(attributeName, String.class)}。
     *
     * @param attributeName 属性名称
     * @return 字符串
     */
    public String getString(String attributeName) {
        return getRequiredAttribute(attributeName, String.class);
    }

    /**
     * 读取字符串数组。结果取自 {@code getRequiredAttribute(attributeName, String[].class)}。
     *
     * @param attributeName 属性名称
     * @return 字符串数组
     */
    public String[] getStringArray(String attributeName) {
        return getRequiredAttribute(attributeName, String[].class);
    }

    /**
     * 读取布尔值。判定条件为 {@code getRequiredAttribute(attributeName, Boolean.class)}。
     *
     * @param attributeName 属性名称
     * @return 布尔值
     */
    public boolean getBoolean(String attributeName) {
        return getRequiredAttribute(attributeName, Boolean.class);
    }

    /**
     * 读取数值。其中读取必填标志属性的步骤交给 {@link #getRequiredAttribute}。
     *
     * @param attributeName 属性名称
     * @return 数值
     */
    public <N extends Number> N getNumber(String attributeName) {
        return (N) getRequiredAttribute(attributeName, Number.class);
    }

    /**
     * 读取枚举。其中读取必填标志属性的步骤交给 {@link #getRequiredAttribute}。
     *
     * @param attributeName 属性名称
     * @return 枚举
     */
    public <E extends Enum<?>> E getEnum(String attributeName) {
        return (E) getRequiredAttribute(attributeName, Enum.class);
    }

    /**
     * 读取枚举数组。其中读取必填标志属性的步骤交给 {@link #getRequiredAttribute}。
     *
     * @param attributeName 属性名称
     * @return 枚举数组
     */
    public <E extends Enum<?>> E[] getEnumArray(String attributeName) {
        return (E[]) getRequiredAttribute(attributeName, Enum[].class);
    }

    /**
     * 读取类。结果取自 {@code getRequiredAttribute(attributeName, Class.class)}。
     *
     * @param attributeName 属性名称
     * @return 类
     */
    public <T> Class<? extends T> getClass(String attributeName) {
        return getRequiredAttribute(attributeName, Class.class);
    }

    /**
     * 读取类数组。结果取自 {@code getRequiredAttribute(attributeName, Class[].class)}。
     *
     * @param attributeName 属性名称
     * @return 类数组
     */
    public Class<?>[] getClassArray(String attributeName) {
        return getRequiredAttribute(attributeName, Class[].class);
    }

    /**
     * 读取注解。相关处理委托给 {@code cache.computeIfAbsent}。
     *
     * @param attributeName 属性名称
     * @return 注解
     */
    public <A1 extends Annotation> AnnotationMeta<A1> getAnnotation(String attributeName) {
        return (AnnotationMeta<A1>) cache.computeIfAbsent(attributeName, k -> {
                    if (getAttributes().get(attributeName) == null) {
                        return Optional.empty();
                    }
                    Annotation annotation = getRequiredAttribute(attributeName, Annotation.class);
                    return Optional.of(new AnnotationMeta<>(getAnnotationType(), annotation, toolKit));
                })
                .orElseThrow(() -> attributeNotFound(attributeName));
    }

    /**
     * 读取注解数组。相关处理委托给 {@code cache.computeIfAbsent}。
     *
     * @param attributeName 属性名称
     * @return 注解数组
     */
    public <A1 extends Annotation> AnnotationMeta<A1>[] getAnnotationArray(String attributeName) {
        return (AnnotationMeta<A1>[]) cache.computeIfAbsent(attributeName, k -> {
                    if (getAttributes().get(attributeName) == null) {
                        return Optional.empty();
                    }
                    Annotation[] annotation = getRequiredAttribute(attributeName, Annotation[].class);
                    int len = annotation.length;
                    AnnotationMeta<A1>[] metas = new AnnotationMeta[len];
                    for (int i = 0; i < len; i++) {
                        metas[i] = new AnnotationMeta<>(getAnnotationType(), (A1) annotation[i], toolKit);
                    }
                    return Optional.of(metas);
                })
                .orElseThrow(() -> attributeNotFound(attributeName));
    }

    /**
     * 读取注解。结果取自 {@code getRequiredAttribute(attributeName, annotationType)}。
     *
     * @param attributeName 属性名称
     * @param annotationType 注解类型
     * @return 注解
     */
    public <A1 extends Annotation> A1 getAnnotation(String attributeName, Class<A1> annotationType) {
        return getRequiredAttribute(attributeName, annotationType);
    }

    /**
     * 读取注解数组。其中读取必填标志属性的步骤交给 {@link #getRequiredAttribute}。
     *
     * @param attributeName 属性名称
     * @param annotationType 注解类型
     * @return 注解数组
     */
    public <A1 extends Annotation> A1[] getAnnotationArray(String attributeName, Class<A1> annotationType) {
        Class<?> arrayType = Array.newInstance(annotationType, 0).getClass();
        return (A1[]) getRequiredAttribute(attributeName, arrayType);
    }

    /**
     * 读取必填标志属性。
     * {@code value instanceof Throwable} 成立时抛出 {@code IllegalArgumentException}。
     *
     * @param attributeName 属性名称
     * @param expectedType 期望值类型
     * @return 必填标志属性
     */
    public <T> T getRequiredAttribute(String attributeName, Class<T> expectedType) {
        Object value = getAttributes().get(attributeName);
        if (value == null) {
            throw attributeNotFound(attributeName);
        }
        if (value instanceof Throwable) {
            throw new IllegalArgumentException(
                    String.format(
                            "Attribute '%s' for annotation [%s] was not resolvable due to exception [%s]",
                            attributeName, getAnnotationType().getName(), value),
                    (Throwable) value);
        }
        if (expectedType.isInstance(value)) {
            return (T) value;
        }
        if (expectedType == String.class) {
            return (T) value.toString();
        }
        if (expectedType == Boolean.class) {
            Boolean b = StringUtils.toBoolean(value.toString());
            return (T) (b == null ? Boolean.FALSE : b);
        }
        if (expectedType == Number.class) {
            String str = value.toString();
            return str.indexOf('.') > -1 ? (T) Double.valueOf(str) : (T) Long.valueOf(str);
        }
        if (expectedType.isArray()) {
            Class<?> expectedComponentType = expectedType.getComponentType();
            if (expectedComponentType.isInstance(value)) {
                Object array = Array.newInstance(expectedComponentType, 1);
                Array.set(array, 0, value);
                return (T) array;
            }
            if (expectedComponentType == String.class) {
                String[] array;
                if (value.getClass().isArray()) {
                    int len = Array.getLength(value);
                    array = new String[len];
                    for (int i = 0; i < len; i++) {
                        array[i] = Array.get(value, i).toString();
                    }
                } else {
                    array = new String[] {value.toString()};
                }
                return (T) array;
            }
        }
        throw new IllegalArgumentException(String.format(
                "Attribute '%s' is of type %s, but %s was expected in attributes for annotation [%s]",
                attributeName,
                value.getClass().getSimpleName(),
                expectedType.getSimpleName(),
                getAnnotationType().getName()));
    }

    /**
     * 其中读取注解类型的步骤交给 {@link #getAnnotationType}。
     *
     * @param attributeName 属性名称
     */
    private IllegalArgumentException attributeNotFound(String attributeName) {
        return new IllegalArgumentException(String.format(
                "Attribute '%s' not found in attributes for annotation [%s]",
                attributeName, getAnnotationType().getName()));
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        return 31 * element.hashCode() + annotation.hashCode();
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || obj.getClass() != AnnotationMeta.class) {
            return false;
        }
        AnnotationMeta<?> other = (AnnotationMeta<?>) obj;
        return element.equals(other.element) && annotation.equals(other.annotation);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "AnnotationMeta{" + "element=" + element + ", annotation=" + annotation + '}';
    }
}
