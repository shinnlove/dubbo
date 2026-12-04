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
package org.apache.dubbo.metadata.tools;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.TypeElement;

import java.util.Set;

import static javax.lang.model.SourceVersion.latestSupported;

/**
 * 测试使用的 {@code TestProcessor}，以 {@code AbstractProcessor} 作为协作契约。
 *
 * {@link Processor} for test
 *
 * @since 2.7.6
 */
@SupportedAnnotationTypes("*")
public class TestProcessor extends AbstractProcessor {

    /**
     * 此实现固定返回 {@code false}。
     *
     * @param annotations 注解集合
     * @return 条件是否成立
     */
    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        return false;
    }

    /**
     * 返回路径中使用 {@code super.processingEnv} 作为结果。
     */
    public ProcessingEnvironment getProcessingEnvironment() {
        return super.processingEnv;
    }

    /**
     * 读取支持的来源版本。结果取自 {@code latestSupported()}。
     *
     * @return 支持的来源版本
     */
    public SourceVersion getSupportedSourceVersion() {
        return latestSupported();
    }
}
