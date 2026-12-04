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

import org.apache.dubbo.common.utils.ClassUtils;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.TypeParameterElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.tools.FileObject;
import javax.tools.StandardLocation;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

import static java.lang.String.valueOf;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.emptySet;
import static java.util.stream.Collectors.toSet;
import static java.util.stream.Stream.of;
import static java.util.stream.StreamSupport.stream;
import static javax.lang.model.element.ElementKind.ANNOTATION_TYPE;
import static javax.lang.model.element.ElementKind.CLASS;
import static javax.lang.model.element.ElementKind.ENUM;
import static javax.lang.model.element.ElementKind.INTERFACE;
import static org.apache.dubbo.common.function.Predicates.EMPTY_ARRAY;
import static org.apache.dubbo.common.function.Streams.filterAll;
import static org.apache.dubbo.common.function.Streams.filterFirst;
import static org.apache.dubbo.common.utils.MethodUtils.invokeMethod;

/**
 * 服务元数据的接口。调用方可通过 {@code isSimpleType} 使用这一契约。
 *
 * The utilities class for type in the package "javax.lang.model.*"
 *
 * @since 2.7.6
 */
public interface TypeUtils {

    List<String> SIMPLE_TYPES =
            asList(ClassUtils.SIMPLE_TYPES.stream().map(Class::getName).toArray(String[]::new));

    /**
     * 判断简单类型条件是否成立。
     * 判定条件为 {@code element != null && isSimpleType(element.asType())}。
     *
     * @return 条件是否成立
     */
    static boolean isSimpleType(Element element) {
        return element != null && isSimpleType(element.asType());
    }

    /**
     * 判断简单类型条件是否成立。
     * 判定条件为 {@code type != null && SIMPLE_TYPES.contains(type.toString())}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    static boolean isSimpleType(TypeMirror type) {
        return type != null && SIMPLE_TYPES.contains(type.toString());
    }

    /**
     * {@code type == null || typeName == null} 成立时返回 {@code false}。
     *
     * @param type 类型
     * @param typeName 类型名称
     * @return 条件是否成立
     */
    static boolean isSameType(TypeMirror type, CharSequence typeName) {
        if (type == null || typeName == null) {
            return false;
        }
        return Objects.equals(valueOf(type), valueOf(typeName));
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code type != null && isSameType(typeMirror, type.getTypeName())}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    static boolean isSameType(TypeMirror typeMirror, Type type) {
        return type != null && isSameType(typeMirror, type.getTypeName());
    }

    /**
     * 判断数组类型条件是否成立。
     * 判定条件为 {@code type != null && TypeKind.ARRAY.equals(type.getKind())}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    static boolean isArrayType(TypeMirror type) {
        return type != null && TypeKind.ARRAY.equals(type.getKind());
    }

    /**
     * 判断数组类型条件是否成立。
     * 判定条件为 {@code element != null && isArrayType(element.asType())}。
     *
     * @return 条件是否成立
     */
    static boolean isArrayType(Element element) {
        return element != null && isArrayType(element.asType());
    }

    /**
     * 判断枚举类型条件是否成立。内部调用 {@code ofDeclaredType}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    static boolean isEnumType(TypeMirror type) {
        DeclaredType declaredType = ofDeclaredType(type);
        return declaredType != null && ENUM.equals(declaredType.asElement().getKind());
    }

    /**
     * 判断枚举类型条件是否成立。
     * 判定条件为 {@code element != null && isEnumType(element.asType())}。
     *
     * @return 条件是否成立
     */
    static boolean isEnumType(Element element) {
        return element != null && isEnumType(element.asType());
    }

    /**
     * 判断类类型条件是否成立。内部调用 {@code ofDeclaredType}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    static boolean isClassType(TypeMirror type) {
        DeclaredType declaredType = ofDeclaredType(type);
        return declaredType != null && isClassType(declaredType.asElement());
    }

    /**
     * 判断类类型条件是否成立。
     * 判定条件为 {@code element != null && CLASS.equals(element.getKind())}。
     *
     * @return 条件是否成立
     */
    static boolean isClassType(Element element) {
        return element != null && CLASS.equals(element.getKind());
    }

