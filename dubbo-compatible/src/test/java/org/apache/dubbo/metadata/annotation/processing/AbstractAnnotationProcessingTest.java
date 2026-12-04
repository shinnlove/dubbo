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

import org.apache.dubbo.metadata.annotation.processing.util.TypeUtils;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;

import java.lang.annotation.Annotation;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * {@code AbstractAnnotationProcessing} 的测试。
 *
 * Abstract {@link Annotation} Processing Test case
 *
 * @since 2.7.6
 */
@ExtendWith(CompilerInvocationInterceptor.class)
public abstract class AbstractAnnotationProcessingTest {

    static ThreadLocal<AbstractAnnotationProcessingTest> testInstanceHolder = new ThreadLocal<>();

    protected ProcessingEnvironment processingEnv;

    protected Elements elements;

    /** 测试使用的类型集合。 */
    protected Types types;

    /**
     * 执行用例前调用 {@code testInstanceHolder.set}，准备测试环境。
     */
    @BeforeEach
    public final void init() {
        testInstanceHolder.set(this);
    }

    /**
     * 用例结束后调用 {@code testInstanceHolder.remove}，完成测试清理。
     */
    @AfterEach
    public final void destroy() {
        testInstanceHolder.remove();
    }

    /**
     * 测试服务的 {@code addCompiledClasses} 契约。
     */
    protected abstract void addCompiledClasses(Set<Class<?>> classesToBeCompiled);

    /**
     * 测试服务的 {@code beforeEach} 契约。
     */
    protected abstract void beforeEach();

    /**
     * 读取类型。结果取自 {@code TypeUtils.getType(processingEnv, type)}。
     *
     * @param type 类型
     * @return 类型
     */
    protected TypeElement getType(Class<?> type) {
        return TypeUtils.getType(processingEnv, type);
    }
}
