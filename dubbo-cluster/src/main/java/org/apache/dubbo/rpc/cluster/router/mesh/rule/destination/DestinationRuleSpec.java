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

import java.util.List;

/**
 * 保存服务网格路由规则所需的主机名、{@code subsets}、{@code trafficPolicy}。
 */
public class DestinationRuleSpec {
    /** 主机名。由 {@link #setHost} 更新，{@link #getHost} 读取。 */
    private String host;

    /** 由 {@link #setSubsets} 更新，{@link #getSubsets} 读取。 */
    private List<Subset> subsets;

    /** 由 {@link #setTrafficPolicy} 更新，{@link #getTrafficPolicy} 读取。 */
    private TrafficPolicy trafficPolicy;

    /**
     * 读取主机名。
     *
     * @return 主机名
     */
    public String getHost() {
        return host;
    }

    /**
     * 设置主机名。
     *
     * @param host 主机名
     */
    public void setHost(String host) {
        this.host = host;
    }

    /**
     * 返回字段 {@code subsets}。
     */
    public List<Subset> getSubsets() {
        return subsets;
    }

    /**
     * 将 {@code subsets} 保存到字段 {@code subsets}。
     */
    public void setSubsets(List<Subset> subsets) {
        this.subsets = subsets;
    }

    /**
     * 返回字段 {@code trafficPolicy}。
     */
    public TrafficPolicy getTrafficPolicy() {
        return trafficPolicy;
    }

    /**
     * 将 {@code trafficPolicy} 保存到字段 {@code trafficPolicy}。
     */
    public void setTrafficPolicy(TrafficPolicy trafficPolicy) {
        this.trafficPolicy = trafficPolicy;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "DestinationRuleSpec{" + "host='"
                + host + '\'' + ", subsets="
                + subsets + ", trafficPolicy="
                + trafficPolicy + '}';
    }
}
