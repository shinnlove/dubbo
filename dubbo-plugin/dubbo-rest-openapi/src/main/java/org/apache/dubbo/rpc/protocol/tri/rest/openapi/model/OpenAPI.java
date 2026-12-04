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

import org.apache.dubbo.config.nested.OpenAPIConfig;
import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ServiceMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Constants;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.Context;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * REST 接口的 OpenAPI 描述中的 {@code OpenAPI}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node} 的约定。
 * 主要处理入口为 {@code writeTo}。
 */
public final class OpenAPI extends Node<OpenAPI> {

    /** OpenAPI。由 {@link #setOpenapi} 更新，{@link #getOpenapi} 读取。 */
    private String openapi;

    /** 信息。由 {@link #setInfo} 更新，{@link #getInfo} 读取。 */
    private Info info;

    /** 由 {@link #setServers} 更新，{@link #getServers} 读取。 */
    private List<Server> servers;

    /** {@code paths}的索引，映射类型为 {@code Map<String, PathItem>}。 */
    private Map<String, PathItem> paths;

    /** 由 {@link #setComponents} 更新，{@link #getComponents} 读取。 */
    private Components components;

    /** 由 {@link #setSecurity} 更新，{@link #getSecurity} 读取。 */
    private List<SecurityRequirement> security;

    /** 标签集合。由 {@link #setTags} 更新，{@link #getTags} 读取。 */
    private List<Tag> tags;

    /** 由 {@link #setExternalDocs} 更新，{@link #getExternalDocs} 读取。 */
    private ExternalDocs externalDocs;

    /** 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。 */
    private String group;

    /** 优先级。由 {@link #setPriority} 更新，{@link #getPriority} 读取。 */
    private int priority;

    /** 由 {@link #setGlobalConfig} 更新，{@link #getGlobalConfig} 读取。 */
    private transient OpenAPIConfig globalConfig;

    /** 配置。由 {@link #setConfig} 更新，{@link #getConfig} 读取。 */
    private transient OpenAPIConfig config;

    /** 由 {@link #setMeta} 更新，{@link #getMeta} 读取。 */
    private transient ServiceMeta meta;

    /**
     * 读取OpenAPI。
     *
     * @return OpenAPI
     */
    public String getOpenapi() {
        return openapi;
    }

    /**
     * 设置OpenAPI。返回当前对象以便连续配置。
     *
     * @param openapi OpenAPI
     */
    public OpenAPI setOpenapi(String openapi) {
        this.openapi = openapi;
        return this;
    }

    /**
     * 读取信息。
     *
     * @return 信息
     */
    public Info getInfo() {
        return info;
    }

