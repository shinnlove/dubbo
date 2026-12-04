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

import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST 接口的 OpenAPI 描述中的 {@code MediaType}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class MediaType extends Node<MediaType> {

    /** 模式定义。由 {@link #setSchema} 更新，{@link #getSchema} 读取。 */
    private Schema schema;

    /** 由 {@link #setExample} 更新，{@link #getExample} 读取。 */
    private Object example;

    /** {@code examples}的索引，映射类型为 {@code Map<String, Example>}。 */
    private Map<String, Example> examples;

    /** 编码方式的索引，映射类型为 {@code Map<String, Encoding>}。 */
    private Map<String, Encoding> encoding;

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
    public MediaType setSchema(Schema schema) {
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
    public MediaType setExample(Object example) {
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
    public MediaType setExamples(Map<String, Example> examples) {
        this.examples = examples;
        return this;
    }

    /**
     * 通过 {@code examples} 记录键值映射。
     *
     * @param name 名称
     */
    public MediaType addExample(String name, Example example) {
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
    public MediaType removeExample(String name) {
        if (examples != null) {
            examples.remove(name);
        }
        return this;
    }

    /**
     * 读取编码方式。
     *
     * @return 编码方式
     */
    public Map<String, Encoding> getEncoding() {
        return encoding;
    }

    /**
     * 设置编码方式。返回当前对象以便连续配置。
     *
     * @param encoding 编码方式
     */
    public MediaType setEncoding(Map<String, Encoding> encoding) {
        this.encoding = encoding;
        return this;
    }

    /**
     * 添加编码方式。通过 {@code this.encoding} 记录键值映射。
     *
     * @param name 名称
     * @param encoding 编码方式
     */
    public MediaType addEncoding(String name, Encoding encoding) {
        if (this.encoding == null) {
            this.encoding = new LinkedHashMap<>();
        }
        this.encoding.put(name, encoding);
        return this;
    }

    /**
     * 移除编码方式。通过 {@code encoding} 移除相应条目。
     *
     * @param name 名称
     */
    public MediaType removeEncoding(String name) {
        if (encoding != null) {
            encoding.remove(name);
        }
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public MediaType clone() {
        MediaType clone = super.clone();
        clone.schema = clone(schema);
        clone.examples = clone(examples);
        clone.encoding = clone(encoding);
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
        write(node, "schema", schema, context);
        write(node, "example", example);
        write(node, "examples", examples, context);
        write(node, "encoding", encoding, context);
        writeExtensions(node);
        return node;
    }
}
