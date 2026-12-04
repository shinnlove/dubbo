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
package org.apache.dubbo.rpc.cluster.router.condition.config.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 保存消费者的候选地址路由所需的{@code from}、{@code to}。
 */
public class MultiDestCondition {
    /** {@code from}的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> from = new HashMap<>();

    /** 由 {@link #setTo} 更新，{@link #getTo} 读取。 */
    private List<Map<String, String>> to = new ArrayList<>();

    /**
     * 返回字段 {@code from}。
     */
    public Map<String, String> getFrom() {
        return from;
    }

    /**
     * 将 {@code from} 保存到字段 {@code from}。
     */
    public void setFrom(Map<String, String> from) {
        this.from = from;
    }

    /**
     * 返回字段 {@code to}。
     */
    public List<Map<String, String>> getTo() {
        return to;
    }

    /**
     * 将 {@code to} 保存到字段 {@code to}。
     */
    public void setTo(List<Map<String, String>> to) {
        this.to = to;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "MultiDestCondition{" + "from=" + from + ", to=" + to + '}';
    }
}
