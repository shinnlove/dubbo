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

import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * REST 接口的 OpenAPI 描述中的 {@code Parameter}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Parameter extends Node<Parameter> {

    /**
     * REST 接口的 OpenAPI 描述使用的枚举。
     * 可选值包括 {@code PATH}、{@code QUERY}、{@code HEADER}、{@code COOKIE}。
     */
    public enum In {
        PATH("path"),
        QUERY("query"),
        HEADER("header"),
        COOKIE("cookie");

        /** 值。保存 {@link #toString} 返回的值。 */
        private final String value;

        /**
         * 构造时保存值。
         *
         * @param value 值
         */
        In(String value) {
            this.value = value;
        }

        /**
         * 读取值。
         */
        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * REST 接口的 OpenAPI 描述使用的枚举。
     * 可选值包括 {@code MATRIX}、{@code LABEL}、{@code FORM}、{@code SIMPLE}。
     */
    public enum Style {
        MATRIX("matrix"),
        LABEL("label"),
        FORM("form"),
        SIMPLE("simple"),
        SPACE_DELIMITED("spaceDelimited"),
        PIPE_DELIMITED("pipeDelimited"),
        DEEP_OBJECT("deepObject");

        /** 值。保存 {@link #toString} 返回的值。 */
        private final String value;

        /**
         * 构造时保存值。
         *
         * @param value 值
         */
        Style(String value) {
            this.value = value;
        }

        /**
         * 读取值。
         */
        @Override
        public String toString() {
            return value;
        }
    }

    /** 名称。保存 {@link #getName} 返回的值。 */
    private final String name;

    /** 保存 {@link #getIn} 返回的值。 */
    private final In in;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** 必填标志。由 {@link #setRequired} 更新，{@link #getRequired} 读取。 */
    private Boolean required;

    /** 由 {@link #setDeprecated} 更新，{@link #getDeprecated} 读取。 */
    private Boolean deprecated;

    /** 由 {@link #setAllowEmptyValue} 更新，{@link #getAllowEmptyValue} 读取。 */
    private Boolean allowEmptyValue;

    /** 由 {@link #setStyle} 更新，{@link #getStyle} 读取。 */
    private Style style;

    /** 由 {@link #setExplode} 更新，{@link #getExplode} 读取。 */
    private Boolean explode;

    /** 由 {@link #setAllowReserved} 更新，{@link #getAllowReserved} 读取。 */
    private Boolean allowReserved;

    /** 模式定义。由 {@link #setSchema} 更新，{@link #getSchema} 读取。 */
    private Schema schema;

    /** 由 {@link #setExample} 更新，{@link #getExample} 读取。 */
    private Object example;

    /** {@code examples}的索引，映射类型为 {@code Map<String, Example>}。 */
    private Map<String, Example> examples;

    /** {@code contents}的索引，映射类型为 {@code Map<String, MediaType>}。 */
    private Map<String, MediaType> contents;

    /** 由 {@link #setMeta} 更新，{@link #getMeta} 读取。 */
    private transient ParameterMeta meta;

    /**
     * 使用名称、{@code in} 创建 {@code Parameter}。
     *
     * @param name 名称
     */
    public Parameter(String name, In in) {
        this.name = Objects.requireNonNull(name);
        this.in = Objects.requireNonNull(in);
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
     * 返回字段 {@code in}。
     */
    public In getIn() {
        return in;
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
    public Parameter setDescription(String description) {
        this.description = description;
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
    public Parameter setRequired(Boolean required) {
        this.required = required;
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
    public Parameter setDeprecated(Boolean deprecated) {
        this.deprecated = deprecated;
        return this;
    }

    /**
     * 返回字段 {@code allowEmptyValue}。
     *
     * @return 布尔结果
     */
    public Boolean getAllowEmptyValue() {
        return allowEmptyValue;
    }

    /**
     * 将 {@code allowEmptyValue} 保存到字段 {@code allowEmptyValue}。返回当前对象以便连续配置。
     */
    public Parameter setAllowEmptyValue(Boolean allowEmptyValue) {
        this.allowEmptyValue = allowEmptyValue;
        return this;
    }

    /**
     * 返回字段 {@code style}。
     */
    public Style getStyle() {
        return style;
    }

    /**
     * 将 {@code style} 保存到字段 {@code style}。返回当前对象以便连续配置。
     */
    public Parameter setStyle(Style style) {
        this.style = style;
        return this;
    }

    /**
     * 返回字段 {@code explode}。
     *
     * @return 布尔结果
     */
    public Boolean getExplode() {
        return explode;
    }

    /**
     * 将 {@code explode} 保存到字段 {@code explode}。返回当前对象以便连续配置。
     */
    public Parameter setExplode(Boolean explode) {
        this.explode = explode;
        return this;
    }

    /**
     * 返回字段 {@code allowReserved}。
     *
     * @return 布尔结果
     */
    public Boolean getAllowReserved() {
        return allowReserved;
    }

    /**
     * 将 {@code allowReserved} 保存到字段 {@code allowReserved}。返回当前对象以便连续配置。
     */
    public Parameter setAllowReserved(Boolean allowReserved) {
        this.allowReserved = allowReserved;
        return this;
    }

    /**
     * 读取模式定义。
     *
     * @return 模式定义
     */
    public Schema getSchema() {
        return schema;
    }

    /**
     * 设置模式定义。返回当前对象以便连续配置。
     *
     * @param schema 模式定义
     */
    public Parameter setSchema(Schema schema) {
        this.schema = schema;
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
    public Parameter setExample(Object example) {
        this.example = example;
        return this;
    }

    /**
     * 返回字段 {@code examples}。
     */
    public Map<String, Example> getExamples() {
        return examples;
    }

    /**
     * 将 {@code examples} 保存到字段 {@code examples}。返回当前对象以便连续配置。
     */
    public Parameter setExamples(Map<String, Example> examples) {
        this.examples = examples;
        return this;
    }

    /**
     * 通过 {@code examples} 记录键值映射。
     *
     * @param name 名称
     */
    public Parameter addExample(String name, Example example) {
        if (examples == null) {
            examples = new LinkedHashMap<>();
        }
        examples.put(name, example);
        return this;
    }

    /**
     * 通过 {@code examples} 移除相应条目。
     *
     * @param name 名称
     */
    public Parameter removeExample(String name) {
        if (examples != null) {
            examples.remove(name);
        }
        return this;
    }

    /**
     * 返回字段 {@code contents}。
     */
    public Map<String, MediaType> getContents() {
        return contents;
    }

    /**
     * 将 {@code contents} 保存到字段 {@code contents}。返回当前对象以便连续配置。
     */
    public Parameter setContents(Map<String, MediaType> contents) {
        this.contents = contents;
        return this;
    }

    /**
     * 添加内容。通过 {@code contents} 记录键值映射。
     *
     * @param name 名称
     * @param content 内容
     */
    public Parameter addContent(String name, MediaType content) {
        if (contents == null) {
            contents = new LinkedHashMap<>();
        }
        contents.put(name, content);
        return this;
    }

    /**
     * 移除内容。通过 {@code contents} 移除相应条目。
     *
     * @param name 名称
     */
    public Parameter removeContent(String name) {
        if (contents != null) {
            contents.remove(name);
        }
        return this;
    }

    /**
     * 返回字段 {@code meta}。
     */
    public ParameterMeta getMeta() {
        return meta;
    }

    /**
     * 将 {@code meta} 保存到字段 {@code meta}。返回当前对象以便连续配置。
     */
    public Parameter setMeta(ParameterMeta meta) {
        this.meta = meta;
        return this;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || obj.getClass() != Parameter.class) {
            return false;
        }
        Parameter other = (Parameter) obj;
        return name.equals(other.name) && in == other.in;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        return 31 * name.hashCode() + in.hashCode();
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public Parameter clone() {
        Parameter clone = super.clone();
        clone.schema = clone(schema);
        clone.examples = clone(examples);
        clone.contents = clone(contents);
        return clone;
    }

    /**
     * 返回路径中使用 {@code node} 作为结果。
     *
     * @param node 节点
     * @param context 上下文
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#writeTo
     */
    @Override
    public Map<String, Object> writeTo(Map<String, Object> node, Context context) {
        write(node, "name", name);
        write(node, "in", in.toString());
        write(node, "description", description);
        write(node, "required", required);
        write(node, "deprecated", deprecated);
        write(node, "allowEmptyValue", allowEmptyValue);
        write(node, "style", style);
        write(node, "explode", explode);
        write(node, "allowReserved", allowReserved);
        write(node, "schema", schema, context);
        write(node, "example", example);
        write(node, "examples", examples, context);
        write(node, "content", contents, context);
        writeExtensions(node);
        return node;
    }
}
