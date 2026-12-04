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

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static javax.lang.model.element.ElementKind.METHOD;
import static javax.lang.model.util.ElementFilter.methodsIn;
import static org.apache.dubbo.common.function.Predicates.EMPTY_ARRAY;
import static org.apache.dubbo.common.function.Streams.filter;
import static org.apache.dubbo.common.function.Streams.filterAll;
import static org.apache.dubbo.common.function.Streams.filterFirst;
import static org.apache.dubbo.metadata.annotation.processing.util.MemberUtils.getDeclaredMembers;
import static org.apache.dubbo.metadata.annotation.processing.util.MemberUtils.isPublicNonStatic;
import static org.apache.dubbo.metadata.annotation.processing.util.MemberUtils.matchParameterTypes;
import static org.apache.dubbo.metadata.annotation.processing.util.TypeUtils.getHierarchicalTypes;
import static org.apache.dubbo.metadata.annotation.processing.util.TypeUtils.ofDeclaredType;

/**
 * 服务元数据的接口。调用方可通过 {@code getDeclaredMethods} 使用这一契约。
 *
 * The utilities class for method in the package "javax.lang.model."
 *
 * @since 2.7.6
 */
public interface MethodUtils {

    /**
     * 读取声明的方法集合。相关处理委托给 {@code type.asType}。
     *
     * @param type 类型
     * @return 声明的方法集合
     */
    static List<ExecutableElement> getDeclaredMethods(TypeElement type, Predicate<ExecutableElement>... methodFilters) {
        return type == null ? emptyList() : getDeclaredMethods(type.asType(), methodFilters);
    }

    /**
     * 读取声明的方法集合。
     * 结果取自 {@code filterAll(methodsIn(getDeclaredMembers(type)), methodFilters)}。
     *
     * @param type 类型
     * @return 声明的方法集合
     */
    static List<ExecutableElement> getDeclaredMethods(TypeMirror type, Predicate<ExecutableElement>... methodFilters) {
        return filterAll(methodsIn(getDeclaredMembers(type)), methodFilters);
    }

    /**
     * 相关处理委托给 {@code type.asType}。
     *
     * @param type 类型
     */
    static List<ExecutableElement> getAllDeclaredMethods(
            TypeElement type, Predicate<ExecutableElement>... methodFilters) {
        return type == null ? emptyList() : getAllDeclaredMethods(type.asType(), methodFilters);
    }

    /**
     * 结果取自 {@code getAllDeclaredMethods(type, EMPTY_ARRAY)}。
     *
     * @param type 类型
     */
    static List<ExecutableElement> getAllDeclaredMethods(TypeElement type) {
        return getAllDeclaredMethods(type, EMPTY_ARRAY);
    }

