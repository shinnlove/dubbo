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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * REST 接口的 OpenAPI 描述中的 {@code ServerVariable}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class ServerVariable extends Node<ServerVariable> {

    /** 由 {@link #setEnumeration} 更新，{@link #getEnumeration} 读取。 */
    private List<String> enumeration;

    /** 缺省值。由 {@link #setDefaultValue} 更新，{@link #getDefaultValue} 读取。 */
    private String defaultValue;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /**
     * 返回字段 {@code enumeration}。
     */
    public List<String> getEnumeration() {
        return enumeration;
    }

    /**
     * 将 {@code enumeration} 保存到字段 {@code enumeration}。返回当前对象以便连续配置。
     */
    public ServerVariable setEnumeration(List<String> enumeration) {
        this.enumeration = enumeration;
        return this;
    }

    /**
     * 通过 {@code enumeration} 追加条目。
     *
     * @param value 值
     */
    public ServerVariable addEnumeration(String value) {
        if (enumeration == null) {
            enumeration = new ArrayList<>();
        }
        enumeration.add(value);
        return this;
    }

    /**
     * 通过 {@code enumeration} 移除相应条目。
     *
     * @param value 值
     */
    public ServerVariable removeEnumeration(String value) {
        if (enumeration != null) {
            enumeration.remove(value);
        }
        return this;
    }

    /**
     * 读取缺省值。
     *
     * @return 缺省值
     */
    public String getDefaultValue() {
        return defaultValue;
    }

    /**
     * 设置缺省值。返回当前对象以便连续配置。
     *
     * @param defaultValue 缺省值
     */
    public ServerVariable setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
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
    public ServerVariable setDescription(String description) {
        this.description = description;
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public ServerVariable clone() {
        ServerVariable clone = super.clone();
        if (enumeration != null) {
            clone.enumeration = new ArrayList<>(enumeration);
        }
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
        write(node, "enum", enumeration);
        write(node, "default", defaultValue);
        write(node, "description", description);
        writeExtensions(node);
        return node;
    }
}
