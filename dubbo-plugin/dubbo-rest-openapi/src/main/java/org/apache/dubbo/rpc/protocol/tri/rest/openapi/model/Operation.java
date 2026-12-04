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
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.MethodMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Constants;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Parameter.In;
import org.apache.dubbo.rpc.protocol.tri.rest.util.TypeUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * REST 接口的 OpenAPI 描述中的 {@code Operation}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class Operation extends Node<Operation> {

    /** 标签集合。由 {@link #setTags} 更新，{@link #getTags} 读取。 */
    private Set<String> tags;

    /** 由 {@link #setSummary} 更新，{@link #getSummary} 读取。 */
    private String summary;

    /** 描述。由 {@link #setDescription} 更新，{@link #getDescription} 读取。 */
    private String description;

    /** 由 {@link #setExternalDocs} 更新，{@link #getExternalDocs} 读取。 */
    private ExternalDocs externalDocs;

    /** 由 {@link #setOperationId} 更新，{@link #getOperationId} 读取。 */
    private String operationId;

    /** 参数集合。由 {@link #setParameters} 更新，{@link #getParameters} 读取。 */
    private List<Parameter> parameters;

    /** 请求消息体。由 {@link #setRequestBody} 更新，{@link #getRequestBody} 读取。 */
    private RequestBody requestBody;

    /** {@code responses}的索引，映射类型为 {@code Map<String, ApiResponse>}。 */
    private Map<String, ApiResponse> responses;

    /** 由 {@link #setDeprecated} 更新，{@link #getDeprecated} 读取。 */
    private Boolean deprecated;

    /** 由 {@link #setSecurity} 更新，{@link #getSecurity} 读取。 */
    private List<SecurityRequirement> security;

    /** 由 {@link #setServers} 更新，{@link #getServers} 读取。 */
    private List<Server> servers;

    /** 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。 */
    private String group;

    /** 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。 */
    private String version;

    /** HTTP请求方法。由 {@link #setHttpMethod} 更新，{@link #getHttpMethod} 读取。 */
    private HttpMethods httpMethod;

    /** 由 {@link #setMeta} 更新，{@link #getMeta} 读取。 */
    private transient MethodMeta meta;

    /**
     * 读取标签集合。
     *
     * @return 标签集合
     */
    public Set<String> getTags() {
        return tags;
    }

    /**
     * 设置标签集合。返回当前对象以便连续配置。
     *
     * @param tags 标签集合
     */
    public Operation setTags(Set<String> tags) {
        this.tags = tags;
        return this;
    }

    /**
     * 添加标签。通过 {@code tags} 追加条目。
     *
     * @param tag 标签
     */
    public Operation addTag(String tag) {
        if (tags == null) {
            tags = new LinkedHashSet<>();
        }
        tags.add(tag);
        return this;
    }

    /**
     * 移除标签。通过 {@code tags} 移除相应条目。
     *
     * @param tag 标签
     */
    public Operation removeTag(String tag) {
        if (tags != null) {
            tags.remove(tag);
        }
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
    public Operation setSummary(String summary) {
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
    public Operation setDescription(String description) {
        this.description = description;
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
    public Operation setExternalDocs(ExternalDocs externalDocs) {
        this.externalDocs = externalDocs;
        return this;
    }

    /**
     * 返回字段 {@code operationId}。
     */
    public String getOperationId() {
        return operationId;
    }

    /**
     * 将 {@code operationId} 保存到字段 {@code operationId}。返回当前对象以便连续配置。
     */
    public Operation setOperationId(String operationId) {
        this.operationId = operationId;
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
     * 读取参数。
     * {@code parameters == null || name == null || in == null} 成立时返回 {@code null}。
     *
     * @param name 名称
     * @return 参数
     */
    public Parameter getParameter(String name, In in) {
        if (parameters == null || name == null || in == null) {
            return null;
        }
        for (int i = 0, size = parameters.size(); i < size; i++) {
            Parameter parameter = parameters.get(i);
            if (name.equals(parameter.getName()) && in == parameter.getIn()) {
                return parameter;
            }
        }
        return null;
    }

    /**
     * 设置参数集合。返回当前对象以便连续配置。
     *
     * @param parameters 参数集合
     */
    public Operation setParameters(List<Parameter> parameters) {
        this.parameters = parameters;
        return this;
    }

    /**
     * 添加参数。通过 {@code parameters} 追加条目。
     *
     * @param parameter 参数
     */
    public Operation addParameter(Parameter parameter) {
        if (parameters == null) {
            parameters = new ArrayList<>();
        }
        parameters.add(parameter);
        return this;
    }

    /**
     * 移除参数。通过 {@code parameters} 移除相应条目。
     *
     * @param parameter 参数
     */
    public Operation removeParameter(Parameter parameter) {
        if (parameters != null) {
            parameters.remove(parameter);
        }
        return this;
    }

    /**
     * 读取请求消息体。
     *
     * @return 请求消息体
     */
    public RequestBody getRequestBody() {
        return requestBody;
    }

    /**
     * 设置请求消息体。返回当前对象以便连续配置。
     *
     * @param requestBody 请求消息体
     */
    public Operation setRequestBody(RequestBody requestBody) {
        this.requestBody = requestBody;
        return this;
    }

    /**
     * 返回字段 {@code responses}。
     */
    public Map<String, ApiResponse> getResponses() {
        return responses;
    }

    /**
     * 读取响应。
     *
     * @param httpStatusCode HTTP状态代码
     * @return 响应
     */
    public ApiResponse getResponse(String httpStatusCode) {
        return responses == null ? null : responses.get(httpStatusCode);
    }

    /**
     * 相关处理委托给 {@code responses.computeIfAbsent}。
     *
     * @param httpStatusCode HTTP状态代码
     */
    public ApiResponse getOrAddResponse(String httpStatusCode) {
        if (responses == null) {
            responses = new LinkedHashMap<>();
        }
        return responses.computeIfAbsent(httpStatusCode, k -> new ApiResponse());
    }

    /**
     * 将 {@code responses} 保存到字段 {@code responses}。返回当前对象以便连续配置。
     */
    public Operation setResponses(Map<String, ApiResponse> responses) {
        this.responses = responses;
        return this;
    }

    /**
     * 添加响应。通过 {@code responses} 记录键值映射。
     *
     * @param name 名称
     * @param response 响应
     */
    public Operation addResponse(String name, ApiResponse response) {
        if (responses == null) {
            responses = new LinkedHashMap<>();
        }
        responses.put(name, response);
        return this;
    }

    /**
     * 移除响应。通过 {@code responses} 移除相应条目。
     *
     * @param name 名称
     */
    public Operation removeResponse(String name) {
        if (responses != null) {
            responses.remove(name);
        }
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
    public Operation setDeprecated(Boolean deprecated) {
        this.deprecated = deprecated;
        return this;
    }

    /**
     * 返回字段 {@code security}。
     */
    public List<SecurityRequirement> getSecurity() {
        return security;
    }

    /**
     * 将 {@code security} 保存到字段 {@code security}。返回当前对象以便连续配置。
     */
    public Operation setSecurity(List<SecurityRequirement> security) {
        this.security = security;
        return this;
    }

    /**
     * 通过 {@code this.security} 追加条目。
     */
    public Operation addSecurity(SecurityRequirement security) {
        if (this.security == null) {
            this.security = new ArrayList<>();
        }
        this.security.add(security);
        return this;
    }

    /**
     * 通过 {@code this.security} 移除相应条目。
     */
    public Operation removeSecurity(SecurityRequirement security) {
        if (this.security != null) {
            this.security.remove(security);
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
    public Operation setServers(List<Server> servers) {
        this.servers = servers;
        return this;
    }

    /**
     * 添加服务端。通过 {@code servers} 追加条目。
     *
     * @param server 服务端
     */
    public Operation addServer(Server server) {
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
    public Operation removeServer(Server server) {
        if (servers != null) {
            servers.remove(server);
        }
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
    public Operation setGroup(String group) {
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
    public Operation setVersion(String version) {
        this.version = version;
        return this;
    }

    /**
     * 读取HTTP请求方法。
     *
     * @return HTTP请求方法
     */
    public HttpMethods getHttpMethod() {
        return httpMethod;
    }

    /**
     * 设置HTTP请求方法。返回当前对象以便连续配置。
     *
     * @param httpMethod HTTP请求方法
     */
    public Operation setHttpMethod(HttpMethods httpMethod) {
        this.httpMethod = httpMethod;
        return this;
    }

    /**
     * 返回字段 {@code meta}。
     */
    public MethodMeta getMeta() {
        return meta;
    }

    /**
     * 将 {@code meta} 保存到字段 {@code meta}。返回当前对象以便连续配置。
     */
    public Operation setMeta(MethodMeta meta) {
        this.meta = meta;
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public Operation clone() {
        Operation clone = super.clone();
        if (tags != null) {
            clone.tags = new LinkedHashSet<>(tags);
        }
        clone.externalDocs = clone(externalDocs);
        clone.parameters = clone(parameters);
        clone.requestBody = clone(requestBody);
        clone.responses = clone(responses);
        clone.security = clone(security);
        clone.servers = clone(servers);
        return clone;
    }

    /**
     * 相关处理委托给 {@code meta.getServiceMeta}。
     *
     * @param node 节点
     * @param context 上下文
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#writeTo
     */
    @Override
    public Map<String, Object> writeTo(Map<String, Object> node, Context context) {
        write(node, "tags", tags);
        write(node, "summary", summary);
        write(node, "description", description);
        write(node, "externalDocs", externalDocs, context);
        write(node, "operationId", operationId);
        write(node, "parameters", parameters, context);
        write(node, "requestBody", requestBody, context);
        write(node, "responses", responses, context);
        write(node, "deprecated", deprecated);
        write(node, "security", security, context);
        write(node, "servers", servers, context);
        writeExtensions(node);
        write(node, Constants.X_JAVA_CLASS, meta.getServiceMeta().getServiceInterface());
        write(node, Constants.X_JAVA_METHOD, meta.getMethod().getName());
        write(node, Constants.X_JAVA_METHOD_DESCRIPTOR, TypeUtils.getMethodDescriptor(meta));
        return node;
    }
}