    /**
     * 相关处理委托给 {@code Collectors.toList}。
     *
     * @param type 类型
     */
    static List<ExecutableElement> getAllDeclaredMethods(
            TypeMirror type, Predicate<ExecutableElement>... methodFilters) {
        return getHierarchicalTypes(type).stream()
                .map(t -> getDeclaredMethods(t, methodFilters))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    /**
     * 结果取自 {@code getAllDeclaredMethods(type, EMPTY_ARRAY)}。
     *
     * @param type 类型
     */
    static List<ExecutableElement> getAllDeclaredMethods(TypeMirror type) {
        return getAllDeclaredMethods(type, EMPTY_ARRAY);
    }

    /**
     * 相关处理委托给 {@code type.asType}。
     *
     * @param type 类型
     */
    static List<ExecutableElement> getAllDeclaredMethods(TypeElement type, Type... excludedTypes) {
        return type == null ? emptyList() : getAllDeclaredMethods(type.asType(), excludedTypes);
    }

    /**
     * 相关处理委托给 {@code Collectors.toList}。
     *
     * @param type 类型
     */
    static List<ExecutableElement> getAllDeclaredMethods(TypeMirror type, Type... excludedTypes) {
        return getHierarchicalTypes(type, excludedTypes).stream()
                .map(t -> getDeclaredMethods(t))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    /**
     * 结果取自 {@code getPublicNonStaticMethods(ofDeclaredType(type), excludedTypes)}。
     *
     * @param type 类型
     */
    static List<ExecutableElement> getPublicNonStaticMethods(TypeElement type, Type... excludedTypes) {
        return getPublicNonStaticMethods(ofDeclaredType(type), excludedTypes);
    }

    /**
     * 内部调用 {@code getAllDeclaredMethods}。
     *
     * @param type 类型
     */
    static List<ExecutableElement> getPublicNonStaticMethods(TypeMirror type, Type... excludedTypes) {
        return filter(getAllDeclaredMethods(type, excludedTypes), MethodUtils::isPublicNonStaticMethod);
    }

    /**
     * 判断方法条件是否成立。
     * 判定条件为 {@code method != null && METHOD.equals(method.getKind())}。
     *
     * @param method 方法
     * @return 条件是否成立
     */
    static boolean isMethod(ExecutableElement method) {
        return method != null && METHOD.equals(method.getKind());
    }

    /**
     * 检查当前状态。判定条件为 {@code isMethod(method) && isPublicNonStatic(method)}。
     *
     * @param method 方法
     * @return 条件是否成立
     */
    static boolean isPublicNonStaticMethod(ExecutableElement method) {
        return isMethod(method) && isPublicNonStatic(method);
    }

    /**
     * 查找方法。相关处理委托给 {@code type.asType}。
     *
     * @param type 类型
     * @param methodName 方法名
     * @param otherParameterTypes 比较对象参数类型集合
     */
    static ExecutableElement findMethod(
            TypeElement type, String methodName, Type oneParameterType, Type... otherParameterTypes) {
        return type == null ? null : findMethod(type.asType(), methodName, oneParameterType, otherParameterTypes);
    }

    /**
     * 查找方法。通过 {@code parameterTypes} 追加条目。
     *
     * @param type 类型
     * @param methodName 方法名
     * @param otherParameterTypes 比较对象参数类型集合
     */
    static ExecutableElement findMethod(
            TypeMirror type, String methodName, Type oneParameterType, Type... otherParameterTypes) {
        List<Type> parameterTypes = new LinkedList<>();
        parameterTypes.add(oneParameterType);
        parameterTypes.addAll(asList(otherParameterTypes));
        return findMethod(
                type, methodName, parameterTypes.stream().map(Type::getTypeName).toArray(String[]::new));
    }

    /**
     * 查找方法。相关处理委托给 {@code type.asType}。
     *
     * @param type 类型
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     */
    static ExecutableElement findMethod(TypeElement type, String methodName, CharSequence... parameterTypes) {
        return type == null ? null : findMethod(type.asType(), methodName, parameterTypes);
    }

    /**
     * 查找方法。内部调用 {@code getAllDeclaredMethods}。
     *
     * @param type 类型
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     */
    static ExecutableElement findMethod(TypeMirror type, String methodName, CharSequence... parameterTypes) {
        return filterFirst(
                getAllDeclaredMethods(type),
                method -> methodName.equals(method.getSimpleName().toString()),
                method -> matchParameterTypes(method.getParameters(), parameterTypes));
    }

    /**
     * 内部调用 {@code getAllDeclaredMethods}。
     *
     * @param type 类型
     */
    static ExecutableElement getOverrideMethod(
            ProcessingEnvironment processingEnv, TypeElement type, ExecutableElement declaringMethod) {
        Elements elements = processingEnv.getElementUtils();
        return filterFirst(getAllDeclaredMethods(type), method -> elements.overrides(method, declaringMethod, type));
    }

    /**
     * 读取方法名。相关处理委托给 {@code method.getSimpleName}。
     *
     * @param method 方法
     * @return 方法名
     */
    static String getMethodName(ExecutableElement method) {
        return method == null ? null : method.getSimpleName().toString();
    }

    /**
     * 读取返回类型。相关处理委托给 {@code method.getReturnType}。
     *
     * @param method 方法
     * @return 返回类型
     */
    static String getReturnType(ExecutableElement method) {
        return method == null ? null : TypeUtils.toString(method.getReturnType());
    }

    /**
     * 读取方法参数类型集合。相关处理委托给 {@code method.getParameters}。
     *
     * @param method 方法
     * @return 方法参数类型集合
     */
    static String[] getMethodParameterTypes(ExecutableElement method) {
        return method == null
                ? new String[0]
                : method.getParameters().stream()
                        .map(VariableElement::asType)
                        .map(TypeUtils::toString)
                        .toArray(String[]::new);
    }
}
