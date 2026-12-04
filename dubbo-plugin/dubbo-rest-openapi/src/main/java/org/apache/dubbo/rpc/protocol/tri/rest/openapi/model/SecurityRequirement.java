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
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST 接口的 OpenAPI 描述中的 {@code SecurityRequirement}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class SecurityRequirement extends Node<SecurityRequirement> {

    /** {@code requirements}的索引，映射类型为 {@code Map<String, List<String>>}。 */
    private Map<String, List<String>> requirements;

    /**
     * 返回字段 {@code requirements}。
     */
    public Map<String, List<String>> getRequirements() {
        return requirements;
    }

    /**
     * 将 {@code requirements} 保存到字段 {@code requirements}。
     */
    public void setRequirements(Map<String, List<String>> requirements) {
        this.requirements = requirements;
    }

    public SecurityRequirement addRequirement(String name, String... scope) {
        return addRequirement(name, scope == null ? Collections.emptyList() : Arrays.asList(scope));
    }

    /**
     * 通过 {@code requirements} 记录键值映射。
     *
     * @param name 名称
     */
    public SecurityRequirement addRequirement(String name, List<String> scopes) {
        if (requirements == null) {
            requirements = new LinkedHashMap<>();
        }
        if (scopes == null) {
            scopes = Collections.emptyList();
        }
        requirements.put(name, scopes);
        return this;
    }

    /**
     * 通过 {@code requirements} 移除相应条目。
     *
     * @param name 名称
     */
    public void removeRequirement(String name) {
        if (requirements != null) {
            requirements.remove(name);
        }
    }

    /**
     * 建立此对象的副本。通过 {@code requirements} 记录键值映射。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public SecurityRequirement clone() {
        SecurityRequirement clone = super.clone();
        if (requirements != null) {
            Map<String, List<String>> requirements = newMap(this.requirements.size());
            for (Map.Entry<String, List<String>> entry : this.requirements.entrySet()) {
                requirements.put(entry.getKey(), new ArrayList<>(entry.getValue()));
            }
            clone.requirements = requirements;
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
        write(node, "requirements", requirements);
        writeExtensions(node);
        return node;
    }
}