    /**
     * 设置信息。返回当前对象以便连续配置。
     *
     * @param info 信息
     */
    public OpenAPI setInfo(Info info) {
        this.info = info;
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
    public OpenAPI setServers(List<Server> servers) {
        this.servers = servers;
        return this;
    }

    /**
     * 添加服务端。通过 {@code thisServers} 追加条目。
     *
     * @param server 服务端
     */
    public OpenAPI addServer(Server server) {
        List<Server> thisServers = servers;
        if (thisServers == null) {
            servers = thisServers = new ArrayList<>();
        } else {
            for (int i = 0, size = thisServers.size(); i < size; i++) {
                if (thisServers.get(i).getUrl().equals(server.getUrl())) {
                    return this;
                }
            }
        }
        thisServers.add(server);
        return this;
    }

    /**
     * 移除服务端。通过 {@code servers} 移除相应条目。
     *
     * @param server 服务端
     */
    public OpenAPI removeServer(Server server) {
        if (servers != null) {
            servers.remove(server);
        }
        return this;
    }

    /**
     * 返回字段 {@code paths}。
     */
    public Map<String, PathItem> getPaths() {
        return paths;
    }

    /**
     * 读取路径。
     *
     * @param path 路径
     * @return 路径
     */
    public PathItem getPath(String path) {
        return paths == null ? null : paths.get(path);
    }

    /**
     * 相关处理委托给 {@code paths.computeIfAbsent}。
     *
     * @param path 路径
     */
    public PathItem getOrAddPath(String path) {
        if (paths == null) {
            paths = new LinkedHashMap<>();
        }
        return paths.computeIfAbsent(path, k -> new PathItem());
    }

    /**
     * 将 {@code paths} 保存到字段 {@code paths}。返回当前对象以便连续配置。
     */
    public OpenAPI setPaths(Map<String, PathItem> paths) {
        this.paths = paths;
        return this;
    }

    /**
     * 添加路径。通过 {@code paths} 记录键值映射。
     *
     * @param path 路径
     */
    public OpenAPI addPath(String path, PathItem pathItem) {
        if (paths == null) {
            paths = new LinkedHashMap<>();
        }
        paths.put(path, pathItem);
        return this;
    }

    /**
     * 移除路径。通过 {@code paths} 移除相应条目。
     *
     * @param path 路径
     */
    public OpenAPI removePath(String path) {
        if (paths != null) {
            paths.remove(path);
        }
        return this;
    }

    /**
     * 返回字段 {@code components}。
     */
    public Components getComponents() {
        return components;
    }

    /**
     * 将 {@code components} 保存到字段 {@code components}。返回当前对象以便连续配置。
     */
    public OpenAPI setComponents(Components components) {
        this.components = components;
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
    public OpenAPI setSecurity(List<SecurityRequirement> security) {
        this.security = security;
        return this;
    }

    /**
     * 通过 {@code security} 追加条目。
     */
    public OpenAPI addSecurity(SecurityRequirement securityRequirement) {
        if (security == null) {
            security = new ArrayList<>();
        }
        security.add(securityRequirement);
        return this;
    }

    /**
     * 读取标签集合。
     *
     * @return 标签集合
     */
    public List<Tag> getTags() {
        return tags;
    }

    /**
     * 设置标签集合。返回当前对象以便连续配置。
     *
     * @param tags 标签集合
     */
    public OpenAPI setTags(List<Tag> tags) {
        this.tags = tags;
        return this;
    }

    /**
     * 添加标签。通过 {@code thisTags} 追加条目。
     *
     * @param tag 标签
     */
    public OpenAPI addTag(Tag tag) {
        List<Tag> thisTags = tags;
        if (thisTags == null) {
            tags = thisTags = new ArrayList<>();
        } else {
            for (int i = 0, size = thisTags.size(); i < size; i++) {
                if (thisTags.get(i).getName().equals(tag.getName())) {
                    return this;
                }
            }
        }
        thisTags.add(tag);
        return this;
    }

    /**
     * 移除标签。通过 {@code tags} 移除相应条目。
     *
     * @param tag 标签
     */
    public OpenAPI removeTag(Tag tag) {
        if (tags != null) {
            tags.remove(tag);
        }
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
    public OpenAPI setExternalDocs(ExternalDocs externalDocs) {
        this.externalDocs = externalDocs;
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
    public OpenAPI setGroup(String group) {
        this.group = group;
        return this;
    }

    /**
     * 读取优先级。
     *
     * @return 优先级
     */
    public int getPriority() {
        return priority;
    }

    /**
     * 设置优先级。返回当前对象以便连续配置。
     *
     * @param priority 优先级
     */
    public OpenAPI setPriority(int priority) {
        this.priority = priority;
        return this;
    }

    /**
     * 返回字段 {@code globalConfig}。
     */
    public OpenAPIConfig getGlobalConfig() {
        return globalConfig;
    }

    /**
     * 将 {@code globalConfig} 保存到字段 {@code globalConfig}。返回当前对象以便连续配置。
     */
    public OpenAPI setGlobalConfig(OpenAPIConfig globalConfig) {
        this.globalConfig = globalConfig;
        return this;
    }

    /**
     * 读取配置。
     *
     * @return 配置
     */
    public OpenAPIConfig getConfig() {
        return config;
    }

    /**
     * 设置配置。返回当前对象以便连续配置。
     *
     * @param config 配置
     */
    public OpenAPI setConfig(OpenAPIConfig config) {
        this.config = config;
        return this;
    }

    /**
     * 读取配置值。相关处理委托给 {@code fn.apply}。
     *
     * @return 配置值
     */
    public <T> T getConfigValue(Function<OpenAPIConfig, T> fn) {
        if (config != null) {
            T value = fn.apply(config);
            if (value != null) {
                return value;
            }
        }
        return globalConfig == null ? null : fn.apply(globalConfig);
    }

    /**
     * 结果取自 {@code getConfigValue(config -> config == null ? null : config.getSetting(key))}。
     *
     * @param key 键
     */
    public String getConfigSetting(String key) {
        return getConfigValue(config -> config == null ? null : config.getSetting(key));
    }

    /**
     * {@code paths}为空时直接结束处理。相关处理委托给 {@code paths.values}。
     *
     * @param consumer 消费者
     */
    public void walkOperations(Consumer<Operation> consumer) {
        Map<String, PathItem> paths = this.paths;
        if (paths == null) {
            return;
        }

        for (PathItem pathItem : paths.values()) {
            Map<HttpMethods, Operation> operations = pathItem.getOperations();
            if (operations != null) {
                for (Operation operation : operations.values()) {
                    consumer.accept(operation);
                }
            }
        }
    }

    /**
     * 返回字段 {@code meta}。
     */
    public ServiceMeta getMeta() {
        return meta;
    }

    /**
     * 将 {@code meta} 保存到字段 {@code meta}。返回当前对象以便连续配置。
     */
    public OpenAPI setMeta(ServiceMeta meta) {
        this.meta = meta;
        return this;
    }

    /**
     * 建立此对象的副本。相关处理委托给 {@code super.clone}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#clone()
     */
    @Override
    public OpenAPI clone() {
        OpenAPI clone = super.clone();
        clone.info = clone(info);
        clone.servers = clone(servers);
        clone.paths = clone(paths);
        clone.components = clone(components);
        clone.security = clone(security);
        clone.tags = clone(tags);
        clone.externalDocs = clone(externalDocs);
        return clone;
    }

    /**
     * 通过 {@code node} 记录键值映射。
     *
     * @param node 节点
     * @param context 上下文
     * @see org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Node#writeTo
     */
    @Override
    public Map<String, Object> writeTo(Map<String, Object> node, Context context) {
        node.put("openapi", openapi == null ? Constants.VERSION_30 : openapi);
        write(node, "info", info, context);
        write(node, "servers", servers, context);
        write(node, "paths", paths, context);
        write(node, "components", components, context);
        write(node, "security", security, context);
        write(node, "tags", tags, context);
        write(node, "externalDocs", externalDocs, context);
        writeExtensions(node);
        return node;
    }
}
