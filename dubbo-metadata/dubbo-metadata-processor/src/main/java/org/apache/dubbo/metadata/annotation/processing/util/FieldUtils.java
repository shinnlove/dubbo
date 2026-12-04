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
package org.apache.dubbo.metadata.annotation.processing.util;

import javax.lang.model.element.Element;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.TypeMirror;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static java.util.Collections.emptyList;
import static javax.lang.model.element.ElementKind.ENUM_CONSTANT;
import static javax.lang.model.element.ElementKind.FIELD;
import static javax.lang.model.element.Modifier.STATIC;
import static javax.lang.model.util.ElementFilter.fieldsIn;
import static org.apache.dubbo.common.function.Predicates.EMPTY_ARRAY;
import static org.apache.dubbo.common.function.Streams.filterAll;
import static org.apache.dubbo.common.function.Streams.filterFirst;
import static org.apache.dubbo.metadata.annotation.processing.util.MemberUtils.getDeclaredMembers;
import static org.apache.dubbo.metadata.annotation.processing.util.MemberUtils.hasModifiers;
import static org.apache.dubbo.metadata.annotation.processing.util.MemberUtils.matches;
import static org.apache.dubbo.metadata.annotation.processing.util.TypeUtils.getHierarchicalTypes;
import static org.apache.dubbo.metadata.annotation.processing.util.TypeUtils.isEnumType;

/**
 * 服务元数据的接口。调用方可通过 {@code getDeclaredFields} 使用这一契约。
 *
 * The utilities class for the field in the package "javax.lang.model."
 *
 * @since 2.7.6
 */
public interface FieldUtils {

    /**
     * 读取声明的字段集合。相关处理委托给 {@code element.asType}。
     *
     * @return 声明的字段集合
     */
    static List<VariableElement> getDeclaredFields(Element element, Predicate<VariableElement>... fieldFilters) {
        return element == null ? emptyList() : getDeclaredFields(element.asType(), fieldFilters);
    }

    /**
     * 读取声明的字段集合。结果取自 {@code getDeclaredFields(element, EMPTY_ARRAY)}。
     *
     * @return 声明的字段集合
     */
    static List<VariableElement> getDeclaredFields(Element element) {
        return getDeclaredFields(element, EMPTY_ARRAY);
    }

    /**
     * 读取声明的字段集合。
     * 结果取自 {@code filterAll(fieldsIn(getDeclaredMembers(type)), fieldFilters)}。
     *
     * @param type 类型
     * @return 声明的字段集合
     */
    static List<VariableElement> getDeclaredFields(TypeMirror type, Predicate<VariableElement>... fieldFilters) {
        return filterAll(fieldsIn(getDeclaredMembers(type)), fieldFilters);
    }

    /**
     * 读取声明的字段集合。结果取自 {@code getDeclaredFields(type, EMPTY_ARRAY)}。
     *
     * @param type 类型
     * @return 声明的字段集合
     */
    static List<VariableElement> getDeclaredFields(TypeMirror type) {
        return getDeclaredFields(type, EMPTY_ARRAY);
    }

    /**
     * 相关处理委托给 {@code element.asType}。
     */
    static List<VariableElement> getAllDeclaredFields(Element element, Predicate<VariableElement>... fieldFilters) {
        return element == null ? emptyList() : getAllDeclaredFields(element.asType(), fieldFilters);
    }

    /**
     * 结果取自 {@code getAllDeclaredFields(element, EMPTY_ARRAY)}。
     */
    static List<VariableElement> getAllDeclaredFields(Element element) {
        return getAllDeclaredFields(element, EMPTY_ARRAY);
    }

