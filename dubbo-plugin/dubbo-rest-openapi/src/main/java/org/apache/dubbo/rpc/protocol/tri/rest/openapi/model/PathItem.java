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

import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Helper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST 接口的 OpenAPI 描述中的 {@code PathItem}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class PathItem extends Node<PathItem> {

    /** 业务实现的引用。由 {@link #setRef} 更新，{@link #getRef} 读取。 */
    private String ref;

    /** 由 {@link #setSummary} 更新，{@link #getSummary} 读取。 */
    private String summary;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** {@code operations}的索引，映射类型为 {@code Map<HttpMethods, Operation>}。 */
    private Map<HttpMethods, Operation> operations;

    /** 由 {@link #setServers} 更新，{@link #getServers} 读取。 */
    private List<Server> servers;

    /** 参数集合。由 {@link #setParameters} 更新，{@link #getParameters} 读取。 */
    private List<Parameter> parameters;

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
    public PathItem setRef(String ref) {
        this.ref = ref;
        return this;
    }

    /**
     * 返回字段 {@code summary}。
     */
    public String getSummary() {
        return summary;
    }

    /**
     * 将 {@code summary} 保存到字段 {@code summary}。返回当前对象以便连续配置。
     */
    public PathItem setSummary(String summary) {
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
    public PathItem setDescription(String description) {
        this.description = description;
        return this;
    }

    /**
     * 返回字段 {@code operations}。
     */
    public Map<HttpMethods, Operation> getOperations() {
        return operations;
    }

    /**
     * 返回路径中使用 {@code operations == null ? null : operations.get(method)} 作为结果。
     *
     * @param method 方法
     */
    public Operation getOperation(HttpMethods method) {
        return operations == null ? null : operations.get(method);
    }

    /**
     * 将 {@code operations} 保存到字段 {@code operations}。返回当前对象以便连续配置。
     */
    public PathItem setOperations(Map<HttpMethods, Operation> operations) {
        this.operations = operations;
        return this;
    }

    /**
     * 通过 {@code operations} 记录键值映射。
     *
     * @param method 方法
     */
    public PathItem addOperation(HttpMethods method, Operation operation) {
        if (operations == null) {
            operations = new LinkedHashMap<>();
        }
        operations.put(method, operation);
        return this;
    }

    /**
     * 通过 {@code operations} 移除相应条目。
     *
     * @param method 方法
     */
    public PathItem removeOperation(HttpMethods method) {
        if (operations != null) {
            operations.remove(method);
        }
        return this;
    }

    /**
     * 返回字段 {@code servers}。
     */
    public List<Server> getServers() {
        return servers;
    }

    /**
     * 将 {@code servers} 保存到字段 {@code servers}。返回当前对象以便连续配置。
     */
    public PathItem setServers(List<Server> servers) {
        this.servers = servers;
        return this;
    }

    /**
     * 添加服务端。通过 {@code servers} 追加条目。
     *
     * @param server 服务端
     */
    public PathItem addServer(Server server) {
        if (servers == null) {
            servers = new ArrayList<>();
        }
        servers.add(server);
        return this;
    }

    /**
     * 移除服务端。通过 {@code servers} 移除相应条目。
     *
     * @param server 服务端
     */
    public PathItem removeServer(Server server) {
        if (servers != null) {
            servers.remove(server);
        }
        return this;
    }

    /**
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public List<Parameter> getParameters() {
        return parameters;
    }

    /**
     * 设置参数集合。返回当前对象以便连续配置。
     *
     * @param parameters 参数集合
     */
    public PathItem setParameters(List<Parameter> parameters) {
        this.parameters = parameters;
        return this;
    }

    /**
     * 添加参数。通过 {@code thisParameters} 追加条目。
     *
     * @param parameter 参数
     */
    public PathItem addParameter(Parameter parameter) {
        List<Parameter> thisParameters = parameters;
        if (thisParameters == null) {
            parameters = thisParameters = new ArrayList<>();
        } else {
            for (int i = 0, size = thisParameters.size(); i < size; i++) {
                Parameter tParameter = thisParameters.get(i);
                if (tParameter.getName().equals(parameter.getName())) {
                    return this;
                }
            }
        }
        thisParameters.add(parameter);
        return this;
    }

    /**
     * 移除参数。通过 {@code parameters} 移除相应条目。
     *
     * @param parameter 参数
     */
    public PathItem removeParameter(Parameter parameter) {
        if (parameters != null) {
            parameters.remove(parameter);
        }
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public PathItem clone() {
        PathItem clone = super.clone();
        clone.operations = clone(operations);
        clone.servers = clone(servers);
        clone.parameters = clone(parameters);
        return clone;
    }

    /**
     * 相关处理委托给 {@code Helper.pathToRef}。
     *
     * @param node 节点
     * @param context 上下文
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#writeTo
     */
    @Override
    public Map<String, Object> writeTo(Map<String, Object> node, Context context) {
        if (ref != null) {
            write(node, "$ref", Helper.pathToRef(ref));
        } else if (operations != null) {
            write(node, "summary", summary);
            write(node, "description", description);
            for (Map.Entry<HttpMethods, Operation> entry : operations.entrySet()) {
                write(node, entry.getKey().name().toLowerCase(), entry.getValue(), context);
            }
            write(node, "servers", servers, context);
            write(node, "parameters", parameters, context);
        }
        writeExtensions(node);
        return node;
    }
}
