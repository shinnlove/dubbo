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

import org.apache.dubbo.metadata.definition.model.TypeDefinition;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.type.PrimitiveType;
import javax.lang.model.type.TypeMirror;

import java.util.Map;

import static org.apache.dubbo.metadata.annotation.processing.util.TypeUtils.isPrimitiveType;

/**
 * 在 Dubbo SPI 配置中以 {@code primitive-type} 登记到 {@link org.apache.dubbo.metadata.annotation.processing.builder.TypeBuilder}。
 * 所在模块负责服务元数据。
 *
 * {@link TypeBuilder} for Java {@link PrimitiveType primitive type}
 *
 * @since 2.7.6
 */
public class PrimitiveTypeDefinitionBuilder implements TypeBuilder<PrimitiveType> {

    /**
     * 检查当前状态。判定条件为 {@code isPrimitiveType(type)}。
     *
     * @param type 类型
     * @see org.apache.dubbo.metadata.annotation.processing.builder.TypeBuilder#accept
     */
    @Override
    public boolean accept(ProcessingEnvironment processingEnv, TypeMirror type) {
        return isPrimitiveType(type);
    }

    /**
     * 返回路径中使用 {@code typeDefinition} 作为结果。
     *
     * @param type 类型
     * @param typeCache 类型缓存
     * @see org.apache.dubbo.metadata.annotation.processing.builder.TypeBuilder#build
     */
    @Override
    public TypeDefinition build(
            ProcessingEnvironment processingEnv, PrimitiveType type, Map<String, TypeDefinition> typeCache) {
        TypeDefinition typeDefinition = new TypeDefinition(type.toString());
        return typeDefinition;
    }

    /**
     * 读取优先级。
     *
     * @see org.apache.dubbo.common.lang.Prioritized#getPriority
     */
    @Override
    public int getPriority() {
        return MIN_PRIORITY - 3;
    }
}