    /**
     * 判断基本类型类型条件是否成立。判定条件为 {@code type != null && type.getKind().isPrimitive()}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    static boolean isPrimitiveType(TypeMirror type) {
        return type != null && type.getKind().isPrimitive();
    }

    /**
     * 判断基本类型类型条件是否成立。
     * 判定条件为 {@code element != null && isPrimitiveType(element.asType())}。
     *
     * @return 条件是否成立
     */
    static boolean isPrimitiveType(Element element) {
        return element != null && isPrimitiveType(element.asType());
    }

    /**
     * 判断接口类型条件是否成立。内部调用 {@code ofDeclaredType}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    static boolean isInterfaceType(TypeMirror type) {
        DeclaredType declaredType = ofDeclaredType(type);
        return declaredType != null && isInterfaceType(declaredType.asElement());
    }

    /**
     * 判断接口类型条件是否成立。
     * 判定条件为 {@code element != null && INTERFACE.equals(element.getKind())}。
     *
     * @return 条件是否成立
     */
    static boolean isInterfaceType(Element element) {
        return element != null && INTERFACE.equals(element.getKind());
    }

    /**
     * 判断注解类型条件是否成立。内部调用 {@code ofDeclaredType}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    static boolean isAnnotationType(TypeMirror type) {
        DeclaredType declaredType = ofDeclaredType(type);
        return declaredType != null && isAnnotationType(declaredType.asElement());
    }

    /**
     * 判断注解类型条件是否成立。
     * 判定条件为 {@code element != null && ANNOTATION_TYPE.equals(element.getKind())}。
     *
     * @return 条件是否成立
     */
    static boolean isAnnotationType(Element element) {
        return element != null && ANNOTATION_TYPE.equals(element.getKind());
    }

    /**
     * 结果取自 {@code getHierarchicalTypes(type, true, true, true)}。
     *
     * @param type 类型
     */
    static Set<TypeElement> getHierarchicalTypes(TypeElement type) {
        return getHierarchicalTypes(type, true, true, true);
    }

    /**
     * 结果取自 {@code getHierarchicalTypes(type, EMPTY_ARRAY)}。
     *
     * @param type 类型
     */
    static Set<DeclaredType> getHierarchicalTypes(TypeMirror type) {
        return getHierarchicalTypes(type, EMPTY_ARRAY);
    }

    /**
     * 内部调用 {@link #ofDeclaredTypes}。
     *
     * @param type 类型
     */
    static Set<DeclaredType> getHierarchicalTypes(TypeMirror type, Predicate<DeclaredType>... typeFilters) {
        return filterAll(ofDeclaredTypes(getHierarchicalTypes(ofTypeElement(type))), typeFilters);
    }

    static Set<DeclaredType> getHierarchicalTypes(TypeMirror type, Type... excludedTypes) {
        return getHierarchicalTypes(
                type, of(excludedTypes).map(Type::getTypeName).toArray(String[]::new));
    }

    /**
     * 返回路径中使用 {@code getHierarchicalTypes(type, t -> !typeNames.contains(t.toString()))} 作为结果。
     *
     * @param type 类型
     */
    static Set<DeclaredType> getHierarchicalTypes(TypeMirror type, CharSequence... excludedTypeNames) {
        Set<String> typeNames =
                of(excludedTypeNames).map(CharSequence::toString).collect(toSet());
        return getHierarchicalTypes(type, t -> !typeNames.contains(t.toString()));
    }

    /**
     * 类型为空时返回 {@code emptySet()}。内部调用 {@code getAllSuperTypes}。
     *
     * @param type 类型
     */
    static Set<TypeElement> getHierarchicalTypes(
            TypeElement type,
            boolean includeSelf,
            boolean includeSuperTypes,
            boolean includeSuperInterfaces,
            Predicate<TypeElement>... typeFilters) {

        if (type == null) {
            return emptySet();
        }

        Set<TypeElement> hierarchicalTypes = new LinkedHashSet<>();

        if (includeSelf) {
            hierarchicalTypes.add(type);
        }

        if (includeSuperTypes) {
            hierarchicalTypes.addAll(getAllSuperTypes(type));
        }

        if (includeSuperInterfaces) {
            hierarchicalTypes.addAll(getAllInterfaces(type));
        }

        return filterAll(hierarchicalTypes, typeFilters);
    }

