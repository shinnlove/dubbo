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
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.TypeElement;

import java.lang.reflect.Method;
import java.util.Set;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;

import static javax.lang.model.SourceVersion.latestSupported;

/**
 * 测试使用的 {@code AnnotationProcessingTestProcessor}，以 {@code AbstractProcessor} 作为协作契约。
 */
@SupportedAnnotationTypes("*")
public class AnnotationProcessingTestProcessor extends AbstractProcessor {

    private final AbstractAnnotationProcessingTest abstractAnnotationProcessingTest;

    /** 测试使用的本次调用描述。 */
    private final InvocationInterceptor.Invocation<Void> invocation;

    /** 测试使用的本次调用描述上下文。 */
    private final ReflectiveInvocationContext<Method> invocationContext;

    /** 测试使用的扩展上下文。 */
    private final ExtensionContext extensionContext;

    /**
     * 构造时保存{@code abstractAnnotationProcessingTest}、本次调用描述、本次调用描述上下文。
     *
     * @param invocation 本次调用描述
     * @param invocationContext 本次调用描述上下文
     * @param extensionContext 扩展上下文
     */
    public AnnotationProcessingTestProcessor(
            AbstractAnnotationProcessingTest abstractAnnotationProcessingTest,
            InvocationInterceptor.Invocation<Void> invocation,
            ReflectiveInvocationContext<Method> invocationContext,
            ExtensionContext extensionContext) {
        this.abstractAnnotationProcessingTest = abstractAnnotationProcessingTest;
        this.invocation = invocation;
        this.invocationContext = invocationContext;
        this.extensionContext = extensionContext;
    }

    /**
     * 内部调用 {@code prepare}。
     *
     * @param annotations 注解集合
     * @return 条件是否成立
     */
    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        if (!roundEnv.processingOver()) {
            prepare();
            abstractAnnotationProcessingTest.beforeEach();
            try {
                invocation.proceed();
            } catch (Throwable throwable) {
                throw new RuntimeException(throwable);
            }
        }
        return false;
    }

    /**
     * 相关处理委托给 {@code super.processingEnv.getElementUtils}。
     */
    private void prepare() {
        abstractAnnotationProcessingTest.processingEnv = super.processingEnv;
        abstractAnnotationProcessingTest.elements = super.processingEnv.getElementUtils();
        abstractAnnotationProcessingTest.types = super.processingEnv.getTypeUtils();
    }

    /**
     * 读取支持的来源版本。结果取自 {@code latestSupported()}。
     *
     * @return 支持的来源版本
     */
    @Override
    public SourceVersion getSupportedSourceVersion() {
        return latestSupported();
    }
}
