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
package org.apache.dubbo.mcp.util;

import org.apache.dubbo.mcp.JsonSchemaType;
import org.apache.dubbo.mcp.McpConstant;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MCP 服务适配中的 {@code TypeSchemaUtils}。可从 {@code resolveTypeSchema} 查看具体处理。
 */
public final class TypeSchemaUtils {

    /**
     * 解析类型模式定义。其中判断基本类型类型条件是否成立的步骤交给 {@link #isPrimitiveType}。
     *
     * @param genericType 泛化调用标记类型
     * @param description 描述
     */
    public static TypeSchemaInfo resolveTypeSchema(Class<?> javaType, Type genericType, String description) {
        TypeSchemaInfo.Builder builder =
                TypeSchemaInfo.builder().description(description).javaType(javaType.getName());

        if (isPrimitiveType(javaType)) {
            return builder.type(getPrimitiveJsonSchemaType(javaType))
                    .format(getFormatForType(javaType))
                    .build();
        }

        if (javaType.isArray()) {
            TypeSchemaInfo itemSchema =
                    resolveTypeSchema(javaType.getComponentType(), javaType.getComponentType(), "Array item");
            return builder.type(JsonSchemaType.ARRAY_SCHEMA.getJsonSchemaType())
                    .items(itemSchema)
                    .build();
        }

        if (genericType instanceof ParameterizedType) {
            return resolveParameterizedType((ParameterizedType) genericType, javaType, description, builder);
        }

        if (java.util.Collection.class.isAssignableFrom(javaType)) {
            return builder.type(JsonSchemaType.ARRAY_SCHEMA.getJsonSchemaType())
                    .items(TypeSchemaInfo.builder()
                            .type(JsonSchemaType.STRING_SCHEMA.getJsonSchemaType())
                            .description("Collection item")
                            .build())
                    .build();
        }

        if (java.util.Map.class.isAssignableFrom(javaType)) {
            return builder.type(JsonSchemaType.OBJECT_SCHEMA.getJsonSchemaType())
                    .additionalProperties(TypeSchemaInfo.builder()
                            .type(JsonSchemaType.STRING_SCHEMA.getJsonSchemaType())
                            .description("Map value")
                            .build())
                    .build();
        }

        if (javaType.isEnum()) {
            Object[] enumConstants = javaType.getEnumConstants();
            List<String> enumValues = new ArrayList<>();
            if (enumConstants != null) {
                for (Object enumConstant : enumConstants) {
                    enumValues.add(enumConstant.toString());
                }
            }
            return builder.type(JsonSchemaType.STRING_SCHEMA.getJsonSchemaType())
                    .enumValues(enumValues)
                    .build();
        }

        if (isDateTimeType(javaType)) {
            return builder.type(JsonSchemaType.STRING_SCHEMA.getJsonSchemaType())
                    .format(getDateTimeFormat(javaType))
                    .build();
        }

        return builder.type(JsonSchemaType.OBJECT_SCHEMA.getJsonSchemaType())
                .description(
                        description != null
                                ? description + " (POJO type: " + javaType.getSimpleName() + ")"
                                : "Complex object of type " + javaType.getSimpleName())
                .build();
    }

