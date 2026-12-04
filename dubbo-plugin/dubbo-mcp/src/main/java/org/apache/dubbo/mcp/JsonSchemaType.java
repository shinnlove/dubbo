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
package org.apache.dubbo.mcp;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

/**
 * MCP 服务适配使用的枚举。
 * 可选值包括 {@code BOOLEAN}、{@code BOOLEAN_OBJ}、{@code BYTE}、{@code BYTE_OBJ}。
 */
public enum JsonSchemaType {
    BOOLEAN(boolean.class, "boolean", null),
    BOOLEAN_OBJ(Boolean.class, "boolean", null),

    BYTE(byte.class, "integer", null),
    BYTE_OBJ(Byte.class, "integer", null),
    SHORT(short.class, "integer", null),
    SHORT_OBJ(Short.class, "integer", null),
    INT(int.class, "integer", null),
    INTEGER_OBJ(Integer.class, "integer", null),
    LONG(long.class, "integer", "int64"),
    LONG_OBJ(Long.class, "integer", "int64"),
    BIG_INTEGER(BigInteger.class, "integer", "int64"),

    FLOAT(float.class, "number", "float"),
    FLOAT_OBJ(Float.class, "number", "float"),
    DOUBLE(double.class, "number", "double"),
    DOUBLE_OBJ(Double.class, "number", "double"),
    BIG_DECIMAL(BigDecimal.class, "number", null), // BigDecimal often without specific format

    CHAR(char.class, "string", null),
    CHARACTER_OBJ(Character.class, "string", null),
    STRING(String.class, "string", null),
    CHAR_SEQUENCE(CharSequence.class, "string", null),
    STRING_BUFFER(StringBuffer.class, "string", null),
    STRING_BUILDER(StringBuilder.class, "string", null),
    BYTE_ARRAY(byte[].class, "string", "byte"),

    // Generic JSON Schema Types
    OBJECT_SCHEMA(null, "object", null),
    ARRAY_SCHEMA(null, "array", null),
    STRING_SCHEMA(null, "string", null),
    NUMBER_SCHEMA(null, "number", null),
    INTEGER_SCHEMA(null, "integer", null),
    BOOLEAN_SCHEMA(null, "boolean", null),

    // Date/Time Formats
    DATE_FORMAT(null, null, "date"),
    TIME_FORMAT(null, null, "time"),
    DATE_TIME_FORMAT(null, null, "date-time");

    /** 保存 {@link #getJavaType} 返回的值。 */
    private final Class<?> javaType;

    /** JSON模式定义类型。保存 {@link #getJsonSchemaType} 返回的值。 */
    private final String jsonSchemaType;

    /** 保存 {@link #getJsonSchemaFormat} 返回的值。 */
    private final String jsonSchemaFormat;

    /** {@code javaTypeLookup}的索引，映射类型为 {@code Map<Class<?>, JsonSchemaType>}。 */
    private static final Map<Class<?>, JsonSchemaType> javaTypeLookup = new HashMap<>();

    static {
        for (JsonSchemaType mapping : values()) {
            javaTypeLookup.put(mapping.javaType, mapping);
        }
    }

    /**
     * 构造时保存{@code javaType}、JSON模式定义类型、{@code jsonSchemaFormat}。
     *
     * @param jsonSchemaType JSON模式定义类型
     */
    JsonSchemaType(Class<?> javaType, String jsonSchemaType, String jsonSchemaFormat) {
        this.javaType = javaType;
        this.jsonSchemaType = jsonSchemaType;
        this.jsonSchemaFormat = jsonSchemaFormat;
    }

    /**
     * 返回字段 {@code javaType}。
     *
     * @return 对应的 Java 类型
     */
    public Class<?> getJavaType() {
        return javaType;
    }

    /**
     * 读取JSON模式定义类型。
     *
     * @return JSON模式定义类型
     */
    public String getJsonSchemaType() {
        return jsonSchemaType;
    }

    /**
     * 返回字段 {@code jsonSchemaFormat}。
     */
    public String getJsonSchemaFormat() {
        return jsonSchemaFormat;
    }

    /**
     * 结果取自 {@code javaTypeLookup.get(type)}。
     *
     * @param type 类型
     */
    public static JsonSchemaType fromJavaType(Class<?> type) {
        return javaTypeLookup.get(type);
    }
}
