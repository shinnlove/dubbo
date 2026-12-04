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
package org.apache.dubbo.rpc.protocol.tri.rest.openapi.model;

import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Constants;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * REST 接口的 OpenAPI 描述中的 {@code Schema}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Schema extends Node<Schema> {

    /**
     * REST 接口的 OpenAPI 描述使用的枚举。
     * 可选值包括 {@code STRING}、{@code INTEGER}、{@code NUMBER}、{@code BOOLEAN}。
     */
    public enum Type {
        STRING("string"),
        INTEGER("integer"),
        NUMBER("number"),
        BOOLEAN("boolean"),
        OBJECT("object"),
        ARRAY("array");

        /** 值。保存 {@link #toString} 返回的值。 */
        private final String value;

        /**
         * 构造时保存值。
         *
         * @param value 值
         */
        Type(String value) {
            this.value = value;
        }

        /**
         * 读取值。
         */
        @Override
        public String toString() {
            return value;
        }

        public Type of(String value) {
            for (Type type : values()) {
                if (type.value.equals(value)) {
                    return type;
                }
            }
            return STRING;
        }
    }

    /** 业务实现的引用。由 {@link #setRef} 更新，{@link #getRef} 读取。 */
    private String ref;

    /** 由 {@link #setFormat} 更新，{@link #getFormat} 读取。 */
    private String format;

    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 由 {@link #setTitle} 更新，{@link #getTitle} 读取。 */
    private String title;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** 缺省值。由 {@link #setDefaultValue} 更新，{@link #getDefaultValue} 读取。 */
    private Object defaultValue;

    /** 由 {@link #setMultipleOf} 更新，{@link #getMultipleOf} 读取。 */
    private BigDecimal multipleOf;

    /** 由 {@link #setMaximum} 更新，{@link #getMaximum} 读取。 */
    private BigDecimal maximum;

    /** 由 {@link #setExclusiveMaximum} 更新，{@link #getExclusiveMaximum} 读取。 */
    private Boolean exclusiveMaximum;

    /** 由 {@link #setMinimum} 更新，{@link #getMinimum} 读取。 */
    private BigDecimal minimum;

    /** 由 {@link #setExclusiveMinimum} 更新，{@link #getExclusiveMinimum} 读取。 */
    private Boolean exclusiveMinimum;

    /** 最大值长度。由 {@link #setMaxLength} 更新，{@link #getMaxLength} 读取。 */
    private Integer maxLength;

    /** 最小值长度。由 {@link #setMinLength} 更新，{@link #getMinLength} 读取。 */
    private Integer minLength;

    /** 模式。由 {@link #setPattern} 更新，{@link #getPattern} 读取。 */
    private String pattern;

    /** 由 {@link #setMaxItems} 更新，{@link #getMaxItems} 读取。 */
    private Integer maxItems;

    /** 由 {@link #setMinItems} 更新，{@link #getMinItems} 读取。 */
    private Integer minItems;

    /** 由 {@link #setUniqueItems} 更新，{@link #getUniqueItems} 读取。 */
    private Boolean uniqueItems;

    /** 最大值属性集合。由 {@link #setMaxProperties} 更新，{@link #getMaxProperties} 读取。 */
    private Integer maxProperties;

    /** 最小值属性集合。由 {@link #setMinProperties} 更新，{@link #getMinProperties} 读取。 */
    private Integer minProperties;

    /** 必填标志。由 {@link #setRequired} 更新，{@link #getRequired} 读取。 */
    private Boolean required;

    /** 由 {@link #setEnumeration} 更新，{@link #getEnumeration} 读取。 */
    private List<Object> enumeration;

    /** 类型。由 {@link #setType} 更新，{@link #getType} 读取。 */
    private Type type;

    /** 由 {@link #setItems} 更新，{@link #getItems} 读取。 */
    private Schema items;

    /** 属性集合的索引，映射类型为 {@code Map<String, Schema>}。 */
    private Map<String, Schema> properties;

    /** 由 {@link #setAdditionalPropertiesSchema} 更新，{@link #getAdditionalPropertiesSchema} 读取。 */
    private Schema additionalPropertiesSchema;

    /** 由 {@link #setAdditionalPropertiesBoolean} 更新，{@link #getAdditionalPropertiesBoolean} 读取。 */
    private Boolean additionalPropertiesBoolean;

    /** 由 {@link #setReadOnly} 更新，{@link #getReadOnly} 读取。 */
    private Boolean readOnly;

    /** 由 {@link #setXml} 更新，{@link #getXml} 读取。 */
    private XML xml;

    /** 由 {@link #setExternalDocs} 更新，{@link #getExternalDocs} 读取。 */
    private ExternalDocs externalDocs;

    /** 由 {@link #setExample} 更新，{@link #getExample} 读取。 */
    private Object example;

    /** 由 {@link #setAllOf} 更新，{@link #getAllOf} 读取。 */
    private List<Schema> allOf;

    /** 由 {@link #setOneOf} 更新，{@link #getOneOf} 读取。 */
    private List<Schema> oneOf;

    /** 由 {@link #setAnyOf} 更新，{@link #getAnyOf} 读取。 */
    private List<Schema> anyOf;

    /** 由 {@link #setNot} 更新，{@link #getNot} 读取。 */
    private Schema not;

    /** 由 {@link #setDiscriminator} 更新，{@link #getDiscriminator} 读取。 */
    private Discriminator discriminator;

    /** 由 {@link #setNullable} 更新，{@link #getNullable} 读取。 */
    private Boolean nullable;

    /** 由 {@link #setWriteOnly} 更新，{@link #getWriteOnly} 读取。 */
    private Boolean writeOnly;

    /** 由 {@link #setDeprecated} 更新，{@link #getDeprecated} 读取。 */
    private Boolean deprecated;

    /** 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。 */
    private String group;

    /** 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。 */
    private String version;

    /** 由 {@link #setJavaType} 更新，{@link #getJavaType} 读取。 */
    private Class<?> javaType;

    /** 目标模式定义。由 {@link #setTargetSchema} 更新，{@link #getTargetSchema} 读取。 */
    private transient Schema targetSchema;

    /** 由 {@link #setSourceSchemas} 更新，{@link #getSourceSchemas} 读取。 */
    private transient List<Schema> sourceSchemas;

    /**
     * 读取业务实现的引用。
     *
     * @return 业务实现的引用
     */
    public String getRef() {
        return ref;
    }

    /**
     * 设置业务实现的引用。返回当前对象以便连续配置。
     *
     * @param ref 业务实现的引用
     */
    public Schema setRef(String ref) {
        this.ref = ref;
        return this;
    }

    /**
     * 返回字段 {@code format}。
     */
    public String getFormat() {
        return format;
    }

    /**
     * 将 {@code format} 保存到字段 {@code format}。返回当前对象以便连续配置。
     */
    public Schema setFormat(String format) {
        this.format = format;
        return this;
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置名称。返回当前对象以便连续配置。
     *
     * @param name 名称
     */
    public Schema setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * 返回字段 {@code title}。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 将 {@code title} 保存到字段 {@code title}。返回当前对象以便连续配置。
     */
    public Schema setTitle(String title) {
        this.title = title;
        return this;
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
     * 设置描述。返回当前对象以便连续配置。
     *
     * @param description 描述
     */
    public Schema setDescription(String description) {
        this.description = description;
        return this;
    }

    /**
     * 读取缺省值。
     *
     * @return 缺省值
     */
    public Object getDefaultValue() {
        return defaultValue;
    }

    /**
     * 设置缺省值。返回当前对象以便连续配置。
     *
     * @param defaultValue 缺省值
     */
    public Schema setDefaultValue(Object defaultValue) {
        this.defaultValue = defaultValue;
        return this;
    }

    /**
     * 返回字段 {@code multipleOf}。
     */
    public BigDecimal getMultipleOf() {
        return multipleOf;
    }

    /**
     * 将 {@code multipleOf} 保存到字段 {@code multipleOf}。返回当前对象以便连续配置。
     */
    public Schema setMultipleOf(BigDecimal multipleOf) {
        this.multipleOf = multipleOf;
        return this;
    }

    /**
     * 返回字段 {@code maximum}。
     */
    public BigDecimal getMaximum() {
        return maximum;
    }

    /**
     * 将 {@code maximum} 保存到字段 {@code maximum}。返回当前对象以便连续配置。
     */
    public Schema setMaximum(BigDecimal maximum) {
        this.maximum = maximum;
        return this;
    }

    /**
     * 返回字段 {@code exclusiveMaximum}。
     *
     * @return 布尔结果
     */
    public Boolean getExclusiveMaximum() {
        return exclusiveMaximum;
    }

    /**
     * 将 {@code exclusiveMaximum} 保存到字段 {@code exclusiveMaximum}。返回当前对象以便连续配置。
     */
    public Schema setExclusiveMaximum(Boolean exclusiveMaximum) {
        this.exclusiveMaximum = exclusiveMaximum;
        return this;
    }

    /**
     * 返回字段 {@code minimum}。
     */
    public BigDecimal getMinimum() {
        return minimum;
    }

    /**
     * 将 {@code minimum} 保存到字段 {@code minimum}。返回当前对象以便连续配置。
     */
    public Schema setMinimum(BigDecimal minimum) {
        this.minimum = minimum;
        return this;
    }

    /**
     * 返回字段 {@code exclusiveMinimum}。
     *
     * @return 布尔结果
     */
    public Boolean getExclusiveMinimum() {
        return exclusiveMinimum;
    }

    /**
     * 将 {@code exclusiveMinimum} 保存到字段 {@code exclusiveMinimum}。返回当前对象以便连续配置。
     */
    public Schema setExclusiveMinimum(Boolean exclusiveMinimum) {
        this.exclusiveMinimum = exclusiveMinimum;
        return this;
    }

    /**
     * 读取最大值长度。
     *
     * @return 最大值长度
     */
    public Integer getMaxLength() {
        return maxLength;
    }

    /**
     * 设置最大值长度。返回当前对象以便连续配置。
     *
     * @param maxLength 最大值长度
     */
    public Schema setMaxLength(Integer maxLength) {
        this.maxLength = maxLength;
        return this;
    }

    /**
     * 读取最小值长度。
     *
     * @return 最小值长度
     */
    public Integer getMinLength() {
        return minLength;
    }

    /**
     * 设置最小值长度。返回当前对象以便连续配置。
     *
     * @param minLength 最小值长度
     */
    public Schema setMinLength(Integer minLength) {
        this.minLength = minLength;
        return this;
    }

    /**
     * 读取模式。
     *
     * @return 模式
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * 设置模式。返回当前对象以便连续配置。
     *
     * @param pattern 模式
     */
    public Schema setPattern(String pattern) {
        this.pattern = pattern;
        return this;
    }

    /**
     * 返回字段 {@code maxItems}。
     */
    public Integer getMaxItems() {
        return maxItems;
    }

    /**
     * 将 {@code maxItems} 保存到字段 {@code maxItems}。返回当前对象以便连续配置。
     */
    public Schema setMaxItems(Integer maxItems) {
        this.maxItems = maxItems;
        return this;
    }

    /**
     * 返回字段 {@code minItems}。
     */
    public Integer getMinItems() {
        return minItems;
    }

    /**
     * 将 {@code minItems} 保存到字段 {@code minItems}。返回当前对象以便连续配置。
     */
    public Schema setMinItems(Integer minItems) {
        this.minItems = minItems;
        return this;
    }

    /**
     * 返回字段 {@code uniqueItems}。
     *
     * @return 布尔结果
     */
    public Boolean getUniqueItems() {
        return uniqueItems;
    }

    /**
     * 将 {@code uniqueItems} 保存到字段 {@code uniqueItems}。返回当前对象以便连续配置。
     */
    public Schema setUniqueItems(Boolean uniqueItems) {
        this.uniqueItems = uniqueItems;
        return this;
    }

    /**
     * 读取最大值属性集合。
     *
     * @return 最大值属性集合
     */
    public Integer getMaxProperties() {
        return maxProperties;
    }

    /**
     * 设置最大值属性集合。返回当前对象以便连续配置。
     *
     * @param maxProperties 最大值属性集合
     */
    public Schema setMaxProperties(Integer maxProperties) {
        this.maxProperties = maxProperties;
        return this;
    }

    /**
     * 读取最小值属性集合。
     *
     * @return 最小值属性集合
     */
    public Integer getMinProperties() {
        return minProperties;
    }

    /**
     * 设置最小值属性集合。返回当前对象以便连续配置。
     *
     * @param minProperties 最小值属性集合
     */
    public Schema setMinProperties(Integer minProperties) {
        this.minProperties = minProperties;
        return this;
    }

    /**
     * 读取必填标志。
     *
     * @return 必填标志
     */
    public Boolean getRequired() {
        return required;
    }

    /**
     * 设置必填标志。返回当前对象以便连续配置。
     *
     * @param required 必填标志
     */
    public Schema setRequired(Boolean required) {
        this.required = required;
        return this;
    }

    /**
     * 返回字段 {@code enumeration}。
     */
    public List<Object> getEnumeration() {
        return enumeration;
    }

    /**
     * 将 {@code enumeration} 保存到字段 {@code enumeration}。返回当前对象以便连续配置。
     */
    public Schema setEnumeration(List<Object> enumeration) {
        this.enumeration = enumeration;
        return this;
    }

    /**
     * 通过 {@code this.enumeration} 追加条目。
     */
    public Schema addEnumeration(Object enumeration) {
        if (this.enumeration == null) {
            this.enumeration = new ArrayList<>();
        }
        this.enumeration.add(enumeration);
        return this;
    }

    /**
     * 通过 {@code this.enumeration} 移除相应条目。
     */
    public Schema removeEnumeration(Object enumeration) {
        if (this.enumeration != null) {
            this.enumeration.remove(enumeration);
        }
        return this;
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public Type getType() {
        return type;
    }

    /**
     * 设置类型。返回当前对象以便连续配置。
     *
     * @param type 类型
     */
    public Schema setType(Type type) {
        this.type = type;
        return this;
    }

    /**
     * 返回字段 {@code items}。
     */
    public Schema getItems() {
        return items;
    }

    /**
     * 将 {@code items} 保存到字段 {@code items}。返回当前对象以便连续配置。
     */
    public Schema setItems(Schema items) {
        this.items = items;
        return this;
    }

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    public Map<String, Schema> getProperties() {
        return properties;
    }

    /**
     * 读取属性。
     *
     * @param name 名称
     * @return 属性
     */
    public Schema getProperty(String name) {
        return properties == null ? null : properties.get(name);
    }

    /**
     * 设置属性集合。返回当前对象以便连续配置。
     *
     * @param properties 属性集合
     */
    public Schema setProperties(Map<String, Schema> properties) {
        this.properties = properties;
        return this;
    }

    /**
     * 添加属性。模式定义为空时返回 {@code this}。
     *
     * @param name 名称
     * @param schema 模式定义
     */
    public Schema addProperty(String name, Schema schema) {
        if (schema == null) {
            return this;
        }
        if (properties == null) {
            properties = new LinkedHashMap<>();
        }
        properties.put(name, schema);
        return this;
    }

    /**
     * 移除属性。通过 {@code properties} 移除相应条目。
     *
     * @param name 名称
     */
    public Schema removeProperty(String name) {
        if (properties != null) {
            properties.remove(name);
        }
        return this;
    }

    /**
     * 返回字段 {@code additionalPropertiesSchema}。
     */
    public Schema getAdditionalPropertiesSchema() {
        return additionalPropertiesSchema;
    }

    /**
     * 将 {@code additionalPropertiesSchema} 保存到字段 {@code additionalPropertiesSchema}。
     * 返回当前对象以便连续配置。
     */
    public Schema setAdditionalPropertiesSchema(Schema additionalPropertiesSchema) {
        this.additionalPropertiesSchema = additionalPropertiesSchema;
        return this;
    }

    /**
     * 返回字段 {@code additionalPropertiesBoolean}。
     *
     * @return 布尔结果
     */
    public Boolean getAdditionalPropertiesBoolean() {
        return additionalPropertiesBoolean;
    }

    /**
     * 将 {@code additionalPropertiesBoolean} 保存到字段 {@code additionalPropertiesBoolean}。
     * 返回当前对象以便连续配置。
     */
    public Schema setAdditionalPropertiesBoolean(Boolean additionalPropertiesBoolean) {
        this.additionalPropertiesBoolean = additionalPropertiesBoolean;
        return this;
    }

    /**
     * 返回字段 {@code readOnly}。
     *
     * @return 布尔结果
     */
    public Boolean getReadOnly() {
        return readOnly;
    }

    /**
     * 将 {@code readOnly} 保存到字段 {@code readOnly}。返回当前对象以便连续配置。
     */
    public Schema setReadOnly(Boolean readOnly) {
        this.readOnly = readOnly;
        return this;
    }

    /**
     * 返回字段 {@code xml}。
     */
    public XML getXml() {
        return xml;
    }

    /**
     * 将 {@code xml} 保存到字段 {@code xml}。返回当前对象以便连续配置。
     */
    public Schema setXml(XML xml) {
        this.xml = xml;
        return this;
    }

    /**
     * 返回字段 {@code externalDocs}。
     */
    public ExternalDocs getExternalDocs() {
        return externalDocs;
    }

    /**
     * 将 {@code externalDocs} 保存到字段 {@code externalDocs}。返回当前对象以便连续配置。
     */
    public Schema setExternalDocs(ExternalDocs externalDocs) {
        this.externalDocs = externalDocs;
        return this;
    }

    /**
     * 返回字段 {@code example}。
     */
    public Object getExample() {
        return example;
    }

    /**
     * 将 {@code example} 保存到字段 {@code example}。返回当前对象以便连续配置。
     */
    public Schema setExample(Object example) {
        this.example = example;
        return this;
    }

    /**
     * 返回字段 {@code allOf}。
     */
    public List<Schema> getAllOf() {
        return allOf;
    }

    /**
     * 将 {@code allOf} 保存到字段 {@code allOf}。返回当前对象以便连续配置。
     */
    public Schema setAllOf(List<Schema> allOf) {
        this.allOf = allOf;
        return this;
    }

    /**
     * 通过 {@code allOf} 追加条目。
     *
     * @param schema 模式定义
     */
    public Schema addAllOf(Schema schema) {
        if (allOf == null) {
            allOf = new ArrayList<>();
        }
        allOf.add(schema);
        return this;
    }

    /**
     * 返回字段 {@code oneOf}。
     */
    public List<Schema> getOneOf() {
        return oneOf;
    }

    /**
     * 将 {@code oneOf} 保存到字段 {@code oneOf}。返回当前对象以便连续配置。
     */
    public Schema setOneOf(List<Schema> oneOf) {
        this.oneOf = oneOf;
        return this;
    }

    /**
     * 通过 {@code oneOf} 追加条目。
     *
     * @param schema 模式定义
     */
    public Schema addOneOf(Schema schema) {
        if (oneOf == null) {
            oneOf = new ArrayList<>();
        }
        oneOf.add(schema);
        return this;
    }

    /**
     * 返回字段 {@code anyOf}。
     */
    public List<Schema> getAnyOf() {
        return anyOf;
    }

    /**
     * 将 {@code anyOf} 保存到字段 {@code anyOf}。返回当前对象以便连续配置。
     */
    public Schema setAnyOf(List<Schema> anyOf) {
        this.anyOf = anyOf;
        return this;
    }

    /**
     * 通过 {@code anyOf} 追加条目。
     *
     * @param schema 模式定义
     */
    public Schema addAnyOf(Schema schema) {
        if (anyOf == null) {
            anyOf = new ArrayList<>();
        }
        anyOf.add(schema);
        return this;
    }

    /**
     * 返回字段 {@code not}。
     */
    public Schema getNot() {
        return not;
    }

    /**
     * 将 {@code not} 保存到字段 {@code not}。返回当前对象以便连续配置。
     */
    public Schema setNot(Schema not) {
        this.not = not;
        return this;
    }

    /**
     * 返回字段 {@code discriminator}。
     */
    public Discriminator getDiscriminator() {
        return discriminator;
    }

    /**
     * 将 {@code discriminator} 保存到字段 {@code discriminator}。返回当前对象以便连续配置。
     */
    public Schema setDiscriminator(Discriminator discriminator) {
        this.discriminator = discriminator;
        return this;
    }

    /**
     * 返回字段 {@code nullable}。
     *
     * @return 布尔结果
     */
    public Boolean getNullable() {
        return nullable;
    }

    /**
     * 将 {@code nullable} 保存到字段 {@code nullable}。返回当前对象以便连续配置。
     */
    public Schema setNullable(Boolean nullable) {
        this.nullable = nullable;
        return this;
    }

    /**
     * 返回字段 {@code writeOnly}。
     *
     * @return 布尔结果
     */
    public Boolean getWriteOnly() {
        return writeOnly;
    }

    /**
     * 将 {@code writeOnly} 保存到字段 {@code writeOnly}。返回当前对象以便连续配置。
     */
    public Schema setWriteOnly(Boolean writeOnly) {
        this.writeOnly = writeOnly;
        return this;
    }

    /**
     * 返回字段 {@code deprecated}。
     *
     * @return 布尔结果
     */
    public Boolean getDeprecated() {
        return deprecated;
    }

    /**
     * 将 {@code deprecated} 保存到字段 {@code deprecated}。返回当前对象以便连续配置。
     */
    public Schema setDeprecated(Boolean deprecated) {
        this.deprecated = deprecated;
        return this;
    }

    /**
     * 读取分组。
     *
     * @return 分组
     */
    public String getGroup() {
        return group;
    }

    /**
     * 设置分组。返回当前对象以便连续配置。
     *
     * @param group 分组
     */
    public Schema setGroup(String group) {
        this.group = group;
        return this;
    }

    /**
     * 读取版本。
     *
     * @return 版本
     */
    public String getVersion() {
        return version;
    }

    /**
     * 设置版本。返回当前对象以便连续配置。
     *
     * @param version 版本
     */
    public Schema setVersion(String version) {
        this.version = version;
        return this;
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
     * 将 {@code javaType} 保存到字段 {@code javaType}。返回当前对象以便连续配置。
     */
    public Schema setJavaType(Class<?> javaType) {
        this.javaType = javaType;
        return this;
    }

    /**
     * 读取目标模式定义。
     *
     * @return 目标模式定义
     */
    public Schema getTargetSchema() {
        return targetSchema;
    }

    /**
     * 设置目标模式定义。返回当前对象以便连续配置。
     *
     * @param targetSchema 目标模式定义
     */
    public Schema setTargetSchema(Schema targetSchema) {
        this.targetSchema = targetSchema;
        return this;
    }

    /**
     * 返回字段 {@code sourceSchemas}。
     */
    public List<Schema> getSourceSchemas() {
        return sourceSchemas;
    }

    /**
     * 将 {@code sourceSchemas} 保存到字段 {@code sourceSchemas}。返回当前对象以便连续配置。
     */
    public Schema setSourceSchemas(List<Schema> sourceSchemas) {
        this.sourceSchemas = sourceSchemas;
        return this;
    }

    /**
     * 添加来源模式定义。通过 {@code sourceSchemas} 追加条目。
     *
     * @param sourceSchema 来源模式定义
     */
    public void addSourceSchema(Schema sourceSchema) {
        if (sourceSchemas == null) {
            sourceSchemas = new LinkedList<>();
        }
        sourceSchemas.add(sourceSchema);
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public Schema clone() {
        Schema clone = super.clone();
        if (enumeration != null) {
            clone.enumeration = new ArrayList<>(enumeration);
        }
        clone.items = clone(items);
        clone.properties = clone(properties);
        clone.additionalPropertiesSchema = clone(additionalPropertiesSchema);
        clone.xml = clone(xml);
        clone.externalDocs = clone(externalDocs);
        clone.allOf = clone(allOf);
        clone.oneOf = clone(oneOf);
        clone.anyOf = clone(anyOf);
        clone.not = clone(not);
        clone.discriminator = clone(discriminator);
        return clone;
    }

    /**
     * 通过 {@code schema} 记录键值映射。
     *
     * @param schema 模式定义
     * @param context 上下文
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#writeTo
     */
    @Override
    public Map<String, Object> writeTo(Map<String, Object> schema, Context context) {
        if (ref != null) {
            schema.put("$ref", ref);
        }
        write(schema, "format", format);
        write(schema, "title", title);
        write(schema, "description", description);
        write(schema, "default", defaultValue);
        write(schema, "multipleOf", multipleOf);
        write(schema, "maximum", maximum);
        write(schema, "exclusiveMaximum", exclusiveMaximum);
        write(schema, "minimum", minimum);
        write(schema, "exclusiveMinimum", exclusiveMinimum);
        write(schema, "maxLength", maxLength);
        write(schema, "minLength", minLength);
        write(schema, "pattern", pattern);
        write(schema, "maxItems", maxItems);
        write(schema, "minItems", minItems);
        write(schema, "uniqueItems", uniqueItems);
        write(schema, "maxProperties", maxProperties);
        write(schema, "minProperties", minProperties);
        write(schema, "required", required);
        write(schema, "enum", enumeration);
        if (type != null) {
            if (context.isOpenAPI31()) {
                if (nullable == null || !nullable) {
                    write(schema, "type", type.toString());
                } else {
                    write(schema, "type", new String[] {type.toString(), "null"});
                }
            } else {
                write(schema, "type", type.toString());
                write(schema, "nullable", nullable);
            }
        }
        write(schema, "items", items, context);
        write(schema, "properties", properties, context);
        if (additionalPropertiesBoolean == null) {
            write(schema, "additionalProperties", additionalPropertiesSchema, context);
        } else {
            schema.put("additionalProperties", additionalPropertiesBoolean);
        }
        write(schema, "readOnly", readOnly);
        write(schema, "xml", xml, context);
        write(schema, "externalDocs", externalDocs, context);
        write(schema, "example", example);
        write(schema, "allOf", allOf, context);
        write(schema, "oneOf", oneOf, context);
        write(schema, "anyOf", anyOf, context);
        write(schema, "not", not, context);
        write(schema, "discriminator", discriminator, context);
        write(schema, "writeOnly", writeOnly);
        write(schema, "deprecated", deprecated);
        writeExtensions(schema);
        if (javaType != null) {
            schema.put(Constants.X_JAVA_CLASS, javaType.getName());
        }
        return schema;
    }
}