    /**
     * 内部调用 {@link #ofDeclaredTypes}。
     *
     * @param type 类型
     */
    static Set<DeclaredType> getHierarchicalTypes(
            TypeMirror type, boolean includeSelf, boolean includeSuperTypes, boolean includeSuperInterfaces) {
        return ofDeclaredTypes(
                getHierarchicalTypes(ofTypeElement(type), includeSelf, includeSuperTypes, includeSuperInterfaces));
    }

    /**
     * 内部调用 {@code ofTypeElement}。
     *
     * @param type 类型
     */
    static List<TypeMirror> getInterfaces(TypeElement type, Predicate<TypeMirror>... interfaceFilters) {
        return type == null
                ? emptyList()
                : filterAll((List<TypeMirror>) ofTypeElement(type).getInterfaces(), interfaceFilters);
    }

    /**
     * 结果取自 {@code getInterfaces(ofTypeElement(type), interfaceFilters)}。
     *
     * @param type 类型
     */
    static List<TypeMirror> getInterfaces(TypeMirror type, Predicate<TypeMirror>... interfaceFilters) {
        return getInterfaces(ofTypeElement(type), interfaceFilters);
    }

    /**
     * 内部调用 {@link #ofTypeElements}。
     *
     * @param type 类型
     */
    static Set<TypeElement> getAllInterfaces(TypeElement type, Predicate<TypeElement>... interfaceFilters) {
        return type == null ? emptySet() : filterAll(ofTypeElements(getAllInterfaces(type.asType())), interfaceFilters);
    }

    /**
     * 类型为空时返回 {@code emptySet()}。内部调用 {@code getInterfaces}。
     *
     * @param type 类型
     */
    static Set<? extends TypeMirror> getAllInterfaces(TypeMirror type, Predicate<TypeMirror>... interfaceFilters) {
        if (type == null) {
            return emptySet();
        }
        Set<TypeMirror> allInterfaces = new LinkedHashSet<>();
        getInterfaces(type).forEach(i -> {
            // Add current type's interfaces
            allInterfaces.add(i);
            // Add
            allInterfaces.addAll(getAllInterfaces(i));
        });
        // Add all super types' interfaces
        getAllSuperTypes(type).forEach(superType -> allInterfaces.addAll(getAllInterfaces(superType)));
        return filterAll(allInterfaces, interfaceFilters);
    }

    /**
     * 查找接口。
     * 结果取自 {@code filterFirst(getAllInterfaces(type), t -> isSameType(t, interfaceClassName))}。
     *
     * @param type 类型
     * @param interfaceClassName 接口类名称
     */
    static TypeMirror findInterface(TypeMirror type, CharSequence interfaceClassName) {
        return filterFirst(getAllInterfaces(type), t -> isSameType(t, interfaceClassName));
    }

    /**
     * 读取类型。相关处理委托给 {@code type.getTypeName}。
     *
     * @param type 类型
     * @return 类型
     */
    static TypeElement getType(ProcessingEnvironment processingEnv, Type type) {
        return type == null ? null : getType(processingEnv, type.getTypeName());
    }

    /**
     * 读取类型。
     *
     * @param type 类型
     * @return 类型
     */
    static TypeElement getType(ProcessingEnvironment processingEnv, TypeMirror type) {
        return type == null ? null : getType(processingEnv, type.toString());
    }

    /**
     * 读取类型。{@code processingEnv == null || typeName == null} 成立时返回 {@code null}。
     *
     * @param typeName 类型名称
     * @return 类型
     */
    static TypeElement getType(ProcessingEnvironment processingEnv, CharSequence typeName) {
        if (processingEnv == null || typeName == null) {
            return null;
        }
        Elements elements = processingEnv.getElementUtils();
        return elements.getTypeElement(typeName);
    }

