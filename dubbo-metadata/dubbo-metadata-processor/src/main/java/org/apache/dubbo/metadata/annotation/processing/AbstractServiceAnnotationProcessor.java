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
package org.apache.dubbo.metadata.annotation.processing;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.Processor;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Elements;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static javax.lang.model.util.ElementFilter.methodsIn;
import static org.apache.dubbo.metadata.annotation.processing.util.ServiceAnnotationUtils.SUPPORTED_ANNOTATION_TYPES;

/**
 * 服务元数据中的处理器。承接 {@code AbstractProcessor} 的约定。
 *
 * Abstract {@link Processor} for the classes that were annotated by Dubbo's @Service
 *
 * @since 2.7.6
 */
public abstract class AbstractServiceAnnotationProcessor extends AbstractProcessor {

    /** 由 {@link #init} 更新的状态。 */
    protected Elements elements;

    private List<? extends Element> objectMembers;

    /**
     * 相关处理委托给 {@code super.init}。
     */
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        this.elements = processingEnv.getElementUtils();
        this.objectMembers = elements.getAllMembers(elements.getTypeElement(Object.class.getName()));
    }

    /**
     * 相关处理委托给 {@code members.removeAll}。
     *
     * @param type 类型
     */
    protected List<? extends Element> getActualMembers(TypeElement type) {
        List<? extends Element> members = new LinkedList<>(elements.getAllMembers(type));
        members.removeAll(objectMembers);
        return members;
    }

    /**
     * 读取实际值方法集合。结果取自 {@code methodsIn(getActualMembers(type))}。
     *
     * @param type 类型
     * @return 实际值方法集合
     */
    protected List<? extends ExecutableElement> getActualMethods(TypeElement type) {
        return methodsIn(getActualMembers(type));
    }

    /**
     * 读取实际值方法集合映射表。其中读取实际值方法集合的步骤交给 {@link #getActualMethods}。
     *
     * @param type 类型
     * @return 实际值方法集合映射表
     */
    protected Map<String, ExecutableElement> getActualMethodsMap(TypeElement type) {
        Map<String, ExecutableElement> methodsMap = new HashMap<>();
        getActualMethods(type).forEach(method -> {
            methodsMap.put(method.toString(), method);
        });
        return methodsMap;
    }

    /**
     * {@code !ElementKind.METHOD.equals(method.getKind())} 成立时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code method.getKind}。
     *
     * @param method 方法
     */
    public static String getMethodSignature(ExecutableElement method) {
        if (!ElementKind.METHOD.equals(method.getKind())) {
            throw new IllegalArgumentException("The argument must be Method Kind");
        }

        StringBuilder methodSignatureBuilder = new StringBuilder();

        method.getModifiers().forEach(member -> {
            methodSignatureBuilder.append(member).append(' ');
        });

        methodSignatureBuilder.append(method.getReturnType()).append(' ').append(method.toString());

        return methodSignatureBuilder.toString();
    }

    /**
     * 结果取自 {@code elements.getTypeElement(className)}。
     *
     * @param className 类名
     */
    protected TypeElement getTypeElement(CharSequence className) {
        return elements.getTypeElement(className);
    }

    /**
     * 结果取自 {@code this.elements.getPackageOf(type)}。
     *
     * @param type 类型
     */
    protected PackageElement getPackageElement(Element type) {
        return this.elements.getPackageOf(type);
    }

    /**
     * 读取支持的来源版本。结果取自 {@code SourceVersion.latest()}。
     *
     * @return 支持的来源版本
     */
    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latest();
    }

    /**
     * 读取支持的注解类型集合。
     *
     * @return 支持的注解类型集合
     */
    @Override
    public final Set<String> getSupportedAnnotationTypes() {
        return SUPPORTED_ANNOTATION_TYPES;
    }
}
