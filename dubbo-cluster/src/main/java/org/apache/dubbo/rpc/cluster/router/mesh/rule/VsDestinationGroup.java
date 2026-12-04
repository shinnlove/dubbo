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

import org.apache.dubbo.rpc.cluster.router.mesh.rule.destination.DestinationRule;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.VirtualServiceRule;

import java.util.LinkedList;
import java.util.List;

/**
 * 保存服务网格路由规则所需的应用名称、{@code virtualServiceRuleList}、目的地规则列表。
 */
public class VsDestinationGroup {
    /** 应用名称。由 {@link #setAppName} 更新，{@link #getAppName} 读取。 */
    private String appName;

    /** 由 {@link #setVirtualServiceRuleList} 更新，{@link #getVirtualServiceRuleList} 读取。 */
    private List<VirtualServiceRule> virtualServiceRuleList = new LinkedList<>();

    /** 目的地规则列表。由 {@link #setDestinationRuleList} 更新，{@link #getDestinationRuleList} 读取。 */
    private List<DestinationRule> destinationRuleList = new LinkedList<>();

    /**
     * 读取应用名称。
     *
     * @return 应用名称
     */
    public String getAppName() {
        return appName;
    }

    /**
     * 设置应用名称。
     *
     * @param appName 应用名称
     */
    public void setAppName(String appName) {
        this.appName = appName;
    }

    /**
     * 返回字段 {@code virtualServiceRuleList}。
     */
    public List<VirtualServiceRule> getVirtualServiceRuleList() {
        return virtualServiceRuleList;
    }

    /**
     * 将 {@code virtualServiceRuleList} 保存到字段 {@code virtualServiceRuleList}。
     */
    public void setVirtualServiceRuleList(List<VirtualServiceRule> virtualServiceRuleList) {
        this.virtualServiceRuleList = virtualServiceRuleList;
    }

    /**
     * 读取目的地规则列表。
     *
     * @return 目的地规则列表
     */
    public List<DestinationRule> getDestinationRuleList() {
        return destinationRuleList;
    }

    /**
     * 设置目的地规则列表。
     *
     * @param destinationRuleList 目的地规则列表
     */
    public void setDestinationRuleList(List<DestinationRule> destinationRuleList) {
        this.destinationRuleList = destinationRuleList;
    }

    /**
     * 判断有效条件是否成立。
     * 判定条件为 {@code virtualServiceRuleList.size() > 0 && destinationRuleList.size() > 0}。
     *
     * @return 条件是否成立
     */
    public boolean isValid() {
        return virtualServiceRuleList.size() > 0 && destinationRuleList.size() > 0;
    }
}
