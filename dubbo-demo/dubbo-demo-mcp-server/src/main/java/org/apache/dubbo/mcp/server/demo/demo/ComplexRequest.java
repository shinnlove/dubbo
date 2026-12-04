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
package org.apache.dubbo.mcp.server.demo.demo;

import java.util.List;
import java.util.Map;

/**
 * 保存MCP 服务适配所需的{@code greeting}、数量、活跃状态。
 */
public class ComplexRequest {
    /** 由 {@link #setGreeting} 更新，{@link #getGreeting} 读取。 */
    private String greeting;

    /** 数量。由 {@link #setCount} 更新，{@link #getCount} 读取。 */
    private int count;

    /** 活跃状态。由 {@link #setActive} 更新，{@link #isActive} 读取。 */
    private boolean active;

    /** 由 {@link #setNestedDetail} 更新，{@link #getNestedDetail} 读取。 */
    private NestedDetail nestedDetail;

    /** 标签集合。由 {@link #setTags} 更新，{@link #getTags} 读取。 */
    private List<String> tags;

    /** 属性集合的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> attributes;

    // Default constructor (important for deserialization)
    public ComplexRequest() {}

    // Getters and Setters
    /**
     * 返回字段 {@code greeting}。
     */
    public String getGreeting() {
        return greeting;
    }

    /**
     * 将 {@code greeting} 保存到字段 {@code greeting}。
     */
    public void setGreeting(String greeting) {
        this.greeting = greeting;
    }

    /**
     * 读取数量。
     *
     * @return 数量
     */
    public int getCount() {
        return count;
    }

    /**
     * 设置数量。
     *
     * @param count 数量
     */
    public void setCount(int count) {
        this.count = count;
    }

    /**
     * 读取活跃状态。
     *
     * @return 条件是否成立
     */
    public boolean isActive() {
        return active;
    }

    /**
     * 设置活跃状态。
     *
     * @param active 活跃状态
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * 返回字段 {@code nestedDetail}。
     */
    public NestedDetail getNestedDetail() {
        return nestedDetail;
    }

    /**
     * 将 {@code nestedDetail} 保存到字段 {@code nestedDetail}。
     */
    public void setNestedDetail(NestedDetail nestedDetail) {
        this.nestedDetail = nestedDetail;
    }

    /**
     * 读取标签集合。
     *
     * @return 标签集合
     */
    public List<String> getTags() {
        return tags;
    }

    /**
     * 设置标签集合。
     *
     * @param tags 标签集合
     */
    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    public Map<String, String> getAttributes() {
        return attributes;
    }

    /**
     * 设置属性集合。
     *
     * @param attributes 属性集合
     */
    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ComplexRequest{" + "greeting='"
                + greeting + '\'' + ", count="
                + count + ", active="
                + active + ", nestedDetail="
                + nestedDetail + ", tags="
                + tags + ", attributes="
                + attributes + '}';
    }
}
