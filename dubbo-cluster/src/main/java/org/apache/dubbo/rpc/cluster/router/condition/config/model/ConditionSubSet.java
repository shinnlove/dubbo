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

import org.apache.dubbo.rpc.cluster.router.condition.matcher.ConditionMatcher;

import java.util.HashMap;
import java.util.Map;

import static org.apache.dubbo.rpc.cluster.Constants.DefaultRouteConditionSubSetWeight;

/**
 * 保存消费者的候选地址路由所需的{@code condition}、{@code subSetWeight}。
 */
public class ConditionSubSet {
    /** {@code condition}的索引，映射类型为 {@code Map<String, ConditionMatcher>}。 */
    private Map<String, ConditionMatcher> condition = new HashMap<>();

    /** 由 {@link #setSubSetWeight} 更新，{@link #getSubSetWeight} 读取。 */
    private Integer subSetWeight;

    public ConditionSubSet() {}

    /**
     * 构造时保存{@code condition}、{@code subSetWeight}。
     */
    public ConditionSubSet(Map<String, ConditionMatcher> condition, Integer subSetWeight) {
        this.condition = condition;
        this.subSetWeight = subSetWeight;
        if (subSetWeight <= 0) {
            this.subSetWeight = DefaultRouteConditionSubSetWeight;
        }
    }

    /**
     * 返回字段 {@code condition}。
     */
    public Map<String, ConditionMatcher> getCondition() {
        return condition;
    }

    /**
     * 将 {@code condition} 保存到字段 {@code condition}。
     */
    public void setCondition(Map<String, ConditionMatcher> condition) {
        this.condition = condition;
    }

    /**
     * 返回字段 {@code subSetWeight}。
     */
    public Integer getSubSetWeight() {
        return subSetWeight;
    }

    /**
     * 将 {@code subSetWeight} 保存到字段 {@code subSetWeight}。
     */
    public void setSubSetWeight(int subSetWeight) {
        this.subSetWeight = subSetWeight;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ConditionSubSet{" + "cond=" + condition + ", subSetWeight=" + subSetWeight + '}';
    }
}
