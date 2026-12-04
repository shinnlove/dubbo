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

import java.util.Map;

/**
 * REST 接口的 OpenAPI 描述中的 {@code Example}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Example extends Node<Example> {

    /** 由 {@link #setSummary} 更新，{@link #getSummary} 读取。 */
    private String summary;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** 值。由 {@link #setValue} 更新，{@link #getValue} 读取。 */
    private Object value;

    /** 外部值。由 {@link #setExternalValue} 更新，{@link #getExternalValue} 读取。 */
    private String externalValue;

    /**
     * 返回字段 {@code summary}。
     */
    public String getSummary() {
        return summary;
    }

    /**
     * 将 {@code summary} 保存到字段 {@code summary}。返回当前对象以便连续配置。
     */
    public Example setSummary(String summary) {
        this.summary = summary;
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
    public Example setDescription(String description) {
        this.description = description;
        return this;
    }

    /**
     * 读取值。
     *
     * @return 值
     */
    public Object getValue() {
        return value;
    }

    /**
     * 设置值。返回当前对象以便连续配置。
     *
     * @param value 值
     */
    public Example setValue(Object value) {
        this.value = value;
        return this;
    }

    /**
     * 读取外部值。
     *
     * @return 外部值
     */
    public String getExternalValue() {
        return externalValue;
    }

    /**
     * 设置外部值。返回当前对象以便连续配置。
     *
     * @param externalValue 外部值
     */
    public Example setExternalValue(String externalValue) {
        this.externalValue = externalValue;
        return this;
    }

    /**
     * 返回路径中使用 {@code exampleNode} 作为结果。
     *
     * @param context 上下文
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#writeTo
     */
    @Override
    public Map<String, Object> writeTo(Map<String, Object> exampleNode, Context context) {
        write(exampleNode, "summary", summary);
        write(exampleNode, "description", description);
        write(exampleNode, "value", value);
        write(exampleNode, "externalValue", externalValue);
        writeExtensions(exampleNode);
        return exampleNode;
    }
}
