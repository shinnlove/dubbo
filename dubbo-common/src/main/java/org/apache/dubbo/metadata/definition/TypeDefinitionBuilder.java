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
package org.apache.dubbo.metadata.definition;

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.metadata.definition.builder.DefaultTypeBuilder;
import org.apache.dubbo.metadata.definition.builder.TypeBuilder;
import org.apache.dubbo.metadata.definition.model.TypeDefinition;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 服务元数据中的构建器。处理入口为 {@code build}。
 *
 * 2015/1/27.
 */
public class TypeDefinitionBuilder {
    /** 记录 TypeDefinitionBuilder 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(TypeDefinitionBuilder.class);

    public static List<TypeBuilder> BUILDERS;

    /**
     * 将 {@code new ArrayList<>(tbs)} 保存到字段 {@code BUILDERS}。
     *
     * @param model 模型
     */
    public static void initBuilders(FrameworkModel model) {
        Set<TypeBuilder> tbs = model.getExtensionLoader(TypeBuilder.class).getSupportedExtensionInstances();
        BUILDERS = new ArrayList<>(tbs);
    }

    /**
     * 其中读取泛化调用标记类型构建器的步骤交给 {@link #getGenericTypeBuilder}。
     *
     * @param type 类型
     * @param clazz Java类型
     * @param typeCache 类型缓存
     */
    public static TypeDefinition build(Type type, Class<?> clazz, Map<String, TypeDefinition> typeCache) {
        TypeBuilder builder = getGenericTypeBuilder(clazz);
        TypeDefinition td;

        if (clazz.isPrimitive() || ClassUtils.isSimpleType(clazz)) { // changed since 2.7.6
            td = new TypeDefinition(clazz.getCanonicalName());
            typeCache.put(clazz.getCanonicalName(), td);
        } else if (builder != null) {
            td = builder.build(type, clazz, typeCache);
        } else {
            td = DefaultTypeBuilder.build(clazz, typeCache);
        }
        return td;
    }

    /**
     * 读取泛化调用标记类型构建器。相关处理委托给 {@code builder.accept}。
     *
     * @param clazz Java类型
     * @return 泛化调用标记类型构建器
     */
    private static TypeBuilder getGenericTypeBuilder(Class<?> clazz) {
        for (TypeBuilder builder : BUILDERS) {
            try {
                if (builder.accept(clazz)) {
                    return builder;
                }
            } catch (NoClassDefFoundError cnfe) {
                // ignore
                logger.info("Throw classNotFound (" + cnfe.getMessage() + ") in " + builder.getClass());
            }
        }
        return null;
    }

    /** 类型缓存的索引，映射类型为 {@code Map<String, TypeDefinition>}。 */
    private final Map<String, TypeDefinition> typeCache = new HashMap<>();

    /**
     * 结果取自 {@code build(type, clazz, typeCache)}。
     *
     * @param type 类型
     * @param clazz Java类型
     */
    public TypeDefinition build(Type type, Class<?> clazz) {
        return build(type, clazz, typeCache);
    }

    /**
     * 新建并返回 {@code ArrayList}。
     */
    public List<TypeDefinition> getTypeDefinitions() {
        return new ArrayList<>(typeCache.values());
    }
}