    /**
     * 内部调用 {@link #getClassFromType}。
     *
     * @param paramType 参数类型
     * @param rawType 原始内容类型
     * @param description 描述
     * @param builder 构建器
     */
    private static TypeSchemaInfo resolveParameterizedType(
            ParameterizedType paramType, Class<?> rawType, String description, TypeSchemaInfo.Builder builder) {

        Type[] typeArgs = paramType.getActualTypeArguments();

        if (java.util.Collection.class.isAssignableFrom(rawType)) {
            TypeSchemaInfo itemSchema;
            if (typeArgs.length > 0) {
                Class<?> itemType = getClassFromType(typeArgs[0]);
                itemSchema = resolveTypeSchema(itemType, typeArgs[0], "Collection item");
            } else {
                itemSchema = TypeSchemaInfo.builder()
                        .type(JsonSchemaType.STRING_SCHEMA.getJsonSchemaType())
                        .description("Collection item")
                        .build();
            }
            return builder.type(JsonSchemaType.ARRAY_SCHEMA.getJsonSchemaType())
                    .items(itemSchema)
                    .build();
        }

        if (java.util.Map.class.isAssignableFrom(rawType)) {
            TypeSchemaInfo valueSchema;
            if (typeArgs.length > 1) {
                Class<?> valueType = getClassFromType(typeArgs[1]);
                valueSchema = resolveTypeSchema(valueType, typeArgs[1], "Map value");
            } else {
                valueSchema = TypeSchemaInfo.builder()
                        .type(JsonSchemaType.STRING_SCHEMA.getJsonSchemaType())
                        .description("Map value")
                        .build();
            }
            return builder.type(JsonSchemaType.OBJECT_SCHEMA.getJsonSchemaType())
                    .additionalProperties(valueSchema)
                    .build();
        }

        return builder.type(JsonSchemaType.OBJECT_SCHEMA.getJsonSchemaType())
                .description(
                        description != null
                                ? description + " (Generic type: " + rawType.getSimpleName() + ")"
                                : "Complex generic object of type " + rawType.getSimpleName())
                .build();
    }

    /**
     * 转换为模式定义映射表。通过 {@code schemaMap} 记录键值映射。
     *
     * @param schemaInfo 模式定义信息
     */
    public static Map<String, Object> toSchemaMap(TypeSchemaInfo schemaInfo) {
        Map<String, Object> schemaMap = new HashMap<>();

        schemaMap.put(McpConstant.SCHEMA_PROPERTY_TYPE, schemaInfo.getType());

        if (schemaInfo.getFormat() != null) {
            schemaMap.put(McpConstant.SCHEMA_PROPERTY_FORMAT, schemaInfo.getFormat());
        }

        if (schemaInfo.getDescription() != null) {
            schemaMap.put(McpConstant.SCHEMA_PROPERTY_DESCRIPTION, schemaInfo.getDescription());
        }

        if (schemaInfo.getEnumValues() != null && !schemaInfo.getEnumValues().isEmpty()) {
            schemaMap.put(McpConstant.SCHEMA_PROPERTY_ENUM, schemaInfo.getEnumValues());
        }

        if (schemaInfo.getItems() != null) {
            schemaMap.put(McpConstant.SCHEMA_PROPERTY_ITEMS, toSchemaMap(schemaInfo.getItems()));
        }

        if (schemaInfo.getAdditionalProperties() != null) {
            schemaMap.put(
                    McpConstant.SCHEMA_PROPERTY_ADDITIONAL_PROPERTIES,
                    toSchemaMap(schemaInfo.getAdditionalProperties()));
        }

        return schemaMap;
    }

    /**
     * {@code type instanceof Class} 成立时返回 {@code resolveTypeSchema((Class<?>) type, type, description)}。
     * 其中解析类型模式定义的步骤交给 {@link #resolveTypeSchema}。
     *
     * @param type 类型
     * @param description 描述
     */
    public static TypeSchemaInfo resolveNestedType(Type type, String description) {
        if (type instanceof Class) {
            return resolveTypeSchema((Class<?>) type, type, description);
        }

        if (type instanceof ParameterizedType paramType) {
            Class<?> rawType = (Class<?>) paramType.getRawType();
            return resolveTypeSchema(rawType, type, description);
        }

        if (type instanceof TypeVariable) {
            Type[] bounds = ((TypeVariable<?>) type).getBounds();
            if (bounds.length > 0) {
                return resolveNestedType(bounds[0], description);
            }
        }

        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            if (upperBounds.length > 0) {
                return resolveNestedType(upperBounds[0], description);
            }
        }

        if (type instanceof GenericArrayType) {
            Type componentType = ((GenericArrayType) type).getGenericComponentType();
            TypeSchemaInfo itemSchema = resolveNestedType(componentType, "Array item");
            return TypeSchemaInfo.builder()
                    .type(JsonSchemaType.ARRAY_SCHEMA.getJsonSchemaType())
                    .items(itemSchema)
                    .description(description)
                    .build();
        }