    /**
     * 相关处理委托给 {@code Collectors.toList}。
     *
     * @param type 类型
     */
    static List<VariableElement> getAllDeclaredFields(TypeMirror type, Predicate<VariableElement>... fieldFilters) {
        return getHierarchicalTypes(type).stream()
                .map(t -> getDeclaredFields(t, fieldFilters))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    /**
     * 结果取自 {@code getAllDeclaredFields(type, EMPTY_ARRAY)}。
     *
     * @param type 类型
     */
    static List<VariableElement> getAllDeclaredFields(TypeMirror type) {
        return getAllDeclaredFields(type, EMPTY_ARRAY);
    }

    /**
     * 读取声明的字段。相关处理委托给 {@code element.asType}。
     *
     * @param fieldName 字段名称
     * @return 声明的字段
     */
    static VariableElement getDeclaredField(Element element, String fieldName) {
        return element == null ? null : getDeclaredField(element.asType(), fieldName);
    }

    /**
     * 读取声明的字段。其中读取声明的字段集合的步骤交给 {@code getDeclaredFields}。
     *
     * @param type 类型
     * @param fieldName 字段名称
     * @return 声明的字段
     */
    static VariableElement getDeclaredField(TypeMirror type, String fieldName) {
        return filterFirst(getDeclaredFields(
                type, field -> fieldName.equals(field.getSimpleName().toString())));
    }

    /**
     * 查找字段。相关处理委托给 {@code element.asType}。
     *
     * @param fieldName 字段名称
     */
    static VariableElement findField(Element element, String fieldName) {
        return element == null ? null : findField(element.asType(), fieldName);
    }

    /**
     * 查找字段。
     * 结果取自 {@code filterFirst(getAllDeclaredFields(type, field -> equals(field, fieldName)))}。
     *
     * @param type 类型
     * @param fieldName 字段名称
     */
    static VariableElement findField(TypeMirror type, String fieldName) {
        return filterFirst(getAllDeclaredFields(type, field -> equals(field, fieldName)));
    }

    /**
     * {@code field == null || !isEnumType(field.getEnclosingElement())} 成立时返回 {@code false}。
     * 相关处理委托给 {@code field.getEnclosingElement}。
     *
     * is Enum's member field or not
     *
     * @param field {@link VariableElement} must be public static final fields
     * @return if field is public static final, return <code>true</code>, or <code>false</code>
     */
    static boolean isEnumMemberField(VariableElement field) {
        if (field == null || !isEnumType(field.getEnclosingElement())) {
            return false;
        }
        return ENUM_CONSTANT.equals(field.getKind());
    }

    /**
     * 检查当前状态。判定条件为 {@code isField(field) && !hasModifiers(field, STATIC)}。
     *
     * @param field 字段
     * @return 条件是否成立
     */
    static boolean isNonStaticField(VariableElement field) {
        return isField(field) && !hasModifiers(field, STATIC);
    }

    /**
     * 判断字段条件是否成立。
     * 判定条件为 {@code matches(field, FIELD) || isEnumMemberField(field)}。
     *
     * @param field 字段
     * @return 条件是否成立
     */
    static boolean isField(VariableElement field) {
        return matches(field, FIELD) || isEnumMemberField(field);
    }

    /**
     * 判断字段条件是否成立。判定条件为 {@code isField(field) && hasModifiers(field, modifiers)}。
     *
     * @param field 字段
     * @return 条件是否成立
     */
    static boolean isField(VariableElement field, Modifier... modifiers) {
        return isField(field) && hasModifiers(field, modifiers);
    }

    /**
     * 结果取自 {@code getDeclaredFields(type, FieldUtils::isNonStaticField)}。
     *
     * @param type 类型
     */
    static List<VariableElement> getNonStaticFields(TypeMirror type) {
        return getDeclaredFields(type, FieldUtils::isNonStaticField);
    }

    /**
     * 相关处理委托给 {@code element.asType}。
     */
    static List<VariableElement> getNonStaticFields(Element element) {
        return element == null ? emptyList() : getNonStaticFields(element.asType());
    }

    /**
     * 结果取自 {@code getAllDeclaredFields(type, FieldUtils::isNonStaticField)}。
     *
     * @param type 类型
     */
    static List<VariableElement> getAllNonStaticFields(TypeMirror type) {
        return getAllDeclaredFields(type, FieldUtils::isNonStaticField);
    }

    /**
     * 相关处理委托给 {@code element.asType}。
     */
    static List<VariableElement> getAllNonStaticFields(Element element) {
        return element == null ? emptyList() : getAllNonStaticFields(element.asType());
    }

    /**
     * 按本类型的相等规则比较两个对象。相关处理委托给 {@code field.getSimpleName}。
     *
     * @param field 字段
     * @param fieldName 字段名称
     * @return 条件是否成立
     */
    static boolean equals(VariableElement field, CharSequence fieldName) {
        return field != null
                && fieldName != null
                && field.getSimpleName().toString().equals(fieldName.toString());
    }
}
