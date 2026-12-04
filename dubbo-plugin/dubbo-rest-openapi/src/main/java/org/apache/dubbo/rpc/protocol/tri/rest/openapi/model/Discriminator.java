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
 * REST 接口的 OpenAPI 描述中的 {@code Discriminator}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Discriminator extends Node<Discriminator> {

    /** 属性名称。由 {@link #setPropertyName} 更新，{@link #getPropertyName} 读取。 */
    private String propertyName;

    /** 映射的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> mapping;

    /**
     * 读取属性名称。
     *
     * @return 属性名称
     */
    public String getPropertyName() {
        return propertyName;
    }

    /**
     * 设置属性名称。返回当前对象以便连续配置。
     *
     * @param propertyName 属性名称
     */
    public Discriminator setPropertyName(String propertyName) {
        this.propertyName = propertyName;
        return this;
    }

    /**
     * 读取映射。
     *
     * @return 映射
     */
    public Map<String, String> getMapping() {
        return mapping;
    }

    /**
     * 设置映射。返回当前对象以便连续配置。
     *
     * @param mapping 映射
     */
    public Discriminator setMapping(Map<String, String> mapping) {
        this.mapping = mapping;
        return this;
    }

    /**
     * 添加映射。通过 {@code mapping} 记录键值映射。
     *
     * @param key 键
     * @param value 值
     */
    public Discriminator addMapping(String key, String value) {
        if (mapping == null) {
            mapping = new LinkedHashMap<>();
        }
        mapping.put(key, value);
        return this;
    }

    /**
     * 移除映射。通过 {@code mapping} 移除相应条目。
     *
     * @param key 键
     */
    public Discriminator removeMapping(String key) {
        if (mapping != null) {
            mapping.remove(key);
        }
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code clone.setMapping}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public Discriminator clone() {
        Discriminator clone = super.clone();
        if (mapping != null) {
            clone.setMapping(new LinkedHashMap<>(mapping));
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
        write(node, "propertyName", propertyName);
        write(node, "mapping", mapping);
        writeExtensions(node);
        return node;
    }
}