        // Fallback to object type
        return TypeSchemaInfo.builder()
                .type(JsonSchemaType.OBJECT_SCHEMA.getJsonSchemaType())
                .description(description != null ? description : "Unknown type")
                .build();
    }

    /**
     * 判断基本类型类型条件是否成立。判定条件为 {@code JsonSchemaType.fromJavaType(type) != null}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    public static boolean isPrimitiveType(Class<?> type) {
        return JsonSchemaType.fromJavaType(type) != null;
    }

    /**
     * 读取基本类型JSON模式定义类型。相关处理委托给 {@code JsonSchemaType.fromJavaType}。
     *
     * @return 基本类型JSON模式定义类型
     */
    public static String getPrimitiveJsonSchemaType(Class<?> javaType) {
        JsonSchemaType mapping = JsonSchemaType.fromJavaType(javaType);
        return mapping != null ? mapping.getJsonSchemaType() : JsonSchemaType.STRING_SCHEMA.getJsonSchemaType();
    }

    /**
     * 相关处理委托给 {@code JsonSchemaType.fromJavaType}。
     */
    public static String getFormatForType(Class<?> javaType) {
        JsonSchemaType mapping = JsonSchemaType.fromJavaType(javaType);
        return mapping != null ? mapping.getJsonSchemaFormat() : null;
    }

    /**
     * 相关处理委托给 {@code java.util.Date.class.isAssignableFrom}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    public static boolean isDateTimeType(Class<?> type) {
        return java.util.Date.class.isAssignableFrom(type)
                || java.time.temporal.Temporal.class.isAssignableFrom(type)
                || java.util.Calendar.class.isAssignableFrom(type);
    }

    /**
     * {@code java.time.LocalDate.class.isAssignableFrom(type)} 成立时返回 {@code JsonSchemaType.DATE_FORMAT.getJsonSchemaFormat()}。
     * 相关处理委托给 {@code java.time.LocalDate.class.isAssignableFrom}。
     *
     * @param type 类型
     */
    public static String getDateTimeFormat(Class<?> type) {
        if (java.time.LocalDate.class.isAssignableFrom(type)) {
            return JsonSchemaType.DATE_FORMAT.getJsonSchemaFormat();
        }
        if (java.time.LocalTime.class.isAssignableFrom(type) || java.time.OffsetTime.class.isAssignableFrom(type)) {
            return JsonSchemaType.TIME_FORMAT.getJsonSchemaFormat();
        }
        return JsonSchemaType.DATE_TIME_FORMAT.getJsonSchemaFormat();
    }

    /**
     * {@code type instanceof Class} 成立时返回 {@code (Class<?>) type}。
     * 相关处理委托给 {@code java.lang.reflect.Array.newInstance}。
     *
     * @param type 类型
     * @return 对应的 Java 类型
     */
    public static Class<?> getClassFromType(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return (Class<?>) ((ParameterizedType) type).getRawType();
        }
        if (type instanceof GenericArrayType) {
            Type componentType = ((GenericArrayType) type).getGenericComponentType();
            Class<?> componentClass = getClassFromType(componentType);
            return java.lang.reflect.Array.newInstance(componentClass, 0).getClass();
        }
        if (type instanceof TypeVariable) {
            Type[] bounds = ((TypeVariable<?>) type).getBounds();
            if (bounds.length > 0) {
                return getClassFromType(bounds[0]);
            }
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            if (upperBounds.length > 0) {
                return getClassFromType(upperBounds[0]);
            }
        }
        return Object.class;
    }

    /**
     * 检查当前状态。判定条件为 {@code isPrimitiveType(type)}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    public static boolean isPrimitiveOrWrapper(Class<?> type) {
        return isPrimitiveType(type);
    }

    /**
     * 保存MCP 服务适配所需的类型、{@code format}、描述。相关操作从 {@code builder} 进入。
     */
    public static class TypeSchemaInfo {
        /** 类型。保存 {@link #getType} 返回的值。 */
        private final String type;

        /** 保存 {@link #getFormat} 返回的值。 */
        private final String format;

        /** 描述。保存 {@link #getDescription} 返回的值。 */
        private final String description;

        /** 保存 {@link #getJavaType} 返回的值。 */
        private final String javaType;

        /** 枚举多个值。保存 {@link #getEnumValues} 返回的值。 */
        private final List<String> enumValues;

        /** 保存 {@link #getItems} 返回的值。 */
        private final TypeSchemaInfo items;

        /** 保存 {@link #getAdditionalProperties} 返回的值。 */
        private final TypeSchemaInfo additionalProperties;

        /**
         * 使用构建器 创建 {@code TypeSchemaInfo}。
         *
         * @param builder 构建器
         */
        private TypeSchemaInfo(Builder builder) {
            this.type = builder.type;
            this.format = builder.format;
            this.description = builder.description;
            this.javaType = builder.javaType;
            this.enumValues = builder.enumValues;
            this.items = builder.items;
            this.additionalProperties = builder.additionalProperties;
        }

        /**
         * 新建并返回 {@code Builder}。
         */
        public static Builder builder() {
            return new Builder();
        }

        /**
         * 读取类型。
         *
         * @return 类型
         */
        public String getType() {
            return type;
        }

        /**
         * 返回字段 {@code format}。
         */
        public String getFormat() {
            return format;
        }

        /**
         * 读取描述。
         *
         * @return 描述
         */
        public String getDescription() {
            return description;
        }

        /**
         * 返回字段 {@code javaType}。
         */
        public String getJavaType() {
            return javaType;
        }

        /**
         * 读取枚举多个值。
         *
         * @return 枚举多个值
         */
        public List<String> getEnumValues() {
            return enumValues;
        }

        /**
         * 返回字段 {@code items}。
         */
        public TypeSchemaInfo getItems() {
            return items;
        }

        /**
         * 返回字段 {@code additionalProperties}。
         */
        public TypeSchemaInfo getAdditionalProperties() {
            return additionalProperties;
        }

        /**
         * MCP 服务适配中的构建器。处理入口为 {@code build}。
         */
        public static class Builder {
            /** 类型。由 {@link #type} 更新的状态。 */
            private String type;

            /** 由 {@link #format} 更新的状态。 */
            private String format;

            /** 描述。由 {@link #description} 更新的状态。 */
            private String description;

            /** 由 {@link #javaType} 更新的状态。 */
            private String javaType;

            /** 枚举多个值。由 {@link #enumValues} 更新的状态。 */
            private List<String> enumValues;

            /** 由 {@link #items} 更新的状态。 */
            private TypeSchemaInfo items;

            /** 由 {@link #additionalProperties} 更新的状态。 */
            private TypeSchemaInfo additionalProperties;

            /**
             * 设置类型。返回当前对象以便连续配置。
             *
             * @param type 类型
             */
            public Builder type(String type) {
                this.type = type;
                return this;
            }

            /**
             * 将 {@code format} 保存到字段 {@code format}。返回当前对象以便连续配置。
             */
            public Builder format(String format) {
                this.format = format;
                return this;
            }

            /**
             * 设置描述。返回当前对象以便连续配置。
             *
             * @param description 描述
             */
            public Builder description(String description) {
                this.description = description;
                return this;
            }

            /**
             * 将 {@code javaType} 保存到字段 {@code javaType}。返回当前对象以便连续配置。
             */
            public Builder javaType(String javaType) {
                this.javaType = javaType;
                return this;
            }

            /**
             * 设置枚举多个值。返回当前对象以便连续配置。
             *
             * @param enumValues 枚举多个值
             */
            public Builder enumValues(List<String> enumValues) {
                this.enumValues = enumValues;
                return this;
            }

            /**
             * 将 {@code items} 保存到字段 {@code items}。返回当前对象以便连续配置。
             */
            public Builder items(TypeSchemaInfo items) {
                this.items = items;
                return this;
            }

            /**
             * 将 {@code additionalProperties} 保存到字段 {@code additionalProperties}。
             * 返回当前对象以便连续配置。
             */
            public Builder additionalProperties(TypeSchemaInfo additionalProperties) {
                this.additionalProperties = additionalProperties;
                return this;
            }

            /**
             * 新建并返回 {@code TypeSchemaInfo}。
             */
            public TypeSchemaInfo build() {
                return new TypeSchemaInfo(this);
            }
        }
    }
}