    /**
     * 内部调用 {@code ofTypeElement}。
     *
     * @param type 类型
     */
    static TypeElement getSuperType(TypeElement type) {
        return type == null ? null : ofTypeElement(type.getSuperclass());
    }

    /**
     * 内部调用 {@code ofTypeElement}。
     *
     * @param type 类型
     */
    static DeclaredType getSuperType(TypeMirror type) {
        TypeElement superType = getSuperType(ofTypeElement(type));
        return superType == null ? null : ofDeclaredType(superType.asType());
    }

    /**
     * 结果取自 {@code getAllSuperTypes(type, EMPTY_ARRAY)}。
     *
     * @param type 类型
     */
    static Set<TypeElement> getAllSuperTypes(TypeElement type) {
        return getAllSuperTypes(type, EMPTY_ARRAY);
    }

    /**
     * 类型为空时返回 {@code emptySet()}。内部调用 {@code getSuperType}。
     *
     * @param type 类型
     */
    static Set<TypeElement> getAllSuperTypes(TypeElement type, Predicate<TypeElement>... typeFilters) {
        if (type == null) {
            return emptySet();
        }

        Set<TypeElement> allSuperTypes = new LinkedHashSet<>();
        TypeElement superType = getSuperType(type);
        if (superType != null) {
            // add super type
            allSuperTypes.add(superType);
            // add ancestors' types
            allSuperTypes.addAll(getAllSuperTypes(superType));
        }
        return filterAll(allSuperTypes, typeFilters);
    }

    /**
     * 结果取自 {@code getAllSuperTypes(type, EMPTY_ARRAY)}。
     *
     * @param type 类型
     */
    static Set<DeclaredType> getAllSuperTypes(TypeMirror type) {
        return getAllSuperTypes(type, EMPTY_ARRAY);
    }

    /**
     * 结果取自 {@code filterAll(ofDeclaredTypes(getAllSuperTypes(ofTypeElement(type))), typeFilters)}。
     *
     * @param type 类型
     */
    static Set<DeclaredType> getAllSuperTypes(TypeMirror type, Predicate<DeclaredType>... typeFilters) {
        return filterAll(ofDeclaredTypes(getAllSuperTypes(ofTypeElement(type))), typeFilters);
    }

    /**
     * 判断声明的类型条件是否成立。
     * 判定条件为 {@code element != null && isDeclaredType(element.asType())}。
     *
     * @return 条件是否成立
     */
    static boolean isDeclaredType(Element element) {
        return element != null && isDeclaredType(element.asType());
    }

    /**
     * 判断声明的类型条件是否成立。判定条件为 {@code type instanceof DeclaredType}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    static boolean isDeclaredType(TypeMirror type) {
        return type instanceof DeclaredType;
    }

    /**
     * 相关处理委托给 {@code element.asType}。
     */
    static DeclaredType ofDeclaredType(Element element) {
        return element == null ? null : ofDeclaredType(element.asType());
    }

    /**
     * 其中判断声明的类型条件是否成立的步骤交给 {@code isDeclaredType}。
     *
     * @param type 类型
     */
    static DeclaredType ofDeclaredType(TypeMirror type) {
        return isDeclaredType(type) ? (DeclaredType) type : null;
    }

    /**
     * 检查当前状态。判定条件为 {@code element instanceof TypeElement}。
     *
     * @return 条件是否成立
     */
    static boolean isTypeElement(Element element) {
        return element instanceof TypeElement;
    }

    /**
     * 内部调用 {@code ofDeclaredType}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    static boolean isTypeElement(TypeMirror type) {
        DeclaredType declaredType = ofDeclaredType(type);
        return declaredType != null && isTypeElement(declaredType.asElement());
    }

    /**
     * 内部调用 {@code isTypeElement}。
     */
    static TypeElement ofTypeElement(Element element) {
        return isTypeElement(element) ? (TypeElement) element : null;
    }

