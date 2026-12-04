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
package org.apache.dubbo.rpc.cluster.router.mesh.rule;

import java.util.Map;

/**
 * 保存服务网格路由规则所需的API版本、{@code kind}、元数据。
 */
public class BaseRule {
    /** API版本。由 {@link #setApiVersion} 更新，{@link #getApiVersion} 读取。 */
    private String apiVersion;

    /** 由 {@link #setKind} 更新，{@link #getKind} 读取。 */
    private String kind;

    /** 元数据的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> metadata;

    /**
     * 读取API版本。
     *
     * @return API版本
     */
    public String getApiVersion() {
        return apiVersion;
    }

    /**
     * 设置API版本。
     *
     * @param apiVersion API版本
     */
    public void setApiVersion(String apiVersion) {
        this.apiVersion = apiVersion;
    }

    /**
     * 返回字段 {@code kind}。
     */
    public String getKind() {
        return kind;
    }

    /**
     * 将 {@code kind} 保存到字段 {@code kind}。
     */
    public void setKind(String kind) {
        this.kind = kind;
    }

    /**
     * 读取元数据。
     *
     * @return 元数据
     */
    public Map<String, String> getMetadata() {
        return metadata;
    }

    /**
     * 设置元数据。
     *
     * @param metadata 元数据
     */
    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "BaseRule{" + "apiVersion='"
                + apiVersion + '\'' + ", kind='"
                + kind + '\'' + ", metadata="
                + metadata + '}';
    }
}
