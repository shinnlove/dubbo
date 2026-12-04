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
package org.apache.dubbo.metadata.annotation.processing.builder;

import org.apache.dubbo.metadata.annotation.processing.AbstractAnnotationProcessingTest;
import org.apache.dubbo.metadata.annotation.processing.model.Color;
import org.apache.dubbo.metadata.definition.model.TypeDefinition;

import javax.lang.model.element.TypeElement;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link org.apache.dubbo.metadata.annotation.processing.builder.EnumTypeDefinitionBuilder} 的测试。
 * 可从 {@code testAccept} 查看测试输入和断言。
 *
 * {@link EnumTypeDefinitionBuilder} Test
 *
 * @since 2.7.6
 */
class EnumTypeDefinitionBuilderTest extends AbstractAnnotationProcessingTest {

    /** 由 {@code beforeEach} 更新的状态。 */
    private EnumTypeDefinitionBuilder builder;

    /**
     * 将处理委托给下层对象。具体调用 {@code classesToBeCompiled.add(Color.class)}。
     */
    @Override
    protected void addCompiledClasses(Set<Class<?>> classesToBeCompiled) {
        classesToBeCompiled.add(Color.class);
    }

    /**
     * 将 {@code new EnumTypeDefinitionBuilder()} 保存到字段 {@code builder}。
     */
    @Override
    protected void beforeEach() {
        builder = new EnumTypeDefinitionBuilder();
    }

    /**
     * 验证 {@code builder.accept(processingEnv, typeElement.asType())} 为真。
     */
    @Test
    void testAccept() {
        TypeElement typeElement = getType(Color.class);
        assertTrue(builder.accept(processingEnv, typeElement.asType()));
    }

    /**
     * 核对 {@code typeDefinition.getEnums()} 的结果，预期为 {@code asList("RED", "YELLOW", "BLUE")}。
     */
    @Test
    void testBuild() {
        TypeElement typeElement = getType(Color.class);
        Map<String, TypeDefinition> typeCache = new HashMap<>();
        TypeDefinition typeDefinition = TypeDefinitionBuilder.build(processingEnv, typeElement, typeCache);
        assertEquals(Color.class.getName(), typeDefinition.getType());
        assertEquals(asList("RED", "YELLOW", "BLUE"), typeDefinition.getEnums());
        //        assertEquals(typeDefinition.getTypeBuilderName(), builder.getClass().getName());
    }
}