    /**
     * 声明的类型有值时返回 {@code ofTypeElement(declaredType.asElement())}。
     * 内部调用 {@code ofDeclaredType}。
     *
     * @param type 类型
     */
    static TypeElement ofTypeElement(TypeMirror type) {
        DeclaredType declaredType = ofDeclaredType(type);
        if (declaredType != null) {
            return ofTypeElement(declaredType.asElement());
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code elements.spliterator}。
     */
    static Set<DeclaredType> ofDeclaredTypes(Iterable<? extends Element> elements) {
        return elements == null
                ? emptySet()
                : stream(elements.spliterator(), false)
                        .map(TypeUtils::ofTypeElement)
                        .filter(Objects::nonNull)
                        .map(Element::asType)
                        .map(TypeUtils::ofDeclaredType)
                        .filter(Objects::nonNull)
                        .collect(LinkedHashSet::new, Set::add, Set::addAll);
    }

    /**
     * 相关处理委托给 {@code types.spliterator}。
     *
     * @param types 类型集合
     */
    static Set<TypeElement> ofTypeElements(Iterable<? extends TypeMirror> types) {
        return types == null
                ? emptySet()
                : stream(types.spliterator(), false)
                        .map(TypeUtils::ofTypeElement)
                        .filter(Objects::nonNull)
                        .collect(LinkedHashSet::new, Set::add, Set::addAll);
    }

    /**
     * 新建并返回 {@code ArrayList}。列出声明的类型集合。
     */
    static List<DeclaredType> listDeclaredTypes(Iterable<? extends Element> elements) {
        return new ArrayList<>(ofDeclaredTypes(elements));
    }

    /**
     * 新建并返回 {@code ArrayList}。
     *
     * @param types 类型集合
     */
    static List<TypeElement> listTypeElements(Iterable<? extends TypeMirror> types) {
        return new ArrayList<>(ofTypeElements(types));
    }

    /**
     * 读取资源。结果取自 {@code getResource(processingEnv, ofDeclaredType(type))}。
     *
     * @param type 类型
     * @return 资源
     */
    static URL getResource(ProcessingEnvironment processingEnv, Element type) {
        return getResource(processingEnv, ofDeclaredType(type));
    }

    /**
     * 读取资源。
     *
     * @param type 类型
     * @return 资源
     */
    static URL getResource(ProcessingEnvironment processingEnv, TypeMirror type) {
        return type == null ? null : getResource(processingEnv, type.toString());
    }

    /**
     * 读取资源。其中读取资源名称的步骤交给 {@link #getResourceName}。
     *
     * @param type 类型
     * @return 资源
     */
    static URL getResource(ProcessingEnvironment processingEnv, CharSequence type) {
        String relativeName = getResourceName(type);
        URL resource = null;
        try {
            if (relativeName != null) {
                FileObject fileObject =
                        processingEnv.getFiler().getResource(StandardLocation.CLASS_OUTPUT, "", relativeName);
                resource = fileObject.toUri().toURL();
                // try to open it
                resource.getContent();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return resource;
    }

    /**
     * 读取资源名称。
     *
     * @param type 类型
     * @return 资源名称
     */
    static String getResourceName(CharSequence type) {
        return type == null ? null : type.toString().replace('.', '/').concat(".class");
    }

    /**
     * 转换为字符串。内部调用 {@code ofTypeElement}。
     *
     * @param type 类型
     */
    static String toString(TypeMirror type) {
        TypeElement element = ofTypeElement(type);
        if (element != null) {
            List<? extends TypeParameterElement> typeParameterElements = element.getTypeParameters();
            if (!typeParameterElements.isEmpty()) {
                List<? extends TypeMirror> typeMirrors;
                if (type instanceof DeclaredType) {
                    typeMirrors = ((DeclaredType) type).getTypeArguments();
                } else {
                    typeMirrors = invokeMethod(type, "getTypeArguments");
                }
                StringBuilder typeBuilder = new StringBuilder(element.toString());
                typeBuilder.append('<');
                for (int i = 0; i < typeMirrors.size(); i++) {
                    if (i > 0) {
                        typeBuilder.append(", ");
                    }
                    typeBuilder.append(typeMirrors.get(i).toString());
                }
                typeBuilder.append('>');
                return typeBuilder.toString();
            }
        }
        return type.toString();
    }
}
