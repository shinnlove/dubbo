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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice;

import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match.DubboAttachmentMatch;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match.DubboMethodMatch;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match.StringMatch;
import org.apache.dubbo.rpc.cluster.router.mesh.util.TracingContextProvider;

import java.util.Map;
import java.util.Set;

/**
 * 保存服务网格路由规则所需的名称、方法、{@code sourceLabels}。
 */
public class DubboMatchRequest {
    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 方法。由 {@link #setMethod} 更新，{@link #getMethod} 读取。 */
    private DubboMethodMatch method;

    /** {@code sourceLabels}的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> sourceLabels;

    /** 调用附加信息。由 {@link #setAttachments} 更新，{@link #getAttachments} 读取。 */
    private DubboAttachmentMatch attachments;

    /** 首部集合的索引，映射类型为 {@code Map<String, StringMatch>}。 */
    private Map<String, StringMatch> headers;

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取方法。
     *
     * @return 方法
     */
    public DubboMethodMatch getMethod() {
        return method;
    }

    /**
     * 设置方法。
     *
     * @param method 方法
     */
    public void setMethod(DubboMethodMatch method) {
        this.method = method;
    }

    /**
     * 返回字段 {@code sourceLabels}。
     */
    public Map<String, String> getSourceLabels() {
        return sourceLabels;
    }

    /**
     * 将 {@code sourceLabels} 保存到字段 {@code sourceLabels}。
     */
    public void setSourceLabels(Map<String, String> sourceLabels) {
        this.sourceLabels = sourceLabels;
    }

    /**
     * 读取调用附加信息。
     *
     * @return 调用附加信息
     */
    public DubboAttachmentMatch getAttachments() {
        return attachments;
    }

    /**
     * 设置调用附加信息。
     *
     * @param attachments 调用附加信息
     */
    public void setAttachments(DubboAttachmentMatch attachments) {
        this.attachments = attachments;
    }

    /**
     * 读取首部集合。
     *
     * @return 首部集合
     */
    public Map<String, StringMatch> getHeaders() {
        return headers;
    }

    /**
     * 设置首部集合。
     *
     * @param headers 首部集合
     */
    public void setHeaders(Map<String, StringMatch> headers) {
        this.headers = headers;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "DubboMatchRequest{" + "name='"
                + name + '\'' + ", method="
                + method + ", sourceLabels="
                + sourceLabels + ", attachments="
                + attachments + ", headers="
                + headers + '}';
    }

    /**
     * 判断匹配条件是否成立。
     * {@code getAttachments() != null} 成立时返回 {@code getAttachments().isMatch(invocation, contextProviders)}。
     *
     * @param invocation 本次调用描述
     * @return 条件是否成立
     */
    public boolean isMatch(
            Invocation invocation, Map<String, String> sourceLabels, Set<TracingContextProvider> contextProviders) {
        // Match method
        if (getMethod() != null) {
            if (!getMethod().isMatch(invocation)) {
                return false;
            }
        }

        // Match Source Labels
        if (getSourceLabels() != null) {
            for (Map.Entry<String, String> entry : getSourceLabels().entrySet()) {
                String value = sourceLabels.get(entry.getKey());
                if (!entry.getValue().equals(value)) {
                    return false;
                }
            }
        }

        // Match attachment
        if (getAttachments() != null) {
            return getAttachments().isMatch(invocation, contextProviders);
        }

        // TODO Match headers

        return true;
    }
}
