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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.destination;

import java.util.Map;

/**
 * 保存服务网格路由规则所需的名称、{@code labels}。
 */
public class Subset {
    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** {@code labels}的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> labels;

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
     * 返回字段 {@code labels}。
     */
    public Map<String, String> getLabels() {
        return labels;
    }

    /**
     * 将 {@code labels} 保存到字段 {@code labels}。
     */
    public void setLabels(Map<String, String> labels) {
        this.labels = labels;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "Subset{" + "name='" + name + '\'' + ", labels=" + labels + '}';
    }
}
